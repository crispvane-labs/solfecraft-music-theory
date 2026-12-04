package au.curatedtech.musictheorymaster.model

import au.curatedtech.musictheorymaster.midi.MusicXmlWriter
import au.curatedtech.musictheorymaster.midi.StandardMidiWriter

data class PartWritingExercise(
    val id: String,
    val title: String,
    val shortLabel: String,
    val keyLabel: String,
    val tonicPc: Int,
    val requiredChordPcs: List<Set<Int>>,
    val essentialPcs: List<Set<Int>>,
    val startingChords: List<SatbChordVoicing>,
    val referenceChords: List<SatbChordVoicing>,
)

data class PartWritingGrade(
    val scorePercent: Int,
    val voiceLeadingIssues: List<VoiceLeadingIssue>,
    val chordToneNotes: List<String>,
    val passed: Boolean,
)

/**
 * Interactive 4-part SATB exercise engine with locked-Bass part-writing controls,
 * chord-tone coverage checking, voice-leading grading, and safe MIDI / MusicXML export.
 */
object SatbPartWritingEngine {

    val exercises: List<PartWritingExercise> = listOf(
        PartWritingExercise(
            id = "pw_authentic",
            title = "I – IV – V – I Authentic",
            shortLabel = "I–IV–V–I",
            keyLabel = "C Major",
            tonicPc = 0,
            requiredChordPcs = listOf(
                setOf(0, 4, 7),
                setOf(5, 9, 0),
                setOf(7, 11, 2),
                setOf(0, 4, 7),
            ),
            essentialPcs = listOf(
                setOf(0, 4),
                setOf(5, 9),
                setOf(7, 11),
                setOf(0, 4),
            ),
            startingChords = listOf(
                SatbChordVoicing("I", bassMidi = 48, tenorMidi = 55, altoMidi = 64, sopranoMidi = 72),
                SatbChordVoicing("IV", bassMidi = 41, tenorMidi = 57, altoMidi = 65, sopranoMidi = 74),
                SatbChordVoicing("V", bassMidi = 43, tenorMidi = 55, altoMidi = 60, sopranoMidi = 71),
                SatbChordVoicing("I", bassMidi = 48, tenorMidi = 55, altoMidi = 64, sopranoMidi = 72),
            ),
            referenceChords = listOf(
                SatbChordVoicing("I", bassMidi = 48, tenorMidi = 55, altoMidi = 64, sopranoMidi = 72),
                SatbChordVoicing("IV", bassMidi = 41, tenorMidi = 57, altoMidi = 65, sopranoMidi = 72),
                SatbChordVoicing("V", bassMidi = 43, tenorMidi = 55, altoMidi = 62, sopranoMidi = 71),
                SatbChordVoicing("I", bassMidi = 48, tenorMidi = 55, altoMidi = 64, sopranoMidi = 72),
            ),
        ),
        PartWritingExercise(
            id = "pw_ii6_v7_i",
            title = "I – ii6 – V7 – I Cadence",
            shortLabel = "I–ii6–V7–I",
            keyLabel = "C Major",
            tonicPc = 0,
            requiredChordPcs = listOf(
                setOf(0, 4, 7),
                setOf(2, 5, 9),
                setOf(7, 11, 2, 5),
                setOf(0, 4, 7),
            ),
            essentialPcs = listOf(
                setOf(0, 4),
                setOf(2, 5),
                setOf(7, 11, 5),
                setOf(0, 4),
            ),
            startingChords = listOf(
                SatbChordVoicing("I", bassMidi = 48, tenorMidi = 55, altoMidi = 64, sopranoMidi = 72),
                SatbChordVoicing("ii6", bassMidi = 41, tenorMidi = 57, altoMidi = 64, sopranoMidi = 69),
                SatbChordVoicing("V7", bassMidi = 43, tenorMidi = 55, altoMidi = 65, sopranoMidi = 72, isDominantSeventh = true, seventhPc = 5),
                SatbChordVoicing("I", bassMidi = 48, tenorMidi = 55, altoMidi = 64, sopranoMidi = 72),
            ),
            referenceChords = listOf(
                SatbChordVoicing("I", bassMidi = 48, tenorMidi = 55, altoMidi = 64, sopranoMidi = 72),
                SatbChordVoicing("ii6", bassMidi = 41, tenorMidi = 57, altoMidi = 62, sopranoMidi = 69),
                SatbChordVoicing("V7", bassMidi = 43, tenorMidi = 55, altoMidi = 65, sopranoMidi = 71, isDominantSeventh = true, seventhPc = 5),
                SatbChordVoicing("I", bassMidi = 48, tenorMidi = 55, altoMidi = 64, sopranoMidi = 72),
            ),
        ),
        PartWritingExercise(
            id = "pw_submediant",
            title = "I – vi – IV – V – I Phrase",
            shortLabel = "I–vi–IV–V–I",
            keyLabel = "C Major",
            tonicPc = 0,
            requiredChordPcs = listOf(
                setOf(0, 4, 7),
                setOf(9, 0, 4),
                setOf(5, 9, 0),
                setOf(7, 11, 2),
                setOf(0, 4, 7),
            ),
            essentialPcs = listOf(
                setOf(0, 4),
                setOf(9, 0),
                setOf(5, 9),
                setOf(7, 11),
                setOf(0, 4),
            ),
            startingChords = listOf(
                SatbChordVoicing("I", bassMidi = 48, tenorMidi = 55, altoMidi = 64, sopranoMidi = 72),
                SatbChordVoicing("vi", bassMidi = 45, tenorMidi = 57, altoMidi = 65, sopranoMidi = 72),
                SatbChordVoicing("IV", bassMidi = 41, tenorMidi = 57, altoMidi = 65, sopranoMidi = 72),
                SatbChordVoicing("V", bassMidi = 43, tenorMidi = 55, altoMidi = 62, sopranoMidi = 71),
                SatbChordVoicing("I", bassMidi = 48, tenorMidi = 55, altoMidi = 64, sopranoMidi = 72),
            ),
            referenceChords = listOf(
                SatbChordVoicing("I", bassMidi = 48, tenorMidi = 55, altoMidi = 64, sopranoMidi = 72),
                SatbChordVoicing("vi", bassMidi = 45, tenorMidi = 57, altoMidi = 64, sopranoMidi = 72),
                SatbChordVoicing("IV", bassMidi = 41, tenorMidi = 57, altoMidi = 65, sopranoMidi = 72),
                SatbChordVoicing("V", bassMidi = 43, tenorMidi = 55, altoMidi = 62, sopranoMidi = 71),
                SatbChordVoicing("I", bassMidi = 48, tenorMidi = 55, altoMidi = 64, sopranoMidi = 72),
            ),
        ),
        PartWritingExercise(
            id = "pw_minor_cadence",
            title = "i – iv – V7 – i Harmonic Minor",
            shortLabel = "i–iv–V7–i",
            keyLabel = "C Minor",
            tonicPc = 0,
            requiredChordPcs = listOf(
                setOf(0, 3, 7),
                setOf(5, 8, 0),
                setOf(7, 11, 2, 5),
                setOf(0, 3, 7),
            ),
            essentialPcs = listOf(
                setOf(0, 3),
                setOf(5, 8),
                setOf(7, 11, 5),
                setOf(0, 3),
            ),
            startingChords = listOf(
                SatbChordVoicing("i", bassMidi = 48, tenorMidi = 55, altoMidi = 63, sopranoMidi = 72),
                SatbChordVoicing("iv", bassMidi = 41, tenorMidi = 56, altoMidi = 65, sopranoMidi = 74),
                SatbChordVoicing("V7", bassMidi = 43, tenorMidi = 55, altoMidi = 65, sopranoMidi = 71, isDominantSeventh = true, seventhPc = 5),
                SatbChordVoicing("i", bassMidi = 48, tenorMidi = 55, altoMidi = 63, sopranoMidi = 72),
            ),
            referenceChords = listOf(
                SatbChordVoicing("i", bassMidi = 48, tenorMidi = 55, altoMidi = 63, sopranoMidi = 72),
                SatbChordVoicing("iv", bassMidi = 41, tenorMidi = 56, altoMidi = 65, sopranoMidi = 72),
                SatbChordVoicing("V7", bassMidi = 43, tenorMidi = 55, altoMidi = 65, sopranoMidi = 71, isDominantSeventh = true, seventhPc = 5),
                SatbChordVoicing("i", bassMidi = 48, tenorMidi = 55, altoMidi = 63, sopranoMidi = 72),
            ),
        ),
    )

