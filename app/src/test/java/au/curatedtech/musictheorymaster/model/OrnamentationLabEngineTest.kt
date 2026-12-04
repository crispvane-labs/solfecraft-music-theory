package au.curatedtech.musictheorymaster.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class OrnamentationLabEngineTest {

    @Test
    fun baroqueTrillStartsOnUpperAuxiliaryAndClassicalStartsOnPrincipalPitch() {
        val baroque = OrnamentationLabEngine.realizeEvents(
            spec = OrnamentationLabEngine.specById("baroque_trill"),
            rootMidi = 67,
            tempoMultiplier = 1.0,
        )
        val classical = OrnamentationLabEngine.realizeEvents(
            spec = OrnamentationLabEngine.specById("classical_trill"),
            rootMidi = 67,
            tempoMultiplier = 1.0,
        )
        assertEquals(69, baroque.first().midiNotes.first())
        assertEquals(67, classical.first().midiNotes.first())
    }

    @Test
    fun slowStudyMultiplierStretchesDurationsAndClampsInputsSafely() {
        val mordent = OrnamentationLabEngine.specById("upper_mordent")
        val fast = OrnamentationLabEngine.realizeEvents(mordent, rootMidi = 67, tempoMultiplier = 1.0)
        val slow = OrnamentationLabEngine.realizeEvents(mordent, rootMidi = 67, tempoMultiplier = 0.6)
        assertTrue(slow.first().durationMs > fast.first().durationMs)

        // NaN tempo & extreme MIDI clamp safely within bounds and <= MAX_EVENTS
        val extreme = OrnamentationLabEngine.realizeEvents(
            spec = OrnamentationLabEngine.specById("baroque_trill"),
            rootMidi = -999,
            tempoMultiplier = Double.NaN,
        )
        assertTrue(extreme.size <= OrnamentationLabEngine.MAX_EVENTS)
        assertTrue(extreme.all { ev -> ev.durationMs in 45..1_800 && ev.midiNotes.all { it in 46..84 } })
    }
}
