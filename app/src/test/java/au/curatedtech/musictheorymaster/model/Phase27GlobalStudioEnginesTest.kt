package au.curatedtech.musictheorymaster.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class Phase27GlobalStudioEnginesTest {
    @Test
    fun feature209_cutTimePulse() {
        assertEquals(4, CutTimePulseEngine.commonTime.beatsPerBar)
        assertEquals(2, CutTimePulseEngine.cutTime.beatsPerBar)
        assertEquals("CutTime-4_4_4q-2_2_2h-NoMic", CutTimePulseEngine.canonicalSummaryToken())
    }

    @Test
    fun feature210_loudnessRangePrecheck() {
        assertTrue(LoudnessRangePrecheckEngine.evaluateMaster().kidsSafe)
        assertEquals("LraSpec-m14LUFS-LRA6p5LU-KidsOK", LoudnessRangePrecheckEngine.canonicalSummaryToken())
    }

    @Test
    fun feature211_suspendedAdd9Lab() {
        assertEquals(listOf("C", "D", "G"), SuspendedAdd9LabEngine.reference.sus2)
        assertEquals(listOf("C", "F", "G"), SuspendedAdd9LabEngine.reference.sus4)
        assertEquals("SusAddLab-Csus2-Csus4-Cadd9-Offline", SuspendedAdd9LabEngine.canonicalSummaryToken())
    }

    @Test
    fun feature212_blogAbbrVerifier() {
        assertTrue(BlogAbbrVerifierEngine.auditHtml().adsCompliant)
        assertEquals("BlogAbbr-WCAG314-AbbrTitle-APA7Note1-AdsOK", BlogAbbrVerifierEngine.canonicalSummaryToken())
    }

    @Test
    fun feature213_freeTierProgDrill() {
        val r = FreeTierProgDrillEngine.verifyDrill()
        assertEquals(4, r.chords.size)
        assertEquals(0, r.piiHits)
        assertEquals("MTM_PROG_V1-FreeOnly-I_V_vi_IV-0PII", FreeTierProgDrillEngine.canonicalSummaryToken())
    }

    @Test
    fun feature214_printableFormDeck() {
        val deck = PrintableFormDeckEngine.buildA4Deck()
        assertEquals(8, deck.cardCount)
        assertEquals(64, deck.rfc6962LeafHex.length)
        assertEquals("FormDeckSVG-A4-8cards-InkSave-RFC6962OK", PrintableFormDeckEngine.canonicalSummaryToken())
    }

    @Test
    fun feature215_charShortcutGuard() {
        assertTrue(CharShortcutGuardEngine.auditShortcuts().neutralUiCompliant)
        assertEquals("KeyTrap-WCAG214-RemapOK-0BrowserTrap-NeutralUI", CharShortcutGuardEngine.canonicalSummaryToken())
    }

    @Test
    fun feature216_concertPitchCalibrationAndParityVector() {
        assertEquals(-101, AcousticConcertPitchEngine.centsOffsetFrom440(415.0))
        assertEquals(0, AcousticConcertPitchEngine.centsOffsetFrom440(440.0))
        assertEquals(8, AcousticConcertPitchEngine.centsOffsetFrom440(442.0))
        val actual = AcousticConcertPitchEngine.computePhase27ParityVector()
        println("KOTLIN_PHASE27_PARITY=$actual")
        assertEquals(AcousticConcertPitchEngine.EXPECTED_PHASE27_PARITY, actual)
    }
}
