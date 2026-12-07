package au.curatedtech.musictheorymaster.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class Phase28GlobalStudioEnginesTest {
    @Test
    fun feature217_tripletFeel() {
        assertEquals(50, TripletFeelEngine.straight.firstPct)
        assertEquals(33, TripletFeelEngine.triplet.firstPct)
        assertEquals(67, TripletFeelEngine.shuffle.firstPct)
        assertEquals("TripFeel-Straight50-Trip33-Shuf67-NoMic", TripletFeelEngine.canonicalSummaryToken())
    }

    @Test
    fun feature218_dialogLufsGuard() {
        assertTrue(DialogLufsGuardEngine.evaluateMix().kidsSafe)
        assertEquals("DlgLufs-m14LUFS-m1dBTP-Clr18dB-KidsOK", DialogLufsGuardEngine.canonicalSummaryToken())
    }

    @Test
    fun feature219_sixthChordLab() {
        assertEquals(listOf("C", "E", "G", "A"), SixthChordLabEngine.reference.c6Notes)
        assertEquals(listOf("C", "Eb", "G", "A"), SixthChordLabEngine.reference.cm6Notes)
        assertEquals("SixthLab-C6_0479-Cm6_0379-Offline", SixthChordLabEngine.canonicalSummaryToken())
    }

    @Test
    fun feature220_blogLandmarkVerifier() {
        assertTrue(BlogLandmarkVerifierEngine.auditHtml().adsCompliant)
        assertEquals("BlogLand-WCAG131-MainArtNav-APA7Note1-AdsOK", BlogLandmarkVerifierEngine.canonicalSummaryToken())
    }

    @Test
    fun feature221_freeTierCadenceDrill() {
        val r = FreeTierCadenceDrillEngine.verifyDrill()
        assertEquals(4, r.cadences.size)
        assertEquals(0, r.piiHits)
        assertEquals("MTM_CADENCE_V1-FreeOnly-PAC_IAC_HC_DC-0PII", FreeTierCadenceDrillEngine.canonicalSummaryToken())
    }

    @Test
    fun feature222_printableInvDeck() {
        val deck = PrintableInvDeckEngine.buildA4Deck()
        assertEquals(8, deck.cardCount)
        assertEquals(64, deck.rfc6962LeafHex.length)
        assertEquals("InvDeckSVG-A4-8cards-InkSave-RFC6962OK", PrintableInvDeckEngine.canonicalSummaryToken())
    }

    @Test
    fun feature223_timingPauseGuard() {
        assertTrue(TimingPauseGuardEngine.auditTiming().neutralUiCompliant)
        assertEquals("TimeGuard-WCAG221-Pause10x-0AutoExp-NeutralUI", TimingPauseGuardEngine.canonicalSummaryToken())
    }

    @Test
    fun feature224_semitoneFreqTableAndParityVector() {
        assertEquals(261.63, SemitoneFreqTableEngine.freqHz(60), 0.01)
        assertEquals(329.63, SemitoneFreqTableEngine.freqHz(64), 0.01)
        assertEquals(392.00, SemitoneFreqTableEngine.freqHz(67), 0.01)
        assertEquals(440.00, SemitoneFreqTableEngine.freqHz(69), 0.01)
        val actual = SemitoneFreqTableEngine.computePhase28ParityVector()
        println("KOTLIN_PHASE28_PARITY=$actual")
        assertEquals(SemitoneFreqTableEngine.EXPECTED_PHASE28_PARITY, actual)
    }
}
