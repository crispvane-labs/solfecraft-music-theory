package au.curatedtech.musictheorymaster.model

import au.curatedtech.musictheorymaster.midi.StandardMidiWriter

enum class SymmetricScaleType(
    val id: String,
    val label: String,
    val shortLabel: String,
    val intervalFormula: String,
    val pitchClassOffsets: List<Int>,
    val voicingOffsets: List<Int>,
    val harmonicUse: String,
    val colorSummary: String,
) {
    WholeTone(
        id = "sym_wholetone",
        label = "Whole-Tone Scale",
        shortLabel = "Whole-Tone",
        intervalFormula = "2–2–2–2–2–2",
        pitchClassOffsets = listOf(0, 2, 4, 6, 8, 10),
        voicingOffsets = listOf(0, 4, 8, 10, 14),
        harmonicUse = "V7♯5 / 9♯11 Dominants",
        colorSummary = "6 equal whole steps with zero leading-tone half steps and only 2 distinct transpositions.",
    ),
    HalfWholeDiminished(
        id = "sym_hw_dim",
        label = "Half-Whole Diminished",
        shortLabel = "H-W Dim",
        intervalFormula = "1–2–1–2–1–2–1–2",
        pitchClassOffsets = listOf(0, 1, 3, 4, 6, 7, 9, 10),
        voicingOffsets = listOf(0, 4, 10, 13, 19),
        harmonicUse = "V7♭9 / 13♭9♯11 Dominants",
        colorSummary = "Octatonic dominant scale fusing natural P5 & M13 with altered ♭9, ♯9, and ♯11 tensions.",
    ),
    WholeHalfDiminished(
        id = "sym_wh_dim",
        label = "Whole-Half Diminished",
        shortLabel = "W-H Dim",
        intervalFormula = "2–1–2–1–2–1–2–1",
        pitchClassOffsets = listOf(0, 2, 3, 5, 6, 8, 9, 11),
        voicingOffsets = listOf(0, 3, 6, 9, 14),
        harmonicUse = "dim7 Passing & Tonic Dim",
        colorSummary = "True diminished-7th octatonic symmetry providing chord-scale tensions M9, 11, and M7 above dim7.",
    ),
    AugmentedSym(
        id = "sym_augmented",
        label = "Symmetrical Augmented",
        shortLabel = "Augmented",
        intervalFormula = "3–1–3–1–3–1",
        pitchClassOffsets = listOf(0, 3, 4, 7, 8, 11),
        voicingOffsets = listOf(0, 4, 8, 11, 15),
        harmonicUse = "Imaj7♯5 / Giant Steps Pairs",
        colorSummary = "Hexatonic major-third mirror stacking two augmented triads a semitone apart (4 transpositions).",
    ),
    AlteredDominant(
        id = "sym_altered",
        label = "Altered (Super-Locrian)",
        shortLabel = "Altered 7",
        intervalFormula = "1–2–1–2–2–2–2",
        pitchClassOffsets = listOf(0, 1, 3, 4, 6, 8, 10),
        voicingOffsets = listOf(0, 4, 10, 15, 20),
        harmonicUse = "V7alt (♭9, ♯9, ♯11, ♭13)",
        colorSummary = "7th mode of melodic minor saturating every non-guide tone with chromatic alteration resolving to I.",
    ),
    LydianDominant(
        id = "sym_lydian_dom",
        label = "Lydian Dominant",
        shortLabel = "Lydian b7",
        intervalFormula = "2–2–2–1–2–1–2",
        pitchClassOffsets = listOf(0, 2, 4, 6, 7, 9, 10),
        voicingOffsets = listOf(0, 4, 10, 14, 18),
        harmonicUse = "♭II7 SubV & IV7 Non-Resolving",
        colorSummary = "Acoustic overtone scale balancing a radiant ♯11 with dominant ♭7 stability (4th melodic minor mode).",
    ),
}

data class SymmetricEarChallenge(
    val round: Int,
    val rootPc: Int,
    val rootLabel: String,
    val targetScale: SymmetricScaleType,
    val scaleMidis: List<Int>,
    val voicingMidis: List<Int>,
    val noteLabels: List<String>,
)

