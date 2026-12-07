package au.curatedtech.musictheorymaster.model

/**
 * Feature 267 (Phase 34): Drop-2 Seventh-Chord Voicing Lab.
 * Offline close-position [C4,E4,G4,B4] -> Drop-2 [G3,C4,E4,B4] (16-semitone span).
 */
object DropTwoVoicingEngine {
    data class DropTwoReport(
        val closeMidi: List<Int>,
        val dropTwoMidi: List<Int>,
        val spanSemitones: Int,
        val parityToken: String,
    )

    fun evaluateDefault(): DropTwoReport {
        val close = listOf(60, 64, 67, 71)
        val drop2 = listOf(close[2] - 12, close[0], close[1], close[3]).sorted()
        val span = drop2.last() - drop2.first()
        return DropTwoReport(
            closeMidi = close,
            dropTwoMidi = drop2,
            spanSemitones = span,
            parityToken = "Drop2Lab-Cmaj7_G3C4E4B4-${span}st-Offline",
        )
    }
}
