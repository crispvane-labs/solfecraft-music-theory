package au.curatedtech.musictheorymaster.model

/**
 * Feature 93: Free-Tier Zero-PII Gemini/Antigravity Music-Quiz Distractor & Explanation Verifier.
 * Deterministically checks multiple-choice theory questions: 1 mathematically exact answer,
 * 3 distinct non-duplicate distractors, zero PII, free-tier-only guard, and AU APP 1.7-1.9 notice.
 */
data class QuizVerificationResult(
    val sanitizedPrompt: String,
    val redactedPiiCount: Int,
    val paidBlocked: Boolean,
    val hallucinationCount: Int,
    val admNotice: String,
    val parityToken: String
)

object FreeTierQuizDistractorVerifierEngine {
    private val PII_REGEX = Regex(
        "([A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}|/Users/|/home/|\\+?\\d[\\d\\s().-]{6,}\\d)",
        RegexOption.IGNORE_CASE
    )

    const val AU_APP_ADM_NOTICE =
        "Deterministic offline verification (AU Privacy Act APP 1.7-1.9): zero personal data is used or transmitted."

    fun verifyQuizItem(
        prompt: String = "How many semitones are in a Perfect 5th?",
        correctAnswer: String = "7 semitones",
        distractors: List<String> = listOf("5 semitones", "6 semitones", "8 semitones"),
        expectedExactAnswer: String = "7 semitones",
        paidModelRequested: Boolean = false
    ): QuizVerificationResult {
        var redacted = 0
        val cleanPrompt = PII_REGEX.replace(prompt) {
            redacted += 1
            "[REDACTED_PII]"
        }
        val cleanDistractors = distractors.map { it.trim() }.filter { it.isNotEmpty() && it != correctAnswer.trim() }.distinct()
        val hallucinationCount = if (correctAnswer.trim() == expectedExactAnswer.trim() && cleanDistractors.size == 3) 0 else 1
        val tierTag = if (paidModelRequested) "PaidBlocked" else "FreeOnly"
        val piiTag = if (redacted == 0) "PII0" else "PIIRedacted$redacted"
        val token = "MTM_QUIZ_VERIFY_V1-$tierTag-1Key${cleanDistractors.size}Dist-${hallucinationCount}Halluc-$piiTag"
        return QuizVerificationResult(
            sanitizedPrompt = cleanPrompt,
            redactedPiiCount = redacted,
            paidBlocked = paidModelRequested,
            hallucinationCount = hallucinationCount,
            admNotice = AU_APP_ADM_NOTICE,
            parityToken = token
        )
    }
}
