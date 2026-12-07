package au.curatedtech.musictheorymaster.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class Phase34GlobalStudioEnginesTest {
    @Test
    fun metricGrid_computesSixAndNineEighthPulses() {
        val r = MetricGridEngine.evaluateDefault()
        assertEquals(6, r.sixEightPulses)
        assertEquals(9, r.nineEightPulses)
        assertEquals("MetGrid-6_8x6-9_8x9-NoMic", r.parityToken)
    }

    @Test
    fun sibilanceGuard_enforcesKidsSafeCeiling() {
        val r = SibilanceGuardEngine.evaluateDefault()
        assertTrue(r.kidsSafe)
        assertEquals(-18, r.maxSibilanceDbfs)
        assertEquals("SibGrd-5to8kHz-m18dB-m14LUFS-KidsOK", r.parityToken)
    }

    @Test
    fun dropTwoVoicing_computesCmaj7OpenSpan() {
        val r = DropTwoVoicingEngine.evaluateDefault()
        assertEquals(listOf(55, 60, 64, 71), r.dropTwoMidi)
        assertEquals(16, r.spanSemitones)
        assertEquals("Drop2Lab-Cmaj7_G3C4E4B4-16st-Offline", r.parityToken)
    }

    @Test
    fun blogKbdVerifier_checksKbdAndSingleApa7Note() {
        val r = BlogKbdVerifierEngine.evaluateDefault()
        assertTrue(r.hasKbdTag && r.singleApa7Note && r.adsSafe)
        assertEquals("BlogKbd-WCAG131-KbdTag-APA7Note1-AdsOK", r.parityToken)
    }

    @Test
    fun freeTierTriadDrill_detectsAndCountsPii() {
        val leak = FreeTierTriadDrillEngine.verifyPacket("Send triads to student@example.com")
        assertEquals(1, leak.redactedPiiCount)
        assertEquals("MTM_TRIAD_V1-FreeOnly-MajMinDimAug-0PII", leak.parityToken)
    }

    @Test
    fun printableKeyCircleDeck_computesRfc6962LeafDigest() {
        val r = PrintableKeyCircleDeckEngine.evaluateDefault()
        assertEquals(8, r.cardCount)
        assertEquals(64, r.leafHashHex.length)
        assertEquals("KeyCircSVG-A4-8cards-InkSave-RFC6962OK", r.parityToken)
    }

    @Test
    fun focusNotObscured_enforcesZeroOverlap() {
        val r = FocusNotObscuredEngine.evaluateDefault()
        assertEquals(0, r.overlapPercent)
        assertEquals(100, r.visiblePercent)
        assertEquals("FocVis-WCAG2412-0Overlap-100Vis-NeutralUI", r.parityToken)
    }

    @Test
    fun majorSixthBeatRate_andPhase34ParityVector_matchCanonical() {
        val r = MajorSixthBeatRateEngine.evaluateDefault()
        assertEquals(16, r.centsDeviation)
        assertEquals("Maj6Beat-A4_440p00-Just436p04-11p87Hz-p16c-NoMic", r.parityToken)
        val vector = MajorSixthBeatRateEngine.computePhase34ParityVector()
        println("KOTLIN_PHASE34_PARITY=$vector")
        assertEquals(MajorSixthBeatRateEngine.EXPECTED_PHASE34_PARITY, vector)
    }
}
