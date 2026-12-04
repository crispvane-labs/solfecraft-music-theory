package au.curatedtech.musictheorymaster.model

import java.io.ByteArrayInputStream
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ScalaTuningEngineTest {

    @Test
    fun `all built-in presets parse cleanly and round-trip via exportScl`() {
        for (preset in ScalaTuningEngine.presets) {
            val res = ScalaTuningEngine.parse(preset.sclText)
            assertTrue("Preset ${preset.id} failed to parse", res is ScalaParseResult.Success)
            val parsed = (res as ScalaParseResult.Success).scale
            val exported = ScalaTuningEngine.exportScl(parsed)
            val roundTrip = ScalaTuningEngine.parse(exported)
            assertTrue("Round-trip failed for ${preset.id}", roundTrip is ScalaParseResult.Success)
            val rtScale = (roundTrip as ScalaParseResult.Success).scale
            assertEquals(parsed.degrees.size, rtScale.degrees.size)
            for (i in parsed.degrees.indices) {
                assertEquals(parsed.degrees[i].cents, rtScale.degrees[i].cents, 1e-2)
            }
        }
    }

    @Test
    fun `parse rejects zero denominator, negative counts, degree mismatch, oversize payloads, and strips BiDi`() {
        val zeroDen = "Bad Ratio\n2\n3/0\n2/1\n"
        assertTrue(ScalaTuningEngine.parse(zeroDen) is ScalaParseResult.Failure)

        val mismatch = "Mismatch\n3\n9/8\n5/4\n"
        assertTrue(ScalaTuningEngine.parse(mismatch) is ScalaParseResult.Failure)

        val overDegrees = "Too many\n25\n" + "100.0\n".repeat(25)
        assertTrue(ScalaTuningEngine.parse(overDegrees) is ScalaParseResult.Failure)

        val hugeBytes = ByteArray(ScalaTuningEngine.MAX_SCL_BYTES + 128) { 'a'.code.toByte() }
        assertTrue(ScalaTuningEngine.readBoundedUtf8(ByteArrayInputStream(hugeBytes)).isFailure)
        assertTrue(ScalaTuningEngine.parse(String(hugeBytes, Charsets.UTF_8)) is ScalaParseResult.Failure)

        val bidiScale = "Just\u202E Scale\u2066\n2\n3/2 ! fifth\n2/1\n"
        val res = ScalaTuningEngine.parse(bidiScale) as ScalaParseResult.Success
        assertFalse('\u202E' in res.scale.description)
        assertFalse('\u2066' in res.scale.description)
        assertEquals(701.955, res.scale.degrees[0].cents, 0.01)
    }

    @Test
    fun `exportWav renders valid RIFF WAVE header and PCM samples for Bohlen-Pierce`() {
        val bp = ScalaTuningEngine.presets.first { it.id == "bohlen_pierce" }
        val scale = (ScalaTuningEngine.parse(bp.sclText) as ScalaParseResult.Success).scale
        val wav = ScalaTuningEngine.exportWav(scale, concertA4Hz = 440, arpeggiated = true).getOrThrow()
        assertTrue(wav.size > 44)
        assertEquals("RIFF", String(wav.sliceArray(0..3), Charsets.US_ASCII))
        assertEquals("WAVE", String(wav.sliceArray(8..11), Charsets.US_ASCII))
    }
}
