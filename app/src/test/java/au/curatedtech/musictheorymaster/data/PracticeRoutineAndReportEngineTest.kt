package au.curatedtech.musictheorymaster.data

import au.curatedtech.musictheorymaster.ui.theme.AppThemeMode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PracticeRoutineAndReportEngineTest {

    @Test
    fun practiceRoutinesHaveExactDurationsAndValidBlocks() {
        assertEquals(300, PracticeRoutineCatalog.QuickWarmup5Min.totalSeconds)
        assertEquals("5 min", PracticeRoutineCatalog.QuickWarmup5Min.totalMinutesLabel)
        assertEquals(600, PracticeRoutineCatalog.BalancedSession10Min.totalSeconds)
        assertEquals("10 min", PracticeRoutineCatalog.BalancedSession10Min.totalMinutesLabel)
        assertEquals(900, PracticeRoutineCatalog.GradeExamPrep15Min.totalSeconds)
        assertEquals("15 min", PracticeRoutineCatalog.GradeExamPrep15Min.totalMinutesLabel)

        PracticeRoutineCatalog.allRoutines.forEach { routine ->
            assertTrue(routine.blocks.isNotEmpty())
            assertTrue(routine.blocks.all { it.durationSeconds >= 60 && it.title.isNotBlank() })
        }

        assertEquals("00:00", PracticeRoutineCatalog.formatTimerMmSs(-5))
        assertEquals("00:00", PracticeRoutineCatalog.formatTimerMmSs(0))
        assertEquals("01:05", PracticeRoutineCatalog.formatTimerMmSs(65))
        assertEquals("10:00", PracticeRoutineCatalog.formatTimerMmSs(600))
    }

    @Test
    fun sanitizeCsvCellNeutralizesFormulaInjectionAndControlChars() {
        assertEquals("\"'=SUM(A1:A5)\"", ProgressReportExporter.sanitizeCsvCell("=SUM(A1:A5)"))
        assertEquals("\"'+cmd|' /C calc'!A0\"", ProgressReportExporter.sanitizeCsvCell("+cmd|' /C calc'!A0"))
        assertEquals("\"'-2+3\"", ProgressReportExporter.sanitizeCsvCell("-2+3"))
        assertEquals("\"'@HYPERLINK(\"\"http://evil\"\")\"", ProgressReportExporter.sanitizeCsvCell("@HYPERLINK(\"http://evil\")"))
        assertEquals("\"'  =1+1\"", ProgressReportExporter.sanitizeCsvCell("  =1+1"))
        assertEquals("\"' cmd\"", ProgressReportExporter.sanitizeCsvCell("\tcmd"))
        assertEquals("\"Alice, Jr.\"", ProgressReportExporter.sanitizeCsvCell("Alice, Jr."))
        assertEquals("\"Say \"\"Hi\"\"\"", ProgressReportExporter.sanitizeCsvCell("Say \"Hi\""))
        assertEquals("Hello World", ProgressReportExporter.sanitizeCsvCell("Hello\r\n\u202EWorld"))
    }

    @Test
    fun markdownAndCsvReportsIncludeTwelveUnitsExamGradesAndSafeWeakSpots() {
        val progress = UserProgress(
            learnerName = "Ben",
            xpTotal = 1850,
            streakDays = 10,
            themeModeId = AppThemeMode.SheetMusicLight.id,
            bestExamScores = mapOf(1 to 92, 4 to 84),
            weakSpotRecords = listOf(
                WeakSpotRecord(
                    itemKey = "test_weak_1",
                    category = WeakSpotCategory.Terms,
                    label = "=MALICIOUS_TERM",
                    attempts = 3,
                    misses = 2,
                    consecutiveCorrect = 0,
                    lastSeenEpochDay = 1L,
                ),
            ),
        )

        val md = ProgressReportExporter.exportMarkdownSummary(progress, "2026-12-03")
        assertTrue(md.contains("Ben"))
        assertTrue(md.contains("1850"))
        assertTrue(md.contains("/12"))
        assertTrue(md.contains("Grade 1: 92%"))
        assertTrue(md.contains("Grade 4: 84%"))
        assertTrue(md.contains("Sheet Paper"))

        val csv = ProgressReportExporter.exportCsvReport(progress, "2026-12-03")
        val lines = csv.lines()
        assertEquals("Section,Metric,Value,Notes", lines.first())
        assertTrue(csv.contains("Curriculum,Unit 12,"))
        assertTrue(csv.contains("\"'=MALICIOUS_TERM\""))
        assertFalse(csv.contains(",=MALICIOUS_TERM,"))
    }
}
