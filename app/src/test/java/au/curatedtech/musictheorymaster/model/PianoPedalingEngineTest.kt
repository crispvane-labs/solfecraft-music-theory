package au.curatedtech.musictheorymaster.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PianoPedalingEngineTest {

    @Test
    fun syncopatedAndSostenutoDroneBehaveAccuratelyAcrossHarmonicScenarios() {
        val cleanSync = PianoPedalingEngine.analyze(
            PianoPedalTechnique.SyncopatedLegato,
            PedalHarmonicScenario.ChromaticMediantShift,
        )
        assertEquals(0, cleanSync.semitoneClashCount)

        val lockedDrone = PianoPedalingEngine.analyze(
            PianoPedalTechnique.SostenutoDrone,
            PedalHarmonicScenario.PedalPointBassDrone,
        )
        assertEquals(0, lockedDrone.semitoneClashCount)
        assertTrue(lockedDrone.clarityBadge.contains("Drone"))

        val muddySostenuto = PianoPedalingEngine.analyze(
            PianoPedalTechnique.SostenutoDrone,
            PedalHarmonicScenario.ChromaticMediantShift,
        )
        assertTrue(muddySostenuto.semitoneClashCount > 0)
    }

    @Test
    fun cleanAndBlurredAudioSequencesAreBoundedAndQuizIsComplete() {
        PedalHarmonicScenario.entries.forEach { scen ->
            val clean = PianoPedalingEngine.buildCleanDemoChords(scen)
            val blurred = PianoPedalingEngine.buildBlurredDemoChords(scen)
            assertEquals(4, clean.size)
            assertEquals(4, blurred.size)
            assertTrue(clean.flatten().all { it in PianoPedalingEngine.MIN_MIDI..PianoPedalingEngine.MAX_MIDI })
            assertTrue(blurred.flatten().all { it in PianoPedalingEngine.MIN_MIDI..PianoPedalingEngine.MAX_MIDI })
        }
        assertFalse(PianoPedalingEngine.quizQuestions.size < 6)
    }
}
