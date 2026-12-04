package au.curatedtech.musictheorymaster.model

import kotlin.math.abs

enum class PianoPedalTechnique(
    val id: String,
    val shortLabel: String,
    val label: String,
    val timingRule: String,
    val profilePoints: List<Float>, // 0f (up) .. 1f (full damper press) across 12 timeline steps
    val description: String,
) {
    SyncopatedLegato(
        id = "pedal_syncopated",
        shortLabel = "Syncopated",
        label = "Syncopated Legato Pedal (After-Attack Clear)",
        timingRule = "Lift right AT new key attack → re-depress immediately after.",
        profilePoints = listOf(0.95f, 0.95f, 0.1f, 0.95f, 0.95f, 0.1f, 0.95f, 0.95f, 0.1f, 0.95f, 0.95f, 0.8f),
        description = "Eliminates dead air between chord changes while flushing low bass clashes the instant new harmony speaks.",
    ),
    SostenutoDrone(
        id = "pedal_sostenuto",
        shortLabel = "Sostenuto",
        label = "Sostenuto Middle Pedal (Selective Bass Catch)",
        timingRule = "Strike bass anchor → engage middle pedal → release hands freely.",
        profilePoints = listOf(1.0f, 1.0f, 1.0f, 1.0f, 1.0f, 1.0f, 1.0f, 1.0f, 1.0f, 1.0f, 1.0f, 1.0f),
        description = "Keeps only dampers already raised (low organ-point bass) open while upper melodies stay dry and crisp!",
    ),
    DirectRhythmic(
        id = "pedal_direct",
        shortLabel = "Direct Beat",
        label = "Direct Rhythmic Pedal (Simultaneous Lift & Press)",
        timingRule = "Depress ON beat 1 → lift cleanly before weak beat cutoff.",
        profilePoints = listOf(0.9f, 0.9f, 0.0f, 0.9f, 0.9f, 0.0f, 0.9f, 0.9f, 0.0f, 0.9f, 0.0f, 0.0f),
        description = "Punctuates Classical Haydn/Mozart waltzes and marches with crisp daylight before chord changes.",
    ),
    HalfPedalClear(
        id = "pedal_half",
        shortLabel = "Half-Pedal",
        label = "Half-Pedal Flutter Clearing (Bass Decay Control)",
        timingRule = "Brief 35–50% shallow damper touch trims heavy bass rumble.",
        profilePoints = listOf(0.9f, 0.45f, 0.8f, 0.9f, 0.4f, 0.78f, 0.9f, 0.45f, 0.8f, 0.9f, 0.5f, 0.8f),
        description = "Heavy long bass strings require deeper felt travel to silence quickly; quick flutter keeps high shimmer ringing!",
    ),
    UnaCordaColor(
        id = "pedal_una_corda",
        shortLabel = "Una Corda",
        label = "Una Corda Shift + Syncopated Damper",
        timingRule = "Left pedal shifts hammer action onto softer felt + 2 strings.",
        profilePoints = listOf(0.65f, 0.65f, 0.08f, 0.65f, 0.65f, 0.08f, 0.65f, 0.65f, 0.08f, 0.65f, 0.65f, 0.6f),
        description = "Dims attack transients in Romantic and Debussy nocturnes, letting chromatic harmonies dissolve smoothly.",
    ),
}

enum class PedalHarmonicScenario(
    val id: String,
    val shortLabel: String,
    val label: String,
    val cleanChords: List<List<Int>>,
    val isDroneCompatible: Boolean,
    val note: String,
) {
    DiatonicItoV(
        id = "scen_diatonic",
        shortLabel = "I→ii→V7→I",
        label = "C → Dm7 → G7 → C (Moving Bass)",
        cleanChords = listOf(
            listOf(48, 60, 64, 67),
            listOf(50, 60, 65, 69),
            listOf(43, 59, 62, 65),
            listOf(48, 60, 64, 67),
        ),
        isDroneCompatible = false,
        note = "Adjacent step bass C2→D2/G1 creates muddy M2 clusters unless damper resets directly on every chord change.",
    ),
    ChromaticMediantShift(
        id = "scen_mediant",
        shortLabel = "Cmaj7→E♭maj7",
        label = "Cmaj7 → E♭maj7 → A♭maj7 → G7",
        cleanChords = listOf(
            listOf(48, 64, 67, 71),
            listOf(51, 67, 70, 74),
            listOf(44, 60, 67, 72),
            listOf(43, 59, 65, 71),
        ),
        isDroneCompatible = false,
        note = "B♮→B♭ and E♮→E♭ cross-relations clash violently if old dampers overlap into E♭maj7.",
    ),
    PedalPointBassDrone(
        id = "scen_drone",
        shortLabel = "C Bass Drone",
        label = "C2 Drone + Fmaj7 → D7 → G7 → C",
        cleanChords = listOf(
            listOf(36, 65, 69, 72, 76),
            listOf(36, 62, 66, 69, 72),
            listOf(36, 62, 65, 67, 71),
            listOf(36, 60, 64, 67, 72),
        ),
        isDroneCompatible = true,
        note = "Low C2 remains cleanly sustained by middle Sostenuto pedal while RH triads clear cleanly overhead.",
    ),
    DebussyBellWash(
        id = "scen_wash",
        shortLabel = "Pentatonic Wash",
        label = "Whole-Tone / 5th Color Wash",
        cleanChords = listOf(
            listOf(46, 60, 65, 70),
            listOf(53, 62, 67, 74),
            listOf(50, 64, 69, 76),
            listOf(48, 60, 67, 72),
        ),
        isDroneCompatible = false,
        note = "Open quintal spacing resists mud better than close triads, inviting warm half-pedal Impressionist decay.",
    ),
}

