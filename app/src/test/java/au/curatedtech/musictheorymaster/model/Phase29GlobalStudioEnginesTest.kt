package au.curatedtech.musictheorymaster.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class Phase29GlobalStudioEnginesTest {
    @Test
    fun feature225_offbeatGroove() {
        assertEquals(listOf(1, 3, 5, 7), OffbeatGrooveEngine.reference.offBeatSlots)
        assertEquals(300, OffbeatGrooveEngine.reference.eighthStepMsAt100Bpm)
        assertEquals("OffBeat-4_4-Slots1357-300ms-NoMic", OffbeatGrooveEngine.canonicalSummaryToken())
    }

    @Test
    fun feature226_introOutroGuard() {
        assertTrue(IntroOutroGuardEngine.evaluateTrim().kidsSafe)
        assertEquals("IntroTrim-m14LUFS-Lead500ms-Tail1000ms-KidsOK", IntroOutroGuardEngine.canonicalSummaryToken())
    }

    @Test
    fun feature227_ninthChordLab() {
        assertEquals(listOf("C", "E", "G", "B", "D"), NinthChordLabEngine.reference.cmaj9)
        assertEquals(listOf("C", "Eb", "G", "Bb", "D"), NinthChordLabEngine.reference.cm9)
        assertEquals("NinthLab-Cmaj9-Cm9-C9-Offline", NinthChordLabEngine.canonicalSummaryToken())
    }

    @Test
    fun feature228_blogMeasureVerifier() {
        assertTrue(BlogMeasureVerifierEngine.auditLayout().adsCompliant)
        assertEquals("BlogMeas-WCAG247-75ch-APA7Note1-AdsOK", BlogMeasureVerifierEngine.canonicalSummaryToken())
    }

    @Test
    fun feature229_freeTierKeySigDrill() {
        val r = FreeTierKeySigDrillEngine.verifyDrill()
        assertEquals(4, r.keys.size)
        assertEquals(0, r.piiHits)
        assertEquals("MTM_KEYSIG_V1-FreeOnly-C0_G1s_D2s_F1b-0PII", FreeTierKeySigDrillEngine.canonicalSummaryToken())
    }

    @Test
    fun feature230_printableDegreeDeck() {
        val deck = PrintableDegreeDeckEngine.buildA4Deck()
        assertEquals(8, deck.cardCount)
        assertEquals(64, deck.rfc6962LeafHex.length)
        assertEquals("DegDeckSVG-A4-8cards-InkSave-RFC6962OK", PrintableDegreeDeckEngine.canonicalSummaryToken())
    }

    @Test
    fun feature231_tabOrderGuard() {
        assertTrue(TabOrderGuardEngine.auditTabOrder().neutralUiCompliant)
        assertEquals("TabOrder-WCAG243-Seq0-0PosTab-NeutralUI", TabOrderGuardEngine.canonicalSummaryToken())
    }

    @Test
    fun feature232_octaveRatioTableAndParityVector() {
        assertEquals(110.0, OctaveRatioTableEngine.freqHz(45), 0.01)
        assertEquals(220.0, OctaveRatioTableEngine.freqHz(57), 0.01)
        assertEquals(440.0, OctaveRatioTableEngine.freqHz(69), 0.01)
        assertEquals(880.0, OctaveRatioTableEngine.freqHz(81), 0.01)
        val actual = OctaveRatioTableEngine.computePhase29ParityVector()
        println("KOTLIN_PHASE29_PARITY=$actual")
        assertEquals(OctaveRatioTableEngine.EXPECTED_PHASE29_PARITY, actual)
    }
}
