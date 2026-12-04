package au.curatedtech.musictheorymaster.audio

import kotlin.math.abs
import kotlin.math.exp
import kotlin.math.pow
import kotlin.math.roundToInt

enum class RoughnessTimbreProfile(
    val id: String,
    val shortLabel: String,
    val label: String,
    val partialRatios: List<Double>,
    val partialAmps: List<Double>,
    val note: String,
) {
    HarmonicStrings(
        id = "harmonic",
        shortLabel = "Harmonic",
        label = "Harmonic Overtones (Strings / Winds)",
        partialRatios = listOf(1.0, 2.0, 3.0, 4.0, 5.0, 6.0),
        partialAmps = listOf(1.0, 0.72, 0.52, 0.38, 0.28, 0.20),
        note = "Integer partials produce sharp consonance valleys at P8 (1200c), P5 (702c), P4 (498c), and Just M3 (386c).",
    ),
    ClarinetOdd(
        id = "clarinet",
        shortLabel = "Clarinet Odd",
        label = "Odd-Harmonic Pipe (Clarinet / Square)",
        partialRatios = listOf(1.0, 3.0, 5.0, 7.0),
        partialAmps = listOf(1.0, 0.68, 0.45, 0.30),
        note = "Cylindrical bore suppresses 2f & 4f octaves, reshaping roughness around fifths and twelfths (1902c).",
    ),
    InharmonicBell(
        id = "bell",
        shortLabel = "Bell (Stretched)",
        label = "Inharmonic Metallophone (Stretched Partials)",
        partialRatios = listOf(1.0, 2.1, 3.25, 4.45, 5.75),
        partialAmps = listOf(1.0, 0.75, 0.55, 0.40, 0.26),
        note = "Stretched non-integer overtones warp sensory consonance minima away from standard 12-TET intervals (Sethares effect).",
    ),
}

data class RoughnessCurvePoint(
    val cents: Int,
    val rawRoughness: Double,
    val normalizedRoughness: Float,
)

data class RoughnessInspection(
    val cents: Int,
    val intervalTag: String,
    val normalizedRoughness: Float,
    val stabilityLabel: String,
    val auditionFrequenciesHz: List<Double>,
)

data class RoughnessQuizQuestion(
    val id: String,
    val prompt: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String,
)

object RoughnessAcousticsEngine {

    const val MIN_CENTS = 0
    const val MAX_CENTS = 1200
    const val STEP_CENTS = 25

    val quickJumpIntervals: List<Pair<Int, String>> = listOf(
        100 to "m2 (100c)",
        386 to "JI M3",
        500 to "P4 (500c)",
        600 to "TT (600c)",
        702 to "JI P5",
        1200 to "P8",
    )

    private fun intervalNameForCents(cents: Int): String = when {
        cents <= 15 -> "Unison"
        cents in 80..125 -> "Minor 2nd"
        cents in 180..225 -> "Major 2nd"
        cents in 285..325 -> "Minor 3rd"
        cents in 370..415 -> "Major 3rd"
        cents in 480..520 -> "Perfect 4th"
        cents in 580..620 -> "Tritone"
        cents in 685..720 -> "Perfect 5th"
        cents in 785..825 -> "Minor 6th"
        cents in 875..920 -> "Major 6th"
        cents in 980..1020 -> "Minor 7th"
        cents in 1075..1125 -> "Major 7th"
        cents >= 1185 -> "Octave (2:1)"
        else -> "${cents}c Dyad"
    }

    /** Plomp-Levelt (1965) / Sethares (1993) pairwise sensory dissonance in critical bandwidth units. */
    private fun pairRoughness(f1: Double, a1: Double, f2: Double, a2: Double): Double {
        val fMin = minOf(f1, f2)
        val fDiff = abs(f2 - f1)
        if (fMin <= 1.0 || fDiff < 1e-6) return 0.0
        val s = 0.24 / (0.021 * fMin + 19.0)
        val x = s * fDiff
        val amp = minOf(a1, a2)
        return (amp * (exp(-3.5 * x) - exp(-5.75 * x))).coerceAtLeast(0.0)
    }

