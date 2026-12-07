package au.curatedtech.musictheorymaster.model

/**
 * Feature 241: Zero-Mic Double-Dotted Quarter & Sixteenth Rhythm Lab.
 * Deterministic 7:1 breakdown at 120 BPM: double-dotted quarter = 875ms, sixteenth = 125ms.
 */
object DoubleDotLabEngine {
    data class DoubleDotSpec(
        val ratioLabel: String,
        val doubleDottedMs: Int,
        val remainderMs: Int,
        val bpm: Int
    )

    val reference = DoubleDotSpec(
        ratioLabel = "7to1",
        doubleDottedMs = 875,
        remainderMs = 125,
        bpm = 120
    )

    fun canonicalSummaryToken(): String =
        "DblDot-${reference.ratioLabel}-${reference.doubleDottedMs}ms${reference.remainderMs}ms-${reference.bpm}BPM-NoMic"
}
