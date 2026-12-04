package au.curatedtech.musictheorymaster.model

import au.curatedtech.musictheorymaster.audio.PianoSynthesizer

data class FretMarker(
    val stringIndex: Int,
    val fret: Int,
    val midiNote: Int,
    val noteLabel: String,
    val degreeLabel: String,
    val isRoot: Boolean,
    val isChordTone: Boolean,
)

enum class FretboardDisplayMode(val label: String) {
    Scale("Scale"),
    Chord("Chord"),
}

enum class FretboardLabelMode(val label: String) {
    Notes("Notes"),
    Degrees("Degrees"),
}

enum class FretboardInstrument(
    val id: String,
    val label: String,
    val shortLabel: String,
    val tuningSummary: String,
    val openStringMidi: List<Int>,
    val stringLabels: List<String>,
    val supportsCapo: Boolean,
) {
    Guitar6(
        id = "guitar_6",
        label = "Guitar (6-Str)",
        shortLabel = "Guitar",
        tuningSummary = "Standard E–A–D–G–B–E",
        openStringMidi = listOf(64, 59, 55, 50, 45, 40),
        stringLabels = listOf("e", "B", "G", "D", "A", "E"),
        supportsCapo = true,
    ),
    Bass4(
        id = "bass_4",
        label = "Bass Guitar (4-Str)",
        shortLabel = "Bass 4",
        tuningSummary = "Standard E1–A1–D2–G2",
        openStringMidi = listOf(43, 38, 33, 28),
        stringLabels = listOf("G", "D", "A", "E"),
        supportsCapo = false,
    ),
    Ukulele4(
        id = "ukulele_4",
        label = "Ukulele (High-G)",
        shortLabel = "Ukulele",
        tuningSummary = "Reentrant G4–C4–E4–A4",
        openStringMidi = listOf(69, 64, 60, 67),
        stringLabels = listOf("A", "E", "C", "G"),
        supportsCapo = true,
    ),
}

data class CapoTranspositionResult(
    val soundingKeyName: String,
    val capoFret: Int,
    val chordShapeKeyName: String,
    val summary: String,
)

object GuitarFretboardMapper {

    const val STRING_COUNT = 6
    const val MAX_FRET = 12

    // Standard tuning top-to-bottom on fretboard diagram: String 1 (E4) .. String 6 (E2)
    val openStringMidi: List<Int> = FretboardInstrument.Guitar6.openStringMidi
    val stringLabels: List<String> = FretboardInstrument.Guitar6.stringLabels
    val inlayFrets: Set<Int> = setOf(3, 5, 7, 9, 12)

    private val sharpNames = listOf("C", "C♯", "D", "D♯", "E", "F", "F♯", "G", "G♯", "A", "A♯", "B")
    private val flatNames = listOf("C", "D♭", "D", "E♭", "E", "F", "G♭", "G", "A♭", "A", "B♭", "B")

    private val degreeBySemitone = mapOf(
        0 to "R",
        1 to "♭2",
        2 to "2",
        3 to "♭3",
        4 to "3",
        5 to "4",
        6 to "♭5",
        7 to "5",
        8 to "♭6",
        9 to "6",
        10 to "♭7",
        11 to "7",
    )

    fun computeCapoMapping(
        soundingRootPitchClass: Int,
        capoFret: Int,
        preferFlats: Boolean = false,
    ): CapoTranspositionResult {
        val safeCapo = capoFret.coerceIn(0, 11)
        val safeSoundingPc = ((soundingRootPitchClass % 12) + 12) % 12
        val shapePc = ((safeSoundingPc - safeCapo) % 12 + 12) % 12
        val names = if (preferFlats) flatNames else sharpNames
        val soundingName = names[safeSoundingPc]
        val shapeName = names[shapePc]
        val summary = if (safeCapo == 0) {
            "Open tuning (No Capo): Play $soundingName shapes"
        } else {
            "Capo $safeCapo: Play $shapeName shape → sounds $soundingName"
        }
        return CapoTranspositionResult(
            soundingKeyName = soundingName,
            capoFret = safeCapo,
            chordShapeKeyName = shapeName,
            summary = summary,
        )
    }

