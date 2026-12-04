package au.curatedtech.musictheorymaster.model

import au.curatedtech.musictheorymaster.audio.ExpressiveNoteEvent
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.math.roundToLong

enum class TupletPreset(
    val id: String,
    val label: String,
    val ratioLabel: String,
    val notes: Int,
    val inBeats: Int,
    val description: String,
) {
    Triplet3In2("3_2", "Triplet (3:2)", "3:2", 3, 2, "3 equal notes across 2 quarter-note beats."),
    Quintuplet5In4("5_4", "Quintuplet (5:4)", "5:4", 5, 4, "5 equal pulses across a full 4/4 bar."),
    Septuplet7In4("7_4", "Septuplet (7:4)", "7:4", 7, 4, "7 equal pulses floating over 4 beats."),
    Quintuplet5In3("5_3", "5 Over 3 (5:3)", "5:3", 5, 3, "5 equal pulses compressed over a 3-beat waltz bar."),
    Septuplet7In8("7_8", "Septuplet (7:8)", "7:8", 7, 8, "7 equal notes phased smoothly over an 8-beat double bar."),
}

enum class SwingRatioPreset(
    val percent: Int,
    val label: String,
    val feelsLike: String,
) {
    Straight50(50, "50% Straight", "Equal 1:1 eighth-note grid"),
    LightJazz58(58, "58% Light Jazz", "Subtle laid-back swing pocket"),
    TripletShuffle67(67, "67% Triplet", "Classic 2:1 jazz/blues shuffle"),
    Dotted75(75, "75% Dotted", "Crisp 3:1 French-overture / march snap"),
}

data class TupletSwingStep(
    val index: Int,
    val label: String,
    val isAccent: Boolean,
    val onsetMs: Long,
    val normalizedPos: Float,
    val midiNote: Int,
)

data class SwingTapScoreReport(
    val matchedCount: Int,
    val expectedCount: Int,
    val meanSignedBiasMs: Int,
    val meanAbsDeviationMs: Int,
    val accuracyPercent: Int,
    val verdict: String,
)

data class TupletSwingQuestion(
    val id: String,
    val prompt: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String,
)

object TupletSwingEngine {

    const val MIN_BPM = 40
    const val MAX_BPM = 200
    const val MIN_SWING_PERCENT = 50
    const val MAX_SWING_PERCENT = 75
    const val MAX_EVENTS = 48

    fun buildSwingGrid(
        bpm: Int,
        swingPercent: Int,
        beats: Int = 4,
    ): List<TupletSwingStep> {
        val safeBpm = bpm.coerceIn(MIN_BPM, MAX_BPM)
        val safeSwing = swingPercent.coerceIn(MIN_SWING_PERCENT, MAX_SWING_PERCENT)
        val safeBeats = beats.coerceIn(1, 8)
        val beatMs = 60_000.0 / safeBpm.toDouble()
        val ratio = safeSwing / 100.0
        val totalMs = (beatMs * safeBeats).coerceAtLeast(1.0)

        val steps = mutableListOf<TupletSwingStep>()
        var idx = 0
        for (b in 0 until safeBeats) {
            val downOnset = (b * beatMs).roundToLong()
            steps.add(
                TupletSwingStep(
                    index = idx++,
                    label = "${b + 1}",
                    isAccent = true,
                    onsetMs = downOnset,
                    normalizedPos = (downOnset / totalMs).toFloat().coerceIn(0f, 1f),
                    midiNote = if (b == 0) 76 else 69,
                ),
            )
            val offOnset = ((b + ratio) * beatMs).roundToLong()
            steps.add(
                TupletSwingStep(
                    index = idx++,
                    label = "&",
                    isAccent = false,
                    onsetMs = offOnset,
                    normalizedPos = (offOnset / totalMs).toFloat().coerceIn(0f, 1f),
                    midiNote = 64,
                ),
            )
        }
        return steps
    }

