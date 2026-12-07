package au.curatedtech.musictheorymaster.model

/**
 * Feature 201: Zero-Mic Dotted-Quarter Compound Pulse Trainer.
 * Contrasts 9/8 (3 dotted-quarter beats) and 12/8 (4 dotted-quarter beats) with zero mic permission.
 */
data class CompoundPulseSpec(
    val meterLabel: String,
    val dottedQuarterBeats: Int,
    val grouping: String
)

object DottedQuarterPulseEngine {
    val nineEight = CompoundPulseSpec("9/8", 3, "3+3+3")
    val twelveEight = CompoundPulseSpec("12/8", 4, "3+3+3+3")

    fun canonicalSummaryToken(): String =
        "DotQtrPulse-9_8_${nineEight.dottedQuarterBeats}b-12_8_${twelveEight.dottedQuarterBeats}b-NoMic"
}
