package au.curatedtech.musictheorymaster.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class Phase30GlobalStudioEnginesTest {
    @Test
    fun feature233_dottedEighthLab() {
        assertEquals(375, DottedEighthLabEngine.reference.dottedEighthMs)
        assertEquals(125, DottedEighthLabEngine.reference.sixteenthMs)
        assertEquals("DotEighth-3to1-375ms125ms-120BPM-NoMic", DottedEighthLabEngine.canonicalSummaryToken())
    }

    @Test
    fun feature234_headroomClipGuard() {
        assertTrue(HeadroomClipGuardEngine.evaluateExport().kidsSafe)
        assertEquals("Headroom-m1dBTP-0Clips-m14LUFS-KidsOK", HeadroomClipGuardEngine.canonicalSummaryToken())
    }

    @Test
    fun feature235_tritoneSubLab() {
        assertEquals(listOf("B", "F"), TritoneSubLabEngine.reference.sharedGuideTones)
        assertEquals(6, TritoneSubLabEngine.reference.tritoneSemitones)
        assertEquals("TriSub-G7_Db7-SharedBF-6st-Offline", TritoneSubLabEngine.canonicalSummaryToken())
    }

    @Test
    fun feature236_blogLangPartVerifier() {
        assertTrue(BlogLangPartVerifierEngine.auditParts().adsCompliant)
        assertEquals("BlogPart-WCAG312-LangItDe-APA7Note1-AdsOK", BlogLangPartVerifierEngine.canonicalSummaryToken())
    }

    @Test
    fun feature237_freeTierModeDrill() {
        val r = FreeTierModeDrillEngine.verifyDrill()
        assertEquals(4, r.modes.size)
        assertEquals(0, r.piiHits)
        assertEquals("MTM_MODE_V1-FreeOnly-IonDorMixAeo-0PII", FreeTierModeDrillEngine.canonicalSummaryToken())
    }

    @Test
    fun feature238_printableChordQualDeck() {
        val deck = PrintableChordQualDeckEngine.buildA4Deck()
        assertEquals(8, deck.cardCount)
        assertEquals(64, deck.rfc6962LeafHex.length)
        assertEquals("QualDeckSVG-A4-8cards-InkSave-RFC6962OK", PrintableChordQualDeckEngine.canonicalSummaryToken())
    }

    @Test
    fun feature239_textSpacingGuard() {
        assertTrue(TextSpacingGuardEngine.auditSpacing().neutralUiCompliant)
        assertEquals("TxtSpace-WCAG1412-1p5LH-0Clip-NeutralUI", TextSpacingGuardEngine.canonicalSummaryToken())
    }

    @Test
    fun feature240_fifthBeatRateAndParityVector() {
        assertEquals(392.00, FifthBeatRateEngine.freqHz(67), 0.01)
        assertEquals(392.44, FifthBeatRateEngine.justFifthHz(60), 0.01)
        assertEquals(0.89, FifthBeatRateEngine.fifthBeatRateHz(60), 0.01)
        assertEquals(-2, FifthBeatRateEngine.temperedFifthCentsOffset())
        val actual = FifthBeatRateEngine.computePhase30ParityVector()
        println("KOTLIN_PHASE30_PARITY=$actual")
        assertEquals(FifthBeatRateEngine.EXPECTED_PHASE30_PARITY, actual)
    }
}
