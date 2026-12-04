package au.curatedtech.musictheorymaster.model

enum class TensionColorType(
    val id: String,
    val shortLabel: String,
    val label: String,
    val tensionBadge: String,
    val fullIntervals: List<Int>,
    val shellIntervals: List<Int>,
    val topTensionInterval: Int,
    val earCueNote: String,
) {
    Maj9(
        id = "maj9",
        shortLabel = "maj9",
        label = "Major 9th (maj9)",
        tensionBadge = "Natural 7 + 9",
        fullIntervals = listOf(0, 4, 7, 11, 14),
        shellIntervals = listOf(0, 4, 11),
        topTensionInterval = 14,
        earCueNote = "Luminous major 7th beneath a sweet natural 9th (+14 st) singing on top.",
    ),
    Min9(
        id = "m9",
        shortLabel = "m9",
        label = "Minor 9th (m9)",
        tensionBadge = "♭3 + ♭7 + 9",
        fullIntervals = listOf(0, 3, 7, 10, 14),
        shellIntervals = listOf(0, 3, 10),
        topTensionInterval = 14,
        earCueNote = "Warm minor 7th core crowned by a tender Major 9th rub a step above ♭3.",
    ),
    DomSharp11(
        id = "7#11",
        shortLabel = "7♯11",
        label = "Lydian Dominant (7♯11)",
        tensionBadge = "Dom + 9 + ♯11",
        fullIntervals = listOf(0, 4, 10, 14, 18),
        shellIntervals = listOf(0, 4, 10),
        topTensionInterval = 18,
        earCueNote = "Floating bright tritone tension (♯11, +18 st) above a clean dominant 7th shell.",
    ),
    DomFlat9(
        id = "7b9",
        shortLabel = "7♭9",
        label = "Diminished Dominant (7♭9)",
        tensionBadge = "Dom + ♭9 Crunch",
        fullIntervals = listOf(0, 4, 10, 13),
        shellIntervals = listOf(0, 4, 10),
        topTensionInterval = 13,
        earCueNote = "Tense symmetrical diminished bite from the minor 9th (+13 st) pulling down to the 5th.",
    ),
    DomSharp9(
        id = "7#9",
        shortLabel = "7♯9",
        label = "Hendrix / Blues Dom (7♯9)",
        tensionBadge = "3 + ♭7 + ♯9",
        fullIntervals = listOf(0, 4, 10, 15),
        shellIntervals = listOf(0, 4, 10),
        topTensionInterval = 15,
        earCueNote = "Split Major-3rd / minor-3rd-up-an-octave (+15 st) gritty blues crunch on top.",
    ),
    Dom13(
        id = "13",
        shortLabel = "13",
        label = "Dominant 13th (13)",
        tensionBadge = "Dom + 9 + 13",
        fullIntervals = listOf(0, 4, 10, 14, 21),
        shellIntervals = listOf(0, 4, 10),
        topTensionInterval = 21,
        earCueNote = "Open, warm big-band dominant stacking the Major 6th / 13th (+21 st) clear on top.",
    ),
    Min11(
        id = "m11",
        shortLabel = "m11",
        label = "Minor 11th (m11)",
        tensionBadge = "♭3 + ♭7 + 11",
        fullIntervals = listOf(0, 3, 10, 14, 17),
        shellIntervals = listOf(0, 3, 10),
        topTensionInterval = 17,
        earCueNote = "Modal quartal minor shimmer centered around the pure Perfect 11th (+17 st).",
    ),
    DomAlt(
        id = "7alt",
        shortLabel = "7alt",
        label = "Altered 7alt (♯9 / ♭13)",
        tensionBadge = "Dom + ♯9 + ♭13",
        fullIntervals = listOf(0, 4, 10, 15, 20),
        shellIntervals = listOf(0, 4, 10),
        topTensionInterval = 20,
        earCueNote = "Dense melodic-minor tension pairing crunchy ♯9 alongside longing ♭13 (+20 st).",
    ),
}

data class TensionEarChallenge(
    val roundIndex: Int,
    val rootMidi: Int,
    val rootLabel: String,
    val target: TensionColorType,
    val fullChordMidis: List<Int>,
    val shellThenTensionSequence: List<List<Int>>,
    val choices: List<TensionColorType>,
)

data class TensionEarQuizQuestion(
    val id: String,
    val prompt: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String,
)

object TensionColorEarEngine {

    const val MIN_CHORD_MIDI = 45
    const val MAX_CHORD_MIDI = 86

    private val rootNames = listOf("C", "D♭", "D", "E♭", "E", "F", "F♯", "G", "A♭", "A", "B♭", "B")
    private val rootPoolMidi = listOf(48, 50, 52, 53, 55, 57, 49, 51) // C3..A3 range so +21 st stays <= 78

    fun noteLabel(midi: Int): String {
        val clean = midi.coerceIn(21, 108)
        val pc = ((clean % 12) + 12) % 12
        val oct = (clean / 12) - 1
        return "${rootNames[pc]}$oct"
    }

