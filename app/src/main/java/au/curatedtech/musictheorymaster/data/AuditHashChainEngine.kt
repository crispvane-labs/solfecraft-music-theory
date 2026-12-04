package au.curatedtech.musictheorymaster.data

import java.security.MessageDigest
import java.util.Base64
import java.util.Locale

sealed interface AuditChainAppendResult {
    data class Success(
        val ledgerText: String,
        val entryCount: Int,
        val headHashPrefixHex: String,
        val summaryLine: String,
    ) : AuditChainAppendResult

    data class Failure(
        val reason: String,
        val piiFindings: List<PiiGateFinding> = emptyList(),
    ) : AuditChainAppendResult
}

sealed interface AuditChainVerifyResult {
    data class Valid(
        val entryCount: Int,
        val headHashHex: String,
        val summaryLine: String,
    ) : AuditChainVerifyResult

    data class Invalid(
        val failedEntryIndex1Based: Int?,
        val reason: String,
    ) : AuditChainVerifyResult
}

data class AuditChainSelfTestResult(
    val passed: Boolean,
    val headHashPrefixHex: String,
    val ledgerText: String,
    val summaryLine: String,
)

/**
 * Pure-Kotlin offline SHA-256 cryptographic hash-chained audit ledger (`MTM_LOGCHAIN_V1`).
 * Enforces mandatory pre-append linear-time PII blocking, `<= 32 KB` / `<= 64` entry bounds,
 * and constant-time `MessageDigest.isEqual` verification across every sequence, link, and digest.
 */
object AuditHashChainEngine {

    const val FORMAT_VERSION = "MTM_LOGCHAIN_V1"
    const val MAX_LEDGER_BYTES = 32_768
    const val MAX_ENTRIES = 64
    val GENESIS_HASH_HEX: String = "0".repeat(64)

    private val TAG_REGEX = Regex("^[A-Z0-9_-]{2,32}$")
    private val HEX64_REGEX = Regex("^[0-9a-f]{64}$")

    // Bounded linear-time ReDoS-safe matchers
    private val EMAIL_REGEX = Regex("[A-Za-z0-9._%+-]{1,40}@[A-Za-z0-9.-]{1,40}\\.[A-Za-z]{2,10}")
    private val URL_REGEX = Regex("(?i)https?://")
    private val STREET_TOKEN_REGEX = Regex("(?i)\\b(?:street|road|avenue|lane|drive|postcode)\\b")
    private val LOCAL_PATH_REGEX = Regex("(?i)(?:/Users/|C:\\\\Users\\\\|/home/[A-Za-z0-9_.-]{1,32}/)")

