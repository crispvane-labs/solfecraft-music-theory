package au.curatedtech.musictheorymaster.data

import java.security.MessageDigest
import java.security.SecureRandom
import java.util.Base64
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

data class StudioPinRecord(
    val saltB64: String,
    val hashB64: String,
    val failedAttempts: Int = 0,
    val lockoutUntilEpochMs: Long = 0L,
)

data class StudioPinStatus(
    val isEnabled: Boolean = false,
    val failedAttempts: Int = 0,
    val lockoutUntilEpochMs: Long = 0L,
)

sealed interface PinVerifyOutcome {
    data object Success : PinVerifyOutcome
    data class WrongPin(val remainingBeforeLockout: Int, val lockoutSeconds: Int) : PinVerifyOutcome
    data class LockedOut(val secondsRemaining: Int) : PinVerifyOutcome
    data class InvalidFormat(val reason: String) : PinVerifyOutcome
}

data class SecurityAuditEntry(
    val timestampIso: String,
    val category: String,
    val summary: String,
    val prevHashHex: String,
    val entryHashHex: String,
)

data class SecurityAuditSnapshot(
    val entries: List<SecurityAuditEntry> = emptyList(),
    val chainVerified: Boolean = true,
)

/**
 * Offline PBKDF2-HMAC-SHA256 studio PIN authenticator and SHA-256 hash-chained audit log.
 * Zero plaintext PIN storage, constant-time digest comparison, exponential lockout, and bounded codecs.
 */
object StudioSecurityLockEngine {

    const val MIN_PIN_LEN = 4
    const val MAX_PIN_LEN = 6
    const val KDF_ALGORITHM = "PBKDF2WithHmacSHA256"
    const val KDF_ITERATIONS = 120_000
    const val SALT_BYTES = 16
    const val HASH_BITS = 256
    const val MAX_FAILED_BEFORE_LOCKOUT = 3
    const val BASE_LOCKOUT_MS = 30_000L
    const val MAX_LOCKOUT_MS = 300_000L
    const val MAX_PIN_RECORD_BYTES = 1_024

    const val MAX_AUDIT_ENTRIES = 50
    const val MAX_AUDIT_BYTES = 32_768
    val GENESIS_HASH: String = "0".repeat(64)

    private const val PIN_HEADER = "MTM_PIN_V1"
    private const val AUDIT_HEADER = "MTM_AUDIT_V1"
    private val secureRandom = SecureRandom()
    private val urlEncoder = Base64.getUrlEncoder().withoutPadding()
    private val urlDecoder = Base64.getUrlDecoder()

    fun isValidPinFormat(pin: String): Boolean =
        pin.length in MIN_PIN_LEN..MAX_PIN_LEN && pin.all { it in '0'..'9' }

    fun createPinRecord(pin: String): Result<StudioPinRecord> {
        if (!isValidPinFormat(pin)) {
            return Result.failure(
                IllegalArgumentException("PIN must be $MIN_PIN_LEN–$MAX_PIN_LEN numeric digits."),
            )
        }
        val salt = ByteArray(SALT_BYTES).also { secureRandom.nextBytes(it) }
        val chars = pin.toCharArray()
        var derived: ByteArray? = null
        return runCatching {
            derived = derivePinDigest(chars, salt)
            StudioPinRecord(
                saltB64 = urlEncoder.encodeToString(salt),
                hashB64 = urlEncoder.encodeToString(derived),
                failedAttempts = 0,
                lockoutUntilEpochMs = 0L,
            )
        }.also {
            chars.fill('\u0000')
            derived?.fill(0)
        }
    }

