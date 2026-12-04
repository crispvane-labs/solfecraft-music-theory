package au.curatedtech.musictheorymaster.data

import java.security.GeneralSecurityException
import java.security.MessageDigest
import java.security.SecureRandom
import java.util.Locale
import javax.crypto.Mac
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec
import javax.crypto.spec.SecretKeySpec

data class ScoreAttestationReceiptReport(
    val formatVersion: String,
    val kdfIterations: Int,
    val payloadBytes: Int,
    val contentSha256Hex: String,
    val hmacTagPrefixHex: String,
    val receiptToken: String,
    val summaryLine: String,
)

sealed interface AttestationSignResult {
    data class Success(val report: ScoreAttestationReceiptReport) : AttestationSignResult
    data class Failure(val reason: String) : AttestationSignResult
}

sealed interface AttestationVerifyResult {
    data class Valid(val report: ScoreAttestationReceiptReport) : AttestationVerifyResult
    data class Invalid(val reason: String) : AttestationVerifyResult
}

/**
 * Offline detached cryptographic score & study-deck attestation signer (`MTM_ATTEST_V1`).
 * Derives per-attestation HMAC-SHA256 keys via `PBKDF2WithHmacSHA256` + CSPRNG salt,
 * signs canonical SHA-256 content digests (`<= 64 KB`, zero PII), verifies with constant-time
 * `MessageDigest.isEqual`, and scrubs passphrase/key buffers in `finally`.
 */
object ScoreAttestationEngine {

    const val FORMAT_VERSION = "MTM_ATTEST_V1"
    const val KDF_ALGORITHM = "PBKDF2WithHmacSHA256"
    const val HMAC_ALGORITHM = "HmacSHA256"
    const val DEFAULT_KDF_ITERATIONS = 100_000
    const val MIN_KDF_ITERATIONS = 100_000
    const val MAX_KDF_ITERATIONS = 500_000
    const val MIN_PASSPHRASE_LEN = 8
    const val MAX_PASSPHRASE_LEN = 128
    const val MAX_PAYLOAD_BYTES = 65_536
    const val MAX_RECEIPT_CHARS = 512
    const val SALT_BYTES = 16

    private val secureRandom = SecureRandom()
    private val HEX_CHARS_REGEX = Regex("^[0-9a-f]+$")

    fun issueAttestation(
        payloadBytes: ByteArray,
        passphrase: String,
        iterations: Int = DEFAULT_KDF_ITERATIONS,
    ): AttestationSignResult {
        if (payloadBytes.isEmpty() || payloadBytes.size > MAX_PAYLOAD_BYTES) {
            return AttestationSignResult.Failure("Payload is empty or exceeds ${MAX_PAYLOAD_BYTES / 1024} KB safety cap.")
        }
        val trimmedPass = passphrase.trim()
        if (trimmedPass.length !in MIN_PASSPHRASE_LEN..MAX_PASSPHRASE_LEN) {
            return AttestationSignResult.Failure(
                "Passphrase must be $MIN_PASSPHRASE_LEN–$MAX_PASSPHRASE_LEN characters.",
            )
        }
        if (iterations !in MIN_KDF_ITERATIONS..MAX_KDF_ITERATIONS) {
            return AttestationSignResult.Failure(
                "KDF iterations ($iterations) outside policy bounds $MIN_KDF_ITERATIONS..$MAX_KDF_ITERATIONS.",
            )
        }

        val salt = ByteArray(SALT_BYTES).also { secureRandom.nextBytes(it) }
        val passChars = trimmedPass.toCharArray()
        var derivedKey: ByteArray? = null
        return try {
            val contentDigestBytes = MessageDigest.getInstance("SHA-256").digest(payloadBytes)
            val contentHex = toHex(contentDigestBytes)
            val saltHex = toHex(salt)
            derivedKey = deriveKey(passChars, salt, iterations)

            val messageToMac = "$FORMAT_VERSION|$iterations|$saltHex|${payloadBytes.size}|$contentHex"
            val tagBytes = computeHmac(derivedKey, messageToMac.toByteArray(Charsets.UTF_8))
            val tagHex = toHex(tagBytes)
            val token = "$FORMAT_VERSION|$iterations|$saltHex|${payloadBytes.size}|$contentHex|$tagHex"
            val report = ScoreAttestationReceiptReport(
                formatVersion = FORMAT_VERSION,
                kdfIterations = iterations,
                payloadBytes = payloadBytes.size,
                contentSha256Hex = contentHex,
                hmacTagPrefixHex = tagHex.take(12),
                receiptToken = token,
                summaryLine = "Signed ${payloadBytes.size} B (SHA-256 ${contentHex.take(10)} · HMAC ${tagHex.take(10)})",
            )
            AttestationSignResult.Success(report)
        } catch (ex: GeneralSecurityException) {
            AttestationSignResult.Failure(ex.message ?: "Unable to derive attestation signature.")
        } finally {
            passChars.fill('\u0000')
            derivedKey?.fill(0)
        }
    }

