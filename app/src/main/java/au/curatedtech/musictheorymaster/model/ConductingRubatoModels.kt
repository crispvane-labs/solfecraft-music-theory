package au.curatedtech.musictheorymaster.model

import au.curatedtech.musictheorymaster.audio.ExpressiveNoteEvent
import kotlin.math.PI
import kotlin.math.roundToInt
import kotlin.math.sin

data class ConductingIctusPoint(
    val beatNumber: Int,
    val normX: Float,
    val normY: Float,
)

enum class ConductingMeterPattern(
    val id: String,
    val label: String,
    val shortLabel: String,
    val beatsPerBar: Int,
    val strongBeatsZeroBased: Set<Int>,
    val secondaryBeatsZeroBased: Set<Int>,
    val ictusPoints: List<ConductingIctusPoint>,
    val trajectorySummary: String,
) {
    TwoFour(
        id = "2_4",
        label = "2/4 Duple",
        shortLabel = "2/4",
        beatsPerBar = 2,
        strongBeatsZeroBased = setOf(0),
        secondaryBeatsZeroBased = emptySet(),
        ictusPoints = listOf(
            ConductingIctusPoint(1, 0.36f, 0.85f),
            ConductingIctusPoint(2, 0.68f, 0.22f),
        ),
        trajectorySummary = "Beat 1 sweeps straight down with small outward rebound; Beat 2 snaps upward to the prep point.",
    ),
    ThreeFour(
        id = "3_4",
        label = "3/4 Waltz Triangle",
        shortLabel = "3/4",
        beatsPerBar = 3,
        strongBeatsZeroBased = setOf(0),
        secondaryBeatsZeroBased = emptySet(),
        ictusPoints = listOf(
            ConductingIctusPoint(1, 0.34f, 0.86f),
            ConductingIctusPoint(2, 0.84f, 0.72f),
            ConductingIctusPoint(3, 0.50f, 0.16f),
        ),
        trajectorySummary = "Classic triangle: Down (1) -> Far Right (2) -> Peak Upbeat (3).",
    ),
    FourFour(
        id = "4_4",
        label = "4/4 Cross Pattern",
        shortLabel = "4/4",
        beatsPerBar = 4,
        strongBeatsZeroBased = setOf(0),
        secondaryBeatsZeroBased = setOf(2),
        ictusPoints = listOf(
            ConductingIctusPoint(1, 0.50f, 0.88f),
            ConductingIctusPoint(2, 0.18f, 0.66f),
            ConductingIctusPoint(3, 0.84f, 0.66f),
            ConductingIctusPoint(4, 0.50f, 0.16f),
        ),
        trajectorySummary = "Down (1) -> Across Inside Left (2) -> Wide Outside Right (3) -> Top Rebound (4).",
    ),
    SixEight(
        id = "6_8",
        label = "6/8 Compound (3+3)",
        shortLabel = "6/8",
        beatsPerBar = 6,
        strongBeatsZeroBased = setOf(0),
        secondaryBeatsZeroBased = setOf(3),
        ictusPoints = listOf(
            ConductingIctusPoint(1, 0.48f, 0.88f),
            ConductingIctusPoint(2, 0.24f, 0.72f),
            ConductingIctusPoint(3, 0.14f, 0.58f),
            ConductingIctusPoint(4, 0.78f, 0.68f),
            ConductingIctusPoint(5, 0.86f, 0.44f),
            ConductingIctusPoint(6, 0.54f, 0.16f),
        ),
        trajectorySummary = "Heavy Down (1) -> two gentle left rebounds (2-3) -> across right main pulse (4) -> two upper lifts (5-6).",
    ),
    FiveFour32(
        id = "5_4",
        label = "5/4 Asymmetric (3+2)",
        shortLabel = "5/4",
        beatsPerBar = 5,
        strongBeatsZeroBased = setOf(0),
        secondaryBeatsZeroBased = setOf(3),
        ictusPoints = listOf(
            ConductingIctusPoint(1, 0.46f, 0.88f),
            ConductingIctusPoint(2, 0.22f, 0.72f),
            ConductingIctusPoint(3, 0.36f, 0.60f),
            ConductingIctusPoint(4, 0.84f, 0.68f),
            ConductingIctusPoint(5, 0.54f, 0.16f),
        ),
        trajectorySummary = "Extended 3-pulse group (1 down, 2-3 left) followed by 2-beat crisp right-to-up closure (4-5).",
    ),
    SevenEight223(
        id = "7_8",
        label = "7/8 Asymmetric (2+2+3)",
        shortLabel = "7/8",
        beatsPerBar = 7,
        strongBeatsZeroBased = setOf(0),
        secondaryBeatsZeroBased = setOf(2, 4),
        ictusPoints = listOf(
            ConductingIctusPoint(1, 0.46f, 0.88f),
            ConductingIctusPoint(2, 0.28f, 0.74f),
            ConductingIctusPoint(3, 0.22f, 0.52f),
            ConductingIctusPoint(4, 0.50f, 0.58f),
            ConductingIctusPoint(5, 0.84f, 0.70f),
            ConductingIctusPoint(6, 0.76f, 0.42f),
            ConductingIctusPoint(7, 0.52f, 0.16f),
        ),
        trajectorySummary = "2+2+3 asymmetric grouping placing clear horizontal weight shifts on sub-pulses 1, 3, and 5.",
    ),
}

