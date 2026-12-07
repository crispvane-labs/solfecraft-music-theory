package au.curatedtech.musictheorymaster.model

/**
 * Pillar 4 Part 2 (Features 355–360): 6 Real-Timbre Dictation, World Groove & Safe-SPL Calibration Stems.
 */
object Pillar4AcousticsPart2Engine {
    const val PILLAR4_PART2_BUDGET_MB = 8.0

    data class GrooveStemSpec(
        val featureId: Int,
        val id: String,
        val title: String,
        val meter: String,
        val targetLufs: Int,
        val budgetMb: Double,
        val license: String,
    )

    val stems: List<GrooveStemSpec> = listOf(
        GrooveStemSpec(355, "timbre_interval_bank", "Multi-Timbre Interval Dictation Bank", "Free", -14, 1.5, "CC0-1.0"),
        GrooveStemSpec(356, "timbre_chord_inv_bank", "Multi-Timbre Chord & Inversion Bank", "Free", -14, 1.5, "CC0-1.0"),
        GrooveStemSpec(357, "afrocuban_clave_stem", "Afro-Cuban 3-2/2-3 Clave Polyrhythm Stem", "4/4", -14, 1.5, "CC0-1.0"),
        GrooveStemSpec(358, "balkan_aksak_stem", "Balkan 7/8 & 9/8 Aksak Groove Stem", "7/8+9/8", -14, 1.5, "CC0-1.0"),
        GrooveStemSpec(359, "carnatic_tala_stem", "Carnatic Adi & Rupaka Tala Stem", "8/4+3/4", -14, 1.0, "CC0-1.0"),
        GrooveStemSpec(360, "safe_spl_cal_ref", "Safe-SPL Calibrated Hearing-Check Reference", "Calib", -14, 1.0, "CC0-1.0"),
    )

    fun totalBudgetMb(): Double = stems.sumOf { it.budgetMb }

    fun computeParityToken(): String =
        if (stems.size == 6 && totalBudgetMb() <= PILLAR4_PART2_BUDGET_MB + 0.001 && stems.all { it.targetLufs <= -14 }) {
            "P4Part2_6-TimbreGrooveSPL-8MBcap-m14LUFS"
        } else {
            "P4Part2-ERR"
        }
}
