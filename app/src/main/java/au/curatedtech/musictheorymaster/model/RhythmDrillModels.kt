package au.curatedtech.musictheorymaster.model

import au.curatedtech.musictheorymaster.audio.MetronomeTimeSignature
import kotlin.math.abs
import kotlin.math.floor
import kotlin.math.roundToInt
import kotlin.math.roundToLong

enum class RhythmEventKind {
    HalfNote,
    DottedQuarter,
    QuarterNote,
    DottedEighth,
    EighthNote,
    EighthTriplet,
    SixteenthNote,
    QuarterRest,
    EighthRest,
}

enum class RhythmFeel(
    val id: String,
    val label: String,
) {
    Straight("straight", "Straight"),
    Swing("swing", "Swing 2:1"),
}

data class RhythmEvent(
    val beatOffset: Double,
    val durationBeats: Double,
    val kind: RhythmEventKind,
    val countLabel: String,
) {
    val isRest: Boolean
        get() = kind == RhythmEventKind.QuarterRest || kind == RhythmEventKind.EighthRest
}

data class RhythmPattern(
    val id: String,
    val title: String,
    val subtitle: String,
    val meter: MetronomeTimeSignature,
    val difficultyTag: String,
    val events: List<RhythmEvent>,
    val measureCount: Int = 1,
) {
    val expectedTapBeats: List<Double>
        get() = events.filter { !it.isRest }.map { it.beatOffset }

    val totalBeats: Double
        get() = events.sumOf { it.durationBeats }

    val expectedTotalBeats: Double
        get() = meter.beatsPerMeasure * measureCount.coerceAtLeast(1).toDouble()
}

enum class TapJudgment(val label: String, val points: Int) {
    Perfect("Perfect", 100),
    Good("Good", 75),
    Early("Early", 35),
    Late("Late", 35),
    Miss("Miss", 0),
}

enum class RhythmPracticeStyle(
    val label: String,
    val badgeLabel: String,
    val bonusXp: Int,
) {
    SightReading(label = "Sight-Reading", badgeLabel = "SIGHT-READ", bonusXp = 0),
    EarDictation(label = "Ear Dictation", badgeLabel = "TAP BY EAR", bonusXp = 10),
}

data class TapEvaluation(
    val targetBeatOffset: Double,
    val deltaMs: Long,
    val judgment: TapJudgment,
)

data class RhythmDrillScore(
    val perfectCount: Int,
    val goodCount: Int,
    val missCount: Int,
    val extraTaps: Int,
    val accuracyPercent: Int,
    val xpEarned: Int,
    val averageErrorMs: Int,
    val evaluations: List<TapEvaluation>,
    val comboStreak: Int = 0,
    val comboMultiplier: Double = 1.0,
)

enum class RhythmComboTier(
    val label: String,
    val minCombo: Int,
    val multiplierLabel: String,
) {
    Ready(label = "Ready", minCombo = 0, multiplierLabel = "1.0×"),
    LockedIn(label = "Locked In", minCombo = 2, multiplierLabel = "1.25×"),
    InThePocket(label = "In The Pocket", minCombo = 3, multiplierLabel = "1.5×"),
    GrooveMaster(label = "Groove Master", minCombo = 5, multiplierLabel = "2.0×"),
    ;

    companion object {
        fun forCombo(combo: Int): RhythmComboTier = when {
            combo >= GrooveMaster.minCombo -> GrooveMaster
            combo >= InThePocket.minCombo -> InThePocket
            combo >= LockedIn.minCombo -> LockedIn
            else -> Ready
        }
    }
}

data class TwoBarMilestoneProgress(
    val completedCount: Int,
    val totalCount: Int,
    val masteredMeters: Set<MetronomeTimeSignature>,
    val progressFraction: Float,
    val statusLabel: String,
)

object RhythmDrillCatalog {

