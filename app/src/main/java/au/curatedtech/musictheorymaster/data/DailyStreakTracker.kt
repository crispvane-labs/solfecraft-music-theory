package au.curatedtech.musictheorymaster.data

import java.time.DayOfWeek
import java.time.LocalDate
import java.time.temporal.ChronoUnit
import java.time.temporal.TemporalAdjusters

enum class DailyGoalPreset(
    val xpTarget: Int,
    val exerciseTarget: Int,
    val label: String,
    val subtitle: String,
) {
    Casual(xpTarget = 30, exerciseTarget = 3, label = "30 XP", subtitle = "Casual"),
    Regular(xpTarget = 60, exerciseTarget = 5, label = "60 XP", subtitle = "Regular"),
    Serious(xpTarget = 90, exerciseTarget = 7, label = "90 XP", subtitle = "Serious"),
    Intense(xpTarget = 120, exerciseTarget = 10, label = "120 XP", subtitle = "Intense"),
    ;

    companion object {
        val supportedXpTargets: List<Int> = entries.map { it.xpTarget }

        fun fromXp(xp: Int): DailyGoalPreset = entries.firstOrNull { it.xpTarget == xp } ?: Regular
    }
}

data class DailyStreakSnapshot(
    val dailyXpEarned: Int,
    val dailyExercisesDone: Int,
    val streakDays: Int,
    val lastPracticeDateIso: String = "",
    val dailyCounterDateIso: String = "",
    val practicedDatesIso: Set<String> = emptySet(),
)

data class WeekDayStatus(
    val label: String,
    val dateIso: String,
    val isToday: Boolean,
    val isCompleted: Boolean,
)

object DailyStreakTracker {

    fun parseIsoDateOrNull(iso: String): LocalDate? {
        if (iso.isBlank()) return null
        return runCatching { LocalDate.parse(iso) }.getOrNull()
    }

    fun prunePracticedDates(
        datesIso: Set<String>,
        today: LocalDate,
    ): Set<String> {
        val minDate = today.minusDays(13)
        val maxDate = today.plusDays(1)
        return datesIso.mapNotNull { iso ->
            val parsed = parseIsoDateOrNull(iso) ?: return@mapNotNull null
            if (!parsed.isBefore(minDate) && !parsed.isAfter(maxDate)) {
                parsed.toString()
            } else {
                null
            }
        }.toSet()
    }

    fun seedPracticedDatesForStreak(
        streakDays: Int,
        today: LocalDate,
        practicedToday: Boolean,
    ): Set<String> {
        if (streakDays <= 0) return emptySet()
        val count = streakDays.coerceAtMost(7)
        return if (practicedToday) {
            (0 until count).map { offset -> today.minusDays(offset.toLong()).toString() }.toSet()
        } else {
            (1..count).map { offset -> today.minusDays(offset.toLong()).toString() }.toSet()
        }
    }

    fun reconcileForDate(
        snapshot: DailyStreakSnapshot,
        today: LocalDate = LocalDate.now(),
    ): DailyStreakSnapshot {
        val todayIso = today.toString()
        val storedDailyDate = parseIsoDateOrNull(snapshot.dailyCounterDateIso)
        val storedLastPractice = parseIsoDateOrNull(snapshot.lastPracticeDateIso)

        if (storedDailyDate == null) {
            val practicedToday = snapshot.dailyXpEarned > 0 || snapshot.dailyExercisesDone > 0
            val effectiveLastPractice = storedLastPractice
                ?: if (practicedToday) today else if (snapshot.streakDays > 0) today.minusDays(1) else null
            val effectiveDates = if (snapshot.practicedDatesIso.isNotEmpty()) {
                prunePracticedDates(snapshot.practicedDatesIso, today)
            } else {
                seedPracticedDatesForStreak(
                    streakDays = snapshot.streakDays,
                    today = today,
                    practicedToday = practicedToday,
                )
            }
            return snapshot.copy(
                lastPracticeDateIso = effectiveLastPractice?.toString().orEmpty(),
                dailyCounterDateIso = todayIso,
                practicedDatesIso = effectiveDates,
            )
        }

        if (storedDailyDate.isAfter(today)) {
            return snapshot
        }

        if (storedDailyDate == today) {
            val streakStillValid = if (storedLastPractice == null) {
                snapshot.streakDays
            } else if (ChronoUnit.DAYS.between(storedLastPractice, today) >= 2L) {
                0
            } else {
                snapshot.streakDays
            }
            return snapshot.copy(
                streakDays = streakStillValid,
                practicedDatesIso = prunePracticedDates(snapshot.practicedDatesIso, today),
            )
        }

        val rolledStreak = when {
            storedLastPractice == null -> 0
            ChronoUnit.DAYS.between(storedLastPractice, today) >= 2L -> 0
            else -> snapshot.streakDays
        }
        return snapshot.copy(
            dailyXpEarned = 0,
            dailyExercisesDone = 0,
            streakDays = rolledStreak,
            dailyCounterDateIso = todayIso,
            practicedDatesIso = prunePracticedDates(snapshot.practicedDatesIso, today),
        )
    }

    fun recordPracticeActivity(
        snapshot: DailyStreakSnapshot,
        today: LocalDate = LocalDate.now(),
        xpGain: Int,
        exercisesIncrement: Int,
    ): DailyStreakSnapshot {
        val base = reconcileForDate(snapshot, today)
        if (xpGain <= 0 && exercisesIncrement <= 0) {
            return base
        }
        val todayIso = today.toString()
        val lastPractice = parseIsoDateOrNull(base.lastPracticeDateIso)
        val updatedStreak = when {
            lastPractice == today -> base.streakDays.coerceAtLeast(1)
            lastPractice == today.minusDays(1) -> base.streakDays + 1
            lastPractice != null && lastPractice.isAfter(today) -> base.streakDays.coerceAtLeast(1)
            else -> 1
        }
        return base.copy(
            dailyXpEarned = base.dailyXpEarned + xpGain.coerceAtLeast(0),
            dailyExercisesDone = base.dailyExercisesDone + exercisesIncrement.coerceAtLeast(0),
            streakDays = updatedStreak,
            lastPracticeDateIso = todayIso,
            dailyCounterDateIso = todayIso,
            practicedDatesIso = prunePracticedDates(base.practicedDatesIso + todayIso, today),
        )
    }

    fun buildWeekDayStates(
        practicedDatesIso: Set<String>,
        streakDays: Int,
        practicedTodayFallback: Boolean,
        today: LocalDate = LocalDate.now(),
    ): List<WeekDayStatus> {
        val monday = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
        val effectiveDates = if (practicedDatesIso.isNotEmpty()) {
            practicedDatesIso
        } else {
            seedPracticedDatesForStreak(
                streakDays = streakDays,
                today = today,
                practicedToday = practicedTodayFallback,
            )
        }
        val labels = listOf("M", "T", "W", "T", "F", "S", "S")
        return labels.mapIndexed { idx, label ->
            val day = monday.plusDays(idx.toLong())
            val dateIso = day.toString()
            WeekDayStatus(
                label = label,
                dateIso = dateIso,
                isToday = day == today,
                isCompleted = dateIso in effectiveDates,
            )
        }
    }
}
