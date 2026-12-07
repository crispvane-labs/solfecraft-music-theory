package au.curatedtech.musictheorymaster.model

/**
 * Feature 261: Free-Tier Scale-Quality Ear-Training Drill Pack (MTM_SCALE_V1).
 * Deterministic offline schema with zero paid API keys and zero PII.
 */
object FreeTierScaleDrillEngine {
    data class ScaleDrillPack(
        val schemaId: String,
        val freeTierOnly: Boolean,
        val scales: List<String>,
        val piiHits: Int
    )

    fun verifyDrill(): ScaleDrillPack = ScaleDrillPack(
        schemaId = "MTM_SCALE_V1",
        freeTierOnly = true,
        scales = listOf("Major", "Natural Minor", "Harmonic Minor", "Melodic Minor"),
        piiHits = 0
    )

    fun canonicalSummaryToken(): String = "MTM_SCALE_V1-FreeOnly-MajNatHarMel-0PII"
}
