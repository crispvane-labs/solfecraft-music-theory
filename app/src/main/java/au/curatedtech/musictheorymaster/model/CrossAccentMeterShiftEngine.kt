package au.curatedtech.musictheorymaster.model

/**
 * Feature 193: Zero-Mic Cross-Accent & Meter-Shift Trainer.
 * Pairs a 3/4 bar (3 beats) with a 4/4 bar (4 beats) = 7 total beats with zero mic permission.
 */
data class MeterShiftSpec(
    val bar1Beats: Int,
    val bar2Beats: Int,
    val totalBeats: Int
)

object CrossAccentMeterShiftEngine {
    val reference = MeterShiftSpec(bar1Beats = 3, bar2Beats = 4, totalBeats = 7)

    fun canonicalSummaryToken(): String =
        "MeterShift-${reference.bar1Beats}_4to${reference.bar2Beats}_4-${reference.totalBeats}Beats-NoMic"
}
