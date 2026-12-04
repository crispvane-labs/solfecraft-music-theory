package au.curatedtech.musictheorymaster.model

import au.curatedtech.musictheorymaster.midi.MusicXmlWriter
import au.curatedtech.musictheorymaster.midi.StandardMidiWriter
import kotlin.math.abs

enum class DoubleCounterpointAxis(
    val id: String,
    val shortLabel: String,
    val label: String,
    val inversionSemitones: Int,
    val diatonicSum: Int,
    val dangerRule: String,
) {
    Octave8ve(
        id = "8ve",
        shortLabel = "At 8ve",
        label = "Invertible at the Octave (8ve)",
        inversionSemitones = 12,
        diatonicSum = 9,
        dangerRule = "5ths invert into dissonant 4ths (5 ↔ 4); favor 3rds and 6ths.",
    ),
    Tenth10th(
        id = "10th",
        shortLabel = "At 10th",
        label = "Invertible at the Tenth (10th)",
        inversionSemitones = 16,
        diatonicSum = 11,
        dangerRule = "Parallel 3rds & 6ths invert into forbidden parallel 8ves & 5ths (3 ↔ 8, 6 ↔ 5).",
    ),
    Twelfth12th(
        id = "12th",
        shortLabel = "At 12th",
        label = "Invertible at the Twelfth (12th)",
        inversionSemitones = 19,
        diatonicSum = 13,
        dangerRule = "Consonant 6ths invert into dissonant 7ths (6 ↔ 7), while 5ths safely become 8ves.",
    ),
}

enum class DoubleCounterpointPreset(
    val id: String,
    val shortLabel: String,
    val label: String,
    val upperMidis: List<Int>,
    val lowerMidis: List<Int>,
    val note: String,
) {
    BachInvention8veClean(
        id = "bach_clean_8ve",
        shortLabel = "3rds & 6ths",
        label = "3rds & 6ths Contrary Invention",
        upperMidis = listOf(64, 65, 67, 69, 67, 64, 62, 60),
        lowerMidis = listOf(60, 57, 59, 60, 59, 60, 59, 60),
        note = "Balanced 3rds, 6ths, and a contrary cadence avoid exposed 5ths -> cleanly invertible at 8ve.",
    ),
    FifthToFourthTrap8ve(
        id = "fifth_trap_8ve",
        shortLabel = "5th→4th Trap",
        label = "Exposed P5 Inversion Study",
        upperMidis = listOf(67, 69, 67, 65, 67, 64, 62, 60),
        lowerMidis = listOf(60, 62, 60, 58, 55, 55, 55, 52),
        note = "Repeated Perfect 5ths become dissonant 4ths when inverted at the 8ve, yet turn into P8/M10 at the 12th.",
    ),
    ParallelThirdsTenthTrap(
        id = "thirds_10th_trap",
        shortLabel = "10th Parallel",
        label = "Chain of Parallel 3rds (10th Trap)",
        upperMidis = listOf(64, 65, 67, 69, 67, 65, 64, 62),
        lowerMidis = listOf(60, 62, 64, 65, 64, 62, 60, 59),
        note = "Parallel 3rds are sweet at the 8ve (becoming 6ths) yet explode into consecutive 8ves at the 10th.",
    ),
    SixthToSeventhTwelfthTrap(
        id = "sixth_12th_trap",
        shortLabel = "6th→7th Trap",
        label = "Lyrical 6ths vs 12th Inversion",
        upperMidis = listOf(69, 71, 72, 69, 67, 65, 64, 60),
        lowerMidis = listOf(60, 62, 64, 60, 60, 57, 55, 52),
        note = "Sustained 6ths stay consonant at 8ve yet become unprepared dissonant 7ths when flipped at the 12th.",
    ),
}

data class CounterpointIntervalStep(
    val beatIndex: Int,
    val origUpperMidi: Int,
    val origLowerMidi: Int,
    val invUpperMidi: Int,
    val invLowerMidi: Int,
    val origIntervalLabel: String,
    val invIntervalLabel: String,
    val flagsDissonanceOrParallel: Boolean,
    val warningNote: String?,
)

data class DoubleCounterpointReport(
    val preset: DoubleCounterpointPreset,
    val axis: DoubleCounterpointAxis,
    val steps: List<CounterpointIntervalStep>,
    val warningCount: Int,
    val verdictSummary: String,
)

data class DoubleCounterpointQuizQuestion(
    val id: String,
    val prompt: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String,
)

