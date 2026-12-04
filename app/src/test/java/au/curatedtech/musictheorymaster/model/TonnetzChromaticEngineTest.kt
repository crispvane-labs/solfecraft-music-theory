package au.curatedtech.musictheorymaster.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TonnetzChromaticEngineTest {

    @Test
    fun allPlrAndSlideOperationsAreExactInvolutionsWithMinimalVoiceMotion() {
        val cMaj = TriadState(rootPc = 0, isMinor = false)
        assertEquals(TriadState(0, true), TonnetzChromaticEngine.applyTransform(cMaj, PlrTransform.P))
        assertEquals(TriadState(4, true), TonnetzChromaticEngine.applyTransform(cMaj, PlrTransform.L))
        assertEquals(TriadState(9, true), TonnetzChromaticEngine.applyTransform(cMaj, PlrTransform.R))
        assertEquals(TriadState(1, true), TonnetzChromaticEngine.applyTransform(cMaj, PlrTransform.SLIDE))

        for (pc in 0..11) {
            listOf(false, true).forEach { minor ->
                val s = TriadState(pc, minor)
                PlrTransform.entries.forEach { op ->
                    val next = TonnetzChromaticEngine.applyTransform(s, op)
                    assertEquals(s, TonnetzChromaticEngine.applyTransform(next, op))
                }
            }
        }
        assertEquals(1, TonnetzChromaticEngine.parsimoniousVoiceDistance(cMaj, TonnetzChromaticEngine.applyTransform(cMaj, PlrTransform.L)))
        assertEquals(2, TonnetzChromaticEngine.parsimoniousVoiceDistance(cMaj, TonnetzChromaticEngine.applyTransform(cMaj, PlrTransform.R)))
    }

    @Test
    fun chromaticResolutionsAndChainCapsStayBounded() {
        ChromaticChordType.entries.forEach { chrom ->
            val seq = TonnetzChromaticEngine.buildChromaticResolution(60, chrom)
            assertTrue(seq.size in 3..4)
            assertTrue(seq.flatten().all { it in 36..84 })
        }
        val capped = TonnetzChromaticEngine.applyChain(TriadState(0, false), List(100) { PlrTransform.L })
        assertEquals(TonnetzChromaticEngine.MAX_CHAIN_STEPS + 1, capped.size)
    }
}
