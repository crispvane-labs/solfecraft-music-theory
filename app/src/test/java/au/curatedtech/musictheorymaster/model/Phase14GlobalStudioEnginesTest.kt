package au.curatedtech.musictheorymaster.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class Phase14GlobalStudioEnginesTest {

    @Test
    fun metricModulationCalculatesExactRatioBpm() {
        val res = MetricModulationConverterEngine.computeModulation(120, 4, 3)
        assertEquals("MetricMod-120to160BPM-4to3-NoMic", res.parityToken)
        assertEquals(160, res.targetBpm)
    }

    @Test
    fun loudnessGuardVerifiesKidsSafeLufsAndFade() {
        val report = LoudnessTruePeakGuardEngine.evaluateMaster(14, -1.0, 50)
        assertEquals("LoudGuard-14LUFS-m1p0dBTP-Fade50ms-KidsOK", report.parityToken)
        assertTrue(report.kidsCompliant)
    }

    @Test
    fun modalInterchangeListsFourParallelBorrowedChords() {
        val report = ModalInterchangeExplorerEngine.exploreCMajorBorrowed()
        assertEquals("ModalSwap-CMaj-4borrow-iv_bVI_bVII-Offline", report.parityToken)
        assertEquals(4, report.borrowedChords.size)
    }

    @Test
    fun blogImageAltVerifierEnforcesSingleApa7NoteAndAltBounds() {
        val ok = BlogImageAltApa7VerifierEngine.auditFigure()
        assertEquals("BlogAlt-WCAG111-AltOK-CLS0-APA7Note1-AdsOK", ok.parityToken)
        assertTrue(ok.altValid)

        val dup = BlogImageAltApa7VerifierEngine.auditFigure(hasDuplicateReferenceLine = true)
        assertFalse(dup.singleApa7Note)
        assertTrue(dup.parityToken.contains("APA7DupRef"))
    }

    @Test
    fun freeTierMasteryVerifierRedactsPiiAndBlocksPaidModels() {
        val ok = FreeTierMasteryVerifierEngine.verifyMasteryPlan()
        assertEquals("MTM_MASTERY_V1-FreeOnly-85pct-4tier-PII0", ok.parityToken)

        val leak = FreeTierMasteryVerifierEngine.verifyMasteryPlan(
            notes = "Email learner@example.com",
            paidModelRequested = true
        )
        assertEquals(1, leak.redactedPiiCount)
        assertTrue(leak.paidBlocked)
        assertTrue(leak.parityToken.contains("-PaidBlocked-"))
    }

    @Test
    fun printableLedgerStripsSealsWithRfc6962MerkleRoot() {
        val sheet = PrintableLedgerLineStripsEngine.buildLedgerSheet()
        assertEquals("LedgerSVG-A4-8strips-InkSave-RFC6962OK", sheet.parityToken)
        assertEquals(64, sheet.merkleRootHex.length)
        assertTrue(sheet.svgContent.contains("viewBox=\"0 0 595 842\""))
    }

    @Test
    fun textScaleFocusGuardVerifies200PercentAnd2pxFocus() {
        val report = TextScaleFocusRingGuardEngine.evaluateProfile(200, 2, true)
        assertEquals("ScaleGuard-WCAG144-200pct-Focus2px-NeutralUI", report.parityToken)
    }

    @Test
    fun acousticPipeLengthAndPhase14ParityVectorMatchExactly() {
        val calc = AcousticPipeLengthMathEngine.computePipeLengths(440.0, "A")
        assertEquals("PipeMath-A440Hz-Open390mm-Stop195mm-NoMic", calc.parityToken)
        assertEquals(389.77, calc.openPipeMm, 0.2)
        assertEquals(194.88, calc.stoppedPipeMm, 0.2)

        val parity = AcousticPipeLengthMathEngine.computePhase14ParityVector()
        println("KOTLIN_PHASE14_PARITY=$parity")
        assertEquals(AcousticPipeLengthMathEngine.EXPECTED_PHASE14_PARITY, parity)
    }
}
