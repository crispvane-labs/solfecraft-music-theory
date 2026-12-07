package au.curatedtech.musictheorymaster.model

/**
 * Feature 243: Offline Altered Dominant (7b9 / 7#9 / 7#5) Jazz-Tension Lab.
 * Pure-math interval stacks: G7b9, G7#9, and G7#5 resolving to Cmaj7 / Cm7.
 */
object AlteredDomLabEngine {
    data class AlteredDomReference(
        val g7b9: List<String>,
        val g7s9: List<String>,
        val g7s5: List<String>
    )

    val reference = AlteredDomReference(
        g7b9 = listOf("G", "B", "D", "F", "Ab"),
        g7s9 = listOf("G", "B", "D", "F", "A#"),
        g7s5 = listOf("G", "B", "D#", "F")
    )

    fun canonicalSummaryToken(): String = "AltDom-G7b9-G7s9-G7s5-Offline"
}
