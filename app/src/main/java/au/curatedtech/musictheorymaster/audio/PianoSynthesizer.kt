package au.curatedtech.musictheorymaster.audio

import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.math.tanh

enum class SynthVoice(
    val id: String,
    val label: String,
    val shortLabel: String,
    val tag: String,
    val description: String,
    val attackSec: Double,
    val decaySec: Double,
    val sustainLevel: Double,
    val releaseSec: Double,
    val harmonicAmplitudes: DoubleArray,
    val harmonicDecayRates: DoubleArray,
    val inharmonicity: Double,
    val tremoloHz: Double,
    val tremoloDepth: Double,
) {
    AcousticGrand(
        id = "grand",
        label = "Acoustic Grand",
        shortLabel = "Grand",
        tag = "Warm",
        description = "Concert grand piano with balanced overtones and natural decay",
        attackSec = 0.006,
        decaySec = 0.22,
        sustainLevel = 0.72,
        releaseSec = 0.032,
        harmonicAmplitudes = doubleArrayOf(1.0, 0.42, 0.20, 0.09, 0.04, 0.02),
        harmonicDecayRates = doubleArrayOf(2.8, 4.1, 5.6, 7.2, 9.0, 11.2),
        inharmonicity = 0.00025,
        tremoloHz = 0.0,
        tremoloDepth = 0.0,
    ),
    WarmRhodes(
        id = "rhodes",
        label = "Warm Rhodes EP",
        shortLabel = "Rhodes EP",
        tag = "Tremolo",
        description = "Warm electric tine piano with glassy bell attack and gentle tremolo",
        attackSec = 0.009,
        decaySec = 0.16,
        sustainLevel = 0.85,
        releaseSec = 0.045,
        harmonicAmplitudes = doubleArrayOf(1.0, 0.28, 0.05, 0.02, 0.14, 0.06),
        harmonicDecayRates = doubleArrayOf(1.8, 3.2, 6.5, 9.0, 14.0, 18.0),
        inharmonicity = 0.0,
        tremoloHz = 4.6,
        tremoloDepth = 0.14,
    ),
    NylonPluck(
        id = "nylon",
        label = "Nylon Pluck",
        shortLabel = "Nylon",
        tag = "Pluck",
        description = "Crisp acoustic nylon string pluck with bright transient and quick bloom",
        attackSec = 0.002,
        decaySec = 0.11,
        sustainLevel = 0.38,
        releaseSec = 0.028,
        harmonicAmplitudes = doubleArrayOf(1.0, 0.62, 0.34, 0.18, 0.08, 0.03),
        harmonicDecayRates = doubleArrayOf(4.2, 5.8, 8.2, 11.0, 14.5, 18.5),
        inharmonicity = 0.0,
        tremoloHz = 0.0,
        tremoloDepth = 0.0,
    );

    fun next(): SynthVoice = entries[(ordinal + 1) % entries.size]

    companion object {
        fun byId(id: String): SynthVoice =
            entries.firstOrNull { it.id == id } ?: AcousticGrand
    }
}

data class ExpressiveNoteEvent(
    val midiNotes: List<Int>,
    val durationMs: Int,
    val gapMs: Int = 20,
    val gainScale: Double = 1.0,
)

object PianoSynthesizer {

    const val DEFAULT_SAMPLE_RATE = 44_100
    const val MIN_MIDI_NOTE = 21
    const val MAX_MIDI_NOTE = 108
    const val MAX_CHORD_VOICES = 12
    const val MAX_SEQUENCE_STEPS = 64
    const val DEFAULT_CONCERT_A4_HZ = 440.0
    const val MIN_CONCERT_A4_HZ = 415.0
    const val MAX_CONCERT_A4_HZ = 444.0

    fun clampConcertA4Hz(concertA4Hz: Double): Double =
        concertA4Hz.coerceIn(MIN_CONCERT_A4_HZ, MAX_CONCERT_A4_HZ)

    fun midiToFrequency(
        midiNote: Int,
        concertA4Hz: Double = DEFAULT_CONCERT_A4_HZ,
    ): Double {
        val safeMidi = midiNote.coerceIn(0, 127)
        val safeA4 = clampConcertA4Hz(concertA4Hz)
        return safeA4 * 2.0.pow((safeMidi - 69) / 12.0)
    }

