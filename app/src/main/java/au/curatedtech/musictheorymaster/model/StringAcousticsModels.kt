package au.curatedtech.musictheorymaster.model

import kotlin.math.abs

enum class OrchestralStringInstrument(
    val id: String,
    val label: String,
    val shortLabel: String,
    val openStringsMidi: List<Int>,
    val stringLabels: List<String>,
    val maxComfortableSpanSt: Int,
) {
    Violin(
        id = "violin",
        label = "Violin (G3–D4–A4–E5)",
        shortLabel = "Violin",
        openStringsMidi = listOf(55, 62, 69, 76),
        stringLabels = listOf("G3 (IV)", "D4 (III)", "A4 (II)", "E5 (I)"),
        maxComfortableSpanSt = 7,
    ),
    Viola(
        id = "viola",
        label = "Viola (C3–G3–D4–A4)",
        shortLabel = "Viola",
        openStringsMidi = listOf(48, 55, 62, 69),
        stringLabels = listOf("C3 (IV)", "G3 (III)", "D4 (II)", "A4 (I)"),
        maxComfortableSpanSt = 7,
    ),
    Cello(
        id = "cello",
        label = "Cello (C2–G2–D3–A3)",
        shortLabel = "Cello",
        openStringsMidi = listOf(36, 43, 50, 57),
        stringLabels = listOf("C2 (IV)", "G2 (III)", "D3 (II)", "A3 (I)"),
        maxComfortableSpanSt = 4,
    ),
    DoubleBass(
        id = "double_bass",
        label = "Double Bass (E1–A1–D2–G2)",
        shortLabel = "Bass",
        openStringsMidi = listOf(28, 33, 38, 43),
        stringLabels = listOf("E1 (IV)", "A1 (III)", "D2 (II)", "G2 (I)"),
        maxComfortableSpanSt = 3,
    ),
}

enum class NaturalHarmonicSpec(
    val fractionLabel: String,
    val partialNumber: Int,
    val nodeOffsetSt: Int,
    val soundingOffsetSt: Int,
    val intervalSummary: String,
) {
    HalfString1_2("1/2 String", 2, 12, 12, "Octave node (touch +P8 → sounds +P8)"),
    ThirdString1_3("1/3 String", 3, 7, 19, "Fifth node (touch +P5 → sounds +P12)"),
    QuarterString1_4("1/4 String", 4, 5, 24, "Fourth node (touch +P4 → sounds +2 Oct)"),
    FifthString1_5("1/5 String", 5, 4, 28, "Maj 3rd node (touch +M3 → sounds +2 Oct+M3)"),
}

enum class DoubleStopPlayabilityGrade(val label: String) {
    Comfortable("Comfortable"),
    StretchCaution("Stretch / Caution"),
    RolledOnly("Rolled Only"),
    Impossible("Impossible"),
}

data class NaturalHarmonicResult(
    val instrument: OrchestralStringInstrument,
    val stringIndex: Int,
    val stringLabel: String,
    val nodeSpec: NaturalHarmonicSpec,
    val openStringMidi: Int,
    val touchNodeMidi: Int,
    val soundingMidi: Int,
    val openStringName: String,
    val touchNodeName: String,
    val soundingName: String,
)

data class ArtificialHarmonicResult(
    val instrument: OrchestralStringInstrument,
    val stringIndex: Int,
    val stringLabel: String,
    val stoppedOffsetSt: Int,
    val stoppedMidi: Int,
    val touchNodeMidi: Int,
    val soundingMidi: Int,
    val stoppedName: String,
    val touchNodeName: String,
    val soundingName: String,
)

data class DoubleStopValidationResult(
    val instrument: OrchestralStringInstrument,
    val lowerStringIndex: Int,
    val lowerOffsetSt: Int,
    val upperStringIndex: Int,
    val upperOffsetSt: Int,
    val lowerMidi: Int,
    val upperMidi: Int,
    val lowerNoteName: String,
    val upperNoteName: String,
    val soundingIntervalSemitones: Int,
    val positionLabel: String,
    val grade: DoubleStopPlayabilityGrade,
    val explanation: String,
    val usesOpenStringResonance: Boolean,
)

data class StringAcousticsQuestion(
    val id: String,
    val prompt: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String,
)

object StringAcousticsEngine {

    private val PITCH_NAMES = listOf("C", "C♯", "D", "E♭", "E", "F", "F♯", "G", "A♭", "A", "B♭", "B")

    fun noteName(midi: Int): String {
        val clamped = midi.coerceIn(21, 108)
        val pc = ((clamped % 12) + 12) % 12
        val oct = (clamped / 12) - 1
        return "${PITCH_NAMES[pc]}$oct"
    }

