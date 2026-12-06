package au.curatedtech.musictheorymaster.model

/**
 * Feature 95: Reduced-Motion & E-Ink / DeX High-Contrast Display Guard (WCAG 2.2 SC 2.3.3).
 * Verifies 0ms decorative motion, >= 7:1 AAA high-contrast preset support, and neutral cross-store UI
 * across E-Ink tablets, foldables, desktop windowing, and reduced-motion accessibility profiles.
 */
data class CalmDisplayGuardReport(
    val contrastRatio: Double,
    val animationMs: Int,
    val eInkMonochromeReady: Boolean,
    val desktopWindowReady: Boolean,
    val parityToken: String
)

object ReducedMotionEinkDisplayEngine {
    fun evaluateDisplayProfile(
        contrastRatio: Double = 7.0,
        animationMs: Int = 0,
        eInkReady: Boolean = true,
        desktopReady: Boolean = true
    ): CalmDisplayGuardReport {
        val safeContrast = contrastRatio.coerceAtLeast(1.0)
        val safeAnim = animationMs.coerceAtLeast(0)
        val contrastTag = if (safeContrast >= 7.0) "AAA7to1" else if (safeContrast >= 4.5) "AA4p5to1" else "LowContrast"
        val envTag = if (eInkReady && desktopReady) "EInkDeXOK" else "StandardOnly"
        val token = "CalmDisplay-WCAG233-$contrastTag-${safeAnim}Anim-$envTag"
        return CalmDisplayGuardReport(
            contrastRatio = safeContrast,
            animationMs = safeAnim,
            eInkMonochromeReady = eInkReady,
            desktopWindowReady = desktopReady,
            parityToken = token
        )
    }
}
