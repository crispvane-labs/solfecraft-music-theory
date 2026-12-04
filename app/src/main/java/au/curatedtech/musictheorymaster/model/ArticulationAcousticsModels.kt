package au.curatedtech.musictheorymaster.model

import au.curatedtech.musictheorymaster.audio.ExpressiveNoteEvent
import kotlin.math.exp
import kotlin.math.roundToInt

enum class ArticulationStyle(
    val id: String,
    val shortLabel: String,
    val label: String,
    val symbolTag: String,
    val gateFraction: Double,
    val initialGainScale: Double,
    val decayRate: Double,
    val familyLabel: String,
    val description: String,
) {
    Legato(
        id = "legato",
        shortLabel = "Legato",
        label = "Legato (Slurred)",
        symbolTag = "100% gate",
        gateFraction = 1.00,
        initialGainScale = 0.86,
        decayRate = 0.25,
        familyLabel = "Duration",
        description = "Smooth connected key/bow connection where each pitch holds virtually until the next onset.",
    ),
    Tenuto(
        id = "tenuto",
        shortLabel = "Tenuto",
        label = "Tenuto (—)",
        symbolTag = "95% weight",
        gateFraction = 0.95,
        initialGainScale = 0.94,
        decayRate = 0.18,
        familyLabel = "Duration",
        description = "Full breadth with a subtle re-articulated pulse holding ~95% of beat value.",
    ),
    Portato(
        id = "portato",
        shortLabel = "Portato",
        label = "Portato / Louré",
        symbolTag = "75% pulsed",
        gateFraction = 0.75,
        initialGainScale = 0.82,
        decayRate = 0.45,
        familyLabel = "Bowing",
        description = "Gently pulsed sigh-like separation carried smoothly inside a single bow stroke or pedal touch.",
    ),
    Staccato(
        id = "staccato",
        shortLabel = "Staccato",
        label = "Staccato (•)",
        symbolTag = "42% crisp",
        gateFraction = 0.42,
        initialGainScale = 0.90,
        decayRate = 1.2,
        familyLabel = "Duration",
        description = "Detached articulation lasting roughly half the beat, leaving a crisp pocket of silence.",
    ),
    Staccatissimo(
        id = "staccatissimo",
        shortLabel = "Staccatiss.",
        label = "Staccatissimo (▼)",
        symbolTag = "22% needle",
        gateFraction = 0.22,
        initialGainScale = 0.96,
        decayRate = 2.4,
        familyLabel = "Duration",
        description = "Ultra-short wedge stroke (~20% of rhythmic value) maximizing pointed transient snap.",
    ),
    Marcato(
        id = "marcato",
        shortLabel = "Marcato",
        label = "Marcato (∧)",
        symbolTag = "68% accent",
        gateFraction = 0.68,
        initialGainScale = 1.00,
        decayRate = 1.6,
        familyLabel = "Dynamics",
        description = "Hammered dynamic accent (~1.3x transient peak) paired with clear separation between strokes.",
    ),
    Sforzando(
        id = "sfz",
        shortLabel = "sfz",
        label = "Sforzando (sfz)",
        symbolTag = "85% peak",
        gateFraction = 0.85,
        initialGainScale = 1.00,
        decayRate = 2.9,
        familyLabel = "Dynamics",
        description = "Explosive sharp initial attack tapering immediately into a softer resonant bloom.",
    ),
    Spiccato(
        id = "spiccato",
        shortLabel = "Spiccato",
        label = "Spiccato (Off-String)",
        symbolTag = "30% bounce",
        gateFraction = 0.30,
        initialGainScale = 0.90,
        decayRate = 1.9,
        familyLabel = "Bowing",
        description = "Springing bow bounce off the string for crisp Baroque/Classical scherzo lightness.",
    ),
    Martele(
        id = "martele",
        shortLabel = "Martelé",
        label = "Martelé (Hammered Bow)",
        symbolTag = "60% bite",
        gateFraction = 0.60,
        initialGainScale = 0.98,
        decayRate = 1.5,
        familyLabel = "Bowing",
        description = "Clean string bite released instantaneously so every stroke begins with crisp consonant crunch.",
    ),
}

data class ArticulationQuizQuestion(
    val id: String,
    val prompt: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String,
)

object ArticulationAcousticsEngine {

    const val MIN_BPM = 48
    const val MAX_BPM = 180
    private val PHRASE_MIDIS = listOf(60, 62, 64, 67, 69, 67, 64, 60)

