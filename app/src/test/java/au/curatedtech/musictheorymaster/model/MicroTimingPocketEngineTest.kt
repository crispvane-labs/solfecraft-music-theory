package au.curatedtech.musictheorymaster.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MicroTimingPocketEngineTest {

    @Test
    fun extremeOffsetsAndSwingRatiosClampStrictlyWithinSafeBounds() {
        val clamped = MicroTimingPocketEngine.analyze(
            preset = PocketGroovePreset.DillaDrunkFeel,
            bpm = 999,
            customSnareOffsetMs = 500,
            customSwingPct = 99,
        )
        assertEquals(MicroTimingPocketEngine.MAX_BPM, clamped.bpm)
        assertEquals(MicroTimingPocketEngine.MAX_OFFSET_MS, clamped.snareOffsetMs)
        assertEquals(MicroTimingPocketEngine.MAX_SWING_PCT, clamped.swingPct)
        assertEquals(8, clamped.points.size)

        val lowClamped = MicroTimingPocketEngine.analyze(
            preset = PocketGroovePreset.QuantizedMachine,
            bpm = 10,
            customSnareOffsetMs = -999,
            customSwingPct = 10,
        )
        assertEquals(MicroTimingPocketEngine.MIN_BPM, lowClamped.bpm)
        assertEquals(MicroTimingPocketEngine.MIN_OFFSET_MS, lowClamped.snareOffsetMs)
        assertEquals(MicroTimingPocketEngine.MIN_SWING_PCT, lowClamped.swingPct)
    }

    @Test
    fun dillaExpressiveDemoAndMidiExportAreValid() {
        val dilla = MicroTimingPocketEngine.analyze(PocketGroovePreset.DillaDrunkFeel, bpm = 92)
        val swingDemo = MicroTimingPocketEngine.toExpressiveDemo(dilla, quantizedBaseline = false)
        val flatDemo = MicroTimingPocketEngine.toExpressiveDemo(dilla, quantizedBaseline = true)
        assertEquals(8, swingDemo.size)
        assertTrue(swingDemo[0].durationMs > flatDemo[0].durationMs)

        val midi = MicroTimingPocketEngine.exportMidi(dilla)
        assertEquals("MThd", String(midi.copyOfRange(0, 4), Charsets.US_ASCII))
    }

    @Test
    fun quizQuestionsAreComplete() {
        assertEquals(6, MicroTimingPocketEngine.quizQuestions.size)
        assertTrue(MicroTimingPocketEngine.quizQuestions.all { it.options.size == 4 && it.correctIndex in 0..3 })
    }
}
