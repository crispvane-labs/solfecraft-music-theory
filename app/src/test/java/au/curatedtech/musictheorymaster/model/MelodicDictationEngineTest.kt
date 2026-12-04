package au.curatedtech.musictheorymaster.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class MelodicDictationEngineTest {

    @Test
    fun allEightDictationItemsFitKeybedRangeAndRoundTripCanonicalIds() {
        assertEquals(8, MelodicDictationEngine.items.size)
        DictationDifficulty.entries.forEach { diff ->
            assertTrue(MelodicDictationEngine.items.any { it.difficulty == diff })
        }
        MelodicDictationEngine.items.forEach { item ->
            assertTrue(item.targetMidis.all { it in 60..72 })
            val ids = item.targetNoteIds
            assertEquals(item.targetMidis.size, ids.size)
            ids.forEachIndexed { idx, id ->
                assertEquals(item.targetMidis[idx], MelodicDictationEngine.safeNoteIdToMidi(id))
            }
        }
    }

    @Test
    fun evaluateScoresExactMatchAndDetectsFirstMismatchAccurately() {
        val item = MelodicDictationEngine.items.first()
        val exact = MelodicDictationEngine.evaluate(item.targetMidis, item.targetNoteIds)
        assertTrue(exact.exactMatch)
        assertEquals(100, exact.scorePercent)
        assertNull(exact.firstMismatchIndex)

        val edited = item.targetNoteIds.toMutableList()
        edited[2] = MusicTheoryCatalog.canonicalNoteId(61)
        val mismatch = MelodicDictationEngine.evaluate(item.targetMidis, edited)
        assertFalse(mismatch.exactMatch)
        assertEquals(2, mismatch.firstMismatchIndex)
    }

    @Test
    fun evaluateHandlesEmptyOversizedAndInvalidIdsSafely() {
        val target = listOf(60, 62, 64, 65)
        val emptyEval = MelodicDictationEngine.evaluate(target, emptyList())
        assertFalse(emptyEval.exactMatch)
        assertEquals(0, emptyEval.scorePercent)

        val junkEval = MelodicDictationEngine.evaluate(target, listOf("INVALID", "", "C99", "F", "EXTRA"))
        assertFalse(junkEval.exactMatch)
        assertEquals(0, junkEval.firstMismatchIndex)
        // Slot 0 INVALID must NOT match target 60 (C4), only slot 3 "F" matches 65 -> 25%
        assertEquals(25, junkEval.scorePercent)
    }

    @Test
    fun buildTonicAndMelodySequencePrependsTonicTriadAndIncludesAllNotes() {
        MelodicDictationEngine.items.forEach { item ->
            val seq = MelodicDictationEngine.buildTonicAndMelodySequence(item)
            assertEquals(1 + item.targetMidis.size, seq.size)
            assertEquals(3, seq.first().size)
            assertEquals(item.targetMidis, seq.drop(1).flatten())
        }
    }
}
