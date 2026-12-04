package au.curatedtech.musictheorymaster.midi

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ScoreRangeTessituraAuditorTest {

    @Test
    fun auditsComfortTessituraOutOfRangeAndExtremeLeapsAccurately() {
        val clean = ScoreRangeTessituraAuditor.auditPreset(RangeDemoPreset.ChoralSopranoClean, VoiceRangeTarget.SopranoVoice) as ScoreRangeAuditResult.Success
        assertEquals(0, clean.report.outOfOuterCount)
        assertEquals(0, clean.report.leapAlerts.size)
        assertTrue(clean.report.comfortTessituraPct >= 80)

        val trap = ScoreRangeTessituraAuditor.auditPreset(RangeDemoPreset.ExtremeLeapTrap, VoiceRangeTarget.SopranoVoice) as ScoreRangeAuditResult.Success
        assertTrue(trap.report.outOfOuterCount > 0)
        assertTrue(trap.report.leapAlerts.isNotEmpty())
        assertTrue(trap.report.textReport.contains("Zero-PII"))
    }

    @Test
    fun blocksXxeEntitiesAndOversizePayloads() {
        val xxe = """<?xml version="1.0"?><!DOCTYPE score-partwise [<!ENTITY ext SYSTEM "file:///etc/passwd">]><score-partwise><measure><note><pitch><step>C</step><octave>4</octave></pitch><duration>4</duration><type>whole</type></note></measure></score-partwise>"""
        assertTrue(ScoreRangeTessituraAuditor.auditText(xxe, VoiceRangeTarget.AltoVoice) is ScoreRangeAuditResult.Failure)
        assertTrue(ScoreRangeTessituraAuditor.auditBytes(ByteArray(ScoreRangeTessituraAuditor.MAX_IMPORT_BYTES + 128) { 0x41 }, VoiceRangeTarget.BassVoice) is ScoreRangeAuditResult.Failure)
    }
}