object DoubleCounterpointEngine {

    private val DISSONANT_PC = setOf(1, 2, 5, 6, 10, 11)

    private fun intervalLabel(semitones: Int): String {
        val diff = abs(semitones)
        val mod = diff % 12
        return when {
            diff == 0 -> "P1"
            diff == 12 -> "P8"
            diff > 12 && mod == 0 -> "P15"
            mod == 1 -> "m2"
            mod == 2 -> "M2"
            mod == 3 -> "m3"
            mod == 4 -> "M3"
            mod == 5 -> "P4"
            mod == 6 -> "TT"
            mod == 7 -> "P5"
            mod == 8 -> "m6"
            mod == 9 -> "M6"
            mod == 10 -> "m7"
            else -> "M7"
        }
    }

    private fun isDissonantSpan(semitones: Int): Boolean {
        val diff = abs(semitones)
        return (diff % 12) in DISSONANT_PC
    }

    fun analyze(
        preset: DoubleCounterpointPreset,
        axis: DoubleCounterpointAxis,
    ): DoubleCounterpointReport {
        val len = minOf(preset.upperMidis.size, preset.lowerMidis.size).coerceAtLeast(1)
        val rawInvPairs = (0 until len).map { idx ->
            val origU = preset.upperMidis[idx].coerceIn(36, 92)
            val origL = preset.lowerMidis[idx].coerceIn(36, 92)
            val shiftedL = (origL + axis.inversionSemitones).coerceIn(36, 96)
            Pair(shiftedL, origU)
        }

        val steps = (0 until len).map { idx ->
            val origU = preset.upperMidis[idx].coerceIn(36, 92)
            val origL = preset.lowerMidis[idx].coerceIn(36, 92)
            val (invU, invL) = rawInvPairs[idx]

            val origSpan = origU - origL
            val invSpan = invU - invL
            val origLbl = intervalLabel(origSpan)
            val invLbl = intervalLabel(invSpan)

            val invDiss = isDissonantSpan(invSpan)
            val invPc = abs(invSpan) % 12
            val isParallelPerfect = if (idx > 0) {
                val (prevInvU, prevInvL) = rawInvPairs[idx - 1]
                val prevPc = abs(prevInvU - prevInvL) % 12
                val bothFifthOrOctave = (invPc == 7 && prevPc == 7) || (invPc == 0 && prevPc == 0)
                val movedU = invU - prevInvU
                val movedL = invL - prevInvL
                bothFifthOrOctave && (movedU != 0 || movedL != 0) && ((movedU > 0 && movedL > 0) || (movedU < 0 && movedL < 0))
            } else {
                false
            }

            val warning = when {
                invDiss && isParallelPerfect -> "Beat ${idx + 1}: $origLbl→$invLbl (dissonance & parallel motion)"
                invDiss -> "Beat ${idx + 1}: $origLbl→$invLbl becomes dissonant"
                isParallelPerfect -> "Beat ${idx + 1}: Parallel $invLbl triggered on inversion"
                else -> null
            }

            CounterpointIntervalStep(
                beatIndex = idx,
                origUpperMidi = origU,
                origLowerMidi = origL,
                invUpperMidi = invU,
                invLowerMidi = invL,
                origIntervalLabel = origLbl,
                invIntervalLabel = invLbl,
                flagsDissonanceOrParallel = warning != null,
                warningNote = warning,
            )
        }

        val warns = steps.count { it.flagsDissonanceOrParallel }
        val verdict = if (warns == 0) {
            "Clean! All ${steps.size} beats invert without unprepared dissonance or forbidden parallel 5ths/8ves (${axis.shortLabel})."
        } else {
            "$warns inversion flag(s) detected (${axis.shortLabel}): ${axis.dangerRule}"
        }

        return DoubleCounterpointReport(
            preset = preset,
            axis = axis,
            steps = steps,
            warningCount = warns,
            verdictSummary = verdict,
        )
    }

    fun exportMidi(report: DoubleCounterpointReport): ByteArray {
        val chords = report.steps.map { listOf(it.origLowerMidi, it.origUpperMidi) } +
            report.steps.map { listOf(it.invLowerMidi, it.invUpperMidi).sorted() }
        return StandardMidiWriter.encodeChordsToMidi(
            chords = chords,
            bpm = 96,
            beatsPerChord = 2,
            trackName = "Inv ${report.axis.shortLabel}",
        )
    }