    fun nudgeVoice(
        chords: List<SatbChordVoicing>,
        chordIndex: Int,
        voice: SatbVoice,
        semitones: Int,
    ): List<SatbChordVoicing> {
        val safeList = chords.take(SatbVoiceLeadingEngine.MAX_CHORDS)
        if (safeList.isEmpty() || voice == SatbVoice.Bass) return safeList
        val safeIdx = chordIndex.coerceIn(0, safeList.lastIndex)
        val delta = semitones.coerceIn(-12, 12)
        val target = safeList[safeIdx]
        val clamped = (target.midiFor(voice) + delta).coerceIn(voice.minMidi, voice.maxMidi)
        val updated = target.withVoiceMidi(voice, clamped)
        return safeList.mapIndexed { idx, item -> if (idx == safeIdx) updated else item }
    }

    fun gradeExercise(
        exercise: PartWritingExercise,
        chords: List<SatbChordVoicing>,
    ): PartWritingGrade {
        val safeChords = chords.take(SatbVoiceLeadingEngine.MAX_CHORDS)
        val vlIssues = SatbVoiceLeadingEngine.analyzeProgression(safeChords, tonicPc = exercise.tonicPc)
        val toneNotes = mutableListOf<String>()

        safeChords.forEachIndexed { idx, chord ->
            val allowed = exercise.requiredChordPcs.getOrNull(idx) ?: return@forEachIndexed
            val essential = exercise.essentialPcs.getOrNull(idx) ?: emptySet()
            val pcs = chord.midiNotesSorted().map { ((it % 12) + 12) % 12 }.toSet()
            val nonChord = pcs.filter { it !in allowed }
            if (nonChord.isNotEmpty()) {
                val names = nonChord.joinToString(", ") { SatbVoiceLeadingEngine.noteNamePc(it) }
                toneNotes.add("Chord ${idx + 1} (${chord.romanLabel}): Non-chord tone $names.")
            }
            val missing = essential.filter { it !in pcs }
            if (missing.isNotEmpty()) {
                val names = missing.joinToString(", ") { SatbVoiceLeadingEngine.noteNamePc(it) }
                toneNotes.add("Chord ${idx + 1} (${chord.romanLabel}): Missing required $names.")
            }
        }

        val penalty = (vlIssues.size * 15) + (toneNotes.size * 18)
        val score = (100 - penalty).coerceIn(0, 100)
        return PartWritingGrade(
            scorePercent = score,
            voiceLeadingIssues = vlIssues,
            chordToneNotes = toneNotes,
            passed = score >= 85 && vlIssues.isEmpty() && toneNotes.isEmpty(),
        )
    }

    fun exportMidi(
        title: String,
        chords: List<SatbChordVoicing>,
    ): ByteArray = StandardMidiWriter.encodeChordsToMidi(
        chords = chords.take(SatbVoiceLeadingEngine.MAX_CHORDS).map { it.midiNotesSorted() },
        bpm = 84,
        beatsPerChord = 2,
        trackName = title.ifBlank { "SATB Part-Writing" },
    )

    fun exportMusicXml(
        title: String,
        chords: List<SatbChordVoicing>,
    ): String = MusicXmlWriter.encodeSatbToMusicXml(
        chords = chords.take(SatbVoiceLeadingEngine.MAX_CHORDS),
        title = title.ifBlank { "SATB Part-Writing Exercise" },
        bpm = 84,
    )
}
