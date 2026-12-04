package au.curatedtech.musictheorymaster.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ForteSetRelationsEngineTest {

    @Test
    fun allIntervalTetrachordsAndZPairsComputeExactVectorsComplementsAndEquivalence() {
        val vecA = ForteSetRelationsEngine.intervalClassVector(listOf(0, 1, 4, 6))
        val vecB = ForteSetRelationsEngine.intervalClassVector(listOf(0, 1, 3, 7))
        assertEquals(listOf(1, 1, 1, 1, 1, 1), vecA)
        assertEquals(vecA, vecB)
        assertTrue(ForteSetRelationsEngine.areZRelated(listOf(0, 1, 4, 6), listOf(0, 1, 3, 7)))
        assertEquals(8, ForteSetRelationsEngine.complementSet(listOf(0, 1, 4, 6)).size)

        // Major & Minor triads are TnI equivalent (3-11), NOT Z-related
        assertFalse(ForteSetRelationsEngine.areZRelated(listOf(0, 4, 7), listOf(0, 3, 7)))
        assertEquals(listOf(0, 3, 7), ForteSetRelationsEngine.primeForm(listOf(0, 4, 7)))
    }

    @Test
    fun normalizationClampsNegativeAndDuplicatePitchClassesCleanly() {
        val norm = ForteSetRelationsEngine.normalizePcs(listOf(-12, 12, 13, -11, 25))
        assertEquals(listOf(0, 1), norm)
        assertEquals(6, ForteSetRelationsEngine.quizQuestions.size)
    }
}
