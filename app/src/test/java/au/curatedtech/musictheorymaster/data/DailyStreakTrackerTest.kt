package au.curatedtech.musictheorymaster.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.DayOfWeek
import java.time.LocalDate

class DailyStreakTrackerTest {

    private val dec2 = LocalDate.of(2026, 12, 2) // Wednesday

    @Test
    fun unseededSnapshotSeedsCurrentDayAndPreservesStarterStreak() {
        val raw = DailyStreakSnapshot(
            dailyXpEarned = 45,
            dailyExercisesDone = 4,
            streakDays = 14,
            lastPracticeDateIso = "",
            dailyCounterDateIso = "",
            practicedDatesIso = emptySet(),
        )

        val reconciled = DailyStreakTracker.reconcileForDate(raw, today = dec2)

        assertEquals(45, reconciled.dailyXpEarned)
        assertEquals(4, reconciled.dailyExercisesDone)
        assertEquals(14, reconciled.streakDays)
        assertEquals("2026-12-02", reconciled.lastPracticeDateIso)
        assertEquals("2026-12-02", reconciled.dailyCounterDateIso)
        assertEquals(7, reconciled.practicedDatesIso.size)
        assertTrue("2026-12-02" in reconciled.practicedDatesIso)
        assertTrue("2026-11-26" in reconciled.practicedDatesIso)
    }

    @Test
    fun sameDayReconcilePreservesDailyXpAndStreak() {
        val raw = DailyStreakSnapshot(
            dailyXpEarned = 55,
            dailyExercisesDone = 3,
            streakDays = 8,
            lastPracticeDateIso = "2026-12-02",
            dailyCounterDateIso = "2026-12-02",
            practicedDatesIso = setOf("2026-12-01", "2026-12-02"),
        )

        val reconciled = DailyStreakTracker.reconcileForDate(raw, today = dec2)

        assertEquals(raw, reconciled)
    }

    @Test
    fun nextDayRolloverResetsDailyCountersAndKeepsActiveStreakAlive() {
        val dec1Snapshot = DailyStreakSnapshot(
            dailyXpEarned = 60,
            dailyExercisesDone = 5,
            streakDays = 14,
            lastPracticeDateIso = "2026-12-01",
            dailyCounterDateIso = "2026-12-01",
            practicedDatesIso = setOf("2026-11-30", "2026-12-01"),
        )

        val reconciled = DailyStreakTracker.reconcileForDate(dec1Snapshot, today = dec2)

        assertEquals(0, reconciled.dailyXpEarned)
        assertEquals(0, reconciled.dailyExercisesDone)
        assertEquals(14, reconciled.streakDays)
        assertEquals("2026-12-01", reconciled.lastPracticeDateIso)
        assertEquals("2026-12-02", reconciled.dailyCounterDateIso)
        assertEquals(setOf("2026-11-30", "2026-12-01"), reconciled.practicedDatesIso)
    }

    @Test
    fun twoDayGapResetsStreakAndDailyCountersToZero() {
        val nov30Snapshot = DailyStreakSnapshot(
            dailyXpEarned = 40,
            dailyExercisesDone = 3,
            streakDays = 14,
            lastPracticeDateIso = "2026-11-30",
            dailyCounterDateIso = "2026-11-30",
            practicedDatesIso = setOf("2026-11-30"),
        )

        val reconciled = DailyStreakTracker.reconcileForDate(nov30Snapshot, today = dec2)

        assertEquals(0, reconciled.dailyXpEarned)
        assertEquals(0, reconciled.dailyExercisesDone)
        assertEquals(0, reconciled.streakDays)
        assertEquals("2026-11-30", reconciled.lastPracticeDateIso)
        assertEquals("2026-12-02", reconciled.dailyCounterDateIso)
    }

    @Test
    fun practiceOnConsecutiveDayIncrementsStreakOnceAndPreventsSameDayDoubleIncrement() {
        val yesterdaySnapshot = DailyStreakSnapshot(
            dailyXpEarned = 60,
            dailyExercisesDone = 5,
            streakDays = 14,
            lastPracticeDateIso = "2026-12-01",
            dailyCounterDateIso = "2026-12-01",
            practicedDatesIso = setOf("2026-12-01"),
        )

        val firstPracticeToday = DailyStreakTracker.recordPracticeActivity(
            snapshot = yesterdaySnapshot,
            today = dec2,
            xpGain = 10,
            exercisesIncrement = 0,
        )
        assertEquals(15, firstPracticeToday.streakDays)
        assertEquals(10, firstPracticeToday.dailyXpEarned)
        assertEquals(0, firstPracticeToday.dailyExercisesDone)
        assertEquals("2026-12-02", firstPracticeToday.lastPracticeDateIso)
        assertEquals(setOf("2026-12-01", "2026-12-02"), firstPracticeToday.practicedDatesIso)

        val secondPracticeToday = DailyStreakTracker.recordPracticeActivity(
            snapshot = firstPracticeToday,
            today = dec2,
            xpGain = 20,
            exercisesIncrement = 1,
        )
        assertEquals(15, secondPracticeToday.streakDays)
        assertEquals(30, secondPracticeToday.dailyXpEarned)
        assertEquals(1, secondPracticeToday.dailyExercisesDone)
    }

