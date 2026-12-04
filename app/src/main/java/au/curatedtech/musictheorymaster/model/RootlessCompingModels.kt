package au.curatedtech.musictheorymaster.model

import au.curatedtech.musictheorymaster.midi.MusicXmlWriter
import au.curatedtech.musictheorymaster.midi.StandardMidiWriter
import kotlin.math.abs

enum class RootlessVoicingForm(
    val id: String,
    val label: String,
    val formula: String,
) {
    TypeA("type_a", "Start Type A", "3 – 5 – 7 – 9 (bottom-up)"),
    TypeB("type_b", "Start Type B", "7 – 9 – 3 – 5 (bottom-up)"),
    ;

    fun flipped(): RootlessVoicingForm = if (this == TypeA) TypeB else TypeA
}

enum class RootlessChordFunction {
    Minor9,
    Dominant13,
    Major9,
    HalfDim7,
    DominantAlt,
}

enum class CompingProgressionPreset(
    val id: String,
    val label: String,
    val description: String,
) {
    MajorTwoFiveOne("maj_251", "ii9 – V13 – Imaj9", "Classic Bill Evans Major ii–V–I voice-leading smooth A→B→A or B→A→B cycle."),
    MinorTwoFiveOne("min_251", "iiø7 – V7alt – im9", "Dark Minor ii–V–i pairing half-diminished guide tones with altered tension."),
    RhythmTurnaround("turnaround", "I – VI7 – ii9 – V13", "Four-bar jazz standard Rhythm Changes / 'I Got Rhythm' turnaround."),
    BackdoorCadence("backdoor", "iv9 – ♭VII13 – Imaj9", "Subdominant minor to backdoor ♭VII13 resolving smoothly by step into I."),
}

data class RootlessChordStep(
    val stepIndex: Int,
    val chordSymbol: String,
    val romanLabel: String,
    val form: RootlessVoicingForm,
    val thirdMidi: Int,
    val seventhMidi: Int,
    val midis: List<Int>,
    val noteNames: List<String>,
    val keybedHighlightIds: Set<String>,
    val thirdKeybedId: String,
    val guideToneSummary: String,
    val semitonesFromPrev: Int,
)

data class RootlessCompingSequence(
    val preset: CompingProgressionPreset,
    val keyLabel: String,
    val rootPc: Int,
    val startForm: RootlessVoicingForm,
    val steps: List<RootlessChordStep>,
    val totalSemitoneTravel: Int,
)

data class RootlessQuizQuestion(
    val id: String,
    val prompt: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String,
)

object RootlessCompingEngine {

    const val MIN_COMP_MIDI = 48
    const val MAX_COMP_MIDI = 76

    private val sharpFlatNames = listOf("C", "D♭", "D", "E♭", "E", "F", "F♯", "G", "A♭", "A", "B♭", "B")
    private val keybedIds = listOf("C", "Db", "D", "Eb", "E", "F", "Gb", "G", "Ab", "A", "Bb", "B")

    fun keyOptions(): List<Pair<String, Int>> = listOf(
        "C" to 0,
        "F" to 5,
        "B♭" to 10,
        "E♭" to 3,
        "A♭" to 8,
        "D♭" to 1,
        "G" to 7,
        "D" to 2,
        "A" to 9,
        "E" to 4,
        "B" to 11,
        "F♯" to 6,
    )

    fun noteLabel(midi: Int): String {
        val clean = midi.coerceIn(21, 108)
        val pc = ((clean % 12) + 12) % 12
        val oct = (clean / 12) - 1
        return "${sharpFlatNames[pc]}$oct"
    }

    private data class StepSpec(
        val rootOffset: Int,
        val roman: String,
        val suffix: String,
        val fn: RootlessChordFunction,
    )

