package au.curatedtech.musictheorymaster.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class FiguredBassCatalogTest {

    @Test
    fun catalogProvidesExpectedCountsUniqueIdsAndValidQuestions() {
        assertTrue(FiguredBassCatalog.realizedQuestions.size >= 10)
        assertTrue(FiguredBassCatalog.excerptQuestions.size >= 8)
        assertEquals(
            FiguredBassCatalog.realizedQuestions.size + FiguredBassCatalog.excerptQuestions.size,
            FiguredBassCatalog.allQuestions.size,
        )
        assertEquals(
            FiguredBassCatalog.allQuestions.size,
            FiguredBassCatalog.allQuestions.map { it.id }.distinct().size,
        )

        FiguredBassCatalog.allQuestions.forEach { q ->
            assertEquals("Expected 4 choices in ${q.id}", 4, q.choices.size)
            assertTrue("Invalid correctIndex in ${q.id}", q.correctIndex in q.choices.indices)
            assertTrue("Missing prompt in ${q.id}", q.prompt.isNotBlank())
            assertTrue("Missing explanation in ${q.id}", q.explanation.isNotBlank())
            assertTrue("Missing figures in ${q.id}", q.figures.isNotEmpty())
            assertTrue("Empty chordSequence in ${q.id}", q.chordSequence.isNotEmpty())
            q.chordSequence.forEach { chord ->
                assertTrue("Empty chord in ${q.id}", chord.isNotEmpty())
                chord.forEach { midi ->
                    assertTrue("Out-of-bounds MIDI $midi in ${q.id}", midi in 36..84)
                }
            }
        }
    }

    @Test
    fun realizedAndExcerptDecksCoverCoreAndChromaticFigures() {
        val allFiguresText = FiguredBassCatalog.allQuestions.joinToString(" ") {
            it.figures.joinToString("/") + " " + it.choices[it.correctIndex]
        }
        listOf("6", "6/4", "7", "6/5", "4/3", "4/2", "♭II6", "It+6").forEach { marker ->
            assertTrue("Expected $marker coverage across catalog", marker in allFiguresText)
        }
    }
}
