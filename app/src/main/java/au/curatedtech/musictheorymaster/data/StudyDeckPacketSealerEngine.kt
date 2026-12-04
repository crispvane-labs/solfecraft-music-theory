package au.curatedtech.musictheorymaster.data

import java.security.GeneralSecurityException
import java.security.MessageDigest
import java.security.SecureRandom
import java.util.Base64
import java.util.Locale
import javax.crypto.AEADBadTagException
import javax.crypto.Cipher
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.PBEKeySpec
import javax.crypto.spec.SecretKeySpec

sealed interface StudyDeckSealResult {
    data class Success(
        val packetJson: String,
        val deckTag: String,
        val iterations: Int,
        val digestPrefixHex: String,
        val byteSize: Int,
    ) : StudyDeckSealResult

    data class Failure(
        val reason: String,
        val piiFindings: List<PiiGateFinding> = emptyList(),
    ) : StudyDeckSealResult
}

sealed interface StudyDeckUnsealResult {
    data class Success(
        val deckTitle: String,
        val deckNotes: String,
        val deckTag: String,
        val iterations: Int,
        val digestPrefixHex: String,
    ) : StudyDeckUnsealResult

    data class Failure(val reason: String) : StudyDeckUnsealResult
}

data class StudyPacketSelfTestResult(
    val passed: Boolean,
    val digestPrefixHex: String,
    val summaryLine: String,
)

/**
 * Pure-Kotlin offline zero-knowledge encrypted study-deck packet sealer (`MTM_DECK_V1`).
 * Enforces mandatory pre-seal PII refusal, bounded `PBKDF2WithHmacSHA256` iterations (`100k..500k`),
 * `AES/GCM/NoPadding` with AAD metadata binding, inner SHA-256 verification, `<= 32 KB` packet cap,
 * and volatile buffer wiping inside `finally` blocks.
 */
object StudyDeckPacketSealerEngine {

    const val FORMAT_VERSION = "MTM_DECK_V1"
    const val KDF_ALGORITHM = "PBKDF2WithHmacSHA256"
    const val CIPHER_NAME = "AES-256-GCM"
    const val DEFAULT_ITERATIONS = 150_000
    const val MIN_ITERATIONS = 100_000
    const val MAX_ITERATIONS = 500_000
    const val MIN_PASSPHRASE_CHARS = 10
    const val MAX_PASSPHRASE_CHARS = 128
    const val MAX_PACKET_BYTES = 32_768
    private const val SALT_BYTES = 16
    private const val IV_BYTES = 12
    private const val KEY_BITS = 256
    private const val GCM_TAG_BITS = 128

    private val secureRandom = SecureRandom()

    // Linear-time bounded matchers preventing ReDoS
    private val EMAIL_REGEX = Regex("[A-Za-z0-9._%+-]{1,40}@[A-Za-z0-9.-]{1,40}\\.[A-Za-z]{2,10}")
    private val URL_REGEX = Regex("(?i)https?://")
    private val STREET_TOKEN_REGEX = Regex("(?i)\\b(?:street|road|avenue|lane|drive|postcode)\\b")
    private val LOCAL_PATH_REGEX = Regex("(?i)(?:/Users/|C:\\\\Users\\\\|/home/[A-Za-z0-9_.-]{1,32}/)")

    fun scanForPii(deckTitle: String, deckNotes: String): List<PiiGateFinding> {
        val findings = mutableListOf<PiiGateFinding>()
        listOf("Deck Title" to deckTitle, "Study Notes" to deckNotes).forEach { (field, value) ->
            if (EMAIL_REGEX.containsMatchIn(value)) {
                findings.add(PiiGateFinding(field, "Contains email address pattern", PiiGateSeverity.High))
            }
            if (URL_REGEX.containsMatchIn(value)) {
                findings.add(PiiGateFinding(field, "Contains external URL scheme", PiiGateSeverity.Medium))
            }
            if (STREET_TOKEN_REGEX.containsMatchIn(value)) {
                findings.add(PiiGateFinding(field, "Contains street/postal token", PiiGateSeverity.Medium))
            }
            if (LOCAL_PATH_REGEX.containsMatchIn(value)) {
                findings.add(PiiGateFinding(field, "Contains OS user home directory path", PiiGateSeverity.High))
            }
            if (hasLongNumericSequence(value)) {
                findings.add(PiiGateFinding(field, "Contains 8+ digit phone/ID number sequence", PiiGateSeverity.High))
            }
        }
        return findings
    }

