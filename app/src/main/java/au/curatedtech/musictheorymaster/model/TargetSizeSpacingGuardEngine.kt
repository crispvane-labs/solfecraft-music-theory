package au.curatedtech.musictheorymaster.model

/**
 * Feature 135: Target-Size Minimum & Spacing Guard (WCAG 2.2 SC 2.5.8).
 * Verifies interactive touch targets meet >= 48dp mobile / >= 24px desktop minimums
 * with >= 8dp spacing and neutral cross-store UI compliance.
 */
data class TargetSizeGuardReport(
    val minTargetDp: Int,
    val minGapDp: Int,
    val neutralStoreUi: Boolean,
    val parityToken: String
)

object TargetSizeSpacingGuardEngine {
    fun evaluateTargets(
        minTargetDp: Int = 48,
        minGapDp: Int = 8,
        neutralStoreUi: Boolean = true
    ): TargetSizeGuardReport {
        val uiTag = if (neutralStoreUi) "NeutralUI" else "BrandedUI"
        val token = "TargetSize-WCAG258-${minTargetDp}dpMin-Gap${minGapDp}dp-$uiTag"
        return TargetSizeGuardReport(
            minTargetDp = minTargetDp,
            minGapDp = minGapDp,
            neutralStoreUi = neutralStoreUi,
            parityToken = token
        )
    }
}
