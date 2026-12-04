package au.curatedtech.musictheorymaster.model

import au.curatedtech.musictheorymaster.audio.PianoSynthesizer
import au.curatedtech.musictheorymaster.audio.SafeWavExporter
import au.curatedtech.musictheorymaster.audio.SynthVoice
import kotlin.math.log2
import kotlin.math.pow
import kotlin.math.roundToInt

enum class EdoSystem(
    val divisions: Int,
    val label: String,
    val stepSizeCentsLabel: String,
    val temperamentNote: String,
) {
    Edo12(
        divisions = 12,
        label = "12-EDO",
        stepSizeCentsLabel = "100.0¢/step",
        temperamentNote = "Standard Western 12-tone equal temperament (~+13.7¢ major third, sharp 7th).",
    ),
    Edo19(
        divisions = 19,
        label = "19-EDO",
        stepSizeCentsLabel = "63.2¢/step",
        temperamentNote = "Strong meantone temperament with flat minor 3rds and darker 5ths (~-7.2¢).",
    ),
    Edo22(
        divisions = 22,
        label = "22-EDO",
        stepSizeCentsLabel = "54.5¢/step",
        temperamentNote = "Porcupine/superpythagorean tuning balancing crisp 5-limit and 7-limit intervals.",
    ),
    Edo24(
        divisions = 24,
        label = "24-EDO",
        stepSizeCentsLabel = "50.0¢/step",
        temperamentNote = "Standard Arabic quarter-tone system introducing neutral 3rds (350¢) & 7ths.",
    ),
    Edo31(
        divisions = 31,
        label = "31-EDO",
        stepSizeCentsLabel = "38.7¢/step",
        temperamentNote = "Huygens' classic meantone EDO: near-pure 5:4 thirds (~+0.8¢) and great 7:4 septimals (~+0.9¢).",
    ),
    Edo53(
        divisions = 53,
        label = "53-EDO",
        stepSizeCentsLabel = "22.6¢/step",
        temperamentNote = "Turkish makam & Mercator comma system with ultra-pure 3:2 fifths (~-0.1¢).",
    ),
}

data class EdoScalePreset(
    val id: String,
    val edo: EdoSystem,
    val name: String,
    val steps: List<Int>,
    val description: String,
)

data class EdoIntervalErrorRow(
    val intervalName: String,
    val justRatioLabel: String,
    val justCents: Double,
    val nearestStep: Int,
    val edoCents: Double,
    val errorCents: Double,
)

object MicrotonalEdoEngine {

    const val MIN_EDO = 5
    const val MAX_EDO = 72
    const val MIN_BASE_HZ = 110.0
    const val MAX_BASE_HZ = 880.0
    const val MIN_FREQ_HZ = 27.5
    const val MAX_FREQ_HZ = 4186.0

    private data class JustTarget(val name: String, val ratioLabel: String, val ratio: Double)

    private val justTargets = listOf(
        JustTarget("Major 3rd", "5:4", 5.0 / 4.0),
        JustTarget("Minor 3rd", "6:5", 6.0 / 5.0),
        JustTarget("Perfect 5th", "3:2", 3.0 / 2.0),
        JustTarget("Harmonic 7th", "7:4", 7.0 / 4.0),
    )

    val presets: List<EdoScalePreset> = listOf(
        EdoScalePreset(
            id = "31_meantone",
            edo = EdoSystem.Edo31,
            name = "31-EDO Meantone Diatonic",
            steps = listOf(0, 5, 10, 13, 18, 23, 28, 31),
            description = "Quarter-comma meantone scale with velvety 5:4 major thirds and clear diesis steps.",
        ),
        EdoScalePreset(
            id = "31_septimal",
            edo = EdoSystem.Edo31,
            name = "31-EDO Huygens Septimal",
            steps = listOf(0, 5, 10, 13, 18, 25, 28, 31),
            description = "Adds step 25 (967.7¢) capturing the resonant 7:4 harmonic seventh within 1 cent.",
        ),
        EdoScalePreset(
            id = "24_bayati",
            edo = EdoSystem.Edo24,
            name = "24-EDO Quarter-Tone Bayati",
            steps = listOf(0, 3, 6, 10, 14, 16, 20, 24),
            description = "Classic half-flat neutral second (150¢) above tonic in 24-EDO.",
        ),
        EdoScalePreset(
            id = "24_rast",
            edo = EdoSystem.Edo24,
            name = "24-EDO Neutral Rast",
            steps = listOf(0, 4, 7, 10, 14, 18, 21, 24),
            description = "Features characteristic 350¢ neutral third and 1050¢ neutral leading seventh.",
        ),
        EdoScalePreset(
            id = "19_meantone",
            edo = EdoSystem.Edo19,
            name = "19-EDO Meantone Major",
            steps = listOf(0, 3, 6, 8, 11, 14, 17, 19),
            description = "Warm 19-tone diatonic where C# and Db occupy distinct enharmonic steps.",
        ),
        EdoScalePreset(
            id = "22_porcupine",
            edo = EdoSystem.Edo22,
            name = "22-EDO Porcupine Heptatonic",
            steps = listOf(0, 4, 7, 11, 14, 18, 22),
            description = "Symmetric xen-scale built cleanly from 4-step generators in 22-EDO.",
        ),
        EdoScalePreset(
            id = "53_holder",
            edo = EdoSystem.Edo53,
            name = "53-EDO Pythagorean / Holder",
            steps = listOf(0, 9, 17, 22, 31, 40, 49, 53),
            description = "Pure-fifth diatonic tracking syntonic vs Pythagorean comma differences.",
        ),
        EdoScalePreset(
            id = "12_major",
            edo = EdoSystem.Edo12,
            name = "12-EDO Reference Major",
            steps = listOf(0, 2, 4, 5, 7, 9, 11, 12),
            description = "Baseline 12-tone equal temperament for direct A/B xenharmonic listening.",
        ),
    )

