package au.curatedtech.musictheorymaster.midi

enum class TransposeTargetInstrument(
    val id: String,
    val label: String,
    val writtenDeltaSt: Int,
) {
    ConcertC("concert_c", "Concert C (0)", 0),
    BbInstrument("bb", "B♭ (+2 st)", 2),
    EbInstrument("eb", "E♭ (+9 st)", 9),
    FHorn("f_horn", "F Horn (+7 st)", 7),
    AClarinet("a_clar", "A (+3 st)", 3),
}

enum class VoiceSplitMode(
    val id: String,
    val label: String,
) {
    FullScore("full", "Full Score"),
    TopMelody("top", "Top / Soprano"),
    InnerVoices("inner", "Inner Voices"),
    BassLine("bass", "Bass Line"),
}

enum class TransposerDemoPreset(
    val id: String,
    val label: String,
    val title: String,
    val bpm: Int,
    val sourceChords: List<List<Int>>,
) {
    ChoraleCMajor(
        id = "chorale_c",
        label = "SATB Chorale (C Maj)",
        title = "C Major SATB Chorale",
        bpm = 84,
        sourceChords = listOf(
            listOf(48, 60, 64, 67),
            listOf(53, 57, 65, 69),
            listOf(55, 59, 62, 67),
            listOf(48, 60, 64, 72),
        ),
    ),
    BrassFanfareFMajor(
        id = "brass_f",
        label = "Brass Quartet (F Maj)",
        title = "F Major Brass Fanfare",
        bpm = 108,
        sourceChords = listOf(
            listOf(41, 53, 57, 65),
            listOf(46, 53, 58, 62),
            listOf(48, 55, 60, 64),
            listOf(41, 53, 60, 69),
        ),
    ),
    JazzLeadBbMajor(
        id = "jazz_bb",
        label = "Lead ii–V–I (B♭ Maj)",
        title = "Bb Major II V I",
        bpm = 112,
        sourceChords = listOf(
            listOf(48, 58, 63, 67, 74),
            listOf(41, 57, 63, 67, 72),
            listOf(46, 57, 62, 69, 74),
        ),
    ),
}

data class TransposedScoreReport(
    val sourceTitle: String,
    val formatLabel: String,
    val bpm: Int,
    val semitoneShift: Int,
    val splitMode: VoiceSplitMode,
    val sourceChordCount: Int,
    val transposedChords: List<List<Int>>,
    val chordLabels: List<String>,
    val lowestNoteName: String,
    val highestNoteName: String,
    val lowestMidi: Int,
    val highestMidi: Int,
    val clampedNoteCount: Int,
    val withinComfortableTessitura: Boolean,
    val tessituraNote: String,
    val midiBytes: ByteArray,
    val musicXmlText: String,
)

sealed interface ScoreTransposeResult {
    data class Success(val report: TransposedScoreReport) : ScoreTransposeResult
    data class Failure(val reason: String) : ScoreTransposeResult
}

/**
 * Hardened offline score key-transposer & voice-part splitter.
 * Imports untrusted external `.mid`/`.musicxml` bytes strictly through [SafeScoreImporter]
 * (enforcing 64 KB cap, 32-measure cap, and XXE/DOCTYPE blocking) and always re-serializes
 * cleanly via [StandardMidiWriter] and [MusicXmlWriter] with zero raw XML passthrough.
 */
object ScoreTransposerWorkbench {

    const val MAX_IMPORT_BYTES = SafeScoreImporter.MAX_IMPORT_BYTES
    const val MIN_SHIFT = -12
    const val MAX_SHIFT = 12
    const val SAFE_TESSITURA_MIN = 40
    const val SAFE_TESSITURA_MAX = 84

    private val PITCH_NAMES = listOf("C", "C♯", "D", "E♭", "E", "F", "F♯", "G", "A♭", "A", "B♭", "B")

    fun noteName(midi: Int): String {
        val m = midi.coerceIn(21, 108)
        return "${PITCH_NAMES[((m % 12) + 12) % 12]}${(m / 12) - 1}"
    }

    fun splitChord(sortedChord: List<Int>, splitMode: VoiceSplitMode): List<Int> {
        val sorted = sortedChord.sorted()
        if (sorted.isEmpty()) return emptyList()
        return when (splitMode) {
            VoiceSplitMode.FullScore -> sorted
            VoiceSplitMode.TopMelody -> listOf(sorted.last())
            VoiceSplitMode.BassLine -> listOf(sorted.first())
            VoiceSplitMode.InnerVoices -> if (sorted.size >= 3) {
                sorted.subList(1, sorted.lastIndex)
            } else {
                listOf(sorted.last())
            }
        }
    }

