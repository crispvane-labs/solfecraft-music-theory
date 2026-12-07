package au.curatedtech.musictheorymaster.model

/**
 * Feature 291 (Phase 37): Rootless Type-B (7-9-3-5) Jazz Piano Voicing Lab.
 * Offline Cmaj9 rootless Type-B [B3,D4,E4,G4] (MIDI 59,62,64,67 -> 8-semitone span).
 */
object RootlessTypeBVoicingEngine {
    data class RootlessBReport(
        val voicingMidi: List<Int>,
        val spanSemitones: Int,
        val parityToken: String,
    )

    fun evaluateDefault(): RootlessBReport {
        val voicing = listOf(59, 62, 64, 67)
        val span = voicing.last() - voicing.first()
        return RootlessBReport(
            voicingMidi = voicing,
            spanSemitones = span,
            parityToken = "RootlessB-Cmaj9_B3D4E4G4-${span}st-Offline",
        )
    }
}
