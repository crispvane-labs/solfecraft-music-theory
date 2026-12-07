package au.curatedtech.musictheorymaster.model

/**
 * Feature 233: Zero-Mic Dotted-Eighth & Sixteenth-Note Galop Rhythm Lab.
 * Deterministic 3:1 beat breakdown at 120 BPM: dotted eighth = 375ms, sixteenth = 125ms.
 */
object DottedEighthLabEngine {
    data class GalopSpec(
        val ratioLabel: String,
        val dottedEighthMs: Int,
        val sixteenthMs: Int,
        val bpm: Int
    )

    val reference = GalopSpec(
        ratioLabel = "3to1",
        dottedEighthMs = 375,
        sixteenthMs = 125,
        bpm = 120
    )

    fun canonicalSummaryToken(): String =
        "DotEighth-${reference.ratioLabel}-${reference.dottedEighthMs}ms${reference.sixteenthMs}ms-${reference.bpm}BPM-NoMic"
}
