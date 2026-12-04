package au.curatedtech.musictheorymaster.model

/**
 * Pure-Kotlin Interactive Home & Lock Screen 3-Second Micro-Drill Engine.
 * Produces deterministic day-seeded theory quick-checks paired with SM-2 due weak-spot counts.
 */

data class HomeWidgetMicroDrill(
    val index: Int,
    val promptCode: String,
    val promptShort: String,
    val answerReveal: String,
    val dueWeakSpotCount: Int,
    val parityToken: String,
)

object HomeWidgetMicroDrillEngine {

    private data class SeedDrill(
        val code: String,
        val prompt: String,
        val answer: String,
    )

    private val catalog = listOf(
        SeedDrill("ii7->V7->I", "Resolve Dm7 -> G7 -> ?", "Cmaj7 (ii7->V7->I)"),
        SeedDrill("vii°7->I", "Resolve F#°7 -> ?", "G Major (vii°7->I)"),
        SeedDrill("IV->iv->I", "Borrowed minor iv in C?", "Fm (IV->iv->I)"),
        SeedDrill("V7/V->V", "Secondary dom of G in C?", "D7 -> G (V7/V->V)"),
        SeedDrill("bVI->bVII->I", "Backdoor cadence in C?", "Ab -> Bb -> C (bVI->bVII->I)"),
        SeedDrill("i->V7->i", "Harmonic minor V7 in Am?", "E7 -> Am (i->V7->i)"),
    )

    fun selectDailyMicroDrill(
        epochDay: Long,
        dueWeakSpotCount: Int,
    ): HomeWidgetMicroDrill {
        val idx = (((epochDay % catalog.size) + catalog.size) % catalog.size).toInt()
        val due = dueWeakSpotCount.coerceAtLeast(0)
        val item = catalog[idx]
        return HomeWidgetMicroDrill(
            index = idx,
            promptCode = item.code,
            promptShort = item.prompt,
            answerReveal = item.answer,
            dueWeakSpotCount = due,
            parityToken = "Widget-Due$due-${item.code}",
        )
    }
}
