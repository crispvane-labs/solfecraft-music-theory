package au.curatedtech.musictheorymaster.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RuleOfOctaveEngineTest {

    @Test
    fun majorAndMinorAscendingDescendingProduceEightRealizedChordsAndAuthenticFigures() {
        val majAsc = RuleOfOctaveEngine.realize(0, OctaveMode.Major, OctaveDirection.Ascending)
        assertEquals(8, majAsc.steps.size)
        assertEquals("5/3", majAsc.steps.first().figuredBassSymbol)
        assertEquals("6/4/3", majAsc.steps[1].figuredBassSymbol)
        assertEquals("6/5", majAsc.steps[6].figuredBassSymbol)

        val majDesc = RuleOfOctaveEngine.realize(0, OctaveMode.Major, OctaveDirection.Descending)
        assertEquals("6/4/2", majDesc.steps[4].figuredBassSymbol) // degree 4 descending carries V4/2
        assertTrue(majDesc.steps.all { st -> st.midis.all { it in 36..84 } })

        val minDesc = RuleOfOctaveEngine.realize(-999, OctaveMode.Minor, OctaveDirection.Descending)
        assertEquals(8, minDesc.steps.size)
        assertTrue(minDesc.steps.all { st -> st.midis.all { it in 36..84 } })
    }

    @Test
    fun safeMidiAndMusicXmlExportsWorkCleanly() {
        val realization = RuleOfOctaveEngine.realize(7, OctaveMode.Minor, OctaveDirection.Ascending)
        val midi = RuleOfOctaveEngine.exportMidi(realization)
        assertEquals("MThd", String(midi.sliceArray(0..3), Charsets.US_ASCII))
        val xml = RuleOfOctaveEngine.exportMusicXml(realization)
        assertTrue("<score-partwise" in xml)
        assertFalse("<!ENTITY" in xml)
        assertEquals(6, RuleOfOctaveEngine.quizQuestions.size)
    }
}
