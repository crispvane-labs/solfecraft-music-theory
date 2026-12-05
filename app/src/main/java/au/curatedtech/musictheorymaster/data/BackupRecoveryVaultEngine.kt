package au.curatedtech.musictheorymaster.data

import java.security.MessageDigest
import java.security.SecureRandom

data class RecoveryPhraseValidation(
    val isValid: Boolean,
    val canonicalPhrase: String,
    val wordCount: Int,
    val phraseFingerprintHex: String,
    val errorReason: String?,
)

data class DryRunVerificationReport(
    val envelopeFormat: String,
    val kdfIterations: Int,
    val sha256IntegrityVerified: Boolean,
    val schemaVersion: Int,
    val recoveredXpTotal: Int,
    val recoveredLessonsCount: Int,
    val recoveredStreakDays: Int,
    val recoveredCustomDecksCount: Int,
    val warnings: List<String>,
    val summaryLine: String,
)

sealed interface DryRunVerifyResult {
    data class Success(val report: DryRunVerificationReport) : DryRunVerifyResult
    data class Failure(val reason: String) : DryRunVerifyResult
}

/**
 * Offline checksummed 12-word recovery phrase generator (88-bit CSPRNG + 8-bit SHA-256 checksum)
 * and non-destructive in-memory `.mtmenc` encrypted backup dry-run verifier.
 */
object BackupRecoveryVaultEngine {

    const val ENTROPY_BYTES = 11
    const val PHRASE_WORD_COUNT = 12
    const val MAX_PHRASE_INPUT_CHARS = 512

    val WORD_LIST: List<String> = listOf(
        // 0..15
        "accent", "acorn", "adagio", "alto", "amber", "anchor", "anthem", "anvil",
        "apollo", "aria", "arpeggio", "atlas", "attacca", "aubade", "aura", "aurora",
        // 16..31
        "badge", "ballad", "bamboo", "banjo", "barcarol", "baritone", "baroque", "baryton",
        "basalt", "bassoon", "baton", "beacon", "belfry", "bellow", "berceuse", "beryl",
        // 32..47
        "binary", "birch", "bistro", "bowing", "brass", "breve", "bridge", "bronze",
        "bugle", "burin", "cadence", "cadenza", "canon", "cantata", "canticle", "canto",
        // 48..63
        "canzona", "caprice", "carillon", "carol", "celesta", "cello", "chaconne", "chalumeau",
        "chamber", "chant", "chapel", "chime", "choir", "chorale", "chord", "chorus",
        // 64..79
        "chromatic", "cipher", "circle", "cittern", "clarin", "clarinet", "clave", "clavecin",
        "clavier", "clef", "climax", "cobalt", "coda", "codetta", "comma", "compass",
        // 80..95
        "concert", "concord", "consort", "contra", "coral", "cornet", "corno", "courante",
        "crescendo", "crotchet", "crown", "crumhorn", "crystal", "cymbal", "cypress", "dactyl",
        // 96..111
        "dahlia", "damper", "dance", "dancer", "delta", "descant", "diapason", "diatonic",
        "diptych", "dirge", "discant", "ditty", "divisi", "dolce", "dominant", "dorian",
        // 112..127
        "double", "downbeat", "drone", "drum", "duet", "dulcian", "dulcimer", "dune",
        "duple", "duplet", "duration", "dynamic", "echo", "eclipse", "eerie", "eighth",
        // 128..143
        "elegy", "ember", "emerald", "encore", "enigma", "ensemble", "entree", "episode",
        "equal", "ethereal", "etude", "euphony", "evensong", "fanfare", "fantasia", "fender",
        // 144..159
        "fermata", "fervor", "fiddle", "fife", "fifth", "figure", "finale", "finger",
        "flamenco", "flat", "floret", "flute", "flutist", "folia", "folk", "forte",
        // 160..175
        "fortis", "forum", "fourth", "fret", "fugato", "fughetta", "fugue", "fusion",
        "galliard", "gamut", "gavotte", "gesture", "gigue", "gittern", "gliss", "glock",
        // 176..191
        "gong", "grace", "gradual", "granite", "grave", "groove", "ground", "guitar",
        "habanera", "halfstep", "hammer", "harmonic", "harmony", "harp", "haven", "hearken",
        // 192..207
        "hemiola", "heptad", "herald", "hexad", "horn", "hornpipe", "hymn", "hymnal",
        "iambic", "idiom", "impetus", "impulse", "indigo", "inlay", "interval", "invert",
        // 208..223
        "ionian", "ivory", "jasper", "jazz", "jig", "jingle", "jota", "jubilee",
        "just", "kantele", "kapell", "kettle", "keyboard", "keynote", "koto", "kyrie",
        // 224..239
        "largo", "laud", "lead", "leading", "ledger", "legato", "lento", "lexicon",
        "libretto", "lied", "ligature", "lilt", "locrian", "lullaby", "lute", "lydian",
        // 240..255
        "lyre", "lyric", "madrigal", "maestro", "major", "mallet", "mandolin", "march",
        "marimba", "mazurka", "measure", "mediant", "melisma", "melody", "meter", "minuet",
    )

