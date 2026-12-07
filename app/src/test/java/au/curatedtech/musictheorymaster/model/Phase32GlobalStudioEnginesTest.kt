package au.curatedtech.musictheorymaster.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class Phase32GlobalStudioEnginesTest {
    @Test
    fun feature249_irrationalTuplet() {
        assertEquals(100, IrrationalTupletEngine.reference.quintupletStepMs)
        assertEquals(125, IrrationalTupletEngine.reference.sixteenthStepMs)
        assertEquals("QuinSep-5in4_100ms-4in4_125ms-120BPM-NoMic", IrrationalTupletEngine.canonicalSummaryToken())
    }

    @Test
    fun feature250_stereoBalanceGuard() {
        assertTrue(StereoBalanceGuardEngine.evaluateStereo().kidsSafe)
        assertEquals("StBal-0p0dB-Corr0p90-m14LUFS-KidsOK", StereoBalanceGuardEngine.canonicalSummaryToken())
    }

    @Test
    fun feature251_quartalQuintalLab() {
        assertEquals(listOf("C", "F", "Bb"), QuartalQuintalLabEngine.reference.quartalNotes)
        assertEquals(listOf("C", "G", "D"), QuartalQuintalLabEngine.reference.quintalNotes)
        assertEquals("QuartQuint-C4th_0510-C5th_0714-Offline", QuartalQuintalLabEngine.canonicalSummaryToken())
    }

    @Test
    fun feature252_blogDetailsVerifier() {
        assertTrue(BlogDetailsVerifierEngine.auditDisclosure().adsCompliant)
        assertEquals("BlogDet-WCAG412-DetSum-APA7Note1-AdsOK", BlogDetailsVerifierEngine.canonicalSummaryToken())
    }

    @Test
    fun feature253_freeTierIntQualDrill() {
        val r = FreeTierIntQualDrillEngine.verifyDrill()
        assertEquals(4, r.intervals.size)
        assertEquals(0, r.piiHits)
        assertEquals("MTM_INTQUAL_V1-FreeOnly-m3M3P4P5-0PII", FreeTierIntQualDrillEngine.canonicalSummaryToken())
    }

    @Test
    fun feature254_printableArticDeck() {
        val deck = PrintableArticDeckEngine.buildA4Deck()
        assertEquals(8, deck.cardCount)
        assertEquals(64, deck.rfc6962LeafHex.length)
        assertEquals("ArticDeckSVG-A4-8cards-InkSave-RFC6962OK", PrintableArticDeckEngine.canonicalSummaryToken())
    }

    @Test
    fun feature255_focusAppearGuard() {
        assertTrue(FocusAppearGuardEngine.auditFocusAppearance().neutralUiCompliant)
        assertEquals("FocApp-WCAG2413-2dp-4p8to1-NeutralUI", FocusAppearGuardEngine.canonicalSummaryToken())
    }

    @Test
    fun feature256_fourthBeatRateAndParityVector() {
        assertEquals(349.23, FourthBeatRateEngine.freqHz(65), 0.01)
        assertEquals(348.83, FourthBeatRateEngine.justPerfectFourthHz(60), 0.01)
        assertEquals(1.18, FourthBeatRateEngine.perfectFourthBeatRateHz(60), 0.01)
        assertEquals(2, FourthBeatRateEngine.temperedFourthCentsOffset())
        val actual = FourthBeatRateEngine.computePhase32ParityVector()
        println("KOTLIN_PHASE32_PARITY=$actual")
        assertEquals(FourthBeatRateEngine.EXPECTED_PHASE32_PARITY, actual)
    }
}
