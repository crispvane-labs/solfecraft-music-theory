package au.curatedtech.musictheorymaster.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MetricModulationEngineTest {

    @Test
    fun targetBpmCalculationAndGuardsWorkAcrossAllPresets() {
        val dotted = MetricModulationEngine.presetById("mod_dotted_to_quarter")
        assertEquals(80, MetricModulationEngine.computeTargetBpm(120, dotted.numerator, dotted.denominator))

        val triplet = MetricModulationEngine.presetById("mod_triplet_to_sixteenth")
        assertEquals(120, MetricModulationEngine.computeTargetBpm(90, triplet.numerator, triplet.denominator))

        assertEquals(100, MetricModulationEngine.computeTargetBpm(100, 3, 0))
        assertEquals(MetricModulationEngine.MAX_BPM, MetricModulationEngine.computeTargetBpm(999, 5, 1))
        assertEquals(MetricModulationEngine.MIN_BPM, MetricModulationEngine.computeTargetBpm(5, 1, 10))
    }

    @Test
    fun transitionEventsAndExamQuizAreBounded() {
        MetricModulationEngine.presets.forEach { preset ->
            val full = MetricModulationEngine.buildTransitionEvents(preset, sourceBpm = 120, targetOnly = false)
            val targetOnly = MetricModulationEngine.buildTransitionEvents(preset, sourceBpm = 120, targetOnly = true)
            assertTrue(full.size in 4..MetricModulationEngine.MAX_EVENTS)
            assertTrue(targetOnly.size in 2..full.size)
            assertTrue(full.all { it.durationMs in 55..1_800 && it.midiNotes.all { m -> m in 21..108 } })
        }
        assertEquals(6, MetricModulationEngine.quizQuestions.size)
    }
}
