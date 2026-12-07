package au.curatedtech.musictheorymaster.model

/**
 * Feature 283 (Phase 36): Rootless Type-A (3-5-7-9) Jazz Piano Voicing Lab.
 * Offline Cmaj9 rootless Type-A [E4,G4,B4,D5] (MIDI 64,67,71,74 -> 10-semitone span).
 */
object RootlessBillVoicingEngine {
    data class RootlessReport(
        val voicingMidi: List<Int>,
        val spanSemitones: Int,
        val parityToken: String,
    )

    fun evaluateDefault(): RootlessReport {
        val voicing = listOf(64, 67, 71, 74)
        val span = voicing.last() - voicing.first()
        return RootlessReport(
            voicingMidi = voicing,
            spanSemitones = span,
            parityToken = "RootlessA-Cmaj9_E4G4B4D5-${span}st-Offline",
        )
    }
}
