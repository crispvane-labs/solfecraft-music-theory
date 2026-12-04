package au.curatedtech.musictheorymaster.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PianoFingeringEngineTest {

    @Test
    fun allTwelveKeysAndFivePatternsProduceValidOneThroughFiveFingerings() {
        for ((_, pc) in PianoFingeringEngine.keyOrder) {
            for (pattern in FingeringPatternKind.entries) {
                val spec = PianoFingeringEngine.buildSpec(pc, pattern)
                assertEquals(spec.noteMidis.size, spec.rhFingers.size)
                assertEquals(spec.noteMidis.size, spec.lhFingers.size)
                assertTrue(spec.rhFingers.all { it in 1..5 })
                assertTrue(spec.lhFingers.all { it in 1..5 })
                assertTrue(spec.noteMidis.all { it in 48..84 })
            }
        }
    }

    @Test
    fun nonCClassicalExceptionsMatchStandardFingeringsAndBoundsClamp() {
        val fMaj = PianoFingeringEngine.buildSpec(5, FingeringPatternKind.MajorScale)
        assertEquals(listOf(1, 2, 3, 4, 1, 2, 3, 4), fMaj.rhFingers)
        assertTrue(4 in fMaj.rhPivotIndices)

        val bMaj = PianoFingeringEngine.buildSpec(11, FingeringPatternKind.MajorScale)
        assertEquals(listOf(4, 3, 2, 1, 4, 3, 2, 1), bMaj.lhFingers)
        assertTrue(4 in bMaj.lhPivotIndices)

        val clamped = PianoFingeringEngine.buildSpec(-999, FingeringPatternKind.MinorArpeggio)
        assertTrue(clamped.rootPc in 0..11)
        assertEquals(4, clamped.noteMidis.size)
        val audition = PianoFingeringEngine.auditionMidis(clamped)
        assertTrue(audition.size <= 15 && audition.all { it in 48..84 })
    }
}
