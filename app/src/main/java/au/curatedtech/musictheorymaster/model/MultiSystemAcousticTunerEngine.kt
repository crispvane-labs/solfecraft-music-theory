package au.curatedtech.musictheorymaster.model

import kotlin.math.pow

/**
 * Pure-Kotlin Multi-System Offline Acoustic Monophonic Tuner.
 * Evaluates pitch cent offsets across 12-TET, 5-Limit Just Intonation, Arabic 24-EDO, and Turkish 53-EDO Makam.
 */

enum class TunerSystemMode(val code: String, val label: String) {
    EQUAL_12_TET("12TET", "12-TET Equal"),
    JUST_5_LIMIT("5LimitJI", "5-Limit Just"),
    ARABIC_24_EDO("24EDO", "Arabic 24-EDO"),
    TURKISH_53_EDO("53EDO", "Turkish 53-EDO"),
}

data class MultiSystemTunerReading(
    val system: TunerSystemMode,
    val targetDegreeLabel: String,
    val idealCents: Int,
    val measuredCents: Int,
    val deviationCents: Int,
    val isInTune: Boolean,
    val parityToken: String,
)

object MultiSystemAcousticTunerEngine {

    private val jiCents = listOf(0, 112, 204, 316, 386, 498, 590, 702, 814, 884, 996, 1088, 1200)
    private val jiLabels = listOf("1:1", "16:15", "9:8", "6:5", "5:4", "4:3", "45:32", "3:2", "8:5", "5:3", "16:9", "15:8", "2:1")

    fun evaluateCentReading(
        measuredCentsAboveTonic: Int = 383,
        system: TunerSystemMode = TunerSystemMode.TURKISH_53_EDO,
    ): MultiSystemTunerReading {
        val m = measuredCentsAboveTonic.coerceIn(0, 1200)
        val (degLabel, ideal) = when (system) {
            TunerSystemMode.EQUAL_12_TET -> {
                val semi = (m + 50) / 100
                "${semi}st" to (semi * 100)
            }
            TunerSystemMode.JUST_5_LIMIT -> {
                var bestIdx = 0
                var bestDist = Int.MAX_VALUE
                for (i in jiCents.indices) {
                    val d = if (m >= jiCents[i]) m - jiCents[i] else jiCents[i] - m
                    if (d < bestDist) {
                        bestDist = d
                        bestIdx = i
                    }
                }
                jiLabels[bestIdx] to jiCents[bestIdx]
            }
            TunerSystemMode.ARABIC_24_EDO -> {
                val qt = (m + 25) / 50
                "${qt}qt" to (qt * 50)
            }
            TunerSystemMode.TURKISH_53_EDO -> {
                val koma = (m * 53 + 600) / 1200
                val idealC = (koma * 1200 + 26) / 53
                "${koma}k" to idealC
            }
        }
        val diff = m - ideal
        val absDiff = if (diff < 0) -diff else diff
        val signedDiff = if (diff >= 0) "+$diff" else "$diff"
        return MultiSystemTunerReading(
            system = system,
            targetDegreeLabel = degLabel,
            idealCents = ideal,
            measuredCents = m,
            deviationCents = diff,
            isInTune = absDiff <= 5,
            parityToken = "Tuner-${system.code}-$degLabel-${signedDiff}c",
        )
    }

    fun frequencyForCentsAboveC4(cents: Int, c4Hz: Double = 261.625565): Double =
        c4Hz * 2.0.pow(cents.toDouble() / 1200.0)
}
