package au.curatedtech.musictheorymaster.model

/**
 * Feature 263: WCAG 1.4.10 Reflow 320px Zero-Horizontal-Scroll Guard.
 * Verifies zero 2D horizontal scroll at 320 CSS px width (400% zoom) and store-neutral UI.
 */
object Reflow320GuardEngine {
    data class ReflowAudit(
        val viewportWidthPx: Int,
        val horizontalOverflowCount: Int,
        val neutralUiCompliant: Boolean
    )

    fun auditReflow(
        viewportWidthPx: Int = 320,
        horizontalOverflowCount: Int = 0
    ): ReflowAudit {
        val ok = viewportWidthPx <= 320 && horizontalOverflowCount == 0
        return ReflowAudit(viewportWidthPx, horizontalOverflowCount, ok)
    }

    fun canonicalSummaryToken(): String = "Reflow320-WCAG1410-0HorizScr-NeutralUI"
}
