package au.curatedtech.musictheorymaster.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class Phase18GlobalStudioEnginesTest {

    @Test
    fun dottedRhythmSubdivisionMatchesMultipliers() {
        val pat = DottedRhythmSubdivisionEngine.buildDottedFourFourLab()
        assertEquals("DotRhythm-4_4-Dot1p5x-DblDot1p75x-NoMic", pat.parityToken)
        assertEquals(1.5, pat.singleDotMultiplier, 0.001)
        assertEquals(1.75, pat.doubleDotMultiplier, 0.001)
    }

    @Test
    fun titleLanguageHygieneVerifiesBcp47AndZeroAllCaps() {
        val report = TitleLanguageHygieneEngine.evaluateTitleAndLang()
        assertEquals("TitleLang-BCP47enAU-Max70ch-0AllCaps-KidsOK", report.parityToken)
        assertTrue(report.kidsCompliant)
    }

    @Test
    fun suspensionLabListsFourCounterpointSuspensions() {
        val report = SuspensionResolutionLabEngine.buildCMajorSuspensionLab()
        assertEquals("SuspLab-CMaj-4types-43_98_76_23-Offline", report.parityToken)
        assertEquals(4, report.suspensions.size)
    }

    @Test
    fun blogHeadingHierarchyVerifiesSingleH1AndLandmarks() {
        val report = BlogHeadingHierarchyVerifierEngine.buildAndAuditHeadings()
        assertEquals("BlogHead-WCAG246-1H1-NoSkip-APA7Note1-AdsOK", report.parityToken)
        assertEquals(1, report.h1Count)
        assertTrue(report.hasMainArticle)
    }

    @Test
    fun jargonExplainerRedactsPiiAndBlocksPaidModels() {
        val ok = FreeTierJargonExplainerEngine.verifyFamilyGlossCopy()
        assertEquals("MTM_JARGON_V1-FreeOnly-GlossOK-0Unexplained-PII0", ok.parityToken)

        val leak = FreeTierJargonExplainerEngine.verifyFamilyGlossCopy(
            text = "Email teacher@example.com for a cadence (phrase ending).",
            paidModelRequested = true
        )
        assertEquals(1, leak.redactedPiiCount)
        assertTrue(leak.paidBlocked)
        assertTrue(leak.parityToken.contains("-PaidBlocked-"))
    }

    @Test
    fun printableDynamicCardsSeals8CardsWithRfc6962MerkleRoot() {
        val sheet = PrintableDynamicArticulationEngine.buildDynamicCardsSheet()
        assertEquals("DynArtSVG-A4-8cards-InkSave-RFC6962OK", sheet.parityToken)
        assertEquals(64, sheet.merkleRootHex.length)
        assertTrue(sheet.svgContent.contains("viewBox=\"0 0 595 842\""))
    }

    @Test
    fun errorPreventionGuardVerifiesWcag334() {
        val report = ErrorPreventionUndoGuardEngine.evaluatePolicy(true, 0, true)
        assertEquals("ErrPrev-WCAG334-ConfirmUndo-0AutoLoss-NeutralUI", report.parityToken)
    }

    @Test
    fun acousticCentDeviationAndPhase18ParityVectorMatchExactly() {
        val calc = AcousticCentDeviationMathEngine.computePureFifthCents(440.0)
        assertEquals("CentMath-P5_3to2-701p96c-Plus1p96c-NoMic", calc.parityToken)
        assertEquals(701.96, calc.cents, 0.01)

        val parity = AcousticCentDeviationMathEngine.computePhase18ParityVector()
        println("KOTLIN_PHASE18_PARITY=$parity")
        assertEquals(AcousticCentDeviationMathEngine.EXPECTED_PHASE18_PARITY, parity)
    }
}
