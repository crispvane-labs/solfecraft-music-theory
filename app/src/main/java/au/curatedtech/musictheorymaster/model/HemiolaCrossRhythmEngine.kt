package au.curatedtech.musictheorymaster.model

/**
 * Feature 129: Zero-Mic Hemiola & 3:2 Cross-Rhythm Trainer.
 * Demonstrates classic public-domain rhythmic hemiola (grouping 6 eighth-notes as 2+2+2
 * across two 3/4 bars or against 3+3 in 6/8) with zero microphone permission.
 */
data class HemiolaPattern(
    val groupingLabel: String,
    val eighthNoteCount: Int,
    val barSpan: Int,
    val previewMidi: List<Int>,
    val parityToken: String
)

object HemiolaCrossRhythmEngine {
    fun buildThreeAgainstTwoHemiola(): HemiolaPattern {
        return HemiolaPattern(
            groupingLabel = "3:2 Hemiola — 6 eighth-notes grouped 2+2+2 across 2 bars",
            eighthNoteCount = 6,
            barSpan = 2,
            previewMidi = listOf(72, 64, 72, 64, 72, 64),
            parityToken = "Hemiola-3vs2-6eighths-BarSpan2-NoMic"
        )
    }
}
