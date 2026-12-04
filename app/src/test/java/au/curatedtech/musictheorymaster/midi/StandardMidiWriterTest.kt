package au.curatedtech.musictheorymaster.midi

import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class StandardMidiWriterTest {

    @Test
    fun variableLengthQuantityMatchesMidiSpecVectors() {
        assertArrayEquals(byteArrayOf(0x00), StandardMidiWriter.encodeVariableLengthQuantity(0))
        assertArrayEquals(byteArrayOf(0x7F), StandardMidiWriter.encodeVariableLengthQuantity(127))
        assertArrayEquals(byteArrayOf(0x81.toByte(), 0x00), StandardMidiWriter.encodeVariableLengthQuantity(128))
        assertArrayEquals(byteArrayOf(0x83.toByte(), 0x60), StandardMidiWriter.encodeVariableLengthQuantity(480))
        assertArrayEquals(byteArrayOf(0xFF.toByte(), 0x7F), StandardMidiWriter.encodeVariableLengthQuantity(16383))
        assertArrayEquals(
            byteArrayOf(0x81.toByte(), 0x80.toByte(), 0x00),
            StandardMidiWriter.encodeVariableLengthQuantity(16384),
        )
        assertArrayEquals(byteArrayOf(0x00), StandardMidiWriter.encodeVariableLengthQuantity(-50))
    }

    @Test
    fun encodesValidSmfType0HeaderTrackLengthTempoAndEndOfTrack() {
        val bytes = StandardMidiWriter.encodeChordsToMidi(
            chords = listOf(listOf(60, 64, 67), listOf(55, 59, 62, 65), listOf(60, 64, 67, 72)),
            bpm = 120,
            beatsPerChord = 2,
            trackName = "C Major Cadence",
        )
        assertTrue(bytes.size > 25)
        assertTrue(bytes.size <= StandardMidiWriter.MAX_EXPORT_BYTES)

        // MThd header
        assertEquals('M'.code.toByte(), bytes[0])
        assertEquals('T'.code.toByte(), bytes[1])
        assertEquals('h'.code.toByte(), bytes[2])
        assertEquals('d'.code.toByte(), bytes[3])
        // Division 480 PPQ at bytes 12..13
        assertEquals(0x01.toByte(), bytes[12])
        assertEquals(0xE0.toByte(), bytes[13])

        // MTrk header at bytes 14..17
        assertEquals('M'.code.toByte(), bytes[14])
        assertEquals('T'.code.toByte(), bytes[15])
        assertEquals('r'.code.toByte(), bytes[16])
        assertEquals('k'.code.toByte(), bytes[17])

        // Big-endian MTrk payload length at bytes 18..21
        val payloadLen = ((bytes[18].toInt() and 0xFF) shl 24) or
            ((bytes[19].toInt() and 0xFF) shl 16) or
            ((bytes[20].toInt() and 0xFF) shl 8) or
            (bytes[21].toInt() and 0xFF)
        assertEquals(bytes.size - 22, payloadLen)

        // Tempo meta-event FF 51 03 07 A1 20 for 120 BPM (500,000 us)
        val hexSequence = bytes.toList()
        val hasTempo = (0..hexSequence.size - 6).any { i ->
            bytes[i] == 0xFF.toByte() &&
                bytes[i + 1] == 0x51.toByte() &&
                bytes[i + 2] == 0x03.toByte() &&
                bytes[i + 3] == 0x07.toByte() &&
                bytes[i + 4] == 0xA1.toByte() &&
                bytes[i + 5] == 0x20.toByte()
        }
        assertTrue("Expected 120 BPM tempo meta-event", hasTempo)

        // End of Track FF 2F 00
        assertEquals(0xFF.toByte(), bytes[bytes.size - 3])
        assertEquals(0x2F.toByte(), bytes[bytes.size - 2])
        assertEquals(0x00.toByte(), bytes[bytes.size - 1])
    }

    @Test
    fun sanitizesTrackNamesAndCapsHugePolyphonyAndChordCounts() {
        val sanitized = StandardMidiWriter.sanitizeTrackName("\u0000Hello\nWorld\u202E🎵" + "X".repeat(80))
        assertTrue(sanitized.length <= StandardMidiWriter.MAX_TRACK_NAME_CHARS)
        assertTrue(sanitized.startsWith("Hello World"))
        assertTrue(sanitized.all { it.code in 0x20..0x7E })
        assertEquals("Cadence Export", StandardMidiWriter.sanitizeTrackName("\u0000\n\t🎵"))

        val emptyMidi = StandardMidiWriter.encodeChordsToMidi(emptyList(), bpm = -20)
        assertTrue(emptyMidi.size >= 22)

        val giantInput = List(200) { List(25) { n -> n - 10 } }
        val bounded = StandardMidiWriter.encodeChordsToMidi(giantInput, bpm = 9999, trackName = "\u0000Evil\nTrack")
        assertTrue(bounded.size <= StandardMidiWriter.MAX_EXPORT_BYTES)
    }
}
