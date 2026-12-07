package au.curatedtech.musictheorymaster.model

/**
 * Feature 257: Zero-Mic Cross-Rhythm 4:3 & 5:3 Polyrhythm Step Calculator.
 * Deterministic LCM pulse grids: 4:3 = 12 pulses, 5:3 = 15 pulses.
 */
object CrossRhythmCalcEngine {
    data class CrossRhythmSpec(
        val fourVsThreePulses: Int,
        val fiveVsThreePulses: Int
    )

    val reference = CrossRhythmSpec(
        fourVsThreePulses = 12,
        fiveVsThreePulses = 15
    )

    fun canonicalSummaryToken(): String =
        "CrossRhy-4v3_${reference.fourVsThreePulses}p-5v3_${reference.fiveVsThreePulses}p-NoMic"
}
