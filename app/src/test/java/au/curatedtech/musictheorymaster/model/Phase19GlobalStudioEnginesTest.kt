package au.curatedtech.musictheorymaster.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class Phase19GlobalStudioEnginesTest {

    @Test
    fun tupletRatioTrainerMatchesTripletAndQuintupletScales() {
        val pat = TupletRatioTrainerEngine.buildTripletAndQuintupletLab()
        assertEquals("TupletLab-3in2_0p67x-5in4_0p80x-NoMic", pat.parityToken)
        assertEquals(0.67, pat.tripletScale, 0.001)
        assertEquals(0.80, pat.quintupletScale, 0.001)
    }

    @Test
    fun thumbnailContrastCoverageGuardVerifiesKidsThresholds() {
        val report = ThumbnailContrastCoverageEngine.evaluateThumbnail(1280, 720, 4.5, 20, true)
        assertEquals("ThumbGuard-1280x720-4p5to1-Text20pct-KidsOK", report.parityToken)
        assertTrue(report.kidsCompliant)
    }

    @Test
    fun pedalPointLabContainsTonicAndDominantPedals() {
        val report = PedalPointBassLabEngine.buildCMajorPedalLab()
        assertEquals("PedalLab-CMaj-TonicC_DomG-4chords-Offline", report.parityToken)
        assertEquals(2, report.examples.size)
    }

    @Test
    fun blogLinkPurposeVerifierConfirmsZeroGenericAnchors() {
        val report = BlogLinkPurposeVerifierEngine.buildAndAuditLinks()
        assertEquals("BlogLink-WCAG244-0Generic-NoOpener-APA7Note1-AdsOK", report.parityToken)
        assertEquals(0, report.genericAnchorCount)
        assertTrue(report.hasNoOpener)
    }

    @Test
    fun encouragementVerifierRedactsPiiAndBlocksPaidModels() {
        val ok = FreeTierEncouragementVerifierEngine.verifyEncouragement()
        assertEquals("MTM_ENCOURAGE_V1-FreeOnly-GrowthOK-0Shame-PII0", ok.parityToken)

        val leak = FreeTierEncouragementVerifierEngine.verifyEncouragement(
            text = "Contact parent@example.com for feedback.",
            paidModelRequested = true
        )
        assertEquals(1, leak.redactedPiiCount)
        assertTrue(leak.paidBlocked)
        assertTrue(leak.parityToken.contains("-PaidBlocked-"))
    }

    @Test
    fun printableTempoDeckSeals8CardsWithRfc6962MerkleRoot() {
        val sheet = PrintableTempoReferenceDeckEngine.buildTempoDeckSheet()
        assertEquals("TempoDeckSVG-A4-8cards-InkSave-RFC6962OK", sheet.parityToken)
        assertEquals(64, sheet.merkleRootHex.length)
        assertTrue(sheet.svgContent.contains("viewBox=\"0 0 595 842\""))
    }

    @Test
    fun consistentHelpGuardVerifiesWcag326() {
        val report = ConsistentHelpGuardEngine.evaluateHelpPolicy(true, true, true)
        assertEquals("HelpGuard-WCAG326-ConsistentPos-Offline0Net-NeutralUI", report.parityToken)
    }

    @Test
    fun acousticSemitoneRatioAndPhase19ParityVectorMatchExactly() {
        val calc = AcousticSemitoneRatioMathEngine.computeSemitoneStep(440.0)
        assertEquals("TetRatio-2pow1_12-1p0595-A440_As466-NoMic", calc.parityToken)
        assertEquals(1.0595, calc.semitoneFactor, 0.0001)
        assertEquals(466.16, calc.nextSemitoneHz, 0.01)

        val parity = AcousticSemitoneRatioMathEngine.computePhase19ParityVector()
        println("KOTLIN_PHASE19_PARITY=$parity")
        assertEquals(AcousticSemitoneRatioMathEngine.EXPECTED_PHASE19_PARITY, parity)
    }
}
