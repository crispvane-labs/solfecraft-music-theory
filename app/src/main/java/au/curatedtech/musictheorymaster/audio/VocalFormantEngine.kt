package au.curatedtech.musictheorymaster.audio

import kotlin.math.abs
import kotlin.math.ln
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sqrt

enum class VocalRegister(
    val id: String,
    val label: String,
    val shortLabel: String,
    val singerFormantHz: Double,
    val dbGainOverOrch: Double,
    val acousticNote: String,
) {
    ChoralBlend(
        id = "choral_blend",
        label = "Choral Blend (Low F3–F5)",
        shortLabel = "Choral Blend",
        singerFormantHz = 0.0,
        dbGainOverOrch = 0.0,
        acousticNote = "Unclustered upper formants and slightly lowered F2 help SATB voices fuse smoothly without harshness.",
    ),
    OperaticSquillo(
        id = "singer_formant",
        label = "Singer's Formant (3.0 kHz)",
        shortLabel = "3 kHz Squillo",
        singerFormantHz = 2950.0,
        dbGainOverOrch = 14.5,
        acousticNote = "Lowering the larynx clusters F3, F4, and F5 near 2.8–3.2 kHz (+14.5 dB peak) above an orchestra rolling off past 450 Hz.",
    ),
    BarbershopRing(
        id = "barbershop_ring",
        label = "Barbershop Overtone Ring",
        shortLabel = "Overtones Ring",
        singerFormantHz = 2620.0,
        dbGainOverOrch = 8.4,
        acousticNote = "Matched bright vowel formants lock pure 5th and 7th partials into constructive acoustic ring.",
    ),
}

enum class VocalVowelSpec(
    val id: String,
    val ipa: String,
    val label: String,
    val f1Hz: Double,
    val f2Hz: Double,
    val f3Hz: Double,
    val bw1Hz: Double,
    val bw2Hz: Double,
    val bw3Hz: Double,
    val choralGuidance: String,
) {
    AhOpen(
        id = "ah",
        ipa = "/ɑ/",
        label = "Ah (/ɑ/)",
        f1Hz = 730.0,
        f2Hz = 1090.0,
        f3Hz = 2440.0,
        bw1Hz = 70.0,
        bw2Hz = 95.0,
        bw3Hz = 130.0,
        choralGuidance = "Warm jaw drop keeps F1 open near 730 Hz; watch bright soprano high notes above F5.",
    ),
    EeBright(
        id = "ee",
        ipa = "/i/",
        label = "Ee (/i/)",
        f1Hz = 270.0,
        f2Hz = 2290.0,
        f3Hz = 3010.0,
        bw1Hz = 55.0,
        bw2Hz = 100.0,
        bw3Hz = 135.0,
        choralGuidance = "Wide F1–F2 separation yields maximum edge and brilliance; add subtle lip rounding to blend.",
    ),
    OoDark(
        id = "oo",
        ipa = "/u/",
        label = "Oo (/u/)",
        f1Hz = 300.0,
        f2Hz = 870.0,
        f3Hz = 2240.0,
        bw1Hz = 60.0,
        bw2Hz = 85.0,
        bw3Hz = 120.0,
        choralGuidance = "Low F1 and F2 foster effortless choral unison tuning across soprano and alto sections.",
    ),
    EhWarm(
        id = "eh",
        ipa = "/ɛ/",
        label = "Eh (/ɛ/)",
        f1Hz = 530.0,
        f2Hz = 1840.0,
        f3Hz = 2480.0,
        bw1Hz = 65.0,
        bw2Hz = 95.0,
        bw3Hz = 125.0,
        choralGuidance = "Balanced mid F1/F2 profile carries clear text intelligibility without straining upper resonance.",
    ),
    OhRound(
        id = "oh",
        ipa = "/ɔ/",
        label = "Oh (/ɔ/)",
        f1Hz = 570.0,
        f2Hz = 840.0,
        f3Hz = 2410.0,
        bw1Hz = 65.0,
        bw2Hz = 85.0,
        bw3Hz = 120.0,
        choralGuidance = "Close F1–F2 pocket rounds the core tone, ideal for warm homophonic cadences.",
    ),
}

data class VocalAcousticProfile(
    val vowel: VocalVowelSpec,
    val register: VocalRegister,
    val fundamentalHz: Double,
    val formantCurve40Bins: List<Double>,
    val orchestraEnvelope40Bins: List<Double>,
    val orchestraPeakBinIdx: Int,
    val singersFormantBinIdx: Int?,
    val singersFormantDbGain: Double,
    val auditionFrequenciesHz: List<Double>,
    val vowelChordHz: List<Double>,
    val vowelBrightnessRatio: Double,
    val acousticSummary: String,
)

data class VocalFormantQuizOption(
    val label: String,
    val vowel: VocalVowelSpec,
    val register: VocalRegister,
)

