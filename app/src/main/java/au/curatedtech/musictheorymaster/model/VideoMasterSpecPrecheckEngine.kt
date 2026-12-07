package au.curatedtech.musictheorymaster.model

/**
 * Feature 170: YouTube Studio & Kids Video-Bitrate & Frame-Rate Spec Precheck.
 * Deterministic offline precheck for 1080p / 30fps / 8 Mbps / sRGB educational uploads.
 */
data class VideoMasterSpecResult(
    val heightPx: Int,
    val fps: Int,
    val bitrateMbps: Int,
    val colorSpace: String,
    val kidsSafe: Boolean
)

object VideoMasterSpecPrecheckEngine {
    fun evaluateSpec(
        heightPx: Int = 1080,
        fps: Int = 30,
        bitrateMbps: Int = 8,
        colorSpace: String = "sRGB",
        flashHz: Double = 0.0
    ): VideoMasterSpecResult {
        val safe = heightPx >= 1080 && fps in 24..60 && bitrateMbps in 5..12 && colorSpace == "sRGB" && flashHz <= 2.0
        return VideoMasterSpecResult(heightPx, fps, bitrateMbps, colorSpace, safe)
    }

    fun canonicalSummaryToken(): String {
        val res = evaluateSpec()
        val tag = if (res.kidsSafe) "KidsOK" else "Review"
        return "VideoSpec-${res.heightPx}p-${res.fps}fps-${res.bitrateMbps}Mbps-$tag"
    }
}
