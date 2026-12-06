package au.curatedtech.musictheorymaster.model

/**
 * Feature 101: Free-Tier Zero-PII Curriculum-Alignment & Grade-Level Verifier (MTM_CURR_ALIGN_V1).
 * Deterministically validates lesson outlines against Grade 1-5 / AC9AMU scope, flags drift,
 * blocks paid-tier escalation, redacts PII, and displays an AU APP 1.7-1.9 ADM notice.
 */
data class CurriculumAlignmentReport(
    val sanitizedOutline: String,
    val redactedPiiCount: Int,
    val paidBlocked: Boolean,
    val driftCount: Int,
    val admNotice: String,
    val parityToken: String
)

object FreeTierCurriculumAlignEngine {
    private val PII_REGEX = Regex(
        "([A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}|/Users/|/home/|\\+?\\d[\\d\\s().-]{6,}\\d)",
        RegexOption.IGNORE_CASE
    )

    private val GRADE_1_TO_5_TOPICS = setOf(
        "treble clef", "bass clef", "major scale", "minor scale", "key signatures",
        "triads", "cadences", "intervals", "time signatures", "rhythm"
    )

    const val AU_APP_ADM_NOTICE =
        "Deterministic offline curriculum alignment (AU Privacy Act APP 1.7-1.9): zero personal data collected or sent."

    fun verifyOutline(
        topics: List<String> = listOf("Treble Clef", "Major Scale", "Key Signatures", "Triads"),
        notes: String = "Grade 1 to 5 AC9AMU aligned unit",
        paidModelRequested: Boolean = false
    ): CurriculumAlignmentReport {
        var redacted = 0
        val cleanNotes = PII_REGEX.replace(notes) {
            redacted += 1
            "[REDACTED_PII]"
        }
        val driftCount = topics.count { it.trim().lowercase() !in GRADE_1_TO_5_TOPICS }
        val tierTag = if (paidModelRequested) "PaidBlocked" else "FreeOnly"
        val piiTag = if (redacted == 0) "PII0" else "PIIRedacted$redacted"
        val token = "MTM_CURR_ALIGN_V1-$tierTag-Grade1to5-${driftCount}Drift-$piiTag"
        return CurriculumAlignmentReport(
            sanitizedOutline = cleanNotes,
            redactedPiiCount = redacted,
            paidBlocked = paidModelRequested,
            driftCount = driftCount,
            admNotice = AU_APP_ADM_NOTICE,
            parityToken = token
        )
    }
}
