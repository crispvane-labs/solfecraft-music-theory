package au.curatedtech.musictheorymaster.model

/**
 * Staff clef display mode for Guided Lessons and Speed Note Reader.
 */
enum class StaffClefMode(
    val id: String,
    val label: String,
    val shortLabel: String,
) {
    Treble(id = "treble", label = "Treble Clef", shortLabel = "Treble"),
    Bass(id = "bass", label = "Bass Clef", shortLabel = "Bass"),
    Alto(id = "alto", label = "Alto Clef", shortLabel = "Alto"),
    Tenor(id = "tenor", label = "Tenor Clef", shortLabel = "Tenor"),
    GrandStaff(id = "grand", label = "Grand Staff", shortLabel = "Grand");

    companion object {
        fun byId(id: String): StaffClefMode =
            entries.firstOrNull { it.id == id } ?: Treble
    }
}

/**
 * Key label visibility setting for TouchPianoKeybed exam readiness.
 */
enum class KeyLabelMode(
    val id: String,
    val label: String,
    val shortLabel: String,
) {
    All(id = "all", label = "All Notes", shortLabel = "All"),
    COnly(id = "c_only", label = "C-Only", shortLabel = "C-Only"),
    Hidden(id = "hidden", label = "Hidden (Exam)", shortLabel = "Hidden");

    companion object {
        fun byId(id: String): KeyLabelMode =
            entries.firstOrNull { it.id == id } ?: All
    }
}

data class StaffNotePlacement(
    val diatonicOffset: Int,
    val accidental: String,
    val displayOctave: Int,
    val assignedClef: StaffClefMode,
)

object StaffNoteCatalog {

    const val TREBLE_BOTTOM_LINE_STEP = 30 // E4 = 4 * 7 + 2
    const val BASS_BOTTOM_LINE_STEP = 18   // G2 = 2 * 7 + 4
    const val ALTO_BOTTOM_LINE_STEP = 24   // F3 = 3 * 7 + 3 (C4 sits on middle line 3, offset 4)
    const val TENOR_BOTTOM_LINE_STEP = 22  // D3 = 3 * 7 + 1 (C4 sits on 4th line, offset 6)

    fun effectiveClefForMidi(midi: Int, mode: StaffClefMode): StaffClefMode = when (mode) {
        StaffClefMode.Treble -> StaffClefMode.Treble
        StaffClefMode.Bass -> StaffClefMode.Bass
        StaffClefMode.Alto -> StaffClefMode.Alto
        StaffClefMode.Tenor -> StaffClefMode.Tenor
        StaffClefMode.GrandStaff -> if (midi < 60) StaffClefMode.Bass else StaffClefMode.Treble
    }

    fun placementForNote(
        noteId: String,
        preferFlats: Boolean,
        clefMode: StaffClefMode = StaffClefMode.Treble,
        spellingHint: String? = null,
    ): StaffNotePlacement {
        val midi = MusicTheoryCatalog.midiForNoteId(noteId)
        val assignedClef = effectiveClefForMidi(midi, clefMode)
        val pc = ((midi % 12) + 12) % 12
        var octave = (midi / 12) - 1
        val letter: Char
        val accidental: String

        if (!spellingHint.isNullOrBlank()) {
            val cleaned = spellingHint.substringBefore(" (").trim()
            letter = cleaned.firstOrNull { it in 'A'..'G' } ?: 'C'
            accidental = when {
                cleaned.contains('♯') || cleaned.contains('#') -> "♯"
                cleaned.contains('♭') -> "♭"
                else -> ""
            }
            if (letter == 'C' && pc == 11) octave += 1
            if (letter == 'B' && pc == 0) octave -= 1
        } else {
            val (resolvedLetter, resolvedAcc) = when (pc) {
                0 -> 'C' to ""
                1 -> if (preferFlats) 'D' to "♭" else 'C' to "♯"
                2 -> 'D' to ""
                3 -> if (preferFlats) 'E' to "♭" else 'D' to "♯"
                4 -> 'E' to ""
                5 -> 'F' to ""
                6 -> if (preferFlats) 'G' to "♭" else 'F' to "♯"
                7 -> 'G' to ""
                8 -> if (preferFlats) 'A' to "♭" else 'G' to "♯"
                9 -> 'A' to ""
                10 -> if (preferFlats) 'B' to "♭" else 'A' to "♯"
                else -> 'B' to ""
            }
            letter = resolvedLetter
            accidental = resolvedAcc
        }

        val letterIdx = when (letter) {
            'C' -> 0
            'D' -> 1
            'E' -> 2
            'F' -> 3
            'G' -> 4
            'A' -> 5
            else -> 6
        }
        val referenceBottomStep = when (assignedClef) {
            StaffClefMode.Bass -> BASS_BOTTOM_LINE_STEP
            StaffClefMode.Alto -> ALTO_BOTTOM_LINE_STEP
            StaffClefMode.Tenor -> TENOR_BOTTOM_LINE_STEP
            else -> TREBLE_BOTTOM_LINE_STEP
        }
        val diatonicOffset = (octave * 7 + letterIdx) - referenceBottomStep
        return StaffNotePlacement(
            diatonicOffset = diatonicOffset,
            accidental = accidental,
            displayOctave = octave,
            assignedClef = assignedClef,
        )
    }

    fun pitchLabelForNote(
        noteId: String,
        preferFlats: Boolean = false,
        spellingHint: String? = null,
    ): String {
        val placement = placementForNote(
            noteId = noteId,
            preferFlats = preferFlats,
            clefMode = StaffClefMode.Treble,
            spellingHint = spellingHint,
        )
        val base = if (!spellingHint.isNullOrBlank()) {
            spellingHint.substringBefore(" (").trim()
        } else {
            MusicTheoryCatalog.displayNoteName(noteId, preferFlats = preferFlats)
        }
        return "$base${placement.displayOctave}"
    }

    fun speedReaderPoolFor(clefMode: StaffClefMode): List<String> = when (clefMode) {
        StaffClefMode.Treble -> MusicTheoryCatalog.speedReaderNoteIds
        StaffClefMode.Bass -> listOf("C3", "D3", "E3", "F3", "G3", "A3", "B3", "C4")
        StaffClefMode.Alto -> listOf("F3", "G3", "A3", "B3", "C4", "D", "E", "F", "G")
        StaffClefMode.Tenor -> listOf("D3", "E3", "F3", "G3", "A3", "B3", "C4", "D", "E")
        StaffClefMode.GrandStaff -> listOf(
            "C3", "D3", "E3", "F3", "G3", "A3", "B3", "C4",
            "D", "E", "F", "G", "A", "B", "C5",
        )
    }

    fun shiftNoteIdByOctaves(noteId: String, octaveDelta: Int): String {
        if (octaveDelta == 0) return noteId
        val shiftedMidi = (MusicTheoryCatalog.midiForNoteId(noteId) + octaveDelta * 12).coerceIn(21, 108)
        return MusicTheoryCatalog.canonicalNoteId(shiftedMidi)
    }

    fun bassKeyWindow(): PianoWindowSpec = PianoWindowSpec(minWhiteMidi = 48, maxWhiteMidi = 60)

    fun altoKeyWindow(): PianoWindowSpec = PianoWindowSpec(minWhiteMidi = 53, maxWhiteMidi = 67)

    fun tenorKeyWindow(): PianoWindowSpec = PianoWindowSpec(minWhiteMidi = 50, maxWhiteMidi = 64)

    fun trebleKeyWindow(): PianoWindowSpec = PianoWindowSpec(minWhiteMidi = 60, maxWhiteMidi = 72)
}