    fun verifyAttestation(
        payloadBytes: ByteArray,
        receiptToken: String,
        passphrase: String,
    ): AttestationVerifyResult {
        if (payloadBytes.isEmpty() || payloadBytes.size > MAX_PAYLOAD_BYTES) {
            return AttestationVerifyResult.Invalid("Payload is empty or exceeds ${MAX_PAYLOAD_BYTES / 1024} KB cap.")
        }
        val trimmedToken = receiptToken.trim()
        if (trimmedToken.isEmpty() || trimmedToken.length > MAX_RECEIPT_CHARS) {
            return AttestationVerifyResult.Invalid("Attestation receipt is empty or exceeds maximum length.")
        }
        val trimmedPass = passphrase.trim()
        if (trimmedPass.length !in MIN_PASSPHRASE_LEN..MAX_PASSPHRASE_LEN) {
            return AttestationVerifyResult.Invalid("Invalid passphrase length.")
        }

        val parts = trimmedToken.split('|')
        if (parts.size != 6) {
            return AttestationVerifyResult.Invalid("Malformed attestation receipt field count.")
        }
        if (parts[0] != FORMAT_VERSION) {
            return AttestationVerifyResult.Invalid("Unsupported attestation format version.")
        }
        val iterations = parts[1].toIntOrNull()
            ?: return AttestationVerifyResult.Invalid("Invalid KDF iteration count.")
        if (iterations !in MIN_KDF_ITERATIONS..MAX_KDF_ITERATIONS) {
            return AttestationVerifyResult.Invalid("Rejected attestation: KDF iterations outside safe policy bounds.")
        }
        val saltHex = parts[2].lowercase(Locale.ROOT)
        val expectedByteLen = parts[3].toIntOrNull()
            ?: return AttestationVerifyResult.Invalid("Invalid payload byte length.")
        val expectedDigestHex = parts[4].lowercase(Locale.ROOT)
        val expectedHmacHex = parts[5].lowercase(Locale.ROOT)

        if (saltHex.length != SALT_BYTES * 2 || !HEX_CHARS_REGEX.matches(saltHex)) {
            return AttestationVerifyResult.Invalid("Corrupted salt hex encoding.")
        }
        if (expectedByteLen !in 1..MAX_PAYLOAD_BYTES) {
            return AttestationVerifyResult.Invalid("Attested byte length outside safe bounds.")
        }
        if (expectedDigestHex.length != 64 || !HEX_CHARS_REGEX.matches(expectedDigestHex)) {
            return AttestationVerifyResult.Invalid("Corrupted SHA-256 digest field.")
        }
        if (expectedHmacHex.length != 64 || !HEX_CHARS_REGEX.matches(expectedHmacHex)) {
            return AttestationVerifyResult.Invalid("Corrupted HMAC tag field.")
        }

        val salt = hexToBytes(saltHex) ?: return AttestationVerifyResult.Invalid("Malformed salt bytes.")
        val expectedDigestBytes = hexToBytes(expectedDigestHex) ?: return AttestationVerifyResult.Invalid("Malformed digest bytes.")
        val expectedHmacBytes = hexToBytes(expectedHmacHex) ?: return AttestationVerifyResult.Invalid("Malformed HMAC bytes.")

        val passChars = trimmedPass.toCharArray()
        var derivedKey: ByteArray? = null
        return try {
            val actualDigestBytes = MessageDigest.getInstance("SHA-256").digest(payloadBytes)
            val lengthMatches = payloadBytes.size == expectedByteLen
            val digestMatches = MessageDigest.isEqual(actualDigestBytes, expectedDigestBytes)

            derivedKey = deriveKey(passChars, salt, iterations)
            val messageToMac = "$FORMAT_VERSION|$iterations|$saltHex|$expectedByteLen|$expectedDigestHex"
            val actualHmacBytes = computeHmac(derivedKey, messageToMac.toByteArray(Charsets.UTF_8))
            val hmacMatches = MessageDigest.isEqual(actualHmacBytes, expectedHmacBytes)

            if (!lengthMatches || !digestMatches || !hmacMatches) {
                AttestationVerifyResult.Invalid("Verification failed: wrong passphrase or modified file/receipt.")
            } else {
                AttestationVerifyResult.Valid(
                    ScoreAttestationReceiptReport(
                        formatVersion = FORMAT_VERSION,
                        kdfIterations = iterations,
                        payloadBytes = payloadBytes.size,
                        contentSha256Hex = expectedDigestHex,
                        hmacTagPrefixHex = expectedHmacHex.take(12),
                        receiptToken = trimmedToken,
                        summaryLine = "Verified ${payloadBytes.size} B (SHA-256 ${expectedDigestHex.take(10)} · Constant-time HMAC OK)",
                    ),
                )
            }
        } catch (ex: GeneralSecurityException) {
            AttestationVerifyResult.Invalid(ex.message ?: "Attestation verification failed.")
        } finally {
            passChars.fill('\u0000')
            derivedKey?.fill(0)
        }
    }

