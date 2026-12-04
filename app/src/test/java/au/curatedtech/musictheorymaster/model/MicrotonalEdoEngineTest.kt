package au.curatedtech.musictheorymaster.model

import kotlin.math.abs
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MicrotonalEdoEngineTest {

    @Test
    fun `31-EDO and 53-EDO approximate just thirds and fifths accurately`() {
        val rows31 = MicrotonalEdoEngine.analyzeEdoApproximations(31)
        val maj3_31 = rows31.first { it.intervalName == "Major 3rd" }
        val sept7_31 = rows31.first { it.intervalName == "Harmonic 7th" }
        assertEquals(10, maj3_31.nearestStep)
        assertTrue("Expected 31-EDO 5:4 error < 1.5c, got ${maj3_31.errorCents}", abs(maj3_31.errorCents) < 1.5)
        assertTrue("Expected 31-EDO 7:4 error < 2.0c, got ${sept7_31.errorCents}", abs(sept7_31.errorCents) < 2.0)

        val rows53 = MicrotonalEdoEngine.analyzeEdoApproximations(53)
        val fifth53 = rows53.first { it.intervalName == "Perfect 5th" }
        assertEquals(31, fifth53.nearestStep)
        assertTrue("Expected 53-EDO 3:2 error < 0.2c, got ${fifth53.errorCents}", abs(fifth53.errorCents) < 0.2)
    }

    @Test
    fun `octave frequency doubles across full EDO step cycle and guards NaN inputs`() {
        val base = MicrotonalEdoEngine.baseC4HzForConcertA4(440)
        val oct = MicrotonalEdoEngine.stepFrequencyHz(base, 24, 24)
        assertEquals(base * 2.0, oct, 1e-6)

        val safeNaN = MicrotonalEdoEngine.stepFrequencyHz(Double.NaN, 0, 5)
        assertTrue(safeNaN.isFinite() && safeNaN >= MicrotonalEdoEngine.MIN_FREQ_HZ)

        val safeInf = MicrotonalEdoEngine.stepFrequencyHz(Double.POSITIVE_INFINITY, -9, 12)
        assertTrue(safeInf.isFinite() && safeInf <= MicrotonalEdoEngine.MAX_FREQ_HZ)
    }

    @Test
    fun `exportWav renders finite RIFF WAVE bytes for valid xen-scale`() {
        val preset = MicrotonalEdoEngine.presets.first()
        val freqs = MicrotonalEdoEngine.scaleFrequenciesHz(preset, concertA4Hz = 440)
        val wav = MicrotonalEdoEngine.exportWav(freqs, arpeggiated = true).getOrThrow()
        assertTrue(wav.size > 44)
        assertEquals("RIFF", String(wav.sliceArray(0..3), Charsets.US_ASCII))
        assertEquals("WAVE", String(wav.sliceArray(8..11), Charsets.US_ASCII))
    }
}
