package au.curatedtech.musictheorymaster.midi

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AbcNotationEngineTest {

    @Test
    fun parsesAllBuiltInPresetsAndExportsValidMidiMusicXmlAndWav() {
        AbcNotationEngine.presets.forEach { preset ->
            val result = AbcNotationEngine.parse(preset.abcText)
            assertTrue("Preset ${preset.id} failed to parse", result is AbcParseResult.Success)
            val score = (result as AbcParseResult.Success).score
            assertTrue(score.melodyMidis.isNotEmpty() && score.melodyMidis.size <= AbcNotationEngine.MAX_NOTES)

            val midi = AbcNotationEngine.exportMidi(score)
            assertEquals("MThd", String(midi.take(4).toByteArray(), Charsets.US_ASCII))

            val xml = AbcNotationEngine.exportMusicXml(score)
            assertTrue("<score-partwise" in xml && "<!DOCTYPE" !in xml)

            val wav = AbcNotationEngine.exportWav(score).getOrThrow()
            assertEquals("RIFF", String(wav.sliceArray(0..3), Charsets.US_ASCII))
            assertEquals("WAVE", String(wav.sliceArray(8..11), Charsets.US_ASCII))
        }
    }

    @Test
    fun enforcesByteNoteBarLimitsAndStripsBidiCharacters() {
        val malicious = """
            T:Bad${'\u202E'}Title
            M:4/4
            K:C
            "${'\u202E'}Cm7" C D E F |
        """.trimIndent()
        val res = AbcNotationEngine.parse(malicious) as AbcParseResult.Success
        assertFalse('\u202E' in res.score.title)
        assertFalse(res.score.chordSymbols.any { '\u202E' in it })

        assertTrue(AbcNotationEngine.parse("") is AbcParseResult.Failure)
        assertTrue(AbcNotationEngine.parse("T:Big\n" + "C".repeat(AbcNotationEngine.MAX_ABC_BYTES + 32)) is AbcParseResult.Failure)
        assertTrue(AbcNotationEngine.parse("K:C\n" + "C ".repeat(AbcNotationEngine.MAX_NOTES + 5)) is AbcParseResult.Failure)
        assertTrue(AbcNotationEngine.parse("K:C\n" + "C | ".repeat(AbcNotationEngine.MAX_BARS + 2)) is AbcParseResult.Failure)
    }
}
