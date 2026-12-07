package au.curatedtech.musictheorymaster.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class Phase23GlobalStudioEnginesTest {
    @Test
    fun feature177_swingRatioShuffle() {
        assertEquals(50, SwingRatioShuffleEngine.straight.firstEighthPercent)
        assertEquals(67, SwingRatioShuffleEngine.tripletSwing.firstEighthPercent)
        assertEquals("SwingLab-Straight50pct-Triplet67pct-NoMic", SwingRatioShuffleEngine.canonicalSummaryToken())
    }

    @Test
    fun feature178_audioMonoCompatPrecheck() {
        assertTrue(AudioMonoCompatPrecheckEngine.evaluateMonoCompat().kidsSafe)
        assertEquals("MonoCompat-Corr0p85-0PhaseInv-KidsOK", AudioMonoCompatPrecheckEngine.canonicalSummaryToken())
    }

    @Test
    fun feature179_relativeParallelKeyLab() {
        assertEquals("A Minor", RelativeParallelKeyLabEngine.cMajorPair.relativeMinor)
        assertEquals(3, RelativeParallelKeyLabEngine.cMajorPair.parallelFlats)
        assertEquals("KeyPairLab-CMaj-RelAMin0Acc-ParCMin3b-Offline", RelativeParallelKeyLabEngine.canonicalSummaryToken())
    }

    @Test
    fun feature180_blogSkipLinkVerifier() {
        assertTrue(BlogSkipLinkVerifierEngine.auditHtml().adsCompliant)
        assertEquals("BlogSkip-WCAG22AA-SkipToMain-APA7Note1-AdsOK", BlogSkipLinkVerifierEngine.canonicalSummaryToken())
    }

    @Test
    fun feature181_freeTierSightReadRamp() {
        val r = FreeTierSightReadRampEngine.verifyRamp()
        assertEquals(3, r.tiers.size)
        assertEquals(0, r.piiHits)
        assertEquals("MTM_SIGHT_V1-FreeOnly-3TierRamp-0PII", FreeTierSightReadRampEngine.canonicalSummaryToken())
    }

    @Test
    fun feature182_printableKeySigDeck() {
        val deck = PrintableKeySigDeckEngine.buildA4Deck()
        assertEquals(8, deck.cardCount)
        assertEquals(64, deck.rfc6962LeafHex.length)
        assertEquals("KeySigDeckSVG-A4-8cards-InkSave-RFC6962OK", PrintableKeySigDeckEngine.canonicalSummaryToken())
    }

    @Test
    fun feature183_inputLabelErrorGuard() {
        assertTrue(InputLabelErrorGuardEngine.auditFormField().neutralUiCompliant)
        assertEquals("InputGuard-WCAG331-LabelErr-0ColorOnly-NeutralUI", InputLabelErrorGuardEngine.canonicalSummaryToken())
    }

    @Test
    fun feature184_intervalRatioAndParityVector() {
        assertEquals(660.0, AcousticIntervalRatioEngine.applyRatio(440.0, 3, 2), 0.01)
        assertEquals(550.0, AcousticIntervalRatioEngine.applyRatio(440.0, 5, 4), 0.01)
        val actual = AcousticIntervalRatioEngine.computePhase23ParityVector()
        println("KOTLIN_PHASE23_PARITY=$actual")
        assertEquals(AcousticIntervalRatioEngine.EXPECTED_PHASE23_PARITY, actual)
    }
}