    val patterns: List<RhythmPattern> = listOf(
        RhythmPattern(
            id = "rhythm_4_4_quarters",
            title = "Steady Quarter Pulse",
            subtitle = "Lock onto four even quarter beats in 4/4 common time",
            meter = MetronomeTimeSignature.FourFour,
            difficultyTag = "Foundations",
            events = listOf(
                RhythmEvent(0.0, 1.0, RhythmEventKind.QuarterNote, "1"),
                RhythmEvent(1.0, 1.0, RhythmEventKind.QuarterNote, "2"),
                RhythmEvent(2.0, 1.0, RhythmEventKind.QuarterNote, "3"),
                RhythmEvent(3.0, 1.0, RhythmEventKind.QuarterNote, "4"),
            ),
        ),
        RhythmPattern(
            id = "rhythm_4_4_eighths",
            title = "Eighth Subdivisions",
            subtitle = "Subdivide beats 2 and 4 with crisp '1  2 &  3  4 &' eighths",
            meter = MetronomeTimeSignature.FourFour,
            difficultyTag = "Subdivisions",
            events = listOf(
                RhythmEvent(0.0, 1.0, RhythmEventKind.QuarterNote, "1"),
                RhythmEvent(1.0, 0.5, RhythmEventKind.EighthNote, "2"),
                RhythmEvent(1.5, 0.5, RhythmEventKind.EighthNote, "&"),
                RhythmEvent(2.0, 1.0, RhythmEventKind.QuarterNote, "3"),
                RhythmEvent(3.0, 0.5, RhythmEventKind.EighthNote, "4"),
                RhythmEvent(3.5, 0.5, RhythmEventKind.EighthNote, "&"),
            ),
        ),
        RhythmPattern(
            id = "rhythm_4_4_syncopation",
            title = "Off-Beat Syncopation",
            subtitle = "Syncopate across the center barline on the '&' of 2 and 3",
            meter = MetronomeTimeSignature.FourFour,
            difficultyTag = "Syncopation",
            events = listOf(
                RhythmEvent(0.0, 1.0, RhythmEventKind.QuarterNote, "1"),
                RhythmEvent(1.0, 0.5, RhythmEventKind.EighthNote, "2"),
                RhythmEvent(1.5, 1.0, RhythmEventKind.QuarterNote, "&"),
                RhythmEvent(2.5, 0.5, RhythmEventKind.EighthNote, "&"),
                RhythmEvent(3.0, 1.0, RhythmEventKind.QuarterNote, "4"),
            ),
        ),
        RhythmPattern(
            id = "rhythm_4_4_rest_groove",
            title = "Backbeat Rest Groove",
            subtitle = "Observe the silent quarter rest on beat 2 before '3 & 4'",
            meter = MetronomeTimeSignature.FourFour,
            difficultyTag = "Subdivisions",
            events = listOf(
                RhythmEvent(0.0, 1.0, RhythmEventKind.QuarterNote, "1"),
                RhythmEvent(1.0, 1.0, RhythmEventKind.QuarterRest, "(2)"),
                RhythmEvent(2.0, 0.5, RhythmEventKind.EighthNote, "3"),
                RhythmEvent(2.5, 0.5, RhythmEventKind.EighthNote, "&"),
                RhythmEvent(3.0, 1.0, RhythmEventKind.QuarterNote, "4"),
            ),
        ),
        RhythmPattern(
            id = "rhythm_3_4_waltz",
            title = "Classic Waltz Flow",
            subtitle = "Count 3/4 waltz pulse with split eighth notes on beat 2",
            meter = MetronomeTimeSignature.ThreeFour,
            difficultyTag = "Foundations",
            events = listOf(
                RhythmEvent(0.0, 1.0, RhythmEventKind.QuarterNote, "1"),
                RhythmEvent(1.0, 0.5, RhythmEventKind.EighthNote, "2"),
                RhythmEvent(1.5, 0.5, RhythmEventKind.EighthNote, "&"),
                RhythmEvent(2.0, 1.0, RhythmEventKind.QuarterNote, "3"),
            ),
        ),
        RhythmPattern(
            id = "rhythm_3_4_dotted",
            title = "Dotted Waltz Sway",
            subtitle = "Hold a dotted quarter through beat 2 into the '&' upbeat",
            meter = MetronomeTimeSignature.ThreeFour,
            difficultyTag = "Syncopation",
            events = listOf(
                RhythmEvent(0.0, 1.5, RhythmEventKind.DottedQuarter, "1"),
                RhythmEvent(1.5, 0.5, RhythmEventKind.EighthNote, "&"),
                RhythmEvent(2.0, 1.0, RhythmEventKind.QuarterNote, "3"),
            ),
        ),
        RhythmPattern(
            id = "rhythm_2_4_march",
            title = "Marching Subdivisions",
            subtitle = "Tight duple march beginning with eighth pickup into beat 2",
            meter = MetronomeTimeSignature.TwoFour,
            difficultyTag = "Subdivisions",
            events = listOf(
                RhythmEvent(0.0, 0.5, RhythmEventKind.EighthNote, "1"),
                RhythmEvent(0.5, 0.5, RhythmEventKind.EighthNote, "&"),
                RhythmEvent(1.0, 1.0, RhythmEventKind.QuarterNote, "2"),
            ),
        ),
        RhythmPattern(
            id = "rhythm_6_8_compound",
            title = "Compound Lilting 6/8",
            subtitle = "Sustained dotted pulse on 1 followed by lilting 4–5–6",
            meter = MetronomeTimeSignature.SixEight,
            difficultyTag = "Compound",
            events = listOf(
                RhythmEvent(0.0, 3.0, RhythmEventKind.DottedQuarter, "1"),
                RhythmEvent(3.0, 1.0, RhythmEventKind.EighthNote, "4"),
                RhythmEvent(4.0, 1.0, RhythmEventKind.EighthNote, "5"),
                RhythmEvent(5.0, 1.0, RhythmEventKind.EighthNote, "6"),
            ),
        ),
        RhythmPattern(
            id = "rhythm_2_4_syncopated",
            title = "Two-Four Syncopation",
            subtitle = "Syncopated off-beat quarter across the center of 2/4",
            meter = MetronomeTimeSignature.TwoFour,
            difficultyTag = "Syncopation",
            events = listOf(
                RhythmEvent(0.0, 0.5, RhythmEventKind.EighthNote, "1"),
                RhythmEvent(0.5, 1.0, RhythmEventKind.QuarterNote, "&"),
                RhythmEvent(1.5, 0.5, RhythmEventKind.EighthNote, "&"),
            ),
        ),
        RhythmPattern(
            id = "rhythm_6_8_gallop",
            title = "Compound Gallop 6/8",
            subtitle = "Classic long–short jig pulse across two compound groups",
            meter = MetronomeTimeSignature.SixEight,
            difficultyTag = "Compound",
            events = listOf(
                RhythmEvent(0.0, 2.0, RhythmEventKind.QuarterNote, "1"),
                RhythmEvent(2.0, 1.0, RhythmEventKind.EighthNote, "3"),
                RhythmEvent(3.0, 2.0, RhythmEventKind.QuarterNote, "4"),
                RhythmEvent(5.0, 1.0, RhythmEventKind.EighthNote, "6"),
            ),
        ),
        RhythmPattern(
            id = "rhythm_4_4_triplets",
            title = "Eighth-Note Triplets",
            subtitle = "Divide beats 2 and 4 evenly into threes ('2 trip-let')",
            meter = MetronomeTimeSignature.FourFour,
            difficultyTag = "Triplets",
            events = listOf(
                RhythmEvent(0.0, 1.0, RhythmEventKind.QuarterNote, "1"),
                RhythmEvent(1.0, 1.0 / 3.0, RhythmEventKind.EighthTriplet, "2"),
                RhythmEvent(1.0 + 1.0 / 3.0, 1.0 / 3.0, RhythmEventKind.EighthTriplet, "trip"),
                RhythmEvent(1.0 + 2.0 / 3.0, 1.0 / 3.0, RhythmEventKind.EighthTriplet, "let"),
                RhythmEvent(2.0, 1.0, RhythmEventKind.QuarterNote, "3"),
                RhythmEvent(3.0, 1.0 / 3.0, RhythmEventKind.EighthTriplet, "4"),
                RhythmEvent(3.0 + 1.0 / 3.0, 1.0 / 3.0, RhythmEventKind.EighthTriplet, "trip"),
                RhythmEvent(3.0 + 2.0 / 3.0, 1.0 / 3.0, RhythmEventKind.EighthTriplet, "let"),
            ),
        ),
        RhythmPattern(
            id = "rhythm_4_4_sixteenths",
            title = "Sixteenth Drive (1 e & a)",
            subtitle = "Articulate four even 16th-note subdivisions on beats 1 and 3",
            meter = MetronomeTimeSignature.FourFour,
            difficultyTag = "16th Notes",
            events = listOf(
                RhythmEvent(0.0, 0.25, RhythmEventKind.SixteenthNote, "1"),
                RhythmEvent(0.25, 0.25, RhythmEventKind.SixteenthNote, "e"),
                RhythmEvent(0.5, 0.25, RhythmEventKind.SixteenthNote, "&"),
                RhythmEvent(0.75, 0.25, RhythmEventKind.SixteenthNote, "a"),
                RhythmEvent(1.0, 1.0, RhythmEventKind.QuarterNote, "2"),
                RhythmEvent(2.0, 0.25, RhythmEventKind.SixteenthNote, "3"),
                RhythmEvent(2.25, 0.25, RhythmEventKind.SixteenthNote, "e"),
                RhythmEvent(2.5, 0.25, RhythmEventKind.SixteenthNote, "&"),
                RhythmEvent(2.75, 0.25, RhythmEventKind.SixteenthNote, "a"),
                RhythmEvent(3.0, 1.0, RhythmEventKind.QuarterNote, "4"),
            ),
        ),
        RhythmPattern(
            id = "rhythm_4_4_dotted_sixteenth",
            title = "Dotted-8th + 16th Snap",
            subtitle = "Crisp 3:1 skip from dotted eighth onto the 'a' upbeat",
            meter = MetronomeTimeSignature.FourFour,
            difficultyTag = "Dotted + 16th",
            events = listOf(
                RhythmEvent(0.0, 0.75, RhythmEventKind.DottedEighth, "1"),
                RhythmEvent(0.75, 0.25, RhythmEventKind.SixteenthNote, "a"),
                RhythmEvent(1.0, 1.0, RhythmEventKind.QuarterNote, "2"),
                RhythmEvent(2.0, 0.75, RhythmEventKind.DottedEighth, "3"),
                RhythmEvent(2.75, 0.25, RhythmEventKind.SixteenthNote, "a"),
                RhythmEvent(3.0, 1.0, RhythmEventKind.QuarterNote, "4"),
            ),
        ),
        RhythmPattern(
            id = "rhythm_3_4_triplets",
            title = "Waltz Triplet Lilt",
            subtitle = "Flowing 3/4 bar accented by an eighth triplet across beat 2",
            meter = MetronomeTimeSignature.ThreeFour,
            difficultyTag = "Triplets",
            events = listOf(
                RhythmEvent(0.0, 1.0, RhythmEventKind.QuarterNote, "1"),
                RhythmEvent(1.0, 1.0 / 3.0, RhythmEventKind.EighthTriplet, "2"),
                RhythmEvent(1.0 + 1.0 / 3.0, 1.0 / 3.0, RhythmEventKind.EighthTriplet, "trip"),
                RhythmEvent(1.0 + 2.0 / 3.0, 1.0 / 3.0, RhythmEventKind.EighthTriplet, "let"),
                RhythmEvent(2.0, 1.0, RhythmEventKind.QuarterNote, "3"),
            ),
        ),
        RhythmPattern(
            id = "rhythm_2_4_sixteenths",
            title = "March 16th Cadence",
            subtitle = "Rapid four-16th rudiment leading cleanly into eighth pair on 2",
            meter = MetronomeTimeSignature.TwoFour,
            difficultyTag = "16th Notes",
            events = listOf(
                RhythmEvent(0.0, 0.25, RhythmEventKind.SixteenthNote, "1"),
                RhythmEvent(0.25, 0.25, RhythmEventKind.SixteenthNote, "e"),
                RhythmEvent(0.5, 0.25, RhythmEventKind.SixteenthNote, "&"),
                RhythmEvent(0.75, 0.25, RhythmEventKind.SixteenthNote, "a"),
                RhythmEvent(1.0, 0.5, RhythmEventKind.EighthNote, "2"),
                RhythmEvent(1.5, 0.5, RhythmEventKind.EighthNote, "&"),
            ),
        ),
        RhythmPattern(
            id = "rhythm_9_8_compound_triple",
            title = "9/8 Flowing Triple",
            subtitle = "Three dotted-quarter beats per bar in graceful 3+3+3 subdivision",
            meter = MetronomeTimeSignature.NineEight,
            difficultyTag = "9/8 • 3+3+3",
            events = listOf(
                RhythmEvent(0.0, 3.0, RhythmEventKind.DottedQuarter, "1–3"),
                RhythmEvent(3.0, 1.0, RhythmEventKind.EighthNote, "4"),
                RhythmEvent(4.0, 1.0, RhythmEventKind.EighthNote, "5"),
                RhythmEvent(5.0, 1.0, RhythmEventKind.EighthNote, "6"),
                RhythmEvent(6.0, 3.0, RhythmEventKind.DottedQuarter, "7–9"),
            ),
        ),
        RhythmPattern(
            id = "rhythm_12_8_slow_blues",
            title = "12/8 Compound Quadruple",
            subtitle = "Four lilting compound beats (3+3+3+3) classic in slow blues & chorales",
            meter = MetronomeTimeSignature.TwelveEight,
            difficultyTag = "12/8 • 3+3+3+3",
            events = listOf(
                RhythmEvent(0.0, 3.0, RhythmEventKind.DottedQuarter, "1–3"),
                RhythmEvent(3.0, 1.0, RhythmEventKind.EighthNote, "4"),
                RhythmEvent(4.0, 1.0, RhythmEventKind.EighthNote, "5"),
                RhythmEvent(5.0, 1.0, RhythmEventKind.EighthNote, "6"),
                RhythmEvent(6.0, 3.0, RhythmEventKind.DottedQuarter, "7–9"),
                RhythmEvent(9.0, 2.0, RhythmEventKind.QuarterNote, "10–11"),
                RhythmEvent(11.0, 1.0, RhythmEventKind.EighthNote, "12"),
            ),
        ),
        RhythmPattern(
            id = "rhythm_5_4_take_five",
            title = "5/4 Asymmetric 3+2",
            subtitle = "Iconic jazz-waltz 3+2 pulse with clear accent on beat 4",
            meter = MetronomeTimeSignature.FiveFour,
            difficultyTag = "5/4 • 3+2",
            events = listOf(
                RhythmEvent(0.0, 1.0, RhythmEventKind.QuarterNote, "1"),
                RhythmEvent(1.0, 0.5, RhythmEventKind.EighthNote, "2"),
                RhythmEvent(1.5, 0.5, RhythmEventKind.EighthNote, "&"),
                RhythmEvent(2.0, 1.0, RhythmEventKind.QuarterNote, "3"),
                RhythmEvent(3.0, 2.0, RhythmEventKind.HalfNote, "4–5"),
            ),
        ),
        RhythmPattern(
            id = "rhythm_7_8_balkan_groove",
            title = "7/8 Irregular 2+2+3",
            subtitle = "Short-short-long asymmetric grouping across seven eighth-note pulses",
            meter = MetronomeTimeSignature.SevenEight,
            difficultyTag = "7/8 • 2+2+3",
            events = listOf(
                RhythmEvent(0.0, 1.0, RhythmEventKind.EighthNote, "1"),
                RhythmEvent(1.0, 1.0, RhythmEventKind.EighthNote, "2"),
                RhythmEvent(2.0, 2.0, RhythmEventKind.QuarterNote, "3–4"),
                RhythmEvent(4.0, 1.0, RhythmEventKind.EighthNote, "5"),
                RhythmEvent(5.0, 1.0, RhythmEventKind.EighthNote, "6"),
                RhythmEvent(6.0, 1.0, RhythmEventKind.EighthNote, "7"),
            ),
        ),
        RhythmPattern(
            id = "rhythm_9_8_baroque_gigue",
            title = "9/8 Gigue Lilting Step",
            subtitle = "Rolling eighth-note opening into quarter-eighth syncopated dance pulse",
            meter = MetronomeTimeSignature.NineEight,
            difficultyTag = "9/8 • Gigue",
            events = listOf(
                RhythmEvent(0.0, 1.0, RhythmEventKind.EighthNote, "1"),
                RhythmEvent(1.0, 1.0, RhythmEventKind.EighthNote, "2"),
                RhythmEvent(2.0, 1.0, RhythmEventKind.EighthNote, "3"),
                RhythmEvent(3.0, 2.0, RhythmEventKind.QuarterNote, "4–5"),
                RhythmEvent(5.0, 1.0, RhythmEventKind.EighthNote, "6"),
                RhythmEvent(6.0, 3.0, RhythmEventKind.DottedQuarter, "7–9"),
            ),
        ),
        RhythmPattern(
            id = "rhythm_12_8_pastoral",
            title = "12/8 Pastoral Siciliano",
            subtitle = "Gentle quarter-eighth lilt answered by rippling triplets across four beats",
            meter = MetronomeTimeSignature.TwelveEight,
            difficultyTag = "12/8 • Pastoral",
            events = listOf(
                RhythmEvent(0.0, 2.0, RhythmEventKind.QuarterNote, "1–2"),
                RhythmEvent(2.0, 1.0, RhythmEventKind.EighthNote, "3"),
                RhythmEvent(3.0, 3.0, RhythmEventKind.DottedQuarter, "4–6"),
                RhythmEvent(6.0, 1.0, RhythmEventKind.EighthNote, "7"),
                RhythmEvent(7.0, 1.0, RhythmEventKind.EighthNote, "8"),
                RhythmEvent(8.0, 1.0, RhythmEventKind.EighthNote, "9"),
                RhythmEvent(9.0, 3.0, RhythmEventKind.DottedQuarter, "10–12"),
            ),
        ),
        RhythmPattern(
            id = "rhythm_5_4_two_plus_three",
            title = "5/4 Lyrical 2+3",
            subtitle = "Two-beat pickup weight shifting into a three-beat answering measure half",
            meter = MetronomeTimeSignature.FiveFour,
            difficultyTag = "5/4 • 2+3",
            events = listOf(
                RhythmEvent(0.0, 2.0, RhythmEventKind.HalfNote, "1–2"),
                RhythmEvent(2.0, 1.0, RhythmEventKind.QuarterNote, "3"),
                RhythmEvent(3.0, 1.0, RhythmEventKind.QuarterNote, "4"),
                RhythmEvent(4.0, 0.5, RhythmEventKind.EighthNote, "5"),
                RhythmEvent(4.5, 0.5, RhythmEventKind.EighthNote, "&"),
            ),
        ),
        RhythmPattern(
            id = "rhythm_7_8_three_plus_two_plus_two",
            title = "7/8 Driven 3+2+2",
            subtitle = "Long dotted-quarter opening followed by two nimble duple pulses",
            meter = MetronomeTimeSignature.SevenEight,
            difficultyTag = "7/8 • 3+2+2",
            events = listOf(
                RhythmEvent(0.0, 3.0, RhythmEventKind.DottedQuarter, "1–3"),
                RhythmEvent(3.0, 2.0, RhythmEventKind.QuarterNote, "4–5"),
                RhythmEvent(5.0, 1.0, RhythmEventKind.EighthNote, "6"),
                RhythmEvent(6.0, 1.0, RhythmEventKind.EighthNote, "7"),
            ),
        ),
    )

