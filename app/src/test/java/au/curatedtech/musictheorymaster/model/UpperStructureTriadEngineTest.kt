package au.curatedtech.musictheorymaster.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class UpperStructureTriadEngineTest {

    @Test
    fun allUstPresetsAndInversionsStayWithinLhShellAndRhTriadBounds() {
        UpperStructureTriadEngine.keyOptions.forEach { (_, rootPc) ->
            UstDominantPreset.entries.forEach { preset ->
                UstTriadInversion.entries.forEach { inv ->
                    val v = UpperStructureTriadEngine.buildVoicing(rootPc, preset, inv)
                    assertTrue(v.lhShellMidis.all { it in UpperStructureTriadEngine.MIN_LH_MIDI..UpperStructureTriadEngine.MAX_LH_MIDI })
                    assertEquals(3, v.rhTriadMidis.size)
                    assertTrue(v.rhTriadMidis.all { it in UpperStructureTriadEngine.MIN_RH_MIDI..UpperStructureTriadEngine.MAX_RH_MIDI })
                    assertTrue(v.rhTriadMidis == v.rhTriadMidis.sorted())
                }
            }
        }
    }

    @Test
    fun exportsValidMidiMusicXmlAndQuizDeck() {
        val sample = UpperStructureTriadEngine.buildVoicing(0, UstDominantPreset.UstFlatVI, UstTriadInversion.FirstInv)
        assertTrue(sample.slashSymbol.contains("/ C7"))
        val midi = UpperStructureTriadEngine.exportMidi(sample)
        assertTrue(midi.size >= 14 && midi[0] == 'M'.code.toByte())
        val xml = UpperStructureTriadEngine.exportMusicXml(sample)
        assertTrue(xml.contains("<score-partwise") && !xml.contains("<!ENTITY"))
        assertFalse(UpperStructureTriadEngine.quizQuestions.size < 6)
    }
}