    fun buildPhraseEvents(
        style: ArticulationStyle,
        bpm: Int = 104,
    ): List<ExpressiveNoteEvent> {
        val safeBpm = bpm.coerceIn(MIN_BPM, MAX_BPM)
        val beatMs = (60_000.0 / safeBpm.toDouble()).roundToInt()
        val soundingMs = (beatMs * style.gateFraction).roundToInt().coerceIn(35, beatMs)
        val silenceMs = (beatMs - soundingMs).coerceAtLeast(10)
        return PHRASE_MIDIS.mapIndexed { idx, midi ->
            val accentScale = if (idx == 0 || idx == 4) {
                style.initialGainScale
            } else {
                (style.initialGainScale * 0.88).coerceIn(0.45, 1.0)
            }
            ExpressiveNoteEvent(
                midiNotes = listOf(midi),
                durationMs = soundingMs,
                gapMs = silenceMs,
                gainScale = accentScale,
            )
        }
    }

    fun envelopeSamples(
        style: ArticulationStyle,
        points: Int = 32,
    ): List<Float> {
        val safePoints = points.coerceIn(8, 64)
        return List(safePoints) { i ->
            val t = i.toDouble() / (safePoints - 1).toDouble()
            if (t > style.gateFraction) {
                0f
            } else {
                val rel = t / style.gateFraction.coerceAtLeast(0.05)
                val attack = if (rel < 0.08) rel / 0.08 else 1.0
                val decay = exp(-style.decayRate * rel)
                val release = if (rel > 0.90) ((1.0 - rel) / 0.10).coerceIn(0.0, 1.0) else 1.0
                (style.initialGainScale * attack * decay * release).toFloat().coerceIn(0f, 1f)
            }
        }
    }

    fun timingSummary(style: ArticulationStyle, bpm: Int): String {
        val safeBpm = bpm.coerceIn(MIN_BPM, MAX_BPM)
        val beatMs = (60_000.0 / safeBpm.toDouble()).roundToInt()
        val gateMs = (beatMs * style.gateFraction).roundToInt().coerceIn(35, beatMs)
        val restMs = (beatMs - gateMs).coerceAtLeast(0)
        return "Beat ${beatMs}ms · Sounding ${gateMs}ms (${(style.gateFraction * 100).roundToInt()}%) · Gap ${restMs}ms"
    }

    val quizQuestions: List<ArticulationQuizQuestion> = listOf(
        ArticulationQuizQuestion(
            id = "art_q1",
            prompt = "Which articulation detaches notes most sharply, typically shortening sounding duration to ~20–25% of the written value?",
            options = listOf("Staccatissimo (wedge ▼)", "Tenuto (—)", "Legato slur", "Portato"),
            correctIndex = 0,
            explanation = "Staccatissimo cuts sounding gate length roughly in half relative to regular staccato, yielding needle-short separation.",
        ),
        ArticulationQuizQuestion(
            id = "art_q2",
            prompt = "What physical technique produces Spiccato on bowed strings (violin/viola/cello)?",
            options = listOf(
                "Controlled wrist/bow elasticity bouncing lightly off the string between each stroke",
                "Keeping heavy full-hair contact smoothly connected across slurs",
                "Playing right on top of the bridge continuously",
                "Plucking with the left hand",
            ),
            correctIndex = 0,
            explanation = "Spiccato uses the natural spring near the balance point of the bow to hop cleanly off the string.",
        ),
        ArticulationQuizQuestion(
            id = "art_q3",
            prompt = "How does Sforzando (sfz) differ acoustically from simple Tenuto?",
            options = listOf(
                "Sudden intense initial attack followed rapidly by decay/subsidence",
                "Soft gradual swell toward the end of the bar",
                "Zero initial transient with half gate length",
                "Automatic upward transposition",
            ),
            correctIndex = 0,
            explanation = "sfz ('forcing suddenly') delivers an explosive onset transient then immediately relaxes in amplitude.",
        ),
        ArticulationQuizQuestion(
            id = "art_q4",
            prompt = "What does Portato (slurred staccato dots under a single slur) communicate to wind or string players?",
            options = listOf(
                "Softly pulsed gentle separation inside one breath/bow direction (~70–80% gate)",
                "Aggressive hammered silence gaps",
                "Continuous seamless legato with zero pulse",
                "Tremolo as fast as possible",
            ),
            correctIndex = 0,
            explanation = "Portato (also called louré) gently re-pulses each note under a slur without breaking the overarching phrasing arc.",
        ),
        ArticulationQuizQuestion(
            id = "art_q5",
            prompt = "At 120 BPM (500ms per quarter note), approximately how long does a classic Staccato note (~42% gate) actually sound?",
            options = listOf("~210 ms followed by ~290 ms rest gap", "500 ms continuous", "~40 ms only", "950 ms sustain"),
            correctIndex = 0,
            explanation = "42% of 500ms is 210ms sounding followed by 290ms acoustic decay/silence before the next onset.",
        ),
        ArticulationQuizQuestion(
            id = "art_q6",
            prompt = "Which French bowing term means 'hammered' — catching the string firmly with bow weight before releasing swiftly?",
            options = listOf("Martelé", "Détaché smooth", "Sul tasto flautando", "Col legno tratto"),
            correctIndex = 0,
            explanation = "Martelé builds static friction at the string before instant bow acceleration creates a crisp consonant bite.",
        ),
    )
}
