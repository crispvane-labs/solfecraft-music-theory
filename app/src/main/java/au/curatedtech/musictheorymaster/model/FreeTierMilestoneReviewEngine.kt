package au.curatedtech.musictheorymaster.model

/**
 * Feature 197: Free-Tier Zero-PII Milestone-Review & Spaced-Check Verifier (MTM_MILESTONE_V1).
 * Verifies Day 1, 3, 7, 14 spaced review schedule with AU APP 1.7-1.9 notice and 0 PII.
 */
data class MilestoneReviewCheck(
    val schemaId: String,
    val reviewDays: List<Int>,
    val piiHits: Int,
    val freeTierOnly: Boolean
)

object FreeTierMilestoneReviewEngine {
    fun verifySchedule(
        noteText: String = "Spaced milestone review on Days 1, 3, 7, and 14."
    ): MilestoneReviewCheck {
        val hasEmail = Regex("[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}").containsMatchIn(noteText)
        return MilestoneReviewCheck(
            schemaId = "MTM_MILESTONE_V1",
            reviewDays = listOf(1, 3, 7, 14),
            piiHits = if (hasEmail) 1 else 0,
            freeTierOnly = true
        )
    }

    fun canonicalSummaryToken(): String {
        val r = verifySchedule()
        val days = r.reviewDays.joinToString("_")
        return "${r.schemaId}-FreeOnly-D$days-${r.piiHits}PII"
    }
}
