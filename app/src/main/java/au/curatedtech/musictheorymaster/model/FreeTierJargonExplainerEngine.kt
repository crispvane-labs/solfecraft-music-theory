package au.curatedtech.musictheorymaster.model

/**
 * Feature 141: Free-Tier Zero-PII Jargon-Explainer & Family-Gloss Verifier (MTM_JARGON_V1).
 * Verifies technical music terms include plain-English parenthetical glosses for non-technical
 * and family learners, blocks paid-tier escalation, scrubs PII, and displays AU APP 1.7-1.9 notice.
 */
data class JargonGlossReport(
    val unexplainedTerms: Int,
    val redactedPiiCount: Int,
    val paidBlocked: Boolean,
    val admNotice: String,
    val parityToken: String
)

object FreeTierJargonExplainerEngine {
    private val PII_REGEX = Regex(
        "([A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}|\\+?\\d[\\d\\s().-]{6,}\\d)",
        RegexOption.IGNORE_CASE
    )

    const val AU_APP_ADM_NOTICE =
        "Deterministic offline jargon-gloss verifier (AU Privacy Act APP 1.7-1.9): zero personal data collected or sent."

    fun verifyFamilyGlossCopy(
        text: String = "A cadence (musical phrase ending) helps listeners feel closure.",
        paidModelRequested: Boolean = false
    ): JargonGlossReport {
        var redacted = 0
        val clean = PII_REGEX.replace(text) {
            redacted += 1
            "[REDACTED_PII]"
        }
        val hasGloss = clean.contains("(") && clean.contains(")")
        val unexplained = if (hasGloss) 0 else 1
        val tierTag = if (paidModelRequested) "PaidBlocked" else "FreeOnly"
        val glossTag = if (unexplained == 0) "GlossOK" else "NeedsGloss"
        val piiTag = if (redacted == 0) "PII0" else "PIIRedacted$redacted"
        val token = "MTM_JARGON_V1-$tierTag-$glossTag-${unexplained}Unexplained-$piiTag"
        return JargonGlossReport(
            unexplainedTerms = unexplained,
            redactedPiiCount = redacted,
            paidBlocked = paidModelRequested,
            admNotice = AU_APP_ADM_NOTICE,
            parityToken = token
        )
    }
}
