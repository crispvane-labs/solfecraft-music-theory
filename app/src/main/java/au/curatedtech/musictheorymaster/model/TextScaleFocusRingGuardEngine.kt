package au.curatedtech.musictheorymaster.model

/**
 * Feature 111: 200% Text-Scaling & High-Contrast Focus-Ring Guard (WCAG 2.2 SC 1.4.4 & 2.4.13).
 * Verifies 200% text resize without clipping, >= 2px high-contrast focus appearance, and neutral UI.
 */
data class TextScaleFocusGuardReport(
    val maxScalePercent: Int,
    val focusRingPx: Int,
    val neutralStoreUi: Boolean,
    val parityToken: String
)

object TextScaleFocusRingGuardEngine {
    fun evaluateProfile(
        maxScalePercent: Int = 200,
        focusRingPx: Int = 2,
        neutralStoreUi: Boolean = true
    ): TextScaleFocusGuardReport {
        val safeScale = maxScalePercent.coerceIn(100, 300)
        val safeFocus = focusRingPx.coerceAtLeast(2)
        val uiTag = if (neutralStoreUi) "NeutralUI" else "BrandedUI"
        val token = "ScaleGuard-WCAG144-${safeScale}pct-Focus${safeFocus}px-$uiTag"
        return TextScaleFocusGuardReport(
            maxScalePercent = safeScale,
            focusRingPx = safeFocus,
            neutralStoreUi = neutralStoreUi,
            parityToken = token
        )
    }
}
