package au.curatedtech.musictheorymaster.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SeventhInversionEarEngineTest {

    @Test
    fun allInversionsPlaceExactChordFactorInBassWithinBounds() {
        listOf(0, 2, 5, 7, 10).forEach { rootPc ->
            SeventhEarQuality.entries.forEach { quality ->
                SeventhChordInversion.entries.forEachIndexed { invIdx, inv ->
                    val midis = SeventhInversionEarEngine.buildVoicingMidis(rootPc, quality, inv)
                    assertEquals(4, midis.size)
                    assertTrue(midis == midis.sorted())
                    assertTrue(midis.all { it in SeventhInversionEarEngine.MIN_MIDI..SeventhInversionEarEngine.MAX_MIDI })
                    val expectedBassPc = (rootPc + quality.intervals[invIdx]) % 12
                    assertEquals(expectedBassPc, midis.first() % 12)
                }
            }
        }
    }

    @Test
    fun challengesAndQuizDeckAreCompleteAndValid() {
        for (r in 0 until 12) {
            val ch = SeventhInversionEarEngine.buildChallenge(r)
            assertEquals(4, ch.chordMidis.size)
            assertEquals(ch.chordMidis.first(), ch.bassNoteMidi)
        }
        assertFalse(SeventhInversionEarEngine.quizQuestions.size < 6)
    }
}
