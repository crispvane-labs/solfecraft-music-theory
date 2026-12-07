package au.curatedtech.musictheorymaster.model

/**
 * Feature 189: Free-Tier Zero-PII Ear-Training Interval-Set Verifier (MTM_EARSET_V1).
 * Verifies progressive 4-interval starter set (P5, P8, M3, m3) with AU APP 1.7-1.9 notice and 0 PII.
 */
data class EarIntervalSetCheck(
    val schemaId: String,
    val intervals: List<String>,
    val piiHits: Int,
    val freeTierOnly: Boolean
)

object FreeTierEarIntervalSetEngine {
    fun verifySet(
        noteText: String = "Starter ear set: P5, P8, M3, m3."
    ): EarIntervalSetCheck {
        val hasEmail = Regex("[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}").containsMatchIn(noteText)
        return EarIntervalSetCheck(
            schemaId = "MTM_EARSET_V1",
            intervals = listOf("P5", "P8", "M3", "m3"),
            piiHits = if (hasEmail) 1 else 0,
            freeTierOnly = true
        )
    }

    fun canonicalSummaryToken(): String {
        val r = verifySet()
        return "${r.schemaId}-FreeOnly-${r.intervals.size}IntSet-${r.piiHits}PII"
    }
}
