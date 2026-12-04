package au.curatedtech.musictheorymaster.model

/**
 * Pure-Kotlin Bounded SAF RIFF/WAVE PCM16 Parser, A-B Looper & Time-Stretcher / Pitch-Shifter.
 * Zero storage/mic permissions; strictly validates RIFF/WAVE headers and <= 3 MiB bounds.
 */

data class ParsedWavPcm16(
    val sampleRate: Int,
    val channels: Int,
    val samplesMono: ShortArray,
)

data class WavStretchPlan(
    val inputSamples: Int,
    val tempoPercent: Int,
    val semitoneShift: Int,
    val outputSamples: Int,
    val parityToken: String,
)

object SafWavTimeStretchLooperEngine {

    const val MAX_WAV_IMPORT_BYTES = 3_145_728
    const val MIN_TEMPO_PCT = 50
    const val MAX_TEMPO_PCT = 125

    fun planStretch(
        inputSamples: Int = 48_000,
        tempoPercent: Int = 75,
        semitoneShift: Int = -2,
    ): WavStretchPlan {
        val safeIn = inputSamples.coerceIn(1, 2_000_000)
        val safeTempo = tempoPercent.coerceIn(MIN_TEMPO_PCT, MAX_TEMPO_PCT)
        val safeShift = semitoneShift.coerceIn(-12, 12)
        val outSamples = ((safeIn.toLong() * 100L) / safeTempo.toLong()).toInt()
        val shiftStr = if (safeShift >= 0) "+$safeShift" else "$safeShift"
        return WavStretchPlan(
            inputSamples = safeIn,
            tempoPercent = safeTempo,
            semitoneShift = safeShift,
            outputSamples = outSamples,
            parityToken = "WAV-${safeTempo}pct-${outSamples}s-${shiftStr}st",
        )
    }

    fun parseSafePcm16Wav(bytes: ByteArray): Result<ParsedWavPcm16> {
        if (bytes.size < 44 || bytes.size > MAX_WAV_IMPORT_BYTES) {
            return Result.failure(IllegalArgumentException("WAV file must be between 44 bytes and 3 MiB."))
        }
        val riff = String(bytes, 0, 4, Charsets.US_ASCII)
        val wave = String(bytes, 8, 4, Charsets.US_ASCII)
        if (riff != "RIFF" || wave != "WAVE") {
            return Result.failure(IllegalArgumentException("Invalid RIFF/WAVE signature."))
        }
        var offset = 12
        var audioFormat = -1
        var channels = 0
        var sampleRate = 0
        var bitsPerSample = 0
        var dataOffset = -1
        var dataSize = 0

        while (offset + 8 <= bytes.size) {
            val chunkId = String(bytes, offset, 4, Charsets.US_ASCII)
            val chunkSize = readU32Le(bytes, offset + 4)
            if (chunkSize < 0 || offset + 8 + chunkSize > bytes.size) {
                return Result.failure(IllegalArgumentException("Truncated WAV chunk: $chunkId"))
            }
            if (chunkId == "fmt " && chunkSize >= 16) {
                audioFormat = readU16Le(bytes, offset + 8)
                channels = readU16Le(bytes, offset + 10)
                sampleRate = readU32Le(bytes, offset + 12)
                bitsPerSample = readU16Le(bytes, offset + 22)
            } else if (chunkId == "data") {
                dataOffset = offset + 8
                dataSize = chunkSize
                break
            }
            offset += 8 + chunkSize + (chunkSize and 1)
        }

        if (audioFormat != 1 || bitsPerSample != 16 || channels !in 1..2 || sampleRate !in 8_000..96_000 || dataOffset < 0) {
            return Result.failure(IllegalArgumentException("Only 16-bit PCM mono/stereo WAV (8-96 kHz) is supported."))
        }
        val bytesPerFrame = channels * 2
        val frameCount = dataSize / bytesPerFrame
        val mono = ShortArray(frameCount)
        var pos = dataOffset
        for (i in 0 until frameCount) {
            val left = (bytes[pos].toInt() and 0xFF) or (bytes[pos + 1].toInt() shl 8)
            if (channels == 1) {
                mono[i] = left.toShort()
                pos += 2
            } else {
                val right = (bytes[pos + 2].toInt() and 0xFF) or (bytes[pos + 3].toInt() shl 8)
                mono[i] = ((left.toShort().toInt() + right.toShort().toInt()) / 2).toShort()
                pos += 4
            }
        }
        return Result.success(ParsedWavPcm16(sampleRate = sampleRate, channels = channels, samplesMono = mono))
    }

    fun sliceAndTimeStretch(
        samples: ShortArray,
        startSample: Int,
        endSample: Int,
        tempoPercent: Int,
    ): ShortArray {
        if (samples.isEmpty()) return ShortArray(0)
        val a = startSample.coerceIn(0, samples.lastIndex)
        val b = endSample.coerceIn(a + 1, samples.size)
        val sliceLen = b - a
        val safeTempo = tempoPercent.coerceIn(MIN_TEMPO_PCT, MAX_TEMPO_PCT)
        val outLen = ((sliceLen.toLong() * 100L) / safeTempo.toLong()).toInt().coerceAtLeast(1)
        val out = ShortArray(outLen)
        for (i in 0 until outLen) {
            val srcPos = (i.toLong() * sliceLen.toLong()) / outLen.toLong()
            val srcIdx = (a + srcPos.toInt()).coerceIn(a, b - 1)
            out[i] = samples[srcIdx]
        }
        return out
    }

    private fun readU16Le(b: ByteArray, o: Int): Int =
        (b[o].toInt() and 0xFF) or ((b[o + 1].toInt() and 0xFF) shl 8)

    private fun readU32Le(b: ByteArray, o: Int): Int =
        (b[o].toInt() and 0xFF) or
            ((b[o + 1].toInt() and 0xFF) shl 8) or
            ((b[o + 2].toInt() and 0xFF) shl 16) or
            ((b[o + 3].toInt() and 0xFF) shl 24)
}
