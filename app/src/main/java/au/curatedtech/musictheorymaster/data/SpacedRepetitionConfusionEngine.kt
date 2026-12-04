package au.curatedtech.musictheorymaster.data

import kotlin.math.roundToInt

enum class Sm2Rating(val quality: Int, val label: String) {
    Again(1, "Again"),
    Hard(3, "Hard"),
    Good(4, "Good"),
    Easy(5, "Easy"),
}

data class Sm2CardState(
    val itemId: String,
    val label: String,
    val domain: String,
    val easeFactor: Double = 2.5,
    val intervalDays: Int = 0,
    val repetitions: Int = 0,
    val lapses: Int = 0,
    val dueDay: Int = 0,
)

data class ConfusionEntry(
    val expectedLabel: String,
    val chosenLabel: String,
    val count: Int,
)

object SpacedRepetitionConfusionEngine {

    private val circleOfFifthsKeys = listOf(
        "C", "G", "D", "A", "E", "B", "F♯", "D♭", "A♭", "E♭", "B♭", "F",
    )

    fun starterCards(): List<Sm2CardState> = listOf(
        Sm2CardState("sm2_iv6_ii", "IV6 vs ii Inversion Ear", "Harmony", easeFactor = 2.5, intervalDays = 0, repetitions = 0),
        Sm2CardState("sm2_m7b5_dim7", "Half-Dim (ø7) vs Full-Dim (°7)", "Chords", easeFactor = 2.5, intervalDays = 1, repetitions = 1),
        Sm2CardState("sm2_tritone_p5", "Tritone vs Perfect 5th Resolution", "Intervals", easeFactor = 2.5, intervalDays = 0, repetitions = 0),
    )

    fun starterConfusions(): List<ConfusionEntry> = listOf(
        ConfusionEntry("IV6", "ii", 4),
        ConfusionEntry("V6/5", "vii°6", 3),
        ConfusionEntry("ø7", "°7", 2),
    )

    fun reviewSm2(state: Sm2CardState, rating: Sm2Rating, currentDay: Int = 0): Sm2CardState {
        return when (rating) {
            Sm2Rating.Again -> {
                val nextEf = (state.easeFactor - 0.20).coerceIn(1.30, 3.00)
                state.copy(
                    easeFactor = roundEf(nextEf),
                    intervalDays = 1,
                    repetitions = 0,
                    lapses = state.lapses + 1,
                    dueDay = currentDay + 1,
                )
            }
            Sm2Rating.Hard -> {
                val nextEf = (state.easeFactor - 0.14).coerceIn(1.30, 3.00)
                val nextInterval = if (state.repetitions == 0) {
                    1
                } else {
                    (state.intervalDays * 1.2).roundToInt().coerceAtLeast(2)
                }
                state.copy(
                    easeFactor = roundEf(nextEf),
                    intervalDays = nextInterval,
                    repetitions = state.repetitions + 1,
                    dueDay = currentDay + nextInterval,
                )
            }
            Sm2Rating.Good -> {
                val nextInterval = when (state.repetitions) {
                    0 -> 1
                    1 -> 6
                    else -> (state.intervalDays * state.easeFactor).roundToInt().coerceAtLeast(state.intervalDays + 1)
                }
                state.copy(
                    easeFactor = roundEf(state.easeFactor.coerceIn(1.30, 3.00)),
                    intervalDays = nextInterval,
                    repetitions = state.repetitions + 1,
                    dueDay = currentDay + nextInterval,
                )
            }
            Sm2Rating.Easy -> {
                val nextEf = (state.easeFactor + 0.10).coerceIn(1.30, 3.00)
                val nextInterval = when (state.repetitions) {
                    0 -> 4
                    1 -> 8
                    else -> (state.intervalDays * state.easeFactor * 1.3).roundToInt().coerceAtLeast(state.intervalDays + 2)
                }
                state.copy(
                    easeFactor = roundEf(nextEf),
                    intervalDays = nextInterval,
                    repetitions = state.repetitions + 1,
                    dueDay = currentDay + nextInterval,
                )
            }
        }
    }

    fun recordConfusion(
        existing: List<ConfusionEntry>,
        expectedLabel: String,
        chosenLabel: String,
    ): List<ConfusionEntry> {
        val exp = expectedLabel.trim()
        val cho = chosenLabel.trim()
        if (exp.isEmpty() || cho.isEmpty() || exp == cho) return existing
        val updated = existing.toMutableList()
        val idx = updated.indexOfFirst { it.expectedLabel == exp && it.chosenLabel == cho }
        if (idx >= 0) {
            updated[idx] = updated[idx].copy(count = updated[idx].count + 1)
        } else {
            updated.add(ConfusionEntry(exp, cho, 1))
        }
        return updated.sortedByDescending { it.count }
    }

    fun topConfusions(entries: List<ConfusionEntry>, limit: Int = 5): List<ConfusionEntry> =
        entries.sortedByDescending { it.count }.take(limit.coerceAtLeast(1))

    fun buildTwelveKeyRemediationPlan(expectedLabel: String, chosenLabel: String): List<String> =
        circleOfFifthsKeys.mapIndexed { idx, keyName ->
            "${idx + 1}. $keyName: Contrast $expectedLabel vs $chosenLabel"
        }

    private fun roundEf(ef: Double): Double = (ef * 100.0).roundToInt() / 100.0
}
