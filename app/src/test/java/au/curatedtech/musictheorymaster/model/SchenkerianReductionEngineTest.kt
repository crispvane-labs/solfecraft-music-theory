package au.curatedtech.musictheorymaster.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SchenkerianReductionEngineTest {

    @Test
    fun allExcerptsRefineFromForegroundThroughBackgroundWithinBounds() {
        SchenkerianReductionEngine.excerpts.forEach { excerpt ->
            val fg = SchenkerianReductionEngine.eventsFor(excerpt, ReductionLevel.Foreground)
            val mg = SchenkerianReductionEngine.eventsFor(excerpt, ReductionLevel.Middleground)
            val bg = SchenkerianReductionEngine.eventsFor(excerpt, ReductionLevel.Background)

            assertTrue(fg.size >= mg.size && mg.size >= bg.size)
            assertTrue(bg.size >= 2 && fg.size <= SchenkerianReductionEngine.MAX_EVENTS)
            assertTrue((fg + mg + bg).all { it.trebleMidi in 48..92 && it.bassMidi in 36..72 })

            val compareSeq = SchenkerianReductionEngine.compareAllLevelsSequence(excerpt)
            assertTrue(compareSeq.isNotEmpty() && compareSeq.size <= SchenkerianReductionEngine.MAX_EVENTS)
        }
        assertEquals(5, SchenkerianReductionEngine.quizQuestions.size)
    }
}
