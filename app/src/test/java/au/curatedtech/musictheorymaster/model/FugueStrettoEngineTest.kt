package au.curatedtech.musictheorymaster.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class FugueStrettoEngineTest {

    @Test
    fun tonalAnswerMutatesDominantHeadDegreeWhileRealTransposesUpFifth() {
        val bwv847 = FugueStrettoEngine.presets.first { it.id == "stretto_wtc_c_min" }
        val real = FugueStrettoEngine.computeAnswer(bwv847.subjectMidis, bwv847.tonicPc, bwv847.isMinor, FugueAnswerType.Real)
        val tonal = FugueStrettoEngine.computeAnswer(bwv847.subjectMidis, bwv847.tonicPc, bwv847.isMinor, FugueAnswerType.Tonal)

        // Subject index 3 is G3 (55); Real -> D4 (62, +7st), Tonal -> C4 (60, +5st)
        assertEquals(62, real.answerMidis[3])
        assertEquals(60, tonal.answerMidis[3])
        assertTrue(3 in tonal.mutatedStepIndices)
    }

    @Test
    fun allStrettoModesStayBoundedAndExportCleanMidiAndMusicXml() {
        FugueStrettoEngine.presets.forEach { preset ->
            StrettoTransformMode.entries.forEach { mode ->
                val report = FugueStrettoEngine.analyzeOverlap(preset, FugueAnswerType.Tonal, mode, preset.recommendedDelayBeats)
                assertTrue(report.beatCells.size in 8..FugueStrettoEngine.MAX_EVENTS)
                assertTrue(report.beatCells.mapNotNull { it.duxMidi }.all { it in FugueStrettoEngine.MIN_MIDI..FugueStrettoEngine.MAX_MIDI })
                assertTrue(report.beatCells.mapNotNull { it.comesMidi }.all { it in FugueStrettoEngine.MIN_MIDI..FugueStrettoEngine.MAX_MIDI })
                assertTrue(report.consonancePercent in 0..100)
            }
        }

        val samplePreset = FugueStrettoEngine.presets[0]
        val midi = FugueStrettoEngine.exportMidi(samplePreset, FugueAnswerType.Real, StrettoTransformMode.OctaveStretto, 1)
        assertTrue(midi.size >= 14 && midi[0] == 'M'.code.toByte())

        val xml = FugueStrettoEngine.exportMusicXml(samplePreset, FugueAnswerType.Tonal, StrettoTransformMode.ContraryInversion, 2)
        assertTrue(xml.contains("<score-partwise") && !xml.contains("<!ENTITY"))
        assertFalse(FugueStrettoEngine.quizQuestions.size < 6)
    }
}
