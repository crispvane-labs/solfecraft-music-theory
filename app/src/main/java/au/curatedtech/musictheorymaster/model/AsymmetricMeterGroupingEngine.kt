package au.curatedtech.musictheorymaster.model

/**
 * Feature 161: Zero-Mic Asymmetric Meter Grouping Lab (5/8 as 3+2 vs. 2+3 & 7/8 as 2+2+3).
 * Teaches classic additive meters with local MIDI audition and zero microphone permission.
 */
data class AsymmetricMeterPattern(
    val meterSummary: String,
    val fiveEightMidi: List<Int>,
    val sevenEightMidi: List<Int>,
    val parityToken: String
)

object AsymmetricMeterGroupingEngine {
    fun buildAsymmetricMeters(): AsymmetricMeterPattern {
        return AsymmetricMeterPattern(
            meterSummary = "5/8 (3+2) & 7/8 (2+2+3) additive eighth-note groupings",
            fiveEightMidi = listOf(72, 64, 64, 69, 64),
            sevenEightMidi = listOf(72, 64, 69, 64, 67, 64, 64),
            parityToken = "AsymMeter-5_8_3p2-7_8_2p2p3-NoMic"
        )
    }
}
