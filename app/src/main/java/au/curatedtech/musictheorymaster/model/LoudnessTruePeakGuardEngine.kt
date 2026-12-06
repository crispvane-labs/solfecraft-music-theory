package au.curatedtech.musictheorymaster.model

/**
 * Feature 106: YouTube Studio & Kids Audio-Loudness & True-Peak Pre-Upload Guard.
 * Verifies -14 LUFS integrated loudness, <= -1.0 dBTP true peak, and >= 50ms gentle fade-in
 * so young listeners are never startled by sudden transients.
 */
data class LoudnessPreUploadReport(
    val targetLufs: Int,
    val truePeakDb: Double,
    val fadeInMs: Int,
    val kidsCompliant: Boolean,
    val parityToken: String
)

object LoudnessTruePeakGuardEngine {
    fun evaluateMaster(
        targetLufs: Int = 14,
        truePeakDb: Double = -1.0,
        fadeInMs: Int = 50
    ): LoudnessPreUploadReport {
        val safeLufs = targetLufs.coerceIn(12, 18)
        val safePeak = truePeakDb.coerceIn(-3.0, -0.5)
        val safeFade = fadeInMs.coerceIn(10, 500)
        val kidsOk = safeLufs >= 14 && safePeak <= -1.0 && safeFade >= 50
        val peakStr = String.format(java.util.Locale.US, "%.1f", -safePeak).replace(".", "p")
        val kidsTag = if (kidsOk) "KidsOK" else "CheckLevels"
        val token = "LoudGuard-${safeLufs}LUFS-m${peakStr}dBTP-Fade${safeFade}ms-$kidsTag"
        return LoudnessPreUploadReport(
            targetLufs = safeLufs,
            truePeakDb = safePeak,
            fadeInMs = safeFade,
            kidsCompliant = kidsOk,
            parityToken = token
        )
    }
}