data class VocalFormantQuizQuestion(
    val index: Int,
    val total: Int,
    val prompt: String,
    val targetVowel: VocalVowelSpec,
    val targetRegister: VocalRegister,
    val fundamentalHz: Double,
    val options: List<VocalFormantQuizOption>,
    val correctIndex: Int,
    val acousticCue: String,
)

object VocalFormantEngine {
    const val MIN_HZ = 130.0
    const val MAX_HZ = 3600.0
    const val CURVE_BINS = 40
    const val ORCHESTRA_PEAK_HZ = 450.0

    val fundamentalChoices: List<Pair<String, Double>> = listOf(
        "C3 (130.8 Hz)" to 130.81,
        "G3 (196.0 Hz)" to 196.00,
        "A3 (220.0 Hz)" to 220.00,
        "D4 (293.66 Hz)" to 293.66,
        "G4 (392.0 Hz)" to 392.00,
    )

    fun binCenterHz(binIndex: Int): Double {
        val clamped = binIndex.coerceIn(0, CURVE_BINS - 1)
        val step = (MAX_HZ - MIN_HZ) / (CURVE_BINS - 1).toDouble()
        return MIN_HZ + clamped * step
    }

    fun nearestBinIndex(freqHz: Double): Int {
        val clamped = freqHz.coerceIn(MIN_HZ, MAX_HZ)
        val step = (MAX_HZ - MIN_HZ) / (CURVE_BINS - 1).toDouble()
        return ((clamped - MIN_HZ) / step).roundToInt().coerceIn(0, CURVE_BINS - 1)
    }

    private fun lorentzPeak(freqHz: Double, centerHz: Double, bandwidthHz: Double, amplitude: Double): Double {
        val halfBw = max(25.0, bandwidthHz)
        val norm = (freqHz - centerHz) / halfBw
        return amplitude / (1.0 + norm * norm)
    }

    fun analyzeProfile(
        vowel: VocalVowelSpec,
        register: VocalRegister,
        fundamentalHz: Double = 220.0,
    ): VocalAcousticProfile {
        val safeF0 = fundamentalHz.coerceIn(MIN_HZ, 523.25)
        val rawVocal = MutableList(CURVE_BINS) { 0.0 }
        val rawOrch = MutableList(CURVE_BINS) { 0.0 }

        for (i in 0 until CURVE_BINS) {
            val f = binCenterHz(i)
            val f1Term = lorentzPeak(f, vowel.f1Hz, vowel.bw1Hz * 1.8, 1.00)
            val f2Term = lorentzPeak(f, vowel.f2Hz, vowel.bw2Hz * 1.7, 0.72)
            val f3Amp = when (register) {
                VocalRegister.ChoralBlend -> 0.24
                VocalRegister.OperaticSquillo -> 0.56
                VocalRegister.BarbershopRing -> 0.44
            }
            val f3Term = lorentzPeak(f, vowel.f3Hz, vowel.bw3Hz * 1.5, f3Amp)
            val clusterTerm = if (register.singerFormantHz > 0.0) {
                val amp = if (register == VocalRegister.OperaticSquillo) 0.92 else 0.58
                lorentzPeak(f, register.singerFormantHz, 175.0, amp)
            } else {
                0.0
            }
            rawVocal[i] = f1Term + f2Term + f3Term + clusterTerm

            // Typical symphony orchestra spectrum peaks near 450 Hz and rolls off steeply above 1.2 kHz
            val orchLow = lorentzPeak(f, ORCHESTRA_PEAK_HZ, 310.0, 0.95)
            val orchRoll = 1.0 / (1.0 + (f / 980.0).pow(2.0))
            rawOrch[i] = max(0.03, (orchLow * 0.65) + (orchRoll * 0.35))
        }

        val maxV = rawVocal.maxOrNull()?.takeIf { it > 0.0 } ?: 1.0
        val maxO = rawOrch.maxOrNull()?.takeIf { it > 0.0 } ?: 1.0
        val vocalBins = rawVocal.map { (it / maxV).coerceIn(0.0, 1.0) }
        val orchBins = rawOrch.map { (it / maxO).coerceIn(0.0, 1.0) }

        val singersBin = register.singerFormantHz
            .takeIf { it > 0.0 }
            ?.let { nearestBinIndex(it) }

        val f2Ratio = (vowel.f2Hz / max(1.0, vowel.f1Hz))
        val clusterStackFreqs = buildList {
            add(safeF0)
            add(vowel.f1Hz.coerceIn(MIN_HZ, MAX_HZ))
            add(vowel.f2Hz.coerceIn(MIN_HZ, MAX_HZ))
            add(vowel.f3Hz.coerceIn(MIN_HZ, MAX_HZ))
            if (register.singerFormantHz > 0.0) {
                add(register.singerFormantHz.coerceIn(MIN_HZ, MAX_HZ))
            }
        }.distinct()

        // Warm 4-voice SATB chord centered cleanly on fundamentalHz
        val chordVoices = listOf(
            (safeF0 * 0.75).coerceIn(MIN_HZ, MAX_HZ),
            safeF0.coerceIn(MIN_HZ, MAX_HZ),
            (safeF0 * 1.25).coerceIn(MIN_HZ, MAX_HZ),
            (safeF0 * 1.50).coerceIn(MIN_HZ, MAX_HZ),
        )

        val summary = buildString {
            append("${vowel.label}: F1 ${vowel.f1Hz.roundToInt()} Hz • F2 ${vowel.f2Hz.roundToInt()} Hz • F3 ${vowel.f3Hz.roundToInt()} Hz")
            if (register.singerFormantHz > 0.0) {
                append(" | ${register.shortLabel} @ ${register.singerFormantHz.roundToInt()} Hz (+${register.dbGainOverOrch} dB)")
            } else {
                append(" | ${register.shortLabel} (no 3 kHz spike)")
            }
        }

        return VocalAcousticProfile(
            vowel = vowel,
            register = register,
            fundamentalHz = safeF0,
            formantCurve40Bins = vocalBins,
            orchestraEnvelope40Bins = orchBins,
            orchestraPeakBinIdx = nearestBinIndex(ORCHESTRA_PEAK_HZ),
            singersFormantBinIdx = singersBin,
            singersFormantDbGain = register.dbGainOverOrch,
            auditionFrequenciesHz = clusterStackFreqs,
            vowelChordHz = chordVoices,
            vowelBrightnessRatio = f2Ratio,
            acousticSummary = summary,
        )
    }

