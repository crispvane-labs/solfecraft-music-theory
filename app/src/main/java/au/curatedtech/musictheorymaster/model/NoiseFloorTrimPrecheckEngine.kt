package au.curatedtech.musictheorymaster.model

/**
 * Feature 194: YouTube Studio & Kids Audio-Noise-Floor & Silence-Trim Precheck.
 * Deterministic offline check verifying <= -60 dBFS noise floor and <= 1s leading silence trim.
 */
data class NoiseFloorTrimResult(
    val noiseFloorDbfs: Int,
    val leadingSilenceSec: Int,
    val kidsSafe: Boolean
)

object NoiseFloorTrimPrecheckEngine {
    fun evaluateAudio(noiseFloorDbfs: Int = -60, leadingSilenceSec: Int = 1): NoiseFloorTrimResult {
        val safe = noiseFloorDbfs <= -60 && leadingSilenceSec in 0..1
        return NoiseFloorTrimResult(noiseFloorDbfs, leadingSilenceSec, safe)
    }

    fun canonicalSummaryToken(): String {
        val r = evaluateAudio()
        val nf = if (r.noiseFloorDbfs < 0) "m${-r.noiseFloorDbfs}" else "${r.noiseFloorDbfs}"
        val tag = if (r.kidsSafe) "KidsOK" else "Review"
        return "NoiseFloor-${nf}dBFS-Trim${r.leadingSilenceSec}s-$tag"
    }
}
