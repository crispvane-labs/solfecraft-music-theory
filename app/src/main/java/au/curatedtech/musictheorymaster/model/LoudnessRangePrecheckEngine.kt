package au.curatedtech.musictheorymaster.model

/**
 * Feature 210: YouTube Studio & Kids Audio-LUFS Dynamic-Range (LRA) Precheck.
 * Deterministic offline check verifying -14 LUFS integrated loudness and <= 8.0 LU LRA.
 */
data class LoudnessRangeResult(
    val integratedLufs: Int,
    val lraLu: Double,
    val kidsSafe: Boolean
)

object LoudnessRangePrecheckEngine {
    fun evaluateMaster(integratedLufs: Int = -14, lraLu: Double = 6.5): LoudnessRangeResult {
        val safe = integratedLufs in -16..-13 && lraLu in 2.0..8.0
        return LoudnessRangeResult(integratedLufs, lraLu, safe)
    }

    fun canonicalSummaryToken(): String {
        val r = evaluateMaster()
        val lufsTag = if (r.integratedLufs < 0) "m${-r.integratedLufs}" else "${r.integratedLufs}"
        val lraStr = "%.1f".format(java.util.Locale.US, r.lraLu).replace('.', 'p')
        val tag = if (r.kidsSafe) "KidsOK" else "Review"
        return "LraSpec-${lufsTag}LUFS-LRA${lraStr}LU-$tag"
    }
}
