package au.curatedtech.musictheorymaster.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ModalBitonalEarEngineTest {

    @Test
    fun `cadenceMidi transposes all 6 modal cadences cleanly within safe MIDI bounds`() {
        for (kind in ModalCadenceKind.entries) {
            val cSeq = ModalBitonalEarEngine.cadenceMidi(kind, rootMidi = 60)
            assertEquals(3, cSeq.size)
            assertTrue(cSeq.flatten().all { it in 36..96 })

            val lowSeq = ModalBitonalEarEngine.cadenceMidi(kind, rootMidi = 10)
            assertEquals(cSeq.size, lowSeq.size)
            assertTrue(lowSeq.flatten().all { it in 36..96 })
        }
    }

    @Test
    fun `bitonalSplitAndStack emits LH then RH then distinct sorted polychord stack`() {
        for (pair in BitonalPairKind.entries) {
            val seq = ModalBitonalEarEngine.bitonalSplitAndStack(pair, rootMidi = 60)
            assertEquals(3, seq.size)
            assertEquals(3, seq[0].size)
            assertEquals(3, seq[1].size)
            assertEquals((seq[0] + seq[1]).distinct().sorted(), seq[2])
        }
    }

    @Test
    fun `modal and bitonal question banks resolve audio sequences without errors`() {
        assertTrue(ModalBitonalEarEngine.modalQuestions.size >= 4)
        assertTrue(ModalBitonalEarEngine.bitonalQuestions.size >= 4)
        (ModalBitonalEarEngine.modalQuestions + ModalBitonalEarEngine.bitonalQuestions).forEach { q ->
            assertTrue(q.correctIndex in q.options.indices)
            assertEquals(3, q.audioSequenceFactory(60).size)
        }
    }
}
