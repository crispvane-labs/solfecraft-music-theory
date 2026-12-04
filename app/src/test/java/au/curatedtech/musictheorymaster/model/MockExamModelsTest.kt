package au.curatedtech.musictheorymaster.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MockExamModelsTest {

    @Test
    fun everyExamGradeGeneratesExpectedCountAndValidQuestionStructure() {
        ExamGrade.entries.forEach { grade ->
            val questions = MockExamGenerator.generateExam(grade, seed = 0)
            assertEquals("Unexpected question count for ${grade.label}", grade.questionCount, questions.size)
            assertTrue("${grade.label} should span multiple domains", questions.map { it.domain }.toSet().size >= 3)
            questions.forEachIndexed { idx, q ->
                assertEquals(idx, q.index)
                assertEquals(4, q.options.size)
                assertTrue("Valid correctIndex for ${q.id}", q.correctIndex in q.options.indices)
                assertTrue(q.weakSpotKey.isNotBlank())
                assertTrue(q.explanation.isNotBlank())
            }
        }
    }

    @Test
    fun mockExamScorerAssignsCorrectPassMeritDistinctionTiersAndMissedItems() {
        val grade = ExamGrade.Grade1
        val questions = MockExamGenerator.generateExam(grade, seed = 1)

        val perfectAnswers = questions.indices.associateWith { idx -> questions[idx].correctIndex }
        val distinctionResult = MockExamScorer.gradeExam(grade, questions, perfectAnswers, elapsedSec = 95)
        assertEquals(100, distinctionResult.scorePercent)
        assertEquals(ExamTier.Distinction, distinctionResult.tier)
        assertTrue(distinctionResult.missedQuestions.isEmpty())
        assertTrue(distinctionResult.xpEarned >= grade.baseXp + 25)

        val sixOfEight = questions.indices.associateWith { idx ->
            if (idx < 6) questions[idx].correctIndex else (questions[idx].correctIndex + 1) % 4
        }
        val meritResult = MockExamScorer.gradeExam(grade, questions, sixOfEight, elapsedSec = 999)
        assertEquals(75, meritResult.scorePercent)
        assertEquals(ExamTier.Merit, meritResult.tier)
        assertEquals(2, meritResult.missedQuestions.size)
        assertEquals(grade.timeLimitSec, meritResult.elapsedSec)

        val outOfBounds = mapOf(0 to -1, 1 to 99)
        val failResult = MockExamScorer.gradeExam(grade, questions, outOfBounds, elapsedSec = -10)
        assertEquals(0, failResult.correctCount)
        assertEquals(ExamTier.NeedsReview, failResult.tier)
        assertEquals(0, failResult.elapsedSec)
    }

    @Test
    fun gradesSixToEightCoverAdvancedDomainsAndPersistScoresUpToGradeEight() {
        listOf(ExamGrade.Grade6, ExamGrade.Grade7, ExamGrade.Grade8).forEach { grade ->
            val questions = MockExamGenerator.generateExam(grade, seed = 2)
            assertEquals(grade.questionCount, questions.size)
            val domains = questions.map { it.domain }.toSet()
            assertTrue("Expected SATB domain in ${grade.label}", ExamDomain.SatbHarmony in domains)
            assertTrue("Expected Figured Bass domain in ${grade.label}", ExamDomain.FiguredBass in domains)
            assertTrue("Expected Non-Chord Tone domain in ${grade.label}", ExamDomain.NonChordTones in domains)
            assertTrue("Expected Meter/Beaming rhythm in ${grade.label}", ExamDomain.Rhythm in domains)
        }

        val encoded = MockExamScorer.encodeExamScores(mapOf(0 to 90, 1 to 88, 6 to 91, 7 to 85, 8 to 94, 9 to 100))
        val decoded = MockExamScorer.decodeExamScores("$encoded,0:50,9:75")
        assertEquals(mapOf(1 to 88, 6 to 91, 7 to 85, 8 to 94), decoded)
    }
}
