package au.curatedtech.musictheorymaster.model

data class IdentifiedChord(
    val displayName: String,
    val rootName: String,
    val qualityLabel: String,
    val bassName: String,
    val isInversion: Boolean,
    val intervalsLabel: String,
    val confidenceScore: Int,
)

data class MatchingScale(
    val rootName: String,
    val scaleName: String,
    val displayName: String,
    val intervalsFromRoot: List<Int>,
)

data class HarmonicAnalysisResult(
    val selectedNoteLabels: List<String>,
    val primaryChord: IdentifiedChord?,
    val alternateChords: List<IdentifiedChord>,
    val matchingScales: List<MatchingScale>,
)

object ChordScaleAnalyzer {

    const val MIN_MIDI = 36
    const val MAX_MIDI = 96
    const val MAX_NOTES = 6

    private val sharpNames = listOf("C", "C♯", "D", "D♯", "E", "F", "F♯", "G", "G♯", "A", "A♯", "B")
    private val flatNames = listOf("C", "D♭", "D", "E♭", "E", "F", "G♭", "G", "A♭", "A", "B♭", "B")

    private data class ChordTemplate(
        val id: String,
        val symbolSuffix: String,
        val label: String,
        val pitchClasses: Set<Int>,
        val priority: Int,
    )

    private data class ScaleTemplate(
        val name: String,
        val intervals: List<Int>,
        val pitchClasses: Set<Int>,
    )

    private val chordTemplates = listOf(
        ChordTemplate("maj", "", "Major Triad", setOf(0, 4, 7), 100),
        ChordTemplate("min", "m", "Minor Triad", setOf(0, 3, 7), 99),
        ChordTemplate("dim", "dim", "Diminished Triad", setOf(0, 3, 6), 95),
        ChordTemplate("aug", "aug", "Augmented Triad", setOf(0, 4, 8), 94),
        ChordTemplate("sus4", "sus4", "Suspended 4th", setOf(0, 5, 7), 92),
        ChordTemplate("sus2", "sus2", "Suspended 2nd", setOf(0, 2, 7), 91),
        ChordTemplate("dom7", "7", "Dominant 7th", setOf(0, 4, 7, 10), 90),
        ChordTemplate("maj7", "maj7", "Major 7th", setOf(0, 4, 7, 11), 89),
        ChordTemplate("min7", "m7", "Minor 7th", setOf(0, 3, 7, 10), 88),
        ChordTemplate("m7b5", "m7♭5", "Half-Diminished 7th", setOf(0, 3, 6, 10), 87),
        ChordTemplate("dim7", "dim7", "Diminished 7th", setOf(0, 3, 6, 9), 86),
        ChordTemplate("minmaj7", "m(maj7)", "Minor Major 7th", setOf(0, 3, 7, 11), 84),
        ChordTemplate("6", "6", "Major 6th", setOf(0, 4, 7, 9), 80),
        ChordTemplate("m6", "m6", "Minor 6th", setOf(0, 3, 7, 9), 79),
        ChordTemplate("add9", "add9", "Add 9", setOf(0, 2, 4, 7), 78),
        ChordTemplate("9", "9", "Dominant 9th", setOf(0, 2, 4, 7, 10), 77),
        ChordTemplate("maj9", "maj9", "Major 9th", setOf(0, 2, 4, 7, 11), 76),
        ChordTemplate("5", "5", "Power Chord (No 3rd)", setOf(0, 7), 70),
    )

    private val scaleTemplates = listOf(
        ScaleTemplate("Major", listOf(0, 2, 4, 5, 7, 9, 11, 12), setOf(0, 2, 4, 5, 7, 9, 11)),
        ScaleTemplate("Natural Minor", listOf(0, 2, 3, 5, 7, 8, 10, 12), setOf(0, 2, 3, 5, 7, 8, 10)),
        ScaleTemplate("Harmonic Minor", listOf(0, 2, 3, 5, 7, 8, 11, 12), setOf(0, 2, 3, 5, 7, 8, 11)),
        ScaleTemplate("Dorian", listOf(0, 2, 3, 5, 7, 9, 10, 12), setOf(0, 2, 3, 5, 7, 9, 10)),
        ScaleTemplate("Mixolydian", listOf(0, 2, 4, 5, 7, 9, 10, 12), setOf(0, 2, 4, 5, 7, 9, 10)),
        ScaleTemplate("Major Pentatonic", listOf(0, 2, 4, 7, 9, 12), setOf(0, 2, 4, 7, 9)),
        ScaleTemplate("Blues Scale", listOf(0, 3, 5, 6, 7, 10, 12), setOf(0, 3, 5, 6, 7, 10)),
    )