    val twoBarSupportedMeters: List<MetronomeTimeSignature> = listOf(
        MetronomeTimeSignature.TwoFour,
        MetronomeTimeSignature.ThreeFour,
        MetronomeTimeSignature.FourFour,
        MetronomeTimeSignature.SixEight,
    )

    val twoBarChallenges: List<RhythmPattern> = listOf(
        RhythmPattern(
            id = "rhythm_4_4_2bar_phrase",
            title = "2-Bar Question & Answer",
            subtitle = "Antecedent eighth-note call answered across the barline",
            meter = MetronomeTimeSignature.FourFour,
            difficultyTag = "2-Bar • Phrase",
            measureCount = 2,
            events = listOf(
                RhythmEvent(0.0, 1.0, RhythmEventKind.QuarterNote, "1"),
                RhythmEvent(1.0, 0.5, RhythmEventKind.EighthNote, "2"),
                RhythmEvent(1.5, 0.5, RhythmEventKind.EighthNote, "&"),
                RhythmEvent(2.0, 1.0, RhythmEventKind.QuarterNote, "3"),
                RhythmEvent(3.0, 1.0, RhythmEventKind.QuarterRest, "(4)"),
                RhythmEvent(4.0, 0.5, RhythmEventKind.EighthNote, "1"),
                RhythmEvent(4.5, 0.5, RhythmEventKind.EighthNote, "&"),
                RhythmEvent(5.0, 1.0, RhythmEventKind.QuarterNote, "2"),
                RhythmEvent(6.0, 2.0, RhythmEventKind.HalfNote, "3–4"),
            ),
        ),
        RhythmPattern(
            id = "rhythm_4_4_2bar_half_drive",
            title = "2-Bar Dotted Groove",
            subtitle = "Dotted-quarter drive opening into a held half-note turnaround",
            meter = MetronomeTimeSignature.FourFour,
            difficultyTag = "2-Bar • Syncopated",
            measureCount = 2,
            events = listOf(
                RhythmEvent(0.0, 1.5, RhythmEventKind.DottedQuarter, "1"),
                RhythmEvent(1.5, 0.5, RhythmEventKind.EighthNote, "&"),
                RhythmEvent(2.0, 1.0, RhythmEventKind.QuarterNote, "3"),
                RhythmEvent(3.0, 1.0, RhythmEventKind.QuarterNote, "4"),
                RhythmEvent(4.0, 2.0, RhythmEventKind.HalfNote, "1–2"),
                RhythmEvent(6.0, 0.5, RhythmEventKind.EighthNote, "3"),
                RhythmEvent(6.5, 0.5, RhythmEventKind.EighthNote, "&"),
                RhythmEvent(7.0, 1.0, RhythmEventKind.QuarterNote, "4"),
            ),
        ),
        RhythmPattern(
            id = "rhythm_3_4_2bar_waltz",
            title = "2-Bar Viennese Phrasing",
            subtitle = "Sweeping 3/4 phrase with a dotted-quarter lift in Bar 2",
            meter = MetronomeTimeSignature.ThreeFour,
            difficultyTag = "2-Bar • Triple",
            measureCount = 2,
            events = listOf(
                RhythmEvent(0.0, 1.0, RhythmEventKind.QuarterNote, "1"),
                RhythmEvent(1.0, 0.5, RhythmEventKind.EighthNote, "2"),
                RhythmEvent(1.5, 0.5, RhythmEventKind.EighthNote, "&"),
                RhythmEvent(2.0, 1.0, RhythmEventKind.QuarterNote, "3"),
                RhythmEvent(3.0, 1.5, RhythmEventKind.DottedQuarter, "1"),
                RhythmEvent(4.5, 0.5, RhythmEventKind.EighthNote, "&"),
                RhythmEvent(5.0, 1.0, RhythmEventKind.QuarterNote, "3"),
            ),
        ),
        RhythmPattern(
            id = "rhythm_2_4_2bar_march",
            title = "2-Bar Snare Cadence",
            subtitle = "Crisp duple march contrasting rests against brisk eighth pairs",
            meter = MetronomeTimeSignature.TwoFour,
            difficultyTag = "2-Bar • March",
            measureCount = 2,
            events = listOf(
                RhythmEvent(0.0, 0.5, RhythmEventKind.EighthNote, "1"),
                RhythmEvent(0.5, 0.5, RhythmEventKind.EighthNote, "&"),
                RhythmEvent(1.0, 1.0, RhythmEventKind.QuarterNote, "2"),
                RhythmEvent(2.0, 1.0, RhythmEventKind.QuarterRest, "(1)"),
                RhythmEvent(3.0, 0.5, RhythmEventKind.EighthNote, "2"),
                RhythmEvent(3.5, 0.5, RhythmEventKind.EighthNote, "&"),
            ),
        ),
        RhythmPattern(
            id = "rhythm_6_8_2bar_jig",
            title = "2-Bar Compound Jig",
            subtitle = "Rolling 6/8 triplet pulse resolving to a sustained cadence",
            meter = MetronomeTimeSignature.SixEight,
            difficultyTag = "2-Bar • Compound",
            measureCount = 2,
            events = listOf(
                RhythmEvent(0.0, 2.0, RhythmEventKind.QuarterNote, "1"),
                RhythmEvent(2.0, 1.0, RhythmEventKind.EighthNote, "3"),
                RhythmEvent(3.0, 1.0, RhythmEventKind.EighthNote, "4"),
                RhythmEvent(4.0, 1.0, RhythmEventKind.EighthNote, "5"),
                RhythmEvent(5.0, 1.0, RhythmEventKind.EighthNote, "6"),
                RhythmEvent(6.0, 1.0, RhythmEventKind.EighthNote, "1"),
                RhythmEvent(7.0, 1.0, RhythmEventKind.EighthNote, "2"),
                RhythmEvent(8.0, 1.0, RhythmEventKind.EighthNote, "3"),
                RhythmEvent(9.0, 3.0, RhythmEventKind.DottedQuarter, "4–6"),
            ),
        ),
    )

