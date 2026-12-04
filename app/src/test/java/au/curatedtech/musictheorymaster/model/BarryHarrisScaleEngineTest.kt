package au.curatedtech.musictheorymaster.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BarryHarrisScaleEngineTest {

    @Test
    fun majorAndMinor6thDiminishedProduceEightAlternatingDrop2Chords() {
        val majorSteps = BarryHarrisScaleEngine.buildScaleHarmonization(0, BarryHarrisScaleMode.Major6thDim)
        assertEquals(8, majorSteps.size)
        majorSteps.forEachIndexed { idx, step ->
            assertEquals(4, step.midis.size)
            assertEquals(idx % 2 == 1, step.isDiminished)
            assertTrue(step.midis.all { it in 43..88 })
        }

        val minorSteps = BarryHarrisScaleEngine.buildScaleHarmonization(3, BarryHarrisScaleMode.Minor6thDim)
        assertEquals(8, minorSteps.size)
        assertEquals("Min6", minorSteps[0].chordQualityTag)
        assertEquals("dim7", minorSteps[1].chordQualityTag)
    }

    @Test
    fun borrowedVoicingsMidiAndMusicXmlAreBoundedAndValid() {
        BarryHarrisBorrowKind.entries.forEach { kind ->
            val borrowed = BarryHarrisScaleEngine.buildBorrowedVoicing(5, BarryHarrisScaleMode.Major6thDim, kind)
            assertEquals(4, borrowed.midis.size)
            assertTrue(borrowed.midis.all { it in 43..88 })
            assertTrue(borrowed.movedNoteSummary.isNotBlank())
        }

        val midi = BarryHarrisScaleEngine.exportMidi(0, BarryHarrisScaleMode.Major6thDim)
        assertTrue(midi.size >= 14 && midi[0] == 'M'.code.toByte())
        val xml = BarryHarrisScaleEngine.exportMusicXml(7, BarryHarrisScaleMode.Minor6thDim)
        assertTrue(xml.contains("<score-partwise") && !xml.contains("<!ENTITY"))
        assertFalse(BarryHarrisScaleEngine.quizQuestions.size < 6)
    }
}
