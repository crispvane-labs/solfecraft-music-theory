package au.curatedtech.musictheorymaster.model

import au.curatedtech.musictheorymaster.audio.PianoSynthesizer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RhythmicDictationEngineTest {

    @Test
    fun evaluatesExactAndMisalignedRhythmsAccuratelyAndBoundsAudio() {
        RhythmicDictationEngine.items.forEach { item ->
            assertEquals(item.totalSteps, item.targetTiles.sumOf { it.steps })
            val exact = RhythmicDictationEngine.evaluate(item, item.targetTiles)
            assertTrue(exact.exactMatch)
            assertEquals(100, exact.scorePercent)

            val onsets = RhythmicDictationEngine.tilesToOnsetSteps(item.targetTiles, item.totalSteps)
            val pcm = PianoSynthesizer.synthesizeRhythmDictation(
                onsetSteps = onsets,
                totalSteps = item.totalSteps,
                stepDurationMs = item.eighthStepMs,
                includeMetronomePulse = true,
                pulseIntervalSteps = item.pulseIntervalSteps,
            )
            assertTrue(pcm.isNotEmpty())
        }

        val first = RhythmicDictationEngine.items.first()
        val wrong = RhythmicDictationEngine.evaluate(first, listOf(RhythmTile.QuarterRest, RhythmTile.Half, RhythmTile.Quarter))
        assertFalse(wrong.exactMatch)
        assertTrue(wrong.scorePercent < 100)
    }
}
