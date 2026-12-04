package au.curatedtech.musictheorymaster.audio

import kotlin.math.abs
import kotlin.math.roundToInt

enum class WavBouncePreset(
    val id: String,
    val shortLabel: String,
    val title: String,
    val description: String,
) {
    CadenceProgression(
        id = "cadence",
        shortLabel = "Cadence",
        title = "I–vi–IV–V7–I Progression",
        description = "Warm 5-chord diatonic cadence bounced at studio 44.1 kHz 16-bit PCM.",
    ),
    SatbChorale(
        id = "satb",
        shortLabel = "SATB Chorale",
        title = "4-Part Baroque Chorale",
        description = "Balanced Soprano, Alto, Tenor & Bass counterpoint phrase in C Major.",
    ),
    JustVsTwelveTet(
        id = "temperament",
        shortLabel = "Just vs 12-TET",
        title = "5-Limit Just vs. 12-TET A/B",
        description = "Side-by-side comparison contrasting pure 5:4 beatless thirds with 12-TET.",
    ),
    HarmonicOvertones(
        id = "overtones",
        shortLabel = "Overtones",
        title = "C2 Harmonic Series (H1–H8)",
        description = "Rich additive spectrum stacking partials H1 through H8 on C2.",
    ),
}

/**
 * Pure-Kotlin 16-bit mono RIFF/WAVE PCM encoder with strict duration, byte-size, and peak-amplitude bounds.
 */
object SafeWavExporter {

    const val SAMPLE_RATE = 44_100
    const val CHANNELS = 1
    const val BITS_PER_SAMPLE = 16
    const val MAX_DURATION_SEC = 30
    const val MAX_SAMPLES = SAMPLE_RATE * MAX_DURATION_SEC
    const val MAX_WAV_BYTES = 3_145_728
    const val MAX_PEAK_SCALE = 0.92
    const val MAX_FILENAME_CHARS = 48

    private const val HEADER_BYTES = 44

    fun sanitizeExportFileName(raw: String): String {
        val noExt = raw
            .replace("..", "")
            .replace('/', '-')
            .replace('\\', '-')
            .trim()
            .let { if (it.lowercase().endsWith(".wav")) it.dropLast(4) else it }

        val stem = buildString {
            noExt.forEach { ch ->
                val code = ch.code
                val isBidi = code in 0x202A..0x202E || code in 0x2066..0x2069 || code == 0x200E || code == 0x200F
                if (!isBidi && (ch in 'a'..'z' || ch in 'A'..'Z' || ch in '0'..'9' || ch == '-' || ch == '_')) {
                    append(ch)
                } else if (ch == '.' || ch == ' ') {
                    append('-')
                }
            }
        }
            .replace(Regex("-+"), "-")
            .trim('-', '.')
            .take(MAX_FILENAME_CHARS - 4)
            .ifEmpty { "music-theory-clip" }

        return "$stem.wav"
    }

    fun encodePcm16ToWav(
        samples: ShortArray,
        sampleRate: Int = SAMPLE_RATE,
    ): Result<ByteArray> {
        if (samples.isEmpty()) {
            return Result.failure(IllegalArgumentException("Cannot export empty audio buffer."))
        }
        if (samples.size > MAX_SAMPLES) {
            return Result.failure(
                IllegalArgumentException("Audio clip exceeds $MAX_DURATION_SEC-second ($MAX_SAMPLES samples) limit."),
            )
        }
        val safeRate = sampleRate.coerceIn(8_000, 96_000)
        val dataBytesLong = samples.size.toLong() * 2L
        val totalBytesLong = HEADER_BYTES + dataBytesLong
        if (totalBytesLong > MAX_WAV_BYTES) {
            return Result.failure(
                IllegalArgumentException("WAV file size ($totalBytesLong B) exceeds ${MAX_WAV_BYTES / (1024 * 1024)} MB safety limit."),
            )
        }

        val peakCeiling = (32_767.0 * MAX_PEAK_SCALE).toInt()
        var maxAbs = 0
        for (s in samples) {
            val a = abs(s.toInt())
            if (a > maxAbs) maxAbs = a
        }
        val scale = if (maxAbs > peakCeiling && maxAbs > 0) {
            peakCeiling.toDouble() / maxAbs.toDouble()
        } else {
            1.0
        }

        val dataBytes = dataBytesLong.toInt()
        val out = ByteArray(HEADER_BYTES + dataBytes)

        // RIFF chunk descriptor
        writeAscii(out, 0, "RIFF")
        writeU32Le(out, 4, 36 + dataBytes)
        writeAscii(out, 8, "WAVE")

        // fmt sub-chunk (PCM)
        writeAscii(out, 12, "fmt ")
        writeU32Le(out, 16, 16)
        writeU16Le(out, 20, 1) // AudioFormat = 1 (PCM)
        writeU16Le(out, 22, CHANNELS)
        writeU32Le(out, 24, safeRate)
        val byteRate = safeRate * CHANNELS * (BITS_PER_SAMPLE / 8)
        writeU32Le(out, 28, byteRate)
        val blockAlign = CHANNELS * (BITS_PER_SAMPLE / 8)
        writeU16Le(out, 32, blockAlign)
        writeU16Le(out, 34, BITS_PER_SAMPLE)

        // data sub-chunk
        writeAscii(out, 36, "data")
        writeU32Le(out, 40, dataBytes)

        var offset = HEADER_BYTES
        for (s in samples) {
            val scaled = if (scale < 1.0) {
                (s.toDouble() * scale).roundToInt().coerceIn(-32_768, 32_767)
            } else {
                s.toInt()
            }
            out[offset++] = (scaled and 0xFF).toByte()
            out[offset++] = ((scaled ushr 8) and 0xFF).toByte()
        }
        return Result.success(out)
    }

