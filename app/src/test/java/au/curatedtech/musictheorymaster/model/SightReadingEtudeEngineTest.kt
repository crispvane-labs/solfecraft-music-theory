package au.curatedtech.musictheorymaster.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SightReadingEtudeEngineTest {

    @Test
    fun generatesDeterministicDiatonicEtudesAcrossAllClefsAndGrades() {
        StaffClefMode.entries.forEach { clef ->
            val range = SightReadingEtudeEngine.rangeForClef(clef)
            SightReadingGrade.entries.forEach { grade ->
                val e1 = SightReadingEtudeEngine.generateEtude(clef, "F", grade, seed = 7L)
                val e2 = SightReadingEtudeEngine.generateEtude(clef, "F", grade, seed = 7L)
                assertEquals(e1.targetMidis, e2.targetMidis)
                assertEquals(grade.noteCount, e1.targetMidis.size)
                assertTrue(e1.targetMidis.all { it in range })
                // Starts and ends on F tonic (pitch class 5)
                assertEquals(5, e1.targetMidis.first() % 12)
                assertEquals(5, e1.targetMidis.last() % 12)
            }
        }
    }

    @Test
    fun pitchClassMatcherValidatesOctaveEquivalentInputsAndRejectsFuzz() {
        assertTrue(SightReadingEtudeEngine.pitchClassMatches("C4", 48))
        assertTrue(SightReadingEtudeEngine.pitchClassMatches("C#", 61))
        assertFalse(SightReadingEtudeEngine.pitchClassMatches("D", 60))
        assertFalse(SightReadingEtudeEngine.pitchClassMatches("../C4", 60))
        assertFalse(SightReadingEtudeEngine.pitchClassMatches("\u0000", 60))
    }
}
