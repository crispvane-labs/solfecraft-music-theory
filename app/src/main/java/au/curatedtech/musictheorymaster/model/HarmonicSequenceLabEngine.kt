package au.curatedtech.musictheorymaster.model

/**
 * Feature 155: Offline Harmonic-Sequence & Descending-Fifths Progression Lab.
 * Explores the 8-chord C Major diatonic descending-fifths sequence (I-IV-vii°-iii-vi-ii-V-I)
 * with local MIDI audition.
 */
data class DescendingFifthsStep(
    val roman: String,
    val chordName: String,
    val midiNotes: List<Int>
)

data class HarmonicSequenceLabReport(
    val keyName: String,
    val steps: List<DescendingFifthsStep>,
    val parityToken: String
)

object HarmonicSequenceLabEngine {
    val C_MAJOR_DESC_FIFTHS: List<DescendingFifthsStep> = listOf(
        DescendingFifthsStep("I", "C", listOf(48, 60, 64, 67)),
        DescendingFifthsStep("IV", "F", listOf(53, 60, 65, 69)),
        DescendingFifthsStep("vii°", "Bdim", listOf(47, 59, 62, 65)),
        DescendingFifthsStep("iii", "Em", listOf(52, 59, 64, 67)),
        DescendingFifthsStep("vi", "Am", listOf(45, 57, 60, 64)),
        DescendingFifthsStep("ii", "Dm", listOf(50, 57, 62, 65)),
        DescendingFifthsStep("V", "G", listOf(43, 59, 62, 67)),
        DescendingFifthsStep("I", "C", listOf(48, 60, 64, 67))
    )

    fun buildCMajorDescendingFifths(): HarmonicSequenceLabReport {
        return HarmonicSequenceLabReport(
            keyName = "C Major",
            steps = C_MAJOR_DESC_FIFTHS,
            parityToken = "SeqLab-CMaj-Desc5ths-8chords-Offline"
        )
    }
}
