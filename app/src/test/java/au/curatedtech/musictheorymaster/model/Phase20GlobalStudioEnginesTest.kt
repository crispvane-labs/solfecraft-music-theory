package au.curatedtech.musictheorymaster.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class Phase20GlobalStudioEnginesTest {

    @Test
    fun anacrusisPickupAccountsForFullFourFourMeasure() {
        val pat = AnacrusisPickupTrainerEngine.buildFourFourPickupLab()
        assertEquals("Anacrusis-4_4-Pickup1b-Final3b-NoMic", pat.parityToken)
        assertEquals(4, pat.pickupBeats + pat.finalMeasureBeats)
    }

    @Test
    fun playlistSequenceHygieneVerifiesEducationAndTagCap() {
        val report = PlaylistSequenceHygieneEngine.evaluatePlaylist("Education", 8, 3, true)
        assertEquals("PlaylistGuard-EduCat-Seq8-Max3Tags-KidsOK", report.parityToken)
        assertTrue(report.kidsCompliant)
    }

    @Test
    fun harmonicSequenceLabListsEightDescendingFifthsChords() {
        val report = HarmonicSequenceLabEngine.buildCMajorDescendingFifths()
        assertEquals("SeqLab-CMaj-Desc5ths-8chords-Offline", report.parityToken)
        assertEquals(8, report.steps.size)
    }

    @Test
    fun blogBlockquoteVerifierConfirmsSemanticMarkup() {
        val report = BlogBlockquoteCitationVerifierEngine.buildAndAuditBlockquote()
        assertEquals("BlogQuote-WCAG22AA-BlockCite-APA7Note1-AdsOK", report.parityToken)
        assertTrue(report.hasBlockquoteAndCite)
    }

    @Test
    fun handoutAttributionVerifierRedactsPiiAndBlocksPaidModels() {
        val ok = FreeTierHandoutAttributionEngine.verifyHandout()
        assertEquals("MTM_HANDOUT_V1-FreeOnly-PD1931OK-0PII", ok.parityToken)

        val leak = FreeTierHandoutAttributionEngine.verifyHandout(
            text = "Send handout to student@example.com",
            sourceYear = 1761,
            paidModelRequested = true
        )
        assertEquals(1, leak.redactedPiiCount)
        assertTrue(leak.paidBlocked)
        assertTrue(leak.parityToken.contains("-PaidBlocked-"))
    }

    @Test
    fun printableClefDeckSeals8CardsWithRfc6962MerkleRoot() {
        val sheet = PrintableClefLandmarkDeckEngine.buildClefDeckSheet()
        assertEquals("ClefDeckSVG-A4-8cards-InkSave-RFC6962OK", sheet.parityToken)
        assertEquals(64, sheet.merkleRootHex.length)
        assertTrue(sheet.svgContent.contains("viewBox=\"0 0 595 842\""))
    }

    @Test
    fun redundantEntryGuardVerifiesWcag337() {
        val report = RedundantEntrySessionGuardEngine.evaluateSessionPolicy(true, 0, true)
        assertEquals("NoReEntry-WCAG337-LocalOnly-0Cloud-NeutralUI", report.parityToken)
    }

    @Test
    fun acousticFrequencyToMidiAndPhase20ParityVectorMatchExactly() {
        val calc = AcousticFrequencyToMidiEngine.convertReferencePair(440.0, 261.63)
        assertEquals("FreqMidi-A440Hz-M69-C261p63-M60-NoMic", calc.parityToken)
        assertEquals(69, calc.midiNote)
        assertEquals("A4", calc.pitchName)

        val parity = AcousticFrequencyToMidiEngine.computePhase20ParityVector()
        println("KOTLIN_PHASE20_PARITY=$parity")
        assertEquals(AcousticFrequencyToMidiEngine.EXPECTED_PHASE20_PARITY, parity)
    }
}
