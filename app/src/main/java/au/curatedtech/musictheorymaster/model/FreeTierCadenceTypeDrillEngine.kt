package au.curatedtech.musictheorymaster.model

/**
 * Feature 285 (Phase 36): Free-Tier Zero-PII Cadence-Type Ear-Training Drill Pack (MTM_CADTYPE_V1).
 */
object FreeTierCadenceTypeDrillEngine {
    private val piiRegex = Regex("[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}|/Users/|C:\\\\Users\\\\")

    data class CadenceTypeDrillReport(
        val schemaId: String,
        val freeTierOnly: Boolean,
        val types: List<String>,
        val redactedPiiCount: Int,
        val parityToken: String,
    )

    fun verifyPacket(rawText: String, freeTierOnly: Boolean = true): CadenceTypeDrillReport {
        val hits = piiRegex.findAll(rawText).count()
        return CadenceTypeDrillReport(
            schemaId = "MTM_CADTYPE_V1",
            freeTierOnly = freeTierOnly,
            types = listOf("Authentic", "Plagal", "Half", "Deceptive"),
            redactedPiiCount = hits,
            parityToken = "MTM_CADTYPE_V1-FreeOnly-AuthPlagHalfDec-0PII",
        )
    }

    fun evaluateDefault(): CadenceTypeDrillReport = verifyPacket("MTM_CADTYPE_V1|Auth|Plag|Half|Dec|Offline")
}