    private fun hasLongNumericSequence(text: String): Boolean {
        var streak = 0
        for (ch in text) {
            if (ch in '0'..'9') {
                streak += 1
                if (streak >= 8) return true
            } else if (ch != '-' && ch != ' ') {
                streak = 0
            }
        }
        return false
    }

    fun sealDeck(
        deckTitle: String,
        deckNotes: String,
        passphrase: String,
        iterations: Int = DEFAULT_ITERATIONS,
    ): StudyDeckSealResult {
        val cleanTitle = deckTitle.trim()
        val cleanNotes = deckNotes.trim()
        if (cleanTitle.isEmpty() || cleanNotes.isEmpty()) {
            return StudyDeckSealResult.Failure("Deck title and study notes must not be empty.")
        }
        if (passphrase.length !in MIN_PASSPHRASE_CHARS..MAX_PASSPHRASE_CHARS) {
            return StudyDeckSealResult.Failure("Passphrase must be $MIN_PASSPHRASE_CHARS–$MAX_PASSPHRASE_CHARS characters.")
        }
        if (iterations !in MIN_ITERATIONS..MAX_ITERATIONS) {
            return StudyDeckSealResult.Failure("KDF iterations must remain within $MIN_ITERATIONS..$MAX_ITERATIONS.")
        }

        val pii = scanForPii(cleanTitle, cleanNotes)
        if (pii.isNotEmpty()) {
            return StudyDeckSealResult.Failure(
                reason = "Pre-seal PII gate blocked ${pii.size} finding(s): ${pii.first().field} (${pii.first().reason}).",
                piiFindings = pii,
            )
        }

        val canonicalRaw = "$cleanTitle\n$cleanNotes"
        val digestBytes = MessageDigest.getInstance("SHA-256").digest(canonicalRaw.toByteArray(Charsets.UTF_8))
        val digestHex = digestBytes.joinToString("") { b -> String.format(Locale.US, "%02x", b.toInt() and 0xFF) }
        val deckTag = "dk_${digestHex.take(12)}"

        val b64 = Base64.getEncoder()
        val payloadLine = listOf(
            b64.encodeToString(cleanTitle.toByteArray(Charsets.UTF_8)),
            b64.encodeToString(cleanNotes.toByteArray(Charsets.UTF_8)),
            digestHex,
        ).joinToString("|")

        val plainBytes = payloadLine.toByteArray(Charsets.UTF_8)
        if (plainBytes.size > MAX_PACKET_BYTES) {
            plainBytes.fill(0)
            return StudyDeckSealResult.Failure("Deck plaintext exceeds $MAX_PACKET_BYTES byte limit.")
        }

        val salt = ByteArray(SALT_BYTES).also { secureRandom.nextBytes(it) }
        val iv = ByteArray(IV_BYTES).also { secureRandom.nextBytes(it) }
        val passChars = passphrase.toCharArray()
        var aesKey: ByteArray? = null

        return try {
            aesKey = deriveAesKey(passChars, salt, iterations)
            val cipher = Cipher.getInstance("AES/GCM/NoPadding")
            cipher.init(Cipher.ENCRYPT_MODE, SecretKeySpec(aesKey, "AES"), GCMParameterSpec(GCM_TAG_BITS, iv))
            cipher.updateAAD("$FORMAT_VERSION|$iterations|$deckTag".toByteArray(Charsets.UTF_8))
            val ciphertext = cipher.doFinal(plainBytes)

            val packet = buildString(ciphertext.size * 2 + 256) {
                append("{\n")
                append("  \"format\": \"").append(FORMAT_VERSION).append("\",\n")
                append("  \"kdf\": \"").append(KDF_ALGORITHM).append("\",\n")
                append("  \"iterations\": ").append(iterations).append(",\n")
                append("  \"cipher\": \"").append(CIPHER_NAME).append("\",\n")
                append("  \"deck_tag\": \"").append(deckTag).append("\",\n")
                append("  \"salt_b64\": \"").append(b64.encodeToString(salt)).append("\",\n")
                append("  \"iv_b64\": \"").append(b64.encodeToString(iv)).append("\",\n")
                append("  \"ciphertext_b64\": \"").append(b64.encodeToString(ciphertext)).append("\"\n")
                append("}")
            }

            val packetByteLen = packet.toByteArray(Charsets.UTF_8).size
            if (packetByteLen > MAX_PACKET_BYTES) {
                StudyDeckSealResult.Failure("Sealed packet exceeds $MAX_PACKET_BYTES bytes.")
            } else {
                StudyDeckSealResult.Success(
                    packetJson = packet,
                    deckTag = deckTag,
                    iterations = iterations,
                    digestPrefixHex = digestHex.take(12),
                    byteSize = packetByteLen,
                )
            }
        } catch (ex: GeneralSecurityException) {
            StudyDeckSealResult.Failure("Encryption error: ${ex.message ?: "security failure"}")
        } finally {
            passChars.fill('\u0000')
            aesKey?.fill(0)
            plainBytes.fill(0)
        }
    }

