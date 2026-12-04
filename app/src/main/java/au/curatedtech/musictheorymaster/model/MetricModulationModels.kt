package au.curatedtech.musictheorymaster.model

import au.curatedtech.musictheorymaster.audio.ExpressiveNoteEvent
import kotlin.math.roundToInt

data class MetricModulationPreset(
    val id: String,
    val label: String,
    val shortLabel: String,
    val equation: String,
    val sourceMeter: String,
    val targetMeter: String,
    val numerator: Int,
    val denominator: Int,
    val sourceBeatsPerBar: Int,
    val targetBeatsPerBar: Int,
    val summary: String,
)

data class MetricModulationQuizQuestion(
    val id: String,
    val prompt: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String,
)

/**
 * Pure-Kotlin metric modulation calculator, 64-event bounded transition generator,
 * and conservatory tuplet equivalence exam bank.
 */
object MetricModulationEngine {

    const val MIN_BPM = 30
    const val MAX_BPM = 260
    const val MAX_EVENTS = 64

    val presets: List<MetricModulationPreset> = listOf(
        MetricModulationPreset(
            id = "mod_dotted_to_quarter",
            label = "Dotted Quarter = New Quarter",
            shortLabel = "♩. = ♩",
            equation = "Old Dotted-Quarter (1.5 beats) = New Quarter (×2/3 BPM)",
            sourceMeter = "4/4",
            targetMeter = "4/4 (broad)",
            numerator = 2,
            denominator = 3,
            sourceBeatsPerBar = 4,
            targetBeatsPerBar = 4,
            summary = "Bridges from common time into a spacious tempo one-third slower using dotted-quarter equivalence.",
        ),
        MetricModulationPreset(
            id = "mod_quarter_to_dotted",
            label = "Quarter = New Dotted Quarter",
            shortLabel = "♩ = ♩.",
            equation = "Old Beat = New Dotted-Quarter → Subdivision Beat (×3/2 BPM)",
            sourceMeter = "3/4",
            targetMeter = "6/8 → 3/4",
            numerator = 3,
            denominator = 2,
            sourceBeatsPerBar = 3,
            targetBeatsPerBar = 3,
            summary = "Accelerates into 3/2 proportion by pivoting eighths across triple and compound meters.",
        ),
        MetricModulationPreset(
            id = "mod_triplet_to_sixteenth",
            label = "Triplet Eighth = New Sixteenth",
            shortLabel = "Triplet = ♬",
            equation = "3-per-beat Triplet = 4-per-beat Sixteenth (×4/3 BPM)",
            sourceMeter = "4/4",
            targetMeter = "4/4 (bright)",
            numerator = 4,
            denominator = 3,
            sourceBeatsPerBar = 4,
            targetBeatsPerBar = 4,
            summary = "Classic Elliott Carter modulation accelerating pulse speed seamlessly by 33%.",
        ),
        MetricModulationPreset(
            id = "mod_quintuplet_shift",
            label = "5:4 Quintuplet Metric Pivot",
            shortLabel = "5:4 Tuplet",
            equation = "Quintuplet Subdivision Becomes New Duple Grouping (×5/4 BPM)",
            sourceMeter = "4/4",
            targetMeter = "4/4 (+25%)",
            numerator = 5,
            denominator = 4,
            sourceBeatsPerBar = 4,
            targetBeatsPerBar = 4,
            summary = "Steps pulse energy forward by 25% using five-in-the-time-of-four subdivisions.",
        ),
        MetricModulationPreset(
            id = "mod_quarter_triplet_back",
            label = "Quarter Triplet = New Quarter",
            shortLabel = "3:4 Broader",
            equation = "3 Quarter Triplets over 2 Beats Become New Beats (×3/4 BPM)",
            sourceMeter = "4/4",
            targetMeter = "3/4",
            numerator = 3,
            denominator = 4,
            sourceBeatsPerBar = 4,
            targetBeatsPerBar = 3,
            summary = "Steps back by 25% using 4:3 cross-rhythm grouping before stabilizing in triple time.",
        ),
    )