data class PianoPedalingAudit(
    val technique: PianoPedalTechnique,
    val scenario: PedalHarmonicScenario,
    val semitoneClashCount: Int,
    val clarityBadge: String,
    val diagnosticSummary: String,
)

data class PianoPedalingQuizQuestion(
    val prompt: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String,
)

/**
 * Pure-Kotlin Piano Syncopated Damper, Sostenuto & Harmonic Blur Analyzer.
 * Bounds generated clean and blurred audio sequences strictly within `MIDI 36..84` (`<= 12` events).
 */
object PianoPedalingEngine {

    const val MIN_MIDI = 36
    const val MAX_MIDI = 84

    fun analyze(
        technique: PianoPedalTechnique,
        scenario: PedalHarmonicScenario,
    ): PianoPedalingAudit {
        // Compute natural adjacent harmonic friction across chord changes
        val chords = scenario.cleanChords
        var semitonePairs = 0
        for (i in 1 until chords.size) {
            val prevPcs = chords[i - 1].map { it % 12 }.toSet()
            val currPcs = chords[i].map { it % 12 }.toSet()
            for (p in prevPcs) {
                for (c in currPcs) {
                    val d = abs(p - c)
                    if (d == 1 || d == 11) semitonePairs += 1
                }
            }
        }

        val effectiveBlur = when (technique) {
            PianoPedalTechnique.SyncopatedLegato,
            PianoPedalTechnique.DirectRhythmic,
            PianoPedalTechnique.UnaCordaColor -> 0
            PianoPedalTechnique.HalfPedalClear -> (semitonePairs / 3).coerceAtLeast(if (semitonePairs > 0) 1 else 0)
            PianoPedalTechnique.SostenutoDrone -> if (scenario.isDroneCompatible) 0 else semitonePairs
        }

        val badge = when {
            technique == PianoPedalTechnique.SostenutoDrone && scenario.isDroneCompatible -> "Drone Locked ✓"
            effectiveBlur == 0 -> "Clean Change ✓"
            effectiveBlur <= 2 -> "Warm Blur ($effectiveBlur)"
            else -> "Muddy Clash ($effectiveBlur)"
        }

        val diagnostic = when {
            technique == PianoPedalTechnique.SostenutoDrone && scenario.isDroneCompatible ->
                "Middle Sostenuto locks C2 cleanly while upper harmonies articulate blur-free."
            technique == PianoPedalTechnique.SostenutoDrone ->
                "Moving bass progression clashes against a locked Sostenuto hold ($semitonePairs semitone rubs); use Syncopated Legato instead."
            technique == PianoPedalTechnique.SyncopatedLegato ->
                "Syncopated release right on the new key attack keeps legato seamless with zero bass smear."
            technique == PianoPedalTechnique.HalfPedalClear ->
                "Shallow half-pedal flutter trims low bass muddy harmonics while preserving high shimmer ($effectiveBlur residual)."
            else -> "${technique.timingRule} ${scenario.note}"
        }

        return PianoPedalingAudit(
            technique = technique,
            scenario = scenario,
            semitoneClashCount = effectiveBlur,
            clarityBadge = badge,
            diagnosticSummary = diagnostic,
        )
    }

    fun buildCleanDemoChords(scenario: PedalHarmonicScenario): List<List<Int>> =
        scenario.cleanChords.map { ch -> ch.map { it.coerceIn(MIN_MIDI, MAX_MIDI) }.distinct().sorted() }

