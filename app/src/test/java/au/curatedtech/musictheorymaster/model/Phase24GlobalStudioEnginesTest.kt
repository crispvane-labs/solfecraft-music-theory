package au.curatedtech.musictheorymaster.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class Phase24GlobalStudioEnginesTest {
    @Test
    fun feature185_polyrhythmGridTrainer() {
        assertEquals(6, PolyrhythmGridTrainerEngine.threeAgainstTwo.lcmSteps)
        assertEquals(12, PolyrhythmGridTrainerEngine.fourAgainstThree.lcmSteps)
        assertEquals("PolyGrid-3vs2_LCM6-4vs3_LCM12-NoMic", PolyrhythmGridTrainerEngine.canonicalSummaryToken())
    }

    @Test
    fun feature186_endCardFadePrecheck() {
        assertTrue(EndCardFadePrecheckEngine.evaluateEndCard().kidsSafe)
        assertEquals("EndFade-2sOut-0LoudJump-16x9Safe-KidsOK", EndCardFadePrecheckEngine.canonicalSummaryToken())
    }

    @Test
    fun feature187_pentatonicBluesLab() {
        assertEquals(5, PentatonicBluesLabEngine.reference.cMajorPentatonic.size)
        assertEquals("Eb", PentatonicBluesLabEngine.reference.blueNote)
        assertEquals("PentaBlues-CMaj5-AMinBlues6_b5Eb-Offline", PentatonicBluesLabEngine.canonicalSummaryToken())
    }

    @Test
    fun feature188_blogFigureLazyVerifier() {
        assertTrue(BlogFigureLazyVerifierEngine.auditHtml().adsCompliant)
        assertEquals("BlogFig-WCAG22AA-LazyDims-APA7Note1-AdsOK", BlogFigureLazyVerifierEngine.canonicalSummaryToken())
    }

    @Test
    fun feature189_freeTierEarIntervalSet() {
        val r = FreeTierEarIntervalSetEngine.verifySet()
        assertEquals(4, r.intervals.size)
        assertEquals(0, r.piiHits)
        assertEquals("MTM_EARSET_V1-FreeOnly-4IntSet-0PII", FreeTierEarIntervalSetEngine.canonicalSummaryToken())
    }

    @Test
    fun feature190_printableRhythmRestDeck() {
        val deck = PrintableRhythmRestDeckEngine.buildA4Deck()
        assertEquals(8, deck.cardCount)
        assertEquals(64, deck.rfc6962LeafHex.length)
        assertEquals("RhythmRestSVG-A4-8cards-InkSave-RFC6962OK", PrintableRhythmRestDeckEngine.canonicalSummaryToken())
    }

    @Test
    fun feature191_pageTitleHeadingGuard() {
        assertTrue(PageTitleHeadingGuardEngine.auditScreens().neutralUiCompliant)
        assertEquals("TitleGuard-WCAG242-UniqueTitle-0EmptyH-NeutralUI", PageTitleHeadingGuardEngine.canonicalSummaryToken())
    }

    @Test
    fun feature192_subdivisionMsAndParityVector() {
        assertEquals(500, AcousticSubdivisionMsEngine.subdivisionMs(120, 1))
        assertEquals(250, AcousticSubdivisionMsEngine.subdivisionMs(120, 2))
        assertEquals(125, AcousticSubdivisionMsEngine.subdivisionMs(120, 4))
        val actual = AcousticSubdivisionMsEngine.computePhase24ParityVector()
        println("KOTLIN_PHASE24_PARITY=$actual")
        assertEquals(AcousticSubdivisionMsEngine.EXPECTED_PHASE24_PARITY, actual)
    }
}
