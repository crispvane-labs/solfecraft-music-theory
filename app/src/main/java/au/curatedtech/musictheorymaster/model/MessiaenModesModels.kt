package au.curatedtech.musictheorymaster.model

import au.curatedtech.musictheorymaster.midi.MusicXmlWriter
import au.curatedtech.musictheorymaster.midi.StandardMidiWriter

enum class MessiaenModeType(
    val number: Int,
    val shortLabel: String,
    val title: String,
    val intervals: List<Int>,
    val repeatingCell: String,
    val expectedTranspositions: Int,
    val colorCharacter: String,
    val symmetricChordsFormula: List<Pair<String, List<Int>>>,
) {
    Mode1(
        number = 1,
        shortLabel = "Mode 1",
        title = "Mode 1 (Whole-Tone)",
        intervals = listOf(0, 2, 4, 6, 8, 10),
        repeatingCell = "W – W (2 semitones × 6)",
        expectedTranspositions = 2,
        colorCharacter = "Debussy & Impressionist dreamlike suspension; no leading tone or perfect fifth.",
        symmetricChordsFormula = listOf(
            "Aug Triad" to listOf(0, 4, 8),
            "Dom7♯5" to listOf(0, 4, 8, 10),
            "Whole-Tone Cluster" to listOf(0, 2, 4, 6),
        ),
    ),
    Mode2(
        number = 2,
        shortLabel = "Mode 2",
        title = "Mode 2 (Octatonic H–W)",
        intervals = listOf(0, 1, 3, 4, 6, 7, 9, 10),
        repeatingCell = "H – W (1–2 × 4)",
        expectedTranspositions = 3,
        colorCharacter = "Messiaen blue-violet sheen & Stravinsky/Rimsky diminished-7th symmetry.",
        symmetricChordsFormula = listOf(
            "Dim7 Stack" to listOf(0, 3, 6, 9),
            "13♭9 Dominant" to listOf(0, 4, 7, 10, 13, 21),
            "Major Triad Overlap" to listOf(0, 4, 7, 6, 10, 13),
        ),
    ),
    Mode3(
        number = 3,
        shortLabel = "Mode 3",
        title = "Mode 3 (9-Note W–H–H)",
        intervals = listOf(0, 2, 3, 4, 6, 7, 8, 10, 11),
        repeatingCell = "W – H – H (2–1–1 × 3)",
        expectedTranspositions = 4,
        colorCharacter = "Rich augmented-triad axis nesting three major/minor colors simultaneously.",
        symmetricChordsFormula = listOf(
            "Aug Axis" to listOf(0, 4, 8),
            "Chord on Dominant" to listOf(0, 2, 4, 7, 11),
            "Mode 3 Hexad" to listOf(0, 3, 4, 7, 8, 11),
        ),
    ),
    Mode4(
        number = 4,
        shortLabel = "Mode 4",
        title = "Mode 4 (Tritone Sym. I)",
        intervals = listOf(0, 1, 2, 5, 6, 7, 8, 11),
        repeatingCell = "H – H – m3 – H (× 2)",
        expectedTranspositions = 6,
        colorCharacter = "Crisp tritone-coupled chromatic clusters contrasting adjacent half-steps with 3rd leaps.",
        symmetricChordsFormula = listOf(
            "Tritone Shell" to listOf(0, 1, 6, 7),
            "Contracted Resonance" to listOf(0, 5, 6, 11),
            "Quartal Mirror" to listOf(0, 2, 7, 8),
        ),
    ),
    Mode5(
        number = 5,
        shortLabel = "Mode 5",
        title = "Mode 5 (Exotic Hexatonic)",
        intervals = listOf(0, 1, 5, 6, 7, 11),
        repeatingCell = "H – M3 – H (× 2)",
        expectedTranspositions = 6,
        colorCharacter = "Luminous Japanese-tinted tritone bell harmony balancing half-steps and open 4ths.",
        symmetricChordsFormula = listOf(
            "Petrushka Spine" to listOf(0, 1, 5, 6, 7, 11),
            "Suspended 4th Split" to listOf(0, 5, 6, 11),
            "Minor 9th Rim" to listOf(0, 1, 7, 11),
        ),
    ),
    Mode6(
        number = 6,
        shortLabel = "Mode 6",
        title = "Mode 6 (Whole + Half Pair)",
        intervals = listOf(0, 2, 4, 5, 6, 8, 10, 11),
        repeatingCell = "W – W – H – H (× 2)",
        expectedTranspositions = 6,
        colorCharacter = "Warm gold-white fusion weaving Mode 1 whole-tone steps into bright semitone cadences.",
        symmetricChordsFormula = listOf(
            "Lydian Dom Stack" to listOf(0, 4, 6, 10),
            "Tritone Dual 3rds" to listOf(0, 2, 4, 6, 8, 10),
            "Vibrant Maj7♯11" to listOf(0, 4, 6, 11),
        ),
    ),
    Mode7(
        number = 7,
        shortLabel = "Mode 7",
        title = "Mode 7 (10-Note Chromatic)",
        intervals = listOf(0, 1, 2, 3, 5, 6, 7, 8, 9, 11),
        repeatingCell = "H – H – H – W – H (× 2)",
        expectedTranspositions = 6,
        colorCharacter = "Near-total chromaticism sparing just two symmetry-axis notes to preserve tritone polarity.",
        symmetricChordsFormula = listOf(
            "Chromatic Resonance" to listOf(0, 1, 6, 7, 11),
            "Octave Axis Split" to listOf(0, 3, 6, 9, 11),
            "Thick Mode 7 Pad" to listOf(0, 2, 5, 8, 11),
        ),
    ),
}

