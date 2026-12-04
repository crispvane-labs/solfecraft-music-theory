package au.curatedtech.musictheorymaster.notifications

import au.curatedtech.musictheorymaster.data.UserProgress
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.ZoneId
import java.time.ZonedDateTime

class PracticeReminderSchedulerTest {

    private val melbourneZone: ZoneId = ZoneId.of("Australia/Melbourne")

    @Test
    fun computeInitialDelayMillisReturnsExactDeltaForLaterToday() {
        val nowMillis = ZonedDateTime.of(2026, 12, 2, 14, 0, 0, 0, melbourneZone)
            .toInstant()
            .toEpochMilli()

        val delay = PracticeReminderScheduler.computeInitialDelayMillis(
            nowMillis = nowMillis,
            targetHour = 19,
            targetMinute = 30,
            zoneId = melbourneZone,
        )

        assertEquals(19_800_000L, delay)
    }

    @Test
    fun computeInitialDelayMillisRollsToTomorrowWhenTimePassed() {
        val nowMillis = ZonedDateTime.of(2026, 12, 2, 21, 0, 0, 0, melbourneZone)
            .toInstant()
            .toEpochMilli()

        val delay = PracticeReminderScheduler.computeInitialDelayMillis(
            nowMillis = nowMillis,
            targetHour = 19,
            targetMinute = 30,
            zoneId = melbourneZone,
        )

        assertEquals(81_000_000L, delay)
    }

    @Test
    fun computeInitialDelayMillisRollsToTomorrowOnExactTimeMatch() {
        val nowMillis = ZonedDateTime.of(2026, 12, 2, 19, 30, 0, 0, melbourneZone)
            .toInstant()
            .toEpochMilli()

        val delay = PracticeReminderScheduler.computeInitialDelayMillis(
            nowMillis = nowMillis,
            targetHour = 19,
            targetMinute = 30,
            zoneId = melbourneZone,
        )

        assertEquals(86_400_000L, delay)
    }

    @Test
    fun shiftReminderTimeWrapsCleanlyAcrossMidnight() {
        assertEquals(0 to 0, PracticeReminderScheduler.shiftReminderTime(23, 45, 15))
        assertEquals(23 to 45, PracticeReminderScheduler.shiftReminderTime(0, 0, -15))
        assertEquals(19 to 45, PracticeReminderScheduler.shiftReminderTime(19, 30, 15))
    }

    @Test
    fun formatReminderTimeFormatsMidnightNoonAndEvening() {
        assertEquals("12:05 AM", PracticeReminderScheduler.formatReminderTime(0, 5))
        assertEquals("8:00 AM", PracticeReminderScheduler.formatReminderTime(8, 0))
        assertEquals("12:30 PM", PracticeReminderScheduler.formatReminderTime(12, 30))
        assertEquals("7:30 PM", PracticeReminderScheduler.formatReminderTime(19, 30))
    }

    @Test
    fun buildReminderCopyAdaptsToRemainingXpAndCompletedGoal() {
        val incomplete = UserProgress(
            xpTotal = 1280,
            dailyXpEarned = 45,
            dailyTargetXp = 60,
            streakDays = 14,
            activeLessonId = "unit_3_major_scale",
        )
        val dailyCopy = PracticeReminderScheduler.buildReminderCopy(incomplete, isPreview = false)
        assertEquals("Keep your 14-day streak alive!", dailyCopy.title)
        assertTrue(dailyCopy.body.contains("15 XP left today"))
        assertTrue(dailyCopy.body.contains("C Major Scale Formula"))

        val previewCopy = PracticeReminderScheduler.buildReminderCopy(incomplete, isPreview = true)
        assertEquals("Preview: Keep your 14-day streak alive!", previewCopy.title)

        val completed = UserProgress(
            dailyXpEarned = 60,
            dailyTargetXp = 60,
            streakDays = 21,
            activeLessonId = "unit_5_seventh_chords",
        )
        val completedCopy = PracticeReminderScheduler.buildReminderCopy(completed, isPreview = false)
        assertEquals("21-day streak going strong!", completedCopy.title)
        assertTrue(completedCopy.body.contains("Daily target complete!"))
        assertTrue(completedCopy.body.contains("Triads & Seventh Chords"))
    }

    @Test
    fun buildReminderCopyHandlesZeroDayStreakGracefully() {
        val resetStreak = UserProgress(
            dailyXpEarned = 0,
            dailyTargetXp = 60,
            streakDays = 0,
            activeLessonId = "unit_3_major_scale",
        )
        val copy = PracticeReminderScheduler.buildReminderCopy(resetStreak, isPreview = false)
        assertEquals("Start a new practice streak today!", copy.title)
        assertTrue(copy.body.contains("60 XP to hit today's target"))
        assertTrue(copy.body.contains("C Major Scale Formula"))
    }
}
