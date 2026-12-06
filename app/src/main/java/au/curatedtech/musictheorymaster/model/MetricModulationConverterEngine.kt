package au.curatedtech.musictheorymaster.model

import kotlin.math.roundToInt

/**
 * Feature 105: Zero-Mic Metric-Modulation & Tempo-Ratio Converter.
 * Calculates exact target BPM transitions (e.g., 120 BPM -> 160 BPM at 4:3, or 80 BPM at 2:3)
 * with pure rational arithmetic and zero microphone permission.
 */
data class MetricModulationResult(
    val sourceBpm: Int,
    val ratioNum: Int,
    val ratioDen: Int,
    val targetBpm: Int,
    val beatIntervalMs: Int,
    val parityToken: String
)

object MetricModulationConverterEngine {
    fun computeModulation(
        sourceBpm: Int = 120,
        ratioNum: Int = 4,
        ratioDen: Int = 3
    ): MetricModulationResult {
        val safeSrc = sourceBpm.coerceIn(40, 220)
        val num = ratioNum.coerceIn(1, 8)
        val den = ratioDen.coerceIn(1, 8)
        val target = ((safeSrc.toDouble() * num) / den).roundToInt().coerceIn(30, 300)
        val ms = (60_000.0 / target).roundToInt()
        val token = "MetricMod-${safeSrc}to${target}BPM-${num}to${den}-NoMic"
        return MetricModulationResult(
            sourceBpm = safeSrc,
            ratioNum = num,
            ratioDen = den,
            targetBpm = target,
            beatIntervalMs = ms,
            parityToken = token
        )
    }
}