    fun runInMemorySelfTest(): AttestationVerifyResult {
        val samplePayload = "MusicTheoryMaster|OfflineScorePayload|ChoraleCMaj".toByteArray(Charsets.UTF_8)
        val ephemSecret = "Attest-SelfTest-Key16!".toCharArray()
        return try {
            val signed = issueAttestation(samplePayload, String(ephemSecret))
            when (signed) {
                is AttestationSignResult.Failure -> AttestationVerifyResult.Invalid(signed.reason)
                is AttestationSignResult.Success -> verifyAttestation(samplePayload, signed.report.receiptToken, String(ephemSecret))
            }
        } finally {
            ephemSecret.fill('\u0000')
        }
    }

    private fun deriveKey(passChars: CharArray, salt: ByteArray, iterations: Int): ByteArray {
        val spec = PBEKeySpec(passChars, salt, iterations, 256)
        return try {
            SecretKeyFactory.getInstance(KDF_ALGORITHM).generateSecret(spec).encoded
        } finally {
            spec.clearPassword()
        }
    }

    private fun computeHmac(keyBytes: ByteArray, message: ByteArray): ByteArray {
        val mac = Mac.getInstance(HMAC_ALGORITHM)
        mac.init(SecretKeySpec(keyBytes, HMAC_ALGORITHM))
        return mac.doFinal(message)
    }

    private fun toHex(bytes: ByteArray): String =
        bytes.joinToString("") { b -> String.format(Locale.ROOT, "%02x", b.toInt() and 0xFF) }

    private fun hexToBytes(hex: String): ByteArray? {
        if (hex.length % 2 != 0) return null
        val out = ByteArray(hex.length / 2)
        for (i in out.indices) {
            val hi = Character.digit(hex[i * 2], 16)
            val lo = Character.digit(hex[i * 2 + 1], 16)
            if (hi < 0 || lo < 0) return null
            out[i] = ((hi shl 4) or lo).toByte()
        }
        return out
    }
}
