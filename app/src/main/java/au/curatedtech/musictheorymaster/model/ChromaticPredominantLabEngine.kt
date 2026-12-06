package au.curatedtech.musictheorymaster.model

/**
 * Feature 123: Offline Chromatic Predominant Lab (bII6, It+6, Fr+6, Ger+6).
 * Interactive classical harmony lab showing how Neapolitan sixth and Italian/French/German
 * augmented-sixth chords resolve outward by semitone to the dominant V completely offline.
 */
data class ChromaticPredominantChord(
    val symbol: String,
    val name: String,
    val chordMidi: List<Int>,
    val resolutionMidi: List<Int>,
    val noteHint: String
)

data class ChromaticPredominantReport(
    val keyName: String,
    val chords: List<ChromaticPredominantChord>,
    val parityToken: String
)

object ChromaticPredominantLabEngine {
    val C_MINOR_CHORDS: List<ChromaticPredominantChord> = listOf(
        ChromaticPredominantChord("bII6", "Neapolitan Sixth (Db/F)", listOf(53, 56, 61), listOf(55, 59, 62), "Db drops by diminished third to B natural on V."),
        ChromaticPredominantChord("It+6", "Italian Augmented Sixth", listOf(56, 60, 66), listOf(55, 59, 67), "Ab and F# expand outward by semitone to octave G."),
        ChromaticPredominantChord("Fr+6", "French Augmented Sixth", listOf(56, 60, 62, 66), listOf(55, 59, 62, 67), "Adds common tone D for a luminous tritone color."),
        ChromaticPredominantChord("Ger+6", "German Augmented Sixth", listOf(56, 60, 63, 66), listOf(55, 60, 63, 67), "Resolves via cadential 6/4 to avoid parallel fifths.")
    )

    fun buildCMinorLab(): ChromaticPredominantReport = ChromaticPredominantReport(
        keyName = "C Minor",
        chords = C_MINOR_CHORDS,
        parityToken = "ChromPred-CMin-${C_MINOR_CHORDS.size}chords-bII6_ItFrGer6-Offline"
    )
}
