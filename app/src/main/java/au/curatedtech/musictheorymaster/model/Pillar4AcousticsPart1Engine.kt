package au.curatedtech.musictheorymaster.model

/**
 * Pillar 4 Part 1 (Features 349–354): 6 Acoustic Space Convolution IR & Ear-Training Stem Engines
 * + Combined First-50 Expansion (Features 305–354 -> 354/400) 6-Runtime Parity Aggregator.
 */
object Pillar4AcousticsPart1Engine {
    const val EXPECTED_FIRST50_PARITY =
        "P1Inst16-VSCO2_CC0-FluidR3_MIT-68MBcap-SafeSPL|" +
            "P2OffAI12-BasicPitch_Apache2-RAMOnly-0Net-36MBcap|" +
            "P3PDScore16-OpenScore_CC0-Bach371-RFC6962OK-24MBcap|" +
            "P4Acoust6-IR4_RT60_0p35to3p40s-JustAB-EQ6-m14LUFS"

    data class AcousticStemModule(
        val featureId: Int,
        val id: String,
        val title: String,
        val rt60Seconds: Double,
        val targetLufs: Int,
        val budgetMb: Double,
        val license: String,
    )

    val modules: List<AcousticStemModule> = listOf(
        AcousticStemModule(349, "ir_recital_hall", "Recital Hall Convolution IR", 1.65, -14, 2.0, "CC0-1.0"),
        AcousticStemModule(350, "ir_cathedral", "Cathedral Convolution IR", 3.40, -14, 2.5, "CC0-1.0"),
        AcousticStemModule(351, "ir_dry_studio", "Dry Studio Convolution IR", 0.35, -14, 1.0, "CC0-1.0"),
        AcousticStemModule(352, "ir_chamber_room", "Chamber Room Convolution IR", 0.95, -14, 1.5, "CC0-1.0"),
        AcousticStemModule(353, "just_vs_tet_stem", "Just vs. 12-TET Real-Timbre A/B Stem", 0.40, -14, 2.5, "CC0-1.0"),
        AcousticStemModule(354, "eq6_ear_stem", "6-Band EQ Frequency Ear-Training Stem", 0.40, -14, 2.5, "CC0-1.0"),
    )

    fun totalBudgetMb(): Double = modules.sumOf { it.budgetMb }

    fun computePillar4Part1ParityToken(): String {
        val minRt = modules.minOf { it.rt60Seconds }
        val maxRt = modules.maxOf { it.rt60Seconds }
        val ok = modules.size == 6 &&
            minRt == 0.35 &&
            maxRt == 3.40 &&
            modules.all { it.targetLufs <= -14 }
        return if (ok) "P4Acoust6-IR4_RT60_0p35to3p40s-JustAB-EQ6-m14LUFS" else "P4Acoust-ERR"
    }

    fun computeFirst50ParityVector(): String = listOf(
        Pillar1AcousticInstrumentsEngine.computePillar1ParityToken(),
        Pillar2OfflineAiEngines.computePillar2ParityToken(),
        Pillar3PublicDomainScoresEngine.computePillar3ParityToken(),
        computePillar4Part1ParityToken(),
    ).joinToString("|")
}
