package au.curatedtech.musictheorymaster.model

import au.curatedtech.musictheorymaster.midi.MusicXmlWriter
import au.curatedtech.musictheorymaster.midi.StandardMidiWriter

enum class MotifTransformKind(
    val id: String,
    val label: String,
    val ruleSummary: String,
) {
    SequenceUp2nd("seq_up", "Sequence (+2st)", "Transcribes the whole motif one whole-step (+2 semitones) higher preserving rhythm."),
    DiatonicInversion("inversion", "Inversion", "Reflects every interval upside-down around the opening anchor pitch."),
    Retrograde("retrograde", "Retrograde", "Reverses both pitches and durations from end back to start."),
    Augmentation("augmentation", "Augment (2×)", "Doubles rhythmic durations (clamped <= 8) for solemn thematic gravity."),
    Diminution("diminution", "Diminish (÷2)", "Halves rhythmic durations (>= 1) to accelerate momentum toward a climax."),
    Fragmentation("fragment", "Fragmentation", "Isolates the opening 2-note head cell (liquidation before a cadence)."),
    OctaveDisplacement("octave_disp", "8ve Leap", "Displaces alternating notes ±12 semitones for wide orchestral/modern color."),
}

data class MotifPreset(
    val id: String,
    val label: String,
    val scaleRootPc: Int,
    val midiNotes: List<Int>,
    val durationUnits: List<Int>,
    val styleHint: String,
)

data class MotifTransformResult(
    val preset: MotifPreset,
    val kind: MotifTransformKind,
    val originalMidis: List<Int>,
    val originalDurations: List<Int>,
    val transformedMidis: List<Int>,
    val transformedDurations: List<Int>,
    val originalNoteLabels: List<String>,
    val transformedNoteLabels: List<String>,
)

data class MotifQuizQuestion(
    val id: String,
    val prompt: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String,
    val preset: MotifPreset,
    val kind: MotifTransformKind,
)

object MotifTransformationEngine {

    const val MIN_MIDI = 48
    const val MAX_MIDI = 88
    const val MAX_NOTES = 16
    const val MIN_DUR = 1
    const val MAX_DUR = 8

    private val noteNames = listOf("C", "C♯", "D", "E♭", "E", "F", "F♯", "G", "A♭", "A", "B♭", "B")

    val presets: List<MotifPreset> = listOf(
        MotifPreset(
            id = "beethoven5",
            label = "Fate Head Cell",
            scaleRootPc = 0,
            midiNotes = listOf(67, 67, 67, 63),
            durationUnits = listOf(1, 1, 1, 4),
            styleHint = "Three repeated short-short-short strokes plunging a Major 3rd into long hold.",
        ),
        MotifPreset(
            id = "baroque_scalar",
            label = "Baroque Turn",
            scaleRootPc = 0,
            midiNotes = listOf(60, 62, 64, 65, 67, 64),
            durationUnits = listOf(1, 1, 1, 1, 2, 2),
            styleHint = "Rising stepwise pentachord returning crisply via minor 3rd leap.",
        ),
        MotifPreset(
            id = "lyrical_arch",
            label = "Romantic Arch",
            scaleRootPc = 5,
            midiNotes = listOf(65, 69, 72, 74, 72, 69),
            durationUnits = listOf(2, 1, 1, 2, 1, 2),
            styleHint = "Expressive rising major arpeggio cresting onto the 6th degree before settling.",
        ),
        MotifPreset(
            id = "sync_leap",
            label = "Modern Angular",
            scaleRootPc = 2,
            midiNotes = listOf(62, 69, 67, 74, 73),
            durationUnits = listOf(2, 1, 2, 1, 3),
            styleHint = "Crisp open fifth followed by step-back and raised 7th octave apex.",
        ),
    )

    fun noteLabel(midi: Int): String {
        val clean = midi.coerceIn(21, 108)
        val pc = ((clean % 12) + 12) % 12
        val oct = (clean / 12) - 1
        return "${noteNames[pc]}$oct"
    }

