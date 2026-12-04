package au.curatedtech.musictheorymaster.audio

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SpectralTimbreEngineTest {

    @Test
    fun `additive synthesis and waveform cycle stay bounded and guard NaN or Infinity`() {
        val badWeights = listOf(Double.NaN, Double.POSITIVE_INFINITY, -5.0, 2.0)
        val clean = SpectralTimbreEngine.sanitizeWeights(badWeights)
        assertEquals(SpectralTimbreEngine.HARMONIC_COUNT, clean.size)
        assertTrue(clean.all { it.isFinite() && it in 0.0..1.0 })

        val cycle = SpectralTimbreEngine.sampleWaveformCycle(TimbrePreset.ClarinetOdd.weights, 64)
        assertEquals(64, cycle.size)
        assertTrue(cycle.all { it.isFinite() && it in -1f..1f })

        assertTrue(
            SpectralTimbreEngine.brightnessCentroid(TimbrePreset.BowedSaw.weights) >
                SpectralTimbreEngine.brightnessCentroid(TimbrePreset.PureSine.weights),
        )
    }

    @Test
    fun `exportWav renders finite RIFF WAVE bytes even for pathological inputs`() {
        val wav = SpectralTimbreEngine.exportWav(
            fundamentalHz = Double.NaN,
            weights = emptyList(),
            durationMs = 500,
        ).getOrThrow()
        assertTrue(wav.size > 44)
        assertEquals("RIFF", String(wav.sliceArray(0..3), Charsets.US_ASCII))
        assertEquals("WAVE", String(wav.sliceArray(8..11), Charsets.US_ASCII))
    }
}
