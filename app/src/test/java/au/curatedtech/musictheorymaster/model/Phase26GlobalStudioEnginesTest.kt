package au.curatedtech.musictheorymaster.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class Phase26GlobalStudioEnginesTest {
    @Test
    fun feature201_dottedQuarterPulse() {
        assertEquals(3, DottedQuarterPulseEngine.nineEight.dottedQuarterBeats)
        assertEquals(4, DottedQuarterPulseEngine.twelveEight.dottedQuarterBeats)
        assertEquals("DotQtrPulse-9_8_3b-12_8_4b-NoMic", DottedQuarterPulseEngine.canonicalSummaryToken())
    }

    @Test
    fun feature202_audioDcOffsetPrecheck() {
        assertTrue(AudioDcOffsetPrecheckEngine.evaluateMaster().kidsSafe)
        assertEquals("DcOffset-0p00-m1p0dBTP-48kHz-KidsOK", AudioDcOffsetPrecheckEngine.canonicalSummaryToken())
    }

    @Test
    fun feature203_augDimTriadLab() {
        assertEquals(listOf("C", "E", "G#"), AugDimTriadLabEngine.reference.augNotes)
        assertEquals(listOf("C", "Eb", "Gb"), AugDimTriadLabEngine.reference.dimNotes)
        assertEquals("AugDimLab-CAug_4p4-CDim_3p3-Offline", AugDimTriadLabEngine.canonicalSummaryToken())
    }

    @Test
    fun feature204_blogTimeFreshnessVerifier() {
        assertTrue(BlogTimeFreshnessVerifierEngine.auditHtml().adsCompliant)
        assertEquals("BlogTime-WCAG22AA-ISO8601-APA7Note1-AdsOK", BlogTimeFreshnessVerifierEngine.canonicalSummaryToken())
    }

    @Test
    fun feature205_freeTierRepertoireBalance() {
        val r = FreeTierRepertoireBalanceEngine.verifyBalance()
        assertEquals(100, r.techPct + r.theoryPct + r.piecesPct)
        assertEquals(0, r.piiHits)
        assertEquals("MTM_REP_V1-FreeOnly-30_30_40-0PII", FreeTierRepertoireBalanceEngine.canonicalSummaryToken())
    }

    @Test
    fun feature206_printableOrnamentDeck() {
        val deck = PrintableOrnamentDeckEngine.buildA4Deck()
        assertEquals(8, deck.cardCount)
        assertEquals(64, deck.rfc6962LeafHex.length)
        assertEquals("OrnDeckSVG-A4-8cards-InkSave-RFC6962OK", PrintableOrnamentDeckEngine.canonicalSummaryToken())
    }

    @Test
    fun feature207_singleTapAltGuard() {
        assertTrue(SingleTapAltGuardEngine.auditGestures().neutralUiCompliant)
        assertEquals("TapAlt-WCAG251-SingleTap-0PinchLock-NeutralUI", SingleTapAltGuardEngine.canonicalSummaryToken())
    }

    @Test
    fun feature208_semitoneCentsAndParityVector() {
        assertEquals(100, AcousticSemitoneCentsEngine.centsForSemitones(1))
        assertEquals(700, AcousticSemitoneCentsEngine.centsForSemitones(7))
        assertEquals(1200, AcousticSemitoneCentsEngine.centsForSemitones(12))
        val actual = AcousticSemitoneCentsEngine.computePhase26ParityVector()
        println("KOTLIN_PHASE26_PARITY=$actual")
        assertEquals(AcousticSemitoneCentsEngine.EXPECTED_PHASE26_PARITY, actual)
    }
}
