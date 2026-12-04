package au.curatedtech.musictheorymaster.model

import au.curatedtech.musictheorymaster.audio.ExpressiveNoteEvent
import au.curatedtech.musictheorymaster.midi.StandardMidiWriter
import kotlin.math.roundToInt

enum class EuclideanPreset(
    val id: String,
    val label: String,
    val pulses: Int,
    val steps: Int,
    val rotation: Int,
    val innerPulses: Int,
    val defaultBpm: Int,
    val originNote: String,
) {
    Tresillo("tresillo", "Tresillo E(3,8)", 3, 8, 0, 2, 112, "Cuban/Latin 3+3+2 core cell distributed evenly across 8 subdivisions."),
    Cinquillo("cinquillo", "Cinquillo E(5,8)", 5, 8, 0, 2, 118, "Afro-Cuban dance pattern pairing 5 onsets inside an 8-pulse cycle."),
    Aksak9("aksak9", "Aksak E(4,9)", 4, 9, 0, 3, 132, "Turkish/Balkan 2+2+2+3 additive groove balancing uneven 9/8 phrasing."),
    Bell12("bell12", "West African E(7,12)", 7, 12, 0, 4, 126, "Classic 12/8 standard bell timeline maximizing onset dispersion."),
    Bossa16("bossa16", "Bossa E(5,16)", 5, 16, 0, 4, 116, "Warm Brazilian bossa-nova clave spread across 16 sixteenth steps."),
    Samba16("samba16", "Samba E(7,16)", 7, 16, 1, 4, 124, "Shifted 7-over-16 Rio tamborim/agogo syncopated timeline."),
}

data class EuclideanQuizQuestion(
    val id: String,
    val prompt: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String,
    val preset: EuclideanPreset,
)

object EuclideanRhythmEngine {

    const val MIN_STEPS = 3
    const val MAX_STEPS = 16
    const val MIN_BPM = 50
    const val MAX_BPM = 200
    const val MAX_EVENTS = 64

    fun bjorklund(
        pulses: Int,
        steps: Int,
        rotation: Int = 0,
    ): List<Boolean> {
        val safeSteps = steps.coerceIn(MIN_STEPS, MAX_STEPS)
        val safePulses = pulses.coerceIn(1, safeSteps)
        val safeRot = ((rotation % safeSteps) + safeSteps) % safeSteps

        if (safePulses == safeSteps) {
            return List(safeSteps) { true }
        }

        var front: List<List<Boolean>> = List(safePulses) { listOf(true) }
        var back: List<List<Boolean>> = List(safeSteps - safePulses) { listOf(false) }

        while (back.size > 1 && front.isNotEmpty()) {
            val pairCount = minOf(front.size, back.size)
            val combined = (0 until pairCount).map { i -> front[i] + back[i] }
            val newRem = if (front.size > pairCount) {
                front.drop(pairCount)
            } else {
                back.drop(pairCount)
            }
            front = combined
            back = newRem
        }

        val unrotated = (front + back).flatten().take(safeSteps)
        if (safeRot == 0) return unrotated
        return List(safeSteps) { idx ->
            unrotated[((idx - safeRot) % safeSteps + safeSteps) % safeSteps]
        }
    }

    fun stepNotation(pattern: List<Boolean>): String =
        pattern.joinToString(" ") { if (it) "x" else "·" }

    fun toExpressiveEvents(
        outerPattern: List<Boolean>,
        innerPattern: List<Boolean>? = null,
        bpm: Int = 116,
        cycles: Int = 2,
    ): List<ExpressiveNoteEvent> {
        val safeBpm = bpm.coerceIn(MIN_BPM, MAX_BPM)
        val subdivisionMs = ((60_000.0 / safeBpm) / 2.0).roundToInt().coerceIn(85, 520)
        val activeMs = (subdivisionMs - 18).coerceIn(55, 480)
        val gapMs = (subdivisionMs - activeMs).coerceAtLeast(15)
        val safeCycles = cycles.coerceIn(1, 4)
        val stepCount = outerPattern.size.coerceIn(MIN_STEPS, MAX_STEPS)

        val out = mutableListOf<ExpressiveNoteEvent>()
        repeat(safeCycles) {
            for (step in 0 until stepCount) {
                if (out.size >= MAX_EVENTS) break
                val outerHit = outerPattern.getOrElse(step) { false }
                val innerHit = innerPattern?.getOrElse(step % innerPattern.size.coerceAtLeast(1)) { false } ?: false
                val notes = buildList {
                    if (outerHit) add(76)
                    if (innerHit) add(60)
                }
                val gain = when {
                    outerHit && innerHit -> 1.12
                    outerHit -> 0.92
                    innerHit -> 0.78
                    else -> 0.20
                }
                out.add(
                    ExpressiveNoteEvent(
                        midiNotes = if (notes.isNotEmpty()) notes else listOf(48),
                        durationMs = activeMs,
                        gapMs = gapMs,
                        gainScale = gain,
                    ),
                )
            }
        }
        return out
    }

