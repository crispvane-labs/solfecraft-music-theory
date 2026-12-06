package au.curatedtech.musictheorymaster.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class Phase12GlobalStudioEnginesTest {

    @Test
    fun choralePhraseBreathingPlanMatchesPublicDomainNonMedContract() {
        val plan = ChoralePhraseBreathingEngine.buildPlan(0)
        assertEquals("BreathPhrase-PD1567-4bars-2Breath-NonMed-NoMic", plan.parityToken)
        assertTrue(plan.nonMedicalNotice.contains("not medical", ignoreCase = true))
    }

    @Test
    fun audioDescriptionScriptEnforcesWcag125AndKidsSafety() {
        val script = AudioDescriptionScriptEngine.buildScript(150, 14, true)
        assertEquals("AudioDesc-WCAG125-3cues-150WPM-14LUFS-KidsOK", script.parityToken)
        assertTrue(script.formattedScript.contains("00:00"))
        assertTrue(script.formattedScript.contains("SynthNone"))
    }

    @Test
    fun handSpanErgonomicsRevoicesWideChordsForSmallHands() {
        val report = HandSpanVoicingErgonomicsEngine.evaluateVoicing(listOf(60, 64, 67, 72), 7, "Child7st")
        assertEquals("HandSpan-Child7st-RevoiceOK-0Strain-NonMed", report.parityToken)
        assertEquals(0, report.strainCount)
        assertTrue(report.revoicedSpanSemitones <= 7)
    }

    @Test
    fun blogFaqLinterValidatesSemanticsAndFlagsClickbait() {
        val clean = BlogFaqLinkLinterEngine.auditAndRenderFaq()
        assertEquals("BlogFAQ-WCAG22AA-3QA-ClampSans-APA7Note1-AdsOK", clean.parityToken)
        assertTrue(clean.passedAdsPolicy)
        assertTrue(clean.htmlSnippet.contains("<details>"))
        assertTrue(clean.htmlSnippet.contains("<em>Note.</em>"))

        val flagged = BlogFaqLinkLinterEngine.auditAndRenderFaq(
            listOf(BlogFaqItem("Click here now!", "javascript:alert(1)"))
        )
        assertFalse(flagged.passedAdsPolicy)
        assertTrue(flagged.parityToken.endsWith("-AdsFlag"))
    }

    @Test
    fun freeTierQuizVerifierRedactsPiiAndBlocksPaidEscalation() {
        val ok = FreeTierQuizDistractorVerifierEngine.verifyQuizItem()
        assertEquals("MTM_QUIZ_VERIFY_V1-FreeOnly-1Key3Dist-0Halluc-PII0", ok.parityToken)
        assertEquals(0, ok.redactedPiiCount)

        val leak = FreeTierQuizDistractorVerifierEngine.verifyQuizItem(
            prompt = "Send score to student@example.com",
            paidModelRequested = true
        )
        assertEquals(1, leak.redactedPiiCount)
        assertTrue(leak.paidBlocked)
        assertTrue(leak.parityToken.contains("-PaidBlocked-"))
    }

    @Test
    fun printableDominoesSheetSealsWithRfc6962MerkleRoot() {
        val sheet = PrintableDominoesCutoutEngine.buildDominoSheet()
        assertEquals("DominoSVG-A4-12tiles-InkSave-RFC6962OK", sheet.parityToken)
        assertEquals(64, sheet.merkleRootHex.length)
        assertTrue(sheet.svgContent.contains("viewBox=\"0 0 595 842\""))
    }

    @Test
    fun reducedMotionEinkGuardVerifiesAaaContrastAndZeroAnim() {
        val report = ReducedMotionEinkDisplayEngine.evaluateDisplayProfile(7.0, 0, true, true)
        assertEquals("CalmDisplay-WCAG233-AAA7to1-0Anim-EInkDeXOK", report.parityToken)
    }

    @Test
    fun harmonicSeriesExplorerAndPhase12ParityVectorMatchExactly() {
        val exploration = HarmonicSeriesOvertoneEngine.exploreSeries("A2", 110.0, 8, 75)
        assertEquals("HarmSeries-A2_110Hz-H1to8-H7m31c-Safe75dB-NoMic", exploration.parityToken)
        assertEquals(8, exploration.partials.size)
        assertEquals(-31, exploration.partials[6].centsFrom12Tet)

        val parity = HarmonicSeriesOvertoneEngine.computePhase12ParityVector()
        println("KOTLIN_PHASE12_PARITY=$parity")
        assertEquals(HarmonicSeriesOvertoneEngine.EXPECTED_PHASE12_PARITY, parity)
    }
}
