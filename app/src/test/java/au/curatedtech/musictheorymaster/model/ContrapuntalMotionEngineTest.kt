package au.curatedtech.musictheorymaster.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ContrapuntalMotionEngineTest {

    @Test
    fun classifyMotionDistinguishesAllFourContrapuntalTypes() {
        assertEquals(ContrapuntalMotionKind.Contrary, ContrapuntalMotionEngine.classifyMotion(64, 67, 60, 57))
        assertEquals(ContrapuntalMotionKind.Oblique, ContrapuntalMotionEngine.classifyMotion(67, 71, 55, 55))
        assertEquals(ContrapuntalMotionKind.Similar, ContrapuntalMotionEngine.classifyMotion(67, 69, 60, 64))
        assertEquals(ContrapuntalMotionKind.Parallel, ContrapuntalMotionEngine.classifyMotion(64, 66, 60, 62))
    }

    @Test
    fun allTwelvePromptsStayBoundedAndCoverAllFourMotionTypes() {
        val prompts = ContrapuntalMotionEngine.allPrompts(rootOffset = 3)
        assertEquals(12, prompts.size)
        val kindsSeen = prompts.map { it.motionKind }.toSet()
        assertEquals(ContrapuntalMotionKind.entries.toSet(), kindsSeen)
        prompts.forEach { p ->
            assertEquals(2, p.chordsMidi.size)
            assertTrue(p.chordsMidi.flatten().all { it in ContrapuntalMotionEngine.MIN_MIDI..ContrapuntalMotionEngine.MAX_MIDI })
        }

        val extreme = ContrapuntalMotionEngine.allPrompts(rootOffset = -99)
        assertTrue(extreme.all { it.chordsMidi.flatten().all { m -> m in ContrapuntalMotionEngine.MIN_MIDI..ContrapuntalMotionEngine.MAX_MIDI } })
    }
}
