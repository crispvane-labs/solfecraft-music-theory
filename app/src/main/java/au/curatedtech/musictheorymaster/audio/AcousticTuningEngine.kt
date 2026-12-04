package au.curatedtech.musictheorymaster.audio

import kotlin.math.abs
import kotlin.math.pow

enum class PureTuningInterval(
    val id: String,
    val label: String,
    val shortLabel: String,
    val num: Int,
    val den: Int,
    val ratioLabel: String,
    val theoryNote: String,
) {
    Unison(
        id = "unison",
        label = "Pure Unison",
        shortLabel = "1:1 Unison",
        num = 1,
        den = 1,
        ratioLabel = "1:1",
        theoryNote = "Identical fundamental frequencies eliminate all beating.",
    ),
    Octave(
        id = "octave",
        label = "Pure Octave",
        shortLabel = "2:1 Octave",
        num = 2,
        den = 1,
        ratioLabel = "2:1",
        theoryNote = "Aligns the 1st overtone of the lower tone with the upper fundamental.",
    ),
    PerfectFifth(
        id = "p5",
        label = "Just Perfect 5th",
        shortLabel = "3:2 5th",
        num = 3,
        den = 2,
        ratioLabel = "3:2",
        theoryNote = "Matches bass 3rd harmonic against upper 2nd harmonic (~2¢ wider than 12-TET).",
    ),
    PerfectFourth(
        id = "p4",
        label = "Just Perfect 4th",
        shortLabel = "4:3 4th",
        num = 4,
        den = 3,
        ratioLabel = "4:3",
        theoryNote = "Matches bass 4th harmonic cleanly against upper 3rd harmonic.",
    ),
    MajorThird(
        id = "maj3",
        label = "Just Major 3rd",
        shortLabel = "5:4 Maj 3rd",
        num = 5,
        den = 4,
        ratioLabel = "5:4",
        theoryNote = "Beatless pure Major 3rd (~13.7¢ narrower than 12-TET piano).",
    ),
    MinorThird(
        id = "min3",
        label = "Just Minor 3rd",
        shortLabel = "6:5 Min 3rd",
        num = 6,
        den = 5,
        ratioLabel = "6:5",
        theoryNote = "Stabilizes the 6th and 5th harmonic coincidence without roughness.",
    ),
}

data class TuningChallenge(
    val index: Int,
    val interval: PureTuningInterval,
    val rootMidi: Int,
    val initialDetuneCents: Double,
)

data class TuningEvaluation(
    val errorCents: Double,
    val beatRateHz: Double,
    val tier: String,
    val passed: Boolean,
    val gold: Boolean,
    val feedback: String,
)

/**
 * Pure-Kotlin synthetic Just-Intonation dyad & acoustic beat-rate trainer (zero microphone needed).
 */
object AcousticTuningEngine {

    const val MIN_CENTS = -50.0
    const val MAX_CENTS = 50.0
    const val GOLD_TOLERANCE_CENTS = 3.0
    const val PASS_TOLERANCE_CENTS = 8.0

    private val challengeRoots = listOf(60, 62, 65, 67, 64, 60)
    private val initialOffsets = listOf(+24.0, -28.0, +19.0, -22.0, +32.0, -16.0)

    private fun safeA4(concertA4Hz: Double): Double =
        if (concertA4Hz.isFinite()) {
            PianoSynthesizer.clampConcertA4Hz(concertA4Hz)
        } else {
            PianoSynthesizer.DEFAULT_CONCERT_A4_HZ
        }

    fun rootFreqHz(
        rootMidi: Int,
        concertA4Hz: Double = PianoSynthesizer.DEFAULT_CONCERT_A4_HZ,
    ): Double {
        val safeRoot = rootMidi.coerceIn(48, 72)
        return PianoSynthesizer.midiToFrequency(safeRoot, safeA4(concertA4Hz)).coerceIn(20.0, 8_000.0)
    }

