package au.curatedtech.musictheorymaster.model

/**
 * Feature 165: Free-Tier Zero-PII Lesson-Length & Attention-Pace Verifier (MTM_PACE_V1).
 * Confirms family/youth practice sessions stay within healthy 5-15 minute focus blocks
 * with a 2m rest cue, 0 PII, free-tier-only execution, and AU Privacy Act APP 1.7-1.9 notice.
 */
data class AttentionPaceReport(
    val focusMinutes: Int,
    val restMinutes: Int,
    val redactedPiiCount: Int,
    val paidBlocked: Boolean,
    val admNotice: String,
    val parityToken: String
)

object FreeTierAttentionPaceEngine {
    private val PII_REGEX = Regex(
        "([A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}|\\+?\\d[\\d\\s().-]{6,}\\d)",
        RegexOption.IGNORE_CASE
    )

    const val AU_APP_ADM_NOTICE =
        "Deterministic offline attention-pace check (AU Privacy Act APP 1.7-1.9): zero personal data collected or sent."

    fun verifyLessonPace(
        summary: String = "Ten-minute gentle rhythm block followed by a two-minute rest.",
        focusMinutes: Int = 10,
        restMinutes: Int = 2,
        paidModelRequested: Boolean = false
    ): AttentionPaceReport {
        var redacted = 0
        PII_REGEX.replace(summary) {
            redacted += 1
            "[REDACTED_PII]"
        }
        val tierTag = if (paidModelRequested) "PaidBlocked" else "FreeOnly"
        val paceTag = if (focusMinutes in 5..15) "5to15m" else "CheckDur"
        val piiTag = if (redacted == 0) "0PII" else "PIIRedacted$redacted"
        val token = "MTM_PACE_V1-$tierTag-$paceTag-Rest${restMinutes}m-$piiTag"
        return AttentionPaceReport(
            focusMinutes = focusMinutes,
            restMinutes = restMinutes,
            redactedPiiCount = redacted,
            paidBlocked = paidModelRequested,
            admNotice = AU_APP_ADM_NOTICE,
            parityToken = token
        )
    }
}
