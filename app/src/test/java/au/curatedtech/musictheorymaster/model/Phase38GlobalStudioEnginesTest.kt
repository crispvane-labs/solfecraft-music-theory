package au.curatedtech.musictheorymaster.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class Phase38GlobalStudioEnginesTest {
    @Test
    fun additiveMeter_computesNineEightAndElevenEight() {
        val r = AdditiveMeterEngine.evaluateDefault()
        assertEquals(9, r.nineEightSum)
        assertEquals(11, r.elevenEightSum)
        assertEquals("AddMet-9_8_2223-11_8_3332-NoMic", r.parityToken)
    }

    @Test
    fun audioDuckingGuard_enforcesKidsSafeDucking() {
        val r = AudioDuckingGuardEngine.evaluateDefault()
        assertTrue(r.kidsSafe)
        assertEquals(-12, r.duckDb)
        assertEquals(30, r.attackMs)
        assertEquals(250, r.releaseMs)
        assertEquals("DuckGrd-m12dB-Atk30ms-Rel250ms-KidsOK", r.parityToken)
    }

    @Test
    fun shellVoicingLab_computesCmaj7AndC7Shells() {
        val r = ShellVoicingLabEngine.evaluateDefault()
        assertEquals(listOf(48, 52, 59), r.cmaj7Midi)
        assertEquals(listOf(48, 52, 58), r.c7Midi)
        assertEquals("ShellLab-Cmaj7_C3E3B3-C7_C3E3Bb3-Offline", r.parityToken)
    }

    @Test
    fun blogBlockquoteVerifier_checksQuoteCiteAndApa7() {
        val r = BlogBlockquoteVerifierEngine.evaluateDefault()
        assertTrue(r.hasBlockquoteCite && r.singleApa7Note && r.adsSafe)
        assertEquals("BlogQuote-WCAG131-QuoteCite-APA7Note1-AdsOK", r.parityToken)
    }

    @Test
    fun freeTierScaleDegreeDrill_detectsAndCountsPii() {
        val leak = FreeTierScaleDegreeDrillEngine.verifyPacket("Send scale-degree drill to learner@example.com")
        assertEquals(1, leak.redactedPiiCount)
        assertEquals("MTM_SCALDEG_V1-FreeOnly-1_3_5_7-0PII", leak.parityToken)
    }

    @Test
    fun printableTempoTermsDeck_computesRfc6962LeafDigest() {
        val r = PrintableTempoTermsDeckEngine.evaluateDefault()
        assertEquals(8, r.cardCount)
        assertEquals(64, r.leafHashHex.length)
        assertEquals("ExprRefSVG-A4-8cards-InkSave-RFC6962OK", r.parityToken)
    }

    @Test
    fun redundantEntryGuard_enforcesZeroRetypeZeroCloud() {
        val r = RedundantEntryGuardEngine.evaluateDefault()
        assertEquals(0, r.retypeCount)
        assertFalse(r.cloudSyncEnabled)
        assertEquals("RedEnt-WCAG337-0Retype-0Cloud-NeutralUI", r.parityToken)
    }

    @Test
    fun minorSeventhBeatRate_andPhase38ParityVector_matchCanonical() {
        val r = MinorSeventhBeatRateEngine.evaluateDefault()
        assertEquals(-18, r.centsDeviation)
        assertEquals("Min7Beat-Bb4_466p16-Just470p93-23p81Hz-m18c-NoMic", r.parityToken)
        val vector = MinorSeventhBeatRateEngine.computePhase38ParityVector()
        println("KOTLIN_PHASE38_PARITY=$vector")
        assertEquals(MinorSeventhBeatRateEngine.EXPECTED_PHASE38_PARITY, vector)
    }
}
