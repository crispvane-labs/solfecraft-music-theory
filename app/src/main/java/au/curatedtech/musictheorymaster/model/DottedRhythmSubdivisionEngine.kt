package au.curatedtech.musictheorymaster.model

/**
 * Feature 137: Zero-Mic Dotted-Rhythm & Double-Dot Subdivision Lab.
 * Teaches exact duration scaling for single-dotted (1.5x = 3 eighths) and double-dotted
 * (1.75x = 7 sixteenths) rhythms in 4/4 with local MIDI audition and zero mic permission.
 */
data class DottedRhythmPattern(
    val meterLabel: String,
    val singleDotMultiplier: Double,
    val doubleDotMultiplier: Double,
    val previewMidi: List<Int>,
    val parityToken: String
)

object DottedRhythmSubdivisionEngine {
    fun buildDottedFourFourLab(): DottedRhythmPattern {
        return DottedRhythmPattern(
            meterLabel = "4/4 Dotted (1.5x = 3 eighths) & Double-Dotted (1.75x = 7 sixteenths)",
            singleDotMultiplier = 1.5,
            doubleDotMultiplier = 1.75,
            previewMidi = listOf(67, 67, 67, 72, 67, 67, 67, 72),
            parityToken = "DotRhythm-4_4-Dot1p5x-DblDot1p75x-NoMic"
        )
    }
}