    fun buildCompingSequence(
        preset: CompingProgressionPreset,
        keyRootPc: Int = 0,
        startForm: RootlessVoicingForm = RootlessVoicingForm.TypeA,
    ): RootlessCompingSequence {
        val cleanKey = ((keyRootPc % 12) + 12) % 12
        val specs = when (preset) {
            CompingProgressionPreset.MajorTwoFiveOne -> listOf(
                StepSpec(2, "ii9", "m9", RootlessChordFunction.Minor9),
                StepSpec(7, "V13", "13", RootlessChordFunction.Dominant13),
                StepSpec(0, "Imaj9", "maj9", RootlessChordFunction.Major9),
            )
            CompingProgressionPreset.MinorTwoFiveOne -> listOf(
                StepSpec(2, "iiø7", "m7♭5", RootlessChordFunction.HalfDim7),
                StepSpec(7, "V7alt", "7alt", RootlessChordFunction.DominantAlt),
                StepSpec(0, "im9", "m9", RootlessChordFunction.Minor9),
            )
            CompingProgressionPreset.RhythmTurnaround -> listOf(
                StepSpec(0, "Imaj9", "maj9", RootlessChordFunction.Major9),
                StepSpec(9, "VI7", "13", RootlessChordFunction.Dominant13),
                StepSpec(2, "ii9", "m9", RootlessChordFunction.Minor9),
                StepSpec(7, "V13", "13", RootlessChordFunction.Dominant13),
            )
            CompingProgressionPreset.BackdoorCadence -> listOf(
                StepSpec(5, "iv9", "m9", RootlessChordFunction.Minor9),
                StepSpec(10, "♭VII13", "13", RootlessChordFunction.Dominant13),
                StepSpec(0, "Imaj9", "maj9", RootlessChordFunction.Major9),
            )
        }

        val steps = mutableListOf<RootlessChordStep>()
        var form = startForm
        var prevMidis: List<Int>? = null
        var totalMotion = 0

        specs.forEachIndexed { idx, spec ->
            val chordRootPc = (cleanKey + spec.rootOffset) % 12
            val (offsets, thirdIdx, seventhIdx) = offsetsFor(spec.fn, form)
            val baseC3 = 48 + chordRootPc
            val candidates = (-1..1).map { shift ->
                offsets.map { (baseC3 + it + shift * 12) }
            }.filter { list -> list.all { it in MIN_COMP_MIDI..MAX_COMP_MIDI } }

            val chosenMidis = if (candidates.isEmpty()) {
                offsets.map { (baseC3 + it).coerceIn(MIN_COMP_MIDI, MAX_COMP_MIDI) }
            } else if (prevMidis == null) {
                candidates.minByOrNull { abs(it.average() - 60.0) } ?: candidates.first()
            } else {
                val p = prevMidis!!
                candidates.minByOrNull { cand ->
                    cand.zip(p).sumOf { (a, b) -> abs(a - b) }
                } ?: candidates.first()
            }

            val thirdMidi = chosenMidis[thirdIdx]
            val seventhMidi = chosenMidis[seventhIdx]
            val motion = prevMidis?.let { prev ->
                chosenMidis.zip(prev).sumOf { (a, b) -> abs(a - b) }
            } ?: 0
            totalMotion += motion

            val chordName = "${sharpFlatNames[chordRootPc]}${spec.suffix}"
            val thirdId = keybedIds[((thirdMidi % 12) + 12) % 12]
            val highlightSet = chosenMidis.map { keybedIds[((it % 12) + 12) % 12] }.toSet()

            steps.add(
                RootlessChordStep(
                    stepIndex = idx,
                    chordSymbol = chordName,
                    romanLabel = spec.roman,
                    form = form,
                    thirdMidi = thirdMidi,
                    seventhMidi = seventhMidi,
                    midis = chosenMidis,
                    noteNames = chosenMidis.map { noteLabel(it) },
                    keybedHighlightIds = highlightSet,
                    thirdKeybedId = thirdId,
                    guideToneSummary = "3rd ${noteLabel(thirdMidi)} • 7th ${noteLabel(seventhMidi)}",
                    semitonesFromPrev = motion,
                ),
            )
            prevMidis = chosenMidis
            form = form.flipped()
        }

        return RootlessCompingSequence(
            preset = preset,
            keyLabel = sharpFlatNames[cleanKey],
            rootPc = cleanKey,
            startForm = startForm,
            steps = steps,
            totalSemitoneTravel = totalMotion,
        )
    }

    fun exportMidi(sequence: RootlessCompingSequence): ByteArray =
        StandardMidiWriter.encodeChordsToMidi(
            chords = sequence.steps.map { it.midis },
            bpm = 104,
            beatsPerChord = 4,
            velocity = 84,
            trackName = "Rootless ${sequence.preset.label} in ${sequence.keyLabel}",
        )

