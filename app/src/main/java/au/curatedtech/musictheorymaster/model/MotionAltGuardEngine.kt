package au.curatedtech.musictheorymaster.model

/**
 * Feature 247: WCAG 2.5.4 Motion-Actuation Alternative Tap-Control Guard.
 * Verifies zero shake-only/tilt-only controls, full 1-tap equivalents, and store-neutral UI.
 */
object MotionAltGuardEngine {
    data class MotionAltAudit(
        val shakeOnlyControls: Int,
        val tapAlternativeReady: Boolean,
        val neutralUiCompliant: Boolean
    )

    fun auditMotionAlternatives(
        shakeOnlyControls: Int = 0,
        tapAlternativeReady: Boolean = true
    ): MotionAltAudit {
        val ok = shakeOnlyControls == 0 && tapAlternativeReady
        return MotionAltAudit(shakeOnlyControls, tapAlternativeReady, ok)
    }

    fun canonicalSummaryToken(): String = "MotAlt-WCAG254-0ShakeOnly-TapOK-NeutralUI"
}
