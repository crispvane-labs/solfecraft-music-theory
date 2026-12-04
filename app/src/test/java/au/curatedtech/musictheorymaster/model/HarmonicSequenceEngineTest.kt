package au.curatedtech.musictheorymaster.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class HarmonicSequenceEngineTest {

    @Test
    fun allPresetsRealizeBoundedFourVoiceStepsAndPedalDetectsClashes() {
        HarmonicSequencePreset.entries.forEach { preset ->
            val plain = HarmonicSequenceEngine.realize(0, preset, PedalPointKind.None)
            assertTrue(plain.steps.size in 6..8)
            assertTrue(plain.steps.all { s -> s.midis.size == 4 && s.midis.all { it in 36..84 } })

            val domPedal = HarmonicSequenceEngine.realize(7, preset, PedalPointKind.DominantPedal)
            assertEquals(plain.steps.size, domPedal.steps.size)
            assertTrue(domPedal.steps.all { it.bassMidi == domPedal.steps.first().bassMidi })
            assertTrue(domPedal.steps.sumOf { it.clashSemitonesAgainstPedal } >= 0)
        }

        val tonicPedal = HarmonicSequenceEngine.realize(0, HarmonicSequencePreset.CircleOfFifthsSecondaryDom, PedalPointKind.TonicPedal)
        assertTrue(tonicPedal.steps.sumOf { it.clashSemitonesAgainstPedal } > 0)
    }

    @Test
    fun sequenceExportsValidMidiAndXxeSafeMusicXml() {
        val realization = HarmonicSequenceEngine.realize(5, HarmonicSequencePreset.DescendingFiveSixPachelbel, PedalPointKind.DominantPedal)
        val midi = HarmonicSequenceEngine.exportMidi(realization)
        assertTrue(midi.size >= 14 && midi[0] == 'M'.code.toByte())
        val xml = HarmonicSequenceEngine.exportMusicXml(realization)
        assertTrue(xml.contains("<score-partwise") && !xml.contains("<!ENTITY"))
        assertTrue(HarmonicSequenceEngine.quizQuestions.size >= 6)
    }
}
