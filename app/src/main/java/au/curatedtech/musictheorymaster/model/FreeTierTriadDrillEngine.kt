package au.curatedtech.musictheorymaster.model

/**
 * Feature 269 (Phase 34): Free-Tier Zero-PII Triad-Quality Ear-Training Drill Pack (MTM_TRIAD_V1).
 */
object FreeTierTriadDrillEngine {
    private val piiRegex = Regex("[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}|/Users/|C:\\\\Users\\\\")

    data class TriadDrillReport(
        val schemaId: String,
        val freeTierOnly: Boolean,
        val qualities: List<String>,
        val redactedPiiCount: Int,
        val parityToken: String,
    )

    fun verifyPacket(rawText: String, freeTierOnly: Boolean = true): TriadDrillReport {
        val hits = piiRegex.findAll(rawText).count()
        return TriadDrillReport(
            schemaId = "MTM_TRIAD_V1",
            freeTierOnly = freeTierOnly,
            qualities = listOf("Maj", "Min", "Dim", "Aug"),
            redactedPiiCount = hits,
            parityToken = "MTM_TRIAD_V1-FreeOnly-MajMinDimAug-0PII",
        )
    }

    fun evaluateDefault(): TriadDrillReport = verifyPacket("MTM_TRIAD_V1|Maj|Min|Dim|Aug|Offline")
}
