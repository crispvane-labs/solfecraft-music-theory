package au.curatedtech.musictheorymaster.midi

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ScoreReadinessCheckerTest {

    @Test
    fun choraleAndWideEtudeReportAccurateDensityAndEnsembleRanges() {
        val chorale = ScoreReadinessChecker.inspectPreset(ReadinessDemoPreset.BachChoraleReadiness) as ScoreReadinessResult.Success
        assertEquals(100, chorale.report.harmonicRhythmPercent)
        assertEquals(4.0, chorale.report.avgPolyphony, 0.01)
        assertTrue(chorale.report.ensembleFits.first { it.target == EnsembleRangeTarget.SatbChoir }.fitsCleanly)

        val wide = ScoreReadinessChecker.inspectPreset(ReadinessDemoPreset.WidePianoEtudeReadiness) as ScoreReadinessResult.Success
        assertTrue(wide.report.ensembleFits.first { it.target == EnsembleRangeTarget.PianoSolo }.fitsCleanly)
        assertFalse(wide.report.ensembleFits.first { it.target == EnsembleRangeTarget.SatbChoir }.fitsCleanly)

        val txt = ScoreReadinessChecker.exportSummaryText(chorale.report)
        assertTrue("MUSIC THEORY MASTER — OFFLINE SCORE READINESS REPORT" in txt)
    }

    @Test
    fun oversizedAndXxeInputsAreBlockedSafely() {
        val huge = ByteArray(ScoreReadinessChecker.MAX_IMPORT_BYTES + 1) { 'A'.code.toByte() }
        assertTrue(ScoreReadinessChecker.inspectBytes(huge) is ScoreReadinessResult.Failure)

        val xxe = """<!DOCTYPE evil [ <!ENTITY x SYSTEM "file:///etc/passwd"> ]><score-partwise><part><measure><note><pitch><step>C</step><octave>4</octave></pitch><duration>4</duration></note></measure></part></score-partwise>"""
        assertTrue(ScoreReadinessChecker.inspectText(xxe) is ScoreReadinessResult.Failure)
    }
}
