package au.curatedtech.musictheorymaster.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class Phase21GlobalStudioEnginesTest {

    @Test
    fun asymmetricMeterGroupingBuildsFiveEightAndSevenEight() {
        val pat = AsymmetricMeterGroupingEngine.buildAsymmetricMeters()
        assertEquals("AsymMeter-5_8_3p2-7_8_2p2p3-NoMic", pat.parityToken)
        assertEquals(5, pat.fiveEightMidi.size)
        assertEquals(7, pat.sevenEightMidi.size)
    }

    @Test
    fun audioMasterSpecPrecheckVerifies48kHz24BitZeroClip() {
        val report = AudioMasterSpecPrecheckEngine.evaluateMasterSpec(48, 24, 0, true)
        assertEquals("AudioSpec-48kHz-24bit-0Clip-KidsOK", report.parityToken)
        assertTrue(report.kidsCompliant)
    }

    @Test
    fun diatonicSeventhQualityLabListsAllSevenChords() {
        val report = DiatonicSeventhQualityLabEngine.buildCMajorSeventhsLab()
        assertEquals("Dia7Lab-CMaj-7chords-Maj7Min7Dom7HalfDim-Offline", report.parityToken)
        assertEquals(7, report.chords.size)
    }

    @Test
    fun blogGlossaryListVerifierConfirmsSemanticDlDtDd() {
        val report = BlogGlossaryListVerifierEngine.buildAndAuditGlossary()
        assertEquals("BlogGloss-WCAG22AA-DL_DT_DD-APA7Note1-AdsOK", report.parityToken)
        assertTrue(report.hasSemanticDl)
    }

    @Test
    fun attentionPaceVerifierRedactsPiiAndBlocksPaidModels() {
        val ok = FreeTierAttentionPaceEngine.verifyLessonPace()
        assertEquals("MTM_PACE_V1-FreeOnly-5to15m-Rest2m-0PII", ok.parityToken)

        val leak = FreeTierAttentionPaceEngine.verifyLessonPace(
            summary = "Send schedule to parent@example.com",
            focusMinutes = 10,
            restMinutes = 2,
            paidModelRequested = true
        )
        assertEquals(1, leak.redactedPiiCount)
        assertTrue(leak.paidBlocked)
        assertTrue(leak.parityToken.contains("-PaidBlocked-"))
    }

    @Test
    fun printableIntervalDeckSeals8CardsWithRfc6962MerkleRoot() {
        val sheet = PrintableIntervalReferenceDeckEngine.buildIntervalDeckSheet()
        assertEquals("IntDeckSVG-A4-8cards-InkSave-RFC6962OK", sheet.parityToken)
        assertEquals(64, sheet.merkleRootHex.length)
        assertTrue(sheet.svgContent.contains("viewBox=\"0 0 595 842\""))
    }

    @Test
    fun focusClearanceGuardVerifiesWcag2411() {
        val report = FocusClearanceGuardEngine.evaluateFocusClearance(16, 0, true)
        assertEquals("FocusClear-WCAG2411-16dpPad-0Obscured-NeutralUI", report.parityToken)
    }

    @Test
    fun acousticBeatIntervalBpmAndPhase21ParityVectorMatchExactly() {
        val calc = AcousticBeatIntervalBpmEngine.computeReferencePair(500, 1000)
        assertEquals("BpmMath-500ms_120BPM-1000ms_60BPM-NoMic", calc.parityToken)
        assertEquals(120, calc.bpm)

        val parity = AcousticBeatIntervalBpmEngine.computePhase21ParityVector()
        println("KOTLIN_PHASE21_PARITY=$parity")
        assertEquals(AcousticBeatIntervalBpmEngine.EXPECTED_PHASE21_PARITY, parity)
    }
}
