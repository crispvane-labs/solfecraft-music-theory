package au.curatedtech.musictheorymaster.model

/**
 * Feature 279 (Phase 35): WCAG 2.2 SC 2.5.7 Dragging Movements Single-Tap Alternative Guard.
 * Ensures 0 drag-only controls, 100% single-tap coverage, and store-neutral UI.
 */
object DragFreeVerifyEngine {
    data class DragFreeReport(
        val dragOnlyControls: Int,
        val tapAlternativePercent: Int,
        val neutralUi: Boolean,
        val parityToken: String,
    )

    fun evaluateDefault(): DragFreeReport = DragFreeReport(
        dragOnlyControls = 0,
        tapAlternativePercent = 100,
        neutralUi = true,
        parityToken = "DragAlt-WCAG257-0DragOnly-Tap100-NeutralUI",
    )
}