    private val WORD_TO_INDEX: Map<String, Int> = WORD_LIST.withIndex().associate { (i, w) -> w to i }

    fun generateRecoveryPhrase(random: SecureRandom = SecureRandom()): String {
        val entropy = ByteArray(ENTROPY_BYTES)
        random.nextBytes(entropy)
        return encodePhraseFromEntropy(entropy)
    }

    fun encodePhraseFromEntropy(entropy: ByteArray): String {
        require(entropy.size == ENTROPY_BYTES) {
            "Expected $ENTROPY_BYTES entropy bytes, got ${entropy.size}."
        }
        val checksumByte = sha256(entropy)[0].toInt() and 0xFF
        val words = ArrayList<String>(PHRASE_WORD_COUNT)
        for (b in entropy) {
            words.add(WORD_LIST[b.toInt() and 0xFF])
        }
        words.add(WORD_LIST[checksumByte])
        return words.joinToString(" ")
    }

    fun sanitizeAndTokenize(rawPhrase: String): List<String> {
        if (rawPhrase.isEmpty()) return emptyList()
        val limited = if (rawPhrase.length > MAX_PHRASE_INPUT_CHARS) {
            rawPhrase.substring(0, MAX_PHRASE_INPUT_CHARS)
        } else {
            rawPhrase
        }
        val tokens = mutableListOf<String>()
        val current = StringBuilder(16)
        for (ch in limited) {
            val code = ch.code
            val isBidi = code in 0x202A..0x202E || code in 0x2066..0x2069 || code == 0x200E || code == 0x200F
            if (isBidi || code < 0x20) {
                continue
            }
            when {
                ch in 'a'..'z' -> current.append(ch)
                ch in 'A'..'Z' -> current.append((ch.code + 32).toChar())
                ch == ' ' || ch == '\t' || ch == '\n' || ch == '\r' || ch == '-' || ch == ',' -> {
                    if (current.isNotEmpty()) {
                        tokens.add(current.toString())
                        current.setLength(0)
                    }
                }
                else -> current.append(ch)
            }
        }
        if (current.isNotEmpty()) {
            tokens.add(current.toString())
        }
        return tokens
    }

    fun verifyPhrase(rawPhrase: String): RecoveryPhraseValidation {
        if (rawPhrase.length > MAX_PHRASE_INPUT_CHARS) {
            return RecoveryPhraseValidation(
                isValid = false,
                canonicalPhrase = "",
                wordCount = 0,
                phraseFingerprintHex = "",
                errorReason = "Recovery phrase exceeds $MAX_PHRASE_INPUT_CHARS-character cap.",
            )
        }
        val tokens = sanitizeAndTokenize(rawPhrase)
        if (tokens.size != PHRASE_WORD_COUNT) {
            return RecoveryPhraseValidation(
                isValid = false,
                canonicalPhrase = "",
                wordCount = tokens.size,
                phraseFingerprintHex = "",
                errorReason = "Expected $PHRASE_WORD_COUNT recovery words, found ${tokens.size}.",
            )
        }

        val indices = IntArray(PHRASE_WORD_COUNT)
        for (i in tokens.indices) {
            val idx = WORD_TO_INDEX[tokens[i]]
            if (idx == null) {
                return RecoveryPhraseValidation(
                    isValid = false,
                    canonicalPhrase = "",
                    wordCount = tokens.size,
                    phraseFingerprintHex = "",
                    errorReason = "Word #${i + 1} ('${tokens[i].take(16)}') is not in the Solfecraft: Music Theory lexicon.",
                )
            }
            indices[i] = idx
        }

        val entropy = ByteArray(ENTROPY_BYTES)
        for (i in 0 until ENTROPY_BYTES) {
            entropy[i] = indices[i].toByte()
        }
        val expectedChecksum = sha256(entropy)[0]
        val providedChecksum = indices[PHRASE_WORD_COUNT - 1].toByte()

        if (!MessageDigest.isEqual(byteArrayOf(expectedChecksum), byteArrayOf(providedChecksum))) {
            return RecoveryPhraseValidation(
                isValid = false,
                canonicalPhrase = "",
                wordCount = tokens.size,
                phraseFingerprintHex = "",
                errorReason = "8-bit SHA-256 recovery phrase checksum mismatch (check word order or spelling).",
            )
        }

        val canonical = tokens.joinToString(" ")
        val fpHex = sha256(canonical.toByteArray(Charsets.UTF_8))
            .take(6)
            .joinToString("") { String.format(java.util.Locale.US, "%02x", it) }

        return RecoveryPhraseValidation(
            isValid = true,
            canonicalPhrase = canonical,
            wordCount = tokens.size,
            phraseFingerprintHex = fpHex,
            errorReason = null,
        )
    }

