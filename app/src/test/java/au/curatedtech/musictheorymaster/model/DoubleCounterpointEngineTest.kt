package au.curatedtech.musictheorymaster.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DoubleCounterpointEngineTest {

    @Test
    fun detectsEighthTenthAndTwelfthInversionWarningsAccurately() {
        val clean8 = DoubleCounterpointEngine.analyze(DoubleCounterpointPreset.BachInvention8veClean, DoubleCounterpointAxis.Octave8ve)
        assertEquals(8, clean8.steps.size)
        assertEquals(0, clean8.warningCount)

        val trap8 = DoubleCounterpointEngine.analyze(DoubleCounterpointPreset.FifthToFourthTrap8ve, DoubleCounterpointAxis.Octave8ve)
        assertTrue(trap8.warningCount > 0)
        assertTrue(trap8.steps.any { it.invIntervalLabel == "P4" && it.flagsDissonanceOrParallel })

        val trap10 = DoubleCounterpointEngine.analyze(DoubleCounterpointPreset.ParallelThirdsTenthTrap, DoubleCounterpointAxis.Tenth10th)
        assertTrue(trap10.warningCount > 0)
        assertTrue(trap10.steps.any { it.flagsDissonanceOrParallel })

        val trap12 = DoubleCounterpointEngine.analyze(DoubleCounterpointPreset.SixthToSeventhTwelfthTrap, DoubleCounterpointAxis.Twelfth12th)
        assertTrue(trap12.warningCount > 0)
        assertTrue(trap12.steps.any { (it.invIntervalLabel == "m7" || it.invIntervalLabel == "M7") && it.flagsDissonanceOrParallel })
    }

    @Test
    fun invertibleExportsProduceValidMidiAndMusicXml() {
        val report = DoubleCounterpointEngine.analyze(DoubleCounterpointPreset.BachInvention8veClean, DoubleCounterpointAxis.Octave8ve)
        val midi = DoubleCounterpointEngine.exportMidi(report)
        assertTrue(midi.size >= 14 && midi[0] == 'M'.code.toByte())
        val xml = DoubleCounterpointEngine.exportMusicXml(report)
        assertTrue(xml.contains("<score-partwise") && !xml.contains("<!ENTITY"))
        assertTrue(DoubleCounterpointEngine.quizQuestions.size >= 6)
    }
}