data class SymmetricEarQuizQuestion(
    val prompt: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String,
)

/**
 * Pure-Kotlin Symmetric & Altered jazz/post-tonal scale generator, symmetry calculator,
 * and blind ear-training challenge engine (`MIDI 48..84`, max 16 events).
 */
object SymmetricScaleEarEngine {

    const val MIN_MIDI = 48
    const val MAX_MIDI = 84
    const val MAX_NOTES = 16

    private val sharpNames = listOf("C", "C♯", "D", "E♭", "E", "F", "F♯", "G", "A♭", "A", "B♭", "B")
    private val flatNames = listOf("C", "D♭", "D", "E♭", "E", "F", "G♭", "G", "A♭", "A", "B♭", "B")

    val rootChoices: List<Pair<String, Int>> = listOf(
        "C" to 0,
        "D♭" to 1,
        "D" to 2,
        "E♭" to 3,
        "F" to 5,
        "G" to 7,
        "A♭" to 8,
        "B♭" to 10,
    )

    fun normalizePc(raw: Int): Int = ((raw % 12) + 12) % 12

    fun noteLabel(midi: Int, preferFlats: Boolean = false): String {
        val safe = midi.coerceIn(0, 127)
        val oct = (safe / 12) - 1
        val names = if (preferFlats) flatNames else sharpNames
        return "${names[safe % 12]}$oct"
    }

    fun pitchClassSet(rootPc: Int, type: SymmetricScaleType): Set<Int> {
        val cleanRoot = normalizePc(rootPc)
        return type.pitchClassOffsets.map { normalizePc(cleanRoot + it) }.toSet()
    }

    fun distinctTranspositions(type: SymmetricScaleType): Int =
        (0 until 12).map { shift ->
            type.pitchClassOffsets.map { normalizePc(it + shift) }.toSet()
        }.distinct().size

    fun buildScaleMidis(rootPc: Int, type: SymmetricScaleType): List<Int> {
        val base = 60 + normalizePc(rootPc)
        val raw = type.pitchClassOffsets.map { base + it } + listOf(base + 12)
        return raw.map { m ->
            var v = m
            while (v > MAX_MIDI) v -= 12
            while (v < MIN_MIDI) v += 12
            v.coerceIn(MIN_MIDI, MAX_MIDI)
        }.take(MAX_NOTES)
    }

    fun buildVoicingMidis(rootPc: Int, type: SymmetricScaleType): List<Int> {
        val base = 48 + normalizePc(rootPc)
        return type.voicingOffsets.map { offset ->
            (base + offset).coerceIn(MIN_MIDI, MAX_MIDI)
        }.distinct().sorted()
    }

    fun buildChallenge(round: Int): SymmetricEarChallenge {
        val types = SymmetricScaleType.entries
        val safeRound = round.coerceAtLeast(0)
        val target = types[(safeRound * 5 + 1) % types.size]
        val (rootLabel, rootPc) = rootChoices[(safeRound * 3 + 2) % rootChoices.size]
        val preferFlats = rootPc in setOf(1, 3, 5, 8, 10)
        val scaleMidis = buildScaleMidis(rootPc, target)
        val voicingMidis = buildVoicingMidis(rootPc, target)
        return SymmetricEarChallenge(
            round = safeRound,
            rootPc = rootPc,
            rootLabel = rootLabel,
            targetScale = target,
            scaleMidis = scaleMidis,
            voicingMidis = voicingMidis,
            noteLabels = scaleMidis.dropLast(1).map { noteLabel(it, preferFlats) },
        )
    }

    fun exportMidi(rootPc: Int, type: SymmetricScaleType): ByteArray {
        val chords = buildScaleMidis(rootPc, type).map { listOf(it) } + listOf(buildVoicingMidis(rootPc, type))
        return StandardMidiWriter.encodeChordsToMidi(
            chords = chords.take(MAX_NOTES),
            bpm = 108,
            beatsPerChord = 1,
            trackName = "Symmetric ${type.shortLabel}",
        )
    }

