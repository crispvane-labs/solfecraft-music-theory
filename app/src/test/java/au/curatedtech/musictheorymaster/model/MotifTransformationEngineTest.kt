package au.curatedtech.musictheorymaster.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class MotifTransformationEngineTest {

    @Test
    fun retrogradeInversionAugmentationAndFragmentationWorkCorrectly() {
        val preset = MotifTransformationEngine.presets[1] // Baroque Scalar Head: [60,62,64,65,67,64]

        val retro = MotifTransformationEngine.applyTransformation(preset, MotifTransformKind.Retrograde)
        assertEquals(preset.midiNotes.reversed(), retro.transformedMidis)
        assertEquals(preset.durationUnits.reversed(), retro.transformedDurations)

        val inv = MotifTransformationEngine.applyTransformation(preset, MotifTransformKind.DiatonicInversion)
        assertEquals(listOf(60, 58, 56, 55, 53, 56), inv.transformedMidis)

        val aug = MotifTransformationEngine.applyTransformation(preset, MotifTransformKind.Augmentation)
        assertTrue(aug.transformedDurations.all { it in MotifTransformationEngine.MIN_DUR..MotifTransformationEngine.MAX_DUR })
        assertEquals(2, aug.transformedDurations.first())

        val frag = MotifTransformationEngine.applyTransformation(preset, MotifTransformKind.Fragmentation)
        assertEquals(4, frag.transformedMidis.size)
        assertEquals(listOf(60, 62, 62, 64), frag.transformedMidis)
    }

    @Test
    fun allTransformationsClampBoundsAndExportCleanMidiAndMusicXml() {
        for (preset in MotifTransformationEngine.presets) {
            for (kind in MotifTransformKind.entries) {
                val res = MotifTransformationEngine.applyTransformation(preset, kind)
                assertTrue(res.transformedMidis.size in 1..MotifTransformationEngine.MAX_NOTES)
                assertTrue(res.transformedMidis.all { it in MotifTransformationEngine.MIN_MIDI..MotifTransformationEngine.MAX_MIDI })
            }
        }
        val midi = MotifTransformationEngine.exportMidi(MotifTransformationEngine.presets.first(), MotifTransformKind.SequenceUp2nd)
        assertEquals("MThd", String(midi.sliceArray(0..3), Charsets.US_ASCII))

        val xml = MotifTransformationEngine.exportMusicXml(MotifTransformationEngine.presets.first(), MotifTransformKind.Retrograde)
        assertTrue("<score-partwise" in xml)
        assertFalse("<!ENTITY" in xml || "<!DOCTYPE" in xml)
    }
}
