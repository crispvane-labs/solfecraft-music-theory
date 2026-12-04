package au.curatedtech.musictheorymaster.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ChordScaleAnalyzerTest {

    @Test
    fun detectsRootPositionSlashInversionsAndMajorSeventhChords() {
        val cMaj = ChordScaleAnalyzer.analyze(listOf(60, 64, 67))
        assertNotNull(cMaj.primaryChord)
        assertEquals("C", cMaj.primaryChord?.displayName)
        assertEquals(false, cMaj.primaryChord?.isInversion)
        assertTrue(cMaj.matchingScales.any { it.displayName == "C Major" })

        val cFirstInv = ChordScaleAnalyzer.analyze(listOf(64, 67, 72))
        assertEquals("C/E", cFirstInv.primaryChord?.displayName)
        assertEquals(true, cFirstInv.primaryChord?.isInversion)

        val gDom7 = ChordScaleAnalyzer.analyze(listOf(55, 59, 62, 65))
        assertEquals("G7", gDom7.primaryChord?.displayName)
    }

    @Test
    fun enforcesMaxNoteCapAndHandlesSingleOrEmptySelectionSafely() {
        val empty = ChordScaleAnalyzer.analyze(emptyList())
        assertNull(empty.primaryChord)
        assertTrue(empty.matchingScales.isEmpty())

        val single = ChordScaleAnalyzer.analyze(listOf(200))
        assertNull(single.primaryChord)
        assertEquals(1, single.selectedNoteLabels.size)

        val clampedMany = ChordScaleAnalyzer.analyze(listOf(60, 62, 64, 65, 67, 69, 71, 72))
        assertEquals(ChordScaleAnalyzer.MAX_NOTES, clampedMany.selectedNoteLabels.size)
    }
}
