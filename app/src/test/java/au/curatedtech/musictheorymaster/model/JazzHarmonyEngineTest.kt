package au.curatedtech.musictheorymaster.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class JazzHarmonyEngineTest {

    @Test
    fun allSixKeysAndFourStylesBuildValidSortedVoicingsInRange() {
        JazzKeyCenter.entries.forEach { key ->
            JazzProgressionStyle.entries.forEach { style ->
                val progression = JazzHarmonyEngine.buildProgression(key, style)
                assertEquals("Expected 3 steps for $key $style", 3, progression.size)
                progression.forEach { step ->
                    JazzVoicingDensity.entries.forEach { density ->
                        val midis = step.midisFor(density)
                        assertTrue(midis.size >= 3)
                        assertEquals(midis.sorted(), midis)
                        assertTrue("MIDI out of range $midis", midis.all { it in 44..84 })
                    }
                }
            }
        }
    }

    @Test
    fun tritoneSubstituteSharesExactGuideToneTritoneAcrossAllKeys() {
        JazzKeyCenter.entries.forEach { key ->
            val standard = JazzHarmonyEngine.buildProgression(key, JazzProgressionStyle.StandardTwoFiveOne)
            val tritone = JazzHarmonyEngine.buildProgression(key, JazzProgressionStyle.TritoneSub)
            val v7 = standard[1]
            val b2 = tritone[1]
            val v7Guides = setOf(v7.guideThirdMidi % 12, v7.guideSeventhMidi % 12)
            val b2Guides = setOf(b2.guideThirdMidi % 12, b2.guideSeventhMidi % 12)
            assertEquals("Expected identical guide-tone tritone for ${key.label}", v7Guides, b2Guides)
            assertEquals("♭II7", b2.roman)
        }
    }

    @Test
    fun miniKeybedMappingUsesOnlyCanonicalMiniKeyIds() {
        val allowed = setOf("C", "Db", "D", "Eb", "E", "F", "Gb", "G", "Ab", "A", "Bb", "B")
        for (midi in 0..127) {
            assertTrue(JazzHarmonyEngine.miniKeybedId(midi) in allowed)
        }
    }

    @Test
    fun allEightJazzQuizQuestionsHaveValidOptions() {
        assertEquals(8, JazzHarmonyEngine.quizQuestions.size)
        JazzHarmonyEngine.quizQuestions.forEach { q ->
            assertEquals(4, q.options.size)
            assertEquals(4, q.options.distinct().size)
            assertTrue(q.correctIndex in 0..3)
            assertTrue(q.explanation.isNotBlank())
        }
    }
}
