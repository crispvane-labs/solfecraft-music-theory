package au.curatedtech.musictheorymaster.model

/**
 * Feature 275 (Phase 35): Drop-3 Seventh-Chord Voicing Lab.
 * Offline close-position [C4,E4,G4,B4] -> Drop-3 [E3,C4,G4,B4] (19-semitone span).
 */
object DropThreeVoicingEngine {
    data class DropThreeReport(
        val closeMidi: List<Int>,
        val dropThreeMidi: List<Int>,
        val spanSemitones: Int,
        val parityToken: String,
    )

    fun evaluateDefault(): DropThreeReport {
        val close = listOf(60, 64, 67, 71)
        val drop3 = listOf(close[1] - 12, close[0], close[2], close[3]).sorted()
        val span = drop3.last() - drop3.first()
        return DropThreeReport(
            closeMidi = close,
            dropThreeMidi = drop3,
            spanSemitones = span,
            parityToken = "Drop3Lab-Cmaj7_E3C4G4B4-${span}st-Offline",
        )
    }
}
