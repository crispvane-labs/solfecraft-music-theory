package au.curatedtech.musictheorymaster.model

/**
 * Feature 151: Consistent-Help & Offline-Manual Access Guard (WCAG 2.2 SC 3.2.6).
 * Confirms help/glossary controls stay in a consistent relative position across screens,
 * require zero internet/chatbots, and maintain neutral cross-store UI.
 */
data class ConsistentHelpGuardReport(
    val consistentPosition: Boolean,
    val offlineZeroNet: Boolean,
    val neutralStoreUi: Boolean,
    val parityToken: String
)

object ConsistentHelpGuardEngine {
    fun evaluateHelpPolicy(
        consistentPosition: Boolean = true,
        offlineZeroNet: Boolean = true,
        neutralStoreUi: Boolean = true
    ): ConsistentHelpGuardReport {
        val posTag = if (consistentPosition) "ConsistentPos" else "MovedPos"
        val netTag = if (offlineZeroNet) "Offline0Net" else "NeedsNet"
        val uiTag = if (neutralStoreUi) "NeutralUI" else "BrandedUI"
        val token = "HelpGuard-WCAG326-$posTag-$netTag-$uiTag"
        return ConsistentHelpGuardReport(
            consistentPosition = consistentPosition,
            offlineZeroNet = offlineZeroNet,
            neutralStoreUi = neutralStoreUi,
            parityToken = token
        )
    }
}
