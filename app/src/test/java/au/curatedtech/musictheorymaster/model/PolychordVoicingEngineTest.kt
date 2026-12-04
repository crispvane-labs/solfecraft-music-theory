package au.curatedtech.musictheorymaster.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PolychordVoicingEngineTest {

    @Test
    fun allShellsAndUpperStructuresRespectSplitRegistersAndVoiceCap() {
        LeftHandShell.entries.forEach { shell ->
            UpperStructureType.entries.forEach { ust ->
                val result = PolychordVoicingEngine.buildVoicing(-35, shell, ust)
                assertTrue(result.lhMidis.all { it in 46..64 })
                assertTrue(result.rhMidis.all { it in 60..84 })
                assertTrue(result.combinedMidis.size in 2..PolychordVoicingEngine.MAX_VOICES)
                assertTrue(result.symbol.isNotBlank() && result.derivedTensions.isNotBlank())
            }
        }
    }

    @Test
    fun exportsValidMidiAndXxeFreeMusicXml() {
        val result = PolychordVoicingEngine.buildVoicing(
            rootPc = 0,
            lhShell = LeftHandShell.Dom7Shell,
            upperStructure = UpperStructureType.UstSharpIV,
        )
        val midi = PolychordVoicingEngine.exportMidi(result)
        assertEquals("MThd", String(midi.take(4).toByteArray(), Charsets.US_ASCII))
        val xml = PolychordVoicingEngine.exportMusicXml(result)
        assertTrue("<score-partwise" in xml)
        assertFalse("<!DOCTYPE" in xml || "<!ENTITY" in xml)
    }
}
