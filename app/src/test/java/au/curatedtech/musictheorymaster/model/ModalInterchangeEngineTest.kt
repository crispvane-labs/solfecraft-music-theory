package au.curatedtech.musictheorymaster.model

import au.curatedtech.musictheorymaster.midi.SafeScoreImporter
import au.curatedtech.musictheorymaster.midi.ScoreImportResult
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ModalInterchangeEngineTest {

    @Test
    fun borrowedChordsComputeCorrectRootsQualitiesAndAlteredTags() {
        val ivMinor = ModalInterchangeEngine.optionById("aeo_iv")
        val bVi = ModalInterchangeEngine.optionById("aeo_bvi")
        val bVii = ModalInterchangeEngine.optionById("mix_bvii")
        val bIi = ModalInterchangeEngine.optionById("phr_bii")

        assertEquals("Fm", ModalInterchangeEngine.chordSymbol(0, ivMinor))
        assertEquals("A♭", ModalInterchangeEngine.chordSymbol(0, bVi))
        assertEquals("B♭", ModalInterchangeEngine.chordSymbol(0, bVii))
        assertEquals("D♭", ModalInterchangeEngine.chordSymbol(0, bIi))

        assertEquals("Gm", ModalInterchangeEngine.chordSymbol(2, ivMinor))
        assertTrue(ivMinor.isBorrowed)
    }

    @Test
    fun progressionSlotCapAndExportsAreBoundedAndImportable() {
        val oversized = List(100) { ModalInterchangeEngine.optionById("aeo_bvi") }
        val midis = ModalInterchangeEngine.progressionMidis(-999, oversized)
        assertEquals(ModalInterchangeEngine.MAX_SLOTS, midis.size)
        assertTrue(midis.flatten().all { it in 42..84 })

        val prog = ModalInterchangeEngine.defaultProgression()
        val midi = ModalInterchangeEngine.exportMidi(5, prog)
        assertTrue(SafeScoreImporter.importAuto(midi) is ScoreImportResult.Success)

        val xml = ModalInterchangeEngine.exportMusicXml(5, prog)
        assertTrue(SafeScoreImporter.importAuto(xml.toByteArray(Charsets.UTF_8)) is ScoreImportResult.Success)
    }
}