    fun exportMusicXml(sequence: RootlessCompingSequence): String =
        MusicXmlWriter.encodeProgressionToMusicXml(
            chords = sequence.steps.map { it.midis },
            title = "Rootless ${sequence.preset.label} (${sequence.keyLabel})",
            bpm = 104,
            keyFifths = MusicXmlWriter.fifthsForKeyName(sequence.keyLabel),
            preferFlats = true,
        )

    private data class OffsetsTriple(
        val offsets: List<Int>,
        val thirdIndex: Int,
        val seventhIndex: Int,
    )

    private fun offsetsFor(fn: RootlessChordFunction, form: RootlessVoicingForm): OffsetsTriple = when (form) {
        RootlessVoicingForm.TypeA -> when (fn) {
            RootlessChordFunction.Minor9 -> OffsetsTriple(listOf(3, 7, 10, 14), 0, 2)
            RootlessChordFunction.Dominant13 -> OffsetsTriple(listOf(4, 9, 10, 14), 0, 2)
            RootlessChordFunction.Major9 -> OffsetsTriple(listOf(4, 7, 11, 14), 0, 2)
            RootlessChordFunction.HalfDim7 -> OffsetsTriple(listOf(3, 6, 10, 14), 0, 2)
            RootlessChordFunction.DominantAlt -> OffsetsTriple(listOf(4, 8, 10, 13), 0, 2)
        }
        RootlessVoicingForm.TypeB -> when (fn) {
            RootlessChordFunction.Minor9 -> OffsetsTriple(listOf(10, 14, 15, 19), 2, 0)
            RootlessChordFunction.Dominant13 -> OffsetsTriple(listOf(10, 14, 16, 21), 2, 0)
            RootlessChordFunction.Major9 -> OffsetsTriple(listOf(11, 14, 16, 19), 2, 0)
            RootlessChordFunction.HalfDim7 -> OffsetsTriple(listOf(10, 14, 15, 18), 2, 0)
            RootlessChordFunction.DominantAlt -> OffsetsTriple(listOf(10, 13, 16, 20), 2, 0)
        }
    }

    val quizQuestions: List<RootlessQuizQuestion> = listOf(
        RootlessQuizQuestion(
            id = "rc_q1",
            prompt = "In a Bill Evans Type A minor 9th voicing (3–5–7–9), which chord factor sits on the bottom?",
            options = listOf("The 3rd (above the omitted root)", "The 7th", "The 9th", "The Root"),
            correctIndex = 0,
            explanation = "Type A stacks 3–5–7–9 from bottom to top, putting the 3rd on the bottom while the bassist plays the root.",
        ),
        RootlessQuizQuestion(
            id = "rc_q2",
            prompt = "Why does a ii9→V13 progression alternate between Type A and Type B shapes?",
            options = listOf(
                "Each 7th steps down by half/whole step to become the next 3rd cleanly in place",
                "It eliminates all 3rds from every dominant chord",
                "It forces the hand to jump two octaves per measure",
                "It replaces the 9th with an octave doubling of the bass",
            ),
            correctIndex = 0,
            explanation = "Alternating Type A↔Type B keeps the hand nearly stationary: e.g. Dm9 Type A (F-A-C-E) moves just C→B into G13 Type B (F-A-B-E).",
        ),
        RootlessQuizQuestion(
            id = "rc_q3",
            prompt = "In a Type B G13 rootless voicing, which four notes sound from bottom to top?",
            options = listOf("F – A – B – E (7–9–3–13)", "B – D – F – A", "G – B – D – F", "E – G – B – D"),
            correctIndex = 0,
            explanation = "Type B puts the ♭7 (F) on the bottom, followed by the 9th (A), 3rd (B), and 13th (E).",
        ),
        RootlessQuizQuestion(
            id = "rc_q4",
            prompt = "Where is the ideal piano register to voice left-hand rootless comping shapes without muddiness?",
            options = listOf("Around C3 to E5 (middle staff zone)", "Below C2 in the sub-bass", "Above C6 in the piccolo octave", "Strictly unison middle C4"),
            correctIndex = 0,
            explanation = "Keeping rootless voicings around C3–E5 leaves room for the upright bass below and horn/melody solos above.",
        ),
    )
}
