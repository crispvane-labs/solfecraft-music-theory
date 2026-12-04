package au.curatedtech.musictheorymaster.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ModulationLabEngineTest {

    @Test
    fun findsExactSharedDiatonicPivotsBetweenMajorKeys() {
        val cToG = ModulationLabEngine.findSharedPivotChords(fromKeyRootPc = 0, toKeyRootPc = 7)
        assertEquals(4, cToG.size)
        assertTrue(cToG.contains("I (C) = IV"))
        assertTrue(cToG.contains("vi (Am) = ii"))

        val cToFSharp = ModulationLabEngine.findSharedPivotChords(fromKeyRootPc = 0, toKeyRootPc = 6)
        assertTrue(cToFSharp.isEmpty())
    }

    @Test
    fun examplesAndQuizCoverAllFourTypesWithBoundedAudio() {
        assertTrue(ModulationLabEngine.examples.map { it.type }.toSet().containsAll(ModulationType.entries))
        ModulationLabEngine.examples.forEach { ex ->
            val audio = ModulationLabEngine.playbackChords(ex)
            assertTrue(audio.isNotEmpty())
            assertTrue(audio.flatten().all { it in 36..84 })
        }
        assertEquals(6, ModulationLabEngine.quizQuestions.size)
    }
}
