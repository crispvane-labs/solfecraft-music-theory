package au.curatedtech.musictheorymaster.audio

import kotlin.math.ln
import kotlin.math.roundToInt

data class HarmonicPartial(
    val harmonicNumber: Int,
    val frequencyHz: Double,
    val nearestMidi: Int,
    val noteLabel: String,
    val centOffsetFrom12Tet: Double,
    val ratioLabel: String,
)

data class OvertonesQuizQuestion(
    val id: String,
    val prompt: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String,
)

object HarmonicSeriesEngine {

    const val MAX_HARMONICS = 16

    val fundamentalOptions: List<Pair<String, Int>> = listOf(
        "C2" to 36,
        "F2" to 41,
        "G2" to 43,
        "A2" to 45,
    )

    private val noteNames = listOf("C", "C♯", "D", "E♭", "E", "F", "F♯", "G", "A♭", "A", "B♭", "B")

    private val partialRatios = listOf(
        "1:1", "2:1", "3:1", "4:1",
        "5:1", "6:1", "7:1", "8:1",
        "9:1", "10:1", "11:1", "12:1",
        "13:1", "14:1", "15:1", "16:1",
    )

    val quizQuestions: List<OvertonesQuizQuestion> = listOf(
        OvertonesQuizQuestion(
            id = "oq_5th_partial",
            prompt = "How far flat is the natural 5th harmonic (pure 5:4 major 3rd) compared to 12-TET piano tuning?",
            options = listOf("-13.7¢ flat", "+13.7¢ sharp", "-31.2¢ flat", "Exact 0.0¢"),
            correctIndex = 0,
            explanation = "5:4 measures 386.3¢ vs. 400.0¢ in 12-TET — 13.7¢ flatter for a completely beatless major 3rd.",
        ),
        OvertonesQuizQuestion(
            id = "oq_7th_partial",
            prompt = "Why do barbershop quartets and brass players lower the chordal 7th compared to equal temperament?",
            options = listOf(
                "The natural 7th harmonic (7:4) sits -31.2¢ flatter than 12-TET",
                "The 7th harmonic sits +24¢ sharp",
                "It sits exactly an octave above the 3rd",
                "Equal temperament eliminates all harmonic partials",
            ),
            correctIndex = 0,
            explanation = "The septimal 7th harmonic resonates cleanly at -31.2¢ relative to a piano's minor 7th.",
        ),
        OvertonesQuizQuestion(
            id = "oq_odd_clarinet",
            prompt = "Which acoustic spectrum characterizes a cylindrical closed-pipe clarinet sound?",
            options = listOf(
                "Strongly emphasizing odd harmonics (1, 3, 5, 7...)",
                "Only even harmonics (2, 4, 6, 8...)",
                "A pure 1st harmonic with zero overtones",
                "Inharmonic metallic cluster above partial 12",
            ),
            correctIndex = 0,
            explanation = "Closed-open cylindrical bores suppress even partials and emphasize odd harmonics.",
        ),
        OvertonesQuizQuestion(
            id = "oq_11th_partial",
            prompt = "Which partial famously falls nearly halfway between F and F♯ (+51¢ sharp of P4, -49¢ flat of A45/#4)?",
            options = listOf("3rd harmonic", "6th harmonic", "9th harmonic", "11th harmonic"),
            correctIndex = 3,
            explanation = "The 11th overtone (Alphorn Fa) sits between equal-tempered scale degree 4 and ♯4.",
        ),
        OvertonesQuizQuestion(
            id = "oq_p5_ratio",
            prompt = "Between which two consecutive overtones does the pure 3:2 Perfect Fifth first appear?",
            options = listOf("1st & 2nd", "2nd & 3rd", "3rd & 4th", "4th & 5th"),
            correctIndex = 1,
            explanation = "Partial 2 (octave) to partial 3 (octave + fifth) gives the pure 3:2 Perfect Fifth (+2.0¢).",
        ),
    )

    fun computeSeries(
        fundamentalMidi: Int,
        concertA4Hz: Double = PianoSynthesizer.DEFAULT_CONCERT_A4_HZ,
        count: Int = MAX_HARMONICS,
    ): List<HarmonicPartial> {
        val safeMidi = fundamentalMidi.coerceIn(24, 60)
        val safeA4 = if (concertA4Hz.isFinite()) {
            PianoSynthesizer.clampConcertA4Hz(concertA4Hz)
        } else {
            PianoSynthesizer.DEFAULT_CONCERT_A4_HZ
        }
        val safeCount = count.coerceIn(1, MAX_HARMONICS)
        val f1 = PianoSynthesizer.midiToFrequency(safeMidi, safeA4)

        return (1..safeCount).map { n ->
            val rawHz = (f1 * n.toDouble()).coerceIn(20.0, 8_000.0)
            val floatMidi = safeMidi.toDouble() + 12.0 * (ln(n.toDouble()) / ln(2.0))
            val nearest = floatMidi.roundToInt().coerceIn(0, 127)
            val eqHz = PianoSynthesizer.midiToFrequency(nearest, safeA4)
            val cents = (1200.0 * (ln(rawHz / eqHz) / ln(2.0))).coerceIn(-60.0, 60.0)
            val pc = ((nearest % 12) + 12) % 12
            val octave = (nearest / 12) - 1
            HarmonicPartial(
                harmonicNumber = n,
                frequencyHz = rawHz,
                nearestMidi = nearest,
                noteLabel = "${noteNames[pc]}$octave",
                centOffsetFrom12Tet = cents,
                ratioLabel = partialRatios.getOrElse(n - 1) { "$n:1" },
            )
        }
    }

    fun activeFrequencies(
        series: List<HarmonicPartial>,
        enabledNumbers: Set<Int>,
    ): List<Double> = series
        .filter { it.harmonicNumber in enabledNumbers }
        .sortedBy { it.harmonicNumber }
        .take(PianoSynthesizer.MAX_CHORD_VOICES)
        .map { it.frequencyHz.coerceIn(20.0, 8_000.0) }
}
