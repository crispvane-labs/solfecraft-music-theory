package au.curatedtech.musictheorymaster.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class Phase11GlobalStudioEnginesTest {

    @Test
    fun lyricIpaDictionCoachEnforcesWorldwidePublicDomainAndIpaMapping() {
        val plan = LyricIpaDictionCoachEngine.buildDictionPlan()
        assertTrue(plan.isWorldwidePublicDomain)
        assertTrue(plan.publicationYear <= LyricIpaDictionCoachEngine.MAX_PD_YEAR)
        assertEquals(4, plan.syllables.size)
        assertEquals("LyricIPA-PD1761-4syl-SolfegeDoReMi-NoMic", plan.parityToken)

        val ode = LyricIpaDictionCoachEngine.buildDictionPlan("ode_de_1824")
        assertEquals("de", ode.languageCode)
        assertEquals(1824, ode.publicationYear)
    }

    @Test
    fun flashSafeBeatCueCaptionEnforces3HzLimitAndExportsSrtAndVtt() {
        val safe = FlashSafeBeatCueCaptionEngine.buildBeatCaptionPlan(bpm = 120)
        assertTrue(safe.isFlashSafe)
        assertTrue(safe.srtContent.contains("-->"))
        assertTrue(safe.vttContent.startsWith("WEBVTT"))
        assertEquals("BeatCue-2HzFlashSafe-SRTVTT-14LUFS-KidsOK", safe.parityToken)
    }

    @Test
    fun orchestrationRangeCollisionDetectsCrossingsAndLowIntervalMud() {
        val ok = OrchestrationRangeCollisionEngine.evaluateVoicing()
        assertEquals(0, ok.voiceCrossingCount)
        assertTrue(ok.lowIntervalLimitOk)
        assertTrue(ok.nonMedicalNote.contains("not medical advice"))
        assertEquals("OrchCheck-4parts-LowLimOK-0Cross-NonMed", ok.parityToken)

        val muddy = OrchestrationRangeCollisionEngine.evaluateVoicing(
            listOf(
                EnsemblePartVoicing("Alto", 50, 55, 76),
                EnsemblePartVoicing("Tenor", 44, 48, 69),
                EnsemblePartVoicing("Bass", 41, 36, 60),
            ),
        )
        assertFalse(muddy.lowIntervalLimitOk)
    }

    @Test
    fun courseBlogA11yAuditValidatesWcagContrastAltTextTfatAndSingleApa7Note() {
        val ok = CourseBlogAccessibilityAuditEngine.auditHtml()
        assertTrue(ok.wcag22AaPass)
        assertEquals(1, ok.apa7NoteCount)
        assertEquals(0, ok.duplicateRefCount)
        assertTrue(ok.hasValidAltText)
        assertEquals("A11yBlog-WCAG22AA-4p5to1-TFAT24px-APA7Note1", ok.parityToken)

        val bad = CourseBlogAccessibilityAuditEngine.auditHtml(
            html = """<div><img src="x.png" /><p>kid@example.com on old.blogspot.com</p><p>Reference: dup</p></div>""",
            contrastRatio = 3.1,
            tfatBufferPx = 12,
        )
        assertFalse(bad.wcag22AaPass)
        assertTrue(bad.issues.size >= 5)
    }

    @Test
    fun freeTierPracticePlanDiffBlocksPaidRedactsPiiAndDetectsHallucinations() {
        val ok = FreeTierPracticePlanDiffEngine.verifyAndSealPlan()
        assertEquals("MTM_STUDY_PLAN_V1", ok.formatVersion)
        assertEquals(0, ok.hallucinationCount)
        assertEquals(0, ok.redactedPiiCount)
        assertEquals(64, ok.merkleRootHex.length)
        assertEquals("MTM_STUDY_PLAN_V1-FreeOnly-5d-0Halluc-PII0", ok.parityToken)

        val bad = FreeTierPracticePlanDiffEngine.verifyAndSealPlan(
            pastedAiNote = "Email teacher@example.com for a 6-semitone fifth",
            claimedFifthSemitones = 6,
            confirmPaid = true,
        )
        assertEquals(1, bad.hallucinationCount)
        assertEquals(1, bad.redactedPiiCount)
        assertTrue(bad.parityToken.contains("-PaidBlocked-"))
    }

    @Test
    fun printableRhythmPieDialGeneratesA4InkSavingSvgWithMerkleSeal() {
        val kit = PrintableRhythmPieDialEngine.buildA4RhythmPieKit()
        assertEquals("A4", kit.pageFormat)
        assertEquals(5, kit.fractionLabels.size)
        assertTrue(kit.svgContent.contains("""viewBox="0 0 595 842""""))
        assertTrue(kit.svgContent.contains("""fill="#FFFFFF""""))
        assertEquals(64, kit.merkleRootHex.length)
        assertEquals("RhythmPieSVG-A4-5frac-Dial3to2-RFC6962OK", kit.parityToken)
    }

    @Test
    fun multiWindowKeyboardFocusTesterValidatesWcag2411AndNeutralUi() {
        val report = MultiWindowKeyboardFocusTesterEngine.evaluateFocusOrder()
        assertTrue(report.focusNotObscuredWcag2411)
        assertTrue(report.neutralPlatformUi)
        assertTrue(report.desktopWindowReady)
        assertEquals("FocusOrder-WCAG2411-5keys-NeutralUI-DeXOK", report.parityToken)
    }

    @Test
    fun acousticBeatFrequencyForkComputesPureAndEtBeatAndPhase11ParityVector() {
        val pure = AcousticBeatFrequencyForkEngine.evaluateIntervalBeat()
        assertTrue(pure.isPureZeroBeat)
        assertEquals(0.0, pure.beatFrequencyHz, 0.001)
        assertEquals("BeatFork-440Hz-M3Just-0.0HzPure-NoMic", pure.parityToken)

        val et = AcousticBeatFrequencyForkEngine.evaluateIntervalBeat(comparePureAgainstSelf = false)
        assertFalse(et.isPureZeroBeat)
        assertTrue(et.beatFrequencyHz > 4.0)

        val parity = AcousticBeatFrequencyForkEngine.computePhase11ParityVector()
        println("KOTLIN_PHASE11_PARITY=$parity")
        assertEquals(AcousticBeatFrequencyForkEngine.EXPECTED_PHASE11_PARITY, parity)
    }
}
