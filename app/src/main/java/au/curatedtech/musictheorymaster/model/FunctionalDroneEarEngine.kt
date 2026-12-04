package au.curatedtech.musictheorymaster.model

data class FunctionalDegreeSpec(
    val id: String,
    val degreeLabel: String,
    val solfege: String,
    val semitoneOffset: Int,
    val feelingState: String,
    val resolutionOffsets: List<Int>,
)

object FunctionalDroneEarEngine {

    val keyNames: List<String> = listOf("C", "C♯", "D", "E♭", "E", "F", "F♯", "G", "A♭", "A", "B♭", "B")

    val degrees: List<FunctionalDegreeSpec> = listOf(
        FunctionalDegreeSpec("deg_1", "1", "Do", 0, "Grounded home rest (complete stillness)", listOf(0)),
        FunctionalDegreeSpec("deg_2", "2", "Re", 2, "Forward-leaning step wanting down to 1", listOf(2, 0)),
        FunctionalDegreeSpec("deg_b3", "♭3", "Me", 3, "Bittersweet minor inflection against tonic", listOf(3, 0)),
        FunctionalDegreeSpec("deg_3", "3", "Mi", 4, "Luminous major median warmth", listOf(4, 2, 0)),
        FunctionalDegreeSpec("deg_4", "4", "Fa", 5, "Suspended lift gravitating down to 3", listOf(5, 4)),
        FunctionalDegreeSpec("deg_s4", "♯4", "Fi", 6, "Lydian brightness leaning up to 5", listOf(6, 7)),
        FunctionalDegreeSpec("deg_5", "5", "Sol", 7, "Open fifth pillar and harmonic anchor", listOf(7)),
        FunctionalDegreeSpec("deg_b6", "♭6", "Le", 8, "Poignant chromatic ache leaning down to 5", listOf(8, 7)),
        FunctionalDegreeSpec("deg_6", "6", "La", 9, "Reflective pastoral lift above the fifth", listOf(9, 7)),
        FunctionalDegreeSpec("deg_b7", "♭7", "Te", 10, "Mixolydian dominant pull toward 6 or 1", listOf(10, 9)),
        FunctionalDegreeSpec("deg_7", "7", "Ti", 11, "Magnetic leading-tone urgency upward to 1", listOf(11, 12)),
    )

    fun buildCadencePrimeSequence(rootPitchClass: Int): List<List<Int>> {
        val base = 48 + (((rootPitchClass % 12) + 12) % 12)
        val chordI = listOf(base, base + 12, base + 16, base + 19)
        val chordIV = listOf(base + 5, base + 12, base + 17, base + 21)
        val chordV = listOf(base + 7, base + 11, base + 14, base + 19)
        return listOf(chordI, chordIV, chordV, chordI)
    }

    fun buildDronePlusTargetMidi(rootPitchClass: Int, degree: FunctionalDegreeSpec): List<List<Int>> {
        val droneBass = 48 + (((rootPitchClass % 12) + 12) % 12)
        val droneFifth = droneBass + 7
        val targetNote = (droneBass + 12 + degree.semitoneOffset).coerceIn(48, 96)
        return listOf(
            listOf(droneBass, droneFifth),
            listOf(droneBass, droneFifth, targetNote),
        )
    }

    fun buildResolutionMidiSequence(rootPitchClass: Int, degree: FunctionalDegreeSpec): List<List<Int>> {
        val baseTop = 60 + (((rootPitchClass % 12) + 12) % 12)
        return degree.resolutionOffsets.map { off -> listOf((baseTop + off).coerceIn(48, 96)) }
    }
}
