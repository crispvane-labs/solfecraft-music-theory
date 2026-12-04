package au.curatedtech.musictheorymaster.midi

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ScoreVoiceLeadingAuditorTest {

    @Test
    fun cleanChoraleScores100WhileFaultyPresetsFlagExactViolations() {
        val cleanRes = ScoreVoiceLeadingAuditor.auditPreset(VoiceLeadingAuditPreset.CleanChorale)
        assertTrue(cleanRes is ScoreVoiceLeadingAuditResult.Success)
        val clean = (cleanRes as ScoreVoiceLeadingAuditResult.Success).report
        assertEquals(100, clean.cleanScorePercent)
        assertTrue(clean.issues.isEmpty())

        val parRes = ScoreVoiceLeadingAuditor.auditPreset(VoiceLeadingAuditPreset.ParallelFifths)
        assertTrue(parRes is ScoreVoiceLeadingAuditResult.Success)
        val par = (parRes as ScoreVoiceLeadingAuditResult.Success).report
        assertTrue(par.issues.any { it.ruleName == "Parallel 5th" })
        assertTrue(par.issues.any { it.ruleName == "Parallel Octave" })
        assertTrue(par.cleanScorePercent < 100)

        val spaceRes = ScoreVoiceLeadingAuditor.auditPreset(VoiceLeadingAuditPreset.SpacingAndCrossing)
        assertTrue(spaceRes is ScoreVoiceLeadingAuditResult.Success)
        val space = (spaceRes as ScoreVoiceLeadingAuditResult.Success).report
        assertTrue(space.issues.any { it.ruleName.contains("Spacing") })
        assertTrue(space.issues.any { it.ruleName.contains("Crossing") })

        val ltRes = ScoreVoiceLeadingAuditor.auditPreset(VoiceLeadingAuditPreset.UnresolvedLeadingTone)
        assertTrue(ltRes is ScoreVoiceLeadingAuditResult.Success)
        val lt = (ltRes as ScoreVoiceLeadingAuditResult.Success).report
        assertTrue(lt.issues.any { it.ruleName.contains("Leading Tone") })
    }

    @Test
    fun rejectsOversizedAndXxePayloadsAndSanitizesBidiTitle() {
        val over = ByteArray(ScoreVoiceLeadingAuditor.MAX_AUDIT_BYTES + 1) { 'A'.code.toByte() }
        assertTrue(ScoreVoiceLeadingAuditor.auditBytes(over) is ScoreVoiceLeadingAuditResult.Failure)

        val xxe = """<!DOCTYPE foo [ <!ENTITY xxe SYSTEM "file:///etc/passwd"> ]><score-partwise><part><measure><note><pitch><step>C</step><octave>4</octave></pitch><duration>4</duration></note></measure></part></score-partwise>"""
        assertTrue(ScoreVoiceLeadingAuditor.auditText(xxe) is ScoreVoiceLeadingAuditResult.Failure)

        val mal = ImportedScore(
            formatLabel = "SMF MIDI",
            title = "Chor\u202Eale\u0007 Test",
            bpm = 84,
            chordsMidi = listOf(listOf(48, 60, 64, 67), listOf(55, 59, 62, 65), listOf(48, 60, 64, 67)),
            chordSymbols = listOf("C", "G7", "C"),
        )
        val res = ScoreVoiceLeadingAuditor.auditImportedScore(mal) as ScoreVoiceLeadingAuditResult.Success
        assertTrue(!res.report.title.contains('\u202E') && !res.report.title.contains('\u0007'))
        assertEquals("Chorale Test", res.report.title)
    }
}
