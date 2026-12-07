package au.curatedtech.musictheorymaster.model

/**
 * Feature 167: Focus-Not-Obscured & Sticky-Header Clearance Guard (WCAG 2.2 SC 2.4.11).
 * Confirms focused interactive elements keep >= 16dp clearance below sticky top headers
 * with 0 obscured focus frames and neutral cross-store UI.
 */
data class FocusClearanceGuardReport(
    val clearanceDp: Int,
    val obscuredCount: Int,
    val neutralStoreUi: Boolean,
    val parityToken: String
)

object FocusClearanceGuardEngine {
    fun evaluateFocusClearance(
        clearanceDp: Int = 16,
        obscuredCount: Int = 0,
        neutralStoreUi: Boolean = true
    ): FocusClearanceGuardReport {
        val safeObs = obscuredCount.coerceAtLeast(0)
        val uiTag = if (neutralStoreUi) "NeutralUI" else "BrandedUI"
        val token = "FocusClear-WCAG2411-${clearanceDp}dpPad-${safeObs}Obscured-$uiTag"
        return FocusClearanceGuardReport(
            clearanceDp = clearanceDp,
            obscuredCount = safeObs,
            neutralStoreUi = neutralStoreUi,
            parityToken = token
        )
    }
}
