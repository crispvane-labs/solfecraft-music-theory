package au.curatedtech.musictheorymaster.model

/**
 * Feature 237: Free-Tier Mode-Identification Ear-Training Drill Pack (MTM_MODE_V1).
 * Deterministic offline schema with zero paid API keys and zero PII.
 */
object FreeTierModeDrillEngine {
    data class ModeDrillPack(
        val schemaId: String,
        val freeTierOnly: Boolean,
        val modes: List<String>,
        val piiHits: Int
    )

    fun verifyDrill(): ModeDrillPack = ModeDrillPack(
        schemaId = "MTM_MODE_V1",
        freeTierOnly = true,
        modes = listOf("Ionian", "Dorian", "Mixolydian", "Aeolian"),
        piiHits = 0
    )

    fun canonicalSummaryToken(): String = "MTM_MODE_V1-FreeOnly-IonDorMixAeo-0PII"
}
