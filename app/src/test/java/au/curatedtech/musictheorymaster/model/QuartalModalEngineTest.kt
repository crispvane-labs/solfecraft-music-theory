package au.curatedtech.musictheorymaster.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class QuartalModalEngineTest {

    @Test
    fun quartalQuintalAndSoWhatStacksComputeExactIntervals() {
        val soWhat = QuartalModalEngine.buildVoicing(2, QuartalVoicingKind.SoWhat5)
        assertEquals(listOf(50, 55, 60, 65, 69), soWhat.midis)
        assertEquals(listOf(5, 5, 5, 4), soWhat.adjacentIntervalsSt)

        val quintal = QuartalModalEngine.buildVoicing(0, QuartalVoicingKind.Quintal4)
        assertEquals(listOf(7, 7, 7), quintal.adjacentIntervalsSt)

        val clamped = QuartalModalEngine.buildVoicing(-999, QuartalVoicingKind.Quartal4)
        assertTrue(clamped.midis.all { it in 40..88 })
    }

    @Test
    fun diatonicModalPlaningGeneratesSevenStepsAndValidExports() {
        val dorianSteps = QuartalModalEngine.buildDiatonicPlaning(2, ModalPlaningMode.Dorian, voices = 4)
        assertEquals(7, dorianSteps.size)
        assertTrue(dorianSteps.any { it.hasTritoneEdge })
        assertTrue(dorianSteps.all { step -> step.midis.all { it in 43..88 } })

        val voicing = QuartalModalEngine.buildVoicing(2, QuartalVoicingKind.SoWhat5)
        val midi = QuartalModalEngine.exportMidi(voicing, dorianSteps)
        assertEquals("MThd", String(midi.sliceArray(0..3), Charsets.US_ASCII))
        val xml = QuartalModalEngine.exportMusicXml(voicing, dorianSteps)
        assertTrue("<score-partwise" in xml)
        assertFalse("<!DOCTYPE" in xml)
        assertEquals(6, QuartalModalEngine.quizQuestions.size)
    }
}
