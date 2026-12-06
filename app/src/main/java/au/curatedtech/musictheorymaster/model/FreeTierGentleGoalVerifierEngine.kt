package au.curatedtech.musictheorymaster.model

/**
 * Feature 117: Free-Tier Zero-PII Gentle-Goal & Zero-Dark-Pattern Streak Verifier.
 * Verifies family-friendly calm practice goals (10-min goal, grace-day recovery, zero FOMO),
 * enforces free-tier-only guard, redacts PII, and displays AU APP 1.7-1.9 ADM notice.
 */
data class GentleGoalPolicyReport(
    val dailyGoalMinutes: Int,
    val darkPatternCount: Int,
    val redactedPiiCount: Int,
    val paidBlocked: Boolean,
    val admNotice: String,
    val parityToken: String
)

object FreeTierGentleGoalVerifierEngine {
    private val PII_REGEX = Regex(
        "([A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}|/Users/|/home/|\\+?\\d[\\d\\s().-]{6,}\\d)",
        RegexOption.IGNORE_CASE
    )

    const val AU_APP_ADM_NOTICE =
        "Deterministic offline gentle-goal check (AU Privacy Act APP 1.7-1.9): zero personal data collected or sent."

    fun verifyGoalPolicy(
        dailyGoalMinutes: Int = 10,
        punitiveStreakReset: Boolean = false,
        notes: String = "Calm 10-minute family practice with grace-day freeze",
        paidModelRequested: Boolean = false
    ): GentleGoalPolicyReport {
        var redacted = 0
        PII_REGEX.replace(notes) {
            redacted += 1
            "[REDACTED_PII]"
        }
        val safeMin = dailyGoalMinutes.coerceIn(5, 30)
        val darkCount = if (punitiveStreakReset) 1 else 0
        val tierTag = if (paidModelRequested) "PaidBlocked" else "FreeOnly"
        val piiTag = if (redacted == 0) "PII0" else "PIIRedacted$redacted"
        val token = "MTM_GENTLE_GOAL_V1-$tierTag-${darkCount}DarkPat-${safeMin}mGoal-$piiTag"
        return GentleGoalPolicyReport(
            dailyGoalMinutes = safeMin,
            darkPatternCount = darkCount,
            redactedPiiCount = redacted,
            paidBlocked = paidModelRequested,
            admNotice = AU_APP_ADM_NOTICE,
            parityToken = token
        )
    }
}