    fun applyTransformation(
        preset: MotifPreset,
        kind: MotifTransformKind,
    ): MotifTransformResult {
        val origMidis = preset.midiNotes.take(MAX_NOTES).map { it.coerceIn(MIN_MIDI, MAX_MIDI) }
        val origDurs = preset.durationUnits.take(origMidis.size).map { it.coerceIn(MIN_DUR, MAX_DUR) }
        val anchor = origMidis.firstOrNull() ?: 60

        val (transM, transD) = when (kind) {
            MotifTransformKind.SequenceUp2nd ->
                origMidis.map { (it + 2).coerceIn(MIN_MIDI, MAX_MIDI) } to origDurs
            MotifTransformKind.DiatonicInversion ->
                origMidis.map { (anchor - (it - anchor)).coerceIn(MIN_MIDI, MAX_MIDI) } to origDurs
            MotifTransformKind.Retrograde ->
                origMidis.reversed() to origDurs.reversed()
            MotifTransformKind.Augmentation ->
                origMidis to origDurs.map { (it * 2).coerceIn(MIN_DUR, MAX_DUR) }
            MotifTransformKind.Diminution ->
                origMidis to origDurs.map { (it / 2).coerceIn(MIN_DUR, MAX_DUR) }
            MotifTransformKind.Fragmentation -> {
                val headM = origMidis.take(2)
                val headD = origDurs.take(2)
                (headM + headM.map { (it + 2).coerceIn(MIN_MIDI, MAX_MIDI) }) to (headD + headD)
            }
            MotifTransformKind.OctaveDisplacement -> {
                val displaced = origMidis.mapIndexed { idx, midi ->
                    if (idx % 2 == 1) (midi + 12).coerceIn(MIN_MIDI, MAX_MIDI) else midi
                }
                displaced to origDurs
            }
        }

        val safeM = transM.take(MAX_NOTES).map { it.coerceIn(MIN_MIDI, MAX_MIDI) }
        val safeD = transD.take(safeM.size).map { it.coerceIn(MIN_DUR, MAX_DUR) }

        return MotifTransformResult(
            preset = preset,
            kind = kind,
            originalMidis = origMidis,
            originalDurations = origDurs,
            transformedMidis = safeM,
            transformedDurations = safeD,
            originalNoteLabels = origMidis.map { noteLabel(it) },
            transformedNoteLabels = safeM.map { noteLabel(it) },
        )
    }

    fun playbackComparison(result: MotifTransformResult): List<List<Int>> =
        result.originalMidis.map { listOf(it) } + result.transformedMidis.map { listOf(it) }

    fun exportMidi(
        preset: MotifPreset,
        kind: MotifTransformKind,
    ): ByteArray {
        val res = applyTransformation(preset, kind)
        return StandardMidiWriter.encodeChordsToMidi(
            chords = playbackComparison(res),
            bpm = 100,
            beatsPerChord = 1,
            velocity = 88,
            trackName = "Motif ${preset.label} - ${kind.label}",
        )
    }

    fun exportMusicXml(
        preset: MotifPreset,
        kind: MotifTransformKind,
    ): String {
        val res = applyTransformation(preset, kind)
        return MusicXmlWriter.encodeProgressionToMusicXml(
            chords = playbackComparison(res),
            title = "Motif ${preset.label} (${kind.label})",
            bpm = 100,
            keyFifths = 0,
            preferFlats = true,
        )
    }

    val quizQuestions: List<MotifQuizQuestion> = listOf(
        MotifQuizQuestion(
            id = "mt_q1",
            prompt = "When a composer keeps all melodic intervals in the same direction and size, just shifted +2 semitones higher, this is called a:",
            options = listOf("Real Sequence", "Retrograde Inversion", "Augmentation", "Liquidation"),
            correctIndex = 0,
            explanation = "Shifting a complete motif identically up or down by pitch step is a sequence (strict semitone shifts produce a real sequence).",
            preset = presets[1],
            kind = MotifTransformKind.SequenceUp2nd,
        ),
        MotifQuizQuestion(
            id = "mt_q2",
            prompt = "Isolating just a motif's opening 2-note cell and repeating it rapidly before a cadence is known as:",
            options = listOf("Fragmentation", "Augmentation", "Diatonic Inversion", "Pedal Point"),
            correctIndex = 0,
            explanation = "Fragmentation breaks a theme into tiny memorable cells to accelerate tension toward a phrase goal.",
            preset = presets[0],
            kind = MotifTransformKind.Fragmentation,
        ),
        MotifQuizQuestion(
            id = "mt_q3",
            prompt = "Which rhythmic transformation doubles every note duration so a nimble motif becomes stately and broad?",
            options = listOf("Augmentation (2×)", "Diminution (÷2)", "Retrograde", "Octave Displacement"),
            correctIndex = 0,
            explanation = "Augmentation expands note durations (typically doubling quarters to halves), widening rhythmic breadth.",
            preset = presets[2],
            kind = MotifTransformKind.Augmentation,
        ),
        MotifQuizQuestion(
            id = "mt_q4",
            prompt = "Turning an ascending Perfect 5th (+7 semitones) into a descending Perfect 5th (−7 semitones) exemplifies:",
            options = listOf("Melodic Inversion", "Retrograde", "Harmonic Sequence", "Augmentation"),
            correctIndex = 0,
            explanation = "Melodic inversion mirrors every signed interval around a pitch axis while retaining contour symmetry.",
            preset = presets[3],
            kind = MotifTransformKind.DiatonicInversion,
        ),
    )
}
