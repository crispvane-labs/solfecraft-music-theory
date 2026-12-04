package au.curatedtech.musictheorymaster.model

import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.roundToInt

/**
 * Pure-Kotlin RNIB-aligned Modified Stave Notation (MSN) Dynamic Low-Vision Score Reflow Engine.
 * Calculates reflowable bar widths, system counts, enlarged notehead radii, and bold staff line metrics.
 */

enum class MsnContrastPreset(val label: String) {
    MidnightCyan("High-Contrast Midnight"),
    CreamCharcoal("RNIB Cream Paper"),
    PureMonochrome("Pure Black & White"),
}

data class MsnReflowLayout(
    val measureCount: Int,
    val viewportDp: Int,
    val scaleFactor: Double,
    val usableWidthDp: Int,
    val barWidthDp: Int,
    val barsPerSystem: Int,
    val systemCount: Int,
    val staffThicknessDp: Double,
    val noteheadRadiusDp: Double,
    val wideSpacingRatio: Double,
) {
    val summaryCode: String get() = "${barsPerSystem}bps-${systemCount}sys"
}

object ModifiedStaveNotationEngine {
    val sampleMelodyMidis: List<Int> = listOf(60, 62, 64, 65, 67, 69, 71, 72)

    fun computeReflowLayout(
        measureCount: Int,
        viewportDp: Int,
        scaleFactor: Double,
        staffThicknessDp: Double = 2.6,
    ): MsnReflowLayout {
        val safeMeasures = measureCount.coerceIn(1, 32)
        val safeViewport = viewportDp.coerceIn(220, 1440)
        val safeScale = scaleFactor.coerceIn(1.0, 2.5)
        val safeThickness = staffThicknessDp.coerceIn(1.5, 4.5)

        val usable = max(120, safeViewport - 48)
        val barWidth = (100.0 * safeScale).roundToInt().coerceAtLeast(100)
        val barsPerSystem = max(1, floor(usable.toDouble() / barWidth.toDouble()).toInt())
        val systemCount = ceil(safeMeasures.toDouble() / barsPerSystem.toDouble()).toInt()
        val noteheadRadius = (6.5 * safeScale).coerceIn(6.5, 16.0)
        val spacingRatio = (1.15 * safeScale).coerceIn(1.15, 2.8)

        return MsnReflowLayout(
            measureCount = safeMeasures,
            viewportDp = safeViewport,
            scaleFactor = safeScale,
            usableWidthDp = usable,
            barWidthDp = barWidth,
            barsPerSystem = barsPerSystem,
            systemCount = systemCount,
            staffThicknessDp = safeThickness,
            noteheadRadiusDp = noteheadRadius,
            wideSpacingRatio = spacingRatio,
        )
    }
}
