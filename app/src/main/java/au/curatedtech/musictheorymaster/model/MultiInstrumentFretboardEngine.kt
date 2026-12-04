package au.curatedtech.musictheorymaster.model

enum class ExtendedInstrumentKind(val label: String, val stringCount: Int) {
    Guitar6("6-Str Guitar", 6),
    Guitar7("7-Str Guitar", 7),
    Guitar8("8-Str Guitar", 8),
    Bass4("4-Str Bass", 4),
    Bass5("5-Str Bass", 5),
    Banjo5("5-Str Banjo", 5),
    Mandolin4("Mandolin", 4),
    BaritoneUke("Baritone Uke", 4),
}

data class InstrumentTuningSpec(
    val id: String,
    val instrument: ExtendedInstrumentKind,
    val name: String,
    val openMidiHighToLow: List<Int>,
    val stringLabels: List<String>,
    val supportsCapo: Boolean = true,
)

data class ExtendedFretPosition(
    val stringIndex: Int,
    val physicalFret: Int,
    val displayColumn: Int,
    val midiNote: Int,
    val noteName: String,
    val isRoot: Boolean,
)

object MultiInstrumentFretboardEngine {

    private val sharpNames = listOf("C", "C♯", "D", "D♯", "E", "F", "F♯", "G", "G♯", "A", "A♯", "B")
    private val flatNames = listOf("C", "D♭", "D", "E♭", "E", "F", "G♭", "G", "A♭", "A", "B♭", "B")