    fun computeNaturalHarmonic(
        instrument: OrchestralStringInstrument,
        stringIndex: Int,
        nodeSpec: NaturalHarmonicSpec,
    ): NaturalHarmonicResult {
        val safeIdx = stringIndex.coerceIn(0, instrument.openStringsMidi.lastIndex)
        val openMidi = instrument.openStringsMidi[safeIdx]
        val touchMidi = (openMidi + nodeSpec.nodeOffsetSt).coerceIn(21, 108)
        val soundMidi = (openMidi + nodeSpec.soundingOffsetSt).coerceIn(21, 108)
        return NaturalHarmonicResult(
            instrument = instrument,
            stringIndex = safeIdx,
            stringLabel = instrument.stringLabels[safeIdx],
            nodeSpec = nodeSpec,
            openStringMidi = openMidi,
            touchNodeMidi = touchMidi,
            soundingMidi = soundMidi,
            openStringName = noteName(openMidi),
            touchNodeName = noteName(touchMidi),
            soundingName = noteName(soundMidi),
        )
    }

    fun computeArtificialTouchFourth(
        instrument: OrchestralStringInstrument,
        stringIndex: Int,
        stoppedOffsetSt: Int,
    ): ArtificialHarmonicResult {
        val safeIdx = stringIndex.coerceIn(0, instrument.openStringsMidi.lastIndex)
        val safeOffset = stoppedOffsetSt.coerceIn(1, 12)
        val openMidi = instrument.openStringsMidi[safeIdx]
        val stopped = (openMidi + safeOffset).coerceIn(21, 108)
        val touchNode = (stopped + 5).coerceIn(21, 108)
        val sounding = (stopped + 24).coerceIn(21, 108)
        return ArtificialHarmonicResult(
            instrument = instrument,
            stringIndex = safeIdx,
            stringLabel = instrument.stringLabels[safeIdx],
            stoppedOffsetSt = safeOffset,
            stoppedMidi = stopped,
            touchNodeMidi = touchNode,
            soundingMidi = sounding,
            stoppedName = noteName(stopped),
            touchNodeName = noteName(touchNode),
            soundingName = noteName(sounding),
        )
    }

    fun evaluateDoubleStop(
        instrument: OrchestralStringInstrument,
        lowerStringIndex: Int,
        lowerOffsetSt: Int,
        upperStringIndex: Int,
        upperOffsetSt: Int,
    ): DoubleStopValidationResult {
        val lIdx = lowerStringIndex.coerceIn(0, instrument.openStringsMidi.lastIndex)
        val uIdx = upperStringIndex.coerceIn(0, instrument.openStringsMidi.lastIndex)
        val lOff = lowerOffsetSt.coerceIn(0, 12)
        val uOff = upperOffsetSt.coerceIn(0, 12)
        val lowerMidi = (instrument.openStringsMidi[lIdx] + lOff).coerceIn(21, 108)
        val upperMidi = (instrument.openStringsMidi[uIdx] + uOff).coerceIn(21, 108)
        val usesOpen = lOff == 0 || uOff == 0
        val minStoppedOff = listOfNotNull(lOff.takeIf { it > 0 }, uOff.takeIf { it > 0 }).minOrNull() ?: 0
        val posNumber = when {
            minStoppedOff == 0 -> "Open / Pos I"
            minStoppedOff <= 2 -> "Pos I"
            minStoppedOff <= 4 -> "Pos II"
            minStoppedOff <= 5 -> "Pos III"
            minStoppedOff <= 7 -> "Pos IV"
            minStoppedOff <= 9 -> "Pos V"
            minStoppedOff <= 10 -> "Pos VI"
            else -> "Pos VII"
        }

        val stringGap = abs(uIdx - lIdx)
        val semitoneGap = abs(upperMidi - lowerMidi)
        val fingerStretch = if (lOff == 0 || uOff == 0) 0 else abs(uOff - lOff)

        val (grade, explanation) = when {
            lIdx == uIdx -> DoubleStopPlayabilityGrade.Impossible to
                "Both notes occupy the same physical string (${instrument.stringLabels[lIdx]}); split divisi or move to adjacent strings."
            stringGap > 1 -> DoubleStopPlayabilityGrade.RolledOnly to
                "Non-adjacent strings cannot be bowed cleanly at once; must be arpeggiated / rolled across intermediate string(s)."
            lOff == 0 && uOff == 0 -> DoubleStopPlayabilityGrade.Comfortable to
                "Open-string resonance double-stop on adjacent strings: maximum acoustic ring and effortless left-hand ease."
            lOff > 0 && uOff > 0 && lOff == uOff -> DoubleStopPlayabilityGrade.StretchCaution to
                "Equal fingerboard offset (+${lOff}st) requires simultaneous fifth-barring with a single finger pad."
            fingerStretch > instrument.maxComfortableSpanSt -> DoubleStopPlayabilityGrade.StretchCaution to
                "Left-hand stretch of ${fingerStretch}st exceeds comfortable ${instrument.shortLabel} hand frame (max ${instrument.maxComfortableSpanSt}st)."
            else -> DoubleStopPlayabilityGrade.Comfortable to
                buildString {
                    append("Adjacent strings with clean ${fingerStretch}st stopped frame ($posNumber). ")
                    if (usesOpen) append("Uses open-string sympathetic resonance.")
                }.trim()
        }

        return DoubleStopValidationResult(
            instrument = instrument,
            lowerStringIndex = lIdx,
            lowerOffsetSt = lOff,
            upperStringIndex = uIdx,
            upperOffsetSt = uOff,
            lowerMidi = lowerMidi,
            upperMidi = upperMidi,
            lowerNoteName = noteName(lowerMidi),
            upperNoteName = noteName(upperMidi),
            soundingIntervalSemitones = semitoneGap,
            positionLabel = posNumber,
            grade = grade,
            explanation = explanation,
            usesOpenStringResonance = usesOpen,
        )
    }

