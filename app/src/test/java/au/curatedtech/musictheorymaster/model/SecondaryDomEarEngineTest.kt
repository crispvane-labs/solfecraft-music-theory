package au.curatedtech.musictheorymaster.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SecondaryDomEarEngineTest {

    @Test
    fun cyclesAllSixSecondaryTonicizationTypesWithBoundedProgressions() {
        val seen = mutableSetOf<SecondaryTonicizationType>()
        for (round in 0 until SecondaryTonicizationType.entries.size) {
            val ch = SecondaryDomEarEngine.buildChallenge(round)
            seen.add(ch.target)
            assertEquals(4, ch.fullProgressionMidis.size)
            assertEquals(2, ch.targetResolutionCueMidis.size)
            assertEquals(6, ch.allChoices.size)
            assertTrue(ch.fullProgressionMidis.flatten().all { it in SecondaryDomEarEngine.MIN_MIDI..SecondaryDomEarEngine.MAX_MIDI })
        }
        assertEquals(SecondaryTonicizationType.entries.toSet(), seen)
    }

    @Test
    fun quizQuestionsAreComplete() {
        assertEquals(6, SecondaryDomEarEngine.quizQuestions.size)
        assertTrue(SecondaryDomEarEngine.quizQuestions.all { it.options.size == 4 && it.correctIndex in 0..3 })
    }
}
