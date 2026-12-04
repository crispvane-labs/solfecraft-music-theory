package au.curatedtech.musictheorymaster.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SymmetricScaleEarEngineTest {

    @Test
    fun distinctTranspositionCountsMatchTheoreticalSymmetry() {
        assertEquals(2, SymmetricScaleEarEngine.distinctTranspositions(SymmetricScaleType.WholeTone))
        assertEquals(3, SymmetricScaleEarEngine.distinctTranspositions(SymmetricScaleType.HalfWholeDiminished))
        assertEquals(3, SymmetricScaleEarEngine.distinctTranspositions(SymmetricScaleType.WholeHalfDiminished))
        assertEquals(4, SymmetricScaleEarEngine.distinctTranspositions(SymmetricScaleType.AugmentedSym))
        assertEquals(12, SymmetricScaleEarEngine.distinctTranspositions(SymmetricScaleType.AlteredDominant))
        assertEquals(12, SymmetricScaleEarEngine.distinctTranspositions(SymmetricScaleType.LydianDominant))
    }

    @Test
    fun challengesAndScaleMidisAreBoundedAndValidForAllModes() {
        for (round in 0 until 12) {
            val ch = SymmetricScaleEarEngine.buildChallenge(round)
            assertTrue(ch.scaleMidis.all { it in SymmetricScaleEarEngine.MIN_MIDI..SymmetricScaleEarEngine.MAX_MIDI })
            assertTrue(ch.voicingMidis.all { it in SymmetricScaleEarEngine.MIN_MIDI..SymmetricScaleEarEngine.MAX_MIDI })
        }

        val midi = SymmetricScaleEarEngine.exportMidi(7, SymmetricScaleType.AlteredDominant)
        assertTrue(midi.size >= 14 && midi[0] == 'M'.code.toByte())
        assertFalse(SymmetricScaleEarEngine.quizQuestions.size < 6)
    }
}