    fun exportMusicXml(report: DoubleCounterpointReport): String {
        val chords = report.steps.map { listOf(it.origLowerMidi, it.origUpperMidi) } +
            report.steps.map { listOf(it.invLowerMidi, it.invUpperMidi).sorted() }
        return MusicXmlWriter.encodeProgressionToMusicXml(
            chords = chords,
            title = "${report.preset.shortLabel} ${report.axis.label}",
            bpm = 96,
            preferFlats = false,
        )
    }

    val quizQuestions: List<DoubleCounterpointQuizQuestion> = listOf(
        DoubleCounterpointQuizQuestion(
            id = "dc_q1",
            prompt = "When writing Double Counterpoint invertible at the Octave (8ve), why do composers strictly avoid unprepared Perfect 5ths?",
            options = listOf(
                "A Perfect 5th inverts into a Perfect 4th, which functions as a bass dissonance in 2-voice counterpoint",
                "A Perfect 5th disappears completely when transposed by an octave",
                "A Perfect 5th turns into a Major 7th",
                "Octave inversion forbids 3rds and 6ths instead",
            ),
            correctIndex = 0,
            explanation = "By the rule of 9 at the octave (9 - interval), a 5th becomes a 4th (9 - 5 = 4), so exposed P5s become unsupported 4ths when inverted.",
        ),
        DoubleCounterpointQuizQuestion(
            id = "dc_q2",
            prompt = "Using the Rule of 11 for Double Counterpoint at the Tenth (10th), what do parallel 3rds transform into when inverted?",
            options = listOf("Parallel Octaves (11 - 3 = 8)", "Parallel 6ths", "Contrary 4ths", "Minor 2nds"),
            correctIndex = 0,
            explanation = "At the 10th (sum = 11), 3rds become octaves and 6ths become 5ths — meaning parallel 3rds or 6ths create forbidden parallel perfect consonances!",
        ),
        DoubleCounterpointQuizQuestion(
            id = "dc_q3",
            prompt = "Why must a composer prepare a 6th like a dissonance in Double Counterpoint at the Twelfth (12th)?",
            options = listOf(
                "Because at the 12th (Rule of 13), a consonant 6th inverts into a dissonant 7th (13 - 6 = 7)",
                "Because 6ths become minor seconds",
                "Because at the 12th all octaves become tritones",
                "Because 12th counterpoint allows only unisons",
            ),
            correctIndex = 0,
            explanation = "Sum = 13: a 5th stays consonant (13 - 5 = 8ve), whereas a 6th becomes a 7th (13 - 6 = 7), requiring proper suspension/passing treatment.",
        ),
        DoubleCounterpointQuizQuestion(
            id = "dc_q4",
            prompt = "Which motion type is practically mandatory when writing clean counterpoint invertible at the Tenth (10th)?",
            options = listOf(
                "Predominantly contrary and oblique motion",
                "Unbroken parallel thirds",
                "Unbroken parallel sixths",
                "Repeated unison doubling only",
            ),
            correctIndex = 0,
            explanation = "Since parallel 3rds invert to parallel 8ves and parallel 6ths invert to parallel 5ths, contrary/oblique motion ensures clean voice independence.",
        ),
        DoubleCounterpointQuizQuestion(
            id = "dc_q5",
            prompt = "In J.S. Bach's Two-Part Inventions, what does 'invertible counterpoint at the octave' allow between Theme A and Theme B?",
            options = listOf(
                "Playing Theme A in the right hand / Theme B in the left, then swapping hands cleanly in later sections",
                "Playing every note backwards in retrograde rhythm",
                "Multiplying every tempo by 1.5",
                "Replacing all minor intervals with whole tones",
            ),
            correctIndex = 0,
            explanation = "Invertible counterpoint lets soprano and bass subjects exchange vertical positions seamlessly while remaining grammatically consonant.",
        ),
        DoubleCounterpointQuizQuestion(
            id = "dc_q6",
            prompt = "What happens to a unison (1) or octave (8) when voices swap positions in Double Counterpoint at the Octave?",
            options = listOf(
                "Octaves become unisons (8 ↔ 1) and must avoid exceeding an octave before inversion if crossing is unwanted",
                "Octaves turn into 7ths",
                "Octaves become tritones",
                "Unisons become 5ths",
            ),
            correctIndex = 0,
            explanation = "Rule of 9: 9 - 8 = 1 (unison), 9 - 1 = 8 (octave). Keeping original voice spacing <= 8ve ensures inverted lines swap above/below without unintended overlaps.",
        ),
    )
}
