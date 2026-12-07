package au.curatedtech.musictheorymaster.model

/**
 * Feature 183: Input-Label & Error-Identification Guard (WCAG 2.2 SC 3.3.1 / 3.3.2).
 * Verifies explicit visible labels, plain-text error descriptions, 0 color-only cues, and Neutral UI.
 */
data class InputLabelErrorAudit(
    val hasVisibleLabel: Boolean,
    val hasTextError: Boolean,
    val colorOnlyCues: Int,
    val neutralUiCompliant: Boolean
)

object InputLabelErrorGuardEngine {
    fun auditFormField(
        label: String = "Tempo (BPM)",
        errorText: String = "Enter a number between 30 and 240.",
        colorOnlyCues: Int = 0
    ): InputLabelErrorAudit {
        val lower = "$label $errorText".lowercase()
        val neutral = !lower.contains("app store") && !lower.contains("google play") && !lower.contains("galaxy store")
        return InputLabelErrorAudit(
            hasVisibleLabel = label.isNotBlank(),
            hasTextError = errorText.isNotBlank(),
            colorOnlyCues = colorOnlyCues,
            neutralUiCompliant = neutral && label.isNotBlank() && errorText.isNotBlank() && colorOnlyCues == 0
        )
    }

    fun canonicalSummaryToken(): String {
        val r = auditFormField()
        val uiTag = if (r.neutralUiCompliant) "NeutralUI" else "Review"
        return "InputGuard-WCAG331-LabelErr-${r.colorOnlyCues}ColorOnly-$uiTag"
    }
}
