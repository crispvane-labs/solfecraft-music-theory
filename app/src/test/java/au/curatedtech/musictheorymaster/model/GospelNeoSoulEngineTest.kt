package au.curatedtech.musictheorymaster.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class GospelNeoSoulEngineTest {

    @Test
    fun allPresetsProduceBoundedVoicingsAcrossExtremeKeys() {
        listOf(-5, 0, 3, 5, 8, 10, 7, 999).forEach { keyPc ->
            GospelReharmPreset.entries.forEach { preset ->
                val result = GospelNeoSoulEngine.buildProgression(keyPc, preset)
                assertTrue(result.steps.isNotEmpty())
                assertTrue(result.steps.size <= GospelNeoSoulEngine.MAX_STEPS)
                result.steps.forEach { step ->
                    assertTrue(step.bassMidi in GospelNeoSoulEngine.MIN_BASS_MIDI..GospelNeoSoulEngine.MAX_BASS_MIDI)
                    assertTrue(step.upperMidis.all { it in GospelNeoSoulEngine.MIN_UPPER_MIDI..GospelNeoSoulEngine.MAX_UPPER_MIDI })
                    assertTrue(step.fullMidis.size >= 4)
                }
            }
        }
    }

    @Test
    fun dimWalkUpBassRisesChromaticallyInC() {
        val walk = GospelNeoSoulEngine.buildProgression(0, GospelReharmPreset.DimWalkUp)
        assertEquals(5, walk.steps.size)
        val bassList = walk.steps.map { it.bassMidi }
        for (i in 0 until bassList.lastIndex) {
            assertEquals(bassList[i] + 1, bassList[i + 1])
        }
    }

    @Test
    fun midiAndMusicXmlExportsAreValidAndXxeFree() {
        GospelReharmPreset.entries.forEach { preset ->
            val prog = GospelNeoSoulEngine.buildProgression(5, preset)
            val midi = GospelNeoSoulEngine.exportMidi(prog)
            assertEquals("MThd", String(midi.copyOfRange(0, 4), Charsets.US_ASCII))
            assertTrue(midi.size > 24)

            val xml = GospelNeoSoulEngine.exportMusicXml(prog)
            assertTrue(xml.contains("<score-partwise"))
            assertFalse(xml.contains("<!DOCTYPE", ignoreCase = true))
            assertFalse(xml.contains("<!ENTITY", ignoreCase = true))
        }
    }

    @Test
    fun quizQuestionsAreCompleteAndValid() {
        assertEquals(6, GospelNeoSoulEngine.quizQuestions.size)
        GospelNeoSoulEngine.quizQuestions.forEach { q ->
            assertTrue(q.prompt.isNotBlank())
            assertEquals(4, q.options.size)
            assertTrue(q.correctIndex in q.options.indices)
            assertTrue(q.explanation.isNotBlank())
        }
    }
}
