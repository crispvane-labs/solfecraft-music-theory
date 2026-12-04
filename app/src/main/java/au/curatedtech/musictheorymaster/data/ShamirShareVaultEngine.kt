package au.curatedtech.musictheorymaster.data

import java.security.MessageDigest
import java.security.SecureRandom
import java.util.Locale

enum class ShamirThresholdScheme(
    val id: String,
    val label: String,
    val thresholdK: Int,
    val totalSharesN: Int,
) {
    TwoOfThree("2of3", "2-of-3", 2, 3),
    ThreeOfFive("3of5", "3-of-5", 3, 5),
}

data class ShamirShareToken(
    val indexX: Int,
    val thresholdK: Int,
    val totalN: Int,
    val payloadByteLen: Int,
    val checksumHex: String,
    val tokenString: String,
)

sealed interface ShamirSplitResult {
    data class Success(
        val scheme: ShamirThresholdScheme,
        val shares: List<ShamirShareToken>,
        val secretSha256PrefixHex: String,
        val summaryLine: String,
    ) : ShamirSplitResult

    data class Failure(val reason: String) : ShamirSplitResult
}

sealed interface ShamirCombineResult {
    data class Success(
        val recoveredSecret: String,
        val secretSha256PrefixHex: String,
        val sharesUsed: Int,
        val summaryLine: String,
    ) : ShamirCombineResult

    data class Failure(val reason: String) : ShamirCombineResult
}

/**
 * Pure-Kotlin offline Shamir Threshold Secret Sharing over `GF(256)` (`AES polynomial 0x11B`).
 * Splits an 8–128 byte secret into `2-of-3` or `3-of-5` tamper-checked `MTM_SHARE_V1` tokens,
 * validates share checksums with constant-time `MessageDigest.isEqual`, reconstructs in
 * volatile memory via Lagrange interpolation, and zeroes key/coefficient buffers in `finally`.
 */
object ShamirShareVaultEngine {

    const val FORMAT_VERSION = "MTM_SHARE_V1"
    const val MIN_SECRET_BYTES = 8
    const val MAX_SECRET_BYTES = 128
    const val MAX_SHARE_TOKEN_CHARS = 512
    private const val MAX_INPUT_LINES = 16

    private val secureRandom = SecureRandom()
    private val HEX_REGEX = Regex("^[0-9a-f]+$")

    private data class ParsedShare(
        val indexX: Int,
        val thresholdK: Int,
        val totalN: Int,
        val payloadLen: Int,
        val dataBytes: ByteArray,
    )

    fun gfMul(a: Int, b: Int): Int {
        var x = a and 0xFF
        var y = b and 0xFF
        var res = 0
        repeat(8) {
            if ((y and 1) != 0) res = res xor x
            val carry = (x and 0x80) != 0
            x = (x shl 1) and 0xFF
            if (carry) x = x xor 0x1B
            y = y ushr 1
        }
        return res and 0xFF
    }

    fun gfPow(base: Int, exponent: Int): Int {
        var res = 1
        var cur = base and 0xFF
        var exp = exponent
        while (exp > 0) {
            if ((exp and 1) != 0) res = gfMul(res, cur)
            cur = gfMul(cur, cur)
            exp = exp ushr 1
        }
        return res and 0xFF
    }

    fun gfInv(a: Int): Int {
        require((a and 0xFF) != 0) { "Zero has no multiplicative inverse in GF(256)." }
        return gfPow(a, 254)
    }

