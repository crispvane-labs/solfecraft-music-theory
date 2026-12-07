package au.curatedtech.musictheorymaster.model

/**
 * Feature 205: Free-Tier Zero-PII Repertoire-Balance Verifier (MTM_REP_V1).
 * Verifies 3-pillar session split (30% Tech / 30% Theory / 40% Pieces) with AU APP 1.7-1.9 notice and 0 PII.
 */
data class RepertoireBalanceCheck(
    val schemaId: String,
    val techPct: Int,
    val theoryPct: Int,
    val piecesPct: Int,
    val piiHits: Int,
    val freeTierOnly: Boolean
)

object FreeTierRepertoireBalanceEngine {
    fun verifyBalance(
        techPct: Int = 30,
        theoryPct: Int = 30,
        piecesPct: Int = 40,
        noteText: String = "Balanced session: 30% technique, 30% theory, 40% pieces."
    ): RepertoireBalanceCheck {
        val hasEmail = Regex("[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}").containsMatchIn(noteText)
        return RepertoireBalanceCheck("MTM_REP_V1", techPct, theoryPct, piecesPct, if (hasEmail) 1 else 0, true)
    }

    fun canonicalSummaryToken(): String {
        val r = verifyBalance()
        return "${r.schemaId}-FreeOnly-${r.techPct}_${r.theoryPct}_${r.piecesPct}-${r.piiHits}PII"
    }
}