data class MessiaenScaleInstance(
    val mode: MessiaenModeType,
    val normalizedTransposition: Int,
    val equivalenceLabel: String,
    val pitchClasses: Set<Int>,
    val ascendingMidis: List<Int>,
    val noteNames: List<String>,
    val chordVoicings: List<Pair<String, List<Int>>>,
)

data class MessiaenQuizQuestion(
    val id: String,
    val prompt: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String,
    val sampleMode: MessiaenModeType,
)

object MessiaenModesEngine {

    private val pitchNames = listOf("C", "D♭", "D", "E♭", "E", "F", "F♯", "G", "A♭", "A", "B♭", "B")

    fun distinctTranspositionCount(mode: MessiaenModeType): Int {
        val uniqueSets = mutableSetOf<Set<Int>>()
        for (shift in 0 until 12) {
            uniqueSets.add(mode.intervals.map { (it + shift) % 12 }.toSet())
        }
        return uniqueSets.size
    }

    fun noteLabel(midi: Int): String {
        val clean = midi.coerceIn(21, 108)
        val pc = ((clean % 12) + 12) % 12
        val oct = (clean / 12) - 1
        return "${pitchNames[pc]}$oct"
    }

    fun buildScale(
        mode: MessiaenModeType,
        transpositionIndex: Int = 0,
    ): MessiaenScaleInstance {
        val maxT = mode.expectedTranspositions.coerceIn(2, 6)
        val rawMod = ((transpositionIndex % 12) + 12) % 12
        val normT = rawMod % maxT
        val eqMatches = (0 until 12 step maxT).map { t -> "T${(normT + t) % 12}" }
        val eqLabel = eqMatches.joinToString(" ≡ ")

        val rootMidi = 60 + normT
        val ascending = mode.intervals.map { (rootMidi + it).coerceIn(48, 84) } +
            listOf((rootMidi + 12).coerceIn(48, 84))
        val pcs = mode.intervals.map { (normT + it) % 12 }.toSet()
        val chords = mode.symmetricChordsFormula.map { (name, offsets) ->
            name to offsets.map { (48 + normT + it).coerceIn(48, 84) }.distinct().sorted()
        }
        return MessiaenScaleInstance(
            mode = mode,
            normalizedTransposition = normT,
            equivalenceLabel = eqLabel,
            pitchClasses = pcs,
            ascendingMidis = ascending,
            noteNames = ascending.map { noteLabel(it) },
            chordVoicings = chords,
        )
    }