    fun buildChallenge(roundIndex: Int): TensionEarChallenge {
        val safeRound = roundIndex.coerceAtLeast(0)
        val entries = TensionColorType.entries
        val target = entries[safeRound % entries.size]
        val rootMidi = rootPoolMidi[(safeRound * 3 + 1) % rootPoolMidi.size]
        val rootLabel = noteLabel(rootMidi)

        val fullChord = target.fullIntervals
            .map { (rootMidi + it).coerceIn(MIN_CHORD_MIDI, MAX_CHORD_MIDI) }
            .distinct()
            .sorted()
        val shell = target.shellIntervals
            .map { (rootMidi + it).coerceIn(MIN_CHORD_MIDI, MAX_CHORD_MIDI) }
            .distinct()
            .sorted()
        val topTension = (rootMidi + target.topTensionInterval).coerceIn(MIN_CHORD_MIDI, MAX_CHORD_MIDI)

        val shellThenTension = listOf(
            shell,
            listOf(topTension),
            fullChord,
        )

        val distractors = entries.filter { it != target }
        val chosen = mutableListOf(target)
        var cursor = (safeRound * 5 + 2) % distractors.size
        while (chosen.size < 4) {
            val cand = distractors[cursor % distractors.size]
            if (cand !in chosen) chosen.add(cand)
            cursor += 2
        }
        val orderedChoices = chosen.sortedBy { (it.ordinal + safeRound) % entries.size }

        return TensionEarChallenge(
            roundIndex = safeRound,
            rootMidi = rootMidi,
            rootLabel = rootLabel,
            target = target,
            fullChordMidis = fullChord,
            shellThenTensionSequence = shellThenTension,
            choices = orderedChoices,
        )
    }

    val quizQuestions: List<TensionEarQuizQuestion> = listOf(
        TensionEarQuizQuestion(
            id = "tension_q1",
            prompt = "When isolating top extensions above a C–E–B♭ dominant 7th shell, which interval separates a bright 7♯11 chord from a warm 13 chord?",
            options = listOf(
                "7♯11 gleams on F♯ (+18 st tritone tension), whereas 13 sings warmly on A (+21 st major 6th)",
                "7♯11 replaces the Major 3rd with a minor 3rd",
                "13 omits the dominant ♭7 entirely",
                "Both contain identical pitches above the root",
            ),
            correctIndex = 0,
            explanation = "Above C7 shell, F♯ (♯11) creates buoyant Lydian shimmer while A (13) produces rounded standard cadence warmth.",
        ),
        TensionEarQuizQuestion(
            id = "tension_q2",
            prompt = "How can your ear instantly tell 7♭9 apart from 7♯9 above the same dominant 3rd/♭7 shell?",
            options = listOf(
                "7♭9 sits a semitone above root (oct+m2), forming a tight symmetrical dim7 pull; 7♯9 sits 3 semitones up (+15 st), creating a gritty major/minor blue-note clash",
                "7♭9 lacks a 3rd whereas 7♯9 lacks a root",
                "7♯9 can resolve only upward to minor tonic",
                "7♭9 adds a Major 7th instead of ♭7",
            ),
            correctIndex = 0,
            explanation = "Over C7, D♭ cries sharply down to C/B while D♯ rubs against E for unmistakable split-third blues color.",
        ),
        TensionEarQuizQuestion(
            id = "tension_q3",
            prompt = "Which scale family supplies the upper extensions (♯9 and ♭13) of a full Altered Dominant (7alt) chord?",
            options = listOf(
                "7th mode of Ascending Melodic Minor (Altered / Super-Locrian scale)",
                "Major Pentatonic scale",
                "Harmonic Minor mode V only (missing ♯9)",
                "Ionian Diatonic scale",
            ),
            correctIndex = 0,
            explanation = "Playing G Melodic Minor over G♭/F♯ alt produces root, ♭9, ♯9, M3, ♯11/♭5, ♭13, ♭7 simultaneously.",
        ),
        TensionEarQuizQuestion(
            id = "tension_q4",
            prompt = "Why does a Minor 11th (m11) chord sound much more open and modal than a dense Dominant 7alt?",
            options = listOf(
                "It blends minor 3rd + ♭7 with a pure Perfect 11th (stacked fourths) without tritone friction or chromatic ♭9/♯9 alterations",
                "It eliminates every interval larger than a minor 2nd",
                "It tunes all voices to quarter tones",
                "It doubles solely the diminished fifth",
            ),
            correctIndex = 0,
            explanation = "McCoy Tyner / Bill Evans m11 voicings emphasize stable fourths/fifths rather than tritone altered tension.",
        ),
        TensionEarQuizQuestion(
            id = "tension_q5",
            prompt = "What separates Major 9th (maj9) from Minor 9th (m9) on first harmonic impression?",
            options = listOf(
                "maj9 pairs bright Major 3rd + Major 7th under natural 9th, while m9 pairs warm minor 3rd + ♭7th under natural 9th",
                "m9 lowers its 9th by a semitone automatically",
                "maj9 leaves out its 7th completely",
                "m9 contains a tritone between 3rd and 5th",
            ),
            correctIndex = 0,
            explanation = "Both share the luminous natural 9th on top, so hearing whether the core shell has a bright M7 (maj9) or dark m7 (m9) solves it fast.",
        ),
        TensionEarQuizQuestion(
            id = "tension_q6",
            prompt = "When training your ear on upper tensions, why is playing 'Guide-Tone Shell → Isolated Tension Note → Full Chord' effective?",
            options = listOf(
                "It anchors your harmonic ear on the 3rd/7th tritone shell first so the upper color degree stands out clearly in context",
                "It removes all fundamental bass frequencies permanently",
                "It forces equal temperament into Pythagorean tuning",
                "It hides the 7th degree during playback",
            ),
            correctIndex = 0,
            explanation = "Hearing the shell and then isolating the top extension trains pitch-class color recognition relative to harmonic function.",
        ),
    )
}
