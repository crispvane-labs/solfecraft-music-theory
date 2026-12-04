package au.curatedtech.musictheorymaster.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class WalkingBassEngineTest {

    @Test
    fun generatesSixteenBeatsInClampedBassRegisterForAllPresetsAndStyles() {
        WalkingBassPreset.entries.forEach { preset ->
            val beats = WalkingBassEngine.generateLine(
                keyRootPc = -17,
                preset = preset,
                barStyles = WalkingBassStyle.entries,
            )
            assertEquals(16, beats.size)
            assertTrue(
                beats.all {
                    it.bassMidi in WalkingBassEngine.MIN_BASS_MIDI..WalkingBassEngine.MAX_BASS_MIDI
                },
            )
            val withComp = WalkingBassEngine.toPlaybackSequence(beats, includeComping = true)
            val bassOnly = WalkingBassEngine.toPlaybackSequence(beats, includeComping = false)
            assertEquals(16, withComp.size)
            assertEquals(16, bassOnly.size)
            assertTrue(withComp.first().size >= 2)
            assertEquals(1, bassOnly.first().size)
        }
    }

    @Test
    fun exportsValidMidiAndXxeFreeMusicXml() {
        val midi = WalkingBassEngine.exportMidi(
            keyRootPc = 5,
            preset = WalkingBassPreset.TwoFiveOneSix,
            barStyles = List(4) { WalkingBassStyle.ChromaticApproach },
        )
        assertEquals("MThd", String(midi.take(4).toByteArray(), Charsets.US_ASCII))
        val xml = WalkingBassEngine.exportMusicXml(
            keyRootPc = 5,
            preset = WalkingBassPreset.TwoFiveOneSix,
            barStyles = List(4) { WalkingBassStyle.ChromaticApproach },
        )
        assertTrue("<score-partwise" in xml)
        assertFalse("<!DOCTYPE" in xml || "<!ENTITY" in xml)
    }
}
