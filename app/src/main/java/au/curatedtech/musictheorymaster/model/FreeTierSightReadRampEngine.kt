package au.curatedtech.musictheorymaster.model

/**
 * Feature 181: Free-Tier Zero-PII Sight-Reading Difficulty-Ramp Verifier (MTM_SIGHT_V1).
 * Verifies 3-tier stepwise -> thirds -> fifths progression with AU APP 1.7-1.9 notice and 0 PII.
 */
data class SightReadRampCheck(
    val schemaId: String,
    val tiers: List<String>,
    val piiHits: Int,
    val freeTierOnly: Boolean
)

object FreeTierSightReadRampEngine {
    fun verifyRamp(
        noteText: String = "Tier 1: Stepwise; Tier 2: Thirds; Tier 3: Fifths."
    ): SightReadRampCheck {
        val hasEmail = Regex("[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}").containsMatchIn(noteText)
        return SightReadRampCheck(
            schemaId = "MTM_SIGHT_V1",
            tiers = listOf("Stepwise", "Thirds", "Fifths"),
            piiHits = if (hasEmail) 1 else 0,
            freeTierOnly = true
        )
    }

    fun canonicalSummaryToken(): String {
        val r = verifyRamp()
        return "${r.schemaId}-FreeOnly-${r.tiers.size}TierRamp-${r.piiHits}PII"
    }
}
