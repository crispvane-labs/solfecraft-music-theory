package au.curatedtech.musictheorymaster.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class NonChordToneCatalogTest {

    @Test
    fun allSevenNonChordToneKindsAndSuspensionsAreCoveredWithValidPlayback() {
        val questions = NonChordToneCatalog.questions
        assertTrue(questions.size >= 10)
        assertEquals(questions.size, questions.map { it.id }.distinct().size)
        assertEquals(NonChordToneKind.entries.toSet(), questions.map { it.kind }.toSet())

        val suspensionTags = questions
            .flatMap { it.events }
            .mapNotNull { it.suspensionTag.takeIf(String::isNotBlank) }
            .toSet()
        assertEquals(setOf("4–3", "9–8", "7–6"), suspensionTags)

        questions.forEach { q ->
            assertTrue("nctNoteIndex out of bounds in ${q.id}", q.nctNoteIndex in q.events.indices)
            assertTrue(
                "Target event must be flagged isNonChordTone in ${q.id}",
                q.events[q.nctNoteIndex].isNonChordTone,
            )
            assertEquals("Expected 4 choices in ${q.id}", 4, q.choices.size)
            assertEquals("Choices must be distinct in ${q.id}", 4, q.choices.distinct().size)
            assertTrue("Correct kind missing from choices in ${q.id}", q.kind in q.choices)
            assertTrue("Missing explanation in ${q.id}", q.explanation.isNotBlank())

            val full = NonChordToneCatalog.buildFullPlaybackEvents(q)
            val isolated = NonChordToneCatalog.buildIsolatedMelodyEvents(q)
            assertEquals(q.events.size, full.size)
            assertTrue(isolated.isNotEmpty() && isolated.size <= 3)
            (full + isolated).forEach { step ->
                assertTrue(step.isNotEmpty())
                step.forEach { midi -> assertTrue("MIDI $midi out of bounds in ${q.id}", midi in 36..88) }
            }
        }
    }
}
