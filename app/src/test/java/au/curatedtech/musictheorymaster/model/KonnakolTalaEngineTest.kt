package au.curatedtech.musictheorymaster.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class KonnakolTalaEngineTest {

    @Test
    fun defaultTihaiParametersLandExactlyOnSamAndAudioIsBounded() {
        CarnaticTalaPreset.entries.forEach { tala ->
            val sol = KonnakolTalaEngine.solveTihai(
                tala = tala,
                jati = KonnakolJati.Chatusra4,
                phrasePulses = tala.defaultPhrasePulses,
                gapPulses = tala.defaultGapPulses,
            )
            assertTrue("Default tihai should land on Sam for ${tala.name}", sol.landsOnSam)
            assertEquals(1, sol.landingPulse1Based)

            val cycleAudio = KonnakolTalaEngine.toCycleExpressiveDemo(tala, KonnakolJati.Chatusra4, tala.defaultBpm)
            assertTrue(cycleAudio.size in 8..KonnakolTalaEngine.MAX_EVENTS)
            assertTrue(cycleAudio.flatMap { it.midiNotes }.all { it in KonnakolTalaEngine.MIN_MIDI..KonnakolTalaEngine.MAX_MIDI })
        }
    }

    @Test
    fun tihaiMismatchShiftsLandingPulseAndMidiExportsValidly() {
        val shifted = KonnakolTalaEngine.solveTihai(
            tala = CarnaticTalaPreset.AdiTala8,
            jati = KonnakolJati.Chatusra4,
            phrasePulses = 5,
            gapPulses = 1,
        )
        assertFalse(shifted.landsOnSam)
        assertEquals(17, shifted.landingPulse1Based)

        val midi = KonnakolTalaEngine.exportMidi(CarnaticTalaPreset.MisraChapu7, KonnakolJati.Tisra3, 108)
        assertTrue(midi.size >= 14 && midi[0] == 'M'.code.toByte())
        assertFalse(KonnakolTalaEngine.quizQuestions.size < 6)
    }
}
