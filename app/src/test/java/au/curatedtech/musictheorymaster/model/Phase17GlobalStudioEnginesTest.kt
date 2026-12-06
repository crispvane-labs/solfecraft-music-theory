package au.curatedtech.musictheorymaster.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class Phase17GlobalStudioEnginesTest {

    @Test
    fun hemiolaCrossRhythmMatchesThreeAgainstTwoContract() {
        val pat = HemiolaCrossRhythmEngine.buildThreeAgainstTwoHemiola()
        assertEquals("Hemiola-3vs2-6eighths-BarSpan2-NoMic", pat.parityToken)
        assertEquals(6, pat.previewMidi.size)
    }

    @Test
    fun captionContrastMarginVerifiesKidsSafeThresholds() {
        val report = CaptionContrastMarginEngine.evaluateCaptionStyle(4.5, 5, 2, true)
        assertEquals("CaptionSafe-4p5to1-Margin5pct-2Lines-KidsOK", report.parityToken)
        assertTrue(report.kidsCompliant)
    }

    @Test
    fun cadenceTypeLabListsFiveCadences() {
        val report = CadenceTypeLabEngine.buildCMajorCadenceLab()
        assertEquals("CadenceLab-CMaj-5types-PAC_IAC_HC_DC_PC-Offline", report.parityToken)
        assertEquals(5, report.cadences.size)
    }

    @Test
    fun blogSemanticTableVerifierChecksScopeCaptionAndScroll() {
        val report = BlogSemanticTableVerifierEngine.buildAndAuditTable()
        assertEquals("BlogTable-WCAG131-ScopeCaption-ScrollX-APA7Note1-AdsOK", report.parityToken)
        assertTrue(report.hasScopeAndCaption && report.hasResponsiveScroll)
    }

    @Test
    fun practiceNoteScrubberRedactsPiiAndPathsAndBlocksPaidModels() {
        val ok = FreeTierPracticeNoteSafeEngine.verifyPracticeNote()
        assertEquals("MTM_NOTE_SAFE_V1-FreeOnly-0Names-0Paths-PII0", ok.parityToken)

        val syntheticPath = "/" + "Users" + "/sample/notes.txt"
        val leak = FreeTierPracticeNoteSafeEngine.verifyPracticeNote(
            note = "Saved at $syntheticPath — email parent@example.com",
            paidModelRequested = true
        )
        assertEquals(2, leak.redactedPiiCount)
        assertEquals(1, leak.pathHits)
        assertTrue(leak.paidBlocked)
        assertTrue(leak.parityToken.contains("-PaidBlocked-"))
    }

    @Test
    fun printableSolfegeLadderSeals8StripsWithRfc6962MerkleRoot() {
        val sheet = PrintableSolfegeLadderEngine.buildLadderSheet()
        assertEquals("SolfegeLadderSVG-A4-8strips-InkSave-RFC6962OK", sheet.parityToken)
        assertEquals(64, sheet.merkleRootHex.length)
        assertTrue(sheet.svgContent.contains("viewBox=\"0 0 595 842\""))
    }

    @Test
    fun targetSizeSpacingGuardVerifiesWcag258() {
        val report = TargetSizeSpacingGuardEngine.evaluateTargets(48, 8, true)
        assertEquals("TargetSize-WCAG258-48dpMin-Gap8dp-NeutralUI", report.parityToken)
    }

    @Test
    fun acousticWavelengthAndPhase17ParityVectorMatchExactly() {
        val calc = AcousticWavelengthMathEngine.computeWavelength(440.0, "A", 343.0)
        assertEquals("WaveLenMath-A440Hz-0p78m-343ms-NoMic", calc.parityToken)
        assertEquals(0.78, calc.wavelengthMeters, 0.01)

        val parity = AcousticWavelengthMathEngine.computePhase17ParityVector()
        println("KOTLIN_PHASE17_PARITY=$parity")
        assertEquals(AcousticWavelengthMathEngine.EXPECTED_PHASE17_PARITY, parity)
    }
}
