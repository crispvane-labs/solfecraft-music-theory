package au.curatedtech.musictheorymaster.model

import au.curatedtech.musictheorymaster.audio.ExpressiveNoteEvent
import au.curatedtech.musictheorymaster.midi.StandardMidiWriter
import kotlin.math.roundToInt

enum class GrooveVoiceRole(
    val shortCode: String,
    val label: String,
    val midiPitch: Int?,
    val gainScale: Double,
) {
    Accent("A", "Accent", 79, 1.15),
    Secondary("S", "Pulse", 72, 0.85),
    Ghost("G", "Sub", 64, 0.42),
    Rest("·", "Rest", null, 0.0),
    ;

    fun nextRole(): GrooveVoiceRole = when (this) {
        Accent -> Secondary
        Secondary -> Ghost
        Ghost -> Rest
        Rest -> Accent
    }
}

enum class AsymmetricGroovePreset(
    val id: String,
    val label: String,
    val meterText: String,
    val groupingText: String,
    val groupingSizes: List<Int>,
    val defaultSteps: List<GrooveVoiceRole>,
    val defaultBpm: Int,
    val culturalOrigin: String,
) {
    BalkanRachenitsa(
        id = "balkan_7_8",
        label = "Rachenitsa",
        meterText = "7/8",
        groupingText = "2+2+3",
        groupingSizes = listOf(2, 2, 3),
        defaultSteps = listOf(
            GrooveVoiceRole.Accent,
            GrooveVoiceRole.Ghost,
            GrooveVoiceRole.Secondary,
            GrooveVoiceRole.Ghost,
            GrooveVoiceRole.Secondary,
            GrooveVoiceRole.Ghost,
            GrooveVoiceRole.Ghost,
        ),
        defaultBpm = 132,
        culturalOrigin = "Bulgarian folk dance meter grouping Short–Short–Long (2+2+3).",
    ),
    TurkishAksak(
        id = "turkish_9_8",
        label = "Aksak 9/8",
        meterText = "9/8",
        groupingText = "2+2+2+3",
        groupingSizes = listOf(2, 2, 2, 3),
        defaultSteps = listOf(
            GrooveVoiceRole.Accent,
            GrooveVoiceRole.Ghost,
            GrooveVoiceRole.Secondary,
            GrooveVoiceRole.Ghost,
            GrooveVoiceRole.Secondary,
            GrooveVoiceRole.Ghost,
            GrooveVoiceRole.Secondary,
            GrooveVoiceRole.Ghost,
            GrooveVoiceRole.Ghost,
        ),
        defaultBpm = 136,
        culturalOrigin = "Turkish Karsilama asymmetric 'limping' groove extending the 4th group to 3.",
    ),
    BalkanKopanitsa(
        id = "kopanitsa_11_8",
        label = "Kopanitsa",
        meterText = "11/8",
        groupingText = "2+2+3+2+2",
        groupingSizes = listOf(2, 2, 3, 2, 2),
        defaultSteps = listOf(
            GrooveVoiceRole.Accent,
            GrooveVoiceRole.Ghost,
            GrooveVoiceRole.Secondary,
            GrooveVoiceRole.Ghost,
            GrooveVoiceRole.Secondary,
            GrooveVoiceRole.Ghost,
            GrooveVoiceRole.Ghost,
            GrooveVoiceRole.Secondary,
            GrooveVoiceRole.Ghost,
            GrooveVoiceRole.Secondary,
            GrooveVoiceRole.Ghost,
        ),
        defaultBpm = 144,
        culturalOrigin = "Bulgarian 11/8 chain dance anchoring a symmetric Long 3-group at the center.",
    ),
    TakeFive(
        id = "take_five_5_4",
        label = "5/4 (3+2)",
        meterText = "5/4",
        groupingText = "3+2",
        groupingSizes = listOf(3, 2),
        defaultSteps = listOf(
            GrooveVoiceRole.Accent,
            GrooveVoiceRole.Ghost,
            GrooveVoiceRole.Ghost,
            GrooveVoiceRole.Secondary,
            GrooveVoiceRole.Ghost,
        ),
        defaultBpm = 116,
        culturalOrigin = "Classic cool-jazz 5/4 ostinato contrasting a 3-beat head against a 2-beat tail.",
    ),
    SonClave32(
        id = "son_clave_32",
        label = "3-2 Son Clave",
        meterText = "4/4 (16)",
        groupingText = "3+3+4+2+4",
        groupingSizes = listOf(4, 4, 4, 4),
        defaultSteps = listOf(
            GrooveVoiceRole.Accent,
            GrooveVoiceRole.Rest,
            GrooveVoiceRole.Rest,
            GrooveVoiceRole.Secondary,
            GrooveVoiceRole.Rest,
            GrooveVoiceRole.Rest,
            GrooveVoiceRole.Accent,
            GrooveVoiceRole.Rest,
            GrooveVoiceRole.Rest,
            GrooveVoiceRole.Rest,
            GrooveVoiceRole.Secondary,
            GrooveVoiceRole.Rest,
            GrooveVoiceRole.Accent,
            GrooveVoiceRole.Rest,
            GrooveVoiceRole.Rest,
            GrooveVoiceRole.Rest,
        ),
        defaultBpm = 102,
        culturalOrigin = "Afro-Cuban 3-2 Son Clave: tresillo 3-side (steps 1, 4, 7) resolving into 2-side (11, 13).",
    ),
    RumbaClave23(
        id = "rumba_clave_23",
        label = "2-3 Rumba",
        meterText = "4/4 (16)",
        groupingText = "4+4+3+3+2",
        groupingSizes = listOf(4, 4, 4, 4),
        defaultSteps = listOf(
            GrooveVoiceRole.Rest,
            GrooveVoiceRole.Rest,
            GrooveVoiceRole.Accent,
            GrooveVoiceRole.Rest,
            GrooveVoiceRole.Secondary,
            GrooveVoiceRole.Rest,
            GrooveVoiceRole.Rest,
            GrooveVoiceRole.Rest,
            GrooveVoiceRole.Accent,
            GrooveVoiceRole.Rest,
            GrooveVoiceRole.Rest,
            GrooveVoiceRole.Secondary,
            GrooveVoiceRole.Rest,
            GrooveVoiceRole.Rest,
            GrooveVoiceRole.Rest,
            GrooveVoiceRole.Secondary,
        ),
        defaultBpm = 98,
        culturalOrigin = "2-3 Rumba Clave delaying the final three-side stroke by a 16th onto step 16.",
    ),
    WestAfricanBell(
        id = "west_african_12_8",
        label = "12/8 Bell",
        meterText = "12/8",
        groupingText = "2-2-1-2-2-2-1",
        groupingSizes = listOf(3, 3, 3, 3),
        defaultSteps = listOf(
            GrooveVoiceRole.Accent,
            GrooveVoiceRole.Rest,
            GrooveVoiceRole.Secondary,
            GrooveVoiceRole.Rest,
            GrooveVoiceRole.Secondary,
            GrooveVoiceRole.Accent,
            GrooveVoiceRole.Rest,
            GrooveVoiceRole.Secondary,
            GrooveVoiceRole.Rest,
            GrooveVoiceRole.Secondary,
            GrooveVoiceRole.Rest,
            GrooveVoiceRole.Accent,
        ),
        defaultBpm = 126,
        culturalOrigin = "Ewe/Yoruba 7-stroke asymmetric iron-bell timeline (2-2-1-2-2-2-1) over 12/8.",
    ),
}

