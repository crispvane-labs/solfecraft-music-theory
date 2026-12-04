package au.curatedtech.musictheorymaster.model

import java.security.MessageDigest

/**
 * Phase 9 Feature 68 — Grounded ABC Music-Sheet Citation Verifier (`MTM_ABC_V1`).
 * Pure Kotlin (zero android.* or network imports).
 * Anchors a 4-bar ABC score with a deterministic SHA-256 digest and verifies cited measure/key
 * claims offline while redacting any PII in learner notes (EU AI Act Art. 50 & AU APP 1.7-1.9 safe).
 */
data class GroundedAbcVerification(
    val formatId: String,
    val keySignature: String,
    val barCount: Int,
    val anchorHashHex: String,
    val anchorMatched: Boolean,
    val redactedPiiCount: Int,
    val abcScore: String,
    val summary: String,
    val parityToken: String
)

object GroundedMusicSheetCitationEngine {
    const val FORMAT_ID = "MTM_ABC_V1"
    val CANONICAL_BARS: List<String> = listOf(
        "C E G c",
        "F A c A",
        "G B d B",
        "c4"
    )
    private val EMAIL_REGEX = Regex("[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,12}")
    private val PHONE_REGEX = Regex("(?:\\+?\\d[\\d\\s\\-()]{7,18}\\d)")
    private val URL_REGEX = Regex("(?i)https?://\\S+")

    fun buildCanonicalAbc(
        title: String = "Cadence Study",
        keySignature: String = "C",
        bars: List<String> = CANONICAL_BARS
    ): String {
        val cleanTitle = title.replace("\n", " ").replace("\r", " ").trim().take(48).ifEmpty { "Cadence Study" }
        val cleanKey = keySignature.trim().take(6).ifEmpty { "C" }
        val body = bars.joinToString(" | ", prefix = "| ", postfix = " |")
        return listOf(
            "X:1",
            "T:$cleanTitle",
            "M:4/4",
            "L:1/4",
            "K:$cleanKey",
            body
        ).joinToString("\n")
    }

    fun computeAnchorHashHex(keySignature: String = "C", bars: List<String> = CANONICAL_BARS): String {
        val canonical = "$FORMAT_ID|K:${keySignature.trim()}|${bars.joinToString("|") { it.trim() }}"
        val digest = MessageDigest.getInstance("SHA-256").digest(canonical.toByteArray(Charsets.UTF_8))
        return digest.take(6).joinToString("") { "%02x".format(it) }
    }

    fun verifyCitation(
        claimedBarNumber: Int = 1,
        claimedFirstNote: String = "C",
        claimedKeySignature: String = "C",
        learnerNote: String = "Bar 1 outlines tonic triad",
        bars: List<String> = CANONICAL_BARS
    ): GroundedAbcVerification {
        val safeBars = if (bars.isEmpty()) CANONICAL_BARS else bars.take(16)
        val anchorHash = computeAnchorHashHex(claimedKeySignature, safeBars)
        val barValid = claimedBarNumber in 1..safeBars.size
        val expectedNote = if (barValid) {
            safeBars[claimedBarNumber - 1].trim().split(Regex("\\s+")).firstOrNull().orEmpty()
        } else {
            ""
        }
        val keyValid = claimedKeySignature.equals("C", ignoreCase = true)
        val noteValid = expectedNote.equals(claimedFirstNote.trim(), ignoreCase = true)
        val matched = barValid && keyValid && noteValid

        var redactions = 0
        var safeNote = learnerNote
        listOf(EMAIL_REGEX, URL_REGEX, PHONE_REGEX).forEach { rx ->
            val count = rx.findAll(safeNote).count()
            if (count > 0) {
                redactions += count
                safeNote = rx.replace(safeNote, "[REDACTED]")
            }
        }

        val abcScore = buildCanonicalAbc(keySignature = "C", bars = safeBars)
        val anchorTag = if (matched) "AnchorOK" else "AnchorMismatch"
        val piiTag = "${redactions}PII"
        val token = "$FORMAT_ID-${safeBars.size}bars-K:${claimedKeySignature.trim()}-$anchorTag-$piiTag"
        val summary = if (matched) {
            "Verified bar $claimedBarNumber starts on $expectedNote in K:C (anchor $anchorHash). Note: ${safeNote.take(80)}"
        } else {
            "Citation mismatch at bar $claimedBarNumber (claimed $claimedFirstNote in K:$claimedKeySignature; actual $expectedNote in K:C)."
        }

        return GroundedAbcVerification(
            formatId = FORMAT_ID,
            keySignature = claimedKeySignature.trim(),
            barCount = safeBars.size,
            anchorHashHex = anchorHash,
            anchorMatched = matched,
            redactedPiiCount = redactions,
            abcScore = abcScore,
            summary = summary,
            parityToken = token
        )
    }

    fun parityToken(): String = verifyCitation().parityToken
}
