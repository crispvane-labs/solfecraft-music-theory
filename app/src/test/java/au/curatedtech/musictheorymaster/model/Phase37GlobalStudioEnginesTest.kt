package au.curatedtech.musictheorymaster.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class Phase37GlobalStudioEnginesTest {
    @Test
    fun oddSubdivPulse_computesFiveFourAndSevenFour() {
        val r = OddSubdivPulseEngine.evaluateDefault()
        assertEquals(5, r.fiveFourBeats)
        assertEquals(7, r.sevenFourBeats)
        assertEquals("OddSub-5_4_3p2-7_4_4p3-NoMic", r.parityToken)
    }

    @Test
    fun roomReverbGuard_enforcesKidsSafeDryRoom() {
        val r = RoomReverbGuardEngine.evaluateDefault()
        assertTrue(r.kidsSafe)
        assertEquals(12, r.minDrrDb)
        assertEquals("RevGrd-RT60_0p40s-DRR12dB-m14LUFS-KidsOK", r.parityToken)
    }

    @Test
    fun rootlessTypeBVoicing_computesCmaj9TypeB() {
        val r = RootlessTypeBVoicingEngine.evaluateDefault()
        assertEquals(listOf(59, 62, 64, 67), r.voicingMidi)
        assertEquals(8, r.spanSemitones)
        assertEquals("RootlessB-Cmaj9_B3D4E4G4-8st-Offline", r.parityToken)
    }

    @Test
    fun blogMarkVerifier_checksMarkAndSingleApa7Note() {
        val r = BlogMarkVerifierEngine.evaluateDefault()
        assertTrue(r.hasMarkTag && r.singleApa7Note && r.adsSafe)
        assertEquals("BlogMark-WCAG143-MarkTag-APA7Note1-AdsOK", r.parityToken)
    }

    @Test
    fun freeTierRhythmGridDrill_detectsAndCountsPii() {
        val leak = FreeTierRhythmGridDrillEngine.verifyPacket("Send rhythm grid to pupil@example.com")
        assertEquals(1, leak.redactedPiiCount)
        assertEquals("MTM_RHYGRID_V1-FreeOnly-W_H_Q_E-0PII", leak.parityToken)
    }

    @Test
    fun printableDynamicsDeck_computesRfc6962LeafDigest() {
        val r = PrintableDynamicsDeckEngine.evaluateDefault()
        assertEquals(8, r.cardCount)
        assertEquals(64, r.leafHashHex.length)
        assertEquals("DynRefSVG-A4-8cards-InkSave-RFC6962OK", r.parityToken)
    }

    @Test
    fun fixedHelpAnchor_enforcesFourFixedTabsZeroNet() {
        val r = FixedHelpAnchorEngine.evaluateDefault()
        assertEquals(4, r.fixedTabCount)
        assertEquals(0, r.networkLinks)
        assertEquals("HelpLoc-WCAG326-4TabsFixed-0Net-NeutralUI", r.parityToken)
    }

    @Test
    fun majorSeventhBeatRate_andPhase37ParityVector_matchCanonical() {
        val r = MajorSeventhBeatRateEngine.evaluateDefault()
        assertEquals(12, r.centsDeviation)
        assertEquals("Maj7Beat-B4_493p88-Just490p55-26p68Hz-p12c-NoMic", r.parityToken)
        val vector = MajorSeventhBeatRateEngine.computePhase37ParityVector()
        println("KOTLIN_PHASE37_PARITY=$vector")
        assertEquals(MajorSeventhBeatRateEngine.EXPECTED_PHASE37_PARITY, vector)
    }
}
