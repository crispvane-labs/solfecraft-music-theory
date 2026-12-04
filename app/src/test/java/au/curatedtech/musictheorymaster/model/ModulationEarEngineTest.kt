package au.curatedtech.musictheorymaster.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ModulationEarEngineTest {

    @Test
    fun modulationEarDeckCoversAllFiveDestinationsWithinSafeMidiBounds() {
        val deck = ModulationEarEngine.deck
        assertEquals(12, deck.size)
        val covered = deck.map { it.destination }.toSet()
        assertEquals(ModulationDestinationKind.entries.toSet(), covered)

        deck.forEach { prompt ->
            assertTrue(prompt.progressionChords.size == 4)
            assertTrue(prompt.progressionChords.flatten().all { it in 43..84 })
            assertTrue(prompt.originalTonicMidi.all { it in 43..84 })
            assertTrue(prompt.newTonicMidi.all { it in 43..84 })
            assertTrue(prompt.pivotDescription.isNotBlank())
        }
    }
}
