package au.curatedtech.musictheorymaster.data

import java.security.MessageDigest
import java.util.Locale
import kotlin.math.log2

enum class StrengthGrade(val label: String) {
    Weak("Weak"),
    Fair("Fair"),
    Strong("Strong"),
    Vault("Vault"),
}

data class PassphraseStrengthReport(
    val length: Int,
    val charPoolSize: Int,
    val estimatedEntropyBits: Double,
    val grade: StrengthGrade,
    val warnings: List<String>,
    val isRecommendedForVault: Boolean,
)

data class RotationSummaryReport(
    val oldEnvelopeDigestHex: String,
    val newEnvelopeDigestHex: String,
    val kdfIterations: Int,
    val recoveredXpTotal: Int,
    val recoveredLessonsCount: Int,
    val newStrengthGrade: StrengthGrade,
    val rotatedEnvelopeJson: String,
)

sealed interface BackupRotationResult {
    data class Success(val report: RotationSummaryReport) : BackupRotationResult
    data class Failure(val reason: String) : BackupRotationResult
}

/**
 * Offline `.mtmenc` AEAD key-rotation engine and pure linear-time passphrase entropy estimator.
 * Validates old ciphertext & inner SHA-256 checksum strictly before re-encrypting under fresh
 * CSPRNG salt and AES-256-GCM nonce without mutating live app state or persisting secrets.
 */
object BackupRotationEngine {

    const val MIN_ROTATION_PASSPHRASE_LENGTH = 8
    const val MAX_PASSPHRASE_CHARS = 512

    fun estimatePassphraseStrength(rawPassphrase: String): PassphraseStrengthReport {
        val trimmed = rawPassphrase.trim()
        if (trimmed.isEmpty()) {
            return PassphraseStrengthReport(
                length = 0,
                charPoolSize = 0,
                estimatedEntropyBits = 0.0,
                grade = StrengthGrade.Weak,
                warnings = listOf("Enter a passphrase or 12-word recovery phrase."),
                isRecommendedForVault = false,
            )
        }

        val capped = trimmed.take(MAX_PASSPHRASE_CHARS)
        val phraseCheck = BackupRecoveryVaultEngine.verifyPhrase(capped)
        if (phraseCheck.isValid) {
            return PassphraseStrengthReport(
                length = capped.length,
                charPoolSize = 256,
                estimatedEntropyBits = 88.0,
                grade = StrengthGrade.Vault,
                warnings = emptyList(),
                isRecommendedForVault = true,
            )
        }

        var hasLower = false
        var hasUpper = false
        var hasDigit = false
        var hasSymbol = false
        var maxRun = 1
        var curRun = 1
        var maxSeq = 1
        var curSeq = 1

        for (i in capped.indices) {
            val c = capped[i]
            when {
                c in 'a'..'z' -> hasLower = true
                c in 'A'..'Z' -> hasUpper = true
                c in '0'..'9' -> hasDigit = true
                !c.isWhitespace() -> hasSymbol = true
            }
            if (i > 0) {
                val prev = capped[i - 1]
                curRun = if (c == prev) curRun + 1 else 1
                if (curRun > maxRun) maxRun = curRun
                val delta = c.code - prev.code
                curSeq = if (delta == 1 || delta == -1) curSeq + 1 else 1
                if (curSeq > maxSeq) maxSeq = curSeq
            }
        }

        val pool = (if (hasLower) 26 else 0) +
            (if (hasUpper) 26 else 0) +
            (if (hasDigit) 10 else 0) +
            (if (hasSymbol) 32 else 0) +
            (if (capped.any { it.isWhitespace() }) 1 else 0)
        val effectivePool = pool.coerceAtLeast(1)
        var entropy = capped.length.toDouble() * log2(effectivePool.toDouble())

        val warnings = mutableListOf<String>()
        if (capped.length < MIN_ROTATION_PASSPHRASE_LENGTH) {
            warnings.add("Minimum $MIN_ROTATION_PASSPHRASE_LENGTH characters required.")
            entropy *= 0.6
        } else if (capped.length < 12) {
            warnings.add("Use 12+ characters or 4+ distinct words.")
        }
        if (maxRun >= 4) {
            warnings.add("Avoid 4+ identical repeated characters.")
            entropy -= 14.0
        }
        if (maxSeq >= 4) {
            warnings.add("Avoid predictable sequences (e.g. 1234, abcd).")
            entropy -= 14.0
        }
        val safeEntropy = if (entropy.isFinite()) entropy.coerceIn(0.0, 256.0) else 0.0

        val grade = when {
            safeEntropy >= 72.0 && warnings.isEmpty() -> StrengthGrade.Vault
            safeEntropy >= 52.0 && capped.length >= MIN_ROTATION_PASSPHRASE_LENGTH -> StrengthGrade.Strong
            safeEntropy >= 36.0 && capped.length >= MIN_ROTATION_PASSPHRASE_LENGTH -> StrengthGrade.Fair
            else -> StrengthGrade.Weak
        }

        return PassphraseStrengthReport(
            length = capped.length,
            charPoolSize = effectivePool,
            estimatedEntropyBits = safeEntropy,
            grade = grade,
            warnings = warnings,
            isRecommendedForVault = grade == StrengthGrade.Strong || grade == StrengthGrade.Vault,
        )
    }

