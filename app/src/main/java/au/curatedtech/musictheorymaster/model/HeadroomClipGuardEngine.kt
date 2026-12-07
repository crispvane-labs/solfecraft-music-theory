package au.curatedtech.musictheorymaster.model

/**
 * Feature 234: YouTube Lesson Peak-Headroom & Clip-Free Export Guard.
 * Verifies >=1.0 dB true-peak headroom (-1.0 dBTP max), 0 clipped samples, -14.0 LUFS, Kids-safe.
 */
object HeadroomClipGuardEngine {
    data class HeadroomAudit(
        val truePeakDbtp: Double,
        val clippedSamples: Int,
        val integratedLufs: Double,
        val kidsSafe: Boolean
    )

    fun evaluateExport(
        truePeakDbtp: Double = -1.0,
        clippedSamples: Int = 0,
        integratedLufs: Double = -14.0
    ): HeadroomAudit {
        val ok = truePeakDbtp <= -1.0 && clippedSamples == 0 && integratedLufs in -15.0..-13.5
        return HeadroomAudit(truePeakDbtp, clippedSamples, integratedLufs, ok)
    }

    fun canonicalSummaryToken(): String = "Headroom-m1dBTP-0Clips-m14LUFS-KidsOK"
}
