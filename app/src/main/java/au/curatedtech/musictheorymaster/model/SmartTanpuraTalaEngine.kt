package au.curatedtech.musictheorymaster.model

/**
 * Pure-Kotlin Smart Tanpura (Sa-Pa & Sa-Ma Just Intonation) & Sam-Tracked Tala Engine.
 * Supports Pa-omitting ragas via 4:3 Sa-Ma drone ratios and highlights beat 1 (Sam)
 * plus Khali/Tali divisions for core North Indian rhythmic cycles.
 */

enum class TanpuraTuningMode(val label: String, val code: String, val ratios: List<Double>) {
    SaPa("Sa–Pa–Sa–Sa (3:2)", "Sa-Pa(3:2)", listOf(1.5, 1.0, 1.0, 0.5)),
    SaMa("Sa–Ma–Sa–Sa (4:3)", "Sa-Ma(4:3)", listOf(4.0 / 3.0, 1.0, 1.0, 0.5)),
}

data class SamTrackedTalaSpec(
    val id: String,
    val name: String,
    val matras: Int,
    val vibhagPattern: String,
    val khaliBeat: Int,
    val signatureCode: String,
) {
    fun beatMarkerFor(beatOneBased: Int): String {
        val b = ((beatOneBased - 1) % matras) + 1
        return when (b) {
            1 -> "Sam (×)"
            khaliBeat -> "Khali (0)"
            else -> "Beat $b"
        }
    }
}

object SmartTanpuraTalaEngine {

    val talas: List<SamTrackedTalaSpec> = listOf(
        SamTrackedTalaSpec("teental", "Teental", 16, "4+4+4+4", 9, "16m-Sam1"),
        SamTrackedTalaSpec("keherwa", "Keherwa", 8, "4+4", 5, "8m-Sam1"),
        SamTrackedTalaSpec("dadra", "Dadra", 6, "3+3", 4, "6m-Sam1"),
        SamTrackedTalaSpec("rupak", "Rupak", 7, "3+2+2", 1, "7m-Sam1"),
        SamTrackedTalaSpec("deepchandi", "Deepchandi", 14, "3+4+3+4", 8, "14m-Sam1"),
    )

    fun buildTanpuraFrequenciesHz(
        saHz: Double = 261.6256,
        mode: TanpuraTuningMode = TanpuraTuningMode.SaMa,
    ): List<Double> {
        val clampedSa = saHz.coerceIn(110.0, 523.25)
        return mode.ratios.map { ratio -> clampedSa * ratio }
    }
}
