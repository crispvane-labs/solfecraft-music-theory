package au.curatedtech.musictheorymaster.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class Phase36GlobalStudioEnginesTest {
    @Test
    fun allaBrevePulse_computesTwoTwoAndThreeTwoQuarters() {
        val r = AllaBrevePulseEngine.evaluateDefault()
        assertEquals(4, r.twoTwoQuarters)
        assertEquals(6, r.threeTwoQuarters)
        assertEquals("AllaBrv-2_2x4-3_2x6-NoMic", r.parityToken)
    }

    @Test
    fun plosivePopGuard_enforcesKidsSafeCeiling() {
        val r = PlosivePopGuardEngine.evaluateDefault()
        assertTrue(r.kidsSafe)
        assertEquals(120, r.plosiveBandHz)
        assertEquals("PopGrd-120Hz-m24dB-m14LUFS-KidsOK", r.parityToken)
    }

    @Test
    fun rootlessBillVoicing_computesCmaj9TypeA() {
        val r = RootlessBillVoicingEngine.evaluateDefault()
        assertEquals(listOf(64, 67, 71, 74), r.voicingMidi)
        assertEquals(10, r.spanSemitones)
        assertEquals("RootlessA-Cmaj9_E4G4B4D5-10st-Offline", r.parityToken)
    }

    @Test
    fun blogVarVerifier_checksVarAndSingleApa7Note() {
        val r = BlogVarVerifierEngine.evaluateDefault()
        assertTrue(r.hasVarTag && r.singleApa7Note && r.adsSafe)
        assertEquals("BlogVar-WCAG131-VarTag-APA7Note1-AdsOK", r.parityToken)
    }

    @Test
    fun freeTierCadenceTypeDrill_detectsAndCountsPii() {
        val leak = FreeTierCadenceTypeDrillEngine.verifyPacket("Send cadences to pupil@example.com")
        assertEquals(1, leak.redactedPiiCount)
        assertEquals("MTM_CADTYPE_V1-FreeOnly-AuthPlagHalfDec-0PII", leak.parityToken)
    }

    @Test
    fun printableTempoDeck_computesRfc6962LeafDigest() {
        val r = PrintableTempoDeckEngine.evaluateDefault()
        assertEquals(8, r.cardCount)
        assertEquals(64, r.leafHashHex.length)
        assertEquals("TempoRefSVG-A4-8cards-InkSave-RFC6962OK", r.parityToken)
    }

    @Test
    fun targetSpaceGuard_enforces48dpAnd8dpGap() {
        val r = TargetSpaceGuardEngine.evaluateDefault()
        assertEquals(48, r.minTargetDp)
        assertEquals(8, r.minGapDp)
        assertEquals("TgtSpc-WCAG258-48dpMin-8dpGap-NeutralUI", r.parityToken)
    }

    @Test
    fun majorSecondBeatRate_andPhase36ParityVector_matchCanonical() {
        val r = MajorSecondBeatRateEngine.evaluateDefault()
        assertEquals(-4, r.centsDeviation)
        assertEquals("Maj2Beat-D4_293p66-Just294p33-5p31Hz-m4c-NoMic", r.parityToken)
        val vector = MajorSecondBeatRateEngine.computePhase36ParityVector()
        println("KOTLIN_PHASE36_PARITY=$vector")
        assertEquals(MajorSecondBeatRateEngine.EXPECTED_PHASE36_PARITY, vector)
    }
}
