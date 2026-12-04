package au.curatedtech.musictheorymaster.model

import kotlin.math.ln
import kotlin.math.roundToInt

/**
 * Pure-Kotlin Monophonic Vocal & Instrumental YIN/CMNDF Pitch Monitor & Vocal-Range Transposer.
 * Operates strictly on local RAM PCM frames (SAF .wav clips or reference test buffers); zero android.* imports.
 */

enum class VocalRegister(val label: String, val comfortLowMidi: Int, val comfortHighMidi: Int) {
    BASS("Bass", 40, 62),
    BARITONE("Baritone", 45, 67),
    TENOR("Tenor", 48, 69),
    ALTO("Alto", 53, 76),
    MEZZO("Mezzo", 57, 79),
    SOPRANO("Soprano", 60, 84),
}

data class PitchMonitorReading(
    val frequencyHz: Int,
    val nearestMidi: Int,
    val register: VocalRegister,
    val transposeOffsetSemitones: Int,
    val parityToken: String,
)

object MonophonicPitchYinEngine {

    fun classifyVocalRegister(lowestMidi: Int, highestMidi: Int): VocalRegister {
        val mid = (lowestMidi.coerceIn(36, 90) + highestMidi.coerceIn(36, 90)) / 2
        return when {
            mid <= 51 -> VocalRegister.BASS
            mid <= 56 -> VocalRegister.BARITONE
            mid <= 61 -> VocalRegister.TENOR
            mid <= 66 -> VocalRegister.ALTO
            mid <= 70 -> VocalRegister.MEZZO
            else -> VocalRegister.SOPRANO
        }
    }

    fun hzToNearestMidi(hz: Double, a4Hz: Double = 440.0): Int {
        if (!hz.isFinite() || hz <= 20.0) return 60
        return (69.0 + 12.0 * (ln(hz / a4Hz) / ln(2.0))).roundToInt().coerceIn(21, 108)
    }

    fun analyzePeriod(
        sampleRate: Int = 48_000,
        periodSamples: Int = 109,
        lowestMidi: Int = 48,
        highestMidi: Int = 69,
    ): PitchMonitorReading {
        val sr = sampleRate.coerceIn(8_000, 96_000)
        val period = periodSamples.coerceIn(16, 4096)
        val hzRounded = (sr + period / 2) / period
        val midi = hzToNearestMidi(hzRounded.toDouble())
        val register = classifyVocalRegister(lowestMidi, highestMidi)
        val centerMidi = (register.comfortLowMidi + register.comfortHighMidi) / 2
        val shift = (centerMidi - 60).coerceIn(-12, 12)
        return PitchMonitorReading(
            frequencyHz = hzRounded,
            nearestMidi = midi,
            register = register,
            transposeOffsetSemitones = shift,
            parityToken = "YIN-${hzRounded}Hz-M$midi-${register.label}",
        )
    }

    /**
     * Real YIN cumulative-mean-normalized difference (CMNDF) pitch estimator over a 16-bit PCM frame.
     */
    fun estimatePitchHz(
        pcm: ShortArray,
        sampleRate: Int = 44_100,
        threshold: Double = 0.15,
    ): Double? {
        if (pcm.size < 512 || sampleRate < 8_000) return null
        val maxTau = (pcm.size / 2).coerceAtMost(sampleRate / 60)
        val minTau = (sampleRate / 1200).coerceAtLeast(12)
        if (maxTau <= minTau) return null

        val diff = DoubleArray(maxTau)
        for (tau in 1 until maxTau) {
            var sum = 0.0
            for (i in 0 until maxTau) {
                val d = pcm[i].toDouble() - pcm[i + tau].toDouble()
                sum += d * d
            }
            diff[tau] = sum
        }

        val cmndf = DoubleArray(maxTau)
        cmndf[0] = 1.0
        var runningSum = 0.0
        for (tau in 1 until maxTau) {
            runningSum += diff[tau]
            cmndf[tau] = if (runningSum == 0.0) 1.0 else (diff[tau] * tau) / runningSum
        }

        var tauEstimate = -1
        for (tau in minTau until maxTau) {
            if (cmndf[tau] < threshold) {
                var best = tau
                while (best + 1 < maxTau && cmndf[best + 1] < cmndf[best]) {
                    best += 1
                }
                tauEstimate = best
                break
            }
        }
        if (tauEstimate < 0) return null
        val refinedTau = if (tauEstimate in 1 until (maxTau - 1)) {
            val s0 = cmndf[tauEstimate - 1]
            val s1 = cmndf[tauEstimate]
            val s2 = cmndf[tauEstimate + 1]
            val denom = 2.0 * (2.0 * s1 - s2 - s0)
            if (denom != 0.0) tauEstimate + (s2 - s0) / denom else tauEstimate.toDouble()
        } else {
            tauEstimate.toDouble()
        }
        if (refinedTau <= 0.0) return null
        return sampleRate.toDouble() / refinedTau
    }
}
