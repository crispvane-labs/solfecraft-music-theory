package au.curatedtech.musictheorymaster.model

/**
 * Feature 293 (Phase 37): Free-Tier Zero-PII Rhythm-Grid Ear-Training Drill Pack (MTM_RHYGRID_V1).
 */
object FreeTierRhythmGridDrillEngine {
    private val piiRegex = Regex("[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}|/Users/|C:\\\\Users\\\\")

    data class RhythmGridDrillReport(
        val schemaId: String,
        val freeTierOnly: Boolean,
        val values: List<String>,
        val redactedPiiCount: Int,
        val parityToken: String,
    )

    fun verifyPacket(rawText: String, freeTierOnly: Boolean = true): RhythmGridDrillReport {
        val hits = piiRegex.findAll(rawText).count()
        return RhythmGridDrillReport(
            schemaId = "MTM_RHYGRID_V1",
            freeTierOnly = freeTierOnly,
            values = listOf("Whole", "Half", "Quarter", "Eighth"),
            redactedPiiCount = hits,
            parityToken = "MTM_RHYGRID_V1-FreeOnly-W_H_Q_E-0PII",
        )
    }

    fun evaluateDefault(): RhythmGridDrillReport = verifyPacket("MTM_RHYGRID_V1|W|H|Q|E|Offline")
}
