package au.curatedtech.musictheorymaster.data

import java.io.ByteArrayOutputStream
import java.io.InputStream
import java.security.GeneralSecurityException
import java.security.SecureRandom
import java.util.Base64
import javax.crypto.AEADBadTagException
import javax.crypto.Cipher
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.PBEKeySpec
import javax.crypto.spec.SecretKeySpec

sealed class EncryptedBackupDecodeResult {
    data class Success(
        val plaintextJson: String,
        val iterations: Int,
    ) : EncryptedBackupDecodeResult()

    data class Failure(
        val reason: String,
    ) : EncryptedBackupDecodeResult()
}

/**
 * Pure-Kotlin passphrase-encrypted offline backup codec (`PBKDF2WithHmacSHA256` + `AES/GCM/NoPadding`).
 * Avoids `org.json.JSONObject` so identical parsing runs in both Android instrumentation and JVM unit tests,
 * enforces KDF iteration bounds against CPU exhaustion, and binds header metadata via GCM AAD.
 */
object EncryptedBackupCodec {

    const val MAGIC_FORMAT = "MTM_ENC_V1"
    const val KDF_ALGORITHM = "PBKDF2WithHmacSHA256"
    const val DEFAULT_KDF_ITERATIONS = 120_000
    const val MIN_KDF_ITERATIONS = 100_000
    const val MAX_KDF_ITERATIONS = 500_000
    const val MIN_PASSPHRASE_LENGTH = 8
    const val MAX_PASSPHRASE_LENGTH = 128
    const val SALT_BYTES = 16
    const val IV_BYTES = 12
    const val KEY_BITS = 256
    const val GCM_TAG_BITS = 128
    const val MAX_ENCRYPTED_BYTES = 393_216

    private val secureRandom = SecureRandom()

    fun encryptJson(
        plainJson: String,
        passphrase: String,
        iterations: Int = DEFAULT_KDF_ITERATIONS,
    ): Result<String> {
        if (passphrase.length !in MIN_PASSPHRASE_LENGTH..MAX_PASSPHRASE_LENGTH) {
            return Result.failure(
                IllegalArgumentException("Passphrase must be $MIN_PASSPHRASE_LENGTH–$MAX_PASSPHRASE_LENGTH characters."),
            )
        }
        if (iterations !in MIN_KDF_ITERATIONS..MAX_KDF_ITERATIONS) {
            return Result.failure(
                IllegalArgumentException("KDF iterations must be within $MIN_KDF_ITERATIONS..$MAX_KDF_ITERATIONS."),
            )
        }
        val plainBytes = plainJson.toByteArray(Charsets.UTF_8)
        if (plainBytes.isEmpty() || plainBytes.size > ProgressBackupCodec.MAX_BACKUP_BYTES) {
            return Result.failure(IllegalArgumentException("Plaintext backup exceeds safety bounds."))
        }

        val salt = ByteArray(SALT_BYTES).also { secureRandom.nextBytes(it) }
        val iv = ByteArray(IV_BYTES).also { secureRandom.nextBytes(it) }
        val chars = passphrase.toCharArray()
        var derivedKey: ByteArray? = null
        return try {
            derivedKey = deriveAesKey(chars, salt, iterations)
            val cipher = Cipher.getInstance("AES/GCM/NoPadding")
            val keySpec = SecretKeySpec(derivedKey, "AES")
            cipher.init(Cipher.ENCRYPT_MODE, keySpec, GCMParameterSpec(GCM_TAG_BITS, iv))
            cipher.updateAAD("$MAGIC_FORMAT|$iterations".toByteArray(Charsets.UTF_8))
            val ciphertext = cipher.doFinal(plainBytes)

            val b64 = Base64.getEncoder()
            val envelope = buildString(ciphertext.size * 2) {
                append("{\n")
                append("  \"format\": \"").append(MAGIC_FORMAT).append("\",\n")
                append("  \"kdf\": \"").append(KDF_ALGORITHM).append("\",\n")
                append("  \"iterations\": ").append(iterations).append(",\n")
                append("  \"salt_b64\": \"").append(b64.encodeToString(salt)).append("\",\n")
                append("  \"iv_b64\": \"").append(b64.encodeToString(iv)).append("\",\n")
                append("  \"ciphertext_b64\": \"").append(b64.encodeToString(ciphertext)).append("\"\n")
                append("}")
            }
            if (envelope.toByteArray(Charsets.UTF_8).size > MAX_ENCRYPTED_BYTES) {
                Result.failure(IllegalArgumentException("Encrypted backup exceeds maximum file size."))
            } else {
                Result.success(envelope)
            }
        } catch (ex: GeneralSecurityException) {
            Result.failure(ex)
        } finally {
            chars.fill('\u0000')
            derivedKey?.fill(0)
        }
    }

