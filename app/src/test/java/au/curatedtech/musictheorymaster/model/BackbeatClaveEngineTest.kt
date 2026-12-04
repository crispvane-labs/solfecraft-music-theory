package au.curatedtech.musictheorymaster.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BackbeatClaveEngineTest {

    @Test
    fun cyclicShiftIncreasesSyncopationIndexAndBoundsOutputEvents() {
        val unshifted = BackbeatClaveEngine.analyzePattern(ClaveFamilyPreset.Son32, shift16ths = 0)
        val shiftedBy1 = BackbeatClaveEngine.analyzePattern(ClaveFamilyPreset.Son32, shift16ths = 1)
        assertEquals(16, unshifted.stepCells.size)
        assertEquals(5, unshifted.stepCells.count { it.isHit })
        assertTrue(shiftedBy1.syncopationIndex > unshifted.syncopationIndex)

        ClaveFamilyPreset.entries.forEach { preset ->
            val report = BackbeatClaveEngine.analyzePattern(preset, shift16ths = 2)
            val events = BackbeatClaveEngine.toExpressiveDemo(report, preset.defaultBpm, includePulse = true)
            assertEquals(16, events.size)
            assertTrue(events.flatMap { it.midiNotes }.all { it in BackbeatClaveEngine.MIN_MIDI..BackbeatClaveEngine.MAX_MIDI })
        }

        val midi = BackbeatClaveEngine.exportMidi(shiftedBy1, 108)
        assertTrue(midi.size >= 14 && midi[0] == 'M'.code.toByte())
        assertFalse(BackbeatClaveEngine.quizQuestions.size < 6)
    }
}
