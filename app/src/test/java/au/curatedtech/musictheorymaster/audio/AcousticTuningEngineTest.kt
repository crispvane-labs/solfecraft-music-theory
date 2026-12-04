package au.curatedtech.musictheorymaster.audio

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AcousticTuningEngineTest {

    @Test
    fun beatRateDropsToZeroAtPureRatioAndScalesWithDetuning() {
        PureTuningInterval.entries.forEach { interval ->
            val zeroBeats = AcousticTuningEngine.beatRateHz(60, interval, 0.0)
            assertEquals(0.0, zeroBeats, 1e-6)
            val sharpBeats = AcousticTuningEngine.beatRateHz(60, interval, +25.0)
            assertTrue("Expected positive beats for $interval when +25c", sharpBeats > 1.0)
        }
        val passEval = AcousticTuningEngine.evaluateTuning(60, PureTuningInterval.PerfectFifth, 1.5)
        assertTrue(passEval.gold && passEval.passed)
        val failEval = AcousticTuningEngine.evaluateTuning(60, PureTuningInterval.PerfectFifth, 28.0)
        assertFalse(failEval.passed)
    }

    @Test
    fun clampsNonFiniteInputsAndReturnsValidSyntheticFrequencies() {
        val freqs = AcousticTuningEngine.dyadFrequenciesHz(
            rootMidi = -100,
            interval = PureTuningInterval.MajorThird,
            centsOffset = Double.NaN,
            concertA4Hz = Double.POSITIVE_INFINITY,
        )
        assertEquals(2, freqs.size)
        assertTrue(freqs.all { it.isFinite() && it in 20.0..8_000.0 })
        assertTrue(AcousticTuningEngine.detunedFreqHz(Double.NaN, Double.NEGATIVE_INFINITY) in 20.0..8_000.0)
    }
}
