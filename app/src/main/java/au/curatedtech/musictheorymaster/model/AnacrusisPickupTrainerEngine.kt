package au.curatedtech.musictheorymaster.model

/**
 * Feature 153: Zero-Mic Anacrusis (Pickup-Measure) & Downbeat Alignment Trainer.
 * Teaches exact incomplete-measure accounting in 4/4 (1-beat pickup paired with a 3-beat final
 * measure so 1 + 3 = 4 beats) with local MIDI audition and zero microphone permission.
 */
data class AnacrusisPattern(
    val meterLabel: String,
    val pickupBeats: Int,
    val finalMeasureBeats: Int,
    val previewMidi: List<Int>,
    val parityToken: String
)

object AnacrusisPickupTrainerEngine {
    fun buildFourFourPickupLab(): AnacrusisPattern {
        return AnacrusisPattern(
            meterLabel = "4/4 Anacrusis: 1-beat pickup + 3-beat final bar (1 + 3 = 4)",
            pickupBeats = 1,
            finalMeasureBeats = 3,
            previewMidi = listOf(67, 72, 64, 67, 60),
            parityToken = "Anacrusis-4_4-Pickup1b-Final3b-NoMic"
        )
    }
}
