package au.curatedtech.musictheorymaster.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class Phase22GlobalStudioEnginesTest {
    @Test
    fun feature169_backbeatSubdivisionAccents() {
        assertEquals(listOf(2, 4), BackbeatSubdivisionEngine.evaluateBackbeat("4/4").accentedBeats)
        assertEquals(listOf(1, 4), BackbeatSubdivisionEngine.evaluateBackbeat("6/8").accentedBeats)
        assertEquals("BackbeatLab-4_4_B2B4-6_8_B1B4-NoMic", BackbeatSubdivisionEngine.canonicalSummaryToken())
    }

    @Test
    fun feature170_videoMasterSpecPrecheck() {
        assertTrue(VideoMasterSpecPrecheckEngine.evaluateSpec().kidsSafe)
        assertEquals("VideoSpec-1080p-30fps-8Mbps-KidsOK", VideoMasterSpecPrecheckEngine.canonicalSummaryToken())
    }

    @Test
    fun feature171_triadInversionFiguredBass() {
        assertEquals(3, TriadInversionFiguredBassEngine.cMajorInversions.size)
        assertEquals("6/4", TriadInversionFiguredBassEngine.cMajorInversions[2].figuredBass)
        assertEquals("InvLab-CMaj-Root53-First6-Sec64-Offline", TriadInversionFiguredBassEngine.canonicalSummaryToken())
    }

    @Test
    fun feature172_blogCodeBlockVerifier() {
        assertTrue(BlogCodeBlockVerifierEngine.auditSnippet().adsCompliant)
        assertEquals("BlogCode-WCAG22AA-PreCode-ScrollX-APA7Note1-AdsOK", BlogCodeBlockVerifierEngine.canonicalSummaryToken())
    }

    @Test
    fun feature173_freeTierWarmupRoutine() {
        val check = FreeTierWarmupRoutineEngine.verifyRoutine()
        assertEquals(0, check.piiHits)
        assertTrue(check.freeTierOnly)
        assertEquals("MTM_WARMUP_V1-FreeOnly-3m10m2m-0PII", FreeTierWarmupRoutineEngine.canonicalSummaryToken())
    }

    @Test
    fun feature174_printableScaleModeDeck() {
        val deck = PrintableScaleModeDeckEngine.buildA4Deck()
        assertEquals(8, deck.cardCount)
        assertEquals(64, deck.rfc6962LeafHex.length)
        assertEquals("ModeDeckSVG-A4-8cards-InkSave-RFC6962OK", PrintableScaleModeDeckEngine.canonicalSummaryToken())
    }

    @Test
    fun feature175_statusLiveRegionGuard() {
        assertTrue(StatusLiveRegionGuardEngine.auditLiveRegion().neutralUiCompliant)
        assertEquals("LiveReg-WCAG413-Polite-0FocusSteal-NeutralUI", StatusLiveRegionGuardEngine.canonicalSummaryToken())
    }

    @Test
    fun feature176_octaveDoublingAndParityVector() {
        assertEquals(220.0, AcousticOctaveDoublingEngine.shiftOctaves(440.0, -1), 0.01)
        assertEquals(523.25, AcousticOctaveDoublingEngine.shiftOctaves(261.625565, 1), 0.01)
        val actual = AcousticOctaveDoublingEngine.computePhase22ParityVector()
        println("KOTLIN_PHASE22_PARITY=$actual")
        assertEquals(AcousticOctaveDoublingEngine.EXPECTED_PHASE22_PARITY, actual)
    }
}
