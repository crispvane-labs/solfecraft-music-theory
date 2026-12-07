package au.curatedtech.musictheorymaster.model

/**
 * Feature 299 (Phase 38): Offline Jazz 3-Note Shell Voicing Lab (1-3-7).
 * Computes Cmaj7 (C3-E3-B3: 48, 52, 59) and C7 (C3-E3-Bb3: 48, 52, 58) shell voicings.
 */
object ShellVoicingLabEngine {
    data class ShellVoicingReport(
        val cmaj7Midi: List<Int>,
        val c7Midi: List<Int>,
        val cmaj7SpanSemitones: Int,
        val c7SpanSemitones: Int,
        val parityToken: String,
    )

    fun evaluateDefault(): ShellVoicingReport {
        val cmaj7 = listOf(48, 52, 59)
        val c7 = listOf(48, 52, 58)
        return ShellVoicingReport(
            cmaj7Midi = cmaj7,
            c7Midi = c7,
            cmaj7SpanSemitones = cmaj7.last() - cmaj7.first(),
            c7SpanSemitones = c7.last() - c7.first(),
            parityToken = "ShellLab-Cmaj7_C3E3B3-C7_C3E3Bb3-Offline",
        )
    }
}