    fun buildBlurredDemoChords(scenario: PedalHarmonicScenario): List<List<Int>> {
        val raw = scenario.cleanChords
        return raw.mapIndexed { idx, chord ->
            if (idx == 0) {
                chord.map { it.coerceIn(MIN_MIDI, MAX_MIDI) }.distinct().sorted()
            } else {
                // Bleed the previous chord's bass & inner tone directly into the current chord to illustrate blur
                val bledPrev = raw[idx - 1].take(2)
                (bledPrev + chord).map { it.coerceIn(MIN_MIDI, MAX_MIDI) }.distinct().sorted().take(6)
            }
        }
    }

    val quizQuestions: List<PianoPedalingQuizQuestion> = listOf(
        PianoPedalingQuizQuestion(
            prompt = "When executing true 'Syncopated Legato Pedaling' across a chord change, when do your foot and fingers move?",
            options = listOf(
                "Fingers strike the new chord precisely AS the foot lifts to damp the old chord, then immediately re-depress while fingers hold",
                "Foot lifts two full beats before the fingers play",
                "Foot stays locked down across all barlines forever",
                "Left soft pedal lifts instead of the right damper pedal",
            ),
            correctIndex = 0,
            explanation = "Changing the pedal a fraction of a beat AFTER the new fingers strike overlaps legato seamlessly without smearing old bass tones into the new chord.",
        ),
        PianoPedalingQuizQuestion(
            prompt = "How does the middle 'Sostenuto' pedal on a grand piano work mechanically?",
            options = listOf(
                "It catches and sustains ONLY the keys/dampers already held down at the instant you press the pedal—subsequent notes dry normally",
                "It acts identically to the right damper pedal for all keys",
                "It drops an acoustic felt strip over all hammers",
                "It transposes low bass notes down an octave",
            ),
            correctIndex = 0,
            explanation = "By latching onto raised dampers only, Sostenuto holds low organ-point bass drones while upper staccato passages stay crystal clear!",
        ),
        PianoPedalingQuizQuestion(
            prompt = "Why do heavy bass registers clutter piano resonance far faster than treble melodies when damper pedal isn't cleared?",
            options = listOf(
                "Dense low overtones create beating semitone/whole-tone clashes that overwhelm delicate upper harmonies",
                "Treble strings lack felt dampers cleanly",
                "Low strings decay faster than piccolo treble strings",
                "Bass keys cannot sustain with damper pedal down",
            ),
            correctIndex = 0,
            explanation = "Low fundamentals produce slow, powerful overtone clusters down near the critical band limit—requiring swift bass-clearing lifts.",
        ),
        PianoPedalingQuizQuestion(
            prompt = "What is 'Half-Pedaling' (or flutter pedaling) primarily used to achieve in Romantic & Impressionist repertoire?",
            options = listOf(
                "Lightly kissing treble/bass strings with dampers to scrub heavy bass rumble while allowing delicate upper resonance to bloom",
                "Pressing two pedals completely with one foot",
                "Silencing every string instantaneously like staccato",
                "Shifting the action right for extra volume",
            ),
            correctIndex = 0,
            explanation = "Because thicker bass strings carry higher inertia and larger oscillation, a shallow half-lift dims low mud before upper strings lose their glow!",
        ),
        PianoPedalingQuizQuestion(
            prompt = "How does the left 'Una Corda' (soft) pedal alter grand piano timbre apart from sheer softness?",
            options = listOf(
                "It shifts hammers sideways to strike fewer strings with softer unused hammer felt edges, mellowing harsh upper transients",
                "It detunes every string up a quarter-tone",
                "It stops all harmonics above 500 Hz",
                "It locks only the lowest octave of keys",
            ),
            correctIndex = 0,
            explanation = "Striking 2 strings (or grooved fresh felt edge) softens bright overtone transients, producing an unmistakable veiled nocturnal color.",
        ),
        PianoPedalingQuizQuestion(
            prompt = "When should pianists avoid continuous syncopated legato pedal and switch to crisp 'Direct' or completely dry finger legato?",
            options = listOf(
                "During brisk Bach counterpoint, Classical alberti basses, and stepwise bass passages where overlapping blurs melodic clarity",
                "On slow Chopin nocturnes over sustained arpeggiated basses",
                "On pedal-point organ chorales",
                "Never—damper pedal should always stay held through scales",
            ),
            correctIndex = 0,
            explanation = "Clean finger legato preserves linear counterpoint and articulation contrasts in Classical and Baroque textures without muddy smearing.",
        ),
    )
}