    fun verifyPin(
        record: StudioPinRecord,
        candidatePin: String,
        nowEpochMs: Long = System.currentTimeMillis(),
    ): Pair<PinVerifyOutcome, StudioPinRecord> {
        if (record.lockoutUntilEpochMs > nowEpochMs) {
            val remainingSec = ((record.lockoutUntilEpochMs - nowEpochMs + 999L) / 1000L)
                .toInt()
                .coerceAtLeast(1)
            return PinVerifyOutcome.LockedOut(remainingSec) to record
        }
        if (!isValidPinFormat(candidatePin)) {
            return PinVerifyOutcome.InvalidFormat("Enter $MIN_PIN_LEN–$MAX_PIN_LEN digits.") to record
        }

        val salt = runCatching { urlDecoder.decode(record.saltB64) }.getOrNull()
        val expectedHash = runCatching { urlDecoder.decode(record.hashB64) }.getOrNull()
        if (salt == null || expectedHash == null || salt.size != SALT_BYTES || expectedHash.size != HASH_BITS / 8) {
            return PinVerifyOutcome.InvalidFormat("Corrupt stored PIN record.") to record
        }

        val chars = candidatePin.toCharArray()
        var candidateHash: ByteArray? = null
        val matches = try {
            candidateHash = derivePinDigest(chars, salt)
            MessageDigest.isEqual(candidateHash, expectedHash)
        } finally {
            chars.fill('\u0000')
            candidateHash?.fill(0)
        }

        if (matches) {
            return PinVerifyOutcome.Success to record.copy(failedAttempts = 0, lockoutUntilEpochMs = 0L)
        }

        val nextFails = record.failedAttempts.coerceAtLeast(0) + 1
        return if (nextFails >= MAX_FAILED_BEFORE_LOCKOUT) {
            val exponent = (nextFails - MAX_FAILED_BEFORE_LOCKOUT).coerceIn(0, 6)
            val lockMs = (BASE_LOCKOUT_MS shl exponent).coerceAtMost(MAX_LOCKOUT_MS)
            val lockSec = (lockMs / 1000L).toInt().coerceAtLeast(1)
            val updated = record.copy(
                failedAttempts = nextFails,
                lockoutUntilEpochMs = nowEpochMs + lockMs,
            )
            PinVerifyOutcome.WrongPin(remainingBeforeLockout = 0, lockoutSeconds = lockSec) to updated
        } else {
            val left = MAX_FAILED_BEFORE_LOCKOUT - nextFails
            val updated = record.copy(failedAttempts = nextFails, lockoutUntilEpochMs = 0L)
            PinVerifyOutcome.WrongPin(remainingBeforeLockout = left, lockoutSeconds = 0) to updated
        }
    }

    fun encodePinRecord(record: StudioPinRecord): String =
        "$PIN_HEADER|${record.saltB64}|${record.hashB64}|${record.failedAttempts.coerceAtLeast(0)}|${record.lockoutUntilEpochMs.coerceAtLeast(0L)}"

    fun decodePinRecord(raw: String?): StudioPinRecord? {
        if (raw.isNullOrBlank() || raw.toByteArray(Charsets.UTF_8).size > MAX_PIN_RECORD_BYTES) return null
        val parts = raw.trim().split('|')
        if (parts.size != 5 || parts[0] != PIN_HEADER) return null
        val salt = runCatching { urlDecoder.decode(parts[1]) }.getOrNull() ?: return null
        val hash = runCatching { urlDecoder.decode(parts[2]) }.getOrNull() ?: return null
        if (salt.size != SALT_BYTES || hash.size != HASH_BITS / 8) return null
        val fails = parts[3].toIntOrNull()?.coerceAtLeast(0) ?: return null
        val lockout = parts[4].toLongOrNull()?.coerceAtLeast(0L) ?: return null
        return StudioPinRecord(
            saltB64 = parts[1],
            hashB64 = parts[2],
            failedAttempts = fails,
            lockoutUntilEpochMs = lockout,
        )
    }

    fun appendAuditEntry(
        existing: List<SecurityAuditEntry>,
        timestampIso: String,
        category: String,
        summary: String,
    ): List<SecurityAuditEntry> {
        val cleanTs = sanitizeField(timestampIso, 32, "1970-01-01T00:00:00Z")
        val cleanCat = sanitizeField(category, 24, "STUDIO")
        val cleanSum = sanitizeField(summary, 96, "Studio event")
        val prevHash = existing.lastOrNull()?.entryHashHex?.takeIf(::isHex64) ?: GENESIS_HASH
        val entryHash = computeEntryHash(cleanTs, cleanCat, cleanSum, prevHash)
        val entry = SecurityAuditEntry(
            timestampIso = cleanTs,
            category = cleanCat,
            summary = cleanSum,
            prevHashHex = prevHash,
            entryHashHex = entryHash,
        )
        return (existing + entry).takeLast(MAX_AUDIT_ENTRIES)
    }