    fun decryptToJson(
        rawEnvelope: String,
        passphrase: String,
    ): EncryptedBackupDecodeResult {
        if (passphrase.length !in MIN_PASSPHRASE_LENGTH..MAX_PASSPHRASE_LENGTH) {
            return EncryptedBackupDecodeResult.Failure(
                "Passphrase must be $MIN_PASSPHRASE_LENGTH–$MAX_PASSPHRASE_LENGTH characters.",
            )
        }
        val rawBytes = rawEnvelope.toByteArray(Charsets.UTF_8)
        if (rawBytes.isEmpty() || rawBytes.size > MAX_ENCRYPTED_BYTES) {
            return EncryptedBackupDecodeResult.Failure("Encrypted backup file is empty or too large.")
        }

        val fields = parseFlatJsonObject(rawEnvelope)
            ?: return EncryptedBackupDecodeResult.Failure("Unrecognized encrypted backup envelope.")

        val format = fields["format"] as? String
        if (format != MAGIC_FORMAT) {
            return EncryptedBackupDecodeResult.Failure("Unsupported encrypted backup format.")
        }
        val kdf = fields["kdf"] as? String
        if (kdf != KDF_ALGORITHM) {
            return EncryptedBackupDecodeResult.Failure("Unsupported key derivation algorithm.")
        }
        val iterationsLong = fields["iterations"] as? Long
            ?: return EncryptedBackupDecodeResult.Failure("Missing KDF iteration count.")
        if (iterationsLong !in MIN_KDF_ITERATIONS.toLong()..MAX_KDF_ITERATIONS.toLong()) {
            return EncryptedBackupDecodeResult.Failure(
                "Rejected encrypted backup: KDF iterations ($iterationsLong) outside safe policy bounds.",
            )
        }
        val iterations = iterationsLong.toInt()

        val saltB64 = fields["salt_b64"] as? String
        val ivB64 = fields["iv_b64"] as? String
        val ctB64 = fields["ciphertext_b64"] as? String
        if (saltB64.isNullOrBlank() || ivB64.isNullOrBlank() || ctB64.isNullOrBlank()) {
            return EncryptedBackupDecodeResult.Failure("Encrypted payload fields are incomplete.")
        }

        val decoder = Base64.getDecoder()
        val salt = runCatching { decoder.decode(saltB64) }.getOrNull()
            ?: return EncryptedBackupDecodeResult.Failure("Corrupted salt encoding.")
        val iv = runCatching { decoder.decode(ivB64) }.getOrNull()
            ?: return EncryptedBackupDecodeResult.Failure("Corrupted IV encoding.")
        val ciphertext = runCatching { decoder.decode(ctB64) }.getOrNull()
            ?: return EncryptedBackupDecodeResult.Failure("Corrupted ciphertext encoding.")

        if (salt.size != SALT_BYTES || iv.size != IV_BYTES || ciphertext.size <= 16) {
            return EncryptedBackupDecodeResult.Failure("Invalid cryptographic parameter dimensions.")
        }

        val chars = passphrase.toCharArray()
        var derivedKey: ByteArray? = null
        return try {
            derivedKey = deriveAesKey(chars, salt, iterations)
            val cipher = Cipher.getInstance("AES/GCM/NoPadding")
            val keySpec = SecretKeySpec(derivedKey, "AES")
            cipher.init(Cipher.DECRYPT_MODE, keySpec, GCMParameterSpec(GCM_TAG_BITS, iv))
            cipher.updateAAD("$MAGIC_FORMAT|$iterations".toByteArray(Charsets.UTF_8))
            val plaintextBytes = cipher.doFinal(ciphertext)
            if (plaintextBytes.size > ProgressBackupCodec.MAX_BACKUP_BYTES) {
                EncryptedBackupDecodeResult.Failure("Decrypted payload exceeds maximum size.")
            } else {
                EncryptedBackupDecodeResult.Success(
                    plaintextJson = String(plaintextBytes, Charsets.UTF_8),
                    iterations = iterations,
                )
            }
        } catch (_: AEADBadTagException) {
            EncryptedBackupDecodeResult.Failure("Decryption failed — check passphrase or file integrity.")
        } catch (_: GeneralSecurityException) {
            EncryptedBackupDecodeResult.Failure("Decryption failed — check passphrase or file integrity.")
        } finally {
            chars.fill('\u0000')
            derivedKey?.fill(0)
        }
    }

