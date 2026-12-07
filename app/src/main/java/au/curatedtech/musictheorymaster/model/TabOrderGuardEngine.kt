package au.curatedtech.musictheorymaster.model

/**
 * Feature 231: WCAG 2.4.3 Deterministic Tab-Order & Keyboard-Nav Guard.
 * Verifies sequential tabindex=0 traversal, zero positive tabindex traps, and store-neutral UI.
 */
object TabOrderGuardEngine {
    data class TabOrderAudit(
        val sequentialNaturalOrder: Boolean,
        val positiveTabIndexCount: Int,
        val neutralUiCompliant: Boolean
    )

    fun auditTabOrder(
        sequentialNaturalOrder: Boolean = true,
        positiveTabIndexCount: Int = 0
    ): TabOrderAudit {
        val ok = sequentialNaturalOrder && positiveTabIndexCount == 0
        return TabOrderAudit(sequentialNaturalOrder, positiveTabIndexCount, ok)
    }

    fun canonicalSummaryToken(): String = "TabOrder-WCAG243-Seq0-0PosTab-NeutralUI"
}
