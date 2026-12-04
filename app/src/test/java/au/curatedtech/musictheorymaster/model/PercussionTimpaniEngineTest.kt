package au.curatedtech.musictheorymaster.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PercussionTimpaniEngineTest {

    @Test
    fun standardOrchestralPresetsArePlayableWithinFourKettles() {
        listOf(
            TimpaniTuningPreset.ClassicalTonicDom,
            TimpaniTuningPreset.BeethovenNinth,
            TimpaniTuningPreset.RomanticChromatic,
        ).forEach { preset ->
            val report = PercussionTimpaniEngine.evaluateTimpaniPlan(preset)
            assertTrue("${preset.id} should be playable", report.allPlayable)
            assertEquals(4, report.assignments.size)
            assertTrue(report.assignments.all { it.inRange })
        }
    }

    @Test
    fun outOfRangeConflictDetectsKettleLimitViolation() {
        val report = PercussionTimpaniEngine.evaluateTimpaniPlan(TimpaniTuningPreset.OutOfRangeConflict)
        assertFalse(report.allPlayable)
        assertTrue(report.assignments.any { !it.inRange })
    }

    @Test
    fun malletTranspositionsComputeExactOctaveShiftsAndBounds() {
        val glock = PercussionTimpaniEngine.inspectMallet(MalletInstrumentSpec.Glockenspiel, 60)
        assertEquals(60, glock.writtenMidi)
        assertEquals(84, glock.soundingMidi)

        val xylo = PercussionTimpaniEngine.inspectMallet(MalletInstrumentSpec.Xylophone, 60)
        assertEquals(72, xylo.soundingMidi)

        val marimba = PercussionTimpaniEngine.inspectMallet(MalletInstrumentSpec.Marimba, 48)
        assertEquals(48, marimba.soundingMidi)

        // Extreme clamping
        val extreme = PercussionTimpaniEngine.inspectMallet(MalletInstrumentSpec.Glockenspiel, 999)
        assertTrue(extreme.soundingMidi in PercussionTimpaniEngine.MIN_MALLET_MIDI..PercussionTimpaniEngine.MAX_MALLET_MIDI)
    }

    @Test
    fun besselRatiosAndQuizQuestionsAreValid() {
        assertEquals(5, PercussionTimpaniEngine.membraneOvertoneRatios.size)
        assertEquals(6, PercussionTimpaniEngine.quizQuestions.size)
        PercussionTimpaniEngine.quizQuestions.forEach { q ->
            assertEquals(4, q.options.size)
            assertTrue(q.correctIndex in q.options.indices)
        }
    }
}
