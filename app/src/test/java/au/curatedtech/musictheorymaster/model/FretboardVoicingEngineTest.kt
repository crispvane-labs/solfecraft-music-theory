package au.curatedtech.musictheorymaster.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class FretboardVoicingEngineTest {

    @Test
    fun `solveVoicing keeps playable fret spans bounded across all tunings and styles`() {
        for (tuning in StringTuningSpec.entries) {
            for (style in VoicingStyle.entries) {
                val res = FretboardVoicingEngine.solveVoicing(
                    tuning = tuning,
                    rootPc = 0,
                    quality = VoicingChordQuality.Maj7,
                    style = style,
                    positionBand = 0,
                )
                assertTrue("Expected fretSpan <= 4 for ${tuning.label} ${style.label}, got ${res.fretSpan}", res.fretSpan <= 4)
                assertTrue(res.soundingMidis.isNotEmpty())
                assertTrue(res.asciiTab.isNotEmpty())
            }
        }
    }

    @Test
    fun `exportMidi emits valid MThd Standard MIDI bytes`() {
        val voicing = FretboardVoicingEngine.solveVoicing(
            tuning = StringTuningSpec.GuitarStandard,
            rootPc = 7,
            quality = VoicingChordQuality.Dom7,
            style = VoicingStyle.Drop2Jazz,
            positionBand = 1,
        )
        val midi = FretboardVoicingEngine.exportMidi(voicing)
        assertTrue(midi.size > 24)
        assertEquals("MThd", String(midi.sliceArray(0..3), Charsets.US_ASCII))
    }
}
