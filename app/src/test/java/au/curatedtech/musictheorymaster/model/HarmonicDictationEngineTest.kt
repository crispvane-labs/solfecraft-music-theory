package au.curatedtech.musictheorymaster.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class HarmonicDictationEngineTest {

    @Test
    fun allNineItemsHaveValidChordsPalettesAndThreePerTier() {
        assertEquals(9, HarmonicDictationEngine.items.size)
        HarmonicDictationTier.entries.forEach { tier ->
            assertEquals(3, HarmonicDictationEngine.items.count { it.tier == tier })
        }
        HarmonicDictationEngine.items.forEach { item ->
            assertEquals(4, item.expectedRomans.size)
            assertEquals(4, item.chordsMidi.size)
            assertEquals(4, item.bassHintNotes.size)
            assertTrue(item.expectedRomans.all { it in item.paletteRomans })
            assertEquals(5, HarmonicDictationEngine.buildTonicAndProgressionSequence(item).size)
            assertEquals(4, HarmonicDictationEngine.buildBassSequence(item).size)
        }
    }

    @Test
    fun evaluateScoresExactPartialEmptyAndMalformedInputsSafely() {
        val item = HarmonicDictationEngine.items.first()
        val exact = HarmonicDictationEngine.evaluate(item.expectedRomans, item.expectedRomans)
        assertTrue(exact.exactMatch)
        assertEquals(100, exact.scorePercent)
        assertNull(exact.firstMismatchIndex)

        val partial = HarmonicDictationEngine.evaluate(
            item.expectedRomans,
            listOf(item.expectedRomans[0], "ii", item.expectedRomans[2], item.expectedRomans[3]),
        )
        assertFalse(partial.exactMatch)
        assertEquals(75, partial.scorePercent)
        assertEquals(1, partial.firstMismatchIndex)

        val emptyEval = HarmonicDictationEngine.evaluate(item.expectedRomans, emptyList())
        assertFalse(emptyEval.exactMatch)
        assertEquals(0, emptyEval.scorePercent)
    }
}
