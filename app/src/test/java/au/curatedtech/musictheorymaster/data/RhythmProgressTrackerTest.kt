package au.curatedtech.musictheorymaster.data

import au.curatedtech.musictheorymaster.model.RhythmDrillCatalog
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class RhythmProgressTrackerTest {

    @Test
    fun incrementsCompletedCountAndKeepsBestRhythmAccuracyMonotonic() {
        val afterFirst = RhythmProgressTracker.recordDrillResult(
            snapshot = RhythmProgressSnapshot(),
            accuracyPercent = 92,
        )
        assertEquals(1, afterFirst.rhythmDrillsCompleted)
        assertEquals(92, afterFirst.bestRhythmAccuracy)
        assertEquals(0, afterFirst.bestDictationAccuracy)

        val afterLower = RhythmProgressTracker.recordDrillResult(
            snapshot = afterFirst,
            accuracyPercent = 74,
        )
        assertEquals(2, afterLower.rhythmDrillsCompleted)
        assertEquals(92, afterLower.bestRhythmAccuracy)
    }

    @Test
    fun updatesBestDictationAccuracyOnlyForDictationDrills() {
        val sightRead = RhythmProgressTracker.recordDrillResult(
            snapshot = RhythmProgressSnapshot(),
            accuracyPercent = 98,
            isDictation = false,
        )
        assertEquals(98, sightRead.bestRhythmAccuracy)
        assertEquals(0, sightRead.bestDictationAccuracy)

        val firstDictation = RhythmProgressTracker.recordDrillResult(
            snapshot = sightRead,
            accuracyPercent = 84,
            isDictation = true,
        )
        assertEquals(84, firstDictation.bestDictationAccuracy)

        val lowerDictation = RhythmProgressTracker.recordDrillResult(
            snapshot = firstDictation,
            accuracyPercent = 65,
            isDictation = true,
        )
        assertEquals(84, lowerDictation.bestDictationAccuracy)
    }

    @Test
    fun retainsPeakComboStreakAcrossLaterComboResets() {
        val peak = RhythmProgressTracker.recordDrillResult(
            snapshot = RhythmProgressSnapshot(),
            accuracyPercent = 95,
            comboStreak = 4,
        )
        assertEquals(4, peak.bestRhythmCombo)

        val afterReset = RhythmProgressTracker.recordDrillResult(
            snapshot = peak,
            accuracyPercent = 50,
            comboStreak = 0,
        )
        assertEquals(4, afterReset.bestRhythmCombo)

        val higherPeak = RhythmProgressTracker.recordDrillResult(
            snapshot = afterReset,
            accuracyPercent = 100,
            comboStreak = 6,
        )
        assertEquals(6, higherPeak.bestRhythmCombo)
    }

    @Test
    fun unlocksValidTwoBarChallengeOnlyAtOrAboveEightyPercent() {
        val belowThreshold = RhythmProgressTracker.recordDrillResult(
            snapshot = RhythmProgressSnapshot(),
            accuracyPercent = 79,
            completedTwoBarId = "rhythm_4_4_2bar_phrase",
        )
        assertTrue(belowThreshold.completedTwoBarIds.isEmpty())

        val atThreshold = RhythmProgressTracker.recordDrillResult(
            snapshot = belowThreshold,
            accuracyPercent = 80,
            completedTwoBarId = "rhythm_4_4_2bar_phrase",
        )
        assertEquals(setOf("rhythm_4_4_2bar_phrase"), atThreshold.completedTwoBarIds)
    }

    @Test
    fun ignoresOneBarAndUnknownIdsWhenRecordingTwoBarMastery() {
        val afterOneBar = RhythmProgressTracker.recordDrillResult(
            snapshot = RhythmProgressSnapshot(),
            accuracyPercent = 100,
            completedTwoBarId = "rhythm_4_4_quarters",
        )
        assertTrue(afterOneBar.completedTwoBarIds.isEmpty())

        val afterUnknown = RhythmProgressTracker.recordDrillResult(
            snapshot = afterOneBar,
            accuracyPercent = 100,
            completedTwoBarId = "non_existent_rhythm_id",
        )
        assertTrue(afterUnknown.completedTwoBarIds.isEmpty())
    }

    @Test
    fun accumulatesAllFiveTwoBarChallengesAcrossMetersAndClampsInvalidInputs() {
        var current = RhythmProgressSnapshot()
        RhythmDrillCatalog.twoBarChallenges.forEachIndexed { idx, challenge ->
            current = RhythmProgressTracker.recordDrillResult(
                snapshot = current,
                accuracyPercent = 115,
                isDictation = idx % 2 == 0,
                comboStreak = -3,
                completedTwoBarId = challenge.id,
            )
        }
        assertEquals(5, current.rhythmDrillsCompleted)
        assertEquals(100, current.bestRhythmAccuracy)
        assertEquals(100, current.bestDictationAccuracy)
        assertEquals(0, current.bestRhythmCombo)
        assertEquals(
            RhythmDrillCatalog.twoBarChallenges.map { it.id }.toSet(),
            current.completedTwoBarIds,
        )
    }
}
