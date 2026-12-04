package au.curatedtech.musictheorymaster.data

import java.security.MessageDigest
import java.util.Locale

enum class PiiGateSeverity(val label: String) {
    High("High"),
    Medium("Medium"),
}

data class PiiGateFinding(
    val field: String,
    val reason: String,
    val severity: PiiGateSeverity,
)

data class BackupDiffReport(
    val sourceLabel: String,
    val targetLabel: String,
    val kdfIterations: Int,
    val xpDelta: Int,
    val streakDelta: Int,
    val addedLessons: List<String>,
    val removedLessons: List<String>,
    val weakSpotDelta: Int,
    val examDeltas: Map<Int, Int>,
    val customDeckDelta: Int,
    val archiveFingerprintHex: String,
    val targetFingerprintHex: String,
    val parityMatch: Boolean,
    val piiFindings: List<PiiGateFinding>,
    val summaryLine: String,
)

sealed interface BackupDiffResult {
    data class Success(val report: BackupDiffReport) : BackupDiffResult
    data class Failure(val reason: String) : BackupDiffResult
}

sealed interface ResealResult {
    data class Success(
        val envelopeJson: String,
        val removedFindingCount: Int,
        val digestHex: String,
    ) : ResealResult

    data class Failure(val reason: String) : ResealResult
}

/**
 * Zero-knowledge offline `.mtmenc` encrypted backup diff engine and PII gate.
 * Decrypts archives via bounded PBKDF2-HMAC-SHA256 + AES-256-GCM AAD verification,
 * verifies inner SHA-256 integrity, compares deltas non-destructively, scans user-entered
 * strings for accidental PII with linear-time matchers, and zeroes temporary buffers.
 */
object BackupDiffPiiGateEngine {

    const val MAX_PASSPHRASE_CHARS = 128

    // Strictly bounded quantifiers eliminate backtracking / ReDoS exposure.
    private val EMAIL_REGEX = Regex("[A-Za-z0-9._%+-]{1,40}@[A-Za-z0-9.-]{1,40}\\.[A-Za-z]{2,10}")
    private val URL_REGEX = Regex("(?i)https?://")
    private val STREET_TOKEN_REGEX = Regex("(?i)\\b(?:street|road|avenue|lane|drive|postcode)\\b")

    private fun countAsciiDigits(text: String): Int {
        var count = 0
        for (ch in text) {
            if (ch in '0'..'9') count += 1
        }
        return count
    }

    private fun containsControlOrBidi(text: String): Boolean {
        for (ch in text) {
            val code = ch.code
            if (code in 0x202A..0x202E ||
                code in 0x2066..0x2069 ||
                code == 0x200E ||
                code == 0x200F ||
                code == 0xFEFF ||
                (code < 0x20 && ch != '\n')
            ) {
                return true
            }
        }
        return false
    }

    private fun scanField(fieldName: String, value: String, out: MutableList<PiiGateFinding>) {
        if (value.isBlank()) return
        if (EMAIL_REGEX.containsMatchIn(value)) {
            out.add(PiiGateFinding(fieldName, "Contains email-like pattern", PiiGateSeverity.High))
        }
        if (countAsciiDigits(value) >= 8) {
            out.add(PiiGateFinding(fieldName, "Contains 8+ digit phone/ID sequence", PiiGateSeverity.High))
        }
        if (URL_REGEX.containsMatchIn(value)) {
            out.add(PiiGateFinding(fieldName, "Contains external URL", PiiGateSeverity.Medium))
        }
        if (STREET_TOKEN_REGEX.containsMatchIn(value)) {
            out.add(PiiGateFinding(fieldName, "Contains street/address keyword", PiiGateSeverity.Medium))
        }
        if (containsControlOrBidi(value)) {
            out.add(PiiGateFinding(fieldName, "Contains Unicode Bidi or control characters", PiiGateSeverity.High))
        }
    }

