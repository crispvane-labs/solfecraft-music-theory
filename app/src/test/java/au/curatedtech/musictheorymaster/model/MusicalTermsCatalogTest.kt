package au.curatedtech.musictheorymaster.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MusicalTermsCatalogTest {

    @Test
    fun catalogHasOverSixtyTermsCoveringAllCategoriesAndGrades() {
        assertTrue(MusicalTermsCatalog.allTerms.size >= 60)
        TermCategory.entries.forEach { cat ->
            assertTrue(
                "Missing terms in category ${cat.label}",
                MusicalTermsCatalog.allTerms.any { it.category == cat },
            )
        }
        (1..5).forEach { g ->
            assertTrue(
                "Missing terms for Grade $g",
                MusicalTermsCatalog.allTerms.any { it.grade == g },
            )
        }
        assertTrue(
            "Expected audio demos on expressive/ornament entries",
            MusicalTermsCatalog.allTerms.count { it.hasAudioDemo } >= 15,
        )
    }

    @Test
    fun searchAndFlashcardDeckRespectBoundsAndProduceFourUniqueChoices() {
        val searchHits = MusicalTermsCatalog.search("staccato\u0000\n", maxGrade = 3)
        assertTrue(searchHits.any { it.id == "staccato" })
        assertTrue(searchHits.all { it.grade <= 3 })

        val deck = MusicalTermsCatalog.buildFlashcardDeck(maxGrade = 4, count = 10, seed = 2)
        assertEquals(10, deck.size)
        deck.forEach { q ->
            assertTrue(q.termEntry.grade <= 4)
            assertEquals(4, q.choices.distinct().size)
            assertTrue(q.correctChoice in q.choices)
        }
    }
}
