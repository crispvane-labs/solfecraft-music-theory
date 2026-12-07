package au.curatedtech.musictheorymaster.model

/**
 * Feature 203: Offline Augmented & Diminished Triad Lab.
 * Deterministic C Augmented (C-E-G#, 4+4 semitones) and C Diminished (C-Eb-Gb, 3+3 semitones).
 */
data class AugDimTriadSpec(
    val augNotes: List<String>,
    val dimNotes: List<String>
)

object AugDimTriadLabEngine {
    val reference = AugDimTriadSpec(
        augNotes = listOf("C", "E", "G#"),
        dimNotes = listOf("C", "Eb", "Gb")
    )

    fun canonicalSummaryToken(): String =
        "AugDimLab-CAug_4p4-CDim_3p3-Offline"
}
