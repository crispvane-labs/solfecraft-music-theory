package au.curatedtech.musictheorymaster.model

/**
 * Feature 163: Offline Diatonic Seventh-Chord Quality Lab (Imaj7 through viiø7 in C Major).
 * Compares all 7 diatonic seventh chords in C Major with chord-tone formulas and local MIDI audition.
 */
data class DiatonicSeventhChordItem(
    val roman: String,
    val symbol: String,
    val quality: String,
    val midiNotes: List<Int>
)

data class DiatonicSeventhLabReport(
    val keyName: String,
    val chords: List<DiatonicSeventhChordItem>,
    val parityToken: String
)

object DiatonicSeventhQualityLabEngine {
    val C_MAJOR_SEVENTHS: List<DiatonicSeventhChordItem> = listOf(
        DiatonicSeventhChordItem("Imaj7", "Cmaj7", "Major 7th", listOf(60, 64, 67, 71)),
        DiatonicSeventhChordItem("ii7", "Dm7", "Minor 7th", listOf(62, 65, 69, 72)),
        DiatonicSeventhChordItem("iii7", "Em7", "Minor 7th", listOf(64, 67, 71, 74)),
        DiatonicSeventhChordItem("IVmaj7", "Fmaj7", "Major 7th", listOf(65, 69, 72, 76)),
        DiatonicSeventhChordItem("V7", "G7", "Dominant 7th", listOf(67, 71, 74, 77)),
        DiatonicSeventhChordItem("vi7", "Am7", "Minor 7th", listOf(69, 72, 76, 79)),
        DiatonicSeventhChordItem("viiø7", "Bm7b5", "Half-Diminished 7th", listOf(71, 74, 77, 81))
    )

    fun buildCMajorSeventhsLab(): DiatonicSeventhLabReport {
        return DiatonicSeventhLabReport(
            keyName = "C Major",
            chords = C_MAJOR_SEVENTHS,
            parityToken = "Dia7Lab-CMaj-7chords-Maj7Min7Dom7HalfDim-Offline"
        )
    }
}
