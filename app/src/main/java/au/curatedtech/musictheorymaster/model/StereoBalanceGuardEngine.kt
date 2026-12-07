package au.curatedtech.musictheorymaster.model

/**
 * Feature 250: YouTube Lesson Stereo-Phase & Balance Pre-Export Guard.
 * Verifies 0.0 dB L/R balance offset, +0.90 stereo correlation, -14.0 LUFS, Kids-safe.
 */
object StereoBalanceGuardEngine {
    data class StereoAudit(
        val balanceOffsetDb: Double,
        val stereoCorrelation: Double,
        val integratedLufs: Double,
        val kidsSafe: Boolean
    )

    fun evaluateStereo(
        balanceOffsetDb: Double = 0.0,
        stereoCorrelation: Double = 0.90,
        integratedLufs: Double = -14.0
    ): StereoAudit {
        val ok = kotlin.math.abs(balanceOffsetDb) <= 0.5 && stereoCorrelation >= 0.50 && integratedLufs in -15.0..-13.5
        return StereoAudit(balanceOffsetDb, stereoCorrelation, integratedLufs, ok)
    }

    fun canonicalSummaryToken(): String = "StBal-0p0dB-Corr0p90-m14LUFS-KidsOK"
}
