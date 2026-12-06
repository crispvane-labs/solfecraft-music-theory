package au.curatedtech.musictheorymaster.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class Phase13GlobalStudioEnginesTest {

    @Test
    fun baroqueOrnamentRealizerMatchesPd1720Contract() {
        val report = BaroqueOrnamentRealizerEngine.buildReport(0, 67)
        assertEquals("OrnamentLab-PD1720-4orn-TrillUpper-NoMic", report.parityToken)
        assertEquals(4, report.catalog.size)
        assertEquals(listOf(69, 67, 69, 67, 69, 67), report.selected.realizedMidi)
    }

    @Test
    fun subtitleReadingSpeedGuardValidatesKidsCpsAndDuration() {
        val audit = SubtitleReadingSpeedGuardEngine.evaluateSubtitlePolicy(14, 2, 42, 1.5)
        assertEquals("SubSpeed-14CPS-2L42ch-Min1p5s-KidsOK", audit.parityToken)
        assertTrue(audit.kidsCompliant)
        assertTrue(audit.sampleVtt.startsWith("WEBVTT"))
    }

    @Test
    fun voiceLeadingHintExplainsTendencyTonesOffline() {
        val report = VoiceLeadingResolutionHintEngine.analyzeV7ToICadence()
        assertEquals("VoiceHint-V7toI-TiDo_FaMi-0Par58-Offline", report.parityToken)
        assertEquals(0, report.parallel58Count)
        assertEquals(3, report.hints.size)
    }

    @Test
    fun blogTocLinterBuildsAccessibleNavWithSingleApa7Note() {
        val report = BlogTocReadingTimeLinterEngine.buildAccessibleToc()
        assertEquals("BlogTOC-WCAG22AA-4sec-2min-APA7Note1-AdsOK", report.parityToken)
        assertTrue(report.htmlNavSnippet.contains("aria-label=\"Lesson contents\""))
        assertTrue(report.htmlNavSnippet.contains("<em>Note.</em>"))
    }

    @Test
    fun curriculumAlignmentRedactsPiiAndBlocksPaidModels() {
        val ok = FreeTierCurriculumAlignEngine.verifyOutline()
        assertEquals("MTM_CURR_ALIGN_V1-FreeOnly-Grade1to5-0Drift-PII0", ok.parityToken)

        val leak = FreeTierCurriculumAlignEngine.verifyOutline(
            topics = listOf("Treble Clef", "Twelve-Tone Serialism"),
            notes = "Contact teacher@example.com",
            paidModelRequested = true
        )
        assertEquals(1, leak.driftCount)
        assertEquals(1, leak.redactedPiiCount)
        assertTrue(leak.paidBlocked)
        assertTrue(leak.parityToken.contains("-PaidBlocked-"))
    }

    @Test
    fun printableBingoBoardSeals16CellsWithRfc6962MerkleRoot() {
        val board = PrintableKeySignatureBingoEngine.buildBingoBoard()
        assertEquals("BingoSVG-A4-4x4_16cells-InkSave-RFC6962OK", board.parityToken)
        assertEquals(64, board.merkleRootHex.length)
        assertTrue(board.svgContent.contains("viewBox=\"0 0 595 842\""))
    }

    @Test
    fun splitOrientationTouchGuardVerifiesWcag134And48dp() {
        val report = SplitOrientationTouchGuardEngine.evaluateLayoutPolicy(true, 48, true)
        assertEquals("SplitGuard-WCAG134-PortraitLand-48dp-NeutralUI", report.parityToken)
    }

    @Test
    fun acousticStringFretMathAndPhase13ParityVectorMatchExactly() {
        val calc = AcousticStringFretMathEngine.computeFretPosition(650.0, 12)
        assertEquals("FretMath-650mm-Fret12_325mm-PythP5-NoMic", calc.parityToken)
        assertEquals(325.0, calc.distanceFromNutMm, 0.01)

        val parity = AcousticStringFretMathEngine.computePhase13ParityVector()
        println("KOTLIN_PHASE13_PARITY=$parity")
        assertEquals(AcousticStringFretMathEngine.EXPECTED_PHASE13_PARITY, parity)
    }
}
