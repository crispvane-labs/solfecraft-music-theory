package au.curatedtech.musictheorymaster.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AsymmetricGrooveEngineTest {

    @Test
    fun `presets match declared grouping totals and clamp bpm safely`() {
        for (preset in AsymmetricGroovePreset.entries) {
            assertEquals(
                "Preset ${preset.label} grouping sum mismatch",
                preset.defaultSteps.size,
                preset.groupingSizes.sum(),
            )
            val lowBpm = AsymmetricGrooveEngine.buildPattern(preset, bpm = 10)
            assertEquals(AsymmetricGrooveEngine.MIN_BPM, lowBpm.bpm)
            val highBpm = AsymmetricGrooveEngine.buildPattern(preset, bpm = 999)
            assertEquals(AsymmetricGrooveEngine.MAX_BPM, highBpm.bpm)
        }
    }

    @Test
    fun `toggleStepRole cycles roles deterministically and ignores out-of-range indices`() {
        val initial = AsymmetricGrooveEngine.buildPattern(AsymmetricGroovePreset.BalkanRachenitsa)
        val afterOutOfRange = AsymmetricGrooveEngine.toggleStepRole(initial, 99)
        assertEquals(initial, afterOutOfRange)

        val step0Start = initial.steps[0]
        assertEquals(GrooveVoiceRole.Accent, step0Start)
        val s1 = AsymmetricGrooveEngine.toggleStepRole(initial, 0)
        assertEquals(GrooveVoiceRole.Secondary, s1.steps[0])
        val s2 = AsymmetricGrooveEngine.toggleStepRole(s1, 0)
        assertEquals(GrooveVoiceRole.Ghost, s2.steps[0])
        val s3 = AsymmetricGrooveEngine.toggleStepRole(s2, 0)
        assertEquals(GrooveVoiceRole.Rest, s3.steps[0])
        val s4 = AsymmetricGrooveEngine.toggleStepRole(s3, 0)
        assertEquals(GrooveVoiceRole.Accent, s4.steps[0])
    }

    @Test
    fun `toExpressiveEvents maps rests cleanly and enforces MAX_EVENTS`() {
        val pattern = AsymmetricGrooveEngine.buildPattern(AsymmetricGroovePreset.SonClave32, bars = 2)
        val events = AsymmetricGrooveEngine.toExpressiveEvents(pattern)
        assertEquals(32, events.size)
        assertTrue(events.size <= AsymmetricGrooveEngine.MAX_EVENTS)
        // Step 1 (index 1) is a Rest in 3-2 Son Clave
        assertTrue(events[1].midiNotes.isEmpty())
        assertEquals(0.0, events[1].gainScale, 1e-6)

        val midi = AsymmetricGrooveEngine.exportMidi(pattern)
        assertTrue(midi.size > 24)
        assertEquals("MThd", String(midi.sliceArray(0..3), Charsets.US_ASCII))
    }
}
