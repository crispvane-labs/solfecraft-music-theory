package au.curatedtech.musictheorymaster.model

import org.junit.Assert.assertEquals
import org.junit.Test

class Final46ExpansionEnginesTest {
    @Test
    fun pillar4Part2_has6StemsWithin8Mb() {
        assertEquals(6, Pillar4AcousticsPart2Engine.stems.size)
        assertEquals(355, Pillar4AcousticsPart2Engine.stems.first().featureId)
        assertEquals(360, Pillar4AcousticsPart2Engine.stems.last().featureId)
        assertEquals(8.0, Pillar4AcousticsPart2Engine.totalBudgetMb(), 0.001)
    }

    @Test
    fun pillar5_has12EngravingAssetsWithin10p5Mb() {
        assertEquals(12, Pillar5EngravingFontsEngine.assets.size)
        assertEquals(361, Pillar5EngravingFontsEngine.assets.first().featureId)
        assertEquals(372, Pillar5EngravingFontsEngine.assets.last().featureId)
        assertEquals(10.5, Pillar5EngravingFontsEngine.totalBudgetMb(), 0.001)
    }

    @Test
    fun pillar6_has12DictionaryCorporaWithin8p5Mb() {
        assertEquals(12, Pillar6DictionaryCorporaEngine.corpora.size)
        assertEquals(373, Pillar6DictionaryCorporaEngine.corpora.first().featureId)
        assertEquals(384, Pillar6DictionaryCorporaEngine.corpora.last().featureId)
        assertEquals(8.5, Pillar6DictionaryCorporaEngine.totalBudgetMb(), 0.001)
    }

    @Test
    fun pillar7_has10StudioUxModulesWithin5p5Mb() {
        assertEquals(10, Pillar7StudioAccessibilityEngine.modules.size)
        assertEquals(385, Pillar7StudioAccessibilityEngine.modules.first().featureId)
        assertEquals(394, Pillar7StudioAccessibilityEngine.modules.last().featureId)
        assertEquals(5.5, Pillar7StudioAccessibilityEngine.totalBudgetMb(), 0.001)
    }

    @Test
    fun pillar8_andFinal46ParityVector_complete400Of400Milestone() {
        assertEquals(6, Pillar8GovernancePrintEngine.modules.size)
        assertEquals(395, Pillar8GovernancePrintEngine.modules.first().featureId)
        assertEquals(400, Pillar8GovernancePrintEngine.modules.last().featureId)
        assertEquals(3.0, Pillar8GovernancePrintEngine.totalBudgetMb(), 0.001)
        val final46Count = Pillar4AcousticsPart2Engine.stems.size +
            Pillar5EngravingFontsEngine.assets.size +
            Pillar6DictionaryCorporaEngine.corpora.size +
            Pillar7StudioAccessibilityEngine.modules.size +
            Pillar8GovernancePrintEngine.modules.size
        assertEquals(46, final46Count)
        assertEquals(400, 304 + 50 + final46Count)
        val vector = Pillar8GovernancePrintEngine.computeFinal46ParityVector()
        println("KOTLIN_FINAL46_PARITY=$vector")
        assertEquals(Pillar8GovernancePrintEngine.EXPECTED_FINAL46_PARITY, vector)
    }
}
