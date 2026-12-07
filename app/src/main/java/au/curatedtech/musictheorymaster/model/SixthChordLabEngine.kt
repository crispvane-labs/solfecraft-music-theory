package au.curatedtech.musictheorymaster.model

/**
 * Feature 219: Offline Sixth Chords (maj6 / m6) & Inversion Voicing Lab.
 * Pure-math interval formulas: C6 = [0, 4, 7, 9] (C-E-G-A), Cm6 = [0, 3, 7, 9] (C-Eb-G-A).
 */
object SixthChordLabEngine {
    data class SixthReference(
        val c6Notes: List<String>,
        val c6Semitones: List<Int>,
        val cm6Notes: List<String>,
        val cm6Semitones: List<Int>,
        val relativeMinorSeventh: String
    )

    val reference = SixthReference(
        c6Notes = listOf("C", "E", "G", "A"),
        c6Semitones = listOf(0, 4, 7, 9),
        cm6Notes = listOf("C", "Eb", "G", "A"),
        cm6Semitones = listOf(0, 3, 7, 9),
        relativeMinorSeventh = "Am7/C"
    )

    fun canonicalSummaryToken(): String =
        "SixthLab-C6_${reference.c6Semitones.joinToString("")}-Cm6_${reference.cm6Semitones.joinToString("")}-Offline"
}