    fun readBoundedEncryptedUtf8(inputStream: InputStream): Result<String> {
        val out = ByteArrayOutputStream()
        val buf = ByteArray(8_192)
        var total = 0
        while (true) {
            val read = inputStream.read(buf)
            if (read <= 0) break
            total += read
            if (total > MAX_ENCRYPTED_BYTES) {
                return Result.failure(
                    IllegalArgumentException("Encrypted backup exceeds maximum size (${MAX_ENCRYPTED_BYTES / 1024} KB)."),
                )
            }
            out.write(buf, 0, read)
        }
        return Result.success(out.toString(Charsets.UTF_8.name()))
    }

    private fun deriveAesKey(chars: CharArray, salt: ByteArray, iterations: Int): ByteArray {
        val spec = PBEKeySpec(chars, salt, iterations, KEY_BITS)
        return try {
            SecretKeyFactory.getInstance(KDF_ALGORITHM).generateSecret(spec).encoded
        } finally {
            spec.clearPassword()
        }
    }

    private fun parseFlatJsonObject(src: String): Map<String, Any>? {
        var pos = 0
        fun skipWs() {
            while (pos < src.length && src[pos].isWhitespace()) pos++
        }
        fun parseString(): String? {
            skipWs()
            if (pos >= src.length || src[pos] != '"') return null
            pos++
            val sb = StringBuilder()
            while (pos < src.length) {
                val ch = src[pos++]
                when (ch) {
                    '"' -> return sb.toString()
                    '\\' -> {
                        if (pos >= src.length) return null
                        when (val esc = src[pos++]) {
                            '"', '\\', '/' -> sb.append(esc)
                            'n' -> sb.append('\n')
                            'r' -> sb.append('\r')
                            't' -> sb.append('\t')
                            else -> return null
                        }
                    }
                    else -> {
                        if (ch.code < 0x20) return null
                        sb.append(ch)
                    }
                }
            }
            return null
        }

        skipWs()
        if (pos >= src.length || src[pos] != '{') return null
        pos++
        val map = linkedMapOf<String, Any>()
        skipWs()
        if (pos < src.length && src[pos] == '}') {
            pos++
            skipWs()
            return if (pos == src.length) map else null
        }
        var count = 0
        while (pos < src.length) {
            count++
            if (count > 16) return null
            val key = parseString() ?: return null
            skipWs()
            if (pos >= src.length || src[pos] != ':') return null
            pos++
            skipWs()
            if (pos >= src.length) return null
            val value: Any = if (src[pos] == '"') {
                parseString() ?: return null
            } else {
                val start = pos
                if (src[pos] == '-') pos++
                while (pos < src.length && src[pos].isDigit()) pos++
                src.substring(start, pos).toLongOrNull() ?: return null
            }
            map[key] = value
            skipWs()
            if (pos >= src.length) return null
            when (src[pos++]) {
                ',' -> Unit
                '}' -> {
                    skipWs()
                    return if (pos == src.length) map else null
                }
                else -> return null
            }
        }
        return null
    }
}
