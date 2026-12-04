package au.curatedtech.musictheorymaster.model

import au.curatedtech.musictheorymaster.midi.MusicXmlWriter
import au.curatedtech.musictheorymaster.midi.StandardMidiWriter

enum class HarpPedalPosition(
    val offsetSt: Int,
    val symbol: String,
    val notchIndexTopToBottom: Int, // 0 = Flat (top), 1 = Natural (mid), 2 = Sharp (bottom)
) {
    Flat(-1, "♭", 0),
    Natural(0, "♮", 1),
    Sharp(1, "♯", 2),
    ;

    fun nextCycle(): HarpPedalPosition = when (this) {
        Flat -> Natural
        Natural -> Sharp
        Sharp -> Flat
    }
}

enum class HarpPedalLetter(
    val letter: String,
    val naturalPc: Int,
    val isLeftFoot: Boolean,
) {
    // Canonical concert harp foot layout: Left foot D–C–B | Right foot E–F–G–A
    D("D", 2, true),
    C("C", 0, true),
    B("B", 11, true),
    E("E", 4, false),
    F("F", 5, false),
    G("G", 7, false),
    A("A", 9, false),
    ;

    val scaleDegreeIndex: Int
        get() = when (this) {
            C -> 0; D -> 1; E -> 2; F -> 3; G -> 4; A -> 5; B -> 6
        }
}

enum class HarpGlissandoPreset(
    val id: String,
    val label: String,
    val shortLabel: String,
    val description: String,
    val diagramPositions: Map<HarpPedalLetter, HarpPedalPosition>,
) {
    C9Enharmonic(
        id = "harp_c9",
        label = "C9 Enharmonic Gliss",
        shortLabel = "C9 Gliss",
        description = "Eliminates F & A clashes via F♭(=E) and A♯(=B♭) enharmonic synonyms so sweeping strings ring pure C9.",
        diagramPositions = mapOf(
            HarpPedalLetter.D to HarpPedalPosition.Natural,
            HarpPedalLetter.C to HarpPedalPosition.Natural,
            HarpPedalLetter.B to HarpPedalPosition.Flat,
            HarpPedalLetter.E to HarpPedalPosition.Natural,
            HarpPedalLetter.F to HarpPedalPosition.Flat,
            HarpPedalLetter.G to HarpPedalPosition.Natural,
            HarpPedalLetter.A to HarpPedalPosition.Sharp,
        ),
    ),
    Dim7Enharmonic(
        id = "harp_dim7",
        label = "C°7 Diminished Gliss",
        shortLabel = "Dim7 Gliss",
        description = "Maps all 7 strings cleanly onto C–E♭–F♯–A using D♯(=E♭), B♯(=C), and G♭(=F♯) double-synonyms.",
        diagramPositions = mapOf(
            HarpPedalLetter.D to HarpPedalPosition.Sharp,
            HarpPedalLetter.C to HarpPedalPosition.Natural,
            HarpPedalLetter.B to HarpPedalPosition.Sharp,
            HarpPedalLetter.E to HarpPedalPosition.Flat,
            HarpPedalLetter.F to HarpPedalPosition.Sharp,
            HarpPedalLetter.G to HarpPedalPosition.Flat,
            HarpPedalLetter.A to HarpPedalPosition.Natural,
        ),
    ),
    PentatonicMajor(
        id = "harp_pentatonic",
        label = "C Major Pentatonic (Debussy)",
        shortLabel = "Pentatonic",
        description = "Uses B♯(=C) and F♭(=E) to dissolve half-step tension, yielding pure 5-note Impressionist water shimmer.",
        diagramPositions = mapOf(
            HarpPedalLetter.D to HarpPedalPosition.Natural,
            HarpPedalLetter.C to HarpPedalPosition.Natural,
            HarpPedalLetter.B to HarpPedalPosition.Sharp,
            HarpPedalLetter.E to HarpPedalPosition.Natural,
            HarpPedalLetter.F to HarpPedalPosition.Flat,
            HarpPedalLetter.G to HarpPedalPosition.Natural,
            HarpPedalLetter.A to HarpPedalPosition.Natural,
        ),
    ),
    WholeToneDebussy(
        id = "harp_wholetone",
        label = "Whole-Tone Impressionist Gliss",
        shortLabel = "Whole-Tone",
        description = "Tunes strings to [C, D, E, F♯, G♯, A♯/B♭] spanning all six symmetric whole-tone degrees.",
        diagramPositions = mapOf(
            HarpPedalLetter.D to HarpPedalPosition.Natural,
            HarpPedalLetter.C to HarpPedalPosition.Natural,
            HarpPedalLetter.B to HarpPedalPosition.Flat,
            HarpPedalLetter.E to HarpPedalPosition.Natural,
            HarpPedalLetter.F to HarpPedalPosition.Sharp,
            HarpPedalLetter.G to HarpPedalPosition.Sharp,
            HarpPedalLetter.A to HarpPedalPosition.Sharp,
        ),
    ),
    RapidFootConflict(
        id = "harp_foot_conflict",
        label = "Double Same-Foot Change Trap",
        shortLabel = "Foot Conflict",
        description = "Forces 2+ simultaneous pedal moves on the same foot (e.g. D♭+C♭+B♭) against C Natural tuning — warns of rapid foot bottleneck.",
        diagramPositions = mapOf(
            HarpPedalLetter.D to HarpPedalPosition.Flat,
            HarpPedalLetter.C to HarpPedalPosition.Flat,
            HarpPedalLetter.B to HarpPedalPosition.Flat,
            HarpPedalLetter.E to HarpPedalPosition.Flat,
            HarpPedalLetter.F to HarpPedalPosition.Natural,
            HarpPedalLetter.G to HarpPedalPosition.Flat,
            HarpPedalLetter.A to HarpPedalPosition.Flat,
        ),
    ),
}

