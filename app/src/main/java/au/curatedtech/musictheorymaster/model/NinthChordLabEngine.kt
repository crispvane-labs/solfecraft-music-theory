package au.curatedtech.musictheorymaster.model

/**
 * Feature 227: Offline Ninth & Extended Chord (maj9 / m9 / dom9) Voicing Lab.
 * Pure-math interval stacks: Cmaj9=[0,4,7,11,14], Cm9=[0,3,7,10,14], C9=[0,4,7,10,14].
 */
object NinthChordLabEngine {
    data class NinthReference(
        val cmaj9: List<String>,
        val cm9: List<String>,
        val c9: List<String>
    )

    val reference = NinthReference(
        cmaj9 = listOf("C", "E", "G", "B", "D"),
        cm9 = listOf("C", "Eb", "G", "Bb", "D"),
        c9 = listOf("C", "E", "G", "Bb", "D")
    )

    fun canonicalSummaryToken(): String = "NinthLab-Cmaj9-Cm9-C9-Offline"
}
