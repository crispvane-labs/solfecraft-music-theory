package au.curatedtech.musictheorymaster.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TensionColorEarEngineTest {

    @Test
    fun cyclesThroughAllEightTensionQualitiesWithFourUniqueChoices() {
        val seenTargets = mutableSetOf<TensionColorType>()
        for (round in 0 until TensionColorType.entries.size) {
            val ch = TensionColorEarEngine.buildChallenge(round)
            seenTargets.add(ch.target)
            assertEquals(4, ch.choices.distinct().size)
            assertTrue(ch.target in ch.choices)
            assertEquals(3, ch.shellThenTensionSequence.size)
            assertTrue(ch.fullChordMidis.all { it in TensionColorEarEngine.MIN_CHORD_MIDI..TensionColorEarEngine.MAX_CHORD_MIDI })
        }
        assertEquals(TensionColorType.entries.toSet(), seenTargets)
    }

    @Test
    fun quizQuestionsAreComplete() {
        assertEquals(6, TensionColorEarEngine.quizQuestions.size)
        TensionColorEarEngine.quizQuestions.forEach { q ->
            assertEquals(4, q.options.size)
            assertTrue(q.correctIndex in q.options.indices)
            assertTrue(q.explanation.isNotBlank())
        }
    }
}