    val quizQuestions: List<MetricModulationQuizQuestion> = listOf(
        MetricModulationQuizQuestion(
            id = "mm_q1",
            prompt = "In 4/4 at ♩ = 120 BPM, you modulate so that the old dotted-quarter (♩.) becomes the new quarter (♩). What is the new BPM?",
            options = listOf("80 BPM", "180 BPM", "90 BPM", "60 BPM"),
            correctIndex = 0,
            explanation = "Dotted quarter lasts 3 eighths while quarter lasts 2 eighths → 120 × (2 / 3) = 80 BPM.",
        ),
        MetricModulationQuizQuestion(
            id = "mm_q2",
            prompt = "At ♩ = 90 BPM, an eighth-note triplet (3 per beat) becomes the new sixteenth pulse (4 per beat). What is the new quarter tempo?",
            options = listOf("120 BPM", "67 BPM", "135 BPM", "105 BPM"),
            correctIndex = 0,
            explanation = "Speed ratio 4 / 3 boosts the quarter pulse from 90 BPM → 90 × (4 / 3) = 120 BPM.",
        ),
        MetricModulationQuizQuestion(
            id = "mm_q3",
            prompt = "Which tempo change corresponds to pivoting 3 beats of 3/4 into 2 compound beats of 6/8 while keeping eighths constant (l'istesso ♪)?",
            options = listOf(
                "New dotted-quarter tempo becomes 80 BPM when ♪ = 240 (3/4 ♩ = 120 → 6/8 ♩. = 80)",
                "Tempo triples immediately to 360 BPM",
                "Bar duration shrinks by a factor of five",
                "Quarter rests become whole notes",
            ),
            correctIndex = 0,
            explanation = "With constant eighth = 240 BPM, 3 eighths per dotted-quarter yield 80 BPM (240 / 3) vs 120 BPM (240 / 2).",
        ),
        MetricModulationQuizQuestion(
            id = "mm_q4",
            prompt = "At ♩ = 96 BPM, a 5:4 quintuplet subdivision shifts so four of the new faster pulses equal the old beat ratio (×5/4). New tempo?",
            options = listOf("120 BPM", "77 BPM", "144 BPM", "108 BPM"),
            correctIndex = 0,
            explanation = "96 × (5 / 4) = 120 BPM.",
        ),
        MetricModulationQuizQuestion(
            id = "mm_q5",
            prompt = "What defines a true metric modulation vs. an ordinary accelerando?",
            options = listOf(
                "An exact rhythmic note-value or tuplet duration remains mathematically invariant across the barline",
                "Gradually turning a metronome knob by ear over 16 measures",
                "Adding a sharp key signature at the coda",
                "Playing staccato instead of legato",
            ),
            correctIndex = 0,
            explanation = "Metric modulation preserves an exact rhythmic duration as the pivot between old and new meters/tempos.",
        ),
        MetricModulationQuizQuestion(
            id = "mm_q6",
            prompt = "At ♩ = 120 BPM, a quarter-note triplet (3:2 over two beats) becomes three ordinary quarter beats (×3/4). What is the new tempo?",
            options = listOf("90 BPM", "160 BPM", "80 BPM", "140 BPM"),
            correctIndex = 0,
            explanation = "120 × (3 / 4) = 90 BPM.",
        ),
    )

    fun presetById(id: String): MetricModulationPreset =
        presets.firstOrNull { it.id == id } ?: presets.first()

    fun computeTargetBpm(
        sourceBpm: Int,
        numerator: Int,
        denominator: Int,
    ): Int {
        val safeSource = sourceBpm.coerceIn(MIN_BPM, MAX_BPM)
        if (denominator <= 0 || numerator <= 0) return safeSource
        val ratio = numerator.toDouble() / denominator.toDouble()
        if (!ratio.isFinite()) return safeSource
        return (safeSource.toDouble() * ratio).roundToInt().coerceIn(MIN_BPM, MAX_BPM)
    }

    fun buildTransitionEvents(
        preset: MetricModulationPreset,
        sourceBpm: Int,
        targetOnly: Boolean = false,
    ): List<ExpressiveNoteEvent> {
        val safeSource = sourceBpm.coerceIn(MIN_BPM, MAX_BPM)
        val targetBpm = computeTargetBpm(safeSource, preset.numerator, preset.denominator)
        val sourceStepMs = (60_000.0 / safeSource).roundToInt().coerceIn(180, 1_800)
        val targetStepMs = (60_000.0 / targetBpm).roundToInt().coerceIn(180, 1_800)

        val out = mutableListOf<ExpressiveNoteEvent>()
        if (!targetOnly) {
            repeat(2) {
                for (beat in 0 until preset.sourceBeatsPerBar.coerceIn(2, 6)) {
                    if (out.size >= MAX_EVENTS) break
                    val isDownbeat = beat == 0
                    val dur = (sourceStepMs - 20).coerceIn(55, 1_800)
                    out.add(
                        ExpressiveNoteEvent(
                            midiNotes = listOf(if (isDownbeat) 76 else 69),
                            durationMs = dur,
                            gapMs = 20,
                            gainScale = if (isDownbeat) 1.08 else 0.78,
                        ),
                    )
                }
            }
        }
        repeat(2) {
            for (beat in 0 until preset.targetBeatsPerBar.coerceIn(2, 6)) {
                if (out.size >= MAX_EVENTS) break
                val isDownbeat = beat == 0
                val dur = (targetStepMs - 20).coerceIn(55, 1_800)
                out.add(
                    ExpressiveNoteEvent(
                        midiNotes = listOf(if (isDownbeat) 79 else 71),
                        durationMs = dur,
                        gapMs = 20,
                        gainScale = if (isDownbeat) 1.10 else 0.80,
                    ),
                )
            }
        }
        return out.take(MAX_EVENTS)
    }
}