    private fun pianoVoiceSample(
        freq: Double,
        timeSec: Double,
        totalSec: Double,
        voice: SynthVoice,
    ): Double {
        if (timeSec <= 0.0 || timeSec >= totalSec) return 0.0

        val attackEnv = if (timeSec < voice.attackSec) {
            (timeSec / voice.attackSec).coerceIn(0.0, 1.0)
        } else {
            1.0
        }
        val decayElapsed = (timeSec - voice.attackSec).coerceAtLeast(0.0)
        val decaySustainEnv = voice.sustainLevel +
            (1.0 - voice.sustainLevel) * exp(-decayElapsed / voice.decaySec.coerceAtLeast(0.001))

        val remaining = totalSec - timeSec
        val releaseEnv = if (remaining < voice.releaseSec) {
            (remaining / voice.releaseSec).coerceIn(0.0, 1.0).pow(1.35)
        } else {
            1.0
        }

        val tremoloEnv = if (voice.tremoloDepth > 0.0 && voice.tremoloHz > 0.0) {
            1.0 - voice.tremoloDepth * (0.5 - 0.5 * cos(2.0 * PI * voice.tremoloHz * timeSec))
        } else {
            1.0
        }

        var sum = 0.0
        val count = min(voice.harmonicAmplitudes.size, voice.harmonicDecayRates.size)
        for (idx in 0 until count) {
            val harmonic = idx + 1
            val amp = voice.harmonicAmplitudes[idx]
            val decayRate = voice.harmonicDecayRates[idx]
            val stretchedFreq = freq * harmonic * sqrt(1.0 + voice.inharmonicity * harmonic * harmonic)
            val partial = sin(2.0 * PI * stretchedFreq * timeSec) * exp(-decayRate * timeSec)
            sum += amp * partial
        }
        return sum * attackEnv * decaySustainEnv * releaseEnv * tremoloEnv
    }

    fun synthesizeNote(
        midiNote: Int,
        durationMs: Int = 720,
        sampleRate: Int = DEFAULT_SAMPLE_RATE,
        voice: SynthVoice = SynthVoice.AcousticGrand,
        concertA4Hz: Double = DEFAULT_CONCERT_A4_HZ,
    ): ShortArray = synthesizeChord(
        midiNotes = listOf(midiNote),
        durationMs = durationMs,
        arpeggioDelayMs = 0,
        sampleRate = sampleRate,
        voice = voice,
        concertA4Hz = concertA4Hz,
    )

    fun synthesizeChord(
        midiNotes: List<Int>,
        durationMs: Int = 1100,
        arpeggioDelayMs: Int = 0,
        sampleRate: Int = DEFAULT_SAMPLE_RATE,
        voice: SynthVoice = SynthVoice.AcousticGrand,
        concertA4Hz: Double = DEFAULT_CONCERT_A4_HZ,
    ): ShortArray {
        if (midiNotes.isEmpty() || durationMs <= 0) return ShortArray(0)
        val safeNotes = midiNotes.take(MAX_CHORD_VOICES).map { it.coerceIn(MIN_MIDI_NOTE, MAX_MIDI_NOTE) }
        val freqs = safeNotes.map { midiToFrequency(it, concertA4Hz = concertA4Hz) }
        return synthesizeFrequencies(
            frequenciesHz = freqs,
            durationMs = durationMs,
            arpeggioDelayMs = arpeggioDelayMs,
            sampleRate = sampleRate,
            voice = voice,
        )
    }

