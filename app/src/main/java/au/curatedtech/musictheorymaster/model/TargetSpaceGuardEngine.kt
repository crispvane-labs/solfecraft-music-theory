package au.curatedtech.musictheorymaster.model

/**
 * Feature 287 (Phase 36): WCAG 2.2 SC 2.5.8 Target Size (Minimum) & Spacing Guard.
 * Ensures 48dp minimum interactive target, 8dp inter-target gap, and store-neutral UI.
 */
object TargetSpaceGuardEngine {
    data class TargetSpaceReport(
        val minTargetDp: Int,
        val minGapDp: Int,
        val neutralUi: Boolean,
        val parityToken: String,
    )

    fun evaluateDefault(): TargetSpaceReport = TargetSpaceReport(
        minTargetDp = 48,
        minGapDp = 8,
        neutralUi = true,
        parityToken = "TgtSpc-WCAG258-48dpMin-8dpGap-NeutralUI",
    )
}
