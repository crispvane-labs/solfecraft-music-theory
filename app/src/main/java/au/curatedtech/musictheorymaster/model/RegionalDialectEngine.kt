package au.curatedtech.musictheorymaster.model

enum class PitchDialect(val id: String, val label: String) {
    English("english", "English (C/B/Bb)"),
    GermanNordic("german_nordic", "German H/B"),
    Dutch("dutch", "Dutch B/Bes"),
    RomanceFixedDo("fixed_do", "Fixed-Do"),
    MovableDoDoMinor("movable_do_minor", "Movable-Do (Do-Min)"),
    MovableDoLaMinor("movable_la_minor", "Movable-Do (La-Min)"),
    JapaneseIroha("japanese_iroha", "Japanese Iroha"),
}

enum class DurationDialect(val id: String, val label: String) {
    US("us", "US Terms"),
    UK("uk", "UK Terms"),
}

enum class DurationUnit {
    Whole,
    Half,
    Quarter,
    Eighth,
    Sixteenth,
    Measure,
}

object RegionalDialectEngine {

    private val englishSharps = listOf("C", "C♯", "D", "D♯", "E", "F", "F♯", "G", "G♯", "A", "A♯", "B")
    private val englishFlats = listOf("C", "D♭", "D", "E♭", "E", "F", "G♭", "G", "A♭", "A", "B♭", "B")

    private val germanSharps = listOf("C", "Cis", "D", "Dis", "E", "F", "Fis", "G", "Gis", "A", "Ais", "H")
    private val germanFlats = listOf("C", "Des", "D", "Es", "E", "F", "Ges", "G", "As", "A", "B", "H")

    private val dutchSharps = listOf("C", "Cis", "D", "Dis", "E", "F", "Fis", "G", "Gis", "A", "Ais", "B")
    private val dutchFlats = listOf("C", "Des", "D", "Es", "E", "F", "Ges", "G", "As", "A", "Bes", "B")

    private val fixedDoSharps = listOf("Do", "Do♯", "Ré", "Ré♯", "Mi", "Fa", "Fa♯", "Sol", "Sol♯", "La", "La♯", "Si")
    private val fixedDoFlats = listOf("Do", "Ré♭", "Ré", "Mi♭", "Mi", "Fa", "Sol♭", "Sol", "La♭", "La", "Si♭", "Si")

    private val irohaSharps = listOf("ハ", "嬰ハ", "ニ", "嬰ニ", "ホ", "ヘ", "嬰ヘ", "ト", "嬰ト", "イ", "嬰イ", "ロ")
    private val irohaFlats = listOf("ハ", "変ニ", "ニ", "変ホ", "ホ", "ヘ", "変ト", "ト", "変イ", "イ", "変ロ", "ロ")

    private val movableDoMinorDegrees = listOf("Do", "Ra", "Re", "Me", "Mi", "Fa", "Fi", "Sol", "Le", "La", "Te", "Ti")
    private val movableLaMinorDegrees = listOf("La", "Li", "Ti", "Do", "Di", "Re", "Ri", "Mi", "Fa", "Fi", "Sol", "Si")

    fun formatPitchClass(
        pitchClass: Int,
        dialect: PitchDialect,
        preferFlats: Boolean = false,
        keyRootPitchClass: Int = 0,
        isMinorKey: Boolean = false,
    ): String {
        val pc = ((pitchClass % 12) + 12) % 12
        val rel = ((pc - (((keyRootPitchClass % 12) + 12) % 12)) + 12) % 12
        return when (dialect) {
            PitchDialect.English -> if (preferFlats) englishFlats[pc] else englishSharps[pc]
            PitchDialect.GermanNordic -> if (preferFlats) germanFlats[pc] else germanSharps[pc]
            PitchDialect.Dutch -> if (preferFlats) dutchFlats[pc] else dutchSharps[pc]
            PitchDialect.RomanceFixedDo -> if (preferFlats) fixedDoFlats[pc] else fixedDoSharps[pc]
            PitchDialect.JapaneseIroha -> if (preferFlats) irohaFlats[pc] else irohaSharps[pc]
            PitchDialect.MovableDoDoMinor -> movableDoMinorDegrees[rel]
            PitchDialect.MovableDoLaMinor -> if (isMinorKey) movableLaMinorDegrees[rel] else movableDoMinorDegrees[rel]
        }
    }

    fun formatKeyName(rootPitchClass: Int, isMinor: Boolean, dialect: PitchDialect, preferFlats: Boolean = false): String {
        val pc = ((rootPitchClass % 12) + 12) % 12
        val root = when (dialect) {
            PitchDialect.English, PitchDialect.MovableDoDoMinor, PitchDialect.MovableDoLaMinor ->
                if (preferFlats) englishFlats[pc] else englishSharps[pc]
            PitchDialect.GermanNordic -> {
                val base = if (preferFlats) germanFlats[pc] else germanSharps[pc]
                return if (isMinor) "${base.lowercase()}-Moll" else "$base-Dur"
            }
            PitchDialect.Dutch -> {
                val base = if (preferFlats) dutchFlats[pc] else dutchSharps[pc]
                return if (isMinor) "$base klein" else "$base groot"
            }
            PitchDialect.RomanceFixedDo -> {
                val base = if (preferFlats) fixedDoFlats[pc] else fixedDoSharps[pc]
                return if (isMinor) "$base mineur" else "$base majeur"
            }
            PitchDialect.JapaneseIroha -> {
                val base = if (preferFlats) irohaFlats[pc] else irohaSharps[pc]
                return if (isMinor) "${base}短調" else "${base}長調"
            }
        }
        return if (isMinor) "$root minor" else "$root Major"
    }

    fun formatDurationTerm(unit: DurationUnit, dialect: DurationDialect): String = when (dialect) {
        DurationDialect.US -> when (unit) {
            DurationUnit.Whole -> "whole"
            DurationUnit.Half -> "half"
            DurationUnit.Quarter -> "quarter"
            DurationUnit.Eighth -> "eighth"
            DurationUnit.Sixteenth -> "sixteenth"
            DurationUnit.Measure -> "measure"
        }
        DurationDialect.UK -> when (unit) {
            DurationUnit.Whole -> "semibreve"
            DurationUnit.Half -> "minim"
            DurationUnit.Quarter -> "crotchet"
            DurationUnit.Eighth -> "quaver"
            DurationUnit.Sixteenth -> "semiquaver"
            DurationUnit.Measure -> "bar"
        }
    }
}
