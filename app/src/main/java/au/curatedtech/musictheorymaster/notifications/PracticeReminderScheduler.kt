package au.curatedtech.musictheorymaster.notifications

import android.content.Context
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import au.curatedtech.musictheorymaster.data.UserProgress
import au.curatedtech.musictheorymaster.model.MusicTheoryCatalog
import java.time.Duration
import java.time.Instant
import java.time.ZoneId
import java.time.ZonedDateTime
import java.util.Locale
import java.util.concurrent.TimeUnit

data class ReminderPreset(
    val label: String,
    val hour: Int,
    val minute: Int,
)

data class ReminderNotificationCopy(
    val title: String,
    val body: String,
)

object PracticeReminderScheduler {

    const val UNIQUE_WORK_NAME = "cadence_daily_practice_streak_reminder"

    val presets: List<ReminderPreset> = listOf(
        ReminderPreset(label = "8:00 AM", hour = 8, minute = 0),
        ReminderPreset(label = "12:30 PM", hour = 12, minute = 30),
        ReminderPreset(label = "7:30 PM", hour = 19, minute = 30),
        ReminderPreset(label = "9:00 PM", hour = 21, minute = 0),
    )

    fun computeInitialDelayMillis(
        nowMillis: Long,
        targetHour: Int,
        targetMinute: Int,
        zoneId: ZoneId = ZoneId.systemDefault(),
    ): Long {
        val hour = targetHour.coerceIn(0, 23)
        val minute = targetMinute.coerceIn(0, 59)
        val now = ZonedDateTime.ofInstant(Instant.ofEpochMilli(nowMillis), zoneId)
        var next = now.withHour(hour).withMinute(minute).withSecond(0).withNano(0)
        if (!next.isAfter(now)) {
            next = next.plusDays(1)
        }
        return Duration.between(now, next).toMillis().coerceAtLeast(1_000L)
    }

    fun shiftReminderTime(
        hour: Int,
        minute: Int,
        deltaMinutes: Int,
    ): Pair<Int, Int> {
        val clampedHour = hour.coerceIn(0, 23)
        val clampedMinute = minute.coerceIn(0, 59)
        val total = ((clampedHour * 60 + clampedMinute + deltaMinutes) % 1440 + 1440) % 1440
        return (total / 60) to (total % 60)
    }

    fun formatReminderTime(hour: Int, minute: Int): String {
        val clampedHour = hour.coerceIn(0, 23)
        val clampedMinute = minute.coerceIn(0, 59)
        val period = if (clampedHour < 12) "AM" else "PM"
        val displayHour = when (val mod = clampedHour % 12) {
            0 -> 12
            else -> mod
        }
        return "%d:%02d %s".format(Locale.US, displayHour, clampedMinute, period)
    }

    fun buildReminderCopy(
        progress: UserProgress,
        isPreview: Boolean = false,
    ): ReminderNotificationCopy {
        val activeLesson = MusicTheoryCatalog.lessonById(progress.activeLessonId)
        val prefix = if (isPreview) "Preview: " else ""
        return when {
            progress.xpLeftToday > 0 && progress.streakDays <= 0 -> ReminderNotificationCopy(
                title = "${prefix}Start a new practice streak today!",
                body = "Jump into ${activeLesson.title} or a 5-min ear workout — ${progress.xpLeftToday} XP to hit today's target.",
            )
            progress.xpLeftToday > 0 -> ReminderNotificationCopy(
                title = "${prefix}Keep your ${progress.streakDays}-day streak alive!",
                body = "Only ${progress.xpLeftToday} XP left today — jump into ${activeLesson.title} or a 5-min ear workout.",
            )
            else -> ReminderNotificationCopy(
                title = "${prefix}${progress.streakDays}-day streak going strong!",
                body = "Daily target complete! Keep your ear sharp with ${activeLesson.title} or Speed Note Reader.",
            )
        }
    }

    fun scheduleDailyReminder(
        context: Context,
        hour: Int,
        minute: Int,
    ) {
        PracticeNotificationHelper.ensureChannel(context)
        val delayMs = computeInitialDelayMillis(
            nowMillis = System.currentTimeMillis(),
            targetHour = hour,
            targetMinute = minute,
        )
        val request = PeriodicWorkRequestBuilder<DailyPracticeReminderWorker>(24, TimeUnit.HOURS)
            .setInitialDelay(delayMs, TimeUnit.MILLISECONDS)
            .addTag(UNIQUE_WORK_NAME)
            .build()
        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            UNIQUE_WORK_NAME,
            ExistingPeriodicWorkPolicy.UPDATE,
            request,
        )
    }

    fun cancelDailyReminder(context: Context) {
        WorkManager.getInstance(context).cancelUniqueWork(UNIQUE_WORK_NAME)
    }
}