    fun scanForPii(progress: UserProgress): List<PiiGateFinding> {
        val findings = mutableListOf<PiiGateFinding>()
        scanField("learnerName", progress.learnerName, findings)
        progress.savedCustomDecks.take(32).forEachIndexed { idx, deck ->
            scanField("customDeck[$idx].title", deck.title, findings)
        }
        progress.savedCustomProgressions.take(32).forEachIndexed { idx, prog ->
            scanField("customProgression[$idx].name", prog.name, findings)
        }
        return findings
    }

    fun sanitizeProgressForExport(progress: UserProgress): UserProgress {
        val nameFindings = mutableListOf<PiiGateFinding>().also { scanField("learnerName", progress.learnerName, it) }
        val cleanName = if (nameFindings.isNotEmpty() || progress.learnerName.isBlank()) {
            LearnerProfileSanitizer.DEFAULT_LEARNER_NAME
        } else {
            LearnerProfileSanitizer.displayNameOrDefault(progress.learnerName)
        }

        val cleanDecks = progress.savedCustomDecks.mapIndexed { idx, deck ->
            val hits = mutableListOf<PiiGateFinding>().also { scanField("deck", deck.title, it) }
            if (hits.isNotEmpty()) {
                deck.copy(title = "Study Deck ${idx + 1}")
            } else {
                deck.copy(title = LearnerProfileSanitizer.sanitizeSearchQuery(deck.title).ifBlank { "Study Deck ${idx + 1}" })
            }
        }

        val cleanProgs = progress.savedCustomProgressions.mapIndexed { idx, preset ->
            val hits = mutableListOf<PiiGateFinding>().also { scanField("prog", preset.name, it) }
            if (hits.isNotEmpty()) {
                preset.copy(name = "Progression ${idx + 1}")
            } else {
                preset.copy(name = LearnerProfileSanitizer.sanitizeSearchQuery(preset.name).ifBlank { "Progression ${idx + 1}" })
            }
        }

        return progress.copy(
            learnerName = cleanName,
            savedCustomDecks = cleanDecks,
            savedCustomProgressions = cleanProgs,
        )
    }

    fun canonicalProgressFingerprint(progress: UserProgress): String {
        val lessons = progress.completedLessonIds.sorted().joinToString(",")
        val exams = progress.bestExamScores.entries
            .sortedBy { it.key }
            .joinToString(",") { "${it.key}:${it.value}" }
        val decks = progress.savedCustomDecks.map { it.id }.sorted().joinToString(",")
        val canonical = listOf(
            "MTM_DIFF_FP_V1",
            progress.xpTotal.toString(),
            progress.streakDays.toString(),
            lessons,
            progress.weakSpotRecords.size.toString(),
            exams,
            decks,
            progress.concertA4Hz.toString(),
            progress.themeModeId,
        ).joinToString("|")
        return sha256Hex(canonical.toByteArray(Charsets.UTF_8))
    }

    fun diffArchiveAgainstLive(
        archiveEnvelopeJson: String,
        passphrase: String,
        liveProgress: UserProgress,
    ): BackupDiffResult {
        if (archiveEnvelopeJson.toByteArray(Charsets.UTF_8).size > EncryptedBackupCodec.MAX_ENCRYPTED_BYTES) {
            return BackupDiffResult.Failure("Encrypted archive exceeds ${EncryptedBackupCodec.MAX_ENCRYPTED_BYTES / 1024} KB safety limit.")
        }
        val passChars = passphrase.trim().take(MAX_PASSPHRASE_CHARS).toCharArray()
        var plainBytes: ByteArray? = null
        return try {
            val dec = EncryptedBackupCodec.decryptToJson(archiveEnvelopeJson, String(passChars))
            when (dec) {
                is EncryptedBackupDecodeResult.Failure -> BackupDiffResult.Failure(dec.reason)
                is EncryptedBackupDecodeResult.Success -> {
                    plainBytes = dec.plaintextJson.toByteArray(Charsets.UTF_8)
                    val parsed = ProgressBackupCodec.decodeAndValidate(
                        rawJson = String(plainBytes!!, Charsets.UTF_8),
                        requireValidChecksum = true,
                    )
                    when (parsed) {
                        is BackupImportResult.Failure -> BackupDiffResult.Failure(parsed.reason)
                        is BackupImportResult.Success -> buildDiffReport(
                            sourceLabel = ".mtmenc Archive",
                            targetLabel = "Live Local State",
                            kdfIterations = dec.iterations,
                            base = parsed.progress,
                            target = liveProgress,
                        )
                    }
                }
            }
        } finally {
            passChars.fill('\u0000')
            plainBytes?.fill(0)
        }
    }

