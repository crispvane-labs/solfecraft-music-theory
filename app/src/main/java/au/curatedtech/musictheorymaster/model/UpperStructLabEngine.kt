package au.curatedtech.musictheorymaster.model

/**
 * Feature 259: Offline Polychord & Upper-Structure Triad (D/C & F#/C) Voicing Lab.
 * Pure-math polychord stacks: D/C (#11 Lydian) and F#/C (6-semitone tritone polychord).
 */
object UpperStructLabEngine {
    data class PolychordReference(
        val dOverCUpper: List<String>,
        val fsOverCUpper: List<String>,
        val tritoneDistanceSemitones: Int
    )

    val reference = PolychordReference(
        dOverCUpper = listOf("D", "F#", "A"),
        fsOverCUpper = listOf("F#", "A#", "C#"),
        tritoneDistanceSemitones = 6
    )

    fun canonicalSummaryToken(): String = "UpStruct-DoverC_s11-FsoverC_6st-Offline"
}
