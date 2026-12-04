package au.curatedtech.musictheorymaster.midi

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ScoreTexturePolyphonyAuditorTest {
    @Test
    fun `presets distinguish monophony homophony polyphony and LIL violations`() {
        val mono = (ScoreTexturePolyphonyAuditor.auditPreset(TextureAuditPreset.MonophonicChant) as ScoreTextureAuditResult.Success).report
        assertEquals("Monophonic", mono.textureBadge)
        assertEquals(1, mono.maxPolyphony)
        assertTrue(mono.lilViolations.isEmpty())

        val homo = (ScoreTexturePolyphonyAuditor.auditPreset(TextureAuditPreset.HomophonicChorale) as ScoreTextureAuditResult.Success).report
        assertEquals("Homophonic", homo.textureBadge)
        assertEquals(4, homo.maxPolyphony)
        assertTrue(homo.homophonicSyncPct >= 75)
        assertTrue(homo.lilViolations.isEmpty())

        val poly = (ScoreTexturePolyphonyAuditor.auditPreset(TextureAuditPreset.PolyphonicFugue) as ScoreTextureAuditResult.Success).report
        assertEquals("Polyphonic", poly.textureBadge)
        assertEquals(4, poly.maxPolyphony)
        assertTrue(poly.voiceIndependencePct >= 50)

        val muddy = (ScoreTexturePolyphonyAuditor.auditPreset(TextureAuditPreset.MuddyLowSpacing) as ScoreTextureAuditResult.Success).report
        assertTrue("Expected >= 3 LIL alerts, got ${muddy.lilViolations.size}", muddy.lilViolations.size >= 3)
        assertTrue(muddy.textReport.contains("Minor") || muddy.textReport.contains("Major") || muddy.textReport.contains("Perfect 4th"))
    }

    @Test
    fun `auditor refuses XXE DOCTYPE and oversize byte buffers`() {
        val xxeXml = """<?xml version="1.0"?><!DOCTYPE score-partwise SYSTEM "file:///etc/passwd"><score-partwise><part><measure number="1"/></part></score-partwise>""".toByteArray()
        val xxeRes = ScoreTexturePolyphonyAuditor.auditBytes(xxeXml)
        assertTrue(xxeRes is ScoreTextureAuditResult.Failure)

        val huge = ByteArray(ScoreTexturePolyphonyAuditor.MAX_IMPORT_BYTES + 1) { 0x20 }
        val hugeRes = ScoreTexturePolyphonyAuditor.auditBytes(huge)
        assertTrue(hugeRes is ScoreTextureAuditResult.Failure)
    }

    @Test
    fun `auditor parses generated StandardMidiWriter and MusicXmlWriter output cleanly`() {
        val midi = StandardMidiWriter.encodeChordsToMidi(
            trackName = "Chorale Test",
            chords = listOf(listOf(48, 55, 64, 72), listOf(53, 57, 65, 72)),
        )
        val midiRes = ScoreTexturePolyphonyAuditor.auditBytes(midi, "chorale.mid")
        assertTrue(midiRes is ScoreTextureAuditResult.Success)
        val midiReport = (midiRes as ScoreTextureAuditResult.Success).report
        assertEquals(4, midiReport.maxPolyphony)

        val xml = MusicXmlWriter.encodeProgressionToMusicXml(
            title = "Spacing Test",
            chords = listOf(listOf(36, 40, 55, 64)),
        )
        val xmlRes = ScoreTexturePolyphonyAuditor.auditBytes(xml.toByteArray(Charsets.UTF_8), "spacing.musicxml")
        assertTrue(xmlRes is ScoreTextureAuditResult.Success)
        val xmlReport = (xmlRes as ScoreTextureAuditResult.Success).report
        assertTrue("Low C2-E2 should trigger LIL alert", xmlReport.lilViolations.isNotEmpty())
    }
}
