package au.curatedtech.musictheorymaster.model

import au.curatedtech.musictheorymaster.audio.MetronomeBeatAccent
import au.curatedtech.musictheorymaster.audio.MetronomeTimeSignature
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class RhythmDrillModelsTest {

    @Test
    fun allRhythmPatternsFillExactMeasureLengthAndCoverAllFourMeters() {
        MetronomeTimeSignature.entries.forEach { meter ->
            val meterPatterns = RhythmDrillCatalog.patternsFor(meter)
            assertTrue("Expected at least one rhythm pattern for ${meter.label}", meterPatterns.isNotEmpty())
            meterPatterns.forEach { pattern ->
                assertEquals(
                    "Pattern ${pattern.id} must fill exact ${meter.label} bar duration",
                    meter.beatsPerMeasure.toDouble(),
                    pattern.totalBeats,
                    1e-6,
                )
                assertTrue(pattern.expectedTapBeats.isNotEmpty())
            }
        }
    }

    @Test
    fun expectedTapTimesScaleAccuratelyWithBpmAndSubdivisions() {
        val eighths = RhythmDrillCatalog.patterns.first { it.id == "rhythm_4_4_eighths" }
        val expected = RhythmScorer.expectedTapTimesMs(eighths, bpm = 120)

        assertEquals(listOf(0L, 500L, 750L, 1000L, 1500L, 1750L), expected)
    }

    @Test
    fun perfectTapsScoreOneHundredPercentAndMaximumXp() {
        val quarters = RhythmDrillCatalog.patterns.first { it.id == "rhythm_4_4_quarters" }
        val expected = RhythmScorer.expectedTapTimesMs(quarters, bpm = 120)

        val result = RhythmScorer.evaluateDrill(quarters, bpm = 120, tapTimesMs = expected)

        assertEquals(4, result.perfectCount)
        assertEquals(0, result.goodCount)
        assertEquals(0, result.missCount)
        assertEquals(0, result.extraTaps)
        assertEquals(100, result.accuracyPercent)
        assertEquals(20, result.xpEarned)
        assertEquals(0, result.averageErrorMs)
    }

    @Test
    fun earlyAndLateTapsReceiveAccurateJudgmentsAndMeanOffset() {
        val quarters = RhythmDrillCatalog.patterns.first { it.id == "rhythm_4_4_quarters" }
        val result = RhythmScorer.evaluateDrill(
            pattern = quarters,
            bpm = 100, // 600ms beat: perfect <= 84ms, good <= 168ms, capture <= 240ms
            tapTimesMs = listOf(15L, 490L, 1010L, 2000L),
        )

        assertEquals(1, result.perfectCount)
        assertEquals(1, result.goodCount)
        assertEquals(0, result.missCount)
        assertEquals(TapJudgment.Perfect, result.evaluations[0].judgment)
        assertEquals(TapJudgment.Good, result.evaluations[1].judgment)
        assertEquals(TapJudgment.Early, result.evaluations[2].judgment)
        assertEquals(TapJudgment.Late, result.evaluations[3].judgment)
        assertEquals(61, result.accuracyPercent)
        assertEquals(12, result.xpEarned)
        assertEquals(129, result.averageErrorMs)
    }

    @Test
    fun missedBeatsAndRestSpamTapsReduceAccuracyAppropriately() {
        val restGroove = RhythmDrillCatalog.patterns.first { it.id == "rhythm_4_4_rest_groove" }
        val result = RhythmScorer.evaluateDrill(
            pattern = restGroove,
            bpm = 120, // Expected onsets: 0, 1000, 1250, 1500; beat 2 rest at 500ms
            tapTimesMs = listOf(0L, 500L, 1000L, 1500L),
        )

        assertEquals(3, result.perfectCount)
        assertEquals(1, result.missCount)
        assertEquals(1, result.extraTaps)
        assertEquals(71, result.accuracyPercent)
    }

    @Test
    fun sixEightCompoundPatternAlignsWithSixMetronomeClicks() {
        val compound = RhythmDrillCatalog.patternsFor(MetronomeTimeSignature.SixEight).first()
        val expected = RhythmScorer.expectedTapTimesMs(compound, bpm = 120)

        assertEquals(listOf(0L, 1500L, 2000L, 2500L), expected)
        val accents = compound.expectedTapBeats.map { compound.meter.accentForBeat(it.toInt()) }
        assertEquals(
            listOf(
                MetronomeBeatAccent.Primary,
                MetronomeBeatAccent.Secondary,
                MetronomeBeatAccent.Regular,
                MetronomeBeatAccent.Regular,
            ),
            accents,
        )
    }

    @Test
    fun everyTimeSignatureProvidesMultipleDistinctPatternsForDictation() {
        MetronomeTimeSignature.entries.forEach { meter ->
            val pool = RhythmDrillCatalog.patternsFor(meter)
            assertTrue(
                "Expected at least 2 distinct rhythm patterns for ${meter.label}",
                pool.size >= 2,
            )
            val cycled = RhythmDrillCatalog.nextPattern(meter, pool.first().id)
            assertEquals(pool[1].id, cycled.id)
            val wrapped = RhythmDrillCatalog.nextPattern(meter, pool.last().id)
            assertEquals(pool.first().id, wrapped.id)
        }
    }

    @Test
    fun earDictationAwardsBonusXpWhenAccuracyMeetsThreshold() {
        val quarters = RhythmDrillCatalog.patterns.first { it.id == "rhythm_4_4_quarters" }
        val exactExpected = RhythmScorer.expectedTapTimesMs(quarters, bpm = 120)

        val perfectDictation = RhythmScorer.evaluateDrill(
            pattern = quarters,
            bpm = 120,
            tapTimesMs = exactExpected,
            practiceStyle = RhythmPracticeStyle.EarDictation,
        )
        assertEquals(100, perfectDictation.accuracyPercent)
        assertEquals(30, perfectDictation.xpEarned)

        val goodDictation = RhythmScorer.evaluateDrill(
            pattern = quarters,
            bpm = 120,
            tapTimesMs = listOf(100L, 600L, 1100L, 1600L),
            practiceStyle = RhythmPracticeStyle.EarDictation,
        )
        assertEquals(75, goodDictation.accuracyPercent)
        assertEquals(22, goodDictation.xpEarned)

        val lowDictation = RhythmScorer.evaluateDrill(
            pattern = quarters,
            bpm = 120,
            tapTimesMs = listOf(0L),
            practiceStyle = RhythmPracticeStyle.EarDictation,
        )
        assertEquals(25, lowDictation.accuracyPercent)
        assertEquals(5, lowDictation.xpEarned)
    }

    @Test
    fun newTwoFourSyncopationAndSixEightGallopSumToExactMeasureBeats() {
        val twoFourSync = RhythmDrillCatalog.patterns.first { it.id == "rhythm_2_4_syncopated" }
        assertEquals(MetronomeTimeSignature.TwoFour, twoFourSync.meter)
        assertEquals(2.0, twoFourSync.totalBeats, 1e-6)
        assertEquals(listOf(0.0, 0.5, 1.5), twoFourSync.expectedTapBeats)

        val sixEightGallop = RhythmDrillCatalog.patterns.first { it.id == "rhythm_6_8_gallop" }
        assertEquals(MetronomeTimeSignature.SixEight, sixEightGallop.meter)
        assertEquals(6.0, sixEightGallop.totalBeats, 1e-6)
        assertEquals(listOf(0.0, 2.0, 3.0, 5.0), sixEightGallop.expectedTapBeats)
    }

    @Test
    fun allTwoBarChallengesCoverEveryMeterAndSumToTwoFullMeasures() {
        assertEquals(5, RhythmDrillCatalog.twoBarChallenges.size)
        assertEquals(
            RhythmDrillCatalog.patterns.size + RhythmDrillCatalog.twoBarChallenges.size,
            RhythmDrillCatalog.allPatterns.size,
        )

        RhythmDrillCatalog.twoBarSupportedMeters.forEach { meter ->
            val twoBarPatterns = RhythmDrillCatalog.patternsFor(meter, measureCount = 2)
            assertTrue("Expected at least one 2-bar challenge for ${meter.label}", twoBarPatterns.isNotEmpty())
            twoBarPatterns.forEach { pattern ->
                assertEquals(2, pattern.measureCount)
                assertEquals(meter.beatsPerMeasure * 2.0, pattern.expectedTotalBeats, 1e-6)
                assertEquals(pattern.expectedTotalBeats, pattern.totalBeats, 1e-6)
                assertTrue(pattern.expectedTapBeats.isNotEmpty())

                val barBeats = meter.beatsPerMeasure.toDouble()
                pattern.events.forEach { event ->
                    val barIndex = kotlin.math.floor((event.beatOffset + 1e-6) / barBeats).toInt()
                    val barEnd = (barIndex + 1) * barBeats
                    assertTrue(
                        "Event ${event.beatOffset}+${event.durationBeats} crossed bar boundary in ${pattern.id}",
                        event.beatOffset + event.durationBeats <= barEnd + 1e-6,
                    )
                }
            }
        }
    }

    @Test
    fun comboStreakIncrementsAtEightyPercentAndResetsBelowThreshold() {
        assertEquals(1, RhythmScorer.nextComboStreak(currentComboStreak = 0, accuracyPercent = 80))
        assertEquals(3, RhythmScorer.nextComboStreak(currentComboStreak = 2, accuracyPercent = 96))
        assertEquals(0, RhythmScorer.nextComboStreak(currentComboStreak = 4, accuracyPercent = 79))
        assertEquals(0, RhythmScorer.nextComboStreak(currentComboStreak = 3, accuracyPercent = 0))

        assertEquals(1.0, RhythmScorer.comboMultiplierFor(0), 1e-6)
        assertEquals(1.0, RhythmScorer.comboMultiplierFor(1), 1e-6)
        assertEquals(1.25, RhythmScorer.comboMultiplierFor(2), 1e-6)
        assertEquals(1.5, RhythmScorer.comboMultiplierFor(3), 1e-6)
        assertEquals(1.5, RhythmScorer.comboMultiplierFor(4), 1e-6)
        assertEquals(2.0, RhythmScorer.comboMultiplierFor(5), 1e-6)
        assertEquals(2.0, RhythmScorer.comboMultiplierFor(8), 1e-6)
    }

    @Test
    fun comboMultipliersAndTwoBarBonusScaleXpAccurately() {
        val twoBar = RhythmDrillCatalog.twoBarChallenges.first { it.id == "rhythm_4_4_2bar_phrase" }
        val perfectTaps = RhythmScorer.expectedTapTimesMs(twoBar, bpm = 120)

        val run1 = RhythmScorer.evaluateDrill(twoBar, bpm = 120, tapTimesMs = perfectTaps, currentComboStreak = 0)
        assertEquals(100, run1.accuracyPercent)
        assertEquals(1, run1.comboStreak)
        assertEquals(1.0, run1.comboMultiplier, 1e-6)
        assertEquals(25, run1.xpEarned) // 20 base + 5 two-bar bonus

        val run2 = RhythmScorer.evaluateDrill(twoBar, bpm = 120, tapTimesMs = perfectTaps, currentComboStreak = 1)
        assertEquals(2, run2.comboStreak)
        assertEquals(1.25, run2.comboMultiplier, 1e-6)
        assertEquals(31, run2.xpEarned) // 25 * 1.25 = 31.25 -> 31

        val run3 = RhythmScorer.evaluateDrill(twoBar, bpm = 120, tapTimesMs = perfectTaps, currentComboStreak = 2)
        assertEquals(3, run3.comboStreak)
        assertEquals(1.5, run3.comboMultiplier, 1e-6)
        assertEquals(38, run3.xpEarned) // 25 * 1.5 = 37.5 -> 38

        val run5Dictation = RhythmScorer.evaluateDrill(
            twoBar,
            bpm = 120,
            tapTimesMs = perfectTaps,
            practiceStyle = RhythmPracticeStyle.EarDictation,
            currentComboStreak = 4,
        )
        assertEquals(5, run5Dictation.comboStreak)
        assertEquals(2.0, run5Dictation.comboMultiplier, 1e-6)
        assertEquals(70, run5Dictation.xpEarned) // (20 + 10 + 5) * 2.0 = 70

        val resetRun = RhythmScorer.evaluateDrill(twoBar, bpm = 120, tapTimesMs = emptyList(), currentComboStreak = 4)
        assertEquals(0, resetRun.accuracyPercent)
        assertEquals(0, resetRun.comboStreak)
        assertEquals(1.0, resetRun.comboMultiplier, 1e-6)
        assertEquals(5, resetRun.xpEarned)
    }

    @Test
    fun twoBarExpectedTapTimesSpanContinuousSecondMeasure() {
        val phrase = RhythmDrillCatalog.twoBarChallenges.first { it.id == "rhythm_4_4_2bar_phrase" }
        assertEquals(
            listOf(0.0, 1.0, 1.5, 2.0, 4.0, 4.5, 5.0, 6.0),
            phrase.expectedTapBeats,
        )
        assertEquals(
            listOf(0L, 500L, 750L, 1000L, 2000L, 2250L, 2500L, 3000L),
            RhythmScorer.expectedTapTimesMs(phrase, bpm = 120),
        )

        val march = RhythmDrillCatalog.twoBarChallenges.first { it.id == "rhythm_2_4_2bar_march" }
        assertEquals(
            listOf(0.0, 0.5, 1.0, 3.0, 3.5),
            march.expectedTapBeats,
        )
    }

    @Test
    fun comboTierClassifiesBestComboMilestonesAccurately() {
        assertEquals(RhythmComboTier.Ready, RhythmComboTier.forCombo(0))
        assertEquals(RhythmComboTier.Ready, RhythmComboTier.forCombo(1))
        assertEquals("1.0×", RhythmComboTier.Ready.multiplierLabel)

        assertEquals(RhythmComboTier.LockedIn, RhythmComboTier.forCombo(2))
        assertEquals("Locked In", RhythmComboTier.LockedIn.label)
        assertEquals("1.25×", RhythmComboTier.LockedIn.multiplierLabel)

        assertEquals(RhythmComboTier.InThePocket, RhythmComboTier.forCombo(3))
        assertEquals(RhythmComboTier.InThePocket, RhythmComboTier.forCombo(4))
        assertEquals("In The Pocket", RhythmComboTier.InThePocket.label)
        assertEquals("1.5×", RhythmComboTier.InThePocket.multiplierLabel)

        assertEquals(RhythmComboTier.GrooveMaster, RhythmComboTier.forCombo(5))
        assertEquals(RhythmComboTier.GrooveMaster, RhythmComboTier.forCombo(9))
        assertEquals("Groove Master", RhythmComboTier.GrooveMaster.label)
        assertEquals("2.0×", RhythmComboTier.GrooveMaster.multiplierLabel)
    }

    @Test
    fun twoBarMilestoneProgressCountsOnlyValidTwoBarIdsAndTracksMasteredMeters() {
        val emptyProgress = RhythmDrillCatalog.twoBarMilestoneProgress(emptySet())
        assertEquals(0, emptyProgress.completedCount)
        assertEquals(5, emptyProgress.totalCount)
        assertTrue(emptyProgress.masteredMeters.isEmpty())
        assertEquals(0f, emptyProgress.progressFraction, 1e-6f)
        assertEquals("0 / 5 phrases mastered (score 80%+)", emptyProgress.statusLabel)

        val ignoredIdsProgress = RhythmDrillCatalog.twoBarMilestoneProgress(
            setOf("rhythm_4_4_quarters", "unknown_pattern_id"),
        )
        assertEquals(0, ignoredIdsProgress.completedCount)
        assertTrue(ignoredIdsProgress.masteredMeters.isEmpty())

        val partialProgress = RhythmDrillCatalog.twoBarMilestoneProgress(
            setOf("rhythm_4_4_2bar_phrase", "rhythm_3_4_2bar_waltz", "rhythm_4_4_quarters"),
        )
        assertEquals(2, partialProgress.completedCount)
        assertEquals(5, partialProgress.totalCount)
        assertEquals(
            setOf(MetronomeTimeSignature.FourFour, MetronomeTimeSignature.ThreeFour),
            partialProgress.masteredMeters,
        )
        assertEquals(0.4f, partialProgress.progressFraction, 1e-6f)
        assertEquals("2 / 5 2-bar phrases mastered", partialProgress.statusLabel)

        val allIds = RhythmDrillCatalog.twoBarChallenges.map { it.id }.toSet()
        val fullProgress = RhythmDrillCatalog.twoBarMilestoneProgress(allIds)
        assertEquals(5, fullProgress.completedCount)
        assertEquals(5, fullProgress.totalCount)
        assertEquals(RhythmDrillCatalog.twoBarSupportedMeters.toSet(), fullProgress.masteredMeters)
        assertEquals(1.0f, fullProgress.progressFraction, 1e-6f)
        assertEquals("All 5 2-bar phrases mastered!", fullProgress.statusLabel)
    }

    @Test
    fun isTwoBarChallengeDistinguishesTwoBarFromOneBarPatterns() {
        RhythmDrillCatalog.twoBarChallenges.forEach { challenge ->
            assertTrue(
                "Expected ${challenge.id} to be recognized as 2-bar challenge",
                RhythmDrillCatalog.isTwoBarChallenge(challenge.id),
            )
        }
        RhythmDrillCatalog.patterns.forEach { oneBar ->
            assertEquals(
                "Expected ${oneBar.id} NOT to be classified as 2-bar challenge",
                false,
                RhythmDrillCatalog.isTwoBarChallenge(oneBar.id),
            )
        }
    }

    @Test
    fun tripletsSixteenthsDottedFiguresAndSwingFeelCalculateExactTimings() {
        val triplets = RhythmDrillCatalog.patterns.first { it.id == "rhythm_4_4_triplets" }
        assertEquals(4.0, triplets.totalBeats, 1e-6)
        assertEquals(
            listOf(0L, 500L, 667L, 833L, 1000L, 1500L, 1667L, 1833L),
            RhythmScorer.expectedTapTimesMs(triplets, bpm = 120),
        )

        val sixteenths = RhythmDrillCatalog.patterns.first { it.id == "rhythm_4_4_sixteenths" }
        assertEquals(4.0, sixteenths.totalBeats, 1e-6)
        assertEquals(
            listOf(0L, 125L, 250L, 375L, 500L, 1000L, 1125L, 1250L, 1375L, 1500L),
            RhythmScorer.expectedTapTimesMs(sixteenths, bpm = 120),
        )

        val dotted16th = RhythmDrillCatalog.patterns.first { it.id == "rhythm_4_4_dotted_sixteenth" }
        assertEquals(4.0, dotted16th.totalBeats, 1e-6)
        assertEquals(
            listOf(0L, 375L, 500L, 1000L, 1375L, 1500L),
            RhythmScorer.expectedTapTimesMs(dotted16th, bpm = 120),
        )

        val eighths = RhythmDrillCatalog.patterns.first { it.id == "rhythm_4_4_eighths" }
        val swungTimes = RhythmScorer.expectedTapTimesMs(eighths, bpm = 120, swingEnabled = true)
        assertEquals(listOf(0L, 500L, 833L, 1000L, 1500L, 1833L), swungTimes)
        val swungScore = RhythmScorer.evaluateDrill(eighths, bpm = 120, tapTimesMs = swungTimes, swingEnabled = true)
        assertEquals(100, swungScore.accuracyPercent)
    }
}