    fun transformPreset(
        preset: TransposerDemoPreset,
        semitoneShift: Int,
        splitMode: VoiceSplitMode,
    ): ScoreTransposeResult = transformChords(
        title = preset.title,
        formatLabel = "Built-In Demo",
        bpm = preset.bpm,
        chordsMidi = preset.sourceChords,
        semitoneShift = semitoneShift,
        splitMode = splitMode,
    )

    fun transformBytes(
        bytes: ByteArray,
        semitoneShift: Int,
        splitMode: VoiceSplitMode,
    ): ScoreTransposeResult {
        if (bytes.isEmpty() || bytes.size > MAX_IMPORT_BYTES) {
            return ScoreTransposeResult.Failure("Score file is empty or exceeds ${MAX_IMPORT_BYTES / 1024} KB safety cap.")
        }
        return when (val imported = SafeScoreImporter.importAuto(bytes)) {
            is ScoreImportResult.Failure -> ScoreTransposeResult.Failure(imported.reason)
            is ScoreImportResult.Success -> transformChords(
                title = imported.score.title,
                formatLabel = imported.score.formatLabel,
                bpm = imported.score.bpm,
                chordsMidi = imported.score.chordsMidi,
                semitoneShift = semitoneShift,
                splitMode = splitMode,
            )
        }
    }

    fun transformText(
        rawText: String,
        semitoneShift: Int,
        splitMode: VoiceSplitMode,
    ): ScoreTransposeResult = transformBytes(
        bytes = rawText.toByteArray(Charsets.UTF_8),
        semitoneShift = semitoneShift,
        splitMode = splitMode,
    )

    private fun transformChords(
        title: String,
        formatLabel: String,
        bpm: Int,
        chordsMidi: List<List<Int>>,
        semitoneShift: Int,
        splitMode: VoiceSplitMode,
    ): ScoreTransposeResult {
        val boundedChords = chordsMidi
            .take(MusicXmlWriter.MAX_MEASURES)
            .filter { it.isNotEmpty() }
        if (boundedChords.isEmpty()) {
            return ScoreTransposeResult.Failure("No playable pitch events found inside score.")
        }
        val safeShift = semitoneShift.coerceIn(MIN_SHIFT, MAX_SHIFT)
        val safeBpm = bpm.coerceIn(40, 240)
        var clampedCount = 0

        val transformed = boundedChords.map { chord ->
            val part = splitChord(chord, splitMode)
            part.map { rawNote ->
                val shifted = rawNote + safeShift
                if (shifted !in 21..108) clampedCount += 1
                shifted.coerceIn(21, 108)
            }.distinct().sorted()
        }

        val flatNotes = transformed.flatten()
        val low = flatNotes.minOrNull() ?: 60
        val high = flatNotes.maxOrNull() ?: 60
        val comfortable = low >= SAFE_TESSITURA_MIN && high <= SAFE_TESSITURA_MAX
        val tessNote = if (comfortable) {
            "Tessitura Clean (${noteName(low)}–${noteName(high)}) fits standard ensemble range."
        } else {
            "Tessitura Caution (${noteName(low)}–${noteName(high)}): consider ±12st octave adjustment."
        }

        val cleanTitle = MusicXmlWriter.escapeXml("${title.ifBlank { "Score" }} (${splitMode.label})")
        val midiBytes = StandardMidiWriter.encodeChordsToMidi(
            chords = transformed,
            bpm = safeBpm,
            beatsPerChord = 2,
            trackName = "$title ${splitMode.label}",
        )
        val xmlText = MusicXmlWriter.encodeProgressionToMusicXml(
            chords = transformed,
            title = cleanTitle,
            bpm = safeBpm,
        )
        val labels = transformed.map { ch ->
            ch.joinToString("–") { noteName(it) }
        }

        return ScoreTransposeResult.Success(
            TransposedScoreReport(
                sourceTitle = title,
                formatLabel = formatLabel,
                bpm = safeBpm,
                semitoneShift = safeShift,
                splitMode = splitMode,
                sourceChordCount = boundedChords.size,
                transposedChords = transformed,
                chordLabels = labels,
                lowestNoteName = noteName(low),
                highestNoteName = noteName(high),
                lowestMidi = low,
                highestMidi = high,
                clampedNoteCount = clampedCount,
                withinComfortableTessitura = comfortable,
                tessituraNote = tessNote,
                midiBytes = midiBytes,
                musicXmlText = xmlText,
            ),
        )
    }
}
