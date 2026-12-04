package au.curatedtech.musictheorymaster.midi

import java.io.ByteArrayOutputStream

/**
 * Pure-Kotlin offline Standard MIDI File (SMF Format 0) binary encoder.
 * Emits bounded, sanitized `.mid` bytes suitable for Android SAF `CreateDocument("audio/midi")`.
 */
object StandardMidiWriter {

    const val TICKS_PER_QUARTER = 480
    const val MAX_CHORD_EVENTS = 64
    const val MAX_NOTES_PER_CHORD = 8
    const val MAX_TRACK_NAME_CHARS = 48
    const val MAX_EXPORT_BYTES = 32_768

    fun encodeVariableLengthQuantity(value: Int): ByteArray {
        var remaining = value.coerceAtLeast(0)
        val reversedBytes = mutableListOf<Int>()
        reversedBytes.add(remaining and 0x7F)
        remaining = remaining ushr 7
        while (remaining > 0) {
            reversedBytes.add((remaining and 0x7F) or 0x80)
            remaining = remaining ushr 7
        }
        return ByteArray(reversedBytes.size) { idx ->
            reversedBytes[reversedBytes.lastIndex - idx].toByte()
        }
    }

    fun sanitizeTrackName(raw: String): String {
        val cleaned = buildString {
            raw.forEach { ch ->
                if (ch.code in 0x20..0x7E) {
                    append(ch)
                } else if (ch == '\t' || ch == '\n' || ch == '\r') {
                    append(' ')
                }
            }
        }
            .replace(Regex("\\s+"), " ")
            .trim()
            .take(MAX_TRACK_NAME_CHARS)
        return cleaned.ifEmpty { "Cadence Export" }
    }

    fun encodeChordsToMidi(
        chords: List<List<Int>>,
        bpm: Int = 96,
        beatsPerChord: Int = 2,
        velocity: Int = 88,
        trackName: String = "Cadence Export",
    ): ByteArray {
        val safeBpm = bpm.coerceIn(40, 240)
        val safeBeats = beatsPerChord.coerceIn(1, 8)
        val safeVelocity = velocity.coerceIn(20, 127)
        val durationTicks = TICKS_PER_QUARTER * safeBeats
        val safeName = sanitizeTrackName(trackName)

        val track = ByteArrayOutputStream()

        // Track Name meta-event (FF 03 <len> <ascii>)
        val nameBytes = safeName.toByteArray(Charsets.US_ASCII)
        track.write(0x00)
        track.write(0xFF)
        track.write(0x03)
        track.write(encodeVariableLengthQuantity(nameBytes.size))
        track.write(nameBytes)

        // Tempo meta-event (FF 51 03 <us_per_quarter>)
        val microsPerQuarter = (60_000_000L / safeBpm).toInt()
        track.write(0x00)
        track.write(0xFF)
        track.write(0x51)
        track.write(0x03)
        track.write((microsPerQuarter ushr 16) and 0xFF)
        track.write((microsPerQuarter ushr 8) and 0xFF)
        track.write(microsPerQuarter and 0xFF)

        // Program Change ch 0 -> 0 (Acoustic Grand Piano)
        track.write(0x00)
        track.write(0xC0)
        track.write(0x00)

        // Chord note-on / note-off pairs (strictly bounded)
        val durationVlq = encodeVariableLengthQuantity(durationTicks)
        chords.take(MAX_CHORD_EVENTS).forEach { rawChord ->
            val cleanNotes = rawChord
                .map { it.coerceIn(21, 108) }
                .distinct()
                .take(MAX_NOTES_PER_CHORD)
            if (cleanNotes.isNotEmpty()) {
                cleanNotes.forEach { note ->
                    track.write(0x00)
                    track.write(0x90)
                    track.write(note)
                    track.write(safeVelocity)
                }
                cleanNotes.forEachIndexed { idx, note ->
                    if (idx == 0) {
                        track.write(durationVlq)
                    } else {
                        track.write(0x00)
                    }
                    track.write(0x80)
                    track.write(note)
                    track.write(0x00)
                }
            }
        }

        // End of Track meta-event (FF 2F 00)
        track.write(0x00)
        track.write(0xFF)
        track.write(0x2F)
        track.write(0x00)

        val payload = track.toByteArray()
        val out = ByteArrayOutputStream(14 + 8 + payload.size)

        // Header chunk MThd (6 bytes: format=0, ntrks=1, division=480)
        out.write(byteArrayOf('M'.code.toByte(), 'T'.code.toByte(), 'h'.code.toByte(), 'd'.code.toByte()))
        out.write(byteArrayOf(0x00, 0x00, 0x00, 0x06))
        out.write(byteArrayOf(0x00, 0x00)) // Format 0
        out.write(byteArrayOf(0x00, 0x01)) // 1 track
        out.write(byteArrayOf(((TICKS_PER_QUARTER ushr 8) and 0xFF).toByte(), (TICKS_PER_QUARTER and 0xFF).toByte()))

        // Track chunk MTrk
        out.write(byteArrayOf('M'.code.toByte(), 'T'.code.toByte(), 'r'.code.toByte(), 'k'.code.toByte()))
        val len = payload.size
        out.write((len ushr 24) and 0xFF)
        out.write((len ushr 16) and 0xFF)
        out.write((len ushr 8) and 0xFF)
        out.write(len and 0xFF)
        out.write(payload)

        val bytes = out.toByteArray()
        require(bytes.size <= MAX_EXPORT_BYTES) {
            "MIDI export size ${bytes.size} exceeds safety cap of $MAX_EXPORT_BYTES bytes."
        }
        return bytes
    }
}
