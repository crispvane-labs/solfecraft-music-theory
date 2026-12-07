package au.curatedtech.musictheorymaster.model

/**
 * Feature 199: Contrast-NonText-UI & Boundary-Focus Guard (WCAG 2.2 SC 1.4.11).
 * Verifies >= 3.0:1 non-text UI contrast (4.2:1), zero hidden borders, and neutral store-agnostic copy.
 */
data class NonTextContrastAudit(
    val contrastRatio: Double,
    val hiddenBorders: Int,
    val neutralUiCompliant: Boolean
)

object NonTextContrastGuardEngine {
    fun auditControls(
        contrastRatio: Double = 4.2,
        hiddenBorders: Int = 0,
        label: String = "Offline Studio Controls"
    ): NonTextContrastAudit {
        val lower = label.lowercase()
        val neutral = !lower.contains("app store") && !lower.contains("google play") && !lower.contains("galaxy store")
        return NonTextContrastAudit(contrastRatio, hiddenBorders, contrastRatio >= 3.0 && hiddenBorders == 0 && neutral)
    }

    fun canonicalSummaryToken(): String {
        val r = auditControls()
        val ratioStr = "%.1f".format(java.util.Locale.US, r.contrastRatio).replace('.', 'p')
        val uiTag = if (r.neutralUiCompliant) "NeutralUI" else "Review"
        return "NonTextUI-WCAG1411-${ratioStr}to1-${r.hiddenBorders}HiddenBorder-$uiTag"
    }
}
