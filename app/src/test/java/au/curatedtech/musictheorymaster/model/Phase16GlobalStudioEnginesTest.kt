package au.curatedtech.musictheorymaster.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class Phase16GlobalStudioEnginesTest {

    @Test
    fun syncopationSubdivisionMatchesUpbeatContract() {
        val pat = SyncopationSubdivisionEngine.buildUpbeatAnticipation()
        assertEquals("Syncopate-4_4-UpbeatAmp-Tied4to1-NoMic", pat.parityToken)
        assertEquals(8, pat.previewMidi.size)
    }

    @Test
    fun descriptionHygieneVerifiesChaptersAndZeroSpam() {
        val report = DescriptionChapterHygieneEngine.evaluateDescription(listOf(0, 15, 35), 0, true)
        assertEquals("DescCheck-00_00-3ch10s-0Spam-KidsOK", report.parityToken)
        assertTrue(report.kidsCompliant)
    }

    @Test
    fun chromaticPredominantLabListsFourChords() {
        val report = ChromaticPredominantLabEngine.buildCMinorLab()
        assertEquals("ChromPred-CMin-4chords-bII6_ItFrGer6-Offline", report.parityToken)
        assertEquals(4, report.chords.size)
    }

    @Test
    fun blogPrintCssVerifierIncludesPrintMediaRule() {
        val report = BlogPrintStylesheetVerifierEngine.buildAndAuditPrintCss()
        assertEquals("BlogPrint-WCAG22AA-PrintCSS-ClampSans-APA7Note1-AdsOK", report.parityToken)
        assertTrue(report.hasPrintMediaRule)
    }

    @Test
    fun inclusiveVocabVerifierRedactsPiiAndBlocksPaidModels() {
        val ok = FreeTierInclusiveVocabEngine.verifyLessonCopy()
        assertEquals("MTM_INCLUSIVE_V1-FreeOnly-Max20w-0Bias-PII0", ok.parityToken)

        val leak = FreeTierInclusiveVocabEngine.verifyLessonCopy(
            text = "Contact student@example.com for details.",
            paidModelRequested = true
        )
        assertEquals(1, leak.redactedPiiCount)
        assertTrue(leak.paidBlocked)
        assertTrue(leak.parityToken.contains("-PaidBlocked-"))
    }

    @Test
    fun printableChordDeckSeals8CardsWithRfc6962MerkleRoot() {
        val sheet = PrintableChordInversionDeckEngine.buildChordDeckSheet()
        assertEquals("ChordDeckSVG-A4-8cards-InkSave-RFC6962OK", sheet.parityToken)
        assertEquals(64, sheet.merkleRootHex.length)
        assertTrue(sheet.svgContent.contains("viewBox=\"0 0 595 842\""))
    }

    @Test
    fun hoverFreeTooltipGuardVerifiesEscDismissAndTap() {
        val report = HoverFreeTooltipGuardEngine.evaluateDisclosurePolicy(true, true, true)
        assertEquals("TooltipGuard-WCAG1413-EscDismiss-TapOK-NeutralUI", report.parityToken)
    }

    @Test
    fun acousticWavePeriodAndPhase16ParityVectorMatchExactly() {
        val calc = AcousticWavePeriodMathEngine.computePeriod(440.0, "A")
        assertEquals("PeriodMath-A440Hz-2p27ms-OctHalve-NoMic", calc.parityToken)
        assertEquals(2.27, calc.periodMs, 0.01)

        val parity = AcousticWavePeriodMathEngine.computePhase16ParityVector()
        println("KOTLIN_PHASE16_PARITY=$parity")
        assertEquals(AcousticWavePeriodMathEngine.EXPECTED_PHASE16_PARITY, parity)
    }
}