data class HarpPedalState(
    val positions: Map<HarpPedalLetter, HarpPedalPosition>,
    val diagramString: String,
    val pitchClasses: Set<Int>,
    val uniqueToneCount: Int,
    val enharmonicSynonyms: List<String>,
    val footConflictWarning: String?,
    val glissandoMidis: List<Int>,
)

data class HarpQuizQuestion(
    val id: String,
    val prompt: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String,
)

object HarpPedalEngine {

    const val MIN_HARP_MIDI = 48
    const val MAX_HARP_MIDI = 96

    val baselineNatural: Map<HarpPedalLetter, HarpPedalPosition> =
        HarpPedalLetter.entries.associateWith { HarpPedalPosition.Natural }

    fun evaluateState(
        positions: Map<HarpPedalLetter, HarpPedalPosition>,
        baselineComparison: Map<HarpPedalLetter, HarpPedalPosition> = baselineNatural,
    ): HarpPedalState {
        val complete = HarpPedalLetter.entries.associateWith { positions[it] ?: HarpPedalPosition.Natural }
        val leftDiagram = listOf(HarpPedalLetter.D, HarpPedalLetter.C, HarpPedalLetter.B)
            .joinToString("") { "${it.letter}${complete[it]?.symbol}" }
        val rightDiagram = listOf(HarpPedalLetter.E, HarpPedalLetter.F, HarpPedalLetter.G, HarpPedalLetter.A)
            .joinToString("") { "${it.letter}${complete[it]?.symbol}" }
        val diagramStr = "$leftDiagram | $rightDiagram"

        val pcToStrings = mutableMapOf<Int, MutableList<String>>()
        val oneOctaveAscending = HarpPedalLetter.entries
            .sortedBy { it.scaleDegreeIndex }
            .map { pedal ->
                val pos = complete[pedal] ?: HarpPedalPosition.Natural
                val pc = ((pedal.naturalPc + pos.offsetSt) % 12 + 12) % 12
                val baseOct = 60 + pedal.naturalPc + pos.offsetSt
                pcToStrings.getOrPut(pc) { mutableListOf() }.add("${pedal.letter}${pos.symbol}")
                baseOct.coerceIn(MIN_HARP_MIDI, MAX_HARP_MIDI)
            }

        val synonyms = pcToStrings.values.filter { it.size > 1 }.map { it.joinToString(" = ") }

        // Check foot change conflicts against reference tuning
        val leftDiffs = HarpPedalLetter.entries.count { it.isLeftFoot && complete[it] != baselineComparison[it] }
        val rightDiffs = HarpPedalLetter.entries.count { !it.isLeftFoot && complete[it] != baselineComparison[it] }
        val warning = when {
            leftDiffs >= 3 || rightDiffs >= 3 ->
                "Foot bottleneck: $leftDiffs Left + $rightDiffs Right pedal shifts from C Natural — stage early in score."
            leftDiffs > 1 ->
                "Left-foot simultaneous shift ($leftDiffs of D/C/B) impossible on one beat without beat spacing."
            rightDiffs > 1 ->
                "Right-foot simultaneous shift ($rightDiffs of E/F/G/A) impossible on one beat without beat spacing."
            else -> null
        }

        // Build sweeping 2-octave up + top turnaround (<= 20 notes)
        val oct1 = oneOctaveAscending.sorted()
        val oct2 = oct1.map { (it + 12).coerceIn(MIN_HARP_MIDI, MAX_HARP_MIDI) }
        val sweep = (oct1 + oct2 + oct2.asReversed().drop(1).take(4)).distinct().take(20)

        return HarpPedalState(
            positions = complete,
            diagramString = diagramStr,
            pitchClasses = pcToStrings.keys,
            uniqueToneCount = pcToStrings.keys.size,
            enharmonicSynonyms = synonyms,
            footConflictWarning = warning,
            glissandoMidis = sweep,
        )
    }

