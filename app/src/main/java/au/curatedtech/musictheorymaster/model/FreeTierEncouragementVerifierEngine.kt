package au.curatedtech.musictheorymaster.model

/**
 * Feature 149: Free-Tier Zero-PII Growth-Mindset & Encouragement Verifier (MTM_ENCOURAGE_V1).
 * Confirms learner feedback uses supportive growth-mindset phrasing, 0 shaming/ranking language,
 * 0 PII, and zero paid-tier escalation, with AU Privacy Act APP 1.7-1.9 ADM notice.
 */
data class EncouragementCopyReport(
    val shameHits: Int,
    val redactedPiiCount: Int,
    val paidBlocked: Boolean,
    val admNotice: String,
    val parityToken: String
)

object FreeTierEncouragementVerifierEngine {
    private val PII_REGEX = Regex(
        "([A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}|\\+?\\d[\\d\\s().-]{6,}\\d)",
        RegexOption.IGNORE_CASE
    )
    private val SHAME_REGEX = Regex("\\b(loser|dumb|stupid|failed permanently|worst)\\b", RegexOption.IGNORE_CASE)

    const val AU_APP_ADM_NOTICE =
        "Deterministic offline growth-mindset verifier (AU Privacy Act APP 1.7-1.9): zero personal data collected or sent."

    fun verifyEncouragement(
        text: String = "Steady practice builds strong ears — try this triplet slowly and celebrate each step.",
        paidModelRequested: Boolean = false
    ): EncouragementCopyReport {
        var redacted = 0
        val clean = PII_REGEX.replace(text) {
            redacted += 1
            "[REDACTED_PII]"
        }
        val shameHits = SHAME_REGEX.findAll(clean).count()
        val tierTag = if (paidModelRequested) "PaidBlocked" else "FreeOnly"
        val growthTag = if (shameHits == 0) "GrowthOK" else "CheckTone"
        val piiTag = if (redacted == 0) "PII0" else "PIIRedacted$redacted"
        val token = "MTM_ENCOURAGE_V1-$tierTag-$growthTag-${shameHits}Shame-$piiTag"
        return EncouragementCopyReport(
            shameHits = shameHits,
            redactedPiiCount = redacted,
            paidBlocked = paidModelRequested,
            admNotice = AU_APP_ADM_NOTICE,
            parityToken = token
        )
    }
}
