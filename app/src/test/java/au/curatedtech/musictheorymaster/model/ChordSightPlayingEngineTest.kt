package au.curatedtech.musictheorymaster.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ChordSightPlayingEngineTest {

    @Test
    fun evaluatesTriadsOrderIndependentlyAndChecksBassInversionStrictly() {
        val cRoot = ChordSightPlayingEngine.promptsFor(ChordPlayDifficulty.RootTriads).first()
        val scrambled = ChordSightPlayingEngine.evaluateCapture(
            prompt = cRoot,
            capturedMidis = listOf(67, 60, 64),
            requireInversion = false,
        )
        assertTrue(scrambled.matched)

        // First inversion C/E requires E (pc 4) as lowest captured pitch
        val cFirstInv = ChordSightPlayingEngine.promptsFor(ChordPlayDifficulty.TriadInversions).first()
        val wrongBass = ChordSightPlayingEngine.evaluateCapture(
            prompt = cFirstInv,
            capturedMidis = listOf(60, 64, 67), // C in bass instead of E
            requireInversion = true,
        )
        assertFalse(wrongBass.matched)
        assertFalse(wrongBass.bassMatchesInversion)

        val rightBass = ChordSightPlayingEngine.evaluateCapture(
            prompt = cFirstInv,
            capturedMidis = listOf(64, 67, 72),
            requireInversion = true,
        )
        assertTrue(rightBass.matched)
        assertTrue(rightBass.bassMatchesInversion)
    }

    @Test
    fun capsPolyphonyToEightVoicesAndClampsMidiAndElapsedTime() {
        var captured = emptyList<Int>()
        (1..20).forEach { idx ->
            captured = ChordSightPlayingEngine.addCapturedMidi(captured, -10 + idx * 10)
        }
        assertEquals(ChordSightPlayingEngine.MAX_CAPTURED_VOICES, captured.size)
        assertTrue(captured.all { it in 21..108 })
        assertEquals(ChordSightPlayingEngine.MAX_ELAPSED_MS, ChordSightPlayingEngine.clampedElapsedMs(999_999L))
        assertEquals(0L, ChordSightPlayingEngine.clampedElapsedMs(-500L))
    }
}