data class AsymmetricGroovePattern(
    val preset: AsymmetricGroovePreset,
    val bpm: Int,
    val steps: List<GrooveVoiceRole>,
    val bars: Int = 2,
)

data class GrooveQuizQuestion(
    val id: String,
    val prompt: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String,
    val samplePreset: AsymmetricGroovePreset,
)

object AsymmetricGrooveEngine {

    const val MIN_BPM = 50
    const val MAX_BPM = 220
    const val MAX_STEPS = 16
    const val MAX_EVENTS = 64

    val quizQuestions: List<GrooveQuizQuestion> = listOf(
        GrooveQuizQuestion(
            id = "grv_q1",
            prompt = "A Bulgarian Rachenitsa (7/8) places its elongated 3-eighth group at the end of the measure. Which subdivision matches it?",
            options = listOf("2 + 2 + 3", "3 + 2 + 2", "2 + 3 + 2", "4 + 3"),
            correctIndex = 0,
            explanation = "Rachenitsa groups 7/8 as Short–Short–Long (2+2+3).",
            samplePreset = AsymmetricGroovePreset.BalkanRachenitsa,
        ),
        GrooveQuizQuestion(
            id = "grv_q2",
            prompt = "How does Turkish Aksak 9/8 differ from standard Classical compound 9/8 (3+3+3)?",
            options = listOf(
                "It groups as three 2s plus one 3 (2+2+2+3)",
                "It omits the downbeat entirely",
                "It turns into 4/4 swing",
                "It groups into nine equal triplets",
            ),
            correctIndex = 0,
            explanation = "Turkish Aksak 9/8 uses three short groups and a final long three-eighth group: 2+2+2+3.",
            samplePreset = AsymmetricGroovePreset.TurkishAksak,
        ),
        GrooveQuizQuestion(
            id = "grv_q3",
            prompt = "Where does Bulgarian Kopanitsa (11/8) place its 3-eighth Long beat?",
            options = listOf("Right in the middle (2+2+3+2+2)", "On beat 1 only (3+2+2+2+2)", "At the final beat (2+2+2+2+3)", "Alternating 4+7"),
            correctIndex = 0,
            explanation = "Kopanitsa is famous for its symmetric Short–Short–Long–Short–Short architecture (2+2+3+2+2).",
            samplePreset = AsymmetricGroovePreset.BalkanKopanitsa,
        ),
        GrooveQuizQuestion(
            id = "grv_q4",
            prompt = "In a 16-subdivision 3-2 Son Clave, which steps carry the first 3-side 'tresillo' bar?",
            options = listOf("Steps 1, 4, and 7 (3+3+4+...)", "Steps 1, 5, and 9", "Steps 2, 6, and 10", "Steps 1, 2, and 3"),
            correctIndex = 0,
            explanation = "The tresillo divides 8 subdivisions as 3+3+2 (steps 1, 4, 7 within a 16-step 2-bar clave).",
            samplePreset = AsymmetricGroovePreset.SonClave32,
        ),
        GrooveQuizQuestion(
            id = "grv_q5",
            prompt = "What is the standard West African 7-stroke iron-bell inter-onset pattern across 12/8?",
            options = listOf("2-2-1-2-2-2-1", "3-3-3-3", "2-2-2-2-2-2", "1-1-1-2-2-2-3"),
            correctIndex = 0,
            explanation = "The classic 12/8 gankogui/agogo bell timeline spaces its 7 strokes by 2-2-1-2-2-2-1 eighths.",
            samplePreset = AsymmetricGroovePreset.WestAfricanBell,
        ),
    )

