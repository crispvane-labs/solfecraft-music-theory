package au.curatedtech.musictheorymaster.audio

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs

class HarmonicSeriesEngineTest {

    @Test
    fun computesNaturalOvertonesWithAccurateTwelveTetCentDeviations() {
        val series = HarmonicSeriesEngine.computeSeries(fundamentalMidi = 36, concertA4Hz = 440.0)
        assertEquals(HarmonicSeriesEngine.MAX_HARMONICS, series.size)
        // H1 fundamental has 0.0c deviation
        assertTrue(abs(series[0].centOffsetFrom12Tet) < 0.01)
        // H5 is pure major 3rd (-13.7 cents vs 12-TET)
        assertTrue(abs(series[4].centOffsetFrom12Tet - (-13.686)) < 0.15)
        // H7 is natural harmonic 7th (-31.2 cents vs 12-TET)
        assertTrue(abs(series[6].centOffsetFrom12Tet - (-31.174)) < 0.15)

        val limited = HarmonicSeriesEngine.activeFrequencies(series, (1..16).toSet())
        assertEquals(PianoSynthesizer.MAX_CHORD_VOICES, limited.size)
    }

    @Test
    fun handlesNanAndExtremeFundamentalsWithinSafeAudioBounds() {
        val safe = HarmonicSeriesEngine.computeSeries(fundamentalMidi = 999, concertA4Hz = Double.NaN)
        assertTrue(safe.all { it.frequencyHz in 20.0..8_000.0 && it.centOffsetFrom12Tet in -60.0..60.0 })
    }
}
