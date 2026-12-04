package au.curatedtech.musictheorymaster.model

import kotlin.math.roundToInt

enum class RhythmTile(
    val id: String,
    val symbol: String,
    val label: String,
    val steps: Int,
    val isRest: Boolean,
) {
    Half("h", "𝅗𝅥", "Half", 4, false),
    Quarter("q", "♩", "Qtr", 2, false),
    DottedQuarter("dq", "♩.", "Dot Qtr", 3, false),
    Eighth("e", "♪", "8th", 1, false),
    QuarterRest("qr", "𝄽", "Q-Rest", 2, true),
    EighthRest("er", "𝄾", "8-Rest", 1, true),
}

data class RhythmicDictationItem(
    val id: String,
    val title: String,
    val meterLabel: String,
    val totalSteps: Int,
    val pulseIntervalSteps: Int,
    val bpm: Int,
    val targetTiles: List<RhythmTile>,
) {
    val eighthStepMs: Int
        get() = ((30_000.0 / bpm.coerceIn(50, 180).toDouble())).roundToInt().coerceIn(140, 380)
}

data class RhythmicDictationEvaluation(
    val matchedOnsets: Int,
    val totalTargetOnsets: Int,
    val exactMatch: Boolean,
    val scorePercent: Int,
    val usedSteps: Int,
)

object RhythmicDictationEngine {

    const val MAX_TILE_COUNT = 16

    val items: List<RhythmicDictationItem> = listOf(
        RhythmicDictationItem(
            id = "rd_44_pulse_drive",
            title = "4/4 Pulse & Eighth Split",
            meterLabel = "4/4",
            totalSteps = 8,
            pulseIntervalSteps = 2,
            bpm = 96,
            targetTiles = listOf(RhythmTile.Quarter, RhythmTile.Eighth, RhythmTile.Eighth, RhythmTile.Half),
        ),
        RhythmicDictationItem(
            id = "rd_44_dotted_hook",
            title = "4/4 Dotted Quarter Syncopation",
            meterLabel = "4/4",
            totalSteps = 8,
            pulseIntervalSteps = 2,
            bpm = 92,
            targetTiles = listOf(RhythmTile.DottedQuarter, RhythmTile.Eighth, RhythmTile.Quarter, RhythmTile.Quarter),
        ),
        RhythmicDictationItem(
            id = "rd_44_backbeat_rest",
            title = "4/4 Backbeat Quarter Rest",
            meterLabel = "4/4",
            totalSteps = 8,
            pulseIntervalSteps = 2,
            bpm = 100,
            targetTiles = listOf(RhythmTile.Quarter, RhythmTile.QuarterRest, RhythmTile.Eighth, RhythmTile.Eighth, RhythmTile.Quarter),
        ),
        RhythmicDictationItem(
            id = "rd_44_offbeat_pop",
            title = "4/4 Offbeat Anticipation",
            meterLabel = "4/4",
            totalSteps = 8,
            pulseIntervalSteps = 2,
            bpm = 104,
            targetTiles = listOf(RhythmTile.Eighth, RhythmTile.Quarter, RhythmTile.Eighth, RhythmTile.QuarterRest, RhythmTile.Quarter),
        ),
        RhythmicDictationItem(
            id = "rd_34_waltz",
            title = "3/4 Viennese Waltz Lilt",
            meterLabel = "3/4",
            totalSteps = 6,
            pulseIntervalSteps = 2,
            bpm = 108,
            targetTiles = listOf(RhythmTile.Quarter, RhythmTile.Eighth, RhythmTile.Eighth, RhythmTile.Quarter),
        ),
        RhythmicDictationItem(
            id = "rd_34_sarabande",
            title = "3/4 Baroque Sarabande Stretch",
            meterLabel = "3/4",
            totalSteps = 6,
            pulseIntervalSteps = 2,
            bpm = 84,
            targetTiles = listOf(RhythmTile.Quarter, RhythmTile.DottedQuarter, RhythmTile.Eighth),
        ),
        RhythmicDictationItem(
            id = "rd_68_jig",
            title = "6/8 Compound Duple Jig",
            meterLabel = "6/8",
            totalSteps = 6,
            pulseIntervalSteps = 3,
            bpm = 112,
            targetTiles = listOf(RhythmTile.DottedQuarter, RhythmTile.Eighth, RhythmTile.Eighth, RhythmTile.Eighth),
        ),
        RhythmicDictationItem(
            id = "rd_68_siciliana",
            title = "6/8 Siciliana Groove",
            meterLabel = "6/8",
            totalSteps = 6,
            pulseIntervalSteps = 3,
            bpm = 88,
            targetTiles = listOf(RhythmTile.Eighth, RhythmTile.Eighth, RhythmTile.EighthRest, RhythmTile.DottedQuarter),
        ),
    )

    fun tilesToOnsetSteps(
        tiles: List<RhythmTile>,
        maxSteps: Int = MAX_TILE_COUNT,
    ): List<Int> {
        val cap = maxSteps.coerceIn(1, 32)
        val out = mutableListOf<Int>()
        var cursor = 0
        for (tile in tiles.take(MAX_TILE_COUNT)) {
            if (cursor >= cap) break
            if (!tile.isRest) {
                out.add(cursor)
            }
            cursor += tile.steps
        }
        return out
    }

    fun evaluate(
        item: RhythmicDictationItem,
        enteredTiles: List<RhythmTile>,
    ): RhythmicDictationEvaluation {
        val safeEntered = enteredTiles.take(MAX_TILE_COUNT)
        val targetOnsets = tilesToOnsetSteps(item.targetTiles, item.totalSteps).toSet()
        val enteredOnsets = tilesToOnsetSteps(safeEntered, item.totalSteps).toSet()
        val usedSteps = safeEntered.sumOf { it.steps }
        val matched = targetOnsets.count { it in enteredOnsets }
        val extraPenalty = (enteredOnsets - targetOnsets).size
        val rawHits = (matched - extraPenalty).coerceAtLeast(0)
        val totalTargets = targetOnsets.size.coerceAtLeast(1)
        val scorePercent = if (usedSteps == 0) {
            0
        } else {
            ((rawHits.toDouble() / totalTargets.toDouble()) * 100.0).roundToInt().coerceIn(0, 100)
        }
        val exact = usedSteps == item.totalSteps && targetOnsets == enteredOnsets
        return RhythmicDictationEvaluation(
            matchedOnsets = matched,
            totalTargetOnsets = totalTargets,
            exactMatch = exact,
            scorePercent = scorePercent,
            usedSteps = usedSteps,
        )
    }
}
