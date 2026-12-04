package au.curatedtech.musictheorymaster.midi

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ScoreMotifScannerTest {

    @Test
    fun scansSequenceAndMirrorPresetsAndRejectsXxeAndOversizePayloads() {
        assertEquals("*UDR", ScoreMotifScanner.computeParsonsCode(listOf(60, 64, 62, 62)))

        val seqRes = ScoreMotifScanner.scanPreset(MotifDemoPreset.InventionSequencePreset)
        assertTrue(seqRes is ScoreMotifResult.Success)
        val seqReport = (seqRes as ScoreMotifResult.Success).report
        assertTrue(seqReport.findings.any { it.kind == "Transposed Sequence" && it.occurrenceCount >= 3 })

        val mirrorRes = ScoreMotifScanner.scanPreset(MotifDemoPreset.InvertedMirrorThemePreset)
        assertTrue(mirrorRes is ScoreMotifResult.Success)
        val mirrorReport = (mirrorRes as ScoreMotifResult.Success).report
        assertTrue(mirrorReport.findings.any { it.kind == "Mirror Inversion Echo" })

        val txt = ScoreMotifScanner.exportSummaryText(seqReport)
        assertTrue(txt.contains("Parsons Code:") && !txt.contains("<!ENTITY"))

        val xxe = "<?xml version=\"1.0\"?><!DOCTYPE score [<!ENTITY xxe SYSTEM \"file:///etc/passwd\">]><score-partwise><note>&xxe;</note></score-partwise>"
        assertTrue(ScoreMotifScanner.scanText(xxe) is ScoreMotifResult.Failure)
        assertTrue(ScoreMotifScanner.scanBytes(ByteArray(ScoreMotifScanner.MAX_IMPORT_BYTES + 1) { 0x41 }) is ScoreMotifResult.Failure)
    }
}
