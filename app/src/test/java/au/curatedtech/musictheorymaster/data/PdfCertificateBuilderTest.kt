package au.curatedtech.musictheorymaster.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PdfCertificateBuilderTest {

    @Test
    fun buildsGradesOneToEightRowsAndHighestStandingAccurately() {
        val spots = WeakSpotTracker.recordOutcome(
            records = emptyList(),
            itemKey = "satb_fifths",
            category = WeakSpotCategory.Chord,
            label = "Parallel Fifths in IV–V",
            correct = false,
            todayEpochDay = 20_500L,
        )
        val progress = UserProgress(
            learnerName = "Ada Reed",
            xpTotal = 2450,
            streakDays = 14,
            completedLessonIds = setOf("unit_1_staff", "unit_2_intervals"),
            bestExamScores = mapOf(1 to 92, 5 to 84, 7 to 91, 8 to 88),
            weakSpotRecords = spots,
            earCorrect = 45,
            earTotal = 50,
        )

        val cert = PdfCertificateBuilder.build(progress, "2026-12-03")
        assertEquals("Ada Reed", cert.learnerName)
        assertEquals(2, cert.completedLessonsCount)
        assertEquals("2026-12-03", cert.generatedDateLabel)
        assertEquals(8, cert.gradeRows.size)
        assertEquals(88, cert.highestGradeScore)
        assertTrue(cert.highestGradeLabel.contains("Grade 8"))
        assertTrue(cert.highestGradeLabel.contains("Distinction"))
        assertEquals("Distinction (88%)", PdfCertificateBuilder.gradeTierLabel(88))
        assertEquals("Merit (84%)", PdfCertificateBuilder.gradeTierLabel(84))
        assertEquals("Pass (70%)", PdfCertificateBuilder.gradeTierLabel(70))
        assertEquals("Not yet taken", PdfCertificateBuilder.gradeTierLabel(null))
        assertEquals(16, cert.verificationFingerprint.length)
        assertTrue(cert.verificationFingerprint.all { it in '0'..'9' || it in 'A'..'F' })
    }

    @Test
    fun fingerprintIsDeterministicAndChangesOnScoreOrXpEdit() {
        val p1 = UserProgress(xpTotal = 1200, bestExamScores = mapOf(6 to 82))
        val p2 = UserProgress(xpTotal = 1200, bestExamScores = mapOf(6 to 82))
        val p3 = UserProgress(xpTotal = 1200, bestExamScores = mapOf(6 to 85))
        val c1 = PdfCertificateBuilder.build(p1, "2026-12-03")
        val c2 = PdfCertificateBuilder.build(p2, "2026-12-03")
        val c3 = PdfCertificateBuilder.build(p3, "2026-12-03")
        assertEquals(c1.verificationFingerprint, c2.verificationFingerprint)
        assertNotEquals(c1.verificationFingerprint, c3.verificationFingerprint)
    }

    @Test
    fun sanitizesControlCharsBidiOverridesAndHandlesEmptyProgress() {
        val dirty = PdfCertificateBuilder.sanitizeText("\u0000\u202EAlice\r\n<script>" + "x".repeat(200))
        assertTrue(dirty.length <= PdfCertificateBuilder.MAX_FIELD_LEN)
        assertTrue('\u0000' !in dirty && '\u202E' !in dirty && '\n' !in dirty && '\r' !in dirty)

        val emptyCert = PdfCertificateBuilder.build(
            UserProgress(learnerName = "\u0000\n\u202E", xpTotal = -10, bestExamScores = emptyMap()),
            generatedDateIso = "",
        )
        assertTrue(emptyCert.learnerName.isNotBlank())
        assertEquals("Unspecified", emptyCert.generatedDateLabel)
        assertNull(emptyCert.highestGradeScore)
        assertEquals(0, emptyCert.totalXp)
        assertEquals(8, emptyCert.gradeRows.size)
        assertTrue(emptyCert.focusRecommendations.isNotEmpty())
    }
}
