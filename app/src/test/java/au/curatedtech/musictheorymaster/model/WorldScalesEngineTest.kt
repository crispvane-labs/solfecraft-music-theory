package au.curatedtech.musictheorymaster.model

import au.curatedtech.musictheorymaster.audio.PianoSynthesizer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class WorldScalesEngineTest {

    @Test
    fun catalogHasTenAuthenticScalesAndValidMidiFrequencies() {
        assertEquals(10, WorldScalesEngine.catalog.size)
        val hirajoshi = WorldScalesEngine.scaleById("hirajoshi")
        assertEquals(listOf(60, 62, 63, 67, 68, 72), WorldScalesEngine.scaleMidis(60, hirajoshi))
        assertEquals(listOf("C", "D", "E♭", "G", "A♭"), WorldScalesEngine.scalePitchNames(60, hirajoshi))

        val wholeTone = WorldScalesEngine.scaleById("whole_tone")
        assertEquals(6, wholeTone.intervals.size)

        val freqs = WorldScalesEngine.droneAndScaleFrequenciesHz(
            rootMidi = -99,
            scale = WorldScalesEngine.scaleById("octatonic_hw"),
            concertA4Hz = Double.NaN,
        )
        assertTrue(freqs.isNotEmpty() && freqs.size <= PianoSynthesizer.MAX_CHORD_VOICES)
        assertTrue(freqs.all { it.isFinite() && it in 20.0..8_000.0 })
    }
}
