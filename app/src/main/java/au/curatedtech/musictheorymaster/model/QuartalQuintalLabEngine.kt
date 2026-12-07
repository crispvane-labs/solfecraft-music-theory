package au.curatedtech.musictheorymaster.model

/**
 * Feature 251: Offline Quartal (C-F-Bb) & Quintal (C-G-D) Modern-Harmony Lab.
 * Pure-math interval stacks: quartal = [0, 5, 10], quintal = [0, 7, 14].
 */
object QuartalQuintalLabEngine {
    data class StackReference(
        val quartalNotes: List<String>,
        val quartalSemitones: List<Int>,
        val quintalNotes: List<String>,
        val quintalSemitones: List<Int>
    )

    val reference = StackReference(
        quartalNotes = listOf("C", "F", "Bb"),
        quartalSemitones = listOf(0, 5, 10),
        quintalNotes = listOf("C", "G", "D"),
        quintalSemitones = listOf(0, 7, 14)
    )

    fun canonicalSummaryToken(): String =
        "QuartQuint-C4th_${reference.quartalSemitones.joinToString("")}-C5th_${reference.quintalSemitones.joinToString("")}-Offline"
}