    // 36 built-in alternate & multi-instrument tunings (high string -> low string MIDI)
    val builtInTunings: List<InstrumentTuningSpec> = listOf(
        InstrumentTuningSpec("g6_std", ExtendedInstrumentKind.Guitar6, "Standard E", listOf(64, 59, 55, 50, 45, 40), listOf("e", "B", "G", "D", "A", "E")),
        InstrumentTuningSpec("g6_drop_d", ExtendedInstrumentKind.Guitar6, "Drop D", listOf(64, 59, 55, 50, 45, 38), listOf("e", "B", "G", "D", "A", "D")),
        InstrumentTuningSpec("g6_dadgad", ExtendedInstrumentKind.Guitar6, "DADGAD", listOf(62, 57, 55, 50, 45, 38), listOf("d", "A", "G", "D", "A", "D")),
        InstrumentTuningSpec("g6_open_g", ExtendedInstrumentKind.Guitar6, "Open G", listOf(62, 59, 55, 50, 43, 38), listOf("d", "B", "G", "D", "G", "D")),
        InstrumentTuningSpec("g6_open_d", ExtendedInstrumentKind.Guitar6, "Open D", listOf(62, 57, 54, 50, 45, 38), listOf("d", "A", "F#", "D", "A", "D")),
        InstrumentTuningSpec("g6_open_e", ExtendedInstrumentKind.Guitar6, "Open E", listOf(64, 59, 56, 52, 47, 40), listOf("e", "B", "G#", "E", "B", "E")),
        InstrumentTuningSpec("g6_open_c", ExtendedInstrumentKind.Guitar6, "Open C", listOf(64, 60, 55, 48, 43, 36), listOf("e", "C", "G", "C", "G", "C")),
        InstrumentTuningSpec("g6_open_a", ExtendedInstrumentKind.Guitar6, "Open A", listOf(64, 61, 57, 52, 45, 40), listOf("e", "C#", "A", "E", "A", "E")),
        InstrumentTuningSpec("g6_dbl_drop_d", ExtendedInstrumentKind.Guitar6, "Double Drop D", listOf(62, 59, 55, 50, 45, 38), listOf("d", "B", "G", "D", "A", "D")),
        InstrumentTuningSpec("g6_drop_c", ExtendedInstrumentKind.Guitar6, "Drop C", listOf(62, 57, 53, 48, 43, 36), listOf("d", "A", "F", "C", "G", "C")),
        InstrumentTuningSpec("g6_drop_b", ExtendedInstrumentKind.Guitar6, "Drop B", listOf(61, 56, 52, 47, 42, 35), listOf("c#", "G#", "E", "B", "F#", "B")),
        InstrumentTuningSpec("g6_drop_a", ExtendedInstrumentKind.Guitar6, "Drop A", listOf(59, 54, 50, 45, 40, 33), listOf("b", "F#", "D", "A", "E", "A")),
        InstrumentTuningSpec("g6_eb_std", ExtendedInstrumentKind.Guitar6, "Eb Standard", listOf(63, 58, 54, 49, 44, 39), listOf("eb", "Bb", "Gb", "Db", "Ab", "Eb")),
        InstrumentTuningSpec("g6_d_std", ExtendedInstrumentKind.Guitar6, "D Standard", listOf(62, 57, 53, 48, 43, 38), listOf("d", "A", "F", "C", "G", "D")),
        InstrumentTuningSpec("g6_cs_std", ExtendedInstrumentKind.Guitar6, "C# Standard", listOf(61, 56, 52, 47, 42, 37), listOf("c#", "G#", "E", "B", "F#", "C#")),
        InstrumentTuningSpec("g6_c_std", ExtendedInstrumentKind.Guitar6, "C Standard", listOf(60, 55, 51, 46, 41, 36), listOf("c", "G", "Eb", "Bb", "F", "C")),
        InstrumentTuningSpec("g6_nash_hs", ExtendedInstrumentKind.Guitar6, "Nashville High-Strung", listOf(64, 59, 67, 62, 57, 52), listOf("e4", "B3", "G4", "D4", "A3", "E3")),
        InstrumentTuningSpec("g6_p4", ExtendedInstrumentKind.Guitar6, "All Fourths", listOf(65, 60, 55, 50, 45, 40), listOf("f", "C", "G", "D", "A", "E")),
        InstrumentTuningSpec("g6_nst", ExtendedInstrumentKind.Guitar6, "New Standard", listOf(67, 64, 57, 50, 43, 36), listOf("g", "E", "A", "D", "G", "C")),
        InstrumentTuningSpec("g7_std", ExtendedInstrumentKind.Guitar7, "7-Str Standard", listOf(64, 59, 55, 50, 45, 40, 35), listOf("e", "B", "G", "D", "A", "E", "B1")),
        InstrumentTuningSpec("g7_drop_a", ExtendedInstrumentKind.Guitar7, "7-Str Drop A", listOf(64, 59, 55, 50, 45, 40, 33), listOf("e", "B", "G", "D", "A", "E", "A1")),
        InstrumentTuningSpec("g7_drop_g", ExtendedInstrumentKind.Guitar7, "7-Str Drop G", listOf(62, 57, 53, 48, 43, 38, 31), listOf("d", "A", "F", "C", "G", "D", "G1")),
        InstrumentTuningSpec("g8_std", ExtendedInstrumentKind.Guitar8, "8-Str Standard", listOf(64, 59, 55, 50, 45, 40, 35, 30), listOf("e", "B", "G", "D", "A", "E", "B1", "F#1")),
        InstrumentTuningSpec("g8_drop_e", ExtendedInstrumentKind.Guitar8, "8-Str Drop E", listOf(64, 59, 55, 50, 45, 40, 35, 28), listOf("e", "B", "G", "D", "A", "E", "B1", "E1")),
        InstrumentTuningSpec("b4_std", ExtendedInstrumentKind.Bass4, "Bass 4 Standard", listOf(43, 38, 33, 28), listOf("G", "D", "A", "E"), supportsCapo = false),
        InstrumentTuningSpec("b4_drop_d", ExtendedInstrumentKind.Bass4, "Bass 4 Drop D", listOf(43, 38, 33, 26), listOf("G", "D", "A", "D"), supportsCapo = false),
        InstrumentTuningSpec("b4_eb", ExtendedInstrumentKind.Bass4, "Bass 4 Eb", listOf(42, 37, 32, 27), listOf("Gb", "Db", "Ab", "Eb"), supportsCapo = false),
        InstrumentTuningSpec("b4_d", ExtendedInstrumentKind.Bass4, "Bass 4 D Standard", listOf(41, 36, 31, 26), listOf("F", "C", "G", "D"), supportsCapo = false),
        InstrumentTuningSpec("b5_std", ExtendedInstrumentKind.Bass5, "Bass 5 Standard", listOf(43, 38, 33, 28, 23), listOf("G", "D", "A", "E", "B0"), supportsCapo = false),
        InstrumentTuningSpec("b5_tenor", ExtendedInstrumentKind.Bass5, "Bass 5 Tenor C", listOf(48, 43, 38, 33, 28), listOf("C", "G", "D", "A", "E"), supportsCapo = false),
        InstrumentTuningSpec("b5_drop_a", ExtendedInstrumentKind.Bass5, "Bass 5 Drop A", listOf(43, 38, 33, 28, 21), listOf("G", "D", "A", "E", "A0"), supportsCapo = false),
        InstrumentTuningSpec("bj5_openg", ExtendedInstrumentKind.Banjo5, "Banjo 5 Open G", listOf(62, 59, 55, 50, 67), listOf("d", "B", "G", "D", "g5")),
        InstrumentTuningSpec("bj5_dblc", ExtendedInstrumentKind.Banjo5, "Banjo 5 Double C", listOf(62, 60, 55, 48, 67), listOf("d", "C", "G", "C", "g5")),
        InstrumentTuningSpec("bj5_sawmill", ExtendedInstrumentKind.Banjo5, "Banjo 5 Sawmill", listOf(62, 60, 55, 50, 67), listOf("d", "C", "G", "D", "g5")),
        InstrumentTuningSpec("md4_std", ExtendedInstrumentKind.Mandolin4, "Mandolin GDAE", listOf(76, 69, 62, 55), listOf("E5", "A4", "D4", "G3")),
        InstrumentTuningSpec("bu4_std", ExtendedInstrumentKind.BaritoneUke, "Baritone Uke DGBE", listOf(64, 59, 55, 50), listOf("e", "B", "G", "D")),
    )

