package au.curatedtech.musictheorymaster.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RootlessCompingEngineTest {

    @Test
    fun typeAAndBAlternateSmoothlyWithinCompingRegisterAcrossAllKeys() {
        for ((_, pc) in RootlessCompingEngine.keyOptions()) {
            val seqA = RootlessCompingEngine.buildCompingSequence(
                CompingProgressionPreset.MajorTwoFiveOne,
                keyRootPc = pc,
                startForm = RootlessVoicingForm.TypeA,
            )
            assertEquals(3, seqA.steps.size)
            assertEquals(RootlessVoicingForm.TypeA, seqA.steps[0].form)
            assertEquals(RootlessVoicingForm.TypeB, seqA.steps[1].form)
            assertEquals(RootlessVoicingForm.TypeA, seqA.steps[2].form)

            seqA.steps.forEach { step ->
                assertEquals(4, step.midis.size)
                assertTrue(step.midis.all { it in RootlessCompingEngine.MIN_COMP_MIDI..RootlessCompingEngine.MAX_COMP_MIDI })
            }
        }
        val cMaj = RootlessCompingEngine.buildCompingSequence(
            CompingProgressionPreset.MajorTwoFiveOne,
            keyRootPc = 0,
            startForm = RootlessVoicingForm.TypeA,
        )
        assertTrue(cMaj.totalSemitoneTravel <= 8)
    }

    @Test
    fun extremeKeyOffsetsClampAndExportsProduceValidMidiAndXml() {
        val seq = RootlessCompingEngine.buildCompingSequence(
            CompingProgressionPreset.RhythmTurnaround,
            keyRootPc = -999,
            startForm = RootlessVoicingForm.TypeB,
        )
        assertEquals(4, seq.steps.size)
        val midi = RootlessCompingEngine.exportMidi(seq)
        assertEquals("MThd", String(midi.sliceArray(0..3), Charsets.US_ASCII))

        val xml = RootlessCompingEngine.exportMusicXml(seq)
        assertTrue("<score-partwise" in xml)
        assertFalse("<!ENTITY" in xml || "<!DOCTYPE" in xml)
    }
}
