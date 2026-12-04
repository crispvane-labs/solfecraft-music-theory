package au.curatedtech.musictheorymaster.model

import au.curatedtech.musictheorymaster.midi.SafeScoreImporter
import au.curatedtech.musictheorymaster.midi.ScoreImportResult
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class JazzChordScaleEngineTest {

    @Test
    fun lydianDominantAndAlteredScalesHaveExactSemitonesAndBounds() {
        val lyd = JazzChordScaleEngine.scaleMidis(0, JazzChordScaleType.LydianDominant, 60)
        assertEquals(listOf(60, 62, 64, 66, 67, 69, 70, 72), lyd)

        val alt = JazzChordScaleEngine.scaleMidis(7, JazzChordScaleType.AlteredSuperLocrian, 60)
        assertEquals(listOf(67, 68, 70, 71, 73, 75, 77, 79), alt)

        // Normalizes extreme pitch classes & bounds MIDI notes safely
        val clamped = JazzChordScaleEngine.scaleMidis(-999, JazzChordScaleType.BebopDominant, 200)
        assertTrue(clamped.all { it in 42..84 })
    }

    @Test
    fun reharmonizationProducesGuideTonesAndValidMidiXmlExports() {
        val tritone = JazzChordScaleEngine.buildReharmonization(0, ReharmPreset.TritoneSub)
        assertEquals(3, tritone.size)
        assertTrue(tritone[1].chordLabel.startsWith("C♯") || tritone[1].chordLabel.startsWith("D♭"))
        assertEquals("F", tritone[1].guideThirdName)
        assertEquals("B", tritone[1].guideSeventhName)

        val coltrane = JazzChordScaleEngine.buildReharmonization(5, ReharmPreset.ColtraneCycle)
        assertEquals(7, coltrane.size)
        assertTrue(coltrane.all { it.voicedMidis.size in 3..8 && it.voicedMidis.all { m -> m in 42..84 } })

        val midi = JazzChordScaleEngine.exportReharmMidi(0, ReharmPreset.StandardTwoFiveOne)
        assertTrue(SafeScoreImporter.importAuto(midi) is ScoreImportResult.Success)

        val xml = JazzChordScaleEngine.exportReharmMusicXml(10, ReharmPreset.TritoneSub)
        assertTrue(SafeScoreImporter.importAuto(xml.toByteArray(Charsets.UTF_8)) is ScoreImportResult.Success)
    }
}