    val quizQuestions: List<SymmetricEarQuizQuestion> = listOf(
        SymmetricEarQuizQuestion(
            prompt = "How can your ear tell Half-Whole Diminished apart from Whole-Half Diminished immediately from the root?",
            options = listOf(
                "Half-Whole opens with a 1-semitone half step (R → ♭9) and outlines a Dominant 7 chord (M3, P5, ♭7), whereas Whole-Half opens with a whole step over dim7",
                "Whole-Half has only five notes per octave",
                "Half-Whole contains zero semitones at all",
                "They share identical pitches from every root",
            ),
            correctIndex = 0,
            explanation = "Half-Whole contains both M3 and ♭7 plus ♭9/♯9/♯11 tensions, functioning unmistakably on Dominant 7 chords, while Whole-Half outlines m3/♭5/dim7 stability.",
        ),
        SymmetricEarQuizQuestion(
            prompt = "Which symmetrical scale produces only TWO distinct pitch collections under all 12 chromatic transpositions?",
            options = listOf(
                "Whole-Tone scale (Messiaen Mode 1: whole steps only)",
                "Altered Super-Locrian scale",
                "Lydian Dominant scale",
                "Half-Whole Diminished octatonic scale",
            ),
            correctIndex = 0,
            explanation = "Because every step is 2 semitones, shifting a Whole-Tone scale up a whole step yields the exact same 6 pitch classes—leaving only WT0 (even) and WT1 (odd).",
        ),
        SymmetricEarQuizQuestion(
            prompt = "Compare Whole-Tone vs Altered (Super-Locrian) over a C7 chord: which intervals stay identical and which differ?",
            options = listOf(
                "Both share Root, M3 (E), ♯11/♭5 (F♯), ♯5/♭13 (G♯/A♭), and ♭7 (B♭); Altered splits the lower step into ♭9 (D♭) and ♯9 (D♯) instead of natural 9 (D)",
                "Whole-Tone contains a natural Perfect 5th and Major 7th",
                "Altered omits the chord 3rd and ♭7 completely",
                "Altered has only 5 pitches total",
            ),
            correctIndex = 0,
            explanation = "Altered matches Whole-Tone on the upper four pitches (E–F♯–A♭–B♭) while splitting the bottom whole step into tense half-whole alterations (♭9, ♯9)!",
        ),
        SymmetricEarQuizQuestion(
            prompt = "How many distinct transpositions does the Symmetrical Augmented scale (3–1–3–1–3–1) possess?",
            options = listOf(
                "4 distinct collections (its 3+1 semitone cell repeats every Major 3rd, so 12 ÷ 3 = 4 unique sets)",
                "2 distinct collections",
                "6 distinct collections",
                "12 unique asymmetrical collections",
            ),
            correctIndex = 0,
            explanation = "Any 3+1 semitone hexatonic cell repeats after +4 semitones (Major 3rd), giving exactly 12 / 3 = 4 distinct Augmented collections.",
        ),
        SymmetricEarQuizQuestion(
            prompt = "Which chord symbol naturally invites the Lydian Dominant scale (4th mode of melodic minor: 1–2–3–♯4–5–6–♭7)?",
            options = listOf(
                "D♭7♯11 acting as a tritone sub (♭II7♯11) or tonic IV7 non-resolving dominant",
                "Gø7 half-diminished in minor ii–V",
                "Cdim7 passing diminished",
                "Fmaj7♯5 tonic augmented",
            ),
            correctIndex = 0,
            explanation = "Tritone substitutes (♭II7) use Lydian Dominant so their ♯11 matches the V7 chord's root/tonic tensions smoothly!",
        ),
        SymmetricEarQuizQuestion(
            prompt = "Why do Octatonic (Diminished) scales have exactly 3 distinct transpositions across 12 semitones?",
            options = listOf(
                "Their 1+2 semitone cell spans 3 semitones (a minor 3rd), so shifting by +3 semitones preserves the identical 8-note set (12 ÷ 4 symmetry = 3)",
                "They contain only 3 notes total",
                "Each transposition removes 4 notes",
                "Because equal temperament restricts diminished chords to 3 keys",
            ),
            correctIndex = 0,
            explanation = "Every minor-3rd translation (3, 6, 9 semitones) maps an octatonic scale strictly onto itself, creating only 3 unique octatonic pools.",
        ),
    )
}
