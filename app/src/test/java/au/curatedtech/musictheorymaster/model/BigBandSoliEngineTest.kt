package au.curatedtech.musictheorymaster.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BigBandSoliEngineTest {

    @Test
    fun fourWayCloseAndDropSpreadStayBoundedAcrossExtremeKeys() {
        listOf(-4, 0, 5, 10, 999).forEach { keyPc ->
            SaxVoicingTechnique.entries.forEach { tech ->
                val arr = BigBandSoliEngine.buildArrangement(keyPc, SoliPhrasePreset.SwingMaj6Scale, tech)
                assertTrue(arr.steps.isNotEmpty())
                arr.steps.forEach { step ->
                    assertEquals(5, step.chairs.size)
                    assertTrue(step.concertMidis.all { it in BigBandSoliEngine.MIN_SAX_MIDI..BigBandSoliEngine.MAX_SAX_MIDI })
                }
            }
        }
    }

    @Test
    fun lowIntervalTrapFlagsMudWarningsWhileStandardSwingIsClean() {
        val trap = BigBandSoliEngine.buildArrangement(0, SoliPhrasePreset.LowIntervalTrap, SaxVoicingTechnique.FourWayClose)
        assertFalse(trap.cleanSpacing)
        assertTrue(trap.totalLilWarnings > 0)

        val clean = BigBandSoliEngine.buildArrangement(0, SoliPhrasePreset.MinoriiVBlock, SaxVoicingTechnique.Drop2And4Soli)
        assertTrue(clean.cleanSpacing)
        assertEquals(0, clean.totalLilWarnings)
    }

    @Test
    fun midiAndXmlExportsAndQuizAreValid() {
        val arr = BigBandSoliEngine.buildArrangement(5, SoliPhrasePreset.BluesDom9Soli, SaxVoicingTechnique.Drop2Soli)
        val midi = BigBandSoliEngine.exportMidi(arr)
        assertEquals("MThd", String(midi.copyOfRange(0, 4), Charsets.US_ASCII))
        val xml = BigBandSoliEngine.exportMusicXml(arr)
        assertTrue(xml.contains("<score-partwise"))
        assertFalse(xml.contains("<!DOCTYPE", ignoreCase = true))

        assertEquals(6, BigBandSoliEngine.quizQuestions.size)
        assertTrue(BigBandSoliEngine.quizQuestions.all { it.options.size == 4 && it.correctIndex in 0..3 })
    }
}