    fun buildPattern(
        preset: AsymmetricGroovePreset,
        bpm: Int = preset.defaultBpm,
        bars: Int = 2,
    ): AsymmetricGroovePattern {
        val boundedSteps = preset.defaultSteps.take(MAX_STEPS)
        return AsymmetricGroovePattern(
            preset = preset,
            bpm = bpm.coerceIn(MIN_BPM, MAX_BPM),
            steps = boundedSteps,
            bars = bars.coerceIn(1, 2),
        )
    }

    fun toggleStepRole(
        pattern: AsymmetricGroovePattern,
        stepIndex: Int,
    ): AsymmetricGroovePattern {
        if (stepIndex !in pattern.steps.indices) return pattern
        val updated = pattern.steps.toMutableList()
        updated[stepIndex] = updated[stepIndex].nextRole()
        return pattern.copy(steps = updated)
    }

    fun stepDurationMs(bpm: Int): Int {
        val safeBpm = bpm.coerceIn(MIN_BPM, MAX_BPM)
        return ((60_000.0 / safeBpm) / 2.0).roundToInt().coerceIn(90, 600)
    }

    fun toExpressiveEvents(pattern: AsymmetricGroovePattern): List<ExpressiveNoteEvent> {
        val stepMs = stepDurationMs(pattern.bpm)
        val barsToPlay = pattern.bars.coerceIn(1, 2)
        val out = mutableListOf<ExpressiveNoteEvent>()
        val activeDur = (stepMs - 22).coerceIn(55, 560)
        val restGap = (stepMs - activeDur).coerceAtLeast(15)

        repeat(barsToPlay) {
            for (role in pattern.steps.take(MAX_STEPS)) {
                if (out.size >= MAX_EVENTS) break
                val pitch = role.midiPitch
                out.add(
                    ExpressiveNoteEvent(
                        midiNotes = if (pitch != null) listOf(pitch) else emptyList(),
                        durationMs = if (pitch != null) activeDur else stepMs,
                        gapMs = if (pitch != null) restGap else 0,
                        gainScale = role.gainScale,
                    ),
                )
            }
        }
        return out
    }

    fun exportMidi(pattern: AsymmetricGroovePattern): ByteArray {
        val barsToExport = pattern.bars.coerceIn(1, 2)
        val chords = buildList {
            repeat(barsToExport) {
                pattern.steps.take(MAX_STEPS).forEach { role ->
                    val p = role.midiPitch
                    add(if (p != null) listOf(p) else emptyList())
                }
            }
        }
        return StandardMidiWriter.encodeChordsToMidi(
            chords = chords,
            bpm = (pattern.bpm.coerceIn(MIN_BPM, MAX_BPM) * 2).coerceIn(80, 260),
            beatsPerChord = 1,
            velocity = 96,
            trackName = "Groove ${pattern.preset.label} ${pattern.preset.meterText}",
        )
    }
}