    fun rotateEncryptedBackup(
        rawEnvelope: String,
        oldSecret: String,
        newSecret: String,
        iterations: Int = EncryptedBackupCodec.DEFAULT_KDF_ITERATIONS,
    ): BackupRotationResult {
        if (rawEnvelope.isBlank()) {
            return BackupRotationResult.Failure("Encrypted backup envelope is empty.")
        }
        val envBytes = rawEnvelope.toByteArray(Charsets.UTF_8)
        if (envBytes.size > EncryptedBackupCodec.MAX_ENCRYPTED_BYTES) {
            return BackupRotationResult.Failure(
                "Encrypted backup exceeds ${EncryptedBackupCodec.MAX_ENCRYPTED_BYTES / 1024} KB safety limit.",
            )
        }
        if (oldSecret.isBlank() || oldSecret.length > MAX_PASSPHRASE_CHARS) {
            return BackupRotationResult.Failure("Old passphrase is missing or exceeds limit.")
        }
        if (newSecret.isBlank() || newSecret.length > MAX_PASSPHRASE_CHARS) {
            return BackupRotationResult.Failure("New passphrase is missing or exceeds limit.")
        }
        if (newSecret.length < MIN_ROTATION_PASSPHRASE_LENGTH) {
            return BackupRotationResult.Failure(
                "New passphrase must be at least $MIN_ROTATION_PASSPHRASE_LENGTH characters.",
            )
        }
        if (oldSecret == newSecret) {
            return BackupRotationResult.Failure("New passphrase must differ from the current passphrase.")
        }

        val decrypted = when (val dec = EncryptedBackupCodec.decryptToJson(rawEnvelope, oldSecret)) {
            is EncryptedBackupDecodeResult.Failure -> return BackupRotationResult.Failure(dec.reason)
            is EncryptedBackupDecodeResult.Success -> dec
        }

        val parsed = when (
            val p = ProgressBackupCodec.decodeAndValidate(
                rawJson = decrypted.plaintextJson,
                requireValidChecksum = true,
            )
        ) {
            is BackupImportResult.Failure -> return BackupRotationResult.Failure(p.reason)
            is BackupImportResult.Success -> p
        }

        val safeIterations = iterations.coerceIn(EncryptedBackupCodec.DEFAULT_KDF_ITERATIONS, 300_000)
        val rotatedEnvelope = EncryptedBackupCodec.encryptJson(
            plainJson = decrypted.plaintextJson,
            passphrase = newSecret,
            iterations = safeIterations,
        ).getOrElse { err ->
            return BackupRotationResult.Failure(err.message ?: "Re-encryption failed.")
        }

        // Cross-check rotated ciphertext opens cleanly with new secret and fails with old secret
        val verifyNew = EncryptedBackupCodec.decryptToJson(rotatedEnvelope, newSecret)
        if (verifyNew !is EncryptedBackupDecodeResult.Success) {
            return BackupRotationResult.Failure("Post-rotation verification with new secret failed.")
        }
        val verifyOldFails = EncryptedBackupCodec.decryptToJson(rotatedEnvelope, oldSecret)
        if (verifyOldFails is EncryptedBackupDecodeResult.Success) {
            return BackupRotationResult.Failure("Safety invariant failed: old passphrase still unlocked rotated envelope.")
        }

        val strength = estimatePassphraseStrength(newSecret)
        val rotatedBytes = rotatedEnvelope.toByteArray(Charsets.UTF_8)
        return BackupRotationResult.Success(
            RotationSummaryReport(
                oldEnvelopeDigestHex = shortSha256Hex(envBytes),
                newEnvelopeDigestHex = shortSha256Hex(rotatedBytes),
                kdfIterations = safeIterations,
                recoveredXpTotal = parsed.progress.xpTotal,
                recoveredLessonsCount = parsed.progress.completedLessonIds.size,
                newStrengthGrade = strength.grade,
                rotatedEnvelopeJson = rotatedEnvelope,
            ),
        )
    }

    fun runInMemoryRotationSelfTest(progress: UserProgress): BackupRotationResult {
        val phraseA = BackupRecoveryVaultEngine.generateRecoveryPhrase()
        val phraseB = BackupRecoveryVaultEngine.generateRecoveryPhrase()
        val finalB = if (phraseB == phraseA) "${phraseB}-v2" else phraseB
        val json = ProgressBackupCodec.encode(progress)
        val initial = EncryptedBackupCodec.encryptJson(
            plainJson = json,
            passphrase = phraseA,
            iterations = EncryptedBackupCodec.DEFAULT_KDF_ITERATIONS,
        ).getOrElse { err ->
            return BackupRotationResult.Failure(err.message ?: "Self-test initial encryption failed.")
        }
        return rotateEncryptedBackup(initial, phraseA, finalB)
    }

    private fun shortSha256Hex(bytes: ByteArray): String =
        MessageDigest.getInstance("SHA-256")
            .digest(bytes)
            .take(6)
            .joinToString("") { String.format(Locale.US, "%02x", it) }
}