    fun diffTwoArchives(
        baseEnvelopeJson: String,
        basePassphrase: String,
        targetEnvelopeJson: String,
        targetPassphrase: String,
    ): BackupDiffResult {
        if (baseEnvelopeJson.toByteArray(Charsets.UTF_8).size > EncryptedBackupCodec.MAX_ENCRYPTED_BYTES ||
            targetEnvelopeJson.toByteArray(Charsets.UTF_8).size > EncryptedBackupCodec.MAX_ENCRYPTED_BYTES
        ) {
            return BackupDiffResult.Failure("One or both encrypted archives exceed safety limits.")
        }
        val baseChars = basePassphrase.trim().take(MAX_PASSPHRASE_CHARS).toCharArray()
        val targetChars = targetPassphrase.trim().take(MAX_PASSPHRASE_CHARS).toCharArray()
        var basePlain: ByteArray? = null
        var targetPlain: ByteArray? = null
        return try {
            val decBase = EncryptedBackupCodec.decryptToJson(baseEnvelopeJson, String(baseChars))
            if (decBase is EncryptedBackupDecodeResult.Failure) {
                return BackupDiffResult.Failure("Base archive: ${decBase.reason}")
            }
            val decTarget = EncryptedBackupCodec.decryptToJson(targetEnvelopeJson, String(targetChars))
            if (decTarget is EncryptedBackupDecodeResult.Failure) {
                return BackupDiffResult.Failure("Target archive: ${decTarget.reason}")
            }
            val baseSuccess = decBase as EncryptedBackupDecodeResult.Success
            val targetSuccess = decTarget as EncryptedBackupDecodeResult.Success
            basePlain = baseSuccess.plaintextJson.toByteArray(Charsets.UTF_8)
            targetPlain = targetSuccess.plaintextJson.toByteArray(Charsets.UTF_8)

            val baseParsed = ProgressBackupCodec.decodeAndValidate(String(basePlain!!, Charsets.UTF_8), requireValidChecksum = true)
            if (baseParsed is BackupImportResult.Failure) {
                return BackupDiffResult.Failure("Base backup invalid: ${baseParsed.reason}")
            }
            val targetParsed = ProgressBackupCodec.decodeAndValidate(String(targetPlain!!, Charsets.UTF_8), requireValidChecksum = true)
            if (targetParsed is BackupImportResult.Failure) {
                return BackupDiffResult.Failure("Target backup invalid: ${targetParsed.reason}")
            }
            buildDiffReport(
                sourceLabel = "Archive A",
                targetLabel = "Archive B",
                kdfIterations = targetSuccess.iterations,
                base = (baseParsed as BackupImportResult.Success).progress,
                target = (targetParsed as BackupImportResult.Success).progress,
            )
        } finally {
            baseChars.fill('\u0000')
            targetChars.fill('\u0000')
            basePlain?.fill(0)
            targetPlain?.fill(0)
        }
    }

