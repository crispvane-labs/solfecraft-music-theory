package au.curatedtech.musictheorymaster.audio

import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.math.sin

enum class TimbrePreset(
    val id: String,
    val label: String,
    val weights: List<Double>,
    val acousticNote: String,
) {
    PureSine(
        id = "pure_sine",
        label = "Pure Sine",
        weights = listOf(1.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0),
        acousticNote = "Fundamental H1 only — pure tuning-fork tone without upper partials.",
    ),
    ClarinetOdd(
        id = "clarinet_odd",
        label = "Clarinet Odd",
        weights = listOf(1.0, 0.0, 0.72, 0.0, 0.45, 0.0, 0.25, 0.0),
        acousticNote = "Stopped cylindrical pipe emphasizes odd harmonics H1, H3, H5, H7.",
    ),
    BowedSaw(
        id = "bowed_saw",
        label = "Bowed Saw",
        weights = listOf(1.0, 0.50, 0.33, 0.25, 0.20, 0.17, 0.14, 0.12),
        acousticNote = "1/n harmonic rolloff yields rich bowed-string and brass sawtooth brightness.",
    ),
    HollowSquare(
        id = "hollow_square",
        label = "Hollow Square",
        weights = listOf(1.0, 0.0, 0.33, 0.0, 0.20, 0.0, 0.14, 0.0),
        acousticNote = "1/n over odd partials creates classic woody hollow square timbre.",
    ),
    WarmBrass(
        id = "warm_brass",
        label = "Warm Brass",
        weights = listOf(0.80, 1.0, 0.85, 0.65, 0.48, 0.30, 0.18, 0.10),
        acousticNote = "Strong H2–H4 formant resonance models conical-bore French horn warmth.",
    ),
    OrganDrawbar(
        id = "organ_drawbar",
        label = "Organ Drawbar",
        weights = listOf(1.0, 0.80, 0.60, 0.80, 0.0, 0.50, 0.0, 0.60),
        acousticNote = "Hammond/pipe registration pairing octave flutes and bright 8th-harmonic brilliance.",
    ),
}

object SpectralTimbreEngine {

    const val HARMONIC_COUNT = 8
    const val MIN_FUNDAMENTAL_HZ = 65.0
    const val MAX_FUNDAMENTAL_HZ = 1046.5
    const val MIN_DURATION_MS = 200
    const val MAX_DURATION_MS = 2_500

    val basePitchOptions: List<Pair<String, Double>> = listOf(
        "C3 (131 Hz)" to 130.8128,
        "A3 (220 Hz)" to 220.0,
        "C4 (262 Hz)" to 261.6256,
        "G4 (392 Hz)" to 391.9954,
        "A4 (440 Hz)" to 440.0,
    )

    fun safeFundamentalHz(rawHz: Double): Double =
        if (rawHz.isFinite()) rawHz.coerceIn(MIN_FUNDAMENTAL_HZ, MAX_FUNDAMENTAL_HZ) else 261.6256

    fun sanitizeWeights(weights: List<Double>): List<Double> {
        val clean = List(HARMONIC_COUNT) { idx ->
            val v = weights.getOrElse(idx) { 0.0 }
            if (v.isFinite()) v.coerceIn(0.0, 1.0) else 0.0
        }
        return if (clean.all { it <= 0.0 }) listOf(1.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0) else clean
    }

    fun brightnessCentroid(weights: List<Double>): Double {
        val clean = sanitizeWeights(weights)
        val total = clean.sum()
        if (!total.isFinite() || total <= 0.0) return 1.0
        var weightedSum = 0.0
        for (i in clean.indices) {
            weightedSum += (i + 1).toDouble() * clean[i]
        }
        val centroid = weightedSum / total
        return if (centroid.isFinite()) centroid.coerceIn(1.0, HARMONIC_COUNT.toDouble()) else 1.0
    }

