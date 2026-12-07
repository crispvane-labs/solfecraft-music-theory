package au.curatedtech.musictheorymaster.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class Phase33GlobalStudioEnginesTest {
    @Test
    fun feature257_crossRhythmCalc() {
        assertEquals(12, CrossRhythmCalcEngine.reference.fourVsThreePulses)
        assertEquals(15, CrossRhythmCalcEngine.reference.fiveVsThreePulses)
        assertEquals("CrossRhy-4v3_12p-5v3_15p-NoMic", CrossRhythmCalcEngine.canonicalSummaryToken())
    }

    @Test
    fun feature258_crestCeilingGuard() {
        assertTrue(CrestCeilingGuardEngine.evaluateCrest().kidsSafe)
        assertEquals("CrestGrd-12dB-m1dBTP-m14LUFS-KidsOK", CrestCeilingGuardEngine.canonicalSummaryToken())
    }

    @Test
    fun feature259_upperStructLab() {
        assertEquals(listOf("D", "F#", "A"), UpperStructLabEngine.reference.dOverCUpper)
        assertEquals(listOf("F#", "A#", "C#"), UpperStructLabEngine.reference.fsOverCUpper)
        assertEquals("UpStruct-DoverC_s11-FsoverC_6st-Offline", UpperStructLabEngine.canonicalSummaryToken())
    }

    @Test
    fun feature260_blogDfnVerifier() {
        assertTrue(BlogDfnVerifierEngine.auditDefinitions().adsCompliant)
        assertEquals("BlogDfn-WCAG313-DfnId-APA7Note1-AdsOK", BlogDfnVerifierEngine.canonicalSummaryToken())
    }

    @Test
    fun feature261_freeTierScaleDrill() {
        val r = FreeTierScaleDrillEngine.verifyDrill()
        assertEquals(4, r.scales.size)
        assertEquals(0, r.piiHits)
        assertEquals("MTM_SCALE_V1-FreeOnly-MajNatHarMel-0PII", FreeTierScaleDrillEngine.canonicalSummaryToken())
    }

    @Test
    fun feature262_printableClefRefDeck() {
        val deck = PrintableClefRefDeckEngine.buildA4Deck()
        assertEquals(8, deck.cardCount)
        assertEquals(64, deck.rfc6962LeafHex.length)
        assertEquals("ClefRefSVG-A4-8cards-InkSave-RFC6962OK", PrintableClefRefDeckEngine.canonicalSummaryToken())
    }

    @Test
    fun feature263_reflow320Guard() {
        assertTrue(Reflow320GuardEngine.auditReflow().neutralUiCompliant)
        assertEquals("Reflow320-WCAG1410-0HorizScr-NeutralUI", Reflow320GuardEngine.canonicalSummaryToken())
    }

    @Test
    fun feature264_minorThirdBeatRateAndParityVector() {
        assertEquals(311.13, MinorThirdBeatRateEngine.freqHz(63), 0.01)
        assertEquals(313.95, MinorThirdBeatRateEngine.justMinorThirdHz(60), 0.01)
        assertEquals(14.12, MinorThirdBeatRateEngine.minorThirdBeatRateHz(60), 0.01)
        assertEquals(-16, MinorThirdBeatRateEngine.temperedMinorThirdCentsOffset())
        val actual = MinorThirdBeatRateEngine.computePhase33ParityVector()
        println("KOTLIN_PHASE33_PARITY=$actual")
        assertEquals(MinorThirdBeatRateEngine.EXPECTED_PHASE33_PARITY, actual)
    }
}
