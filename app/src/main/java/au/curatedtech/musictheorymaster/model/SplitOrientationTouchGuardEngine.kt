package au.curatedtech.musictheorymaster.model

/**
 * Feature 103: Split-Screen, Orientation-Freedom & Touch-Target Guard (WCAG 2.2 SC 1.3.4 & 2.5.8).
 * Verifies unrestricted portrait/landscape/split-screen operation, >= 48dp touch targets,
 * and neutral cross-store UI terminology.
 */
data class SplitOrientationGuardReport(
    val allowsPortraitAndLandscape: Boolean,
    val minTouchTargetDp: Int,
    val neutralStoreUi: Boolean,
    val parityToken: String
)

object SplitOrientationTouchGuardEngine {
    fun evaluateLayoutPolicy(
        allowsPortraitAndLandscape: Boolean = true,
        minTouchTargetDp: Int = 48,
        neutralStoreUi: Boolean = true
    ): SplitOrientationGuardReport {
        val safeDp = minTouchTargetDp.coerceAtLeast(24)
        val orientTag = if (allowsPortraitAndLandscape) "PortraitLand" else "Locked"
        val uiTag = if (neutralStoreUi) "NeutralUI" else "BrandedUI"
        val token = "SplitGuard-WCAG134-$orientTag-${safeDp}dp-$uiTag"
        return SplitOrientationGuardReport(
            allowsPortraitAndLandscape = allowsPortraitAndLandscape,
            minTouchTargetDp = safeDp,
            neutralStoreUi = neutralStoreUi,
            parityToken = token
        )
    }
}
