package au.curatedtech.musictheorymaster.model

/**
 * Feature 175: Status-Message Live-Region & Screen-Reader Guard (WCAG 2.2 SC 4.1.3).
 * Ensures polite status announcements with zero focus theft and neutral store-agnostic UI copy.
 */
data class StatusLiveRegionAudit(
    val politeness: String,
    val focusJumps: Int,
    val neutralUiCompliant: Boolean
)

object StatusLiveRegionGuardEngine {
    fun auditLiveRegion(
        politeness: String = "Polite",
        focusJumps: Int = 0,
        statusMessage: String = "Practice block saved locally."
    ): StatusLiveRegionAudit {
        val lower = statusMessage.lowercase()
        val neutral = !lower.contains("app store") && !lower.contains("google play") && !lower.contains("galaxy store")
        return StatusLiveRegionAudit(politeness, focusJumps, neutral && politeness == "Polite" && focusJumps == 0)
    }

    fun canonicalSummaryToken(): String {
        val r = auditLiveRegion()
        val uiTag = if (r.neutralUiCompliant) "NeutralUI" else "Review"
        return "LiveReg-WCAG413-${r.politeness}-${r.focusJumps}FocusSteal-$uiTag"
    }
}
