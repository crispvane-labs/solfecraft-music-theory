package au.curatedtech.musictheorymaster.model

enum class SecondaryTonicizationType(
    val id: String,
    val romanLabel: String,
    val shortLabel: String,
    val chromaticCueTag: String,
    val appliedRootOffset: Int,
    val appliedIntervals: List<Int>,
    val targetRootOffset: Int,
    val targetTriadIntervals: List<Int>,
    val targetQualityLabel: String,
    val explanation: String,
) {
    V7ofII(
        id = "sec_v7_ii",
        romanLabel = "V7 / ii",
        shortLabel = "V7/ii",
        chromaticCueTag = "♯^1 pulling up to ii",
        appliedRootOffset = 9, // A7 in C
        appliedIntervals = listOf(0, 4, 7, 10),
        targetRootOffset = 2, // Dm
        targetTriadIntervals = listOf(0, 3, 7, 12),
        targetQualityLabel = "Supertonic minor (ii)",
        explanation = "Raises tonic ^1 up by semitone (C♯ in C Major) as a bright secondary dominant driving down a fifth to minor ii (Dm).",
    ),
    V7ofIII(
        id = "sec_v7_iii",
        romanLabel = "V7 / iii",
        shortLabel = "V7/iii",
        chromaticCueTag = "♯^2 pulling up to iii",
        appliedRootOffset = 11, // B7 in C
        appliedIntervals = listOf(0, 4, 7, 10),
        targetRootOffset = 4, // Em
        targetTriadIntervals = listOf(0, 3, 7, 12),
        targetQualityLabel = "Mediant minor (iii)",
        explanation = "Stacks two chromatic sharps (D♯ & F♯ in C Major) to tonicize minor iii (Em) dramatically.",
    ),
    V7ofIV(
        id = "sec_v7_iv",
        romanLabel = "V7 / IV",
        shortLabel = "V7/IV",
        chromaticCueTag = "♭^7 pulling down to IV",
        appliedRootOffset = 0, // C7 in C
        appliedIntervals = listOf(0, 4, 7, 10),
        targetRootOffset = 5, // F
        targetTriadIntervals = listOf(0, 4, 7, 12),
        targetQualityLabel = "Subdominant Major (IV)",
        explanation = "Keeps the tonic root C while lowering ^7 → ♭^7 (B→B♭ in C), relaxing warmly down a 5th into Major IV (F).",
    ),
    V7ofV(
        id = "sec_v7_v",
        romanLabel = "V7 / V",
        shortLabel = "V7/V",
        chromaticCueTag = "♯^4 pulling up to V",
        appliedRootOffset = 2, // D7 in C
        appliedIntervals = listOf(0, 4, 7, 10),
        targetRootOffset = 7, // G
        targetTriadIntervals = listOf(0, 4, 7, 12),
        targetQualityLabel = "Dominant Major (V)",
        explanation = "Classical symphony centerpiece: converts ii (Dm) into Major dominant D7 with bright ♯^4 (F♯) resolving proudly to V (G).",
    ),
    V7ofVI(
        id = "sec_v7_vi",
        romanLabel = "V7 / vi",
        shortLabel = "V7/vi",
        chromaticCueTag = "♯^5 pulling up to vi",
        appliedRootOffset = 4, // E7 in C
        appliedIntervals = listOf(0, 4, 7, 10),
        targetRootOffset = 9, // Am
        targetTriadIntervals = listOf(0, 3, 7, 12),
        targetQualityLabel = "Relative Minor (vi)",
        explanation = "Raises ^5 (G→G♯ in C Major) directly upward to ^6 (A), creating an unmistakable soulful turn into vi (Am).",
    ),
    ViiDim7ofV(
        id = "sec_vii_dim_v",
        romanLabel = "vii°7 / V",
        shortLabel = "vii°7/V",
        chromaticCueTag = "♯^4 + ♭^3 tense dim7",
        appliedRootOffset = 6, // F#dim7 in C
        appliedIntervals = listOf(0, 3, 6, 9),
        targetRootOffset = 7, // G
        targetTriadIntervals = listOf(0, 4, 7, 12),
        targetQualityLabel = "Dominant Major (V)",
        explanation = "Leading-tone diminished 7th rooted a half-step below V (F♯°7 in C) squeezing both inward and upward tightly into V (G).",
    ),
}

data class SecondaryDomChallenge(
    val roundIndex: Int,
    val keyLabel: String,
    val rootPc: Int,
    val target: SecondaryTonicizationType,
    val fullProgressionMidis: List<List<Int>>,
    val targetResolutionCueMidis: List<List<Int>>,
    val allChoices: List<SecondaryTonicizationType>,
)

data class SecondaryDomQuizQuestion(
    val id: String,
    val prompt: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String,
)

object SecondaryDomEarEngine {

    const val MIN_MIDI = 45
    const val MAX_MIDI = 84

    private val keyPool = listOf(
        "C Major" to 0,
        "F Major" to 5,
        "G Major" to 7,
        "B♭ Major" to 10,
        "D Major" to 2,
        "E♭ Major" to 3,
    )