    val quizQuestions: List<StringAcousticsQuestion> = listOf(
        StringAcousticsQuestion(
            id = "str_q1",
            prompt = "Lightly touching the 1/3 node (a Perfect 5th above an open Violin A4 string) produces which sounding harmonic?",
            options = listOf("E6 (Octave + P5 above open A4)", "E5 (Unison at the touch node)", "A5 (1 octave above open A4)", "C♯6"),
            correctIndex = 0,
            explanation = "Dividing the string in 3 excites the 3rd partial: an octave + P5 above the open string (A4 → E6).",
        ),
        StringAcousticsQuestion(
            id = "str_q2",
            prompt = "In a standard Artificial Touch-Fourth harmonic (firm stop + light finger a P4 higher), what pitch actually sounds?",
            options = listOf("Two octaves above the lower stopped note", "A Perfect 4th above the stopped note", "An octave above the touch node", "A Major 10th above the open string"),
            correctIndex = 0,
            explanation = "Touching a P4 above the stopped finger divides the vibrating length into quarters (4th partial = +24 semitones).",
        ),
        StringAcousticsQuestion(
            id = "str_q3",
            prompt = "Which two notes are strictly impossible to sustain simultaneously as a true double-stop on standard Violin (G3–D4–A4–E5)?",
            options = listOf("G3 + B3 (both on lowest G string)", "D4 + A4 (adjacent open strings)", "G3 + F♯4", "A4 + C6"),
            correctIndex = 0,
            explanation = "Notes below D4 can only be played on the G string, so two simultaneous notes both on the G string cannot coexist.",
        ),
        StringAcousticsQuestion(
            id = "str_q4",
            prompt = "Why do orchestrators prefer placing one note of a fast Cello or Bass double-stop on an open string?",
            options = listOf(
                "Zero left-hand stretch for that voice plus rich sympathetic resonance",
                "Open strings sound muted and dry",
                "It transposes the cello up two octaves",
                "It eliminates bow crossings automatically",
            ),
            correctIndex = 0,
            explanation = "Cello and Double Bass have wide physical semitone spacing; pairing one open string stabilizes intonation and ring.",
        ),
        StringAcousticsQuestion(
            id = "str_q5",
            prompt = "What happens if an orchestrator writes a stopped double-stop spanning two non-adjacent strings (e.g., Violin G + A strings with empty D string skipped)?",
            options = listOf(
                "The bow cannot avoid the middle D string; it must be rolled or broken",
                "It produces an automatic artificial harmonic",
                "The player raises the bridge",
                "It sounds as a Perfect Octave unison cleanly",
            ),
            correctIndex = 0,
            explanation = "A curved bow cannot bypass an intermediate string; simultaneous double-stops require adjacent strings (or broken chords).",
        ),
        StringAcousticsQuestion(
            id = "str_q6",
            prompt = "How is standard orchestral Double Bass pitched relative to written treble/bass notation?",
            options = listOf(
                "Tunes E1–A1–D2–G2 (in fourths, sounding 1 octave below written bass clef)",
                "Tunes C2–G2–D3–A3 (in fifths)",
                "Tunes G3–D4–A4–E5",
                "Tunes F1–C2–G2–D3",
            ),
            correctIndex = 0,
            explanation = "Unlike Violin/Viola/Cello (tuned in 5ths), Double Bass tunes E1–A1–D2–G2 in Perfect 4ths to keep left-hand shifts manageable.",
        ),
    )
}
