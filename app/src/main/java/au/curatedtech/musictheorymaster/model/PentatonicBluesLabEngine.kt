package au.curatedtech.musictheorymaster.model

/**
 * Feature 187: Offline Pentatonic & Blues-Scale Comparison Lab.
 * Compares C Major Pentatonic (5 notes) with A Minor Blues (6 notes including b5 blue note Eb).
 */
data class PentatonicBluesSpec(
    val cMajorPentatonic: List<String>,
    val aMinorBlues: List<String>,
    val blueNote: String
)

object PentatonicBluesLabEngine {
    val reference = PentatonicBluesSpec(
        cMajorPentatonic = listOf("C", "D", "E", "G", "A"),
        aMinorBlues = listOf("A", "C", "D", "Eb", "E", "G"),
        blueNote = "Eb"
    )

    fun canonicalSummaryToken(): String =
        "PentaBlues-CMaj${reference.cMajorPentatonic.size}-AMinBlues${reference.aMinorBlues.size}_b5${reference.blueNote}-Offline"
}
