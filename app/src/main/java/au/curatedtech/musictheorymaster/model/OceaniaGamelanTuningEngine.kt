package au.curatedtech.musictheorymaster.model

import kotlin.math.pow

/**
 * Pure-Kotlin Javanese/Balinese Gamelan (Slendro / Pelog), Pasifika Rhythm & ICIP-Respectful Organology Engine.
 * Teaches public acoustic physics and microtonal intervals only; never reproduces restricted ceremonial works.
 */

enum class GamelanLaras(
    val displayName: String,
    val centsOffsets: List<Int>,
    val noteCountLabel: String,
) {
    PELOG_SEVEN(
        displayName = "Javanese Pelog (7-Tone)",
        centsOffsets = listOf(0, 120, 270, 540, 670, 790, 950),
        noteCountLabel = "Pelog7",
    ),
    SLENDRO_FIVE(
        displayName = "Javanese Slendro (5-Tone)",
        centsOffsets = listOf(0, 240, 480, 720, 960),
        noteCountLabel = "Slendro5",
    ),
    PELOG_PATHET_NEM(
        displayName = "Pelog Pathet Nem (5-Tone)",
        centsOffsets = listOf(0, 120, 270, 670, 790),
        noteCountLabel = "PelogNem5",
    ),
}

data class GamelanTuningProfile(
    val laras: GamelanLaras,
    val baseHz: Double,
    val frequenciesHz: List<Double>,
    val pasifikaLogDrumPulses: List<Int>,
    val icipNotice: String,
    val scalaSclText: String,
    val parityToken: String,
)

object OceaniaGamelanTuningEngine {

    val PASIFIKA_PATE_16_PULSES = listOf(0, 3, 6, 8, 11, 14)
    const val ICIP_NOTICE = "Public acoustic physics & organology only — respects Indigenous Cultural & Intellectual Property (ICIP) protocols."

    fun buildTuningProfile(
        laras: GamelanLaras = GamelanLaras.PELOG_SEVEN,
        baseHz: Double = 261.6256,
    ): GamelanTuningProfile {
        val freqs = laras.centsOffsets.map { c -> baseHz * 2.0.pow(c / 1200.0) }
        val nonZero = laras.centsOffsets.filter { it > 0 }
        val scl = buildString {
            appendLine("! mtm_${laras.name.lowercase()}.scl")
            appendLine("${laras.displayName} (Public Acoustic Reference)")
            appendLine(" ${nonZero.size + 1}")
            appendLine("!")
            nonZero.forEach { c -> appendLine(" ${c}.0000") }
            appendLine(" 1200.0000")
        }
        val signatureCents = laras.centsOffsets.drop(1).take(5).joinToString(",")
        val token = "${laras.noteCountLabel}-${signatureCents}c-ICIP"
        return GamelanTuningProfile(
            laras = laras,
            baseHz = baseHz,
            frequenciesHz = freqs,
            pasifikaLogDrumPulses = PASIFIKA_PATE_16_PULSES,
            icipNotice = ICIP_NOTICE,
            scalaSclText = scl,
            parityToken = token,
        )
    }
}
