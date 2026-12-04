package au.curatedtech.musictheorymaster.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SolfegeCatalogTest {

    @Test
    fun quizDeckProvidesValidCadenceContextAndPitchClassMatching() {
        val deck = SolfegeCatalog.quizDeck
        assertEquals(10, deck.size)
        deck.forEach { q ->
            assertEquals(4, q.cadenceSetupMidi.size)
            assertEquals(q.tonicMidi + q.targetDegree.semitoneOffset, q.targetMidi)
            assertTrue(q.resolutionMidi.isNotEmpty())
            assertEquals(q.targetDegree, SolfegeCatalog.matchesMidiPitchClass(q.targetMidi, q))
            assertEquals(q.targetDegree, SolfegeCatalog.matchesMidiPitchClass(q.targetMidi - 12, q))
        }

        val cMajorQuestion = deck.first { it.tonicMidi == 60 }
        assertNull(SolfegeCatalog.matchesMidiPitchClass(61, cMajorQuestion))
        assertEquals(ScaleDegreeItem.Ti, SolfegeCatalog.matchesMidiPitchClass(71, cMajorQuestion))
    }
}
