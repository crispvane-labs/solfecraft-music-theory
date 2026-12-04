package au.curatedtech.musictheorymaster.model

import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.math.roundToLong

enum class PolyrhythmRatio(
    val id: String,
    val label: String,
    val topCount: Int,
    val bottomCount: Int,
    val mnemonic: String,
) {
    ThreeAgainstTwo(
        id = "3_2",
        label = "3:2",
        topCount = 3,
        bottomCount = 2,
        mnemonic = "\"Nice cup of tea\" — 6-slot LCM grid",
    ),
    FourAgainstThree(
        id = "4_3",
        label = "4:3",
        topCount = 4,
        bottomCount = 3,
        mnemonic = "\"Pass the gosh-darn butter\" — 12-slot LCM grid",
    ),
    FiveAgainstFour(
        id = "5_4",
        label = "5:4",
        topCount = 5,
        bottomCount = 4,
        mnemonic = "\"I'm looking for a home to buy\" — 20-slot LCM grid",
    ),
}

data class PolyrhythmAccuracyResult(
    val topAccuracyPercent: Int,
    val bottomAccuracyPercent: Int,
    val combinedAccuracyPercent: Int,
    val feedback: String,
)

object PolyrhythmEngine {

    const val MIN_BPM = 40
    const val MAX_BPM = 180

    fun lcmSlots(ratio: PolyrhythmRatio): Int {
        val a = ratio.topCount
        val b = ratio.bottomCount
        return (a * b) / gcd(a, b)
    }

    fun topHitSlots(ratio: PolyrhythmRatio): Set<Int> {
        val total = lcmSlots(ratio)
        val stride = total / ratio.topCount
        return (0 until total step stride).toSet()
    }

    fun bottomHitSlots(ratio: PolyrhythmRatio): Set<Int> {
        val total = lcmSlots(ratio)
        val stride = total / ratio.bottomCount
        return (0 until total step stride).toSet()
    }

    fun cycleDurationMs(
        ratio: PolyrhythmRatio,
        cycleBpm: Int,
    ): Long {
        val safeBpm = cycleBpm.coerceIn(MIN_BPM, MAX_BPM)
        return ((60_000.0 * ratio.bottomCount) / safeBpm.toDouble())
            .roundToLong()
            .coerceAtLeast(300L)
    }

    fun slotIntervalMs(
        ratio: PolyrhythmRatio,
        cycleBpm: Int,
    ): Long {
        val slots = lcmSlots(ratio).coerceAtLeast(1)
        val totalMs = cycleDurationMs(ratio, cycleBpm)
        return (totalMs.toDouble() / slots.toDouble()).roundToLong().coerceAtLeast(25L)
    }

    fun evaluateDualTapAccuracy(
        ratio: PolyrhythmRatio,
        cycleDurationMs: Long,
        topTapOffsetsMs: List<Long>,
        bottomTapOffsetsMs: List<Long>,
    ): PolyrhythmAccuracyResult {
        val safeCycleMs = cycleDurationMs.coerceIn(300L, 20_000L).toDouble()
        val topScore = scoreVoice(ratio.topCount, safeCycleMs, topTapOffsetsMs)
        val bottomScore = scoreVoice(ratio.bottomCount, safeCycleMs, bottomTapOffsetsMs)
        val combined = when {
            topTapOffsetsMs.isEmpty() && bottomTapOffsetsMs.isEmpty() -> 0
            topTapOffsetsMs.isEmpty() -> bottomScore / 2
            bottomTapOffsetsMs.isEmpty() -> topScore / 2
            else -> ((topScore + bottomScore) / 2.0).roundToInt().coerceIn(0, 100)
        }
        val feedback = when {
            topTapOffsetsMs.isEmpty() || bottomTapOffsetsMs.isEmpty() ->
                "Tap both Right Hand (${ratio.topCount}) and Left Hand (${ratio.bottomCount}) pads across one cycle."
            combined >= 90 -> "Locked-in ${ratio.label} independence! ($combined%)"
            combined >= 70 -> "Solid ${ratio.label} groove ($combined%) — keep beat 1 aligned cleanly."
            else -> "Count along with the highlighted LCM grid ($combined%) and try again."
        }
        return PolyrhythmAccuracyResult(
            topAccuracyPercent = topScore,
            bottomAccuracyPercent = bottomScore,
            combinedAccuracyPercent = combined,
            feedback = feedback,
        )
    }

    private fun scoreVoice(
        expectedCount: Int,
        cycleMs: Double,
        tapOffsetsMs: List<Long>,
    ): Int {
        if (tapOffsetsMs.isEmpty() || expectedCount <= 0) return 0
        val sanitizedTaps = tapOffsetsMs.filter { it >= -150L && it <= (cycleMs + 250L).roundToLong() }
        if (sanitizedTaps.isEmpty()) return 0

        val stepMs = cycleMs / expectedCount.toDouble()
        val expectedOffsets = List(expectedCount) { idx -> idx * stepMs }
        val maxWindowMs = (stepMs * 0.48).coerceIn(90.0, 260.0)

        val hitScores = expectedOffsets.map { target ->
            val nearestError = sanitizedTaps.minOf { tap -> abs(tap.toDouble() - target) }
            if (nearestError <= maxWindowMs) {
                (1.0 - (nearestError / (maxWindowMs * 1.15))).coerceIn(0.25, 1.0)
            } else {
                0.0
            }
        }
        val extraPenalty = ((sanitizedTaps.size - expectedCount).coerceAtLeast(0)) * 0.12
        val avg = (hitScores.average() - extraPenalty).coerceIn(0.0, 1.0)
        return (avg * 100.0).roundToInt().coerceIn(0, 100)
    }

    private fun gcd(a: Int, b: Int): Int {
        var x = abs(a)
        var y = abs(b)
        while (y != 0) {
            val t = x % y
            x = y
            y = t
        }
        return if (x == 0) 1 else x
    }
}
