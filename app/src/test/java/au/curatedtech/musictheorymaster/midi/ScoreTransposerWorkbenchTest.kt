package au.curatedtech.musictheorymaster.midi

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ScoreTransposerWorkbenchTest {

    @Test
    fun transposeAndVoiceSplitIsolatePartsAndClampSemitonesCleanly() {
        val topRes = ScoreTransposerWorkbench.transformPreset(
            preset = TransposerDemoPreset.ChoraleCMajor,
            semitoneShift = 2,
            splitMode = VoiceSplitMode.TopMelody,
        ) as ScoreTransposeResult.Success
        assertEquals(2, topRes.report.semitoneShift)
        // Chorale top notes: 67, 69, 67, 72 -> +2 = 69, 71, 69, 74
        assertEquals(listOf(listOf(69), listOf(71), listOf(69), listOf(74)), topRes.report.transposedChords)
        assertEquals("MThd", String(topRes.report.midiBytes.sliceArray(0..3), Charsets.US_ASCII))
        assertTrue("<score-partwise" in topRes.report.musicXmlText)

        val bassRes = ScoreTransposerWorkbench.transformPreset(
            preset = TransposerDemoPreset.ChoraleCMajor,
            semitoneShift = -99,
            splitMode = VoiceSplitMode.BassLine,
        ) as ScoreTransposeResult.Success
        assertEquals(ScoreTransposerWorkbench.MIN_SHIFT, bassRes.report.semitoneShift)
        assertEquals(listOf(listOf(36), listOf(41), listOf(43), listOf(36)), bassRes.report.transposedChords)
    }

    @Test
    fun importerRejectsXxeAndOversizedPayloadsWhileReSerializingValidMusicXmlCleanly() {
        val over = ByteArray(ScoreTransposerWorkbench.MAX_IMPORT_BYTES + 1) { 'A'.code.toByte() }
        assertTrue(ScoreTransposerWorkbench.transformBytes(over, 2, VoiceSplitMode.FullScore) is ScoreTransposeResult.Failure)

        val xxe = """<!DOCTYPE evil [ <!ENTITY x SYSTEM "file:///etc/passwd"> ]><score-partwise><part><measure><note><pitch><step>C</step><octave>4</octave></pitch><duration>4</duration></note></measure></part></score-partwise>"""
        assertTrue(ScoreTransposerWorkbench.transformText(xxe, 2, VoiceSplitMode.FullScore) is ScoreTransposeResult.Failure)

        val validXml = MusicXmlWriter.encodeProgressionToMusicXml(
            chords = listOf(listOf(60, 64, 67), listOf(62, 65, 69)),
            title = "Clean <Safe> Test",
        )
        val innerRes = ScoreTransposerWorkbench.transformText(validXml, 3, VoiceSplitMode.InnerVoices) as ScoreTransposeResult.Success
        assertEquals(listOf(listOf(67), listOf(68)), innerRes.report.transposedChords)
        assertFalse("<!DOCTYPE" in innerRes.report.musicXmlText)
        assertFalse("<!ENTITY" in innerRes.report.musicXmlText)
    }
}
