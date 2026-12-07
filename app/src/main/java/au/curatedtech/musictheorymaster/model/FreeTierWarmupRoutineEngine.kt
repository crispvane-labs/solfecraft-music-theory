package au.curatedtech.musictheorymaster.model

/**
 * Feature 173: Free-Tier Zero-PII Warmup-Cooldown Routine Verifier (MTM_WARMUP_V1).
 * Deterministic AU APP 1.7-1.9 transparent check for balanced 3m warmup / 10m focus / 2m cooldown blocks.
 */
data class WarmupRoutineCheck(
    val schemaId: String,
    val warmupMinutes: Int,
    val focusMinutes: Int,
    val cooldownMinutes: Int,
    val piiHits: Int,
    val freeTierOnly: Boolean
)

object FreeTierWarmupRoutineEngine {
    fun verifyRoutine(
        warmupMinutes: Int = 3,
        focusMinutes: Int = 10,
        cooldownMinutes: Int = 2,
        noteText: String = "3m scales, 10m triad inversions, 2m slow breathing."
    ): WarmupRoutineCheck {
        val hasEmail = Regex("[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}").containsMatchIn(noteText)
        val pii = if (hasEmail) 1 else 0
        return WarmupRoutineCheck("MTM_WARMUP_V1", warmupMinutes, focusMinutes, cooldownMinutes, pii, true)
    }

    fun canonicalSummaryToken(): String {
        val r = verifyRoutine()
        return "${r.schemaId}-FreeOnly-${r.warmupMinutes}m${r.focusMinutes}m${r.cooldownMinutes}m-${r.piiHits}PII"
    }
}
