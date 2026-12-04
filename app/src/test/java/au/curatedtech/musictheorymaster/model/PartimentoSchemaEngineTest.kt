package au.curatedtech.musictheorymaster.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PartimentoSchemaEngineTest {

    @Test
    fun `all 8 Galant schemata auto-realize with 100 percent score and zero parallels`() {
        for (schema in GalantSchemaType.entries) {
            val inst = PartimentoSchemaEngine.buildSchema(schema, keyIndex = 0)
            val sops = inst.steps.map { it.targetSopranoMidi }
            val grade = PartimentoSchemaEngine.evaluateRealization(inst, sops)
            assertEquals("Schema ${schema.label} parallel errors", 0, grade.parallelViolations)
            assertEquals("Schema ${schema.label} score mismatch: ${grade.feedback}", 100, grade.scorePercent)
            assertTrue(grade.stepConsonantFlags.all { it })
        }
    }

    @Test
    fun `evaluateRealization catches parallel fifths or dissonant outer-voice clashes`() {
        val inst = PartimentoSchemaEngine.buildSchema(GalantSchemaType.Prinner, keyIndex = 0)
        // Force bass+7 semitones (parallel P5s across moving bass)
        val parallelFifthSops = inst.steps.map { it.bassMidi + 19 }
        val grade = PartimentoSchemaEngine.evaluateRealization(inst, parallelFifthSops)
        assertTrue("Expected parallel violations > 0", grade.parallelViolations > 0)
        assertTrue(grade.scorePercent < 100)
    }

    @Test
    fun `key clamping and MIDI and MusicXML exports produce clean payloads`() {
        val inst = PartimentoSchemaEngine.buildSchema(GalantSchemaType.Romanesca, keyIndex = 99)
        assertEquals("A", inst.keyLabel)

        val midi = PartimentoSchemaEngine.exportMidi(inst)
        assertTrue(midi.size > 24)
        assertEquals("MThd", String(midi.sliceArray(0..3), Charsets.US_ASCII))

        val xml = PartimentoSchemaEngine.exportMusicXml(inst)
        assertTrue(xml.contains("<score-partwise"))
        assertFalse(xml.contains("<!ENTITY"))
    }
}
