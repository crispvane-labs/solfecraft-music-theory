package au.curatedtech.musictheorymaster.model

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SuspensionChainEngineTest {

    @Test
    fun allSuspensionPresetsMaintainConsonantPrepDissonantSuspAndStepwiseBounds() {
        SuspensionChainEngine.keyOptions.forEach { (_, tonicPc) ->
            SuspensionChainPreset.entries.forEach { preset ->
                val report = SuspensionChainEngine.buildChain(tonicPc, preset)
                assertTrue(report.events.size in 6..SuspensionChainEngine.MAX_EVENTS)
                assertTrue(report.events.all { it.bassMidi in SuspensionChainEngine.MIN_MIDI..SuspensionChainEngine.MAX_MIDI })
                assertTrue(report.events.all { it.upperMidi in SuspensionChainEngine.MIN_MIDI..SuspensionChainEngine.MAX_MIDI })
                assertTrue("Prep consonant failed on ${preset.name}", report.allPreparationsConsonant)
                assertTrue("Susp dissonant failed on ${preset.name}", report.allSuspensionsDissonant)
            }
        }
    }

    @Test
    fun exportsValidMidiMusicXmlAndQuizDeck() {
        val sample = SuspensionChainEngine.buildChain(0, SuspensionChainPreset.Chain76Descending)
        val midi = SuspensionChainEngine.exportMidi(sample)
        assertTrue(midi.size >= 14 && midi[0] == 'M'.code.toByte())
        val xml = SuspensionChainEngine.exportMusicXml(sample)
        assertTrue(xml.contains("<score-partwise") && !xml.contains("<!ENTITY"))
        assertFalse(SuspensionChainEngine.quizQuestions.size < 6)
    }
}