    val allPatterns: List<RhythmPattern>
        get() = patterns + twoBarChallenges

    fun patternsFor(
        meter: MetronomeTimeSignature,
        measureCount: Int = 1,
    ): List<RhythmPattern> {
        val pool = if (measureCount > 1) twoBarChallenges else patterns
        return pool.filter { it.meter == meter }
    }

    fun nextPattern(
        meter: MetronomeTimeSignature,
        currentPatternId: String,
        measureCount: Int = 1,
    ): RhythmPattern {
        val pool = patternsFor(meter, measureCount).ifEmpty { patternsFor(meter, 1) }
        val currentIdx = pool.indexOfFirst { it.id == currentPatternId }
        return if (currentIdx < 0) pool.first() else pool[(currentIdx + 1) % pool.size]
    }

    fun isTwoBarChallenge(patternId: String): Boolean =
        twoBarChallenges.any { it.id == patternId }

    fun twoBarMilestoneProgress(completedTwoBarIds: Set<String>): TwoBarMilestoneProgress {
        val validCompleted = twoBarChallenges.filter { it.id in completedTwoBarIds }
        val totalCount = twoBarChallenges.size
        val completedCount = validCompleted.size
        val masteredMeters = validCompleted.map { it.meter }.toSet()
        val progressFraction = (completedCount.toFloat() / totalCount.coerceAtLeast(1)).coerceIn(0f, 1f)
        val statusLabel = when {
            completedCount == 0 -> "0 / $totalCount phrases mastered (score 80%+)"
            completedCount >= totalCount -> "All $totalCount 2-bar phrases mastered!"
            else -> "$completedCount / $totalCount 2-bar phrases mastered"
        }
        return TwoBarMilestoneProgress(
            completedCount = completedCount,
            totalCount = totalCount,
            masteredMeters = masteredMeters,
            progressFraction = progressFraction,
            statusLabel = statusLabel,
        )
    }
}

