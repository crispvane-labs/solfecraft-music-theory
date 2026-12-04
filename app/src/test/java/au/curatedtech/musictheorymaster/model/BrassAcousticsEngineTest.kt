package au.curatedtech.musictheorymaster.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BrassAcousticsEngineTest {

    @Test
    fun valveAndSlideCombinationsMatchExpectedConcertAndWrittenTranspositions() {
        // Trumpet Bb: Written G4 (Partial 3, Open) sounds F4 (MIDI 65)
        val openP3 = BrassAcousticsEngine.buildActiveNode(
            BrassInstrumentSpec.TrumpetBb,
            BrassAcousticsEngine.valveOptions[0],
            partial = 3,
        )
        assertEquals(65, openP3.concertMidi)
        assertEquals(67, openP3.writtenMidi)

        // Trumpet Valves 1+3 (-5st) on Partial 3 sounds concert C4 (60), written D4 (62), and warns sharp bias
        val v13 = BrassAcousticsEngine.valveOptions.first { it.shortTag == "1+3" }
        val node13 = BrassAcousticsEngine.buildActiveNode(BrassInstrumentSpec.TrumpetBb, v13, partial = 3)
        assertEquals(60, node13.concertMidi)
        assertEquals(62, node13.writtenMidi)
        assertTrue(node13.totalCentBias >= 15)

        // Horn in F: Open Partial 4 sounds F3 (53), written C4 (60)
        val hornP4 = BrassAcousticsEngine.buildActiveNode(
            BrassInstrumentSpec.HornInF,
            BrassAcousticsEngine.valveOptions[0],
            partial = 4,
        )
        assertEquals(53, hornP4.concertMidi)
        assertEquals(60, hornP4.writtenMidi)
    }

    @Test
    fun seventhPartialFlatIntonationAndAlternatesRemainBounded() {
        val tbn = BrassInstrumentSpec.TenorTrombone
        val pos1 = BrassAcousticsEngine.slideOptions[0]
        val p7 = BrassAcousticsEngine.buildActiveNode(tbn, pos1, partial = 7)
        assertTrue(p7.totalCentBias <= -30)

        BrassInstrumentSpec.entries.forEach { inst ->
            BrassAcousticsEngine.optionsForInstrument(inst).forEach { opt ->
                val series = BrassAcousticsEngine.buildTubeSeries(inst, opt)
                assertEquals(7, series.size)
                assertTrue(series.all { it.concertMidi in BrassAcousticsEngine.MIN_BRASS_MIDI..BrassAcousticsEngine.MAX_BRASS_MIDI })
            }
        }
        assertFalse(BrassAcousticsEngine.quizQuestions.size < 6)
    }
}