    fun buildTupletGrid(
        bpm: Int,
        preset: TupletPreset,
    ): List<TupletSwingStep> {
        val safeBpm = bpm.coerceIn(MIN_BPM, MAX_BPM)
        val beatMs = 60_000.0 / safeBpm.toDouble()
        val spanMs = (beatMs * preset.inBeats).coerceAtLeast(1.0)
        val stepMs = spanMs / preset.notes.toDouble()
        return List(preset.notes.coerceAtMost(MAX_EVENTS)) { i ->
            val onset = (i * stepMs).roundToLong()
            TupletSwingStep(
                index = i,
                label = "${i + 1}",
                isAccent = i == 0,
                onsetMs = onset,
                normalizedPos = (onset / spanMs).toFloat().coerceIn(0f, 1f),
                midiNote = if (i == 0) 76 else 67,
            )
        }
    }

    fun swingRatioSummary(bpm: Int, swingPercent: Int): String {
        val safeBpm = bpm.coerceIn(MIN_BPM, MAX_BPM)
        val safeSwing = swingPercent.coerceIn(MIN_SWING_PERCENT, MAX_SWING_PERCENT)
        val beatMs = 60_000.0 / safeBpm.toDouble()
        val longMs = (beatMs * (safeSwing / 100.0)).roundToInt()
        val shortMs = (beatMs * ((100 - safeSwing) / 100.0)).roundToInt()
        return "$safeSwing:${100 - safeSwing} · ${longMs}ms + ${shortMs}ms @ ${safeBpm} BPM"
    }

    fun toExpressiveEvents(
        steps: List<TupletSwingStep>,
        cycleDurationMs: Long,
    ): List<ExpressiveNoteEvent> {
        val safeSteps = steps.take(MAX_EVENTS)
        if (safeSteps.isEmpty()) return emptyList()
        val safeCycle = cycleDurationMs.coerceIn(200L, 20_000L)
        return safeSteps.mapIndexed { idx, step ->
            val nextOnset = if (idx + 1 < safeSteps.size) {
                safeSteps[idx + 1].onsetMs
            } else {
                safeCycle
            }
            val ioi = (nextOnset - step.onsetMs).coerceIn(55L, 2_000L).toInt()
            val noteDur = 40.coerceAtMost(ioi - 15).coerceAtLeast(25)
            val gap = (ioi - noteDur).coerceAtLeast(15)
            ExpressiveNoteEvent(
                midiNotes = listOf(step.midiNote.coerceIn(36, 96)),
                durationMs = noteDur,
                gapMs = gap,
                gainScale = if (step.isAccent) 1.0 else 0.72,
            )
        }
    }

    fun evaluateTaps(
        expectedOffsetsMs: List<Long>,
        actualOffsetsMs: List<Long>,
    ): SwingTapScoreReport {
        val cleanExp = expectedOffsetsMs.filter { it >= 0L }.sorted().take(MAX_EVENTS)
        val cleanAct = actualOffsetsMs.filter { it >= 0L }.sorted().take(MAX_EVENTS)
        val count = minOf(cleanExp.size, cleanAct.size)
        if (cleanExp.isEmpty() || count == 0) {
            return SwingTapScoreReport(
                matchedCount = 0,
                expectedCount = cleanExp.size,
                meanSignedBiasMs = 0,
                meanAbsDeviationMs = 0,
                accuracyPercent = 0,
                verdict = "Tap along with each subdivision step to measure pocket timing.",
            )
        }
        val diffs = (0 until count).map { i ->
            (cleanAct[i] - cleanExp[i]).coerceIn(-2_000L, 2_000L)
        }
        val meanSigned = diffs.average().roundToInt()
        val meanAbs = diffs.map { abs(it) }.average().roundToInt()
        val coverage = count.toDouble() / cleanExp.size.toDouble()
        val rawAcc = ((1.0 - (meanAbs / 180.0)).coerceIn(0.0, 1.0) * coverage * 100.0).roundToInt().coerceIn(0, 100)
        val tendency = when {
            meanSigned < -12 -> "Slightly ahead (${meanSigned}ms rushing)"
            meanSigned > 12 -> "Laid-back behind beat (+${meanSigned}ms)"
            else -> "Centered right in the pocket (${meanSigned}ms)"
        }
        return SwingTapScoreReport(
            matchedCount = count,
            expectedCount = cleanExp.size,
            meanSignedBiasMs = meanSigned,
            meanAbsDeviationMs = meanAbs,
            accuracyPercent = rawAcc,
            verdict = "$tendency · Avg error ±${meanAbs}ms ($count/${cleanExp.size} taps).",
        )
    }

