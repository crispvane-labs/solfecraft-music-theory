package au.curatedtech.musictheorymaster.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CadenceInversionCatalogTest {

    @Test
    fun invertChordMidiMovesBassNotesUpByOneOctaveCorrectly() {
        val cMajor = listOf(60, 64, 67) // C4 E4 G4
        assertEquals(listOf(60, 64, 67), invertChordMidi(cMajor, ChordInversion.RootPosition))
        assertEquals(listOf(64, 67, 72), invertChordMidi(cMajor, ChordInversion.FirstInversion))
        assertEquals(listOf(67, 72, 76), invertChordMidi(cMajor, ChordInversion.SecondInversion))

        // Unsorted input still produces sorted voicing
        assertEquals(listOf(64, 67, 72), invertChordMidi(listOf(67, 60, 64), ChordInversion.FirstInversion))
    }

    @Test
    fun inversionQuizDeckCoversRootFirstAndSecondInversionsCleanly() {
        val deck = CadenceInversionCatalog.inversionQuizDeck
        assertEquals(8, deck.size)
        val coveredInversions = deck.map { it.targetInversion }.toSet()
        assertEquals(ChordInversion.entries.toSet(), coveredInversions)
        deck.forEach { q ->
            assertEquals(3, q.targetMidiNotes.size)
            assertEquals(q.targetMidiNotes.sorted(), q.targetMidiNotes)
            assertTrue(q.bassPitchClass in q.highlightedPitchClasses)
        }
    }

    @Test
    fun cadenceQuizDeckCoversAllFourCadenceTypesWithThreeChordsEach() {
        val deck = CadenceInversionCatalog.cadenceQuizDeck
        assertEquals(8, deck.size)
        val coveredTypes = deck.map { it.targetCadence }.toSet()
        assertEquals(CadenceType.entries.toSet(), coveredTypes)
        deck.forEach { q ->
            assertEquals(3, q.chordSequenceMidi.size)
            assertEquals(3, q.chordNames.size)
        }
    }
}
