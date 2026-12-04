package au.curatedtech.musictheorymaster.midi

import au.curatedtech.musictheorymaster.midi.StandardMidiWriter
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ScoreRhythmSyncopationAuditorTest {

    @Test
    fun ragtimePresetScoresHigherSyncopationThanEvenChorale() {
        val chorale = (ScoreRhythmSyncopationAuditor.auditPreset(RhythmAuditPreset.BaroqueChoraleEven) as ScoreRhythmAuditResult.Success).report
        val ragtime = (ScoreRhythmSyncopationAuditor.auditPreset(RhythmAuditPreset.RagtimeSyncopation) as ScoreRhythmAuditResult.Success).report
        assertEquals(0, chorale.overallSyncopationIndex)
        assertTrue(ragtime.overallSyncopationIndex > chorale.overallSyncopationIndex)
        assertTrue(ragtime.overallSyncopationIndex >= 20)
        assertTrue(ragtime.textReport.isNotBlank())
    }

    @Test
    fun metricHemiolaClimaxDetectsBar4AsClimax() {
        val climax = (ScoreRhythmSyncopationAuditor.auditPreset(RhythmAuditPreset.MetricHemiolaClimax) as ScoreRhythmAuditResult.Success).report
        assertEquals(4, climax.climaxBarNumber)
        assertTrue(climax.subdivisions.sixteenthOrFaster >= 12)
    }

    @Test
    fun parsesExportedMidiAndMusicXmlCleanly() {
        val chords = listOf(listOf(60, 64, 67), listOf(65, 69, 72), listOf(67, 71, 74))
        val midi = StandardMidiWriter.encodeChordsToMidi(chords, bpm = 96, beatsPerChord = 2)
        val midiAudit = ScoreRhythmSyncopationAuditor.auditBytes(midi)
        assertTrue(midiAudit is ScoreRhythmAuditResult.Success)

        val xml = MusicXmlWriter.encodeProgressionToMusicXml(chords, title = "Test Cadence", bpm = 96)
        val xmlAudit = ScoreRhythmSyncopationAuditor.auditText(xml)
        assertTrue(xmlAudit is ScoreRhythmAuditResult.Success)
    }

    @Test
    fun rejectsXxeDeclarationsAndOversizedInputs() {
        val xxe = "<?xml version=\"1.0\"?><!DOCTYPE score [<!ENTITY xxe SYSTEM \"file:///etc/passwd\">]><score-partwise><measure><note><duration>1</duration></note></measure></score-partwise>"
        assertTrue(ScoreRhythmSyncopationAuditor.auditText(xxe) is ScoreRhythmAuditResult.Failure)

        val oversized = ByteArray(70_000) { 0x41 }
        assertTrue(ScoreRhythmSyncopationAuditor.auditBytes(oversized) is ScoreRhythmAuditResult.Failure)
        assertTrue(ScoreRhythmSyncopationAuditor.auditBytes(ByteArray(0)) is ScoreRhythmAuditResult.Failure)
    }
}
