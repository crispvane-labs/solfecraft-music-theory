package au.curatedtech.musictheorymaster.data

import au.curatedtech.musictheorymaster.model.MusicTheoryCatalog
import java.time.LocalDate
import kotlin.math.roundToInt

data class HeatmapDay(
    val dateIso: String,
    val practiced: Boolean,
    val isToday: Boolean,
)

data class DomainMasteryItem(
    val id: String,
    val title: String,
    val percent: Int,
    val detail: String,
)

enum class StudyPlanAction {
    WeakSpots,
    ActiveLesson,
    SpeedReader,
    RhythmDrill,
    HarmonyLab,
    MockExam,
}

data class DailyStudyPlanItem(
    val title: String,
    val subtitle: String,
    val badge: String,
    val action: StudyPlanAction,
)

object StudyAnalyticsEngine {

    const val MIN_HEATMAP_DAYS = 7
    const val MAX_HEATMAP_DAYS = 90

    fun buildHeatmap(
        practicedDatesIso: Set<String>,
        today: LocalDate = LocalDate.now(),
        days: Int = 35,
    ): List<HeatmapDay> {
        val safeDays = days.coerceIn(MIN_HEATMAP_DAYS, MAX_HEATMAP_DAYS)
        val validDates = practicedDatesIso.mapNotNull { raw ->
            runCatching { LocalDate.parse(raw.trim()).toString() }.getOrNull()
        }.toSet()
        val todayIso = today.toString()
        val start = today.minusDays((safeDays - 1).toLong())
        return (0 until safeDays).map { offset ->
            val dayIso = start.plusDays(offset.toLong()).toString()
            HeatmapDay(
                dateIso = dayIso,
                practiced = dayIso in validDates,
                isToday = dayIso == todayIso,
            )
        }
    }

    fun buildDomainMastery(progress: UserProgress): List<DomainMasteryItem> {
        val totalLessons = MusicTheoryCatalog.curriculumLessons.size.coerceAtLeast(1)
        val doneLessons = progress.completedLessonIds.count { id ->
            MusicTheoryCatalog.curriculumLessons.any { it.id == id }
        }
        val curriculumPct = ((doneLessons * 100.0) / totalLessons).roundToInt().coerceIn(0, 100)

        val sightPct = progress.bestSpeedAccuracy.coerceIn(0, 100)
        val earPct = progress.earAccuracyPercent.coerceIn(0, 100)
        val rhythmPct = progress.bestRhythmAccuracy.coerceIn(0, 100)
        val examBest = progress.bestExamScores.values.maxOrNull() ?: 0
        val dueCount = progress.dueWeakSpots.size
        val weakHealthPct = if (progress.weakSpotRecords.isEmpty()) {
            100
        } else {
            val masteredCount = progress.weakSpotRecords.count { !it.isDue }
            ((masteredCount * 100.0) / progress.weakSpotRecords.size).roundToInt().coerceIn(0, 100)
        }

        return listOf(
            DomainMasteryItem("curriculum", "Curriculum Units", curriculumPct, "$doneLessons/$totalLessons units"),
            DomainMasteryItem("sight", "Sight Reading", sightPct, if (sightPct > 0) "Best $sightPct%" else "Unattempted"),
            DomainMasteryItem("ear", "Ear Training", earPct, "$earPct% lifetime"),
            DomainMasteryItem("rhythm", "Rhythm & Meter", rhythmPct, if (rhythmPct > 0) "Best $rhythmPct%" else "Unattempted"),
            DomainMasteryItem("exam", "Mock Exams", examBest, if (examBest > 0) "Best $examBest%" else "Grades 1–5"),
            DomainMasteryItem("weakspots", "Weak-Spot Health", weakHealthPct, if (dueCount == 0) "All clear" else "$dueCount due"),
        )
    }

    fun buildTodaysStudyPlan(progress: UserProgress): List<DailyStudyPlanItem> {
        val items = mutableListOf<DailyStudyPlanItem>()
        val due = progress.dueWeakSpots
        if (due.isNotEmpty()) {
            items.add(
                DailyStudyPlanItem(
                    title = "Clear ${due.size} Due Weak Spot(s)",
                    subtitle = "Top focus: ${due.first().category.label} — ${due.first().label}",
                    badge = "2 min",
                    action = StudyPlanAction.WeakSpots,
                ),
            )
        } else {
            val nextLesson = MusicTheoryCatalog.curriculumLessons.firstOrNull {
                it.id !in progress.completedLessonIds
            } ?: MusicTheoryCatalog.lessonById(progress.activeLessonId)
            items.add(
                DailyStudyPlanItem(
                    title = "Advance ${nextLesson.title}",
                    subtitle = nextLesson.pathSubtitle,
                    badge = "Core",
                    action = StudyPlanAction.ActiveLesson,
                ),
            )
        }

        if (progress.bestRhythmAccuracy < 85 || progress.rhythmDrillsCompleted < 2) {
            items.add(
                DailyStudyPlanItem(
                    title = "Lock In Subdivision Timing",
                    subtitle = "Try Triplets, 16ths, or 2-Bar Rhythm sight-reading",
                    badge = "2 min",
                    action = StudyPlanAction.RhythmDrill,
                ),
            )
        } else {
            items.add(
                DailyStudyPlanItem(
                    title = "Sharpen Sight-Reading Speed",
                    subtitle = "Sprint 10 notes on Treble, Bass, or Grand Staff",
                    badge = "1 min",
                    action = StudyPlanAction.SpeedReader,
                ),
            )
        }

        if (progress.bestExamScores.isEmpty()) {
            items.add(
                DailyStudyPlanItem(
                    title = "Take Grade 1 Baseline Mock Exam",
                    subtitle = "Benchmark sight-reading, key sigs & harmony timed",
                    badge = "4 min",
                    action = StudyPlanAction.MockExam,
                ),
            )
        } else {
            items.add(
                DailyStudyPlanItem(
                    title = "Train Intervals & Scale Degrees",
                    subtitle = "Keep functional ear & cadence recognition sharp",
                    badge = "2 min",
                    action = StudyPlanAction.HarmonyLab,
                ),
            )
        }
        return items.take(3)
    }
}