    fun rawDyadRoughness(
        cents: Int,
        profile: RoughnessTimbreProfile,
        baseHz: Double = 261.63,
    ): Double {
        val safeCents = cents.coerceIn(MIN_CENTS, MAX_CENTS)
        val safeBase = baseHz.coerceIn(110.0, 880.0)
        val ratio = 2.0.pow(safeCents.toDouble() / 1200.0)
        val upperHz = safeBase * ratio

        val partials = mutableListOf<Pair<Double, Double>>()
        for (i in profile.partialRatios.indices) {
            partials += Pair(safeBase * profile.partialRatios[i], profile.partialAmps[i])
            partials += Pair(upperHz * profile.partialRatios[i], profile.partialAmps[i])
        }

        var sum = 0.0
        for (i in 0 until partials.size) {
            for (j in i + 1 until partials.size) {
                sum += pairRoughness(partials[i].first, partials[i].second, partials[j].first, partials[j].second)
            }
        }
        return sum
    }

    fun computeCurve(
        profile: RoughnessTimbreProfile,
        baseHz: Double = 261.63,
    ): List<RoughnessCurvePoint> {
        val rawPoints = (MIN_CENTS..MAX_CENTS step STEP_CENTS).map { c ->
            c to rawDyadRoughness(c, profile, baseHz)
        }
        val peak = (rawPoints.maxOfOrNull { it.second } ?: 1.0).coerceAtLeast(1e-6)
        return rawPoints.map { (c, raw) ->
            RoughnessCurvePoint(
                cents = c,
                rawRoughness = raw,
                normalizedRoughness = (raw / peak).toFloat().coerceIn(0f, 1f),
            )
        }
    }

    fun inspectInterval(
        cents: Int,
        profile: RoughnessTimbreProfile,
        baseHz: Double = 261.63,
    ): RoughnessInspection {
        val safeCents = cents.coerceIn(MIN_CENTS, MAX_CENTS)
        val curve = computeCurve(profile, baseHz)
        val peak = (curve.maxOfOrNull { it.rawRoughness } ?: 1.0).coerceAtLeast(1e-6)
        val currentRaw = rawDyadRoughness(safeCents, profile, baseHz)
        val norm = (currentRaw / peak).toFloat().coerceIn(0f, 1f)
        val stability = when {
            norm < 0.36f -> "Smooth Consonance Dip"
            norm < 0.62f -> "Moderate Tension"
            else -> "High Critical-Band Roughness"
        }

        val safeBase = baseHz.coerceIn(110.0, 880.0)
        val upperHz = safeBase * 2.0.pow(safeCents.toDouble() / 1200.0)
        val voiceCount = (PianoSynthesizer.MAX_CHORD_VOICES / 2).coerceAtLeast(2)
        val freqs = buildList {
            for (i in 0 until minOf(voiceCount, profile.partialRatios.size)) {
                add((safeBase * profile.partialRatios[i]).coerceIn(80.0, 3520.0))
                add((upperHz * profile.partialRatios[i]).coerceIn(80.0, 3520.0))
            }
        }.take(PianoSynthesizer.MAX_CHORD_VOICES)

        return RoughnessInspection(
            cents = safeCents,
            intervalTag = intervalNameForCents(safeCents),
            normalizedRoughness = norm,
            stabilityLabel = stability,
            auditionFrequenciesHz = freqs,
        )
    }