    fun verifyEncryptedBackupDryRun(
        rawEnvelope: String,
        passphrase: String,
    ): DryRunVerifyResult {
        if (rawEnvelope.isBlank()) {
            return DryRunVerifyResult.Failure("Encrypted backup envelope is empty.")
        }
        val byteLen = rawEnvelope.toByteArray(Charsets.UTF_8).size
        if (byteLen > EncryptedBackupCodec.MAX_ENCRYPTED_BYTES) {
            return DryRunVerifyResult.Failure(
                "Encrypted backup exceeds ${EncryptedBackupCodec.MAX_ENCRYPTED_BYTES / 1024} KB safety limit.",
            )
        }
        if (passphrase.isBlank()) {
            return DryRunVerifyResult.Failure("Enter a passphrase or recovery phrase to run dry-run verification.")
        }

        val decrypted = when (val dec = EncryptedBackupCodec.decryptToJson(rawEnvelope, passphrase)) {
            is EncryptedBackupDecodeResult.Failure -> return DryRunVerifyResult.Failure(dec.reason)
            is EncryptedBackupDecodeResult.Success -> dec
        }

        return when (
            val parsed = ProgressBackupCodec.decodeAndValidate(
                rawJson = decrypted.plaintextJson,
                requireValidChecksum = true,
            )
        ) {
            is BackupImportResult.Failure -> DryRunVerifyResult.Failure(parsed.reason)
            is BackupImportResult.Success -> {
                val p = parsed.progress
                val report = DryRunVerificationReport(
                    envelopeFormat = EncryptedBackupCodec.MAGIC_FORMAT,
                    kdfIterations = decrypted.iterations,
                    sha256IntegrityVerified = parsed.integrityVerified,
                    schemaVersion = ProgressBackupCodec.BACKUP_SCHEMA_VERSION,
                    recoveredXpTotal = p.xpTotal,
                    recoveredLessonsCount = p.completedLessonIds.size,
                    recoveredStreakDays = p.streakDays,
                    recoveredCustomDecksCount = p.savedCustomDecks.size,
                    warnings = parsed.warnings,
                    summaryLine = "Dry-run OK (${decrypted.iterations} PBKDF2 · AES-GCM · SHA-256) · ${p.xpTotal} XP · ${p.completedLessonIds.size} lessons",
                )
                DryRunVerifyResult.Success(report)
            }
        }
    }

    fun runInMemorySelfTest(
        progress: UserProgress,
        phraseOrNull: String? = null,
    ): DryRunVerifyResult {
        val secret = if (!phraseOrNull.isNullOrBlank()) {
            val check = verifyPhrase(phraseOrNull)
            if (!check.isValid) {
                return DryRunVerifyResult.Failure(check.errorReason ?: "Invalid recovery phrase.")
            }
            check.canonicalPhrase
        } else {
            generateRecoveryPhrase()
        }
        val encodedJson = ProgressBackupCodec.encode(progress)
        val encrypted = EncryptedBackupCodec.encryptJson(
            plainJson = encodedJson,
            passphrase = secret,
            iterations = EncryptedBackupCodec.DEFAULT_KDF_ITERATIONS,
        ).getOrElse { err ->
            return DryRunVerifyResult.Failure(err.message ?: "Encryption self-test failed.")
        }
        return verifyEncryptedBackupDryRun(encrypted, secret)
    }

    private fun sha256(bytes: ByteArray): ByteArray =
        MessageDigest.getInstance("SHA-256").digest(bytes)
}
