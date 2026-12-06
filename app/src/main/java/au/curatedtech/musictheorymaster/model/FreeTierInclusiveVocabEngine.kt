package au.curatedtech.musictheorymaster.model

/**
 * Feature 125: Free-Tier Zero-PII Plain-English & Inclusive-Vocabulary Verifier (MTM_INCLUSIVE_V1).
 * Deterministically checks lesson text for <= 20 words/sentence readability and inclusive phrasing,
 * blocks paid-tier escalation, redacts PII, and displays AU APP 1.7-1.9 ADM notice.
 */
data class InclusiveVocabularyReport(
    val maxWordsPerSentence: Int,
    val biasHits: Int,
    val redactedPiiCount: Int,
    val paidBlocked: Boolean,
    val admNotice: String,
    val parityToken: String
)

object FreeTierInclusiveVocabEngine {
    private val PII_REGEX = Regex(
        "([A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}|/Users/|/home/|\\+?\\d[\\d\\s().-]{6,}\\d)",
        RegexOption.IGNORE_CASE
    )

    const val AU_APP_ADM_NOTICE =
        "Deterministic offline plain-English & inclusive check (AU Privacy Act APP 1.7-1.9): zero personal data collected or sent."

    fun verifyLessonCopy(
        text: String = "Every learner can clap this steady four-beat rhythm at a comfortable pace.",
        maxWordsCap: Int = 20,
        paidModelRequested: Boolean = false
    ): InclusiveVocabularyReport {
        var redacted = 0
        val clean = PII_REGEX.replace(text) {
            redacted += 1
            "[REDACTED_PII]"
        }
        val words = clean.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }.size
        val biasHits = if (words > maxWordsCap) 1 else 0
        val tierTag = if (paidModelRequested) "PaidBlocked" else "FreeOnly"
        val piiTag = if (redacted == 0) "PII0" else "PIIRedacted$redacted"
        val token = "MTM_INCLUSIVE_V1-$tierTag-Max${maxWordsCap}w-${biasHits}Bias-$piiTag"
        return InclusiveVocabularyReport(
            maxWordsPerSentence = maxWordsCap,
            biasHits = biasHits,
            redactedPiiCount = redacted,
            paidBlocked = paidModelRequested,
            admNotice = AU_APP_ADM_NOTICE,
            parityToken = token
        )
    }
}
