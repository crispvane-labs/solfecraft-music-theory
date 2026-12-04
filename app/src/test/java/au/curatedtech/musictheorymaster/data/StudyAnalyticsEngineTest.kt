package au.curatedtech.musictheorymaster.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class StudyAnalyticsEngineTest {

    @Test
    fun buildHeatmapHandlesMalformedDatesAndMarksPracticeDays() {
        val today = LocalDate.of(2026, 12, 3)
        val heatmap = StudyAnalyticsEngine.buildHeatmap(
            practicedDatesIso = setOf("2026-12-03", "2026-12-01", "not-a-date", "9999-99-99"),
            today = today,
            days = 35,
        )
        assertEquals(35, heatmap.size)
        assertTrue(heatmap.last().isToday)
        assertTrue(heatmap.last().practiced)
        assertTrue(heatmap[32].practiced) // Dec 1
        assertFalse(heatmap[33].practiced) // Dec 2
    }

    @Test
    fun domainMasteryAndTodaysStudyPlanReflectDueWeakSpotsAndProgress() {
        val dueRecord = WeakSpotRecord(
            itemKey = "cadence_half",
            category = WeakSpotCategory.Cadence,
            label = "Half Cadence (I - V)",
            attempts = 3,
            misses = 2,
            consecutiveCorrect = 0,
            lastSeenEpochDay = 20_500L,
        )
        val progress = UserProgress(
            completedLessonIds = setOf("unit_1_staff", "unit_2_intervals"),
            bestSpeedAccuracy = 90,
            bestRhythmAccuracy = 72,
            earCorrect = 45,
            earTotal = 50,
            weakSpotRecords = listOf(dueRecord),
        )
        val domains = StudyAnalyticsEngine.buildDomainMastery(progress)
        assertEquals(6, domains.size)
        assertEquals(17, domains.first { it.id == "curriculum" }.percent)
        assertEquals("2/12 units", domains.first { it.id == "curriculum" }.detail)
        assertEquals(90, domains.first { it.id == "ear" }.percent)

        val plan = StudyAnalyticsEngine.buildTodaysStudyPlan(progress)
        assertEquals(3, plan.size)
        assertEquals(StudyPlanAction.WeakSpots, plan[0].action)
        assertEquals(StudyPlanAction.RhythmDrill, plan[1].action)
        assertEquals(StudyPlanAction.MockExam, plan[2].action)
    }
}