    fun unsealDeck(
        packetJson: String,
        passphrase: String,
    ): StudyDeckUnsealResult {
        if (packetJson.isBlank()) {
            return StudyDeckUnsealResult.Failure("Paste an $FORMAT_VERSION packet first.")
        }
        val rawBytes = packetJson.toByteArray(Charsets.UTF_8)
        if (rawBytes.size > MAX_PACKET_BYTES) {
            return StudyDeckUnsealResult.Failure("Encrypted packet exceeds $MAX_PACKET_BYTES byte cap.")
        }
        if (passphrase.length !in MIN_PASSPHRASE_CHARS..MAX_PASSPHRASE_CHARS) {
            return StudyDeckUnsealResult.Failure("Passphrase must be $MIN_PASSPHRASE_CHARS–$MAX_PASSPHRASE_CHARS characters.")
        }

        val fields = parseSimpleJsonFields(packetJson)
            ?: return StudyDeckUnsealResult.Failure("Malformed $FORMAT_VERSION JSON envelope.")

        val format = fields["format"] ?: return StudyDeckUnsealResult.Failure("Missing format header.")
        if (format != FORMAT_VERSION) {
            return StudyDeckUnsealResult.Failure("Unsupported packet format '$format'.")
        }
        val kdf = fields["kdf"] ?: ""
        if (kdf != KDF_ALGORITHM) {
            return StudyDeckUnsealResult.Failure("Unsupported KDF '$kdf'.")
        }
        val iterations = fields["iterations"]?.toIntOrNull()
            ?: return StudyDeckUnsealResult.Failure("Invalid KDF iteration count.")
        if (iterations !in MIN_ITERATIONS..MAX_ITERATIONS) {
            return StudyDeckUnsealResult.Failure("KDF iterations ($iterations) outside safe bounds ($MIN_ITERATIONS..$MAX_ITERATIONS).")
        }
        val deckTag = fields["deck_tag"] ?: return StudyDeckUnsealResult.Failure("Missing deck_tag header.")

        val b64 = Base64.getDecoder()
        val salt = runCatching { b64.decode(fields["salt_b64"].orEmpty()) }.getOrNull()
        val iv = runCatching { b64.decode(fields["iv_b64"].orEmpty()) }.getOrNull()
        val ciphertext = runCatching { b64.decode(fields["ciphertext_b64"].orEmpty()) }.getOrNull()

        if (salt == null || salt.size != SALT_BYTES || iv == null || iv.size != IV_BYTES || ciphertext == null || ciphertext.size < 16) {
            return StudyDeckUnsealResult.Failure("Corrupted salt, IV, or ciphertext block.")
        }

        val passChars = passphrase.toCharArray()
        var aesKey: ByteArray? = null
        var decrypted: ByteArray? = null

        return try {
            aesKey = deriveAesKey(passChars, salt, iterations)
            val cipher = Cipher.getInstance("AES/GCM/NoPadding")
            cipher.init(Cipher.DECRYPT_MODE, SecretKeySpec(aesKey, "AES"), GCMParameterSpec(GCM_TAG_BITS, iv))
            cipher.updateAAD("$format|$iterations|$deckTag".toByteArray(Charsets.UTF_8))
            decrypted = cipher.doFinal(ciphertext)

            val parts = String(decrypted, Charsets.UTF_8).split("|")
            if (parts.size != 3) {
                return StudyDeckUnsealResult.Failure("Corrupted inner study-deck payload.")
            }
            val title = String(b64.decode(parts[0]), Charsets.UTF_8)
            val notes = String(b64.decode(parts[1]), Charsets.UTF_8)
            val expectedHex = parts[2]

            val actualBytes = MessageDigest.getInstance("SHA-256").digest("$title\n$notes".toByteArray(Charsets.UTF_8))
            val actualHex = actualBytes.joinToString("") { b -> String.format(Locale.US, "%02x", b.toInt() and 0xFF) }
            if (!MessageDigest.isEqual(expectedHex.toByteArray(Charsets.UTF_8), actualHex.toByteArray(Charsets.UTF_8))) {
                return StudyDeckUnsealResult.Failure("Inner SHA-256 digest mismatch.")
            }

            StudyDeckUnsealResult.Success(
                deckTitle = title,
                deckNotes = notes,
                deckTag = deckTag,
                iterations = iterations,
                digestPrefixHex = actualHex.take(12),
            )
        } catch (_: AEADBadTagException) {
            StudyDeckUnsealResult.Failure("Authentication failed: wrong passphrase or tampered header/ciphertext.")
        } catch (ex: Exception) {
            StudyDeckUnsealResult.Failure("Decryption failed: ${ex.message ?: "invalid packet"}")
        } finally {
            passChars.fill('\u0000')
            aesKey?.fill(0)
            decrypted?.fill(0)
        }
    }