    val quizQuestions: List<TupletSwingQuestion> = listOf(
        TupletSwingQuestion(
            id = "tup_q1",
            prompt = "At 120 BPM (500ms per quarter beat), what is the exact onset delay of the off-beat '&' in a classic 2:1 (66.7%) Triplet Swing feel?",
            options = listOf("333 ms", "250 ms", "375 ms", "167 ms"),
            correctIndex = 0,
            explanation = "66.7% of 500ms = 333ms long note followed by 167ms upbeat before the next downbeat.",
        ),
        TupletSwingQuestion(
            id = "tup_q2",
            prompt = "Which Swing percentage shifts the off-beat into a sharp 3:1 dotted-eighth + sixteenth snap?",
            options = listOf("75% Dotted Swing", "50% Straight", "58% Light Jazz", "66.7% Triplet Shuffle"),
            correctIndex = 0,
            explanation = "3/(3+1) = 75%, creating a tight dotted-eighth plus sixteenth rhythm.",
        ),
        TupletSwingQuestion(
            id = "tup_q3",
            prompt = "If you play a 5:4 quintuplet over 4 beats at 100 BPM (2,400ms total bar), how long is each quintuplet pulse?",
            options = listOf("480 ms", "600 ms", "300 ms", "343 ms"),
            correctIndex = 0,
            explanation = "Total bar = 4 × 600ms = 2,400ms; 2,400ms ÷ 5 equal quintuplet notes = 480ms per pulse.",
        ),
        TupletSwingQuestion(
            id = "tup_q4",
            prompt = "How does an upbeat swing feel typically change as tempo climbs from ballad 60 BPM to bebop 240 BPM?",
            options = listOf(
                "It narrows from ~67% toward ~55–58% (straighter eighth pairs)",
                "It widens to 85%",
                "Every off-beat moves onto the downbeat",
                "It turns into 5:4 quintuplets automatically",
            ),
            correctIndex = 0,
            explanation = "Fast jazz rides smooth out toward ~55–58% to stay fluid at high velocities while medium grooves sit closer to 62–67%.",
        ),
        TupletSwingQuestion(
            id = "tup_q5",
            prompt = "What is a 3:2 quarter-note triplet (3 notes across 2 beats) equivalent to mathematically?",
            options = listOf(
                "3 half-note-triplet / quarter-triplet pulses spaced 2/3 of a beat apart",
                "3 sixteenth notes in 1 beat",
                "2 eighth notes per beat",
                "6 thirty-second notes per bar",
            ),
            correctIndex = 0,
            explanation = "Three equal notes occupying 2 beats means each note gets 2/3 of a single beat.",
        ),
        TupletSwingQuestion(
            id = "tup_q6",
            prompt = "Between 5:4 and 7:4 polyrhythmic tuplets over the same 4-beat bar, which has shorter inter-onset spacing?",
            options = listOf("7:4 Septuplet", "5:4 Quintuplet", "They are identical", "Straight 50% eighths"),
            correctIndex = 0,
            explanation = "Dividing the identical 4-beat span into 7 equal parts yields 4/7 beat per step versus 4/5 beat for 5:4.",
        ),
    )
}