    fun splitSecret(
        secret: String,
        scheme: ShamirThresholdScheme,
    ): ShamirSplitResult {
        if (secret.trim().isEmpty()) {
            return ShamirSplitResult.Failure("Secret must not be blank.")
        }
        val secretBytes = secret.toByteArray(Charsets.UTF_8)
        val coeffs = ByteArray(scheme.thresholdK)
        return try {
            if (secretBytes.size !in MIN_SECRET_BYTES..MAX_SECRET_BYTES) {
                return ShamirSplitResult.Failure("Secret UTF-8 length must be $MIN_SECRET_BYTES–$MAX_SECRET_BYTES bytes.")
            }
            val k = scheme.thresholdK
            val n = scheme.totalSharesN
            val shareArrays = Array(n) { ByteArray(secretBytes.size) }

            for (byteIdx in secretBytes.indices) {
                secureRandom.nextBytes(coeffs)
                coeffs[0] = secretBytes[byteIdx]
                for (shareIdx in 0 until n) {
                    val x = shareIdx + 1
                    var y = 0
                    for (deg in (k - 1) downTo 0) {
                        y = gfMul(y, x) xor (coeffs[deg].toInt() and 0xFF)
                    }
                    shareArrays[shareIdx][byteIdx] = y.toByte()
                }
            }

            val secretDigestHex = sha256Hex(secretBytes).take(12)
            val tokens = shareArrays.mapIndexed { sIdx, bytes ->
                val x = sIdx + 1
                val dataHex = toHex(bytes)
                val headerPlusData = "$FORMAT_VERSION|$k|$n|$x|${secretBytes.size}|$dataHex"
                val checksumHex = sha256Hex(headerPlusData.toByteArray(Charsets.UTF_8)).take(16)
                bytes.fill(0)
                ShamirShareToken(
                    indexX = x,
                    thresholdK = k,
                    totalN = n,
                    payloadByteLen = secretBytes.size,
                    checksumHex = checksumHex,
                    tokenString = "$headerPlusData|$checksumHex",
                )
            }

            ShamirSplitResult.Success(
                scheme = scheme,
                shares = tokens,
                secretSha256PrefixHex = secretDigestHex,
                summaryLine = "Split ${secretBytes.size} B into ${scheme.label} shares (SHA-256 ${secretDigestHex.take(8)})",
            )
        } finally {
            secretBytes.fill(0)
            coeffs.fill(0)
        }
    }

