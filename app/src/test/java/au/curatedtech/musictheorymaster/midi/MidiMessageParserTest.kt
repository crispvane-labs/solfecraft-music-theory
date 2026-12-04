package au.curatedtech.musictheorymaster.midi

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class MidiMessageParserTest {

    @Test
    fun parsesStandardNoteOnNoteOffAndVelocityZeroPackets() {
        val packet = byteArrayOf(
            0x90.toByte(), 60, 100, // Middle C Note On
            0x90.toByte(), 60, 0,   // Velocity 0 == Note Off
            0x81.toByte(), 64, 40,  // E4 Note Off on channel 1
        )
        val events = MidiMessageParser.parse(packet)
        assertEquals(3, events.size)
        assertTrue(events[0].isNoteOn)
        assertEquals(60, events[0].midiNote)
        assertFalse(events[1].isNoteOn)
        assertFalse(events[2].isNoteOn)
        assertEquals(64, events[2].midiNote)
        assertEquals(1, events[2].channel)
    }

    @Test
    fun supportsRunningStatusWhileSkippingSysExAndOutOfBoundsSlices() {
        val packet = byteArrayOf(
            0xF0.toByte(), 0x7E, 0x7F, 0x06, 0x01, 0xF7.toByte(), // SysEx skipped
            0xF8.toByte(),                                        // Realtime clock ignored
            0x90.toByte(), 62, 90,                                // D4 Note On
            67, 88,                                               // Running status G4 Note On
        )
        val events = MidiMessageParser.parse(packet)
        assertEquals(2, events.size)
        assertEquals(listOf(62, 67), events.map { it.midiNote })

        assertTrue(MidiMessageParser.parse(byteArrayOf(), offset = 0, count = 0).isEmpty())
        assertTrue(MidiMessageParser.parse(packet, offset = -1, count = 2).isEmpty())
        assertTrue(MidiMessageParser.parse(packet, offset = 50, count = 2).isEmpty())
    }
}