    fun exportMidi(state: HarpPedalState, label: String): ByteArray {
        val chords = state.glissandoMidis.map { listOf(it) }
        return StandardMidiWriter.encodeChordsToMidi(
            chords = chords.ifEmpty { listOf(listOf(60)) },
            bpm = 156,
            beatsPerChord = 1,
            velocity = 84,
            trackName = "Harp $label",
        )
    }

    fun exportMusicXml(state: HarpPedalState, label: String): String {
        return MusicXmlWriter.encodeProgressionToMusicXml(
            chords = state.glissandoMidis.map { listOf(it) },
            title = "Concert Harp Glissando ($label)",
            bpm = 156,
            keyFifths = 0,
            preferFlats = true,
        )
    }

    val quizQuestions: List<HarpQuizQuestion> = listOf(
        HarpQuizQuestion(
            id = "harp_q1",
            prompt = "In standard orchestral double-action pedal harp diagram order (Left Foot | Right Foot), how are the 7 pedals arranged?",
            options = listOf(
                "Left Foot: D–C–B | Right Foot: E–F–G–A",
                "Left Foot: A–B–C | Right Foot: D–E–F–G",
                "Left Foot: C–D–E–F | Right Foot: G–A–B",
                "Right Foot controls all 7 pedals alone",
            ),
            correctIndex = 0,
            explanation = "From left to right across the harp column: D, C, B belong to the left foot; E, F, G, A belong to the right foot.",
        ),
        HarpQuizQuestion(
            id = "harp_q2",
            prompt = "How can a concert harpist sweep a luminous 7-string Dominant 9th glissando (C–D–E–G–B♭) without clashing on F or A?",
            options = listOf(
                "Set F♭ (= E) and A♯ (= B♭) so unwanted scale steps fold enharmonically into chord tones!",
                "Rip out the F and A strings before the concert",
                "Damp every alternate string continuously with a clarinet reed",
                "Skip every second string manually at 200 BPM",
            ),
            correctIndex = 0,
            explanation = "Enharmonic synonyms let all seven strings ring purely inside a 4- or 5-note chord without any stray wrong notes.",
        ),
        HarpQuizQuestion(
            id = "harp_q3",
            prompt = "In standard harp pedal diagrams, what does pushing a pedal into the **TOP** notch above the horizontal bar select?",
            options = listOf(
                "Flat (♭) — open unfretted string length",
                "Sharp (♯)",
                "Double Sharp (𝄪)",
                "Natural (♮)",
            ),
            correctIndex = 0,
            explanation = "Double-action harps sit naturally in C♭ Major when pedals are all up/flat; pressing down shortens strings to Natural (mid) and Sharp (bottom).",
        ),
        HarpQuizQuestion(
            id = "harp_q4",
            prompt = "Why must orchestrators avoid writing sudden simultaneous pedal moves such as E♮→E♭ AND F♯→F♮ on the exact same downbeat?",
            options = listOf(
                "Both E and F sit on the RIGHT foot—changing two right-foot pedals at the same instant is physically awkward/impossible without advance preparation",
                "E and F are locked mechanically together inside every harp",
                "Flattening E automatically detunes all B strings",
                "Concert harps forbid any flat accidentals on beats 1 or 3",
            ),
            correctIndex = 0,
            explanation = "Always check Left (D–C–B) vs Right (E–F–G–A) foot ownership—you can flip one Left + one Right pedal simultaneously, never two on one foot rapidly.",
        ),
        HarpQuizQuestion(
            id = "harp_q5",
            prompt = "With zero pedals engaged (all notches in top position), what exact major scale are all strings of a concert pedal harp tuned to?",
            options = listOf(
                "C♭ Major (all seven letters flattened: C♭–D♭–E♭–F♭–G♭–A♭–B♭)",
                "C Major white keys",
                "F♯ Major",
                "Harmonic Minor",
            ),
            correctIndex = 0,
            explanation = "Because orchestral harp strings are tuned open to C♭ major, flats vibrate more freely and loudly than heavy double-fretted sharps!",
        ),
        HarpQuizQuestion(
            id = "harp_q6",
            prompt = "Which enharmonic pedal spelling creates a pure Whole-Tone glissando (C–D–E–F♯–G♯–B♭/A♯)?",
            options = listOf(
                "D♮ C♮ B♭ | E♮ F♯ G♯ A♯ (using A♯=B♭ enharmonic double)",
                "D♭ C♭ B♮ | E♭ F♮ G♮ A♭",
                "All pedals set to Natural ♮",
                "All pedals set to Flat ♭",
            ),
            correctIndex = 0,
            explanation = "Stepping F♯, G♯, A♯(=B♭), C♮, D♮, E♮ fills every string across the 6-note whole-tone hexachord cleanly.",
        ),
    )
}