    fun combineShares(shareTokens: List<String>): ShamirCombineResult {
        val cleanedLines = shareTokens.map { it.trim() }.filter { it.isNotEmpty() }.take(MAX_INPUT_LINES)
        if (cleanedLines.isEmpty()) {
            return ShamirCombineResult.Failure("Paste at least $2 shares (2-of-3) or 3 shares (3-of-5).".replace("$", ""))
        }

        val parsed = mutableListOf<ParsedShare>()
        var recoveredBytes: ByteArray? = null
        return try {
            for (line in cleanedLines) {
                if (line.length > MAX_SHARE_TOKEN_CHARS) {
                    return ShamirCombineResult.Failure("Share token exceeds $MAX_SHARE_TOKEN_CHARS-character bound.")
                }
                val parts = line.split('|')
                if (parts.size != 7) {
                    return ShamirCombineResult.Failure("Malformed share field count.")
                }
                if (parts[0] != FORMAT_VERSION) {
                    return ShamirCombineResult.Failure("Unsupported share version header.")
                }
                val k = parts[1].toIntOrNull() ?: return ShamirCombineResult.Failure("Invalid threshold k.")
                val n = parts[2].toIntOrNull() ?: return ShamirCombineResult.Failure("Invalid share count n.")
                val x = parts[3].toIntOrNull() ?: return ShamirCombineResult.Failure("Invalid share index x.")
                val len = parts[4].toIntOrNull() ?: return ShamirCombineResult.Failure("Invalid payload byte length.")
                val dataHex = parts[5].lowercase(Locale.ROOT)
                val tagHex = parts[6].lowercase(Locale.ROOT)

                if (k !in 2..5 || n !in k..10 || x !in 1..n || len !in MIN_SECRET_BYTES..MAX_SECRET_BYTES) {
                    return ShamirCombineResult.Failure("Share metadata outside policy bounds.")
                }
                if (dataHex.length != len * 2 || !HEX_REGEX.matches(dataHex)) {
                    return ShamirCombineResult.Failure("Corrupted share payload hex encoding.")
                }
                if (tagHex.length != 16 || !HEX_REGEX.matches(tagHex)) {
                    return ShamirCombineResult.Failure("Corrupted share SHA-256 checksum.")
                }

                val expectedChecksumBytes = hexToBytes(tagHex) ?: return ShamirCombineResult.Failure("Invalid checksum bytes.")
                val canonical = "$FORMAT_VERSION|$k|$n|$x|$len|$dataHex"
                val actualChecksumBytes = sha256Bytes(canonical.toByteArray(Charsets.UTF_8)).copyOf(8)
                if (!MessageDigest.isEqual(actualChecksumBytes, expectedChecksumBytes)) {
                    return ShamirCombineResult.Failure("Share #$x failed constant-time SHA-256 tamper check.")
                }

                val rawBytes = hexToBytes(dataHex) ?: return ShamirCombineResult.Failure("Malformed share bytes.")
                parsed += ParsedShare(x, k, n, len, rawBytes)
            }

            val ref = parsed.first()
            if (parsed.any { it.thresholdK != ref.thresholdK || it.totalN != ref.totalN || it.payloadLen != ref.payloadLen }) {
                return ShamirCombineResult.Failure("Mismatched share metadata (k, n, or payload length differs).")
            }
            if (parsed.map { it.indexX }.toSet().size != parsed.size) {
                return ShamirCombineResult.Failure("Duplicate share index detected; supply distinct shares.")
            }
            if (parsed.size < ref.thresholdK) {
                return ShamirCombineResult.Failure("Need at least ${ref.thresholdK} distinct valid shares (only ${parsed.size} provided).")
            }

            val selected = parsed.take(ref.thresholdK)
            val k = ref.thresholdK
            val xs = IntArray(k) { i -> selected[i].indexX }
            val weights = IntArray(k)
            for (i in 0 until k) {
                var num = 1
                var den = 1
                for (j in 0 until k) {
                    if (i != j) {
                        num = gfMul(num, xs[j])
                        den = gfMul(den, xs[i] xor xs[j])
                    }
                }
                weights[i] = gfMul(num, gfInv(den))
            }

            recoveredBytes = ByteArray(ref.payloadLen)
            for (byteIdx in 0 until ref.payloadLen) {
                var acc = 0
                for (i in 0 until k) {
                    val shareY = selected[i].dataBytes[byteIdx].toInt() and 0xFF
                    acc = acc xor gfMul(shareY, weights[i])
                }
                recoveredBytes[byteIdx] = acc.toByte()
            }

            val recoveredStr = String(recoveredBytes, Charsets.UTF_8)
            val digestPrefix = sha256Hex(recoveredBytes).take(12)
            ShamirCombineResult.Success(
                recoveredSecret = recoveredStr,
                secretSha256PrefixHex = digestPrefix,
                sharesUsed = k,
                summaryLine = "Reconstructed ${recoveredBytes.size} B from $k/${ref.totalN} shares (SHA-256 ${digestPrefix.take(8)})",
            )
        } finally {
            parsed.forEach { it.dataBytes.fill(0) }
            recoveredBytes?.fill(0)
        }
    }

    fun runInMemorySelfTest(): ShamirCombineResult {
        val ephemSecret = "TempoVault-Shamir-GF256-OK17!".toCharArray()
        return try {
            val secretStr = String(ephemSecret)
            val split = splitSecret(secretStr, ShamirThresholdScheme.TwoOfThree)
            when (split) {
                is ShamirSplitResult.Failure -> ShamirCombineResult.Failure(split.reason)
                is ShamirSplitResult.Success -> {
                    val subset = listOf(split.shares[0].tokenString, split.shares[2].tokenString)
                    val combined = combineShares(subset)
                    if (combined is ShamirCombineResult.Success && combined.recoveredSecret == secretStr) {
                        combined
                    } else {
                        ShamirCombineResult.Failure("Shamir GF(256) self-test mismatch.")
                    }
                }
            }
        } finally {
            ephemSecret.fill('\u0000')
        }
    }

    private fun sha256Bytes(bytes: ByteArray): ByteArray =
        MessageDigest.getInstance("SHA-256").digest(bytes)

    private fun sha256Hex(bytes: ByteArray): String = toHex(sha256Bytes(bytes))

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
