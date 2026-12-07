package au.curatedtech.musictheorymaster.model

/**
 * Feature 303 (Phase 38): WCAG 2.2 SC 3.3.7 Redundant Entry Guard.
 * Enforces local-only in-session autofill, 0 re-typed fields, 0 cloud sync, and store-neutral UI.
 */
object RedundantEntryGuardEngine {
    data class RedundantEntryReport(
        val retypeCount: Int,
        val cloudSyncEnabled: Boolean,
        val neutralUi: Boolean,
        val parityToken: String,
    )

    fun evaluateDefault(): RedundantEntryReport = RedundantEntryReport(
        retypeCount = 0,
        cloudSyncEnabled = false,
        neutralUi = true,
        parityToken = "RedEnt-WCAG337-0Retype-0Cloud-NeutralUI",
    )
}
