package au.curatedtech.musictheorymaster.model

/**
 * Feature 225: Zero-Mic Syncopated Off-Beat Accent & Groove Counter.
 * Deterministic 8-slot 4/4 eighth-note grid comparing on-beats [0,2,4,6] vs off-beat "&" accents [1,3,5,7].
 */
object OffbeatGrooveEngine {
    data class GrooveGrid(
        val meterLabel: String,
        val onBeatSlots: List<Int>,
        val offBeatSlots: List<Int>,
        val eighthStepMsAt100Bpm: Int
    )

    val reference = GrooveGrid(
        meterLabel = "4/4",
        onBeatSlots = listOf(0, 2, 4, 6),
        offBeatSlots = listOf(1, 3, 5, 7),
        eighthStepMsAt100Bpm = 300
    )

    fun canonicalSummaryToken(): String =
        "OffBeat-4_4-Slots${reference.offBeatSlots.joinToString("")}-${reference.eighthStepMsAt100Bpm}ms-NoMic"
}
