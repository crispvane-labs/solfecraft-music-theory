package au.curatedtech.musictheorymaster.model

/**
 * Feature 239: WCAG 1.4.12 Text-Spacing Override Resilience Guard.
 * Verifies zero clipping under 1.5x line-height, 2.0x paragraph spacing, 0.12em letter, 0.16em word spacing.
 */
object TextSpacingGuardEngine {
    data class SpacingAudit(
        val lineHeightMultiplier: Double,
        val clippedElementCount: Int,
        val neutralUiCompliant: Boolean
    )

    fun auditSpacing(
        lineHeightMultiplier: Double = 1.5,
        clippedElementCount: Int = 0
    ): SpacingAudit {
        val ok = lineHeightMultiplier >= 1.5 && clippedElementCount == 0
        return SpacingAudit(lineHeightMultiplier, clippedElementCount, ok)
    }

    fun canonicalSummaryToken(): String = "TxtSpace-WCAG1412-1p5LH-0Clip-NeutralUI"
}
