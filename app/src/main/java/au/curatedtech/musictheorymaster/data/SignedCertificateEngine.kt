package au.curatedtech.musictheorymaster.data

import java.security.MessageDigest
import java.security.SecureRandom
import java.time.LocalDate
import java.util.Base64
import javax.crypto.Mac
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec
import javax.crypto.spec.SecretKeySpec

data class SignedMilestoneClaims(
    val learnerName: String,
    val xpTotal: Int,
    val streakDays: Int,
    val completedUnits: Int,
    val issuedDateIso: String,
)

sealed interface CertificateVerifyResult {
    data class Valid(val claims: SignedMilestoneClaims) : CertificateVerifyResult
    data class Invalid(val reason: String) : CertificateVerifyResult
}

/**
 * Offline PBKDF2-HMAC-SHA256 + HMAC-SHA256 signed milestone certificate issuer & verifier.
 * Zero secret storage, zero network calls, bounded payload codecs, and constant-time MAC check.
 */
object SignedCertificateEngine {

    const val CERT_HEADER = "MTM-CERT-V1"
    const val MIN_SECRET_LEN = 6
    const val MAX_SECRET_LEN = 64
    const val MAX_TOKEN_BYTES = 2_048
    const val KDF_ALGORITHM = "PBKDF2WithHmacSHA256"
    const val MAC_ALGORITHM = "HmacSHA256"
    const val KDF_ITERATIONS = 120_000
    const val SALT_BYTES = 16
    const val KEY_BITS = 256
    const val HMAC_BYTES = 32

    private val secureRandom = SecureRandom()
    private val urlEncoder = Base64.getUrlEncoder().withoutPadding()
    private val urlDecoder = Base64.getUrlDecoder()

    fun isValidSecret(secret: String): Boolean =
        secret.length in MIN_SECRET_LEN..MAX_SECRET_LEN && secret.any { !it.isWhitespace() }

    private fun sanitizeField(raw: String, maxLen: Int, fallback: String): String {
        val sb = StringBuilder(maxLen)
        for (ch in raw) {
            val code = ch.code
            val isBidi = code in 0x202A..0x202E || code in 0x2066..0x2069 || code == 0x200E || code == 0x200F
            if (!isBidi && code >= 0x20 && code != 0x7F && ch != '|') {
                sb.append(ch)
                if (sb.length >= maxLen) break
            }
        }
        return sb.toString().trim().ifEmpty { fallback }
    }

    fun issueToken(
        progress: UserProgress,
        studioSecret: String,
        issuedDateIso: String = LocalDate.now().toString(),
    ): Result<String> {
        if (!isValidSecret(studioSecret)) {
            return Result.failure(
                IllegalArgumentException("Studio passphrase must be $MIN_SECRET_LEN–$MAX_SECRET_LEN non-empty characters."),
            )
        }
        val cleanName = sanitizeField(progress.learnerDisplayName, 40, "Learner")
        val cleanDate = sanitizeField(issuedDateIso, 24, LocalDate.now().toString())
        val safeXp = progress.xpTotal.coerceIn(0, 10_000_000)
        val safeStreak = progress.streakDays.coerceIn(0, 100_000)
        val safeUnits = progress.completedLessonIds.size.coerceIn(0, 500)

        val payloadRaw = "$cleanName|$safeXp|$safeStreak|$safeUnits|$cleanDate"
        val payloadB64 = urlEncoder.encodeToString(payloadRaw.toByteArray(Charsets.UTF_8))
        val salt = ByteArray(SALT_BYTES).also { secureRandom.nextBytes(it) }
        val saltB64 = urlEncoder.encodeToString(salt)

        val secretChars = studioSecret.toCharArray()
        var derivedKey: ByteArray? = null
        return runCatching {
            derivedKey = deriveMacKey(secretChars, salt)
            val signingInput = "$payloadB64|$saltB64".toByteArray(Charsets.UTF_8)
            val macBytes = computeHmac(derivedKey!!, signingInput)
            val hmacB64 = urlEncoder.encodeToString(macBytes)
            val token = "$CERT_HEADER|$payloadB64|$saltB64|$hmacB64"
            require(token.toByteArray(Charsets.UTF_8).size <= MAX_TOKEN_BYTES) {
                "Signed certificate token exceeds $MAX_TOKEN_BYTES bytes."
            }
            token
        }.also {
            secretChars.fill('\u0000')
            derivedKey?.fill(0)
        }
    }

