package au.curatedtech.musictheorymaster.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ChromaticIntonationEngineTest {

    @Test
    fun centsToFrequencyAndBeatsSanitizeAndComputeAccurately() {
        assertEquals(440.0, ChromaticIntonationEngine.centsToFrequency(440.0, 0), 0.01)
        val sharp25 = ChromaticIntonationEngine.centsToFrequency(440.0, 25)
        assertTrue(sharp25 > 445.0 && sharp25 < 448.0)
        val beat = ChromaticIntonationEngine.beatFrequencyHz(440.0, sharp25)
        assertTrue(beat in 5.0..8.0)

        // Adversarial NaN / Infinity / extreme frequency bounds
        val safeNan = ChromaticIntonationEngine.centsToFrequency(Double.NaN, 999)
        assertTrue(safeNan.isFinite() && safeNan in ChromaticIntonationEngine.MIN_HZ..ChromaticIntonationEngine.MAX_HZ)
        assertEquals(0.0, ChromaticIntonationEngine.beatFrequencyHz(Double.POSITIVE_INFINITY, 440.0), 0.001)
    }

    @Test
    fun chromaticAndIntonationDecksCoverAllDegreesAndVerdicts() {
        assertEquals(10, ChromaticIntonationEngine.chromaticDeck.size)
        assertEquals(10, ChromaticIntonationEngine.intonationDeck.size)
        val kinds = ChromaticIntonationEngine.chromaticDeck.map { it.targetDegree }.toSet()
        assertEquals(ChromaticDegreeSpec.entries.toSet(), kinds)

        val verdicts = ChromaticIntonationEngine.intonationDeck.map { it.expectedVerdict }.toSet()
        assertEquals(IntonationVerdict.entries.toSet(), verdicts)
    }
}
