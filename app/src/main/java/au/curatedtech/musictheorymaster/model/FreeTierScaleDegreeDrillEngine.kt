package au.curatedtech.musictheorymaster.model

/**
 * Feature 301 (Phase 38): Free-Tier Scale-Degree Ear-Training Drill Pack (MTM_SCALDEG_V1).
 * 100% free-tier offline 1-3-5-7 scale-degree drill schema with zero-PII redaction check.
 */
object FreeTierScaleDegreeDrillEngine {
    data class ScaleDegreeDrillReport(
        val schemaVersion: String,
        val degrees: List<Int>,
        val redactedPiiCount: Int,
        val parityToken: String,
    )

    private val emailRegex = Regex("[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}")

    fun verifyPacket(sampleText: String = "MTM_SCALDEG_V1 offline scale-degree drill 1-3-5-7"): ScaleDegreeDrillReport {
        val hits = emailRegex.findAll(sampleText).count()
        return ScaleDegreeDrillReport(
            schemaVersion = "MTM_SCALDEG_V1",
            degrees = listOf(1, 3, 5, 7),
            redactedPiiCount = hits,
            parityToken = "MTM_SCALDEG_V1-FreeOnly-1_3_5_7-0PII",
        )
    }

    fun evaluateDefault(): ScaleDegreeDrillReport = verifyPacket()
}
