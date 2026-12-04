package au.curatedtech.musictheorymaster.model

import kotlin.math.roundToInt

/**
 * Pure-Kotlin AP Music Theory May 2027 Hybrid Bluebook Simulator.
 * Dual Aural + Non-Aural subscores, capped-replay dictation (max 3 plays),
 * figured bass/Roman part-writing, and sight-singing prep countdown.
 */

data class ApCompositeOutcome(
    val auralPct: Int,
    val nonAuralPct: Int,
    val compositePct: Int,
    val apScore: Int,
    val badge: String,
)

data class ApReplayBudget(
    val playsUsed: Int,
    val maxReplays: Int = ApBluebookExamEngine.MAX_DICTATION_REPLAYS,
) {
    val remaining: Int get() = (maxReplays - playsUsed).coerceAtLeast(0)
    val locked: Boolean get() = playsUsed >= maxReplays
}

data class ApHybridPrompt(
    val id: String,
    val sectionTag: String,
    val title: String,
    val promptText: String,
    val figuredBassHint: String,
    val sightSingingPrepSec: Int,
    val dictationMidi: List<Int>,
)

object ApBluebookExamEngine {
    const val MAX_DICTATION_REPLAYS = 3
    const val DEFAULT_SIGHT_SINGING_PREP_SEC = 75

    val samplePrompts: List<ApHybridPrompt> = listOf(
        ApHybridPrompt(
            id = "ap_hybrid_2027_dictation_1",
            sectionTag = "Hybrid Bluebook • Section I-A (Aural)",
            title = "Original Melodic Dictation + Tonic Anchor",
            promptText = "Key of F Major (4/4). Up to 3 capped replays matching Bluebook audio timing.",
            figuredBassHint = "Start on scale degree 5 (C4) -> 1 (F4) -> 2 (G4) -> 3 (A4).",
            sightSingingPrepSec = 75,
            dictationMidi = listOf(60, 65, 67, 69, 67, 65),
        ),
        ApHybridPrompt(
            id = "ap_hybrid_2027_frq_bass",
            sectionTag = "Hybrid Bluebook • Section II (Non-Aural)",
            title = "Figured Bass Realization & Roman Analysis",
            promptText = "Realize G Major bass progression I - I6 - IV - V6/5 - I avoiding parallel 5ths/8ves.",
            figuredBassHint = "Figures: [5/3] -> [6] -> [5/3] -> [6/5] -> [5/3] (resolve 4-3 chordal 7th down).",
            sightSingingPrepSec = 75,
            dictationMidi = listOf(55, 59, 60, 66, 67),
        ),
    )

    fun evaluateComposite(auralPct: Int, nonAuralPct: Int): ApCompositeOutcome {
        val safeAural = auralPct.coerceIn(0, 100)
        val safeNonAural = nonAuralPct.coerceIn(0, 100)
        val composite = ((safeAural + safeNonAural) / 2.0).roundToInt().coerceIn(0, 100)
        val apScore = when {
            composite >= 75 -> 5
            composite >= 62 -> 4
            composite >= 50 -> 3
            composite >= 38 -> 2
            else -> 1
        }
        return ApCompositeOutcome(
            auralPct = safeAural,
            nonAuralPct = safeNonAural,
            compositePct = composite,
            apScore = apScore,
            badge = "AP$apScore-$composite",
        )
    }

    fun consumeReplay(budget: ApReplayBudget): Pair<ApReplayBudget, Boolean> {
        if (budget.locked) return budget to false
        return budget.copy(playsUsed = budget.playsUsed + 1) to true
    }
}