    fun verifyToken(
        rawToken: String,
        studioSecret: String,
    ): CertificateVerifyResult {
        val trimmed = rawToken.trim()
        if (trimmed.isEmpty()) {
            return CertificateVerifyResult.Invalid("Certificate token is empty.")
        }
        if (trimmed.toByteArray(Charsets.UTF_8).size > MAX_TOKEN_BYTES) {
            return CertificateVerifyResult.Invalid("Certificate token exceeds $MAX_TOKEN_BYTES-byte safety limit.")
        }
        if (!isValidSecret(studioSecret)) {
            return CertificateVerifyResult.Invalid("Passphrase must be $MIN_SECRET_LEN–$MAX_SECRET_LEN characters.")
        }
        val parts = trimmed.split('|')
        if (parts.size != 4 || parts[0] != CERT_HEADER) {
            return CertificateVerifyResult.Invalid("Invalid certificate format header.")
        }

        val payloadBytes = runCatching { urlDecoder.decode(parts[1]) }.getOrNull()
            ?: return CertificateVerifyResult.Invalid("Malformed certificate payload encoding.")
        val salt = runCatching { urlDecoder.decode(parts[2]) }.getOrNull()
            ?: return CertificateVerifyResult.Invalid("Malformed certificate salt encoding.")
        val providedHmac = runCatching { urlDecoder.decode(parts[3]) }.getOrNull()
            ?: return CertificateVerifyResult.Invalid("Malformed certificate signature encoding.")

        if (salt.size != SALT_BYTES || providedHmac.size != HMAC_BYTES) {
            return CertificateVerifyResult.Invalid("Invalid certificate cryptographic parameter length.")
        }

        if (urlEncoder.encodeToString(providedHmac) != parts[3] || urlEncoder.encodeToString(salt) != parts[2]) {
            return CertificateVerifyResult.Invalid("Non-canonical Base64URL encoding rejected.")
        }

        val secretChars = studioSecret.toCharArray()
        var derivedKey: ByteArray? = null
        val validMac = try {
            derivedKey = deriveMacKey(secretChars, salt)
            val signingInput = "${parts[1]}|${parts[2]}".toByteArray(Charsets.UTF_8)
            val expectedHmac = computeHmac(derivedKey, signingInput)
            MessageDigest.isEqual(providedHmac, expectedHmac)
        } finally {
            secretChars.fill('\u0000')
            derivedKey?.fill(0)
        }

        if (!validMac) {
            return CertificateVerifyResult.Invalid("Invalid or tampered signature for this passphrase.")
        }

        val claimParts = String(payloadBytes, Charsets.UTF_8).split('|')
        if (claimParts.size != 5) {
            return CertificateVerifyResult.Invalid("Malformed certificate claims structure.")
        }
        val xp = claimParts[1].toIntOrNull()?.coerceIn(0, 10_000_000)
            ?: return CertificateVerifyResult.Invalid("Invalid XP claim.")
        val streak = claimParts[2].toIntOrNull()?.coerceIn(0, 100_000)
            ?: return CertificateVerifyResult.Invalid("Invalid streak claim.")
        val units = claimParts[3].toIntOrNull()?.coerceIn(0, 500)
            ?: return CertificateVerifyResult.Invalid("Invalid completed units claim.")

        return CertificateVerifyResult.Valid(
            SignedMilestoneClaims(
                learnerName = sanitizeField(claimParts[0], 40, "Learner"),
                xpTotal = xp,
                streakDays = streak,
                completedUnits = units,
                issuedDateIso = sanitizeField(claimParts[4], 24, ""),
            ),
        )
    }

    private fun deriveMacKey(secretChars: CharArray, salt: ByteArray): ByteArray {
        val factory = SecretKeyFactory.getInstance(KDF_ALGORITHM)
        val spec = PBEKeySpec(secretChars, salt, KDF_ITERATIONS, KEY_BITS)
        return try {
            factory.generateSecret(spec).encoded
        } finally {
            spec.clearPassword()
        }
    }

    private fun computeHmac(keyBytes: ByteArray, data: ByteArray): ByteArray {
        val mac = Mac.getInstance(MAC_ALGORITHM)
        mac.init(SecretKeySpec(keyBytes, MAC_ALGORITHM))
        return mac.doFinal(data)
    }
}
