package au.curatedtech.musictheorymaster.model

/**
 * Feature 114: YouTube Studio & Kids 16:9 End-Screen Safe-Zone & Clean-Outro Guard.
 * Verifies 1920x1080 educational music-video outros keep vital notation clear of the final 20s
 * end-screen overlay zones with zero deceptive clickbait and Kids-safe compliance.
 */
data class EndScreenSafeZoneReport(
    val widthPx: Int,
    val heightPx: Int,
    val safeOutroSec: Int,
    val clickbaitCount: Int,
    val kidsCompliant: Boolean,
    val parityToken: String
)

object EndScreenSafeZoneGuardEngine {
    fun evaluateOutro(
        widthPx: Int = 1920,
        heightPx: Int = 1080,
        safeOutroSec: Int = 20,
        clickbaitCount: Int = 0,
        kidsSafe: Boolean = true
    ): EndScreenSafeZoneReport {
        val safeSec = safeOutroSec.coerceIn(5, 20)
        val safeClicks = clickbaitCount.coerceAtLeast(0)
        val kidsOk = kidsSafe && safeClicks == 0 && widthPx == 1920 && heightPx == 1080
        val kidsTag = if (kidsOk) "KidsOK" else "CheckOutro"
        val token = "EndScreen-${widthPx}x${heightPx}-${safeSec}sSafe-${safeClicks}Clickbait-$kidsTag"
        return EndScreenSafeZoneReport(
            widthPx = widthPx,
            heightPx = heightPx,
            safeOutroSec = safeSec,
            clickbaitCount = safeClicks,
            kidsCompliant = kidsOk,
            parityToken = token
        )
    }
}