    fun pureTargetFreqHz(
        rootMidi: Int,
        interval: PureTuningInterval,
        concertA4Hz: Double = PianoSynthesizer.DEFAULT_CONCERT_A4_HZ,
    ): Double {
        val rootHz = rootFreqHz(rootMidi, concertA4Hz)
        val target = rootHz * (interval.num.toDouble() / interval.den.toDouble().coerceAtLeast(1.0))
        return if (target.isFinite()) target.coerceIn(20.0, 8_000.0) else rootHz
    }

    fun detunedFreqHz(
        pureFreqHz: Double,
        centsOffset: Double,
    ): Double {
        val safePure = if (pureFreqHz.isFinite()) pureFreqHz.coerceIn(20.0, 8_000.0) else 440.0
        val safeCents = if (centsOffset.isFinite()) centsOffset.coerceIn(MIN_CENTS, MAX_CENTS) else 0.0
        val f = safePure * 2.0.pow(safeCents / 1200.0)
        return if (f.isFinite()) f.coerceIn(20.0, 8_000.0) else safePure
    }

    fun dyadFrequenciesHz(
        rootMidi: Int,
        interval: PureTuningInterval,
        centsOffset: Double,
        concertA4Hz: Double = PianoSynthesizer.DEFAULT_CONCERT_A4_HZ,
    ): List<Double> {
        val lower = rootFreqHz(rootMidi, concertA4Hz)
        val pureUpper = pureTargetFreqHz(rootMidi, interval, concertA4Hz)
        val upper = detunedFreqHz(pureUpper, centsOffset)
        return listOf(lower, upper)
    }

    fun beatRateHz(
        rootMidi: Int,
        interval: PureTuningInterval,
        centsOffset: Double,
        concertA4Hz: Double = PianoSynthesizer.DEFAULT_CONCERT_A4_HZ,
    ): Double {
        val rootHz = rootFreqHz(rootMidi, concertA4Hz)
        val pureUpper = pureTargetFreqHz(rootMidi, interval, concertA4Hz)
        val detunedUpper = detunedFreqHz(pureUpper, centsOffset)
        val raw = abs(interval.den.toDouble() * detunedUpper - interval.num.toDouble() * rootHz)
        return if (raw.isFinite()) raw.coerceIn(0.0, 200.0) else 0.0
    }

    fun challengeForIndex(index: Int): TuningChallenge {
        val entries = PureTuningInterval.entries
        val safeIdx = ((index % entries.size) + entries.size) % entries.size
        return TuningChallenge(
            index = safeIdx,
            interval = entries[safeIdx],
            rootMidi = challengeRoots[safeIdx % challengeRoots.size],
            initialDetuneCents = initialOffsets[safeIdx % initialOffsets.size],
        )
    }

    fun evaluateTuning(
        rootMidi: Int,
        interval: PureTuningInterval,
        centsOffset: Double,
        concertA4Hz: Double = PianoSynthesizer.DEFAULT_CONCERT_A4_HZ,
    ): TuningEvaluation {
        val safeCents = if (centsOffset.isFinite()) centsOffset.coerceIn(MIN_CENTS, MAX_CENTS) else 0.0
        val absErr = abs(safeCents)
        val beats = beatRateHz(rootMidi, interval, safeCents, concertA4Hz)
        val gold = absErr <= GOLD_TOLERANCE_CENTS
        val passed = absErr <= PASS_TOLERANCE_CENTS
        val tier = when {
            gold -> "Beatless Gold (±3¢)"
            passed -> "In Tune (±8¢)"
            else -> "Beats Heard (>8¢)"
        }
        val roundedBeats = String.format(java.util.Locale.US, "%.2f", beats)
        val feedback = when {
            gold -> "Pure ${interval.ratioLabel} lock! Beat rate $roundedBeats Hz (+15 XP)."
            passed -> "Clean alignment ($roundedBeats Hz beats, ±${absErr.toInt()}¢) (+10 XP)."
            else -> "Hear pulsing ($roundedBeats Hz). Slide gently toward 0¢ until beats vanish."
        }
        return TuningEvaluation(
            errorCents = safeCents,
            beatRateHz = beats,
            tier = tier,
            passed = passed,
            gold = gold,
            feedback = feedback,
        )
    }
}
