package au.curatedtech.musictheorymaster.model

/**
 * Feature 121: Zero-Mic Syncopation & Off-Beat Subdivision Trainer (1 & 2 & 3 & 4 &).
 * Teaches off-beat "&" accents and tied-over-the-barline anticipations in 4/4 with clear
 * downbeat-vs-upbeat audio previews and zero microphone permission.
 */
data class SyncopationPattern(
    val meterLabel: String,
    val subdivisionCount: Int,
    val accentGuide: String,
    val previewMidi: List<Int>,
    val parityToken: String
)

object SyncopationSubdivisionEngine {
    fun buildUpbeatAnticipation(): SyncopationPattern = SyncopationPattern(
        meterLabel = "4/4 Syncopated Upbeats (1 & 2 & 3 & 4 &)",
        subdivisionCount = 8,
        accentGuide = "Accent the '&' of beat 2 and tie the '&' of beat 4 smoothly across beat 1.",
        previewMidi = listOf(60, 67, 60, 72, 60, 67, 60, 74),
        parityToken = "Syncopate-4_4-UpbeatAmp-Tied4to1-NoMic"
    )
}