    val quizQuestions: List<RoughnessQuizQuestion> = listOf(
        RoughnessQuizQuestion(
            id = "rough_q1",
            prompt = "According to Plomp & Levelt (1965), what causes sensory dissonance ('roughness') between two steady sine tones?",
            options = listOf(
                "Partial interference within the inner ear's critical bandwidth (~20–35% of one critical band apart)",
                "A mathematical dislike of prime numbers by the brainstem",
                "Frequencies differing by more than two octaves",
                "Exact 1:1 phase alignment",
            ),
            correctIndex = 0,
            explanation = "When two partials sit close enough on the basilar membrane to vibrate the same auditory filter (~25% of a critical band), rapid unresolved beating creates sensory roughness.",
        ),
        RoughnessQuizQuestion(
            id = "rough_q2",
            prompt = "Why does the Perfect 5th (702 cents, 3:2 ratio) form a deep consonance valley on harmonic string/wind instruments?",
            options = listOf(
                "Its 2nd harmonic coincides identically with the tonic's 3rd harmonic (both 3f), avoiding beat clashes",
                "Neither note has any harmonics above the fundamental",
                "It sits at 50 Hz below human hearing",
                "Its partials collide inside every critical band",
            ),
            correctIndex = 0,
            explanation = "Alignment of low upper partials (3 × f1 = 2 × f2 = 3f) zeroes out rapid beat collisions, making the 3:2 fifth extraordinarily smooth.",
        ),
        RoughnessQuizQuestion(
            id = "rough_q3",
            prompt = "What happens to sensory consonance valleys if an instrument produces INHARMONIC (stretched) overtones like bells or metal bars?",
            options = listOf(
                "The deepest consonance minima shift away from 12-TET/Just ratios to match partial alignments (Sethares principle)",
                "12-tone equal temperament becomes even purer",
                "Every single interval has identical zero roughness",
                "Only minor seconds sound consonant",
            ),
            correctIndex = 0,
            explanation = "William Sethares proved consonance depends on matching timbre spectra to tuning: stretched-partial metallophones sound smoothest in non-octave or stretched scales like Slendro/Pelog.",
        ),
        RoughnessQuizQuestion(
            id = "rough_q4",
            prompt = "Why is a Major 2nd (200c) softer and smoother in bass registers when moved UP an octave, compared with playing C2–D2 tightly in the deep bass?",
            options = listOf(
                "Critical bandwidth narrows significantly less steeply than semitone frequency spacing drops in low registers",
                "Bass keys on a piano have no harmonics",
                "Low frequencies have zero beating",
                "Human ears cannot hear notes below middle C",
            ),
            correctIndex = 0,
            explanation = "In the bass (Low Interval Limits), semitones shrink to tiny ~3–15 Hz gaps well inside a ~90 Hz critical band, causing muddy beating that clears up when opened wider.",
        ),
        RoughnessQuizQuestion(
            id = "rough_q5",
            prompt = "Notice the Minor 2nd (100 cents) vs Octave (1200 cents) on the Harmonic Roughness Curve — where does roughness peak?",
            options = listOf("Around 50–150 cents (semitone to sub-minor-2nd region)", "At 1200 cents", "At 702 cents", "At 0 cents unison"),
            correctIndex = 0,
            explanation = "Unison (0c) and Octave (1200c) align partials cleanly (minimum roughness), whereas minor-2nd separation triggers maximal critical-band beating.",
        ),
        RoughnessQuizQuestion(
            id = "rough_q6",
            prompt = "How does a clarinet spectrum (predominantly ODD harmonics 1f, 3f, 5f, 7f) alter dyad beating compared with a full harmonic sawtooth/string spectrum?",
            options = listOf(
                "Omitting even harmonics (2f, 4f, 6f) reduces octave-partial beat clusters inside narrow intervals",
                "Odd harmonics prevent the fundamental from sounding",
                "Odd harmonics turn minor thirds into tritones",
                "Clarinets amplify 2f above 1f",
            ),
            correctIndex = 0,
            explanation = "Fewer intermediate even harmonics means fewer nearby partial pairs colliding across a given dyad, altering the depth and sharpness of intermediate curve dips.",
        ),
    )
}
