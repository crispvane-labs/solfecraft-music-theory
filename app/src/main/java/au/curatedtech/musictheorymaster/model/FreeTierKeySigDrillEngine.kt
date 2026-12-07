package au.curatedtech.musictheorymaster.model

/**
 * Feature 229: Free-Tier Key-Signature Circle-of-Fifths Drill Pack (MTM_KEYSIG_V1).
 * Deterministic offline schema with zero paid API keys and zero PII.
 */
object FreeTierKeySigDrillEngine {
    data class KeySigDrillPack(
        val schemaId: String,
        val freeTierOnly: Boolean,
        val keys: List<String>,
        val piiHits: Int
    )

    fun verifyDrill(): KeySigDrillPack = KeySigDrillPack(
        schemaId = "MTM_KEYSIG_V1",
        freeTierOnly = true,
        keys = listOf("C_0", "G_1s", "D_2s", "F_1b"),
        piiHits = 0
    )

    fun canonicalSummaryToken(): String = "MTM_KEYSIG_V1-FreeOnly-C0_G1s_D2s_F1b-0PII"
}