    fun scalePlaybackChords(instance: MessiaenScaleInstance): List<List<Int>> =
        instance.ascendingMidis.map { listOf(it) } + instance.chordVoicings.take(1).map { it.second }

    fun exportMidi(
        mode: MessiaenModeType,
        transpositionIndex: Int = 0,
    ): ByteArray {
        val inst = buildScale(mode, transpositionIndex)
        return StandardMidiWriter.encodeChordsToMidi(
            chords = scalePlaybackChords(inst),
            bpm = 96,
            beatsPerChord = 1,
            velocity = 86,
            trackName = "Messiaen ${mode.title} T${inst.normalizedTransposition}",
        )
    }

    fun exportMusicXml(
        mode: MessiaenModeType,
        transpositionIndex: Int = 0,
    ): String {
        val inst = buildScale(mode, transpositionIndex)
        return MusicXmlWriter.encodeProgressionToMusicXml(
            chords = scalePlaybackChords(inst),
            title = "Messiaen ${mode.title} (T${inst.normalizedTransposition})",
            bpm = 96,
            keyFifths = 0,
            preferFlats = true,
        )
    }

    val quizQuestions: List<MessiaenQuizQuestion> = listOf(
        MessiaenQuizQuestion(
            id = "m_q1",
            prompt = "How many distinct transpositions exist for Messiaen Mode 2 (Octatonic H–W) before pitches repeat exactly?",
            options = listOf("3 transpositions", "2 transpositions", "6 transpositions", "12 transpositions"),
            correctIndex = 0,
            explanation = "Mode 2 repeats every minor 3rd (3 semitones), so T3 equals T0 — leaving only T0, T1, and T2.",
            sampleMode = MessiaenModeType.Mode2,
        ),
        MessiaenQuizQuestion(
            id = "m_q2",
            prompt = "Which Messiaen Mode corresponds mathematically to the symmetrical 6-note Whole-Tone scale?",
            options = listOf("Mode 1", "Mode 3", "Mode 5", "Mode 7"),
            correctIndex = 0,
            explanation = "Mode 1 steps exclusively in whole tones [0,2,4,6,8,10], yielding just 2 unique transpositions.",
            sampleMode = MessiaenModeType.Mode1,
        ),
        MessiaenQuizQuestion(
            id = "m_q3",
            prompt = "Mode 3 divides the octave symmetrically at the Major 3rd (every 4 semitones). How many transpositions exist?",
            options = listOf("4 transpositions", "2 transpositions", "3 transpositions", "8 transpositions"),
            correctIndex = 0,
            explanation = "Since Mode 3 maps onto itself up a Major 3rd (+4 semitones), T0 ≡ T4 ≡ T8, leaving 4 unique forms.",
            sampleMode = MessiaenModeType.Mode3,
        ),
        MessiaenQuizQuestion(
            id = "m_q4",
            prompt = "What interval divides Modes 4, 5, 6, and 7 symmetrically so all four yield 6 unique transpositions?",
            options = listOf("Tritone (6 semitones)", "Major 2nd (2 semitones)", "Perfect 4th (5 semitones)", "Minor 6th (8 semitones)"),
            correctIndex = 0,
            explanation = "Modes 4–7 are built from two identical half-octave tritone cells, so T6 reproduces T0.",
            sampleMode = MessiaenModeType.Mode5,
        ),
        MessiaenQuizQuestion(
            id = "m_q5",
            prompt = "Why do Messiaen's modes resist traditional tonal cadence pull?",
            options = listOf(
                "Translational symmetry blurs a single tonic center",
                "They forbid playing more than two notes at once",
                "They only exist in Pythagorean 5-limit tuning",
                "They omit the pitch class C in all transpositions",
            ),
            correctIndex = 0,
            explanation = "Equal-division cells (2, 3, 4, or 6 semitones) allow multiple chords and axes to balance ambiguously.",
            sampleMode = MessiaenModeType.Mode6,
        ),
    )
}
