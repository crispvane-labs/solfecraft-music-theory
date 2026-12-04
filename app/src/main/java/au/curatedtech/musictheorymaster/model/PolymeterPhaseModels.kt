package au.curatedtech.musictheorymaster.model

import au.curatedtech.musictheorymaster.audio.ExpressiveNoteEvent
import kotlin.math.roundToInt

enum class PolymeterPreset(
    val id: String,
    val label: String,
    val topLen: Int,
    val bottomLen: Int,
    val unitTag: String,
    val description: String,
) {
    ThreeVsFour("3_4_vs_4_4", "3/4 vs 4/4", 3, 4, "quarter", "Classic hemiolic bar-line drift aligning every 12 quarter pulses."),
    FiveVsFour("5_4_vs_4_4", "5/4 vs 4/4", 5, 4, "quarter", "Symmetric 5-beat motif phasing against 4/4 groove; aligns after 20 pulses."),
    FiveVsSeven("5_8_vs_7_8", "5/8 vs 7/8", 5, 7, "eighth", "Balkan/math-rock asymmetrical polymeter needing 35 pulses to realign."),
    ThreeVsFive("3_8_vs_5_8", "3/8 vs 5/8", 3, 5, "eighth", "Snappy additive waltz-vs-quintuple loop aligning every 15 eighth notes."),
    Phase8Vs7("phase_8_7", "Phase 8 vs 7", 8, 7, "eighth", "Steve Reich minimalist phasing pattern drifting 1 step earlier per bar."),
}

data class PolymeterCycleStep(
    val stepIndex: Int,
    val topBeatNumber: Int,
    val bottomBeatNumber: Int,
    val isTopDownbeat: Boolean,
    val isBottomDownbeat: Boolean,
    val isCollision: Boolean,
)

data class PolymeterCycleReport(
    val topLen: Int,
    val bottomLen: Int,
    val phaseShiftSteps: Int,
    val lcmSteps: Int,
    val steps: List<PolymeterCycleStep>,
    val collisionIndices: List<Int>,
    val summaryLine: String,
)

data class PolymeterQuizQuestion(
    val id: String,
    val prompt: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String,
)

object PolymeterPhaseEngine {

    const val MIN_LEN = 2
    const val MAX_LEN = 9
    const val MAX_CYCLE_STEPS = 48
    const val MIN_BPM = 60
    const val MAX_BPM = 200

    fun gcd(a: Int, b: Int): Int {
        var x = kotlin.math.abs(a).coerceAtLeast(1)
        var y = kotlin.math.abs(b).coerceAtLeast(1)
        while (y != 0) {
            val t = x % y
            x = y
            y = t
        }
        return x
    }

    fun lcm(a: Int, b: Int): Int {
        val safeA = a.coerceIn(MIN_LEN, MAX_LEN)
        val safeB = b.coerceIn(MIN_LEN, MAX_LEN)
        return (safeA / gcd(safeA, safeB)) * safeB
    }

    fun buildCycle(
        topLen: Int,
        bottomLen: Int,
        phaseShiftSteps: Int = 0,
    ): PolymeterCycleReport {
        val safeTop = topLen.coerceIn(MIN_LEN, MAX_LEN)
        val safeBot = bottomLen.coerceIn(MIN_LEN, MAX_LEN)
        val safeShift = phaseShiftSteps.coerceIn(0, safeBot - 1)
        val exactLcm = lcm(safeTop, safeBot)
        val renderedCount = exactLcm.coerceAtMost(MAX_CYCLE_STEPS)

        val steps = List(renderedCount) { i ->
            val topIdx = (i % safeTop)
            val botIdx = ((i + safeShift) % safeBot)
            val isTop1 = topIdx == 0
            val isBot1 = botIdx == 0
            PolymeterCycleStep(
                stepIndex = i,
                topBeatNumber = topIdx + 1,
                bottomBeatNumber = botIdx + 1,
                isTopDownbeat = isTop1,
                isBottomDownbeat = isBot1,
                isCollision = isTop1 && isBot1,
            )
        }
        val collisions = steps.filter { it.isCollision }.map { it.stepIndex }
        val barsTop = exactLcm / safeTop
        val barsBot = exactLcm / safeBot
        val summary = "LCM = $exactLcm pulses ($barsTop × $safeTop-beat vs $barsBot × $safeBot-beat; shift +$safeShift)"

        return PolymeterCycleReport(
            topLen = safeTop,
            bottomLen = safeBot,
            phaseShiftSteps = safeShift,
            lcmSteps = exactLcm,
            steps = steps,
            collisionIndices = collisions,
            summaryLine = summary,
        )
    }

