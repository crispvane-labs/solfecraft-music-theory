package au.curatedtech.musictheorymaster.model

/**
 * Feature 195: Offline Whole-Tone & Diminished Symmetrical Scale Lab.
 * Deterministic C Whole-Tone (6 notes) and C Half-Whole Diminished Octatonic (8 notes).
 */
data class SymmetricalScaleSpec(
    val wholeTone: List<String>,
    val octatonicDim: List<String>
)

object SymmetricalScaleLabEngine {
    val reference = SymmetricalScaleSpec(
        wholeTone = listOf("C", "D", "E", "F#", "G#", "A#"),
        octatonicDim = listOf("C", "Db", "Eb", "E", "F#", "G", "A", "Bb")
    )

    fun canonicalSummaryToken(): String =
        "SymScale-WT${reference.wholeTone.size}-OctDim${reference.octatonicDim.size}-Offline"
}
