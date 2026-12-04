package au.curatedtech.musictheorymaster.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AdvancedEarLabCatalogTest {

    @Test
    fun colorChordsCompoundIntervalsAndTwoVoiceBassDecksAreCompleteAndValid() {
        val colorDeck = AdvancedEarLabCatalog.colorChordDeck
        assertEquals(8, colorDeck.size)
        colorDeck.forEach { q ->
            assertEquals(4, q.choices.distinct().size)
            assertTrue(q.targetQuality in q.choices)
            assertTrue(q.chordMidi.size >= 3)
        }

        val compoundDeck = AdvancedEarLabCatalog.compoundIntervalDeck
        assertEquals(7, compoundDeck.size)
        compoundDeck.forEach { q ->
            assertTrue(q.targetSpec.semitones in 13..21)
            assertEquals(4, q.choices.distinct().size)
            assertTrue(q.targetSpec in q.choices)
        }

        val bassDeck = AdvancedEarLabCatalog.twoVoiceBassDeck
        assertEquals(8, bassDeck.size)
        bassDeck.forEach { q ->
            assertEquals(q.bassMidi.size, q.sopranoMidi.size)
            assertEquals(4, q.choices.distinct().size)
            assertTrue(q.bassAnswerLabel in q.choices)
        }
    }
}