    fun toExpressiveEvents(
        report: PolymeterCycleReport,
        bpm: Int = 132,
    ): List<ExpressiveNoteEvent> {
        val safeBpm = bpm.coerceIn(MIN_BPM, MAX_BPM)
        val stepTotalMs = (60_000.0 / safeBpm.toDouble()).roundToInt()
        val dur = (stepTotalMs * 0.55).roundToInt().coerceAtLeast(35)
        val gap = (stepTotalMs - dur).coerceAtLeast(15)

        return report.steps.take(MAX_CYCLE_STEPS).map { st ->
            val midis = buildList {
                add(if (st.isTopDownbeat) 76 else 69)
                add(if (st.isBottomDownbeat) 60 else 55)
            }.distinct()
            val gain = when {
                st.isCollision -> 1.00
                st.isTopDownbeat || st.isBottomDownbeat -> 0.85
                else -> 0.55
            }
            ExpressiveNoteEvent(
                midiNotes = midis,
                durationMs = dur,
                gapMs = gap,
                gainScale = gain,
            )
        }
    }

    val quizQuestions: List<PolymeterQuizQuestion> = listOf(
        PolymeterQuizQuestion(
            id = "poly_q1",
            prompt = "When one instrument cycles in 3/4 and another simultaneously plays 4/4 at the same quarter-note pulse, after how many beats do both downbeats align again?",
            options = listOf("12 beats (LCM of 3 and 4)", "7 beats", "24 beats", "4 beats"),
            correctIndex = 0,
            explanation = "Since 3 and 4 are coprime, LCM(3, 4) = 12 beats: 4 bars of 3/4 equal 3 bars of 4/4.",
        ),
        PolymeterQuizQuestion(
            id = "poly_q2",
            prompt = "What fundamentally separates true Polymeter (e.g., 5/4 over 4/4) from Polyrhythm (e.g., 5:4 quintuplet)?",
            options = listOf(
                "Polymeter shares the same underlying pulse rate while grouping different bar lengths; polyrhythm fits different note speeds into equal time",
                "Polymeter eliminates accents altogether",
                "Polyrhythm only uses 4/4 bars",
                "They are always identical in notation",
            ),
            correctIndex = 0,
            explanation = "Polymeter locks a shared beat speed so bar lines drift relative to one another; polyrhythm subdivides the same span differently.",
        ),
        PolymeterQuizQuestion(
            id = "poly_q3",
            prompt = "If two coprime meters (5/8 and 7/8) run simultaneously at identical eighth-note speed, how many eighth pulses form one complete cycle?",
            options = listOf("35 eighth pulses", "12 eighth pulses", "14 eighth pulses", "21 eighth pulses"),
            correctIndex = 0,
            explanation = "LCM(5, 7) = 35 eighths: 7 bars of 5/8 coincide exactly with 5 bars of 7/8.",
        ),
        PolymeterQuizQuestion(
            id = "poly_q4",
            prompt = "In Steve Reich's 'Clapping Music' phasing method, shifting the 12-eighth motif by +1 step ahead on Voice 2 produces what audible effect?",
            options = listOf(
                "Contrasting rhythmic interlocking alignments even though both parts share the same pulse speed",
                "Instant key modulation up a major 3rd",
                "Tempo acceleration by 50%",
                "Cancellation of all pitches",
            ),
            correctIndex = 0,
            explanation = "Phase shifting aligns distinct accents against each other across all 12 rotations until finally locking back into unison.",
        ),
        PolymeterQuizQuestion(
            id = "poly_q5",
            prompt = "How many times does a 3-beat motif cycle before coinciding again with a 6-beat cycle if there is 0 phase offset?",
            options = listOf("2 cycles (LCM(3, 6) = 6 beats)", "18 cycles", "9 beats", "Never aligns"),
            correctIndex = 0,
            explanation = "Because 6 is a multiple of 3, LCM(3, 6) = 6 beats — every downbeat of the 6-beat phrase aligns with Beat 1 of every second 3-beat bar.",
        ),
        PolymeterQuizQuestion(
            id = "poly_q6",
            prompt = "How many beats does a Phase 8 vs 7 polymetric loop require before returning to Step 0 unison alignment?",
            options = listOf("56 steps (LCM of 8 and 7)", "15 steps", "28 steps", "64 steps"),
            correctIndex = 0,
            explanation = "LCM(8, 7) = 56 steps because 8 and 7 share no common factor greater than 1.",
        ),
    )
}
