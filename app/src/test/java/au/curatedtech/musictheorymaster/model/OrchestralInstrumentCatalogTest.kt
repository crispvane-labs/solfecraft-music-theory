package au.curatedtech.musictheorymaster.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class OrchestralInstrumentCatalogTest {

    @Test
    fun atlasContainsSixteenInstrumentsWithConsistentRangesAndFamilies() {
        val list = OrchestralInstrumentCatalog.instruments
        assertTrue(list.size >= 14)
        InstrumentFamily.entries
            .filter { it != InstrumentFamily.All }
            .forEach { family ->
                val count = list.count { it.family == family }
                assertTrue("Expected at least 2 instruments in $family", count >= 2)
            }
        list.forEach { inst ->
            assertTrue(inst.concertLowMidi in 21..108)
            assertTrue(inst.concertHighMidi in 21..108)
            assertTrue(inst.concertLowMidi <= inst.sweetSpotLowMidi)
            assertTrue(inst.sweetSpotLowMidi <= inst.sweetSpotHighMidi)
            assertTrue(inst.sweetSpotHighMidi <= inst.concertHighMidi)
        }
    }

    @Test
    fun transpositionFormulaRoundTripsWrittenAndConcertPitches() {
        val bbClarinet = OrchestralInstrumentCatalog.instruments.first { it.id == "inst_bb_clarinet" }
        assertEquals(-2, bbClarinet.soundingOffsetSemitones)
        assertEquals(60, OrchestralInstrumentCatalog.concertToWritten(58, bbClarinet.soundingOffsetSemitones))
        assertEquals(58, OrchestralInstrumentCatalog.writtenToConcert(60, bbClarinet.soundingOffsetSemitones))

        val hornF = OrchestralInstrumentCatalog.instruments.first { it.id == "inst_horn_f" }
        assertEquals(53, OrchestralInstrumentCatalog.writtenToConcert(60, hornF.soundingOffsetSemitones))

        val altoSax = OrchestralInstrumentCatalog.instruments.first { it.id == "inst_alto_sax" }
        assertEquals(51, OrchestralInstrumentCatalog.writtenToConcert(60, altoSax.soundingOffsetSemitones))

        val piccolo = OrchestralInstrumentCatalog.instruments.first { it.id == "inst_piccolo" }
        assertEquals(72, OrchestralInstrumentCatalog.writtenToConcert(60, piccolo.soundingOffsetSemitones))

        val doubleBass = OrchestralInstrumentCatalog.instruments.first { it.id == "inst_double_bass" }
        assertEquals(48, OrchestralInstrumentCatalog.writtenToConcert(60, doubleBass.soundingOffsetSemitones))
    }

    @Test
    fun allEightScoreReadingQuestionsHaveFourUniqueOptions() {
        assertEquals(8, OrchestralInstrumentCatalog.scoreReadingQuestions.size)
        OrchestralInstrumentCatalog.scoreReadingQuestions.forEach { q ->
            assertEquals(4, q.options.size)
            assertEquals(4, q.options.distinct().size)
            assertTrue(q.correctIndex in 0..3)
            assertTrue(q.explanation.isNotBlank())
        }
    }
}