    fun mirrorFretColumn(
        fret: Int,
        maxFret: Int = 12,
        isLeftHanded: Boolean,
    ): Int {
        val cleanMax = maxFret.coerceAtLeast(1)
        val cleanFret = fret.coerceIn(0, cleanMax)
        return if (isLeftHanded) cleanMax - cleanFret else cleanFret
    }

    fun customTuning(
        base: InstrumentTuningSpec,
        semitoneOffsets: List<Int>,
    ): InstrumentTuningSpec {
        val shifted = base.openMidiHighToLow.mapIndexed { idx, midi ->
            val delta = semitoneOffsets.getOrElse(idx) { 0 }.coerceIn(-6, 6)
            (midi + delta).coerceIn(21, 96)
        }
        return base.copy(
            id = "${base.id}_custom",
            name = "${base.name} (Custom)",
            openMidiHighToLow = shifted,
        )
    }

    fun mapPositions(
        tuning: InstrumentTuningSpec,
        rootPitchClass: Int,
        intervals: List<Int>,
        capoFret: Int = 0,
        maxFret: Int = 12,
        isLeftHanded: Boolean = false,
        preferFlats: Boolean = false,
    ): List<ExtendedFretPosition> {
        val cleanRoot = ((rootPitchClass % 12) + 12) % 12
        val cleanMax = maxFret.coerceIn(4, 15)
        val safeCapo = if (tuning.supportsCapo) capoFret.coerceIn(0, cleanMax - 1) else 0
        val allowed = intervals.map { ((it % 12) + 12) % 12 }.toSet()
        val out = mutableListOf<ExtendedFretPosition>()

        for (strIdx in tuning.openMidiHighToLow.indices) {
            for (fret in safeCapo..cleanMax) {
                val midi = (tuning.openMidiHighToLow[strIdx] + fret).coerceIn(21, 108)
                val pc = ((midi % 12) + 12) % 12
                val rel = ((pc - cleanRoot) % 12 + 12) % 12
                if (rel in allowed) {
                    out.add(
                        ExtendedFretPosition(
                            stringIndex = strIdx,
                            physicalFret = fret,
                            displayColumn = mirrorFretColumn(fret, cleanMax, isLeftHanded),
                            midiNote = midi,
                            noteName = if (preferFlats) flatNames[pc] else sharpNames[pc],
                            isRoot = rel == 0,
                        ),
                    )
                }
            }
        }
        return out
    }
}
