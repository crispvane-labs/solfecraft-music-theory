package au.curatedtech.musictheorymaster.model

/**
 * Feature 169: Zero-Mic Compound-Subdivision & Backbeat Accent Trainer.
 * Contrasts 4/4 backbeat accents (beats 2 & 4) with 6/8 compound accents (beats 1 & 4)
 * using purely deterministic math and zero microphone permissions.
 */
data class BackbeatPatternSpec(
    val meterLabel: String,
    val accentedBeats: List<Int>,
    val beatCount: Int,
    val accentTag: String
)

object BackbeatSubdivisionEngine {
    val patterns: List<BackbeatPatternSpec> = listOf(
        BackbeatPatternSpec("4/4", listOf(2, 4), 4, "4_4_B2B4"),
        BackbeatPatternSpec("6/8", listOf(1, 4), 6, "6_8_B1B4")
    )

    fun evaluateBackbeat(meterLabel: String): BackbeatPatternSpec =
        patterns.firstOrNull { it.meterLabel == meterLabel } ?: patterns.first()

    fun canonicalSummaryToken(): String =
        "BackbeatLab-${patterns[0].accentTag}-${patterns[1].accentTag}-NoMic"
}
