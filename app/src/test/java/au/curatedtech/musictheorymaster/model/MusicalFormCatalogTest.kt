package au.curatedtech.musictheorymaster.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MusicalFormCatalogTest {

    @Test
    fun allEightMusicalFormsHaveConsistentBarSpansAndAudioBlueprints() {
        assertEquals(8, MusicalFormCatalog.forms.size)
        MusicalFormCatalog.forms.forEach { form ->
            assertTrue("Expected non-empty sections for ${form.id}", form.sections.isNotEmpty())
            assertEquals(form.sections.sumOf { it.measureSpan }, form.totalBars)
            assertTrue(form.totalBars >= 8)
            assertTrue("Expected blueprint chords for ${form.id}", form.blueprintChords.size >= 3)
            assertTrue(form.sections.all { it.chordMidi.size >= 3 })
        }
    }

    @Test
    fun allTenFormQuizQuestionsHaveValidIndicesAndFourUniqueChoices() {
        assertEquals(10, MusicalFormCatalog.quizQuestions.size)
        MusicalFormCatalog.quizQuestions.forEach { q ->
            assertEquals("Expected 4 options for ${q.id}", 4, q.options.size)
            assertEquals("Expected unique options for ${q.id}", 4, q.options.distinct().size)
            assertTrue("Invalid correctIndex for ${q.id}", q.correctIndex in 0..3)
            assertTrue(q.explanation.isNotBlank())
            assertTrue(q.previewChords.isNotEmpty())
        }
    }
}
