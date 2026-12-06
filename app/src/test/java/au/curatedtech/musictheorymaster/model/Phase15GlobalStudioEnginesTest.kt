package au.curatedtech.musictheorymaster.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class Phase15GlobalStudioEnginesTest {

    @Test
    fun compoundMeterComparisonContrastsSixEightAndThreeFour() {
        val cmp = CompoundMeterGroupingEngine.buildSixEightVsThreeFour()
        assertEquals("CompMeter-6_8vs3_4-2dotted-3plus3-NoMic", cmp.parityToken)
        assertEquals(6, cmp.compoundAccents.size)
        assertEquals(6, cmp.simpleAccents.size)
    }

    @Test
    fun endScreenSafeZoneVerifies1080p20sZeroClickbait() {
        val report = EndScreenSafeZoneGuardEngine.evaluateOutro(1920, 1080, 20, 0, true)
        assertEquals("EndScreen-1920x1080-20sSafe-0Clickbait-KidsOK", report.parityToken)
        assertTrue(report.kidsCompliant)
    }

    @Test
    fun secondaryDominantBuilderListsThreeCMajorTargets() {
        val report = SecondaryDominantBuilderEngine.buildCMajorTargets()
        assertEquals("SecDom-CMaj-3targets-V7ofV_vi_ii-Offline", report.parityToken)
        assertEquals(3, report.pairs.size)
    }

    @Test
    fun blogBreadcrumbVerifierValidatesCanonicalAndApa7Note() {
        val report = BlogBreadcrumbCanonicalVerifierEngine.auditBreadcrumb()
        assertEquals("BlogCrumb-WCAG248-3levels-CanonicalOK-APA7Note1-AdsOK", report.parityToken)
        assertTrue(report.canonicalValid)
        assertTrue(report.htmlSnippet.contains("aria-label=\"Breadcrumb\""))
        assertTrue(report.htmlSnippet.contains("<em>Note.</em>"))
    }

    @Test
    fun gentleGoalVerifierEnforcesZeroDarkPatternsAndRedactsPii() {
        val ok = FreeTierGentleGoalVerifierEngine.verifyGoalPolicy()
        assertEquals("MTM_GENTLE_GOAL_V1-FreeOnly-0DarkPat-10mGoal-PII0", ok.parityToken)

        val bad = FreeTierGentleGoalVerifierEngine.verifyGoalPolicy(
            punitiveStreakReset = true,
            notes = "Notify parent@example.com",
            paidModelRequested = true
        )
        assertEquals(1, bad.darkPatternCount)
        assertEquals(1, bad.redactedPiiCount)
        assertTrue(bad.paidBlocked)
        assertTrue(bad.parityToken.contains("-PaidBlocked-"))
    }

    @Test
    fun printableOstinatoSheetSeals6CardsWithRfc6962MerkleRoot() {
        val sheet = PrintableOstinatoCardsEngine.buildOstinatoSheet()
        assertEquals("OstinatoSVG-A4-6cards-InkSave-RFC6962OK", sheet.parityToken)
        assertEquals(64, sheet.merkleRootHex.length)
        assertTrue(sheet.svgContent.contains("viewBox=\"0 0 595 842\""))
    }

    @Test
    fun pointerCancellationGuardVerifiesUpEventAndUndo() {
        val report = PointerCancellationUndoGuardEngine.evaluateInteractionPolicy(true, true, true)
        assertEquals("TapCancel-WCAG252-UpEvent-UndoOK-NeutralUI", report.parityToken)
    }

    @Test
    fun acousticDecibelDistanceAndPhase15ParityVectorMatchExactly() {
        val calc = AcousticDecibelDistanceEngine.computeInverseSquareDrop(80, 75)
        assertEquals("DecibelMath-1m80dB-2m74dB-4m68dB-Safe75dB-NoMic", calc.parityToken)
        assertEquals(74, calc.splAt2mDb)
        assertEquals(68, calc.splAt4mDb)

        val parity = AcousticDecibelDistanceEngine.computePhase15ParityVector()
        println("KOTLIN_PHASE15_PARITY=$parity")
        assertEquals(AcousticDecibelDistanceEngine.EXPECTED_PHASE15_PARITY, parity)
    }
}
