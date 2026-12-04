package au.curatedtech.musictheorymaster.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class OrchestralScoreReadingEngineTest {

    @Test
    fun cClefsPlaceMiddleCOnExactStaffLinesAndCalculateTranspositionsCorrectly() {
        // Line indices bottom-to-top are steps 0, 2, 4, 6, 8
        assertEquals(4, OrchestralScoreReadingEngine.diatonicStepsFromBottomLine(60, ScoreClefType.AltoC))
        assertEquals(6, OrchestralScoreReadingEngine.diatonicStepsFromBottomLine(60, ScoreClefType.TenorC))
        assertEquals(0, OrchestralScoreReadingEngine.diatonicStepsFromBottomLine(60, ScoreClefType.SopranoC))
        assertEquals(-2, OrchestralScoreReadingEngine.diatonicStepsFromBottomLine(60, ScoreClefType.TrebleBbClarinet))

        // Sounding pitches
        assertEquals(70, OrchestralScoreReadingEngine.soundingConcertMidi(72, ScoreClefType.TrebleBbClarinet))
        assertEquals(60, OrchestralScoreReadingEngine.soundingConcertMidi(67, ScoreClefType.TrebleFHorn))
        assertEquals(63, OrchestralScoreReadingEngine.soundingConcertMidi(72, ScoreClefType.TrebleEbAltoSax))

        // Round-trip Concert -> Written -> Concert
        val written = OrchestralScoreReadingEngine.writtenFromConcertMidi(60, ScoreClefType.TrebleFHorn)
        assertEquals(60, OrchestralScoreReadingEngine.soundingConcertMidi(written, ScoreClefType.TrebleFHorn))
    }

    @Test
    fun quizDeckAndExtremeMidiInputsStaySafelyClamped() {
        val deck = OrchestralScoreReadingEngine.buildQuizDeck(seed = 3, count = 8)
        assertEquals(8, deck.size)
        assertTrue(deck.all { it.options.size == 4 && it.correctIndex in 0..3 })

        assertTrue(OrchestralScoreReadingEngine.soundingConcertMidi(-999, ScoreClefType.TrebleEbAltoSax) in 36..96)
        assertTrue(OrchestralScoreReadingEngine.soundingConcertMidi(999, ScoreClefType.AltoC) in 36..96)
        assertTrue(OrchestralScoreReadingEngine.diatonicStepsFromBottomLine(-500, ScoreClefType.TenorC) in -6..14)
    }
}
