package au.curatedtech.musictheorymaster.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class RenaissanceModalEngineTest {

    @Test
    fun dorianFictaRaisesLeadingToneWhilePhrygianPreservesDNatural() {
        val dorianFicta = RenaissanceModalEngine.buildCadence(ChurchModeSpec.Dorian, RenaissanceCadenceType.ClausulaVera68, musicaFictaEnabled = true)
        val dorianPure = RenaissanceModalEngine.buildCadence(ChurchModeSpec.Dorian, RenaissanceCadenceType.ClausulaVera68, musicaFictaEnabled = false)
        assertNotEquals(dorianPure.steps[2].discantMidi, dorianFicta.steps[2].discantMidi)
        assertEquals(dorianPure.steps[2].discantMidi + 1, dorianFicta.steps[2].discantMidi)

        val phrygianFicta = RenaissanceModalEngine.buildCadence(ChurchModeSpec.Phrygian, RenaissanceCadenceType.ClausulaVera68, musicaFictaEnabled = true)
        val phrygianPure = RenaissanceModalEngine.buildCadence(ChurchModeSpec.Phrygian, RenaissanceCadenceType.ClausulaVera68, musicaFictaEnabled = false)
        assertEquals(phrygianPure.steps[2].discantMidi, phrygianFicta.steps[2].discantMidi)
        assertEquals("P8", phrygianFicta.steps.last().intervalLabel)
    }

    @Test
    fun allModesAndCadencesRemainBounded() {
        ChurchModeSpec.entries.forEach { mode ->
            RenaissanceCadenceType.entries.forEach { cad ->
                listOf(true, false).forEach { ficta ->
                    val res = RenaissanceModalEngine.buildCadence(mode, cad, ficta)
                    assertEquals(4, res.steps.size)
                    res.steps.forEach { st ->
                        assertTrue(st.cantusMidi in RenaissanceModalEngine.MIN_VOICE_MIDI..RenaissanceModalEngine.MAX_VOICE_MIDI)
                        assertTrue(st.discantMidi in RenaissanceModalEngine.MIN_VOICE_MIDI..RenaissanceModalEngine.MAX_VOICE_MIDI)
                    }
                }
            }
        }
    }

    @Test
    fun exportsAndQuizAreValid() {
        val cad = RenaissanceModalEngine.buildCadence(ChurchModeSpec.Mixolydian, RenaissanceCadenceType.LandiniSixth, true)
        val midi = RenaissanceModalEngine.exportMidi(cad)
        assertEquals("MThd", String(midi.copyOfRange(0, 4), Charsets.US_ASCII))
        val xml = RenaissanceModalEngine.exportMusicXml(cad)
        assertTrue(xml.contains("<score-partwise"))
        assertFalse(xml.contains("<!DOCTYPE", ignoreCase = true))

        assertEquals(6, RenaissanceModalEngine.quizQuestions.size)
        assertTrue(RenaissanceModalEngine.quizQuestions.all { it.options.size == 4 && it.correctIndex in 0..3 })
    }
}
