package au.curatedtech.musictheorymaster.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class GroundBassEngineTest {

    @Test
    fun allPresetsAndLayersStayWithinBassAndUpperRegisterBounds() {
        GroundBassPreset.entries.forEach { preset ->
            OstinatoVariationLayer.entries.forEach { layer ->
                listOf(-3, 0, 2, 4, 99).forEach { keyIdx ->
                    val real = GroundBassEngine.buildRealization(keyIdx, preset, layer)
                    assertTrue(real.steps.isNotEmpty())
                    real.steps.forEach { step ->
                        if (layer == OstinatoVariationLayer.SopranoMigration) {
                            assertTrue(step.ostinatoMidi >= 67)
                            assertTrue(step.ostinatoMidi <= GroundBassEngine.MAX_UPPER_MIDI)
                        } else {
                            assertTrue(step.ostinatoMidi in GroundBassEngine.MIN_BASS_MIDI..GroundBassEngine.MAX_BASS_MIDI)
                        }
                        assertTrue(step.chordMidis.size >= 3)
                        assertTrue(step.chordMidis.all { it in GroundBassEngine.MIN_BASS_MIDI..GroundBassEngine.MAX_UPPER_MIDI })
                    }
                }
            }
        }
    }

    @Test
    fun passusDuriusculusHasSixChromaticSteps() {
        val passus = GroundBassEngine.buildRealization(0, GroundBassPreset.PassusDuriusculus, OstinatoVariationLayer.SimpleChords)
        assertEquals(6, passus.steps.size)
        val bassNotes = passus.steps.map { it.ostinatoMidi }
        for (i in 0 until bassNotes.lastIndex) {
            assertEquals(bassNotes[i] - 1, bassNotes[i + 1])
        }
    }

    @Test
    fun midiAndMusicXmlExportsAreWellFormedAndSafe() {
        val folia = GroundBassEngine.buildRealization(0, GroundBassPreset.LaFolia, OstinatoVariationLayer.PassingFiguration)
        val midi = GroundBassEngine.exportMidi(folia)
        assertEquals("MThd", String(midi.copyOfRange(0, 4), Charsets.US_ASCII))

        val xml = GroundBassEngine.exportMusicXml(folia)
        assertTrue(xml.contains("<score-partwise"))
        assertFalse(xml.contains("<!DOCTYPE", ignoreCase = true))
    }

    @Test
    fun quizQuestionsAreValid() {
        assertEquals(6, GroundBassEngine.quizQuestions.size)
        GroundBassEngine.quizQuestions.forEach { q ->
            assertEquals(4, q.options.size)
            assertTrue(q.correctIndex in q.options.indices)
            assertTrue(q.explanation.isNotBlank())
        }
    }
}
