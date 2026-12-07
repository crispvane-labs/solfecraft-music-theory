package au.curatedtech.musictheorymaster.model

/**
 * Feature 249: Zero-Mic Quintuplet (5:4) & Straight Sixteenth (4:4) Subdivision Lab.
 * Deterministic beat timings at 120 BPM (500ms beat): 5:4 quintuplet = 100ms/slot vs 4:4 = 125ms/slot.
 */
object IrrationalTupletEngine {
    data class TupletSpec(
        val quintupletStepMs: Int,
        val sixteenthStepMs: Int,
        val bpm: Int
    )

    val reference = TupletSpec(
        quintupletStepMs = 100,
        sixteenthStepMs = 125,
        bpm = 120
    )

    fun canonicalSummaryToken(): String =
        "QuinSep-5in4_${reference.quintupletStepMs}ms-4in4_${reference.sixteenthStepMs}ms-${reference.bpm}BPM-NoMic"
}
