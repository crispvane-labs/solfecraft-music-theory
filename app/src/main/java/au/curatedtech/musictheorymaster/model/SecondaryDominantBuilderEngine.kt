package au.curatedtech.musictheorymaster.model

/**
 * Feature 115: Offline Secondary-Dominant Tonicization Builder (V7/V, V7/vi, V7/ii).
 * Demonstrates how secondary dominants briefly tonicize diatonic targets in C Major
 * with raised leading-tone explanations and instant harmonic playback completely offline.
 */
data class SecondaryDominantPair(
    val roman: String,
    val chordPairLabel: String,
    val dominantMidi: List<Int>,
    val targetMidi: List<Int>,
    val leadingToneNote: String
)

data class SecondaryDominantReport(
    val keyName: String,
    val pairs: List<SecondaryDominantPair>,
    val parityToken: String
)

object SecondaryDominantBuilderEngine {
    val C_MAJOR_TARGETS: List<SecondaryDominantPair> = listOf(
        SecondaryDominantPair("V7/V", "D7 -> G", listOf(50, 54, 57, 60), listOf(55, 59, 62), "F# resolves up to G"),
        SecondaryDominantPair("V7/vi", "E7 -> Am", listOf(52, 56, 59, 62), listOf(57, 60, 64), "G# resolves up to A"),
        SecondaryDominantPair("V7/ii", "A7 -> Dm", listOf(57, 61, 64, 67), listOf(50, 53, 57), "C# resolves up to D")
    )

    fun buildCMajorTargets(): SecondaryDominantReport = SecondaryDominantReport(
        keyName = "C Major",
        pairs = C_MAJOR_TARGETS,
        parityToken = "SecDom-CMaj-${C_MAJOR_TARGETS.size}targets-V7ofV_vi_ii-Offline"
    )
}