enum class TempoCurveKind(
    val id: String,
    val shortLabel: String,
    val label: String,
    val description: String,
) {
    Steady(
        id = "steady",
        shortLabel = "a tempo",
        label = "Steady (a tempo)",
        description = "Strict metronomic millisecond grid across every pulse of the two-bar phrase.",
    ),
    Accelerando(
        id = "accel",
        shortLabel = "accel.",
        label = "Accelerando (Tighten Pulse)",
        description = "Shortens inter-beat spacing progressively from ~90% to ~128% effective BPM.",
    ),
    Ritardando(
        id = "rit",
        shortLabel = "rit.",
        label = "Ritardando (Cadence Broadening)",
        description = "Expands late-phrase beat durations smoothly down toward ~68% speed before closing.",
    ),
    ChopinRubato(
        id = "rubato",
        shortLabel = "rubato",
        label = "Agogic Rubato (Borrow & Repay)",
        description = "Expressively lingers over opening melodic curves then gently repays time to preserve total phrase span.",
    ),
}

data class AgogicBeatEvent(
    val beatNumber: Int,
    val nominalMs: Int,
    val actualMs: Int,
    val effectiveBpm: Int,
    val accentGain: Double,
)

data class ConductingQuizQuestion(
    val id: String,
    val prompt: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String,
)

object ConductingRubatoEngine {

    const val MIN_BPM = 44
    const val MAX_BPM = 180

    fun buildTempoCurve(
        pattern: ConductingMeterPattern,
        curve: TempoCurveKind,
        baseBpm: Int = 96,
    ): List<AgogicBeatEvent> {
        val safeBpm = baseBpm.coerceIn(MIN_BPM, MAX_BPM)
        val nominalMs = (60_000.0 / safeBpm.toDouble()).roundToInt()
        val totalBeats = (pattern.beatsPerBar * 2).coerceIn(4, 14)

        return List(totalBeats) { i ->
            val t = if (totalBeats <= 1) 0.0 else i.toDouble() / (totalBeats - 1).toDouble()
            val scale = when (curve) {
                TempoCurveKind.Steady -> 1.0
                TempoCurveKind.Accelerando -> 1.12 - 0.34 * t
                TempoCurveKind.Ritardando -> 0.92 + 0.48 * t
                TempoCurveKind.ChopinRubato -> 1.0 + 0.20 * sin(2.0 * PI * i.toDouble() / totalBeats.toDouble())
            }
            val actualMs = (nominalMs * scale).roundToInt().coerceIn(180, 2200)
            val effBpm = (60_000.0 / actualMs.toDouble()).roundToInt().coerceIn(27, 333)
            val inBar = i % pattern.beatsPerBar
            val gain = when {
                inBar in pattern.strongBeatsZeroBased -> 1.0
                inBar in pattern.secondaryBeatsZeroBased -> 0.82
                else -> 0.62
            }
            AgogicBeatEvent(
                beatNumber = i + 1,
                nominalMs = nominalMs,
                actualMs = actualMs,
                effectiveBpm = effBpm,
                accentGain = gain,
            )
        }
    }

