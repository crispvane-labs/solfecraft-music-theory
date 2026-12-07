package au.curatedtech.musictheorymaster.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class Phase25GlobalStudioEnginesTest {
    @Test
    fun feature193_crossAccentMeterShift() {
        assertEquals(7, CrossAccentMeterShiftEngine.reference.totalBeats)
        assertEquals("MeterShift-3_4to4_4-7Beats-NoMic", CrossAccentMeterShiftEngine.canonicalSummaryToken())
    }

    @Test
    fun feature194_noiseFloorTrimPrecheck() {
        assertTrue(NoiseFloorTrimPrecheckEngine.evaluateAudio().kidsSafe)
        assertEquals("NoiseFloor-m60dBFS-Trim1s-KidsOK", NoiseFloorTrimPrecheckEngine.canonicalSummaryToken())
    }

    @Test
    fun feature195_symmetricalScaleLab() {
        assertEquals(6, SymmetricalScaleLabEngine.reference.wholeTone.size)
        assertEquals(8, SymmetricalScaleLabEngine.reference.octatonicDim.size)
        assertEquals("SymScale-WT6-OctDim8-Offline", SymmetricalScaleLabEngine.canonicalSummaryToken())
    }

    @Test
    fun feature196_blogLangOrderVerifier() {
        assertTrue(BlogLangOrderVerifierEngine.auditHtml().adsCompliant)
        assertEquals("BlogLang-WCAG311-enAU-LinearDOM-APA7Note1-AdsOK", BlogLangOrderVerifierEngine.canonicalSummaryToken())
    }

    @Test
    fun feature197_freeTierMilestoneReview() {
        val r = FreeTierMilestoneReviewEngine.verifySchedule()
        assertEquals(listOf(1, 3, 7, 14), r.reviewDays)
        assertEquals(0, r.piiHits)
        assertEquals("MTM_MILESTONE_V1-FreeOnly-D1_3_7_14-0PII", FreeTierMilestoneReviewEngine.canonicalSummaryToken())
    }

    @Test
    fun feature198_printableCadenceDeck() {
        val deck = PrintableCadenceDeckEngine.buildA4Deck()
        assertEquals(8, deck.cardCount)
        assertEquals(64, deck.rfc6962LeafHex.length)
        assertEquals("CadenceDeckSVG-A4-8cards-InkSave-RFC6962OK", PrintableCadenceDeckEngine.canonicalSummaryToken())
    }

    @Test
    fun feature199_nonTextContrastGuard() {
        assertTrue(NonTextContrastGuardEngine.auditControls().neutralUiCompliant)
        assertEquals("NonTextUI-WCAG1411-4p2to1-0HiddenBorder-NeutralUI", NonTextContrastGuardEngine.canonicalSummaryToken())
    }

    @Test
    fun feature200_overtoneCentsAndParityVector() {
        assertEquals(1200, AcousticOvertoneCentsEngine.harmonicCents(2))
        assertEquals(1902, AcousticOvertoneCentsEngine.harmonicCents(3))
        assertEquals(2400, AcousticOvertoneCentsEngine.harmonicCents(4))
        assertEquals(2786, AcousticOvertoneCentsEngine.harmonicCents(5))
        val actual = AcousticOvertoneCentsEngine.computePhase25ParityVector()
        println("KOTLIN_PHASE25_PARITY=$actual")
        assertEquals(AcousticOvertoneCentsEngine.EXPECTED_PHASE25_PARITY, actual)
    }
}
