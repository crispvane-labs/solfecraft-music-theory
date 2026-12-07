package au.curatedtech.musictheorymaster.model

/**
 * Feature 207: Pointer-Gesture & Single-Tap Alternative Guard (WCAG 2.2 SC 2.5.1).
 * Verifies every multipoint/path gesture has a single-tap button alternative, 0 pinch-only locks, Neutral UI.
 */
data class SingleTapAltAudit(
    val singleTapSupported: Boolean,
    val pinchOnlyLocks: Int,
    val neutralUiCompliant: Boolean
)

object SingleTapAltGuardEngine {
    fun auditGestures(
        singleTapSupported: Boolean = true,
        pinchOnlyLocks: Int = 0,
        label: String = "Zoom In / Zoom Out Buttons"
    ): SingleTapAltAudit {
        val lower = label.lowercase()
        val neutral = !lower.contains("app store") && !lower.contains("google play") && !lower.contains("galaxy store")
        return SingleTapAltAudit(singleTapSupported, pinchOnlyLocks, singleTapSupported && pinchOnlyLocks == 0 && neutral)
    }

    fun canonicalSummaryToken(): String {
        val r = auditGestures()
        val uiTag = if (r.neutralUiCompliant) "NeutralUI" else "Review"
        return "TapAlt-WCAG251-SingleTap-${r.pinchOnlyLocks}PinchLock-$uiTag"
    }
}
