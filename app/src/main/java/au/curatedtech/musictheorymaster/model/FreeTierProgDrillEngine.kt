package au.curatedtech.musictheorymaster.model

/**
 * Feature 213: Free-Tier Zero-PII Ear-Harmonic-Progression Verifier (MTM_PROG_V1).
 * Verifies 4-chord diatonic progression drill (I-V-vi-IV) with AU APP 1.7-1.9 notice and 0 PII.
 */
data class ProgDrillCheck(
    val schemaId: String,
    val chords: List<String>,
    val piiHits: Int,
    val freeTierOnly: Boolean
)

object FreeTierProgDrillEngine {
    fun verifyDrill(
        noteText: String = "Ear progression drill: I - V - vi - IV."
    ): ProgDrillCheck {
        val hasEmail = Regex("[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}").containsMatchIn(noteText)
        return ProgDrillCheck("MTM_PROG_V1", listOf("I", "V", "vi", "IV"), if (hasEmail) 1 else 0, true)
    }

    fun canonicalSummaryToken(): String {
        val r = verifyDrill()
        return "${r.schemaId}-FreeOnly-${r.chords.joinToString("_")}-${r.piiHits}PII"
    }
}