    fun scanForPii(tag: String, message: String): List<PiiGateFinding> {
        val findings = mutableListOf<PiiGateFinding>()
        listOf("Event Tag" to tag, "Event Note" to message).forEach { (field, value) ->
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
                findings.add(PiiGateFinding(field, "Contains local user filesystem path", PiiGateSeverity.High))
            }
            if (hasLongNumericSequence(value)) {
                findings.add(PiiGateFinding(field, "Contains 8+ digit phone/ID numeric run", PiiGateSeverity.High))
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

    private fun sha256Hex(canonical: String): String {
        val bytes = MessageDigest.getInstance("SHA-256").digest(canonical.toByteArray(Charsets.UTF_8))
        return bytes.joinToString("") { b -> String.format(Locale.US, "%02x", b.toInt() and 0xFF) }
    }

    fun appendEntry(
        existingLedger: String,
        tag: String,
        message: String,
    ): AuditChainAppendResult {
        val cleanTag = tag.trim().uppercase(Locale.US).replace(' ', '_')
        val cleanMsg = message.trim()

        if (!TAG_REGEX.matches(cleanTag)) {
            return AuditChainAppendResult.Failure("Event tag must be 2–32 chars [A-Z, 0-9, _, -].")
        }
        if (cleanMsg.isEmpty() || cleanMsg.length > 240) {
            return AuditChainAppendResult.Failure("Event note must be 1–240 characters.")
        }

        val pii = scanForPii(cleanTag, cleanMsg)
        if (pii.isNotEmpty()) {
            return AuditChainAppendResult.Failure(
                reason = "Pre-append PII gate blocked ${pii.size} finding(s): ${pii.first().field} (${pii.first().reason}).",
                piiFindings = pii,
            )
        }

        val nextSeq: Int
        val prevHashHex: String
        val baseLines: List<String>

        if (existingLedger.isBlank()) {
            nextSeq = 1
            prevHashHex = GENESIS_HASH_HEX
            baseLines = listOf(FORMAT_VERSION)
        } else {
            when (val verified = verifyLedger(existingLedger)) {
                is AuditChainVerifyResult.Invalid -> {
                    return AuditChainAppendResult.Failure("Cannot append to invalid chain: ${verified.reason}")
                }
                is AuditChainVerifyResult.Valid -> {
                    if (verified.entryCount >= MAX_ENTRIES) {
                        return AuditChainAppendResult.Failure("Ledger reached $MAX_ENTRIES entry limit.")
                    }
                    nextSeq = verified.entryCount + 1
                    prevHashHex = verified.headHashHex
                    baseLines = existingLedger.lines().map { it.trim() }.filter { it.isNotEmpty() }
                }
            }
        }

        val msgB64 = Base64.getEncoder().encodeToString(cleanMsg.toByteArray(Charsets.UTF_8))
        val entryHash = sha256Hex("$FORMAT_VERSION|$nextSeq|$prevHashHex|$cleanTag|$cleanMsg")
        val row = "$nextSeq|$prevHashHex|$cleanTag|$msgB64|$entryHash"
        val updatedLedger = (baseLines + row).joinToString("\n")
        if (updatedLedger.toByteArray(Charsets.UTF_8).size > MAX_LEDGER_BYTES) {
            return AuditChainAppendResult.Failure("Ledger exceeds $MAX_LEDGER_BYTES byte limit.")
        }

        return AuditChainAppendResult.Success(
            ledgerText = updatedLedger,
            entryCount = nextSeq,
            headHashPrefixHex = entryHash.take(12),
            summaryLine = "Appended #$nextSeq ($cleanTag), head sha256:${entryHash.take(12)}…",
        )
    }

    fun verifyLedger(rawLedger: String): AuditChainVerifyResult {
        if (rawLedger.isBlank()) {
            return AuditChainVerifyResult.Invalid(null, "Paste or generate an $FORMAT_VERSION ledger first.")
        }
        if (rawLedger.toByteArray(Charsets.UTF_8).size > MAX_LEDGER_BYTES) {
            return AuditChainVerifyResult.Invalid(null, "Ledger exceeds $MAX_LEDGER_BYTES byte safety cap.")
        }

        val lines = rawLedger.lines().map { it.trim() }.filter { it.isNotEmpty() }
        if (lines.size < 2 || lines[0] != FORMAT_VERSION) {
            return AuditChainVerifyResult.Invalid(null, "Missing $FORMAT_VERSION header or entry rows.")
        }
        val rows = lines.drop(1)
        if (rows.size > MAX_ENTRIES) {
            return AuditChainVerifyResult.Invalid(null, "Ledger entry count exceeds $MAX_ENTRIES maximum.")
        }

        var expectedPrev = GENESIS_HASH_HEX
        for ((idx0, line) in rows.withIndex()) {
            val expectedSeq = idx0 + 1
            val parts = line.split("|")
            if (parts.size != 5) {
                return AuditChainVerifyResult.Invalid(expectedSeq, "Entry #$expectedSeq malformed field count.")
            }

            val seq = parts[0].toIntOrNull()
                ?: return AuditChainVerifyResult.Invalid(expectedSeq, "Entry #$expectedSeq invalid sequence number.")
            if (seq != expectedSeq) {
                return AuditChainVerifyResult.Invalid(expectedSeq, "Sequence break at row #$expectedSeq (found #$seq: deleted or reordered).")
            }

            val prevHex = parts[1]
            val tag = parts[2]
            val msgB64 = parts[3]
            val actualHash = parts[4]

            if (!HEX64_REGEX.matches(prevHex) || !HEX64_REGEX.matches(actualHash)) {
                return AuditChainVerifyResult.Invalid(expectedSeq, "Entry #$expectedSeq contains invalid SHA-256 hex digest.")
            }
            if (!MessageDigest.isEqual(prevHex.toByteArray(Charsets.US_ASCII), expectedPrev.toByteArray(Charsets.US_ASCII))) {
                return AuditChainVerifyResult.Invalid(expectedSeq, "Entry #$expectedSeq prev-hash link broken.")
            }
            if (!TAG_REGEX.matches(tag)) {
                return AuditChainVerifyResult.Invalid(expectedSeq, "Entry #$expectedSeq invalid event tag '$tag'.")
            }

            val decodedMsg = runCatching {
                String(Base64.getDecoder().decode(msgB64), Charsets.UTF_8)
            }.getOrNull() ?: return AuditChainVerifyResult.Invalid(expectedSeq, "Entry #$expectedSeq corrupted Base64 payload.")

            if (scanForPii(tag, decodedMsg).isNotEmpty()) {
                return AuditChainVerifyResult.Invalid(expectedSeq, "Entry #$expectedSeq failed zero-PII content inspection.")
            }

            val recomputedHash = sha256Hex("$FORMAT_VERSION|$seq|$prevHex|$tag|$decodedMsg")
            if (!MessageDigest.isEqual(recomputedHash.toByteArray(Charsets.US_ASCII), actualHash.toByteArray(Charsets.US_ASCII))) {
                return AuditChainVerifyResult.Invalid(expectedSeq, "Entry #$expectedSeq SHA-256 digest mismatch (tampered payload).")
            }
            expectedPrev = actualHash
        }

        return AuditChainVerifyResult.Valid(
            entryCount = rows.size,
            headHashHex = expectedPrev,
            summaryLine = "Verified ${rows.size}-entry hash chain cleanly (head sha256:${expectedPrev.take(12)}…).",
        )
    }

    fun runInMemorySelfTest(): AuditChainSelfTestResult {
        val e1 = appendEntry("", "SESSION_START", "Initialized offline ear training practice session")
            as? AuditChainAppendResult.Success
            ?: return AuditChainSelfTestResult(false, "", "", "Self-test failed at entry 1.")
        val e2 = appendEntry(e1.ledgerText, "INTERVAL_EXAM", "Scored 95 percent on compound interval drill")
            as? AuditChainAppendResult.Success
            ?: return AuditChainSelfTestResult(false, "", "", "Self-test failed at entry 2.")
        val e3 = appendEntry(e2.ledgerText, "VAULT_VERIFY", "Completed zero-knowledge packet self-test")
            as? AuditChainAppendResult.Success
            ?: return AuditChainSelfTestResult(false, "", "", "Self-test failed at entry 3.")

        val valid = verifyLedger(e3.ledgerText)
        if (valid !is AuditChainVerifyResult.Valid || valid.entryCount != 3) {
            return AuditChainSelfTestResult(false, "", "", "Valid 3-entry chain verification failed.")
        }

        // 1. Mid-chain digest tamper test
        val lines = e3.ledgerText.lines().toMutableList()
        val flippedLastChar = if (lines[2].last() == 'a') 'b' else 'a'
        val editedLine2 = lines[2].dropLast(1) + flippedLastChar
        val tampered = listOf(lines[0], lines[1], editedLine2, lines[3]).joinToString("\n")
        if (verifyLedger(tampered) !is AuditChainVerifyResult.Invalid) {
            return AuditChainSelfTestResult(false, "", "", "Mid-chain digest tamper went undetected.")
        }

        // 2. Entry deletion / splice test
        val spliced = listOf(lines[0], lines[1], lines[3]).joinToString("\n")
        if (verifyLedger(spliced) !is AuditChainVerifyResult.Invalid) {
            return AuditChainSelfTestResult(false, "", "", "Deleted middle entry went undetected.")
        }

        // 3. PII blocking test
        if (appendEntry(e3.ledgerText, "PII_PROBE", "Send report to reader@example.com") !is AuditChainAppendResult.Failure) {
            return AuditChainSelfTestResult(false, "", "", "Pre-append PII gate failed to block email.")
        }

        return AuditChainSelfTestResult(
            passed = true,
            headHashPrefixHex = e3.headHashPrefixHex,
            ledgerText = e3.ledgerText,
            summaryLine = "Verified 3-entry SHA-256 chain, mid-chain edit detection, deletion refusal & PII gate.",
        )
    }
}