    fun exportMidi(
        outerPattern: List<Boolean>,
        innerPattern: List<Boolean>? = null,
        bpm: Int = 116,
        label: String = "Euclidean",
    ): ByteArray {
        val stepCount = outerPattern.size.coerceIn(MIN_STEPS, MAX_STEPS)
        val safeBpm = bpm.coerceIn(MIN_BPM, MAX_BPM)
        val chords = buildList {
            repeat(2) {
                for (step in 0 until stepCount) {
                    val oHit = outerPattern.getOrElse(step) { false }
                    val iHit = innerPattern?.getOrElse(step % innerPattern.size.coerceAtLeast(1)) { false } ?: false
                    val notes = buildList {
                        if (oHit) add(76)
                        if (iHit) add(60)
                    }
                    add(if (notes.isNotEmpty()) notes else listOf(48))
                }
            }
        }
        return StandardMidiWriter.encodeChordsToMidi(
            chords = chords,
            bpm = safeBpm,
            beatsPerChord = 1,
            velocity = 92,
            trackName = "Euclidean $label",
        )
    }

    val quizQuestions: List<EuclideanQuizQuestion> = listOf(
        EuclideanQuizQuestion(
            id = "euc_q1",
            prompt = "Which famous Latin rhythm is generated exactly by Bjorklund's Euclidean formula E(3, 8)?",
            options = listOf("Cuban Tresillo (x··x··x·)", "Four-on-the-Floor (x·x·x·x·)", "Vienna Waltz (x··x··)", "Bossa Clave (5 in 16)"),
            correctIndex = 0,
            explanation = "E(3,8) distributes 3 onsets across 8 steps as [3, 3, 2] — the Cuban Tresillo.",
            preset = EuclideanPreset.Tresillo,
        ),
        EuclideanQuizQuestion(
            id = "euc_q2",
            prompt = "What does the rotation parameter 'r' control in E(k, n, r)?",
            options = listOf(
                "Cyclically shifts which pulse serves as beat 1 without changing onset spacing",
                "Doubles the total step count from n to 2n",
                "Replaces rests with eighth-note triplets",
                "Changes tuning from A440 to A432",
            ),
            correctIndex = 0,
            explanation = "Rotation preserves the Euclidean necklace geometry while placing a different vertex on downbeat 1.",
            preset = EuclideanPreset.Samba16,
        ),
        EuclideanQuizQuestion(
            id = "euc_q3",
            prompt = "How many total steps are in the classic West African bell pattern E(7, 12)?",
            options = listOf("12 steps with 7 evenly spread strokes", "7 steps with 12 strokes", "16 steps with 5 strokes", "8 steps with 3 strokes"),
            correctIndex = 0,
            explanation = "In E(k, n), k = pulses (7) and n = total step subdivisions (12).",
            preset = EuclideanPreset.Bell12,
        ),
        EuclideanQuizQuestion(
            id = "euc_q4",
            prompt = "Why do geometric polygons inside the Euclidean circle reveal rhythm symmetry?",
            options = listOf(
                "Maximally even pulse spacing forms nearly regular inscribed polygons",
                "All polygons force 4/4 common time strictly",
                "Vertex count equals the BPM divided by 10",
                "Edges only connect silent rests",
            ),
            correctIndex = 0,
            explanation = "Bjorklund's algorithm solves the same maximal evenness problem as Bresenham's line algorithm, maximizing distances between strikes.",
            preset = EuclideanPreset.Aksak9,
        ),
    )
}
