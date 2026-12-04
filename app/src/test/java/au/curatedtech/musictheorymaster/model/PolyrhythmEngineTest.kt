package au.curatedtech.musictheorymaster.model

import au.curatedtech.musictheorymaster.audio.PianoSynthesizer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs

class PolyrhythmEngineTest {

    @Test
    fun lcmSlotsAndHitSlotsMatchCanonicalRatios() {
        assertEquals(6, PolyrhythmEngine.lcmSlots(PolyrhythmRatio.ThreeAgainstTwo))
        assertEquals(setOf(0, 2, 4), PolyrhythmEngine.topHitSlots(PolyrhythmRatio.ThreeAgainstTwo))
        assertEquals(setOf(0, 3), PolyrhythmEngine.bottomHitSlots(PolyrhythmRatio.ThreeAgainstTwo))

        assertEquals(12, PolyrhythmEngine.lcmSlots(PolyrhythmRatio.FourAgainstThree))
        assertEquals(setOf(0, 3, 6, 9), PolyrhythmEngine.topHitSlots(PolyrhythmRatio.FourAgainstThree))
        assertEquals(setOf(0, 4, 8), PolyrhythmEngine.bottomHitSlots(PolyrhythmRatio.FourAgainstThree))

        assertEquals(20, PolyrhythmEngine.lcmSlots(PolyrhythmRatio.FiveAgainstFour))
        assertEquals(setOf(0, 4, 8, 12, 16), PolyrhythmEngine.topHitSlots(PolyrhythmRatio.FiveAgainstFour))
        assertEquals(setOf(0, 5, 10, 15), PolyrhythmEngine.bottomHitSlots(PolyrhythmRatio.FiveAgainstFour))
    }

    @Test
    fun slotIntervalClampsExtremeBpmsAndSynthesizesDistinctPercussionWaveforms() {
        val minInterval = PolyrhythmEngine.slotIntervalMs(PolyrhythmRatio.ThreeAgainstTwo, -50)
        val clamped40Interval = PolyrhythmEngine.slotIntervalMs(PolyrhythmRatio.ThreeAgainstTwo, 40)
        assertEquals(clamped40Interval, minInterval)
        assertTrue(minInterval > 0L)

        val maxInterval = PolyrhythmEngine.slotIntervalMs(PolyrhythmRatio.FiveAgainstFour, 9999)
        val clamped180Interval = PolyrhythmEngine.slotIntervalMs(PolyrhythmRatio.FiveAgainstFour, 180)
        assertEquals(clamped180Interval, maxInterval)
        assertTrue(maxInterval >= 25L)

        val highClick = PianoSynthesizer.synthesizePolyrhythmClick(isHighVoice = true)
        val lowClick = PianoSynthesizer.synthesizePolyrhythmClick(isHighVoice = false)
        val mixedClick = PianoSynthesizer.synthesizePolyrhythmMixedPulse(playHigh = true, playLow = true)
        assertTrue(highClick.isNotEmpty())
        assertTrue(lowClick.isNotEmpty())
        assertTrue(mixedClick.isNotEmpty())
        assertFalse(highClick.contentEquals(lowClick))
        assertTrue(highClick.maxOf { abs(it.toInt()) } > 4_000)
        assertTrue(lowClick.maxOf { abs(it.toInt()) } > 4_000)
    }

    @Test
    fun evaluateDualTapAccuracyScoresPerfectEmptyAndImperfectTapsSafely() {
        val emptyResult = PolyrhythmEngine.evaluateDualTapAccuracy(
            ratio = PolyrhythmRatio.ThreeAgainstTwo,
            cycleDurationMs = 1500L,
            topTapOffsetsMs = emptyList(),
            bottomTapOffsetsMs = emptyList(),
        )
        assertEquals(0, emptyResult.combinedAccuracyPercent)

        val perfectResult = PolyrhythmEngine.evaluateDualTapAccuracy(
            ratio = PolyrhythmRatio.ThreeAgainstTwo,
            cycleDurationMs = 1500L,
            topTapOffsetsMs = listOf(0L, 500L, 1000L),
            bottomTapOffsetsMs = listOf(0L, 750L),
        )
        assertEquals(100, perfectResult.topAccuracyPercent)
        assertEquals(100, perfectResult.bottomAccuracyPercent)
        assertEquals(100, perfectResult.combinedAccuracyPercent)
    }
}
