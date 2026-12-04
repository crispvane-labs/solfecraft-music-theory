package au.curatedtech.musictheorymaster.model

import au.curatedtech.musictheorymaster.audio.MetronomeTimeSignature
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class MeterBeamingCatalogTest {

    @Test
    fun allQuestionsHaveValidChoicesAndUniqueIds() {
        val questions = MeterBeamingCatalog.questions
        assertTrue(questions.size >= 12)
        assertEquals(questions.size, questions.map { it.id }.distinct().size)

        questions.forEach { q ->
            assertEquals("Expected 4 choices in ${q.id}", 4, q.choices.size)
            assertTrue("Invalid correctIndex in ${q.id}", q.correctIndex in q.choices.indices)
            assertTrue("Blank prompt in ${q.id}", q.prompt.isNotBlank())
            assertTrue("Blank explanation in ${q.id}", q.explanation.isNotBlank())
            assertTrue("Empty audio pulse sequence in ${q.id}", q.audioPulseSequence.isNotEmpty())
            assertTrue("Step duration out of bounds in ${q.id}", q.stepDurationMs in 150..500)
        }
    }

    @Test
    fun allFourBeamingTopicsAndCompoundAsymmetricMetersAreCovered() {
        val coveredTopics = MeterBeamingCatalog.questions.map { it.topic }.toSet()
        assertEquals(BeamingTopic.entries.toSet(), coveredTopics)

        val coveredMeters = MeterBeamingCatalog.questions.map { it.meter }.toSet()
        assertTrue(MetronomeTimeSignature.NineEight in coveredMeters)
        assertTrue(MetronomeTimeSignature.TwelveEight in coveredMeters)
        assertTrue(MetronomeTimeSignature.FiveFour in coveredMeters)
        assertTrue(MetronomeTimeSignature.SevenEight in coveredMeters)
    }

    @Test
    fun rhythmScorerDisablesSwingForAllCompoundAndAsymmetricMeters() {
        listOf(
            MetronomeTimeSignature.SixEight,
            MetronomeTimeSignature.NineEight,
            MetronomeTimeSignature.TwelveEight,
            MetronomeTimeSignature.FiveFour,
            MetronomeTimeSignature.SevenEight,
        ).forEach { meter ->
            assertTrue(meter.isCompoundOrAsymmetric)
            val pattern = RhythmDrillCatalog.patternsFor(meter).first()
            val straight = RhythmScorer.effectiveTapBeats(pattern, swingEnabled = false)
            val swingAttempt = RhythmScorer.effectiveTapBeats(pattern, swingEnabled = true)
            assertEquals("Swing should stay straight in ${meter.label}", straight, swingAttempt)
            assertFalse(straight.isEmpty())
        }
    }
}
