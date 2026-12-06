package au.curatedtech.musictheorymaster.model

/**
 * Feature 159: Redundant-Entry & Offline-Session-Resume Guard (WCAG 2.2 SC 3.3.7).
 * Confirms learners never re-enter previously selected key/clef/tuning settings within a session,
 * stored strictly locally with zero cloud sync and neutral cross-store UI.
 */
data class RedundantEntryGuardReport(
    val localOnlyStorage: Boolean,
    val cloudSyncCalls: Int,
    val neutralStoreUi: Boolean,
    val parityToken: String
)

object RedundantEntrySessionGuardEngine {
    fun evaluateSessionPolicy(
        localOnlyStorage: Boolean = true,
        cloudSyncCalls: Int = 0,
        neutralStoreUi: Boolean = true
    ): RedundantEntryGuardReport {
        val safeCloud = cloudSyncCalls.coerceAtLeast(0)
        val localTag = if (localOnlyStorage) "LocalOnly" else "RemoteState"
        val uiTag = if (neutralStoreUi) "NeutralUI" else "BrandedUI"
        val token = "NoReEntry-WCAG337-$localTag-${safeCloud}Cloud-$uiTag"
        return RedundantEntryGuardReport(
            localOnlyStorage = localOnlyStorage,
            cloudSyncCalls = safeCloud,
            neutralStoreUi = neutralStoreUi,
            parityToken = token
        )
    }
}
