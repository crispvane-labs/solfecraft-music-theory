package au.curatedtech.musictheorymaster.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class HarpPedalEngineTest {

    @Test
    fun enharmonicC9AndDim7AndPentatonicGlissPresetsProduceExactPitchClasses() {
        val c9 = HarpPedalEngine.evaluateState(HarpGlissandoPreset.C9Enharmonic.diagramPositions)
        assertEquals(setOf(0, 2, 4, 7, 10), c9.pitchClasses)
        assertEquals(5, c9.uniqueToneCount)
        assertTrue(c9.enharmonicSynonyms.isNotEmpty())
        assertTrue(c9.glissandoMidis.all { it in HarpPedalEngine.MIN_HARP_MIDI..HarpPedalEngine.MAX_HARP_MIDI })

        val dim7 = HarpPedalEngine.evaluateState(HarpGlissandoPreset.Dim7Enharmonic.diagramPositions)
        assertEquals(setOf(0, 3, 6, 9), dim7.pitchClasses)

        val penta = HarpPedalEngine.evaluateState(HarpGlissandoPreset.PentatonicMajor.diagramPositions)
        assertEquals(setOf(0, 2, 4, 7, 9), penta.pitchClasses)
    }

    @Test
    fun footBottleneckDetectorFlagsMultipleSameFootChangesAndAcceptsSingleMove() {
        val conflict = HarpPedalEngine.evaluateState(HarpGlissandoPreset.RapidFootConflict.diagramPositions)
        assertNotNull(conflict.footConflictWarning)

        val singlePerFoot = HarpPedalEngine.baselineNatural.toMutableMap().apply {
            this[HarpPedalLetter.B] = HarpPedalPosition.Flat
            this[HarpPedalLetter.E] = HarpPedalPosition.Flat
        }
        val clean = HarpPedalEngine.evaluateState(singlePerFoot)
        assertNull(clean.footConflictWarning)
    }

    @Test
    fun exportsAndQuizAreValid() {
        val st = HarpPedalEngine.evaluateState(HarpGlissandoPreset.WholeToneDebussy.diagramPositions)
        val midi = HarpPedalEngine.exportMidi(st, "WholeTone")
        assertEquals("MThd", String(midi.copyOfRange(0, 4), Charsets.US_ASCII))
        val xml = HarpPedalEngine.exportMusicXml(st, "WholeTone")
        assertTrue(xml.contains("<score-partwise"))
        assertFalse(xml.contains("<!DOCTYPE", ignoreCase = true))

        assertEquals(6, HarpPedalEngine.quizQuestions.size)
        assertTrue(HarpPedalEngine.quizQuestions.all { it.options.size == 4 && it.correctIndex in 0..3 })
    }
}
