package au.curatedtech.musictheorymaster.model

/**
 * Feature 82: Photosensitive-Safe (<= 3 Hz, WCAG 2.2 SC 2.3.1) Visual Beat Cue Bar
 * & Creator .srt / .vtt Subtitle Sync Exporter (-14 LUFS, Made for Kids, SynthNone).
 */

data class FlashSafeBeatCaptionPlan(
    val bpm: Int,
    val flashRateHz: Double,
    val isFlashSafe: Boolean,
    val loudnessLufs: Double,
    val madeForKidsSafe: Boolean,
    val srtContent: String,
    val vttContent: String,
    val parityToken: String,
)

object FlashSafeBeatCueCaptionEngine {

    const val MAX_SAFE_FLASH_HZ = 3.0

    fun buildBeatCaptionPlan(
        bpm: Int = 120,
        loudnessLufs: Double = -14.0,
        madeForKidsSafe: Boolean = true,
    ): FlashSafeBeatCaptionPlan {
        val safeBpm = bpm.coerceIn(40, 180)
        val hz = safeBpm / 60.0
        val flashSafe = hz <= MAX_SAFE_FLASH_HZ
        val safeLufs = loudnessLufs.coerceIn(-24.0, -14.0)
        val lufsInt = kotlin.math.abs(safeLufs.toInt())
        val hzInt = kotlin.math.round(hz).toInt()

        val srt = buildString {
            appendLine("1")
            appendLine("00:00:00,000 --> 00:00:02,000")
            appendLine("[Beat 1-4] C Major Cadence • Count: 1 - 2 - 3 - 4")
            appendLine()
            appendLine("2")
            appendLine("00:00:02,000 --> 00:00:04,000")
            appendLine("[Resolution] Dominant V7 resolves to Tonic I")
        }
        val vtt = buildString {
            appendLine("WEBVTT")
            appendLine()
            appendLine("00:00:00.000 --> 00:00:02.000")
            appendLine("[Beat 1-4] C Major Cadence • Count: 1 - 2 - 3 - 4")
            appendLine()
            appendLine("00:00:02.000 --> 00:00:04.000")
            appendLine("[Resolution] Dominant V7 resolves to Tonic I")
        }
        val safetyTag = if (flashSafe) "${hzInt}HzFlashSafe" else "${hzInt}HzFlashWarn"
        val kidsTag = if (madeForKidsSafe) "KidsOK" else "General"
        val token = "BeatCue-$safetyTag-SRTVTT-${lufsInt}LUFS-$kidsTag"

        return FlashSafeBeatCaptionPlan(
            bpm = safeBpm,
            flashRateHz = hz,
            isFlashSafe = flashSafe,
            loudnessLufs = safeLufs,
            madeForKidsSafe = madeForKidsSafe,
            srtContent = srt,
            vttContent = vtt,
            parityToken = token,
        )
    }
}
