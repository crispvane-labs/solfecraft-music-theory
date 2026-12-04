package au.curatedtech.musictheorymaster.data

import au.curatedtech.musictheorymaster.midi.SafeScoreImporter
import au.curatedtech.musictheorymaster.midi.ScoreImportResult
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ScoreExportSanitizerEngineTest {

    @Test
    fun scrubsDawMidiMetadataWhilePreservingMusicalNotes() {
        val rawMidi = ScoreExportSanitizerEngine.presetBytes(ScrubDemoPreset.DawMidiWithPii)
        val firstPass = ScoreExportSanitizerEngine.scrubAuto(rawMidi) as ScoreScrubResult.Success
        assertTrue(firstPass.report.removedMetadataCount >= 2)
        assertTrue(firstPass.report.preservedMusicalEventsCount > 0)
        assertNotEquals(firstPass.report.originalSha256Hex, firstPass.report.scrubbedSha256Hex)

        val cleanedText = String(firstPass.report.scrubbedBytes, Charsets.ISO_8859_1)
        assertFalse(cleanedText.contains("example.invalid"))
        assertFalse(cleanedText.contains("studio_demo"))

        val secondPass = ScoreExportSanitizerEngine.scrubAuto(firstPass.report.scrubbedBytes) as ScoreScrubResult.Success
        assertEquals(0, secondPass.report.removedMetadataCount)

        val imported = SafeScoreImporter.importMidi(firstPass.report.scrubbedBytes)
        assertTrue(imported is ScoreImportResult.Success)
        assertEquals(4, (imported as ScoreImportResult.Success).score.chordsMidi.size)
    }

    @Test
    fun scrubsMusicXmlCreatorRightsEncoderCreditsCleanly() {
        val rawXml = ScoreExportSanitizerEngine.presetBytes(ScrubDemoPreset.MusicXmlWithCreatorPii)
        val res = ScoreExportSanitizerEngine.scrubAuto(rawXml) as ScoreScrubResult.Success
        assertTrue(res.report.removedMetadataCount >= 4)

        val cleanXml = String(res.report.scrubbedBytes, Charsets.UTF_8)
        assertFalse(cleanXml.contains("artist@example.com"))
        assertFalse(cleanXml.contains("0400-123-456"))
        assertFalse(cleanXml.contains("<creator", ignoreCase = true))
        assertFalse(cleanXml.contains("<rights", ignoreCase = true))
        assertFalse(cleanXml.contains("<encoder", ignoreCase = true))
        assertFalse(cleanXml.contains("<credit-words", ignoreCase = true))
        assertFalse(cleanXml.contains("<!--"))
        assertTrue(cleanXml.contains("<work-title>Anonymous Score</work-title>"))

        val rescan = ScoreExportSanitizerEngine.scrubAuto(res.report.scrubbedBytes) as ScoreScrubResult.Success
        assertEquals(0, rescan.report.removedMetadataCount)
        assertTrue(SafeScoreImporter.importMusicXml(cleanXml) is ScoreImportResult.Success)
    }

    @Test
    fun blocksXxeAndOversizedPayloadsAndPassesSelfTest() {
        val xxe = "<?xml version=\"1.0\"?><!DOCTYPE score [<!ENTITY pwn SYSTEM \"file:///etc/passwd\">]><score-partwise><measure><note/></measure></score-partwise>"
        assertTrue(ScoreExportSanitizerEngine.scrubMusicXml(xxe) is ScoreScrubResult.Failure)
        assertTrue(ScoreExportSanitizerEngine.scrubAuto(ByteArray(70_000) { 0x41 }) is ScoreScrubResult.Failure)
        assertTrue(ScoreExportSanitizerEngine.scrubAuto(ByteArray(0)) is ScoreScrubResult.Failure)
        assertTrue(ScoreExportSanitizerEngine.runInMemorySelfTest().passed)
    }
}
