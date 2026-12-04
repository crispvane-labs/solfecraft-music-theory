package au.curatedtech.musictheorymaster.model

import au.curatedtech.musictheorymaster.audio.ExpressiveNoteEvent
import au.curatedtech.musictheorymaster.midi.StandardMidiWriter
import kotlin.math.roundToInt

enum class HemiolaPlaybackMode(val label: String) {
    DualLanes("Dual Lanes"),
    MetricOnly("Metric Pulse"),
    CrossOnly("Cross Accent"),
}

enum class HemiolaPreset(
    val id: String,
    val label: String,
    val meterLabel: String,
    val formula: String,
    val totalSteps: Int,
    val metricAccents: Set<Int>,
    val crossAccents: Set<Int>,
    val defaultBpm: Int,
    val explanation: String,
) {
    BaroqueHemiola3_4(
        id = "baroque_3_4",
        label = "Baroque Hemiola",
        meterLabel = "3/4 vs 3/2",
        formula = "3 bars-in-2 (Beats 1, 3, 5 across 6 pulses)",
        totalSteps = 6,
        metricAccents = setOf(0, 3),
        crossAccents = setOf(0, 2, 4),
        defaultBpm = 108,
        explanation = "Groups two 3/4 measures (6 beats total) as three broad 2-beat steps (1–2 | 3–4 | 5–6) before a cadence.",
    ),
    CompoundHemiola6_8(
        id = "compound_6_8",
        label = "Compound 6/8↔3/4",
        meterLabel = "6/8 vs 3/4",
        formula = "2+2+2 against 3+3",
        totalSteps = 6,
        metricAccents = setOf(0, 3),
        crossAccents = setOf(0, 2, 4),
        defaultBpm = 120,
        explanation = "Shifts Bernstein's 'America' pattern smoothly between two compound dotted quarters and three duple quarters.",
    ),
    CrossAccent4_3(
        id = "cross_4_3",
        label = "4-Over-3 Grid",
        meterLabel = "4:3 Cycle",
        formula = "Steps {0,4,8} against {0,3,6,9}",
        totalSteps = 12,
        metricAccents = setOf(0, 4, 8),
        crossAccents = setOf(0, 3, 6, 9),
        defaultBpm = 112,
        explanation = "Twelve-subdivision LCM grid contrasting triple main pulses against four evenly spaced cross-accents.",
    ),
    LatinAnticipation(
        id = "latin_anticipation",
        label = "And-of-4 Bass",
        meterLabel = "4/4 Push",
        formula = "Anticipates step 7/15 into downbeat",
        totalSteps = 8,
        metricAccents = setOf(0, 2, 4, 6),
        crossAccents = setOf(0, 3, 7),
        defaultBpm = 104,
        explanation = "Afro-Cuban & salsa harmonic anticipation pushing beat 1 forward onto the final eighth subdivision (step 8).",
    ),
    BackbeatDisplacement(
        id = "backbeat_shift",
        label = "Shifted 16th Push",
        meterLabel = "4/4 Displaced",
        formula = "Cross-accents on 2nd 16ths",
        totalSteps = 8,
        metricAccents = setOf(0, 2, 4, 6),
        crossAccents = setOf(1, 3, 5, 7),
        defaultBpm = 96,
        explanation = "Metric displacement shifting every accent half a beat off the conductor's click for syncopated funk poise.",
    ),
}

data class HemiolaQuizQuestion(
    val id: String,
    val prompt: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String,
    val preset: HemiolaPreset,
)

object HemiolaSyncopationEngine {

    const val MIN_BPM = 55
    const val MAX_BPM = 180
    const val MAX_EVENTS = 64