    private fun buildDiffReport(
        sourceLabel: String,
        targetLabel: String,
        kdfIterations: Int,
        base: UserProgress,
        target: UserProgress,
    ): BackupDiffResult.Success {
        val xpDelta = target.xpTotal - base.xpTotal
        val streakDelta = target.streakDays - base.streakDays
        val added = (target.completedLessonIds - base.completedLessonIds).sorted()
        val removed = (base.completedLessonIds - target.completedLessonIds).sorted()
        val weakDelta = target.weakSpotRecords.size - base.weakSpotRecords.size
        val deckDelta = target.savedCustomDecks.size - base.savedCustomDecks.size
        val allGrades = (base.bestExamScores.keys + target.bestExamScores.keys).sorted()
        val examDeltas = allGrades.mapNotNull { grade ->
            val diff = (target.bestExamScores[grade] ?: 0) - (base.bestExamScores[grade] ?: 0)
            if (diff != 0) grade to diff else null
        }.toMap()

        val fpBase = canonicalProgressFingerprint(base)
        val fpTarget = canonicalProgressFingerprint(target)
        val pii = (scanForPii(base) + scanForPii(target)).distinct()

        val summary = if (fpBase == fpTarget && pii.isEmpty()) {
            "Exact parity verified (SHA-256 match, 0 PII flags)."
        } else {
            val signXp = if (xpDelta >= 0) "+$xpDelta" else "$xpDelta"
            "XP $signXp · +${added.size}/-${removed.size} lessons · ${pii.size} PII gate flag(s)."
        }

        return BackupDiffResult.Success(
            BackupDiffReport(
                sourceLabel = sourceLabel,
                targetLabel = targetLabel,
                kdfIterations = kdfIterations,
                xpDelta = xpDelta,
                streakDelta = streakDelta,
                addedLessons = added,
                removedLessons = removed,
                weakSpotDelta = weakDelta,
                examDeltas = examDeltas,
                customDeckDelta = deckDelta,
                archiveFingerprintHex = fpBase,
                targetFingerprintHex = fpTarget,
                parityMatch = fpBase == fpTarget,
                piiFindings = pii,
                summaryLine = summary,
            ),
        )
    }

    fun resealSanitizedArchive(
        progress: UserProgress,
        passphrase: String,
    ): ResealResult {
        val trimmedPass = passphrase.trim()
        if (trimmedPass.length !in EncryptedBackupCodec.MIN_PASSPHRASE_LENGTH..EncryptedBackupCodec.MAX_PASSPHRASE_LENGTH) {
            return ResealResult.Failure(
                "Passphrase must be ${EncryptedBackupCodec.MIN_PASSPHRASE_LENGTH}–${EncryptedBackupCodec.MAX_PASSPHRASE_LENGTH} characters.",
            )
        }
        val initialFindings = scanForPii(progress)
        val sanitized = sanitizeProgressForExport(progress)
        val passChars = trimmedPass.toCharArray()
        var plainBytes: ByteArray? = null
        return try {
            val plainJson = ProgressBackupCodec.encode(sanitized)
            plainBytes = plainJson.toByteArray(Charsets.UTF_8)
            val encrypted = EncryptedBackupCodec.encryptJson(plainJson, String(passChars))
            encrypted.fold(
                onSuccess = { envelope ->
                    ResealResult.Success(
                        envelopeJson = envelope,
                        removedFindingCount = initialFindings.size,
                        digestHex = sha256Hex(envelope.toByteArray(Charsets.UTF_8)),
                    )
                },
                onFailure = { err ->
                    ResealResult.Failure(err.message ?: "Unable to seal clean archive.")
                },
            )
        } finally {
            passChars.fill('\u0000')
            plainBytes?.fill(0)
        }
    }

    fun runInMemoryDiffSelfTest(liveProgress: UserProgress): BackupDiffResult {
        val ephemPass = "Diff-SelfTest-ZeroK-15!".toCharArray()
        return try {
            val baseline = sanitizeProgressForExport(liveProgress).copy(
                xpTotal = (liveProgress.xpTotal - 120).coerceAtLeast(0),
            )
            val enc = EncryptedBackupCodec.encryptJson(ProgressBackupCodec.encode(baseline), String(ephemPass))
                .getOrElse { return BackupDiffResult.Failure(it.message ?: "Self-test encryption failed.") }
            diffArchiveAgainstLive(enc, String(ephemPass), liveProgress)
        } finally {
            ephemPass.fill('\u0000')
        }
    }

    private fun sha256Hex(bytes: ByteArray): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(bytes)
        return digest.joinToString("") { b -> String.format(Locale.ROOT, "%02x", b.toInt() and 0xFF) }
    }
}