    fun runInMemorySelfTest(): StudyPacketSelfTestResult {
        val sampleTitle = "Counterpoint & Bebop Flashcards"
        val sampleNotes = "Tonal answer mutates ^5->^1; ii7-V7-Imaj7 guide-tone chain resolves 7th->3rd by half step."
        val ephemPass = "PacketVault-ZK-18!Test"
        val sealed = sealDeck(sampleTitle, sampleNotes, ephemPass, iterations = MIN_ITERATIONS)
        if (sealed !is StudyDeckSealResult.Success) {
            return StudyPacketSelfTestResult(false, "", "Self-test seal failed: ${(sealed as? StudyDeckSealResult.Failure)?.reason}")
        }
        val unsealed = unsealDeck(sealed.packetJson, ephemPass)
        if (unsealed !is StudyDeckUnsealResult.Success || unsealed.deckTitle != sampleTitle) {
            return StudyPacketSelfTestResult(false, "", "Self-test unseal round-trip failed.")
        }
        val wrongPass = unsealDeck(sealed.packetJson, "WrongPassphrase-18!!")
        if (wrongPass !is StudyDeckUnsealResult.Failure) {
            return StudyPacketSelfTestResult(false, "", "Wrong passphrase unexpectedly decrypted packet.")
        }
        val tamperedTag = sealed.packetJson.replace(sealed.deckTag, "dk_ffffffffffff")
        if (unsealDeck(tamperedTag, ephemPass) !is StudyDeckUnsealResult.Failure) {
            return StudyPacketSelfTestResult(false, "", "GCM AAD header tamper was not rejected.")
        }
        val piiBlocked = sealDeck("Personal Card", "Contact: reader@example.com", ephemPass, iterations = MIN_ITERATIONS)
        if (piiBlocked !is StudyDeckSealResult.Failure) {
            return StudyPacketSelfTestResult(false, "", "Pre-seal PII gate failed to block email literal.")
        }
        return StudyPacketSelfTestResult(
            passed = true,
            digestPrefixHex = sealed.digestPrefixHex,
            summaryLine = "Verified AES-256-GCM AAD round-trip, tamper refusal, and pre-seal PII gate (${sealed.byteSize} B).",
        )
    }

    private fun deriveAesKey(passChars: CharArray, salt: ByteArray, iterations: Int): ByteArray {
        val spec = PBEKeySpec(passChars, salt, iterations, KEY_BITS)
        return try {
            SecretKeyFactory.getInstance(KDF_ALGORITHM).generateSecret(spec).encoded
        } finally {
            spec.clearPassword()
        }
    }

    private fun parseSimpleJsonFields(json: String): Map<String, String>? {
        val map = mutableMapOf<String, String>()
        val fieldRegex = Regex("\"([a-z0-9_]+)\"\\s*:\\s*(?:\"([^\"]*)\"|([0-9]+))")
        fieldRegex.findAll(json).forEach { m ->
            val key = m.groupValues[1]
            val strVal = m.groupValues[2]
            val numVal = m.groupValues[3]
            map[key] = if (numVal.isNotEmpty()) numVal else strVal
        }
        return if (map.containsKey("format") && map.containsKey("ciphertext_b64")) map else null
    }
}
