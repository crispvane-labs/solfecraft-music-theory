package au.curatedtech.musictheorymaster.model

/**
 * Feature 145: Zero-Mic Triplet & Tuplet Ratio Trainer (3:2 Eighth Triplet vs. 5:4 Quintuplet).
 * Teaches exact duration scaling for triplets (3 in 2 = 0.67x) and quintuplets (5 in 4 = 0.80x)
 * with local MIDI audition and zero microphone permission.
 */
data class TupletRatioPattern(
    val ratioLabel: String,
    val tripletScale: Double,
    val quintupletScale: Double,
    val previewMidi: List<Int>,
    val parityToken: String
)

object TupletRatioTrainerEngine {
    fun buildTripletAndQuintupletLab(): TupletRatioPattern {
        return TupletRatioPattern(
            ratioLabel = "Triplet (3:2 = 0.67x) vs. Quintuplet (5:4 = 0.80x) in 4/4",
            tripletScale = 0.67,
            quintupletScale = 0.80,
            previewMidi = listOf(72, 67, 67, 72, 67, 67),
            parityToken = "TupletLab-3in2_0p67x-5in4_0p80x-NoMic"
        )
    }
}
