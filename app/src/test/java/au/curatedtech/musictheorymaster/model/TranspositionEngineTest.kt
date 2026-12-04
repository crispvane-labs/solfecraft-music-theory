package au.curatedtech.musictheorymaster.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TranspositionEngineTest {

    @Test
    fun concertAndWrittenTranspositionComputesExactSemitonesAndKeySignatures() {
        val bbConcertToWritten = TranspositionEngine.transposeNote(
            sourceMidi = 60,
            instrument = TransposingInstrument.BbInstrument,
            direction = TranspositionDirection.ConcertToWritten,
            sourceKeySpecId = "0",
        )
        assertEquals(62, bbConcertToWritten.targetMidi)
        assertEquals("2s", bbConcertToWritten.targetKeySpec.id)

        val fHornConcertToWritten = TranspositionEngine.transposeNote(
            sourceMidi = 60,
            instrument = TransposingInstrument.FHorn,
            direction = TranspositionDirection.ConcertToWritten,
            sourceKeySpecId = "1f",
        )
        assertEquals(67, fHornConcertToWritten.targetMidi)
        assertEquals("0", fHornConcertToWritten.targetKeySpec.id)

        val roundTrip = TranspositionEngine.transposeNote(
            sourceMidi = bbConcertToWritten.targetMidi,
            instrument = TransposingInstrument.BbInstrument,
            direction = TranspositionDirection.WrittenToConcert,
        )
        assertEquals(60, roundTrip.targetMidi)
    }

    @Test
    fun transpositionDrillDeckProducesEightValidFourChoiceQuestions() {
        val deck = TranspositionEngine.buildTranspositionDrillDeck(count = 8, seed = 1)
        assertEquals(8, deck.size)
        deck.forEach { q ->
            assertEquals(4, q.choices.distinct().size)
            assertTrue(q.correctChoice in q.choices)
        }
    }
}
