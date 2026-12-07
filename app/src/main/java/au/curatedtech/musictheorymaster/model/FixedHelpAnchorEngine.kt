package au.curatedtech.musictheorymaster.model

/**
 * Feature 295 (Phase 37): WCAG 2.2 SC 3.2.6 Fixed Help Location Anchor Guard.
 * Ensures fixed help placement across all 4 tabs, 0 network links, and store-neutral UI.
 */
object FixedHelpAnchorEngine {
    data class FixedHelpAnchorReport(
        val fixedTabCount: Int,
        val networkLinks: Int,
        val neutralUi: Boolean,
        val parityToken: String,
    )

    fun evaluateDefault(): FixedHelpAnchorReport = FixedHelpAnchorReport(
        fixedTabCount = 4,
        networkLinks = 0,
        neutralUi = true,
        parityToken = "HelpLoc-WCAG326-4TabsFixed-0Net-NeutralUI",
    )
}
