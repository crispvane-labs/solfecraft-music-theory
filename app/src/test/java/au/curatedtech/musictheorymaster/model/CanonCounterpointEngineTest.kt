package au.curatedtech.musictheorymaster.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CanonCounterpointEngineTest {

    @Test
    fun `generateCanon handles all canon transformations cleanly`() {
        val preset = CanonCounterpointEngine.presets.first()
        val oct = CanonCounterpointEngine.generateCanon(preset, CanonType.Octave, entryDelaySteps = 2)
        assertEquals(preset.duxMidis.size + 2, oct.duxAligned.size)
        assertEquals(preset.duxMidis.first() - 12, oct.comesAligned[2])

        val crab = CanonCounterpointEngine.generateCanon(preset, CanonType.Retrograde, entryDelaySteps = 2)
        assertEquals(preset.duxMidis.last() - 12, crab.comesAligned[0])

        val aug = CanonCounterpointEngine.generateCanon(preset, CanonType.Augmentation, entryDelaySteps = 1)
        assertEquals(aug.comesAligned[1], aug.comesAligned[2])
    }

    @Test
    fun `analyzeInvertibility confirms clean 8ve inversion and flags unsupported fourths`() {
        val preset = CanonCounterpointEngine.presets.first()
        val cleanRes = CanonCounterpointEngine.analyzeInvertibility(
            preset.cleanInvertibleCounterUpper,
            preset.cleanInvertibleCounterLower,
            InvertibleInterval.Octave8ve,
        )
        assertTrue("Expected clean 8ve inversion: ${cleanRes.summary}", cleanRes.isCleanlyInvertible)
        assertEquals(100, cleanRes.scorePercent)

        // Pair with bare fifth (C4+G4 = 60,67): inverting at 8ve puts C5 over G4 -> P4 above bass!
        val fifthBad = CanonCounterpointEngine.analyzeInvertibility(
            listOf(67, 69),
            listOf(60, 62),
            InvertibleInterval.Octave8ve,
        )
        assertFalse(fifthBad.isCleanlyInvertible)
        assertTrue(fifthBad.violationCount > 0)
    }

    @Test
    fun `exportMidi and exportMusicXml produce valid non-XXE payloads`() {
        val score = CanonCounterpointEngine.generateCanon(
            CanonCounterpointEngine.presets.first(),
            CanonType.Inversion,
            2,
        )
        val midi = CanonCounterpointEngine.exportMidi(score)
        assertTrue(midi.size > 24)
        assertEquals("MThd", String(midi.sliceArray(0..3), Charsets.US_ASCII))

        val xml = CanonCounterpointEngine.exportMusicXml(score)
        assertTrue(xml.contains("<score-partwise"))
        assertFalse(xml.contains("<!ENTITY"))
    }
}