    @Test
    fun practiceAfterMissedDayRestartsStreakAtOne() {
        val staleSnapshot = DailyStreakSnapshot(
            dailyXpEarned = 40,
            dailyExercisesDone = 3,
            streakDays = 14,
            lastPracticeDateIso = "2026-11-29",
            dailyCounterDateIso = "2026-11-29",
            practicedDatesIso = setOf("2026-11-29"),
        )

        val updated = DailyStreakTracker.recordPracticeActivity(
            snapshot = staleSnapshot,
            today = dec2,
            xpGain = 15,
            exercisesIncrement = 1,
        )

        assertEquals(1, updated.streakDays)
        assertEquals(15, updated.dailyXpEarned)
        assertEquals(1, updated.dailyExercisesDone)
        assertEquals("2026-12-02", updated.lastPracticeDateIso)
        assertTrue("2026-12-02" in updated.practicedDatesIso)
    }

    @Test
    fun clockMovedBackwardsDoesNotResetStreakOrCounters() {
        val futureDatedSnapshot = DailyStreakSnapshot(
            dailyXpEarned = 35,
            dailyExercisesDone = 2,
            streakDays = 10,
            lastPracticeDateIso = "2026-12-05",
            dailyCounterDateIso = "2026-12-05",
            practicedDatesIso = setOf("2026-12-04", "2026-12-05"),
        )

        val reconciled = DailyStreakTracker.reconcileForDate(futureDatedSnapshot, today = dec2)

        assertEquals(futureDatedSnapshot, reconciled)
    }

    @Test
    fun buildWeekDayStatesMapsMondayThroughSundayAccurately() {
        assertEquals(DayOfWeek.WEDNESDAY, dec2.dayOfWeek)
        val states = DailyStreakTracker.buildWeekDayStates(
            practicedDatesIso = setOf("2026-11-30", "2026-12-01"),
            streakDays = 2,
            practicedTodayFallback = false,
            today = dec2,
        )

        assertEquals(listOf("M", "T", "W", "T", "F", "S", "S"), states.map { it.label })
        assertEquals("2026-11-30", states[0].dateIso)
        assertTrue(states[0].isCompleted)
        assertFalse(states[0].isToday)

        assertEquals("2026-12-01", states[1].dateIso)
        assertTrue(states[1].isCompleted)
        assertFalse(states[1].isToday)

        assertEquals("2026-12-02", states[2].dateIso)
        assertTrue(states[2].isToday)
        assertFalse(states[2].isCompleted)

        assertEquals("2026-12-06", states[6].dateIso)
        assertFalse(states[6].isCompleted)
    }

    @Test
    fun dailyGoalPresetResolvesSupportedTargetsAndFallsBackToRegular() {
        assertEquals(listOf(30, 60, 90, 120), DailyGoalPreset.supportedXpTargets)
        assertEquals(DailyGoalPreset.Casual, DailyGoalPreset.fromXp(30))
        assertEquals(3, DailyGoalPreset.fromXp(30).exerciseTarget)
        assertEquals(DailyGoalPreset.Regular, DailyGoalPreset.fromXp(60))
        assertEquals(5, DailyGoalPreset.fromXp(60).exerciseTarget)
        assertEquals(DailyGoalPreset.Serious, DailyGoalPreset.fromXp(90))
        assertEquals(7, DailyGoalPreset.fromXp(90).exerciseTarget)
        assertEquals(DailyGoalPreset.Intense, DailyGoalPreset.fromXp(120))
        assertEquals(10, DailyGoalPreset.fromXp(120).exerciseTarget)
        assertEquals(DailyGoalPreset.Regular, DailyGoalPreset.fromXp(999))
    }

    @Test
    fun userProgressRecalculatesRingFractionAndXpLeftAcrossAllGoalPresets() {
        val casual = UserProgress(dailyXpEarned = 45, dailyTargetXp = 30, dailyTargetExercises = 3)
        assertEquals(1.0f, casual.dailyProgressFraction, 1e-4f)
        assertEquals(100, casual.dailyPercentInt)
        assertEquals(0, casual.xpLeftToday)

        val regular = UserProgress(dailyXpEarned = 45, dailyTargetXp = 60, dailyTargetExercises = 5)
        assertEquals(0.75f, regular.dailyProgressFraction, 1e-4f)
        assertEquals(75, regular.dailyPercentInt)
        assertEquals(15, regular.xpLeftToday)

        val serious = UserProgress(dailyXpEarned = 45, dailyTargetXp = 90, dailyTargetExercises = 7)
        assertEquals(0.50f, serious.dailyProgressFraction, 1e-4f)
        assertEquals(50, serious.dailyPercentInt)
        assertEquals(45, serious.xpLeftToday)

        val intense = UserProgress(dailyXpEarned = 45, dailyTargetXp = 120, dailyTargetExercises = 10)
        assertEquals(0.375f, intense.dailyProgressFraction, 1e-4f)
        assertEquals(38, intense.dailyPercentInt)
        assertEquals(75, intense.xpLeftToday)
    }
}
