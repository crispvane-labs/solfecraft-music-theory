package au.curatedtech.musictheorymaster.model

/**
 * Feature 147: Offline Pedal-Point & Ostinato Bass Lab (Tonic & Dominant Pedals).
 * Contrasts sustained Tonic Pedal (C3) and Dominant Pedal (G2) in C Major with local MIDI audition.
 */
data class PedalPointExample(
    val code: String,
    val name: String,
    val progressionLabel: String,
    val chordsMidi: List<List<Int>>,
    val harmonicNote: String
)

data class PedalPointLabReport(
    val keyName: String,
    val examples: List<PedalPointExample>,
    val parityToken: String
)

object PedalPointBassLabEngine {
    val C_MAJOR_PEDALS: List<PedalPointExample> = listOf(
        PedalPointExample(
            code = "TonicC",
            name = "Tonic Pedal (C3)",
            progressionLabel = "I - IV6/4 - V4/2 - I over C3",
            chordsMidi = listOf(
                listOf(48, 60, 64, 67),
                listOf(48, 60, 65, 69),
                listOf(48, 59, 62, 65),
                listOf(48, 60, 64, 67)
            ),
            harmonicNote = "Sustained C bass grounds shifting upper triads and returns peacefully to I."
        ),
        PedalPointExample(
            code = "DomG",
            name = "Dominant Pedal (G2)",
            progressionLabel = "V - I6/4 - vii°7/V - V over G2",
            chordsMidi = listOf(
                listOf(43, 59, 62, 67),
                listOf(43, 60, 64, 67),
                listOf(43, 60, 66, 69),
                listOf(43, 59, 62, 67)
            ),
            harmonicNote = "Sustained G bass builds dominant anticipation before resolving."
        )
    )

    fun buildCMajorPedalLab(): PedalPointLabReport {
        return PedalPointLabReport(
            keyName = "C Major",
            examples = C_MAJOR_PEDALS,
            parityToken = "PedalLab-CMaj-TonicC_DomG-4chords-Offline"
        )
    }
}
