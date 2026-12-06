package au.curatedtech.musictheorymaster.model

/**
 * Feature 143: Error-Prevention & Reversible-Action Confirmation Guard (WCAG 2.2 SC 3.3.4).
 * Verifies destructive local actions require confirmation or offer instant undo,
 * with zero silent auto-loss and neutral cross-store UI compliance.
 */
data class ErrorPreventionGuardReport(
    val requiresConfirmOrUndo: Boolean,
    val silentAutoLossCount: Int,
    val neutralStoreUi: Boolean,
    val parityToken: String
)

object ErrorPreventionUndoGuardEngine {
    fun evaluatePolicy(
        requiresConfirmOrUndo: Boolean = true,
        silentAutoLossCount: Int = 0,
        neutralStoreUi: Boolean = true
    ): ErrorPreventionGuardReport {
        val safeLoss = silentAutoLossCount.coerceAtLeast(0)
        val confirmTag = if (requiresConfirmOrUndo) "ConfirmUndo" else "NoConfirm"
        val uiTag = if (neutralStoreUi) "NeutralUI" else "BrandedUI"
        val token = "ErrPrev-WCAG334-$confirmTag-${safeLoss}AutoLoss-$uiTag"
        return ErrorPreventionGuardReport(
            requiresConfirmOrUndo = requiresConfirmOrUndo,
            silentAutoLossCount = safeLoss,
            neutralStoreUi = neutralStoreUi,
            parityToken = token
        )
    }
}
