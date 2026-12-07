package au.curatedtech.musictheorymaster.model

/**
 * Feature 186: YouTube Studio & Kids End-Card Safe-Margin & Audio-Fade Precheck.
 * Deterministic offline check for smooth 2s audio fade-out, 0 loudness jumps, and 16:9 safe margin.
 */
data class EndCardFadeResult(
    val fadeOutSec: Int,
    val loudnessJumps: Int,
    val aspectRatio: String,
    val kidsSafe: Boolean
)

object EndCardFadePrecheckEngine {
    fun evaluateEndCard(
        fadeOutSec: Int = 2,
        loudnessJumps: Int = 0,
        aspectRatio: String = "16x9"
    ): EndCardFadeResult {
        val safe = fadeOutSec >= 2 && loudnessJumps == 0 && aspectRatio == "16x9"
        return EndCardFadeResult(fadeOutSec, loudnessJumps, aspectRatio, safe)
    }

    fun canonicalSummaryToken(): String {
        val r = evaluateEndCard()
        val tag = if (r.kidsSafe) "KidsOK" else "Review"
        return "EndFade-${r.fadeOutSec}sOut-${r.loudnessJumps}LoudJump-${r.aspectRatio}Safe-$tag"
    }
}