    fun verifyAuditChain(entries: List<SecurityAuditEntry>): Boolean {
        if (entries.size > MAX_AUDIT_ENTRIES) return false
        if (entries.isEmpty()) return true
        for (idx in entries.indices) {
            val e = entries[idx]
            if (!isHex64(e.prevHashHex) || !isHex64(e.entryHashHex)) return false
            if (idx > 0 && e.prevHashHex != entries[idx - 1].entryHashHex) return false
            val expected = computeEntryHash(e.timestampIso, e.category, e.summary, e.prevHashHex)
            if (e.entryHashHex != expected) return false
        }
        return true
    }

    fun encodeAuditLog(entries: List<SecurityAuditEntry>): String {
        val bounded = entries.takeLast(MAX_AUDIT_ENTRIES).toMutableList()
        while (bounded.isNotEmpty()) {
            val text = formatAuditLines(bounded)
            if (text.toByteArray(Charsets.UTF_8).size <= MAX_AUDIT_BYTES || bounded.size <= 1) {
                return text
            }
            bounded.removeAt(0)
        }
        return formatAuditLines(bounded)
    }

    fun decodeAuditLog(raw: String?): List<SecurityAuditEntry>? {
        if (raw.isNullOrBlank()) return emptyList()
        if (raw.toByteArray(Charsets.UTF_8).size > MAX_AUDIT_BYTES) return null
        val lines = raw.lineSequence().map { it.trim() }.filter { it.isNotEmpty() }.toList()
        if (lines.isEmpty() || lines.first() != AUDIT_HEADER) return null
        val out = mutableListOf<SecurityAuditEntry>()
        for (line in lines.drop(1)) {
            if (out.size >= MAX_AUDIT_ENTRIES) break
            val parts = line.split('|')
            if (parts.size != 5) return null
            val ts = runCatching { String(urlDecoder.decode(parts[0]), Charsets.UTF_8) }.getOrNull() ?: return null
            val cat = runCatching { String(urlDecoder.decode(parts[1]), Charsets.UTF_8) }.getOrNull() ?: return null
            val sum = runCatching { String(urlDecoder.decode(parts[2]), Charsets.UTF_8) }.getOrNull() ?: return null
            if (!isHex64(parts[3]) || !isHex64(parts[4])) return null
            out += SecurityAuditEntry(
                timestampIso = ts,
                category = cat,
                summary = sum,
                prevHashHex = parts[3],
                entryHashHex = parts[4],
            )
        }
        return out
    }

    private fun derivePinDigest(chars: CharArray, salt: ByteArray): ByteArray {
        val factory = SecretKeyFactory.getInstance(KDF_ALGORITHM)
        val spec = PBEKeySpec(chars, salt, KDF_ITERATIONS, HASH_BITS)
        return try {
            factory.generateSecret(spec).encoded
        } finally {
            spec.clearPassword()
        }
    }

    private fun computeEntryHash(
        timestampIso: String,
        category: String,
        summary: String,
        prevHashHex: String,
    ): String {
        val payload = "$timestampIso|$category|$summary|$prevHashHex"
        val digest = MessageDigest.getInstance("SHA-256").digest(payload.toByteArray(Charsets.UTF_8))
        return digest.joinToString("") { "%02x".format(it) }
    }

    private fun formatAuditLines(entries: List<SecurityAuditEntry>): String = buildString(2048) {
        append(AUDIT_HEADER).append('\n')
        entries.forEach { e ->
            append(urlEncoder.encodeToString(e.timestampIso.toByteArray(Charsets.UTF_8))).append('|')
            append(urlEncoder.encodeToString(e.category.toByteArray(Charsets.UTF_8))).append('|')
            append(urlEncoder.encodeToString(e.summary.toByteArray(Charsets.UTF_8))).append('|')
            append(e.prevHashHex).append('|')
            append(e.entryHashHex).append('\n')
        }
    }

    private fun isHex64(value: String): Boolean =
        value.length == 64 && value.all { it in '0'..'9' || it in 'a'..'f' }

    private fun sanitizeField(raw: String, maxLen: Int, fallback: String): String {
        val clean = buildString {
            raw.forEach { ch ->
                val code = ch.code
                val isBidi = code in 0x202A..0x202E || code in 0x2066..0x2069 || code == 0x200E || code == 0x200F
                if (!isBidi && code >= 0x20 && ch != '|') {
                    append(ch)
                }
            }
        }.replace(Regex("\\s+"), " ").trim().take(maxLen)
        return clean.ifEmpty { fallback }
    }
}