    fun buildChallenge(roundIndex: Int): SecondaryDomChallenge {
        val safeRound = roundIndex.coerceAtLeast(0)
        val entries = SecondaryTonicizationType.entries
        val target = entries[safeRound % entries.size]
        val (kLabel, rootPc) = keyPool[(safeRound * 5 + 1) % keyPool.size]
        val tonicBase = (48 + rootPc).let { if (it > 55) it - 12 else it }.coerceIn(48, 60)

        fun buildChord(rootOffset: Int, intervals: List<Int>): List<Int> {
            val chordBass = (tonicBase + rootOffset).let {
                when {
                    it < MIN_MIDI -> it + 12
                    it > 63 -> it - 12
                    else -> it
                }
            }.coerceIn(MIN_MIDI, MAX_MIDI)
            val upper = intervals.drop(1).map { off ->
                (chordBass + 12 + off - if (off >= 12) 12 else 0).coerceIn(55, MAX_MIDI)
            }
            return (listOf(chordBass) + upper).distinct().sorted()
        }

        val tonicChord = buildChord(0, listOf(0, 4, 7, 12))
        val appliedChord = buildChord(target.appliedRootOffset, target.appliedIntervals)
        val resolvedTarget = buildChord(target.targetRootOffset, target.targetTriadIntervals)
        val fullProg = listOf(tonicChord, appliedChord, resolvedTarget, tonicChord)
        val cueProg = listOf(appliedChord, resolvedTarget)

        return SecondaryDomChallenge(
            roundIndex = safeRound,
            keyLabel = kLabel,
            rootPc = rootPc,
            target = target,
            fullProgressionMidis = fullProg,
            targetResolutionCueMidis = cueProg,
            allChoices = entries.toList(),
        )
    }

    val quizQuestions: List<SecondaryDomQuizQuestion> = listOf(
        SecondaryDomQuizQuestion(
            id = "sec_q1",
            prompt = "When listening to a progression in C Major, which single chromatic alteration defines an approaching **V7/V** (D7 resolving to G)?",
            options = listOf(
                "Raising ^4 (F → F♯) to act as a bright temporary leading tone pulling up to V (G)",
                "Lowering ^7 (B → B♭)",
                "Raising ^5 (G → G♯)",
                "Raising ^1 (C → C♯)",
            ),
            correctIndex = 0,
            explanation = "Every applied dominant introduces the leading tone of its target chord; for V in C Major, that is ♯^4 (F♯ → G).",
        ),
        SecondaryDomQuizQuestion(
            id = "sec_q2",
            prompt = "In C Major, turning the tonic chord into **C7 (V7/IV)** immediately introduces which chromatic tendency tone?",
            options = listOf(
                "♭^7 (B♭) craving stepwise downward resolution onto Major ^3 (A) of the IV chord (F Major)",
                "♯^1 (C♯) rising into D",
                "♯^5 (G♯) pulling onto A",
                "D♯ pulling onto E",
            ),
            correctIndex = 0,
            explanation = "Adding ♭7 (B♭) onto I turns restful C Major into urgent V7/IV driving smoothly down a fifth to F.",
        ),
        SecondaryDomQuizQuestion(
            id = "sec_q3",
            prompt = "Hearing I → [Mystery Major Triad w/ ♯^5] → vi (e.g. C → E7 → Am) identifies which applied dominant?",
            options = listOf(
                "V7 / vi (E7 tonicizing the relative minor vi)",
                "V7 / IV",
                "V7 / V",
                "vii°7 / ii",
            ),
            correctIndex = 0,
            explanation = "♯^5 (G♯ in C Major) acts as the expressive leading tone directly upward to ^6 (A minor).",
        ),
        SecondaryDomQuizQuestion(
            id = "sec_q4",
            prompt = "How does **vii°7 / V** differ in color and bass line from **V7 / V** resolving to G in C Major?",
            options = listOf(
                "vii°7/V (F♯–A–C–E♭) puts ♯^4 (F♯) right in the bass climbing by half-step into G, with tense symmetrical diminished crunch",
                "vii°7/V lacks the raised ^4 pitch entirely",
                "V7/V modulates permanently to F♯ minor",
                "Both contain strictly identical roots",
            ),
            correctIndex = 0,
            explanation = "A rootless/diminished V/V places ♯^4 right below G in the bass and narrows inner intervals symmetrically.",
        ),
        SecondaryDomQuizQuestion(
            id = "sec_q5",
            prompt = "What separates permanent **Modulation** from brief **Tonicization** via V7/ii or V7/vi?",
            options = listOf(
                "Tonicization temporarily treats a non-tonic chord as a brief local center (1–2 chords) before snapping back to the home key without a new cadential confirmation",
                "Tonicization always shifts key signatures on the score page forever",
                "Modulation never uses dominant chords",
                "Tonicization forbids all accidentals completely",
            ),
            correctIndex = 0,
            explanation = "Secondary dominants provide momentary tonal focus onto diatonic scale degrees while keeping the original tonic intact.",
        ),
        SecondaryDomQuizQuestion(
            id = "sec_q6",
            prompt = "Why can **V7/vii°** NOT normally serve as a stable applied dominant target in tonal harmony?",
            options = listOf(
                "Because vii° is a diminished triad lacking a stable major or minor consonant root for cadential tonicization",
                "Because vii° contains a Major 3rd",
                "Because violins cannot bow leading tones",
                "Because V7/vii° uses only whole-tone scales",
            ),
            correctIndex = 0,
            explanation = "Only stable consonant triads (Major or minor: ii, iii, IV, V, vi) can be temporarily tonicized by applied V7 or vii°7 chords.",
        ),
    )
}