    fun previewChords(preset: WavBouncePreset): List<List<Int>> = when (preset) {
        WavBouncePreset.CadenceProgression -> listOf(
            listOf(48, 60, 64, 67),
            listOf(45, 57, 60, 64),
            listOf(53, 57, 60, 65),
            listOf(43, 55, 59, 65),
            listOf(48, 60, 64, 67),
        )
        WavBouncePreset.SatbChorale -> listOf(
            listOf(48, 55, 64, 72),
            listOf(45, 57, 64, 72),
            listOf(41, 57, 65, 69),
            listOf(43, 55, 62, 71),
            listOf(48, 52, 60, 72),
        )
        WavBouncePreset.JustVsTwelveTet -> listOf(
            listOf(60, 64, 67),
            listOf(60, 64, 67),
        )
        WavBouncePreset.HarmonicOvertones -> listOf(
            listOf(36, 48, 55, 60, 64, 67, 70, 72),
        )
    }

    fun renderPresetToWav(
        preset: WavBouncePreset,
        voice: SynthVoice = SynthVoice.AcousticGrand,
        concertA4Hz: Double = PianoSynthesizer.DEFAULT_CONCERT_A4_HZ,
    ): Result<ByteArray> {
        val safeA4 = if (concertA4Hz.isFinite()) {
            PianoSynthesizer.clampConcertA4Hz(concertA4Hz)
        } else {
            PianoSynthesizer.DEFAULT_CONCERT_A4_HZ
        }
        val samples: ShortArray = when (preset) {
            WavBouncePreset.CadenceProgression,
            WavBouncePreset.SatbChorale -> PianoSynthesizer.synthesizeSequence(
                chords = previewChords(preset),
                stepDurationMs = 680,
                gapMs = 50,
                sampleRate = SAMPLE_RATE,
                voice = voice,
                concertA4Hz = safeA4,
            )
            WavBouncePreset.JustVsTwelveTet -> {
                val tetFreqs = TemperamentEngine.triadFrequenciesHz(60, minor = false, temperament = HistoricalTemperament.Equal12Tet, concertA4Hz = safeA4)
                val justFreqs = TemperamentEngine.triadFrequenciesHz(60, minor = false, temperament = HistoricalTemperament.JustIntonation5Limit, concertA4Hz = safeA4)
                val pcmA = PianoSynthesizer.synthesizeFrequencies(tetFreqs, durationMs = 1_300, sampleRate = SAMPLE_RATE, voice = voice)
                val gap = ShortArray(SAMPLE_RATE / 4)
                val pcmB = PianoSynthesizer.synthesizeFrequencies(justFreqs, durationMs = 1_450, sampleRate = SAMPLE_RATE, voice = voice)
                pcmA + gap + pcmB
            }
            WavBouncePreset.HarmonicOvertones -> {
                val partials = HarmonicSeriesEngine.computeSeries(36, safeA4, count = 8)
                PianoSynthesizer.synthesizeFrequencies(
                    frequenciesHz = partials.map { it.frequencyHz },
                    durationMs = 2_200,
                    arpeggioDelayMs = 140,
                    sampleRate = SAMPLE_RATE,
                    voice = voice,
                )
            }
        }
        return encodePcm16ToWav(samples, sampleRate = SAMPLE_RATE)
    }

    private fun writeAscii(dst: ByteArray, offset: Int, text: String) {
        for (i in text.indices) {
            dst[offset + i] = text[i].code.toByte()
        }
    }

    private fun writeU16Le(dst: ByteArray, offset: Int, value: Int) {
        dst[offset] = (value and 0xFF).toByte()
        dst[offset + 1] = ((value ushr 8) and 0xFF).toByte()
    }

    private fun writeU32Le(dst: ByteArray, offset: Int, value: Int) {
        dst[offset] = (value and 0xFF).toByte()
        dst[offset + 1] = ((value ushr 8) and 0xFF).toByte()
        dst[offset + 2] = ((value ushr 16) and 0xFF).toByte()
        dst[offset + 3] = ((value ushr 24) and 0xFF).toByte()
    }
}
