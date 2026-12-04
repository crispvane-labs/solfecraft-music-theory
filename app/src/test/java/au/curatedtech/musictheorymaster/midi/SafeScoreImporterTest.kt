package au.curatedtech.musictheorymaster.midi

import au.curatedtech.musictheorymaster.model.SatbChordVoicing
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SafeScoreImporterTest {

    @Test
    fun roundTripsStandardMidiWriterAndMusicXmlWriterCleanly() {
        val chords = listOf(
            listOf(48, 60, 64, 67), // C
            listOf(53, 57, 60, 65), // F
            listOf(55, 59, 62, 67), // G
        )
        val midiBytes = StandardMidiWriter.encodeChordsToMidi(chords, bpm = 104, trackName = "RoundTrip MIDI")
        val midiRes = SafeScoreImporter.importAuto(midiBytes)
        assertTrue(midiRes is ScoreImportResult.Success)
        val decodedMidi = (midiRes as ScoreImportResult.Success).score
        assertEquals(3, decodedMidi.chordsMidi.size)
        assertEquals(104, decodedMidi.bpm)
        assertEquals("C", decodedMidi.chordSymbols.first())

        val satbXml = MusicXmlWriter.encodeSatbToMusicXml(
            chords = listOf(
                SatbChordVoicing("I", 48, 55, 64, 72),
                SatbChordVoicing("V7", 43, 55, 65, 71),
                SatbChordVoicing("I", 48, 55, 64, 72),
            ),
            title = "RoundTrip XML",
            bpm = 84,
        )
        val xmlRes = SafeScoreImporter.importAuto(satbXml.toByteArray(Charsets.UTF_8))
        assertTrue(xmlRes is ScoreImportResult.Success)
        val decodedXml = (xmlRes as ScoreImportResult.Success).score
        assertEquals(3, decodedXml.chordsMidi.size)
        assertEquals(listOf(48, 55, 64, 72), decodedXml.chordsMidi.first())
    }

    @Test
    fun blocksXxeDoctypeEntityAndOversizedXmlBombs() {
        val xxe = """
            <?xml version="1.0"?>
            <!DOCTYPE foo [<!ENTITY xxe SYSTEM "file:///etc/passwd">]>
            <score-partwise version="4.0"><work><work-title>&xxe;</work-title></work></score-partwise>
        """.trimIndent()
        val xxeRes = SafeScoreImporter.importMusicXml(xxe)
        assertTrue(xxeRes is ScoreImportResult.Failure)

        val giant = "<score-partwise>" + " ".repeat(SafeScoreImporter.MAX_IMPORT_BYTES + 100) + "</score-partwise>"
        assertTrue(SafeScoreImporter.importMusicXml(giant) is ScoreImportResult.Failure)
    }

    @Test
    fun rejectsTruncatedMidiChunksAndVlqOverflow() {
        val badHeader = "NOPE".toByteArray() + ByteArray(20)
        assertTrue(SafeScoreImporter.importMidi(badHeader) is ScoreImportResult.Failure)

        // Valid MThd + MTrk claiming 999999 bytes
        val truncTrack = byteArrayOf(
            'M'.code.toByte(), 'T'.code.toByte(), 'h'.code.toByte(), 'd'.code.toByte(),
            0, 0, 0, 6, 0, 0, 0, 1, 1, 0xE0.toByte(),
            'M'.code.toByte(), 'T'.code.toByte(), 'r'.code.toByte(), 'k'.code.toByte(),
            0x0F, 0x42, 0x3F, 0x00, 0x00,
        )
        assertTrue(SafeScoreImporter.importMidi(truncTrack) is ScoreImportResult.Failure)

        // VLQ with 5 continuation bytes (>4 limit)
        val vlqOverflow = byteArrayOf(
            'M'.code.toByte(), 'T'.code.toByte(), 'h'.code.toByte(), 'd'.code.toByte(),
            0, 0, 0, 6, 0, 0, 0, 1, 1, 0xE0.toByte(),
            'M'.code.toByte(), 'T'.code.toByte(), 'r'.code.toByte(), 'k'.code.toByte(),
            0, 0, 0, 6,
            0x81.toByte(), 0x81.toByte(), 0x81.toByte(), 0x81.toByte(), 0x00, 0x90.toByte(),
        )
        assertTrue(SafeScoreImporter.importMidi(vlqOverflow) is ScoreImportResult.Failure)
    }
}
