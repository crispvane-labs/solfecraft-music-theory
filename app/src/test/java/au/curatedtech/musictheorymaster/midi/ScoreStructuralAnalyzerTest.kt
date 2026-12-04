package au.curatedtech.musictheorymaster.midi

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ScoreStructuralAnalyzerTest {

    @Test
    fun allFourBuiltInPresetsDecodeAndDetectExpectedPrimaryKey() {
        val cMaj = ScoreStructuralAnalyzer.analyzePreset(ScoreAnalyzerPreset.BachCMajor)
        assertTrue(cMaj is ScoreAnalysisResult.Success)
        val cReport = (cMaj as ScoreAnalysisResult.Success).report
        assertEquals("C Major", cReport.topKeys.first().keyLabel)
        assertTrue(cReport.topKeys.first().correlation > 0.70)
        assertTrue(cReport.detectedCadences.any { it.contains("Authentic") })

        val dMin = ScoreStructuralAnalyzer.analyzePreset(ScoreAnalyzerPreset.DMinorPassacaglia)
        assertTrue(dMin is ScoreAnalysisResult.Success)
        val dReport = (dMin as ScoreAnalysisResult.Success).report
        assertEquals("D Minor", dReport.topKeys.first().keyLabel)
        assertEquals("MusicXML 4.0", dReport.formatLabel)

        val fMaj = ScoreStructuralAnalyzer.analyzePreset(ScoreAnalyzerPreset.JazzTurnaround)
        assertTrue(fMaj is ScoreAnalysisResult.Success)
        val fReport = (fMaj as ScoreAnalysisResult.Success).report
        assertEquals("F Major", fReport.topKeys.first().keyLabel)

        val gMaj = ScoreStructuralAnalyzer.analyzePreset(ScoreAnalyzerPreset.ModalPlagal)
        assertTrue(gMaj is ScoreAnalysisResult.Success)
        val gReport = (gMaj as ScoreAnalysisResult.Success).report
        assertEquals("G Major", gReport.topKeys.first().keyLabel)
        assertTrue(gReport.detectedCadences.any { it.contains("Plagal") })
    }

    @Test
    fun rejectsOversizedXxeAndCorruptMidiInputsWithoutCrashing() {
        val oversized = ByteArray(ScoreStructuralAnalyzer.MAX_ANALYZE_BYTES + 1) { 'A'.code.toByte() }
        val overRes = ScoreStructuralAnalyzer.analyzeBytes(oversized)
        assertTrue(overRes is ScoreAnalysisResult.Failure)

        val xxePayload = """
            <?xml version="1.0"?>
            <!DOCTYPE foo [ <!ENTITY xxe SYSTEM "file:///etc/passwd"> ]>
            <score-partwise><part><measure><note><pitch><step>C</step><octave>4</octave></pitch><duration>4</duration></note></measure></part></score-partwise>
        """.trimIndent()
        val xxeRes = ScoreStructuralAnalyzer.analyzeText(xxePayload)
        assertTrue(xxeRes is ScoreAnalysisResult.Failure)
        assertTrue((xxeRes as ScoreAnalysisResult.Failure).reason.contains("XXE", ignoreCase = true))

        val corruptMidi = byteArrayOf('M'.code.toByte(), 'T'.code.toByte(), 'h'.code.toByte(), 'd'.code.toByte(), 0, 0, 0, 6)
        val corruptRes = ScoreStructuralAnalyzer.analyzeBytes(corruptMidi)
        assertTrue(corruptRes is ScoreAnalysisResult.Failure)
    }

    @Test
    fun sanitizesBidiAndControlCharactersInScoreTitle() {
        val maliciousTitle = "Prel\u202Eude\u0007 C\u2066 Major"
        val score = ImportedScore(
            formatLabel = "SMF MIDI",
            title = maliciousTitle,
            bpm = 100,
            chordsMidi = listOf(listOf(60, 64, 67), listOf(55, 59, 62, 65), listOf(60, 64, 67)),
            chordSymbols = listOf("C Major", "G7", "C Major"),
        )
        val res = ScoreStructuralAnalyzer.analyzeImportedScore(score)
        assertTrue(res is ScoreAnalysisResult.Success)
        val report = (res as ScoreAnalysisResult.Success).report
        assertTrue(!report.title.contains('\u202E'))
        assertTrue(!report.title.contains('\u2066'))
        assertTrue(!report.title.contains('\u0007'))
        assertEquals("Prelude C Major", report.title)
        assertEquals("C Major", report.topKeys.first().keyLabel)
    }
}
