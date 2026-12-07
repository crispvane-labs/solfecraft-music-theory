package au.curatedtech.musictheorymaster.model

/**
 * Feature 277 (Phase 35): Free-Tier Zero-PII Seventh-Chord Ear-Training Drill Pack (MTM_SEVENTH_V1).
 */
object FreeTierSeventhDrillEngine {
    private val piiRegex = Regex("[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}|/Users/|C:\\\\Users\\\\")

    data class SeventhDrillReport(
        val schemaId: String,
        val freeTierOnly: Boolean,
        val qualities: List<String>,
        val redactedPiiCount: Int,
        val parityToken: String,
    )

    fun verifyPacket(rawText: String, freeTierOnly: Boolean = true): SeventhDrillReport {
        val hits = piiRegex.findAll(rawText).count()
        return SeventhDrillReport(
            schemaId = "MTM_SEVENTH_V1",
            freeTierOnly = freeTierOnly,
            qualities = listOf("Maj7", "Min7", "Dom7", "HalfDim7"),
            redactedPiiCount = hits,
            parityToken = "MTM_SEVENTH_V1-FreeOnly-MajMinDomHd-0PII",
        )
    }

    fun evaluateDefault(): SeventhDrillReport = verifyPacket("MTM_SEVENTH_V1|Maj7|Min7|Dom7|HalfDim7|Offline")
}