    fun midiForStringAndFret(
        stringIndex: Int,
        fret: Int,
        instrument: FretboardInstrument = FretboardInstrument.Guitar6,
    ): Int {
        val tuning = instrument.openStringMidi
        val safeString = stringIndex.coerceIn(0, tuning.lastIndex)
        val safeFret = fret.coerceIn(0, MAX_FRET)
        return (tuning[safeString] + safeFret)
            .coerceIn(PianoSynthesizer.MIN_MIDI_NOTE, PianoSynthesizer.MAX_MIDI_NOTE)
    }

    fun noteNameForMidi(
        midiNote: Int,
        preferFlats: Boolean,
    ): String {
        val pc = ((midiNote % 12) + 12) % 12
        return if (preferFlats) flatNames[pc] else sharpNames[pc]
    }

    fun mapScale(
        rootPitchClass: Int,
        intervals: List<Int>,
        preferFlats: Boolean,
        maxFret: Int = MAX_FRET,
        instrument: FretboardInstrument = FretboardInstrument.Guitar6,
        capoFret: Int = 0,
    ): List<FretMarker> {
        val safeRootPc = ((rootPitchClass % 12) + 12) % 12
        val safeMaxFret = maxFret.coerceIn(0, MAX_FRET)
        val safeCapo = if (instrument.supportsCapo) capoFret.coerceIn(0, safeMaxFret) else 0
        val allowedOffsets = intervals.map { ((it % 12) + 12) % 12 }.toSet()
        val chordHighlightOffsets = setOf(0, 3, 4, 7, 10, 11)
        val markers = mutableListOf<FretMarker>()

        for (stringIdx in instrument.openStringMidi.indices) {
            for (fret in safeCapo..safeMaxFret) {
                val midi = midiForStringAndFret(stringIdx, fret, instrument)
                val pc = ((midi % 12) + 12) % 12
                val offset = ((pc - safeRootPc) % 12 + 12) % 12
                if (offset in allowedOffsets) {
                    markers.add(
                        FretMarker(
                            stringIndex = stringIdx,
                            fret = fret,
                            midiNote = midi,
                            noteLabel = noteNameForMidi(midi, preferFlats),
                            degreeLabel = degreeBySemitone[offset] ?: "?",
                            isRoot = offset == 0,
                            isChordTone = offset in chordHighlightOffsets,
                        ),
                    )
                }
            }
        }
        return markers
    }

    fun mapChord(
        rootPitchClass: Int,
        chordMidiNotes: List<Int>,
        preferFlats: Boolean,
        maxFret: Int = MAX_FRET,
        instrument: FretboardInstrument = FretboardInstrument.Guitar6,
        capoFret: Int = 0,
    ): List<FretMarker> {
        val safeRootPc = ((rootPitchClass % 12) + 12) % 12
        val chordPcs = chordMidiNotes.map { ((it % 12) + 12) % 12 }.toSet()
        val safeMaxFret = maxFret.coerceIn(0, MAX_FRET)
        val safeCapo = if (instrument.supportsCapo) capoFret.coerceIn(0, safeMaxFret) else 0
        val markers = mutableListOf<FretMarker>()

        for (stringIdx in instrument.openStringMidi.indices) {
            for (fret in safeCapo..safeMaxFret) {
                val midi = midiForStringAndFret(stringIdx, fret, instrument)
                val pc = ((midi % 12) + 12) % 12
                if (pc in chordPcs) {
                    val offset = ((pc - safeRootPc) % 12 + 12) % 12
                    markers.add(
                        FretMarker(
                            stringIndex = stringIdx,
                            fret = fret,
                            midiNote = midi,
                            noteLabel = noteNameForMidi(midi, preferFlats),
                            degreeLabel = degreeBySemitone[offset] ?: "?",
                            isRoot = offset == 0,
                            isChordTone = true,
                        ),
                    )
                }
            }
        }
        return markers
    }
}