    fun presetsFor(edo: EdoSystem): List<EdoScalePreset> =
        presets.filter { it.edo == edo }.ifEmpty { listOf(presets.first()) }

    fun safeConcertA4Hz(concertA4Hz: Int): Int = concertA4Hz.coerceIn(415, 466)

    fun baseC4HzForConcertA4(concertA4Hz: Int): Double {
        val safeA4 = safeConcertA4Hz(concertA4Hz).toDouble()
        return (safeA4 * 2.0.pow(-9.0 / 12.0)).coerceIn(MIN_BASE_HZ, MAX_BASE_HZ)
    }

    fun stepCents(edo: Int, step: Int): Double {
        if (edo <= 0) return 0.0
        val safeEdo = edo.coerceIn(MIN_EDO, MAX_EDO)
        val raw = (step.toDouble() * 1200.0) / safeEdo.toDouble()
        return if (raw.isFinite()) raw else 0.0
    }

    fun stepFrequencyHz(
        baseHz: Double,
        edo: Int,
        step: Int,
    ): Double {
        val safeBase = if (baseHz.isFinite()) baseHz.coerceIn(MIN_BASE_HZ, MAX_BASE_HZ) else 261.625565
        val safeEdo = if (edo <= 0) 12 else edo.coerceIn(MIN_EDO, MAX_EDO)
        val raw = safeBase * 2.0.pow(step.toDouble() / safeEdo.toDouble())
        return if (raw.isFinite()) raw.coerceIn(MIN_FREQ_HZ, MAX_FREQ_HZ) else 261.625565
    }

    fun analyzeEdoApproximations(edo: Int): List<EdoIntervalErrorRow> {
        val safeEdo = if (edo <= 0) 12 else edo.coerceIn(MIN_EDO, MAX_EDO)
        return justTargets.map { target ->
            val justCents = 1200.0 * log2(target.ratio)
            val nearestStep = ((justCents / 1200.0) * safeEdo.toDouble()).roundToInt().coerceIn(0, safeEdo)
            val edoCents = stepCents(safeEdo, nearestStep)
            val error = edoCents - justCents
            EdoIntervalErrorRow(
                intervalName = target.name,
                justRatioLabel = target.ratioLabel,
                justCents = justCents,
                nearestStep = nearestStep,
                edoCents = edoCents,
                errorCents = error,
            )
        }
    }

    fun scaleFrequenciesHz(
        preset: EdoScalePreset,
        concertA4Hz: Int = 440,
    ): List<Double> {
        val c4 = baseC4HzForConcertA4(concertA4Hz)
        return preset.steps.map { step ->
            stepFrequencyHz(c4, preset.edo.divisions, step)
        }
    }

    fun triadChordFrequenciesHz(
        preset: EdoScalePreset,
        concertA4Hz: Int = 440,
    ): List<Double> {
        val scale = scaleFrequenciesHz(preset, concertA4Hz)
        return listOfNotNull(
            scale.getOrNull(0),
            scale.getOrNull(2),
            scale.getOrNull(4),
            scale.getOrNull(scale.lastIndex),
        ).distinct()
    }

    fun exportWav(
        frequenciesHz: List<Double>,
        arpeggiated: Boolean = true,
    ): Result<ByteArray> {
        val cleanFreqs = frequenciesHz.filter { it.isFinite() && it in MIN_FREQ_HZ..MAX_FREQ_HZ }
        if (cleanFreqs.isEmpty()) {
            return Result.failure(IllegalArgumentException("No valid microtonal frequencies to synthesize."))
        }
        val pcm = PianoSynthesizer.synthesizeFrequencies(
            frequenciesHz = cleanFreqs.take(16),
            durationMs = if (arpeggiated) 1_650 else 1_250,
            arpeggioDelayMs = if (arpeggiated) 160 else 0,
            sampleRate = SafeWavExporter.SAMPLE_RATE,
            voice = SynthVoice.AcousticGrand,
        )
        return SafeWavExporter.encodePcm16ToWav(pcm, SafeWavExporter.SAMPLE_RATE)
    }
}
