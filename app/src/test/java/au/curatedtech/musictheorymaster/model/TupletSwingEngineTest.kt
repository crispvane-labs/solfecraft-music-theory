package au.curatedtech.musictheorymaster.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TupletSwingEngineTest {

    @Test
    fun swingGridComputesExactMicroTimingOnsetsAndClampsBounds() {
        val straight = TupletSwingEngine.buildSwingGrid(bpm = 120, swingPercent = 50, beats = 2)
        // Beat = 500ms; steps: 0, 250, 500, 750
        assertEquals(listOf(0L, 250L, 500L, 750L), straight.map { it.onsetMs })

        val shuffle = TupletSwingEngine.buildSwingGrid(bpm = 120, swingPercent = 67, beats = 2)
        // Off-beat = 0.67 * 500 = 335ms
        assertEquals(0L, shuffle[0].onsetMs)
        assertEquals(335L, shuffle[1].onsetMs)

        val clamped = TupletSwingEngine.buildSwingGrid(bpm = 999, swingPercent = 99, beats = 99)
        assertEquals(16, clamped.size) // beats clamped to 8 * 2 = 16 steps
    }

    @Test
    fun tupletGridAndTapEvaluationHandleNormalAndAdversarialInputs() {
        val quintuplet = TupletSwingEngine.buildTupletGrid(bpm = 100, preset = TupletPreset.Quintuplet5In4)
        // 100 BPM = 600ms/beat; 4 beats = 2400ms; 5 notes -> step = 480ms
        assertEquals(listOf(0L, 480L, 960L, 1440L, 1920L), quintuplet.map { it.onsetMs })

        val events = TupletSwingEngine.toExpressiveEvents(quintuplet, 2400L)
        assertEquals(5, events.size)
        assertTrue(events.all { it.durationMs >= 25 && it.gapMs >= 15 })

        val report = TupletSwingEngine.evaluateTaps(
            expectedOffsetsMs = listOf(0L, 500L, 1000L, 1500L),
            actualOffsetsMs = listOf(0L, 515L, 1020L, 1515L),
        )
        assertTrue(report.accuracyPercent >= 85)
        assertTrue(report.meanSignedBiasMs in 10..15)

        val emptyReport = TupletSwingEngine.evaluateTaps(emptyList(), listOf(-50L))
        assertEquals(0, emptyReport.accuracyPercent)
        assertEquals(6, TupletSwingEngine.quizQuestions.size)
    }
}
