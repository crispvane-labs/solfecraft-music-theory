package au.curatedtech.musictheorymaster.model

/**
 * Feature 209: Zero-Mic Cut-Time (2/2 Alla Breve) vs. Common-Time (4/4) Pulse Trainer.
 * Contrasts 4 quarter-note beats (4/4) with 2 half-note beats (2/2) with zero mic permission.
 */
data class CutTimePulseSpec(
    val meterLabel: String,
    val beatsPerBar: Int,
    val beatUnitLabel: String
)

object CutTimePulseEngine {
    val commonTime = CutTimePulseSpec("4/4", 4, "quarter")
    val cutTime = CutTimePulseSpec("2/2", 2, "half")

    fun canonicalSummaryToken(): String =
        "CutTime-4_4_${commonTime.beatsPerBar}q-2_2_${cutTime.beatsPerBar}h-NoMic"
}