object RhythmScorer {

    fun effectiveTapBeats(
        pattern: RhythmPattern,
        swingEnabled: Boolean = false,
    ): List<Double> {
        val activeEvents = pattern.events.filter { !it.isRest }
        if (!swingEnabled || pattern.meter.isCompoundOrAsymmetric) {
            return activeEvents.map { it.beatOffset }
        }
        return activeEvents.map { event ->
            if (event.kind == RhythmEventKind.EighthNote) {
                val baseBeat = floor(event.beatOffset + 1e-6)
                val frac = event.beatOffset - baseBeat
                if (abs(frac - 0.5) < 1e-4) baseBeat + (2.0 / 3.0) else event.beatOffset
            } else {
                event.beatOffset
            }
        }
    }

    fun expectedTapTimesMs(
        pattern: RhythmPattern,
        bpm: Int,
        swingEnabled: Boolean = false,
    ): List<Long> {
        val beatMs = pattern.meter.tickIntervalMs(bpm).toDouble()
        return effectiveTapBeats(pattern, swingEnabled = swingEnabled).map { beatOffset ->
            (beatOffset * beatMs).roundToLong()
        }
    }

    fun nextComboStreak(
        currentComboStreak: Int,
        accuracyPercent: Int,
    ): Int = if (accuracyPercent >= 80) currentComboStreak.coerceAtLeast(0) + 1 else 0

