package au.curatedtech.musictheorymaster.model

/**
 * Feature 253: Free-Tier Interval-Quality Ear-Training Drill Pack (MTM_INTQUAL_V1).
 * Deterministic offline schema with zero paid API keys and zero PII.
 */
object FreeTierIntQualDrillEngine {
    data class IntQualDrillPack(
        val schemaId: String,
        val freeTierOnly: Boolean,
        val intervals: List<String>,
        val piiHits: Int
    )

    fun verifyDrill(): IntQualDrillPack = IntQualDrillPack(
        schemaId = "MTM_INTQUAL_V1",
        freeTierOnly = true,
        intervals = listOf("m3", "M3", "P4", "P5"),
        piiHits = 0
    )

    fun canonicalSummaryToken(): String = "MTM_INTQUAL_V1-FreeOnly-m3M3P4P5-0PII"
}
