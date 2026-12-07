package au.curatedtech.musictheorymaster.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class First50ExpansionEnginesTest {
    @Test
    fun pillar1_has16InstrumentBanksWithin68MbAndSafeSpl() {
        assertEquals(16, Pillar1AcousticInstrumentsEngine.banks.size)
        assertEquals(305, Pillar1AcousticInstrumentsEngine.banks.first().featureId)
        assertEquals(320, Pillar1AcousticInstrumentsEngine.banks.last().featureId)
        assertEquals(68.0, Pillar1AcousticInstrumentsEngine.totalBudgetMb(), 0.001)
        assertTrue(Pillar1AcousticInstrumentsEngine.allChunksWithinCap())
        assertEquals("P1Inst16-VSCO2_CC0-FluidR3_MIT-68MBcap-SafeSPL", Pillar1AcousticInstrumentsEngine.computePillar1ParityToken())
    }

    @Test
    fun pillar2_has12OfflineAiModulesWithin36MbAndRamOnly() {
        assertEquals(12, Pillar2OfflineAiEngines.modules.size)
        assertEquals(321, Pillar2OfflineAiEngines.modules.first().featureId)
        assertEquals(332, Pillar2OfflineAiEngines.modules.last().featureId)
        assertEquals(36.0, Pillar2OfflineAiEngines.totalBudgetMb(), 0.001)
        assertTrue(Pillar2OfflineAiEngines.hasParallelFifthOrOctave(60, 67, 62, 69))
        assertFalse(Pillar2OfflineAiEngines.hasParallelFifthOrOctave(60, 67, 62, 65))
        assertEquals("P2OffAI12-BasicPitch_Apache2-RAMOnly-0Net-36MBcap", Pillar2OfflineAiEngines.computePillar2ParityToken())
    }

    @Test
    fun pillar3_has16Pre1929PublicDomainCorporaWithin24MbAndRfc6962Digest() {
        assertEquals(16, Pillar3PublicDomainScoresEngine.corpora.size)
        assertEquals(333, Pillar3PublicDomainScoresEngine.corpora.first().featureId)
        assertEquals(348, Pillar3PublicDomainScoresEngine.corpora.last().featureId)
        assertTrue(Pillar3PublicDomainScoresEngine.corpora.all { it.year < 1929 })
        assertEquals(24.0, Pillar3PublicDomainScoresEngine.totalBudgetMb(), 0.001)
        assertEquals(64, Pillar3PublicDomainScoresEngine.computeProvenanceLeafHex().length)
        assertEquals("P3PDScore16-OpenScore_CC0-Bach371-RFC6962OK-24MBcap", Pillar3PublicDomainScoresEngine.computePillar3ParityToken())
    }

    @Test
    fun pillar4Part1_andFirst50ParityVector_matchCanonical50Features() {
        assertEquals(6, Pillar4AcousticsPart1Engine.modules.size)
        assertEquals(349, Pillar4AcousticsPart1Engine.modules.first().featureId)
        assertEquals(354, Pillar4AcousticsPart1Engine.modules.last().featureId)
        val totalNewFeatures = Pillar1AcousticInstrumentsEngine.banks.size +
            Pillar2OfflineAiEngines.modules.size +
            Pillar3PublicDomainScoresEngine.corpora.size +
            Pillar4AcousticsPart1Engine.modules.size
        assertEquals(50, totalNewFeatures)
        val vector = Pillar4AcousticsPart1Engine.computeFirst50ParityVector()
        println("KOTLIN_FIRST50_PARITY=$vector")
        assertEquals(Pillar4AcousticsPart1Engine.EXPECTED_FIRST50_PARITY, vector)
    }
}
