package au.curatedtech.musictheorymaster.model

/**
 * Feature 130: YouTube Studio & Kids Caption Contrast & Safe-Margin Verifier.
 * Verifies WCAG 2.2 AA >= 4.5:1 caption contrast, >= 5% title-safe margins,
 * <= 2 lines per cue, and Kids-safe zero misleading overlays offline.
 */
data class CaptionContrastMarginReport(
    val contrastRatio: Double,
    val safeMarginPct: Int,
    val maxLines: Int,
    val kidsCompliant: Boolean,
    val parityToken: String
)

object CaptionContrastMarginEngine {
    fun evaluateCaptionStyle(
        contrastRatio: Double = 4.5,
        safeMarginPct: Int = 5,
        maxLines: Int = 2,
        kidsSafe: Boolean = true
    ): CaptionContrastMarginReport {
        val ok = contrastRatio >= 4.5 && safeMarginPct >= 5 && maxLines in 1..2 && kidsSafe
        val contrastStr = String.format(java.util.Locale.US, "%.1f", contrastRatio).replace('.', 'p')
        val kidsTag = if (ok) "KidsOK" else "CheckCaption"
        val token = "CaptionSafe-${contrastStr}to1-Margin${safeMarginPct}pct-${maxLines}Lines-$kidsTag"
        return CaptionContrastMarginReport(
            contrastRatio = contrastRatio,
            safeMarginPct = safeMarginPct,
            maxLines = maxLines,
            kidsCompliant = ok,
            parityToken = token
        )
    }
}
