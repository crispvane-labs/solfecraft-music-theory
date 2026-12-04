package au.curatedtech.musictheorymaster.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class EuclideanRhythmEngineTest {

    @Test
    fun bjorklundProducesCanonicalTresilloCinquilloAndRotationInvariants() {
        val tresillo = EuclideanRhythmEngine.bjorklund(pulses = 3, steps = 8, rotation = 0)
        assertEquals(
            listOf(true, false, false, true, false, false, true, false),
            tresillo,
        )

        val cinquillo = EuclideanRhythmEngine.bjorklund(pulses = 5, steps = 8, rotation = 0)
        assertEquals(
            listOf(true, false, true, true, false, true, true, false),
            cinquillo,
        )

        val rotated = EuclideanRhythmEngine.bjorklund(pulses = 3, steps = 8, rotation = 1)
        assertEquals(8, rotated.size)
        assertEquals(3, rotated.count { it })
        assertTrue(rotated[1] && rotated[4] && rotated[7])
    }

    @Test
    fun outOfRangeInputsClampAndMidiExportHasValidMThdHeader() {
        val lowClamped = EuclideanRhythmEngine.bjorklund(pulses = -5, steps = 1, rotation = -3)
        assertEquals(EuclideanRhythmEngine.MIN_STEPS, lowClamped.size)
        assertEquals(1, lowClamped.count { it })

        val highClamped = EuclideanRhythmEngine.bjorklund(pulses = 999, steps = 999, rotation = 100)
        assertEquals(EuclideanRhythmEngine.MAX_STEPS, highClamped.size)
        assertEquals(EuclideanRhythmEngine.MAX_STEPS, highClamped.count { it })

        val events = EuclideanRhythmEngine.toExpressiveEvents(highClamped, lowClamped, bpm = 999, cycles = 99)
        assertTrue(events.isNotEmpty() && events.size <= EuclideanRhythmEngine.MAX_EVENTS)

        val midi = EuclideanRhythmEngine.exportMidi(
            EuclideanRhythmEngine.bjorklund(5, 16, 0),
            EuclideanRhythmEngine.bjorklund(4, 16, 0),
            bpm = 116,
            label = "Bossa E(5,16)",
        )
        assertEquals("MThd", String(midi.sliceArray(0..3), Charsets.US_ASCII))
    }
}