    fun noteNameForPitchClass(
        pitchClass: Int,
        preferFlats: Boolean = false,
    ): String {
        val pc = ((pitchClass % 12) + 12) % 12
        return if (preferFlats) flatNames[pc] else sharpNames[pc]
    }

    fun noteLabelForMidi(
        midi: Int,
        preferFlats: Boolean = false,
    ): String {
        val clamped = midi.coerceIn(MIN_MIDI, MAX_MIDI)
        val octave = (clamped / 12) - 1
        return "${noteNameForPitchClass(clamped, preferFlats)}$octave"
    }

    fun analyze(
        midiNotes: Collection<Int>,
        preferFlats: Boolean = false,
    ): HarmonicAnalysisResult {
        val sortedMidi = midiNotes
            .map { it.coerceIn(MIN_MIDI, MAX_MIDI) }
            .distinct()
            .sorted()
            .take(MAX_NOTES)
        val noteLabels = sortedMidi.map { noteLabelForMidi(it, preferFlats) }
        if (sortedMidi.size < 2) {
            val matching = if (sortedMidi.size == 1) {
                matchingScalesFor(setOf(((sortedMidi.first() % 12) + 12) % 12), sortedMidi.first() % 12, preferFlats)
            } else {
                emptyList()
            }
            return HarmonicAnalysisResult(
                selectedNoteLabels = noteLabels,
                primaryChord = null,
                alternateChords = emptyList(),
                matchingScales = matching,
            )
        }

        val bassMidi = sortedMidi.first()
        val bassPc = ((bassMidi % 12) + 12) % 12
        val pitchClasses = sortedMidi.map { ((it % 12) + 12) % 12 }.toSet()
        val bassName = noteNameForPitchClass(bassPc, preferFlats)

        val candidates = mutableListOf<IdentifiedChord>()
        for (rootPc in pitchClasses.sorted()) {
            val normalizedPcs = pitchClasses.map { ((it - rootPc) + 12) % 12 }.toSet()
            val rootName = noteNameForPitchClass(rootPc, preferFlats)
            val isRootPosition = rootPc == bassPc
            for (tpl in chordTemplates) {
                if (normalizedPcs == tpl.pitchClasses) {
                    val bonus = if (isRootPosition) 25 else 0
                    val slashSuffix = if (isRootPosition) "" else "/$bassName"
                    candidates.add(
                        IdentifiedChord(
                            displayName = "$rootName${tpl.symbolSuffix}$slashSuffix",
                            rootName = rootName,
                            qualityLabel = if (isRootPosition) {
                                "${tpl.label} (Root Position)"
                            } else {
                                "${tpl.label} (Slash /$bassName)"
                            },
                            bassName = bassName,
                            isInversion = !isRootPosition,
                            intervalsLabel = tpl.pitchClasses.sorted().joinToString("–"),
                            confidenceScore = tpl.priority + bonus,
                        ),
                    )
                }
            }
        }

        val orderedChords = candidates
            .sortedWith(
                compareByDescending<IdentifiedChord> { it.confidenceScore }
                    .thenBy { it.isInversion }
                    .thenBy { it.displayName },
            )
            .distinctBy { it.displayName }

        val scales = matchingScalesFor(pitchClasses, bassPc, preferFlats)
        return HarmonicAnalysisResult(
            selectedNoteLabels = noteLabels,
            primaryChord = orderedChords.firstOrNull(),
            alternateChords = orderedChords.drop(1).take(4),
            matchingScales = scales,
        )
    }

    private fun matchingScalesFor(
        pitchClasses: Set<Int>,
        preferredBassPc: Int,
        preferFlats: Boolean,
    ): List<MatchingScale> {
        if (pitchClasses.isEmpty()) return emptyList()
        val results = mutableListOf<MatchingScale>()
        for (rootPc in 0 until 12) {
            val relative = pitchClasses.map { ((it - rootPc) + 12) % 12 }.toSet()
            val rootName = noteNameForPitchClass(rootPc, preferFlats)
            for (tpl in scaleTemplates) {
                if (relative.all { it in tpl.pitchClasses }) {
                    results.add(
                        MatchingScale(
                            rootName = rootName,
                            scaleName = tpl.name,
                            displayName = "$rootName ${tpl.name}",
                            intervalsFromRoot = tpl.intervals,
                        ),
                    )
                }
            }
        }
        return results
            .sortedWith(
                compareByDescending<MatchingScale> { it.rootName == noteNameForPitchClass(preferredBassPc, preferFlats) }
                    .thenBy { scaleTemplates.indexOfFirst { s -> s.name == it.scaleName } },
            )
            .take(6)
    }
}
