package au.curatedtech.musictheorymaster.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class HemiolaSyncopationEngineTest {

    @Test
    fun `toExpressiveEvents caps MAX_EVENTS and emphasizes simultaneous cross plus metric downbeats`() {
        val events = HemiolaSyncopationEngine.toExpressiveEvents(
            preset = HemiolaPreset.CrossAccent4_3,
            bpm = 120,
            mode = HemiolaPlaybackMode.DualLanes,
            cycles = 10,
        )
        assertTrue(events.isNotEmpty() && events.size <= HemiolaSyncopationEngine.MAX_EVENTS)
        // Step 0 hits both metric and cross accent -> highest gain & dual pitches
        assertEquals(listOf(60, 76), events[0].midiNotes)
        assertTrue(events[0].gainScale > 1.0)
        // Step 3 hits cross-accent only
        assertEquals(listOf(76), events[3].midiNotes)
    }

    @Test
    fun `bpm clamping and MIDI export work safely across all presets`() {
        assertEquals(
            HemiolaSyncopationEngine.stepDurationMs(HemiolaSyncopationEngine.MIN_BPM),
            HemiolaSyncopationEngine.stepDurationMs(5),
        )
        assertEquals(
            HemiolaSyncopationEngine.stepDurationMs(HemiolaSyncopationEngine.MAX_BPM),
            HemiolaSyncopationEngine.stepDurationMs(999),
        )

        for (preset in HemiolaPreset.entries) {
            val midi = HemiolaSyncopationEngine.exportMidi(preset, bpm = 500)
            assertTrue(midi.size > 24)
            assertEquals("MThd", String(midi.sliceArray(0..3), Charsets.US_ASCII))
        }
    }
}