    fun comboMultiplierFor(comboStreak: Int): Double = when {
        comboStreak >= 5 -> 2.0
        comboStreak >= 3 -> 1.5
        comboStreak >= 2 -> 1.25
        else -> 1.0
    }

    fun evaluateDrill(
        pattern: RhythmPattern,
        bpm: Int,
        tapTimesMs: List<Long>,
        practiceStyle: RhythmPracticeStyle = RhythmPracticeStyle.SightReading,
        currentComboStreak: Int = 0,
        swingEnabled: Boolean = false,
    ): RhythmDrillScore {
        val beatMs = pattern.meter.tickIntervalMs(bpm).toDouble()
        val perfectWindowMs = (beatMs * 0.14).roundToLong().coerceIn(50L, 90L)
        val goodWindowMs = (beatMs * 0.28).roundToLong().coerceIn(110L, 175L)
        val captureWindowMs = (beatMs * 0.42).roundToLong().coerceIn(170L, 240L)

        val expectedBeats = pattern.expectedTapBeats
        val expectedMs = expectedTapTimesMs(pattern, bpm, swingEnabled = swingEnabled)
        val sortedTaps = tapTimesMs.sorted()
        val usedTaps = BooleanArray(sortedTaps.size)

        val evaluations = expectedBeats.zip(expectedMs).map { (beatOffset, targetMs) ->
            var bestIdx = -1
            var bestAbs = Long.MAX_VALUE
            for (i in sortedTaps.indices) {
                if (usedTaps[i]) continue
                val diff = abs(sortedTaps[i] - targetMs)
                if (diff <= captureWindowMs && diff < bestAbs) {
                    bestAbs = diff
                    bestIdx = i
                }
            }
            if (bestIdx >= 0) {
                usedTaps[bestIdx] = true
                val delta = sortedTaps[bestIdx] - targetMs
                val judgment = when {
                    abs(delta) <= perfectWindowMs -> TapJudgment.Perfect
                    abs(delta) <= goodWindowMs -> TapJudgment.Good
                    delta < 0L -> TapJudgment.Early
                    else -> TapJudgment.Late
                }
                TapEvaluation(
                    targetBeatOffset = beatOffset,
                    deltaMs = delta,
                    judgment = judgment,
                )
            } else {
                TapEvaluation(
                    targetBeatOffset = beatOffset,
                    deltaMs = 0L,
                    judgment = TapJudgment.Miss,
                )
            }
        }

        val extraTaps = usedTaps.count { !it }
        val matchedPoints = evaluations.sumOf { it.judgment.points }
        val maxPoints = (expectedMs.size * 100).coerceAtLeast(1)
        val penalizedPoints = (matchedPoints - extraTaps * 15).coerceAtLeast(0)
        val accuracyPercent = ((penalizedPoints.toDouble() / maxPoints) * 100.0)
            .roundToInt()
            .coerceIn(0, 100)

        val baseXp = when {
            accuracyPercent >= 85 -> 20
            accuracyPercent >= 60 -> 12
            else -> 5
        }
        val twoBarBonus = if (pattern.measureCount > 1 && accuracyPercent >= 60) 5 else 0
        val unmultipliedXp = if (accuracyPercent >= 60) {
            baseXp + practiceStyle.bonusXp + twoBarBonus
        } else {
            baseXp
        }
        val nextStreak = nextComboStreak(currentComboStreak, accuracyPercent)
        val comboMultiplier = comboMultiplierFor(nextStreak)
        val xpEarned = (unmultipliedXp * comboMultiplier).roundToInt().coerceAtLeast(1)

        val matchedDeltas = evaluations
            .filter { it.judgment != TapJudgment.Miss }
            .map { abs(it.deltaMs) }
        val averageErrorMs = if (matchedDeltas.isNotEmpty()) {
            matchedDeltas.average().roundToInt()
        } else {
            0
        }

        return RhythmDrillScore(
            perfectCount = evaluations.count { it.judgment == TapJudgment.Perfect },
            goodCount = evaluations.count { it.judgment == TapJudgment.Good },
            missCount = evaluations.count { it.judgment == TapJudgment.Miss },
            extraTaps = extraTaps,
            accuracyPercent = accuracyPercent,
            xpEarned = xpEarned,
            averageErrorMs = averageErrorMs,
            evaluations = evaluations,
            comboStreak = nextStreak,
            comboMultiplier = comboMultiplier,
        )
    }
}