    val quizQuestions: List<HemiolaQuizQuestion> = listOf(
        HemiolaQuizQuestion(
            id = "hm_q1",
            prompt = "A standard 6/8 against 3/4 hemiola regroups 6 eighth notes from 3+3 into what pattern?",
            options = listOf("2 + 2 + 2 (Three duple pulses)", "4 + 2", "5 + 1", "1 + 5"),
            correctIndex = 0,
            explanation = "Compound 6/8 has 2 main beats of 3 eighths; hemiola superimposes 3 beats of 2 eighths (2+2+2).",
            preset = HemiolaPreset.CompoundHemiola6_8,
        ),
        HemiolaQuizQuestion(
            id = "hm_q2",
            prompt = "In a two-bar Baroque hemiola across 3/4 time (beats 1–2–3 | 4–5–6), on which beats do the broad 3/2 accents land?",
            options = listOf("Beats 1, 3, and 5", "Beats 2, 4, and 6", "Beats 1, 4, and 6", "Beats 1 and 4 only"),
            correctIndex = 0,
            explanation = "Six quarter beats split evenly into three two-beat groups beginning on 1, 3, and 5.",
            preset = HemiolaPreset.BaroqueHemiola3_4,
        ),
        HemiolaQuizQuestion(
            id = "hm_q3",
            prompt = "How many uniform subdivisions are required per cycle to align a clean 4:3 cross-accent grid?",
            options = listOf("12 subdivisions (LCM of 4 and 3)", "7 subdivisions", "10 subdivisions", "16 subdivisions"),
            correctIndex = 0,
            explanation = "LCM(4, 3) = 12: metric accents fall every 4 steps (0, 4, 8) and cross-accents every 3 steps (0, 3, 6, 9).",
            preset = HemiolaPreset.CrossAccent4_3,
        ),
        HemiolaQuizQuestion(
            id = "hm_q4",
            prompt = "Where does an Afro-Cuban harmonic 'anticipation' strike instead of waiting for beat 1 of the new measure?",
            options = listOf("On the final offbeat eighth ('and of 4')", "Halfway through beat 2", "After beat 1 arrives", "Only during rests"),
            correctIndex = 0,
            explanation = "Latin bass anticipation arrives an eighth-note early on the 'and' of beat 4, propelling forward momentum.",
            preset = HemiolaPreset.LatinAnticipation,
        ),
    )

    fun stepDurationMs(bpm: Int): Int {
        val safeBpm = bpm.coerceIn(MIN_BPM, MAX_BPM)
        return ((60_000.0 / safeBpm) / 2.0).roundToInt().coerceIn(95, 580)
    }

    fun toExpressiveEvents(
        preset: HemiolaPreset,
        bpm: Int = preset.defaultBpm,
        mode: HemiolaPlaybackMode = HemiolaPlaybackMode.DualLanes,
        cycles: Int = 2,
    ): List<ExpressiveNoteEvent> {
        val stepMs = stepDurationMs(bpm)
        val activeMs = (stepMs - 20).coerceIn(55, 540)
        val gapMs = (stepMs - activeMs).coerceAtLeast(15)
        val out = mutableListOf<ExpressiveNoteEvent>()
        val safeCycles = cycles.coerceIn(1, 3)

        repeat(safeCycles) {
            for (step in 0 until preset.totalSteps) {
                if (out.size >= MAX_EVENTS) break
                val isMetric = step in preset.metricAccents && mode != HemiolaPlaybackMode.CrossOnly
                val isCross = step in preset.crossAccents && mode != HemiolaPlaybackMode.MetricOnly
                val pitches = buildList {
                    if (isMetric) add(60)
                    if (isCross) add(76)
                }
                val gain = when {
                    isMetric && isCross -> 1.15
                    isCross -> 0.92
                    isMetric -> 0.80
                    else -> 0.25
                }
                out.add(
                    ExpressiveNoteEvent(
                        midiNotes = if (pitches.isNotEmpty()) pitches else listOf(48),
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
        preset: HemiolaPreset,
        bpm: Int = preset.defaultBpm,
    ): ByteArray {
        val chords = buildList {
            repeat(2) {
                for (step in 0 until preset.totalSteps) {
                    val m = step in preset.metricAccents
                    val c = step in preset.crossAccents
                    val notes = buildList {
                        if (m) add(60)
                        if (c) add(76)
                    }.ifEmpty { listOf(48) }
                    add(notes)
                }
            }
        }
        return StandardMidiWriter.encodeChordsToMidi(
            chords = chords,
            bpm = (bpm.coerceIn(MIN_BPM, MAX_BPM) * 2).coerceIn(90, 260),
            beatsPerChord = 1,
            trackName = "Hemiola ${preset.label}",
        )
    }
}
