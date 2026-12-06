package au.curatedtech.musictheorymaster.model

/**
 * Feature 113: Zero-Mic Compound-Meter Subdivision & Grouping Trainer (6/8 vs. 3/4).
 * Contrasts compound duple (6/8 = 2 dotted-quarter beats of 3+3 eighths) against
 * simple triple (3/4 = 3 quarter beats of 2+2+2 eighths) with zero microphone permission.
 */
data class CompoundMeterComparison(
    val compoundLabel: String,
    val simpleLabel: String,
    val compoundAccents: List<Int>,
    val simpleAccents: List<Int>,
    val parityToken: String
)

object CompoundMeterGroupingEngine {
    fun buildSixEightVsThreeFour(): CompoundMeterComparison = CompoundMeterComparison(
        compoundLabel = "6/8 Compound Duple (2 dotted-quarter beats: 1-2-3, 4-5-6)",
        simpleLabel = "3/4 Simple Triple (3 quarter beats: 1-2, 3-4, 5-6)",
        compoundAccents = listOf(72, 67, 67, 71, 67, 67),
        simpleAccents = listOf(72, 67, 71, 67, 71, 67),
        parityToken = "CompMeter-6_8vs3_4-2dotted-3plus3-NoMic"
    )
}
