package au.curatedtech.musictheorymaster.audio

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs

class SafeWavExporterTest {

    private fun readLe32(bytes: ByteArray, offset: Int): Int =
        (bytes[offset].toInt() and 0xFF) or
            ((bytes[offset + 1].toInt() and 0xFF) shl 8) or
            ((bytes[offset + 2].toInt() and 0xFF) shl 16) or
            ((bytes[offset + 3].toInt() and 0xFF) shl 24)

    @Test
    fun encodesValidRiffWaveHeaderAppliesPeakCeilingAndRejectsOversizedArrays() {
        val hotSamples = ShortArray(1_000) { i ->
            if (i % 2 == 0) Short.MAX_VALUE else Short.MIN_VALUE
        }
        val encoded = SafeWavExporter.encodePcm16ToWav(hotSamples, sampleRate = 44_100).getOrThrow()
        assertEquals(44 + hotSamples.size * 2, encoded.size)
        assertEquals("RIFF", String(encoded.copyOfRange(0, 4), Charsets.US_ASCII))
        assertEquals("WAVE", String(encoded.copyOfRange(8, 12), Charsets.US_ASCII))
        assertEquals("fmt ", String(encoded.copyOfRange(12, 16), Charsets.US_ASCII))
        assertEquals("data", String(encoded.copyOfRange(36, 40), Charsets.US_ASCII))
        assertEquals(encoded.size - 8, readLe32(encoded, 4))
        assertEquals(hotSamples.size * 2, readLe32(encoded, 40))

        // Verify peak limiter caps hot full-scale samples <= 30,200
        var maxDecoded = 0
        for (idx in 0 until hotSamples.size) {
            val pos = 44 + idx * 2
            val lo = encoded[pos].toInt() and 0xFF
            val hi = encoded[pos + 1].toInt()
            val sample = (hi shl 8) or lo
            maxDecoded = maxOf(maxDecoded, abs(sample))
        }
        assertTrue("Expected normalized peak <= 30200, was $maxDecoded", maxDecoded <= 30_200)

        // Rejects empty and oversized arrays
        assertTrue(SafeWavExporter.encodePcm16ToWav(ShortArray(0)).isFailure)
        val tooMany = ShortArray(SafeWavExporter.MAX_SAMPLES + 1)
        assertTrue(SafeWavExporter.encodePcm16ToWav(tooMany).isFailure)
    }

    @Test
    fun rendersAllFourStudioPresetsAndSanitizesUnsafeFilenames() {
        WavBouncePreset.entries.forEach { preset ->
            val wav = SafeWavExporter.renderPresetToWav(preset, SynthVoice.AcousticGrand, 440.0).getOrThrow()
            assertTrue(wav.size in 40_000..SafeWavExporter.MAX_WAV_BYTES)
            assertEquals("RIFF", String(wav.copyOfRange(0, 4), Charsets.US_ASCII))
            assertEquals("WAVE", String(wav.copyOfRange(8, 12), Charsets.US_ASCII))
        }

        val cleanName = SafeWavExporter.sanitizeExportFileName("../../evil\u0000\u202E.sh")
        assertTrue(cleanName.endsWith(".wav"))
        assertFalse(cleanName.contains("..") || cleanName.contains('/') || cleanName.contains('\\') || cleanName.contains('\u0000'))
        assertTrue(cleanName.length <= SafeWavExporter.MAX_FILENAME_CHARS)
    }
}
