package au.curatedtech.musictheorymaster.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PolymeterPhaseEngineTest {

    @Test
    fun lcmAndCollisionIndicesAreMathematicallyExact() {
        val c34 = PolymeterPhaseEngine.buildCycle(3, 4, phaseShiftSteps = 0)
        assertEquals(12, c34.lcmSteps)
        assertEquals(listOf(0), c34.collisionIndices)

        val c57 = PolymeterPhaseEngine.buildCycle(5, 7, phaseShiftSteps = 0)
        assertEquals(35, c57.lcmSteps)
        assertEquals(listOf(0), c57.collisionIndices)

        val c36 = PolymeterPhaseEngine.buildCycle(3, 6, phaseShiftSteps = 0)
        assertEquals(6, c36.lcmSteps)
        assertEquals(listOf(0), c36.collisionIndices)
    }

    @Test
    fun phaseShiftMovesCollisionAndEventsClampSafely() {
        val shifted = PolymeterPhaseEngine.buildCycle(3, 4, phaseShiftSteps = 1)
        // i % 3 == 0 and (i + 1) % 4 == 0 => i = 3
        assertEquals(listOf(3), shifted.collisionIndices)

        val extreme = PolymeterPhaseEngine.buildCycle(99, -5, phaseShiftSteps = 99)
        assertTrue(extreme.steps.size <= PolymeterPhaseEngine.MAX_CYCLE_STEPS)
        val events = PolymeterPhaseEngine.toExpressiveEvents(extreme, bpm = 999)
        assertTrue(events.size <= PolymeterPhaseEngine.MAX_CYCLE_STEPS)
        assertTrue(events.all { it.durationMs >= 35 && it.gapMs >= 15 })
        assertEquals(6, PolymeterPhaseEngine.quizQuestions.size)
    }
}
