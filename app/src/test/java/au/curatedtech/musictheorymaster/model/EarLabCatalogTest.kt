package au.curatedtech.musictheorymaster.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class EarLabCatalogTest {

    @Test
    fun intervalQuizDecksGenerateTenValidQuestionsForEveryDirection() {
        IntervalDirection.entries.forEach { dir ->
            val deck = EarLabCatalog.intervalQuizDeck(dir)
            assertEquals(10, deck.size)
            deck.forEach { q ->
                assertEquals(4, q.choices.size)
                assertTrue(q.targetInterval in q.choices)
                when (dir) {
                    IntervalDirection.Ascending -> {
                        assertEquals(2, q.playbackSequence.size)
                        assertTrue(q.playbackSequence[0][0] < q.playbackSequence[1][0])
                    }
                    IntervalDirection.Descending -> {
                        assertEquals(2, q.playbackSequence.size)
                        assertTrue(q.playbackSequence[0][0] > q.playbackSequence[1][0])
                    }
                    IntervalDirection.Harmonic -> {
                        assertEquals(1, q.playbackSequence.size)
                        assertEquals(2, q.playbackSequence[0].size)
                    }
                }
            }
        }
    }

    @Test
    fun melodicRecallPhrasesArePlayableInKeybedAndEvaluatedAccurately() {
        val phrases = EarLabCatalog.melodicRecallPhrases
        assertEquals(8, phrases.size)
        val validIds = MusicTheoryCatalog.pianoNotes.map { it.id }.toSet()
        phrases.forEach { phrase ->
            assertEquals(phrase.midiNotes.size, phrase.noteIds.size)
            assertTrue(phrase.noteIds.size in 3..5)
            phrase.noteIds.forEach { id ->
                assertTrue("Expected $id inside standard 1-octave keybed", id in validIds)
            }
        }

        val first = phrases.first()
        val perfect = EarLabCatalog.evaluateMelodicRecall(first.noteIds, first.noteIds)
        assertTrue(perfect.exactMatch)
        assertEquals(first.noteIds.size, perfect.matchedCount)
        assertEquals(20, perfect.xpAward)

        val partial = EarLabCatalog.evaluateMelodicRecall(first.noteIds, listOf(first.noteIds[0], "F", first.noteIds[2]))
        assertFalse(partial.exactMatch)
        assertEquals(2, partial.matchedCount)
    }
}