    fun sampleWaveformCycle(
        weights: List<Double>,
        sampleCount: Int = 96,
    ): List<Float> {
        val clean = sanitizeWeights(weights)
        val n = sampleCount.coerceIn(16, 256)
        val raw = DoubleArray(n)
        var maxAbs = 0.0
        for (i in 0 until n) {
            val phase = (2.0 * PI * i.toDouble()) / n.toDouble()
            var y = 0.0
            for (h in clean.indices) {
                val w = clean[h]
                if (w > 0.0) y += w * sin((h + 1) * phase)
            }
            raw[i] = y
            if (abs(y) > maxAbs) maxAbs = abs(y)
        }
        val scale = if (maxAbs > 1e-6 && maxAbs.isFinite()) 1.0 / maxAbs else 1.0
        return raw.map { (it * scale).toFloat().coerceIn(-1f, 1f) }
    }

    fun partialFrequenciesForAudition(
        fundamentalHz: Double,
        weights: List<Double>,
        concertA4Hz: Int = 440,
    ): List<Double> {
        val cleanA4Scale = concertA4Hz.coerceIn(415, 466) / 440.0
        val fund = safeFundamentalHz(fundamentalHz * cleanA4Scale)
        val clean = sanitizeWeights(weights)
        return buildList {
            for (h in clean.indices) {
                if (clean[h] >= 0.08) {
                    val hz = fund * (h + 1).toDouble()
                    if (hz.isFinite() && hz in 27.5..4186.0) {
                        add(hz)
                    }
                }
            }
        }.ifEmpty { listOf(fund) }
    }

    fun synthesizeAdditivePcm16(
        fundamentalHz: Double,
        weights: List<Double>,
        durationMs: Int = 1_100,
        sampleRate: Int = SafeWavExporter.SAMPLE_RATE,
    ): ShortArray {
        val fund = safeFundamentalHz(fundamentalHz)
        val clean = sanitizeWeights(weights)
        val safeDurMs = durationMs.coerceIn(MIN_DURATION_MS, MAX_DURATION_MS)
        val safeSr = sampleRate.coerceIn(8_000, 48_000)
        val totalSamples = ((safeSr.toLong() * safeDurMs.toLong()) / 1000L).toInt().coerceIn(256, safeSr * 3)
        val nyquistLimit = safeSr * 0.45

        val activePartials = buildList {
            for (h in clean.indices) {
                val amp = clean[h]
                val freq = fund * (h + 1).toDouble()
                if (amp > 0.0 && freq < nyquistLimit) {
                    add((h + 1) to amp)
                }
            }
        }.ifEmpty { listOf(1 to 1.0) }

        val buffer = DoubleArray(totalSamples)
        var peak = 0.0
        val fadeSamples = ((safeSr * 15L) / 1000L).toInt().coerceIn(1, totalSamples / 4)

        for (i in 0 until totalSamples) {
            val t = i.toDouble() / safeSr.toDouble()
            var sample = 0.0
            for ((harmonicIndex, amp) in activePartials) {
                sample += amp * sin(2.0 * PI * fund * harmonicIndex * t)
            }
            val env = when {
                i < fadeSamples -> i.toDouble() / fadeSamples.toDouble()
                i >= totalSamples - fadeSamples -> (totalSamples - 1 - i).toDouble() / fadeSamples.toDouble()
                else -> 1.0
            }
            val shaped = sample * env
            buffer[i] = shaped
            if (abs(shaped) > peak) peak = abs(shaped)
        }

        val scale = if (peak > 1e-6 && peak.isFinite()) (Short.MAX_VALUE * 0.85) / peak else 0.0
        return ShortArray(totalSamples) { i ->
            (buffer[i] * scale).roundToInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
    }

    fun exportWav(
        fundamentalHz: Double,
        weights: List<Double>,
        durationMs: Int = 1_100,
    ): Result<ByteArray> {
        val pcm = synthesizeAdditivePcm16(fundamentalHz, weights, durationMs, SafeWavExporter.SAMPLE_RATE)
        return SafeWavExporter.encodePcm16ToWav(pcm, SafeWavExporter.SAMPLE_RATE)
    }
}
