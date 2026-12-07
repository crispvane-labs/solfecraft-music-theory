package au.curatedtech.musictheorymaster.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class Phase31GlobalStudioEnginesTest {
    @Test
    fun feature241_doubleDotLab() {
        assertEquals(875, DoubleDotLabEngine.reference.doubleDottedMs)
        assertEquals(125, DoubleDotLabEngine.reference.remainderMs)
        assertEquals("DblDot-7to1-875ms125ms-120BPM-NoMic", DoubleDotLabEngine.canonicalSummaryToken())
    }

    @Test
    fun feature242_sampleRateGuard() {
        assertTrue(SampleRateGuardEngine.evaluateMaster().kidsSafe)
        assertEquals("SmpRate-48kHz-24bit-0Alias-KidsOK", SampleRateGuardEngine.canonicalSummaryToken())
    }

    @Test
    fun feature243_alteredDomLab() {
        assertEquals(listOf("G", "B", "D", "F", "Ab"), AlteredDomLabEngine.reference.g7b9)
        assertEquals(listOf("G", "B", "D", "F", "A#"), AlteredDomLabEngine.reference.g7s9)
        assertEquals("AltDom-G7b9-G7s9-G7s5-Offline", AlteredDomLabEngine.canonicalSummaryToken())
    }

    @Test
    fun feature244_blogCiteRefVerifier() {
        assertTrue(BlogCiteRefVerifierEngine.auditCitations().adsCompliant)
        assertEquals("BlogCite-WCAG131-CiteTag-APA7Note1-AdsOK", BlogCiteRefVerifierEngine.canonicalSummaryToken())
    }

    @Test
    fun feature245_freeTierInvDrill() {
        val r = FreeTierInvDrillEngine.verifyDrill()
        assertEquals(3, r.positions.size)
        assertEquals(0, r.piiHits)
        assertEquals("MTM_INV_V1-FreeOnly-R53_F6_S64-0PII", FreeTierInvDrillEngine.canonicalSummaryToken())
    }

    @Test
    fun feature246_printableMeterDeck() {
        val deck = PrintableMeterDeckEngine.buildA4Deck()
        assertEquals(8, deck.cardCount)
        assertEquals(64, deck.rfc6962LeafHex.length)
        assertEquals("MeterDeckSVG-A4-8cards-InkSave-RFC6962OK", PrintableMeterDeckEngine.canonicalSummaryToken())
    }

    @Test
    fun feature247_motionAltGuard() {
        assertTrue(MotionAltGuardEngine.auditMotionAlternatives().neutralUiCompliant)
        assertEquals("MotAlt-WCAG254-0ShakeOnly-TapOK-NeutralUI", MotionAltGuardEngine.canonicalSummaryToken())
    }

    @Test
    fun feature248_thirdBeatRateAndParityVector() {
        assertEquals(329.63, ThirdBeatRateEngine.freqHz(64), 0.01)
        assertEquals(327.03, ThirdBeatRateEngine.justMajorThirdHz(60), 0.01)
        assertEquals(10.38, ThirdBeatRateEngine.majorThirdBeatRateHz(60), 0.01)
        assertEquals(14, ThirdBeatRateEngine.temperedThirdCentsOffset())
        val actual = ThirdBeatRateEngine.computePhase31ParityVector()
        println("KOTLIN_PHASE31_PARITY=$actual")
        assertEquals(ThirdBeatRateEngine.EXPECTED_PHASE31_PARITY, actual)
    }
}
