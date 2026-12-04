package au.curatedtech.musictheorymaster.model

data class ReverseGripPreset(
    val id: String,
    val title: String,
    val tuningId: String,
    val fretsHighToLow: List<Int?>,
    val capoFret: Int = 0,
)

data class ReverseGripResult(
    val primarySymbol: String,
    val bassName: String,
    val isSlashInversion: Boolean,
    val midiNotes: List<Int>,
    val noteNamesSummary: String,
    val alternateSymbols: List<String>,
    val compatibleScales: List<String>,
    val compatibleScaleIntervals: List<Int>,
)

object ReverseGripIdentifierEngine {

    private val sharpNames = listOf("C", "C♯", "D", "D♯", "E", "F", "F♯", "G", "G♯", "A", "A♯", "B")
    private val flatNames = listOf("C", "D♭", "D", "E♭", "E", "F", "G♭", "G", "A♭", "A", "B♭", "B")

    private data class ExtendedGripTemplate(
        val suffix: String,
        val intervals: Set<Int>,
    )

    private val extraTemplates = listOf(
        ExtendedGripTemplate("6/9", setOf(0, 2, 4, 7, 9)),
        ExtendedGripTemplate("7sus4", setOf(0, 5, 7, 10)),
        ExtendedGripTemplate("11", setOf(0, 4, 5, 7, 10)),
        ExtendedGripTemplate("13", setOf(0, 4, 7, 9, 10)),
        ExtendedGripTemplate("5add9", setOf(0, 2, 7)),
    )

    val starterGrips: List<ReverseGripPreset> = listOf(
        ReverseGripPreset("grip_fa_slash", "F/A Guitar Inversion Grip", "g6_std", listOf(1, 1, 2, 3, 0, null)),
        ReverseGripPreset("grip_dadgad_d5", "DADGAD D5add9 Resonant Open", "g6_dadgad", listOf(0, 0, 2, 0, 0, 0)),
        ReverseGripPreset("grip_cadd9", "Cadd9 Folk Open Grip", "g6_std", listOf(3, 3, 0, 2, 3, null)),
        ReverseGripPreset("grip_dropd_d5", "Drop D Heavy D5 Power", "g6_drop_d", listOf(null, null, 2, 0, 0, 0)),
    )

    fun identifyMidiGrip(
        midiNotes: Collection<Int>,
        preferFlats: Boolean = false,
    ): ReverseGripResult {
        val clean = midiNotes.map { it.coerceIn(21, 108) }.distinct().sorted()
        if (clean.isEmpty()) {
            return ReverseGripResult(
                primarySymbol = "Unassigned",
                bassName = "—",
                isSlashInversion = false,
                midiNotes = emptyList(),
                noteNamesSummary = "Tap strings or keys",
                alternateSymbols = emptyList(),
                compatibleScales = emptyList(),
                compatibleScaleIntervals = listOf(0, 2, 4, 5, 7, 9, 11, 12),
            )
        }
        val names = if (preferFlats) flatNames else sharpNames
        val bassPc = ((clean.first() % 12) + 12) % 12
        val bassName = names[bassPc]
        val pcs = clean.map { ((it % 12) + 12) % 12 }.toSet()
        val analysis = ChordScaleAnalyzer.analyze(clean, preferFlats)

        var primary = analysis.primaryChord?.displayName
        var isSlash = analysis.primaryChord?.isInversion ?: false
        val extras = mutableListOf<String>()

        if (primary == null && pcs.size >= 3) {
            for (rootPc in pcs.sorted()) {
                val rel = pcs.map { ((it - rootPc) + 12) % 12 }.toSet()
                val rootName = names[rootPc]
                for (tpl in extraTemplates) {
                    if (rel == tpl.intervals) {
                        val slash = if (rootPc == bassPc) "" else "/$bassName"
                        val candidate = "$rootName${tpl.suffix}$slash"
                        if (primary == null) {
                            primary = candidate
                            isSlash = rootPc != bassPc
                        } else {
                            extras.add(candidate)
                        }
                    }
                }
            }
        }

        val finalPrimary = primary ?: "${bassName} cluster (${pcs.size} tones)"
        val alts = (analysis.alternateChords.map { it.displayName } + extras).distinct().take(4)
        val scaleNames = analysis.matchingScales.map { it.displayName }.ifEmpty { listOf("$bassName Major Pentatonic") }
        val scaleIntervals = analysis.matchingScales.firstOrNull()?.intervalsFromRoot ?: listOf(0, 2, 4, 7, 9, 12)
        val noteSummary = clean.joinToString(" ") { m ->
            val pc = ((m % 12) + 12) % 12
            val oct = (m / 12) - 1
            "${names[pc]}$oct"
        }

        return ReverseGripResult(
            primarySymbol = finalPrimary,
            bassName = bassName,
            isSlashInversion = isSlash,
            midiNotes = clean,
            noteNamesSummary = noteSummary,
            alternateSymbols = alts,
            compatibleScales = scaleNames,
            compatibleScaleIntervals = scaleIntervals,
        )
    }

    fun identifyFretboardGrip(
        tuning: InstrumentTuningSpec,
        fretsHighToLow: List<Int?>,
        capoFret: Int = 0,
        preferFlats: Boolean = false,
    ): ReverseGripResult {
        val safeCapo = if (tuning.supportsCapo) capoFret.coerceIn(0, 11) else 0
        val midiNotes = tuning.openMidiHighToLow.indices.mapNotNull { strIdx ->
            val fret = fretsHighToLow.getOrNull(strIdx) ?: return@mapNotNull null
            (tuning.openMidiHighToLow[strIdx] + fret.coerceIn(0, 15) + safeCapo).coerceIn(21, 108)
        }
        return identifyMidiGrip(midiNotes, preferFlats)
    }
}
