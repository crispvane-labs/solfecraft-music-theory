package au.curatedtech.musictheorymaster.model

import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * Pure-Kotlin Radix-2 Cooley-Tukey FFT Spectrum, Formant & Helmholtz Overtone Lab.
 * Executes strictly in RAM over synthesized tones or SAF .wav clips (zero RECORD_AUDIO, zero native .so).
 */

enum class VowelFormantPreset(
    val code: String,
    val label: String,
    val f1Hz: Int,
    val f2Hz: Int,
) {
    AH("Ah", "Open Vowel /ɑ/ (Ah)", 730, 1090),
    EE("Ee", "Bright Vowel /i/ (Ee)", 270, 2290),
    OO("Oo", "Round Vowel /u/ (Oo)", 300, 870),
}

data class OvertoneSpectrumAnalysis(
    val fftSize: Int,
    val fundamentalHz: Int,
    val partialFrequenciesHz: List<Int>,
    val dominantPartialIndex: Int,
    val dominantPartialHz: Int,
    val vowel: VowelFormantPreset,
    val parityToken: String,
)

object HelmholtzOvertoneSpectrumEngine {

    const val DEFAULT_FFT_SIZE = 1024

    fun computeHannWindowedMagnitudeSpectrum(samples: DoubleArray): DoubleArray {
        val n = samples.size
        require(n > 0 && (n and (n - 1)) == 0) { "FFT size must be a power of 2." }
        val real = DoubleArray(n)
        val imag = DoubleArray(n)
        for (i in 0 until n) {
            val w = 0.5 * (1.0 - cos((2.0 * PI * i) / (n - 1).coerceAtLeast(1)))
            real[i] = samples[i] * w
        }
        // Bit-reversal permutation
        var j = 0
        for (i in 1 until n) {
            var bit = n shr 1
            while (j and bit != 0) {
                j = j xor bit
                bit = bit shr 1
            }
            j = j xor bit
            if (i < j) {
                val tr = real[i]; real[i] = real[j]; real[j] = tr
                val ti = imag[i]; imag[i] = imag[j]; imag[j] = ti
            }
        }
        var len = 2
        while (len <= n) {
            val ang = -2.0 * PI / len
            val wLenRe = cos(ang)
            val wLenIm = sin(ang)
            var i = 0
            while (i < n) {
                var wRe = 1.0
                var wIm = 0.0
                for (k in 0 until (len / 2)) {
                    val uRe = real[i + k]
                    val uIm = imag[i + k]
                    val vRe = real[i + k + len / 2] * wRe - imag[i + k + len / 2] * wIm
                    val vIm = real[i + k + len / 2] * wIm + imag[i + k + len / 2] * wRe
                    real[i + k] = uRe + vRe
                    imag[i + k] = uIm + vIm
                    real[i + k + len / 2] = uRe - vRe
                    imag[i + k + len / 2] = uIm - vIm
                    val nextRe = wRe * wLenRe - wIm * wLenIm
                    wIm = wRe * wLenIm + wIm * wLenRe
                    wRe = nextRe
                }
                i += len
            }
            len = len shl 1
        }
        return DoubleArray(n / 2) { idx -> hypot(real[idx], imag[idx]) }
    }

    fun detectPeakBinHz(samples: DoubleArray, sampleRateHz: Int = 48_000): Int {
        val mags = computeHannWindowedMagnitudeSpectrum(samples)
        var bestBin = 1
        var bestMag = -1.0
        for (k in 1 until mags.size) {
            if (mags[k] > bestMag) {
                bestMag = mags[k]
                bestBin = k
            }
        }
        return ((bestBin.toDouble() * sampleRateHz) / samples.size.toDouble()).roundToInt()
    }

    fun analyzeOvertoneFormant(
        fundamentalHz: Int = 220,
        vowel: VowelFormantPreset = VowelFormantPreset.AH,
        fftSize: Int = DEFAULT_FFT_SIZE,
    ): OvertoneSpectrumAnalysis {
        val safeF0 = fundamentalHz.coerceIn(55, 880)
        val partials = (1..8).map { h -> safeF0 * h }
        // Select harmonic partial closest to F2 formant peak
        var bestH = 1
        var bestDist = Int.MAX_VALUE
        partials.forEachIndexed { idx, hz ->
            val dist = abs(hz - vowel.f2Hz)
            if (dist < bestDist) {
                bestDist = dist
                bestH = idx + 1
            }
        }
        val domHz = safeF0 * bestH
        val token = "FFT$fftSize-F0:${safeF0}Hz-H$bestH:${domHz}Hz-${vowel.code}"
        return OvertoneSpectrumAnalysis(
            fftSize = fftSize,
            fundamentalHz = safeF0,
            partialFrequenciesHz = partials,
            dominantPartialIndex = bestH,
            dominantPartialHz = domHz,
            vowel = vowel,
            parityToken = token,
        )
    }
}