    fun synthesizeFrequencies(
        frequenciesHz: List<Double>,
        durationMs: Int = 1400,
        arpeggioDelayMs: Int = 0,
        sampleRate: Int = DEFAULT_SAMPLE_RATE,
        voice: SynthVoice = SynthVoice.AcousticGrand,
    ): ShortArray {
        if (frequenciesHz.isEmpty() || durationMs <= 0) return ShortArray(0)
        val freqs = frequenciesHz
            .asSequence()
            .filter { it.isFinite() && it > 0.0 }
            .take(MAX_CHORD_VOICES)
            .map { it.coerceIn(20.0, 8_000.0) }
            .toList()
        if (freqs.isEmpty()) return ShortArray(0)
        val safeDurationMs = durationMs.coerceIn(10, 10_000)
        val safeArpDelayMs = arpeggioDelayMs.coerceIn(0, 1_000)
        val safeSampleRate = sampleRate.coerceIn(8_000, 96_000)
        val totalSamples = ((safeDurationMs.toLong() * safeSampleRate) / 1000L).toInt().coerceAtLeast(1)
        val delaySamples = ((safeArpDelayMs.toLong() * safeSampleRate) / 1000L).toInt().coerceAtLeast(0)
        val out = ShortArray(totalSamples)
        val gain = 0.85 / sqrt(freqs.size.toDouble())
        val totalSec = totalSamples.toDouble() / safeSampleRate

        for (i in 0 until totalSamples) {
            var mixed = 0.0
            for (v in freqs.indices) {
                val startSample = v * delaySamples
                if (i >= startSample) {
                    val voiceTimeSec = (i - startSample).toDouble() / safeSampleRate
                    val voiceDurationSec = (totalSamples - startSample).toDouble() / safeSampleRate
                    mixed += pianoVoiceSample(
                        freq = freqs[v],
                        timeSec = voiceTimeSec,
                        totalSec = min(totalSec, voiceDurationSec),
                        voice = voice,
                    )
                }
            }
            val limited = tanh(mixed * gain) * 29_000.0
            out[i] = limited.roundToInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        return out
    }

    fun synthesizeSequence(
        chords: List<List<Int>>,
        stepDurationMs: Int = 520,
        gapMs: Int = 35,
        sampleRate: Int = DEFAULT_SAMPLE_RATE,
        voice: SynthVoice = SynthVoice.AcousticGrand,
        concertA4Hz: Double = DEFAULT_CONCERT_A4_HZ,
    ): ShortArray {
        val nonEmpty = chords.filter { it.isNotEmpty() }.take(MAX_SEQUENCE_STEPS)
        if (nonEmpty.isEmpty() || stepDurationMs <= 0) return ShortArray(0)
        val safeStepMs = stepDurationMs.coerceIn(10, 5_000)
        val safeGapMs = gapMs.coerceIn(0, 1_000)
        val safeSampleRate = sampleRate.coerceIn(8_000, 96_000)
        val gapSamples = ((safeGapMs.toLong() * safeSampleRate) / 1000L).toInt().coerceAtLeast(0)
        val renderedSteps = nonEmpty.map { chord ->
            synthesizeChord(
                midiNotes = chord,
                durationMs = safeStepMs,
                arpeggioDelayMs = 0,
                sampleRate = safeSampleRate,
                voice = voice,
                concertA4Hz = concertA4Hz,
            )
        }
        val totalSize = renderedSteps.sumOf { it.size } + gapSamples * (renderedSteps.size - 1).coerceAtLeast(0)
        val out = ShortArray(totalSize)
        var cursor = 0
        renderedSteps.forEachIndexed { idx, stepPcm ->
            stepPcm.copyInto(out, destinationOffset = cursor)
            cursor += stepPcm.size
            if (idx < renderedSteps.lastIndex) {
                cursor += gapSamples
            }
        }
        return out
    }

    fun synthesizeExpressiveDemo(
        events: List<ExpressiveNoteEvent>,
        sampleRate: Int = DEFAULT_SAMPLE_RATE,
        voice: SynthVoice = SynthVoice.AcousticGrand,
        concertA4Hz: Double = DEFAULT_CONCERT_A4_HZ,
    ): ShortArray {
        val safeEvents = events.take(24)
        if (safeEvents.isEmpty()) return ShortArray(0)
        val safeSampleRate = sampleRate.coerceIn(8_000, 96_000)
        val safeA4 = clampConcertA4Hz(concertA4Hz)
        val segments = mutableListOf<ShortArray>()
        var totalSamples = 0
        for (idx in safeEvents.indices) {
            val ev = safeEvents[idx]
            val safeDurMs = ev.durationMs.coerceIn(30, 3_000)
            val safeGapMs = if (idx < safeEvents.lastIndex) ev.gapMs.coerceIn(0, 800) else 0
            val gapSamples = ((safeGapMs.toLong() * safeSampleRate) / 1000L).toInt().coerceAtLeast(0)
            val rendered = if (ev.midiNotes.isEmpty()) {
                val silentSamples = ((safeDurMs.toLong() * safeSampleRate) / 1000L).toInt().coerceAtLeast(1)
                ShortArray(silentSamples)
            } else {
                val gain = ev.gainScale.coerceIn(0.15, 1.35)
                val raw = synthesizeChord(
                    midiNotes = ev.midiNotes,
                    durationMs = safeDurMs,
                    arpeggioDelayMs = 0,
                    sampleRate = safeSampleRate,
                    voice = voice,
                    concertA4Hz = safeA4,
                )
                if (gain == 1.0) {
                    raw
                } else {
                    ShortArray(raw.size) { i ->
                        (raw[i] * gain).roundToInt()
                            .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                            .toShort()
                    }
                }
            }
            segments.add(rendered)
            totalSamples += rendered.size + gapSamples
            if (gapSamples > 0) {
                segments.add(ShortArray(gapSamples))
            }
        }
        val out = ShortArray(totalSamples)
        var cursor = 0
        for (seg in segments) {
            seg.copyInto(out, destinationOffset = cursor)
            cursor += seg.size
        }
        return out
    }

    fun synthesizeDroneLoop(
        rootMidi: Int,
        includeFifth: Boolean = true,
        concertA4Hz: Double = DEFAULT_CONCERT_A4_HZ,
        sampleRate: Int = DEFAULT_SAMPLE_RATE,
    ): ShortArray {
        val safeSampleRate = sampleRate.coerceIn(8_000, 96_000)
        val safeRoot = rootMidi.coerceIn(36, 72)
        val safeA4 = clampConcertA4Hz(concertA4Hz)
        val rootFreq = midiToFrequency(safeRoot, safeA4)
        val fifthFreq = midiToFrequency((safeRoot + 7).coerceIn(36, 84), safeA4)
        val octaveFreq = rootFreq * 2.0

        val loopSamples = (safeSampleRate * 2).coerceIn(8_000, 192_000)
        val fadeSamples = (safeSampleRate / 20).coerceAtMost(loopSamples / 4)
        val raw = DoubleArray(loopSamples + fadeSamples)

        for (i in raw.indices) {
            val t = i.toDouble() / safeSampleRate
            val fundamental = 0.65 * sin(2.0 * PI * rootFreq * t) +
                0.22 * sin(2.0 * PI * octaveFreq * t) +
                0.10 * sin(2.0 * PI * rootFreq * 3.0 * t)
            val fifthVoice = if (includeFifth) {
                0.34 * sin(2.0 * PI * fifthFreq * t) + 0.10 * sin(2.0 * PI * fifthFreq * 2.0 * t)
            } else {
                0.0
            }
            raw[i] = tanh((fundamental + fifthVoice) * 0.72) * 18_500.0
        }

        val out = ShortArray(loopSamples)
        for (i in 0 until loopSamples) {
            val blended = if (i < fadeSamples) {
                val alpha = i.toDouble() / fadeSamples.toDouble()
                alpha * raw[i] + (1.0 - alpha) * raw[loopSamples + i]
            } else {
                raw[i]
            }
            out[i] = blended.roundToInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        return out
    }

    fun synthesizeMetronomeClick(
        accent: Boolean,
        sampleRate: Int = DEFAULT_SAMPLE_RATE,
    ): ShortArray = synthesizeMetronomeClick(
        accent = if (accent) MetronomeBeatAccent.Primary else MetronomeBeatAccent.Regular,
        sampleRate = sampleRate,
    )

    fun synthesizeMetronomeClick(
        accent: MetronomeBeatAccent,
        sampleRate: Int = DEFAULT_SAMPLE_RATE,
    ): ShortArray {
        val durationMs = 32
        val totalSamples = ((durationMs.toLong() * sampleRate) / 1000L).toInt().coerceAtLeast(1)
        val out = ShortArray(totalSamples)
        val baseFreq = when (accent) {
            MetronomeBeatAccent.Primary -> 1320.0
            MetronomeBeatAccent.Secondary -> 1080.0
            MetronomeBeatAccent.Regular -> 880.0
        }
        val overtoneFreq = baseFreq * 2.0
        val attackSec = 0.001
        val releaseSec = 0.004
        val totalSec = totalSamples.toDouble() / sampleRate
        val amplitude = when (accent) {
            MetronomeBeatAccent.Primary -> 27_000.0
            MetronomeBeatAccent.Secondary -> 23_500.0
            MetronomeBeatAccent.Regular -> 20_000.0
        }

        for (i in 0 until totalSamples) {
            val t = i.toDouble() / sampleRate
            val remaining = totalSec - t
            val attackEnv = if (t < attackSec) t / attackSec else 1.0
            val releaseEnv = if (remaining < releaseSec) (remaining / releaseSec).coerceAtLeast(0.0) else 1.0
            val body = (sin(2.0 * PI * baseFreq * t) + 0.45 * sin(2.0 * PI * overtoneFreq * t)) *
                exp(-135.0 * t)
            val sample = tanh(body * 0.9) * amplitude * attackEnv * releaseEnv
            out[i] = sample.roundToInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        return out
    }

    fun synthesizePolyrhythmClick(
        isHighVoice: Boolean,
        sampleRate: Int = DEFAULT_SAMPLE_RATE,
    ): ShortArray {
        val safeRate = sampleRate.coerceIn(8_000, 96_000)
        val durationMs = if (isHighVoice) 36 else 44
        val totalSamples = ((durationMs.toLong() * safeRate) / 1000L).toInt().coerceAtLeast(1)
        val out = ShortArray(totalSamples)
        val baseFreq = if (isHighVoice) 1480.0 else 640.0
        val overtoneFreq = if (isHighVoice) 2680.0 else 1180.0
        val decayRate = if (isHighVoice) 145.0 else 108.0
        val amplitude = if (isHighVoice) 24_500.0 else 23_000.0
        val attackSec = 0.001
        val releaseSec = 0.005
        val totalSec = totalSamples.toDouble() / safeRate

        for (i in 0 until totalSamples) {
            val t = i.toDouble() / safeRate
            val remaining = totalSec - t
            val attackEnv = if (t < attackSec) t / attackSec else 1.0
            val releaseEnv = if (remaining < releaseSec) (remaining / releaseSec).coerceAtLeast(0.0) else 1.0
            val wave = (sin(2.0 * PI * baseFreq * t) + 0.48 * sin(2.0 * PI * overtoneFreq * t)) *
                exp(-decayRate * t)
            val sample = tanh(wave * 0.92) * amplitude * attackEnv * releaseEnv
            out[i] = sample.roundToInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        return out
    }

    fun synthesizePolyrhythmMixedPulse(
        playHigh: Boolean,
        playLow: Boolean,
        sampleRate: Int = DEFAULT_SAMPLE_RATE,
    ): ShortArray {
        if (!playHigh && !playLow) return ShortArray(0)
        if (playHigh && !playLow) return synthesizePolyrhythmClick(isHighVoice = true, sampleRate = sampleRate)
        if (!playHigh) return synthesizePolyrhythmClick(isHighVoice = false, sampleRate = sampleRate)
        val high = synthesizePolyrhythmClick(isHighVoice = true, sampleRate = sampleRate)
        val low = synthesizePolyrhythmClick(isHighVoice = false, sampleRate = sampleRate)
        val len = kotlin.math.max(high.size, low.size)
        return ShortArray(len) { idx ->
            val h = if (idx < high.size) high[idx].toInt() else 0
            val l = if (idx < low.size) low[idx].toInt() else 0
            ((h + l) * 0.68).roundToInt()
                .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                .toShort()
        }
    }

    fun synthesizeRhythmDictation(
        onsetSteps: List<Int>,
        totalSteps: Int,
        stepDurationMs: Int = 220,
        accentSteps: Set<Int> = setOf(0),
        includeMetronomePulse: Boolean = false,
        pulseIntervalSteps: Int = 2,
        sampleRate: Int = DEFAULT_SAMPLE_RATE,
    ): ShortArray {
        val safeRate = sampleRate.coerceIn(8_000, 96_000)
        val safeTotalSteps = totalSteps.coerceIn(1, 32)
        val safeStepMs = stepDurationMs.coerceIn(60, 600)
        val stepSamples = ((safeStepMs.toLong() * safeRate) / 1000L).toInt().coerceAtLeast(1)
        val totalSamples = (safeTotalSteps * stepSamples).coerceAtLeast(1)
        val mixed = IntArray(totalSamples)

        val accentClick = synthesizePolyrhythmClick(isHighVoice = true, sampleRate = safeRate)
        val grooveClick = synthesizeMetronomeClick(MetronomeBeatAccent.Primary, sampleRate = safeRate)
        val pulseClick = synthesizePolyrhythmClick(isHighVoice = false, sampleRate = safeRate)

        if (includeMetronomePulse) {
            val safePulse = pulseIntervalSteps.coerceIn(1, 8)
            var step = 0
            while (step < safeTotalSteps) {
                val baseOffset = step * stepSamples
                for (j in pulseClick.indices) {
                    val dst = baseOffset + j
                    if (dst < totalSamples) {
                        mixed[dst] += (pulseClick[j].toInt() * 0.52).roundToInt()
                    }
                }
                step += safePulse
            }
        }

        onsetSteps
            .filter { it in 0 until safeTotalSteps }
            .distinct()
            .forEach { step ->
                val click = if (step in accentSteps) accentClick else grooveClick
                val baseOffset = step * stepSamples
                for (j in click.indices) {
                    val dst = baseOffset + j
                    if (dst < totalSamples) {
                        mixed[dst] += (click[j].toInt() * 0.85).roundToInt()
                    }
                }
            }

        return ShortArray(totalSamples) { idx ->
            mixed[idx].coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
    }
}
