package au.curatedtech.musictheorymaster.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ChromaticPreDominantEngineTest {

    @Test
    fun allAug6AndNeapolitanKindsResolveOutwardOrProperlyAcrossKeys() {
        for (kind in PreDominantKind.entries) {
            val resCad = ChromaticPreDominantEngine.analyze(0, kind, PreDominantResolutionMode.ViaCadential64)
            assertTrue(resCad.steps.size >= 3)
            assertFalse(resCad.hasParallelFifthsWarning)
            assertTrue(resCad.steps.all { st -> st.midis.all { it in 36..84 } })
        }

        val gerDirect = ChromaticPreDominantEngine.analyze(0, PreDominantKind.GermanAug6, PreDominantResolutionMode.DirectToV)
        assertTrue(gerDirect.hasParallelFifthsWarning)

        val frDirect = ChromaticPreDominantEngine.analyze(0, PreDominantKind.FrenchAug6, PreDominantResolutionMode.DirectToV)
        assertFalse(frDirect.hasParallelFifthsWarning)
    }

    @Test
    fun enharmonicPivotModulatesToFlatTwoMajorAndExportsSafely() {
        val pivot = ChromaticPreDominantEngine.analyze(
            keyRootPc = 0,
            kind = PreDominantKind.GermanAug6,
            resolutionMode = PreDominantResolutionMode.EnharmonicPivot,
        )
        assertEquals("D♭", pivot.steps.last().chordSymbol)
        val midi = ChromaticPreDominantEngine.exportMidi(pivot)
        assertEquals("MThd", String(midi.sliceArray(0..3), Charsets.US_ASCII))
        val xml = ChromaticPreDominantEngine.exportMusicXml(pivot)
        assertTrue("<score-partwise" in xml)
        assertFalse("<!ENTITY" in xml)
        assertEquals(6, ChromaticPreDominantEngine.quizQuestions.size)
    }
}
