package au.curatedtech.musictheorymaster.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class Phase35GlobalStudioEnginesTest {
    @Test
    fun compoundDot_computesTwelveAndEightPulses() {
        val r = CompoundDotEngine.evaluateDefault()
        assertEquals(12, r.twelveEightPulses)
        assertEquals(8, r.fourFourPulses)
        assertEquals("CompDot-12_8x12-4_4x8-NoMic", r.parityToken)
    }

    @Test
    fun lowCutRumbleGuard_enforcesKidsSafeHpf() {
        val r = LowCutRumbleGuardEngine.evaluateDefault()
        assertTrue(r.kidsSafe)
        assertEquals(80, r.hpfCutoffHz)
        assertEquals("RumbGrd-HPF80Hz-m36dB-m14LUFS-KidsOK", r.parityToken)
    }

    @Test
    fun dropThreeVoicing_computesCmaj7OpenSpan() {
        val r = DropThreeVoicingEngine.evaluateDefault()
        assertEquals(listOf(52, 60, 67, 71), r.dropThreeMidi)
        assertEquals(19, r.spanSemitones)
        assertEquals("Drop3Lab-Cmaj7_E3C4G4B4-19st-Offline", r.parityToken)
    }

    @Test
    fun blogSampVerifier_checksSampAndSingleApa7Note() {
        val r = BlogSampVerifierEngine.evaluateDefault()
        assertTrue(r.hasSampTag && r.singleApa7Note && r.adsSafe)
        assertEquals("BlogSamp-WCAG131-SampTag-APA7Note1-AdsOK", r.parityToken)
    }

    @Test
    fun freeTierSeventhDrill_detectsAndCountsPii() {
        val leak = FreeTierSeventhDrillEngine.verifyPacket("Send sevenths to pupil@example.com")
        assertEquals(1, leak.redactedPiiCount)
        assertEquals("MTM_SEVENTH_V1-FreeOnly-MajMinDomHd-0PII", leak.parityToken)
    }

    @Test
    fun printableIntervalDeck_computesRfc6962LeafDigest() {
        val r = PrintableIntervalDeckEngine.evaluateDefault()
        assertEquals(8, r.cardCount)
        assertEquals(64, r.leafHashHex.length)
        assertEquals("IntRefSVG-A4-8cards-InkSave-RFC6962OK", r.parityToken)
    }

    @Test
    fun dragFreeVerify_enforcesZeroDragOnly() {
        val r = DragFreeVerifyEngine.evaluateDefault()
        assertEquals(0, r.dragOnlyControls)
        assertEquals(100, r.tapAlternativePercent)
        assertEquals("DragAlt-WCAG257-0DragOnly-Tap100-NeutralUI", r.parityToken)
    }

    @Test
    fun minorSixthBeatRate_andPhase35ParityVector_matchCanonical() {
        val r = MinorSixthBeatRateEngine.evaluateDefault()
        assertEquals(-14, r.centsDeviation)
        assertEquals("Min6Beat-Ab4_415p30-Just418p60-16p48Hz-m14c-NoMic", r.parityToken)
        val vector = MinorSixthBeatRateEngine.computePhase35ParityVector()
        println("KOTLIN_PHASE35_PARITY=$vector")
        assertEquals(MinorSixthBeatRateEngine.EXPECTED_PHASE35_PARITY, vector)
    }
}