    fun buildQuizQuestions(seed: Int = 21): List<VocalFormantQuizQuestion> {
        val scenarios = listOf(
            Triple(VocalVowelSpec.EeBright, VocalRegister.OperaticSquillo, 293.66),
            Triple(VocalVowelSpec.OoDark, VocalRegister.ChoralBlend, 220.00),
            Triple(VocalVowelSpec.AhOpen, VocalRegister.OperaticSquillo, 196.00),
            Triple(VocalVowelSpec.OhRound, VocalRegister.ChoralBlend, 130.81),
            Triple(VocalVowelSpec.EhWarm, VocalRegister.BarbershopRing, 293.66),
            Triple(VocalVowelSpec.EeBright, VocalRegister.ChoralBlend, 392.00),
        )

        val optionPool = listOf(
            VocalFormantQuizOption("Ee (/i/) + 3 kHz Squillo", VocalVowelSpec.EeBright, VocalRegister.OperaticSquillo),
            VocalFormantQuizOption("Oo (/u/) + Choral Blend", VocalVowelSpec.OoDark, VocalRegister.ChoralBlend),
            VocalFormantQuizOption("Ah (/ɑ/) + 3 kHz Squillo", VocalVowelSpec.AhOpen, VocalRegister.OperaticSquillo),
            VocalFormantQuizOption("Oh (/ɔ/) + Choral Blend", VocalVowelSpec.OhRound, VocalRegister.ChoralBlend),
            VocalFormantQuizOption("Eh (/ɛ/) + Overtone Ring", VocalVowelSpec.EhWarm, VocalRegister.BarbershopRing),
            VocalFormantQuizOption("Ee (/i/) + Choral Blend", VocalVowelSpec.EeBright, VocalRegister.ChoralBlend),
        )

        return scenarios.mapIndexed { idx, (vowel, reg, f0) ->
            val correctOpt = optionPool.first { it.vowel == vowel && it.register == reg }
            val distractors = optionPool.filter { it != correctOpt }
            val rot = abs(seed + idx * 3) % distractors.size
            val pickedDistractors = (0 until 3).map { d -> distractors[(rot + d) % distractors.size] }
            val insertPos = abs(seed + idx) % 4
            val assembled = buildList {
                var di = 0
                for (slot in 0 until 4) {
                    if (slot == insertPos) {
                        add(correctOpt)
                    } else {
                        add(pickedDistractors[di++])
                    }
                }
            }
            val cue = buildString {
                append("Listen for F1 ${vowel.f1Hz.roundToInt()} Hz & F2 ${vowel.f2Hz.roundToInt()} Hz (${vowel.ipa})")
                if (reg.singerFormantHz > 0.0) {
                    append(" with a ${reg.shortLabel} resonance cluster at ${reg.singerFormantHz.roundToInt()} Hz.")
                } else {
                    append(" with warm Choral Blend damping above 2.5 kHz.")
                }
            }
            VocalFormantQuizQuestion(
                index = idx + 1,
                total = scenarios.size,
                prompt = "Identify the sung vowel resonance & acoustic register from its formant stack:",
                targetVowel = vowel,
                targetRegister = reg,
                fundamentalHz = f0,
                options = assembled,
                correctIndex = insertPos,
                acousticCue = cue,
            )
        }
    }
}