    fun toExpressiveEvents(
        events: List<AgogicBeatEvent>,
        pattern: ConductingMeterPattern,
    ): List<ExpressiveNoteEvent> = events.mapIndexed { idx, ev ->
        val inBar = idx % pattern.beatsPerBar
        val pitchMidi = when {
            inBar in pattern.strongBeatsZeroBased -> 76
            inBar in pattern.secondaryBeatsZeroBased -> 71
            else -> 64
        }
        val soundingMs = (ev.actualMs * 0.46).roundToInt().coerceIn(50, ev.actualMs)
        val gapMs = (ev.actualMs - soundingMs).coerceAtLeast(25)
        ExpressiveNoteEvent(
            midiNotes = listOf(pitchMidi),
            durationMs = soundingMs,
            gapMs = gapMs,
            gainScale = ev.accentGain,
        )
    }

    val quizQuestions: List<ConductingQuizQuestion> = listOf(
        ConductingQuizQuestion(
            id = "cond_q1",
            prompt = "In standard 4/4 conducting geometry, in which directions do beats 1, 2, 3, and 4 move?",
            options = listOf(
                "1 Down, 2 Inside Left, 3 Outside Right, 4 Up",
                "1 Down, 2 Right, 3 Left, 4 Up",
                "1 Up, 2 Down, 3 Left, 4 Right",
                "1 Left, 2 Left, 3 Right, 4 Down",
            ),
            correctIndex = 0,
            explanation = "Beat 1 drops cleanly down, Beat 2 crosses slightly inward across the torso, Beat 3 opens outward right, and Beat 4 lifts upward to the preparatory apex.",
        ),
        ConductingQuizQuestion(
            id = "cond_q2",
            prompt = "Why does beat 2 cross INWARD on 4/4 instead of going outward right like in 3/4?",
            options = listOf(
                "So the strong secondary accent on beat 3 can sweep wide OUTWARD cleanly away from the body",
                "To speed up the tempo on beat 2",
                "Because orchestras cannot read right-hand lifts",
                "To make 4/4 look identical to 2/4",
            ),
            correctIndex = 0,
            explanation = "An outward sweep carries natural visual authority — placing beat 3 outward gives musicians an unmistakable landmark across wide stages.",
        ),
        ConductingQuizQuestion(
            id = "cond_q3",
            prompt = "What defines Chopin/Classical 'borrow-and-repay' tempo rubato?",
            options = listOf(
                "Lingering expressively on melodic peaks and subtly accelerating later so the overall phrase aligns structurally",
                "Doubling the tempo every second bar permanently",
                "Stopping completely after every cadence",
                "Conducting with only left-hand dynamic gestures",
            ),
            correctIndex = 0,
            explanation = "Classic agogic rubato ('stolen time') bends beat-to-beat timing subtly while returning borrowed milliseconds before the phrase closes.",
        ),
        ConductingQuizQuestion(
            id = "cond_q4",
            prompt = "In slow 6/8 conducted in six sub-beats, where do the two primary metrical stresses fall?",
            options = listOf("Beats 1 (down) and 4 (across outside right)", "Beats 1 and 2", "Beats 2 and 5", "Beats 3 and 6"),
            correctIndex = 0,
            explanation = "Compound duple 6/8 divides into two dotted-quarter groups: Beat 1 receives the main downbeat and Beat 4 marks the midpoint primary emphasis.",
        ),
        ConductingQuizQuestion(
            id = "cond_q5",
            prompt = "What is the 'ictus' in conducting technique?",
            options = listOf(
                "The crisp instantaneous rebound point marking the exact onset of each beat",
                "A silent breath before a fermata",
                "A Baroque string bowing technique",
                "A 2:3 cross-rhythm subdivision",
            ),
            correctIndex = 0,
            explanation = "Without a clear rebounding ictus at the bottom/curve of each beat path, ensembles lose rhythmic precision even with graceful gestures.",
        ),
        ConductingQuizQuestion(
            id = "cond_q6",
            prompt = "When conducting 7/8 (2+2+3) quickly 'in three' (short-short-long), how do the three baton gestures differ in duration?",
            options = listOf(
                "Beats 1 and 2 occupy 2 eighth-notes each while the 3rd gesture spans 3 eighth-notes (ratio 2:2:3)",
                "All three beats take equal 1/3 lengths",
                "Beat 1 takes 5 eighths and beats 2–3 take 1 eighth each",
                "Only beat 1 is conducted",
            ),
            correctIndex = 0,
            explanation = "Asymmetric meters at fast tempos conduct the grouped macro-beats directly, giving the 3-eighth group a 50% longer physical rebound travel time.",
        ),
    )
}
