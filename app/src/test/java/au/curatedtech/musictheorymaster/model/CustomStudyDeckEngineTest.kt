package au.curatedtech.musictheorymaster.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CustomStudyDeckEngineTest {

    @Test
    fun sanitizeTitleAndCompactCodecRoundTripAndEnforceCap() {
        assertEquals("Clean Title", CustomStudyDeckEngine.sanitizeTitle("<Clean>\u0001 {Title}|;\n"))
        assertEquals("Custom Study Deck", CustomStudyDeckEngine.sanitizeTitle("   <>|;  "))

        val deck = CustomStudyDeck(
            id = "hw_grade5",
            title = "Harmony Homework",
            topics = setOf(CustomDeckTopic.FiguredBass, CustomDeckTopic.NonChordTones),
            targetGrade = 6,
            questionCount = 10,
            createdEpochDays = 20420L,
        )
        val encoded = CustomStudyDeckEngine.encodeDecksCompact(listOf(deck))
        val decoded = CustomStudyDeckEngine.decodeDecksCompact(encoded)
        assertEquals(1, decoded.size)
        assertEquals("Harmony Homework", decoded.first().title)
        assertEquals(deck.topics, decoded.first().topics)
        assertEquals(6, decoded.first().targetGrade)

        val twentyFive = (1..25).map { idx -> deck.copy(id = "d$idx", title = "Deck $idx") }
        val capped = CustomStudyDeckEngine.decodeDecksCompact(CustomStudyDeckEngine.encodeDecksCompact(twentyFive))
        assertEquals(CustomStudyDeckEngine.MAX_SAVED_DECKS, capped.size)
    }

    @Test
    fun exportAndImportJsonVerifySha256AndRejectTamperingOversizeOrInvalidTopics() {
        val sampleDecks = listOf(
            CustomStudyDeck(
                id = "hw_1",
                title = "Term 4 Mixed Practice",
                topics = setOf(CustomDeckTopic.KeySignatures, CustomDeckTopic.MeterBeaming),
                targetGrade = 5,
                questionCount = 8,
            ),
        )
        val json = CustomStudyDeckEngine.exportDecksJson(sampleDecks)
        val okResult = CustomStudyDeckEngine.importDecksJson(json)
        assertTrue(okResult is CustomDeckImportResult.Success)
        val success = okResult as CustomDeckImportResult.Success
        assertTrue(success.integrityVerified)
        assertEquals(1, success.decks.size)
        assertEquals("Term 4 Mixed Practice", success.decks.first().title)

        // Tamper payload after signing
        val tampered = json.replace("Term 4 Mixed Practice", "Tampered Homework")
        assertTrue(CustomStudyDeckEngine.importDecksJson(tampered) is CustomDeckImportResult.Failure)

        // Oversized > 64 KB
        val huge = "{" + "\"pad\":\"" + "A".repeat(70_000) + "\"}"
        assertTrue(CustomStudyDeckEngine.importDecksJson(huge) is CustomDeckImportResult.Failure)

        // Unknown topic even with valid JSON syntax
        val unknownTopic = """{"appId":"au.curatedtech.musictheorymaster.decks","schemaVersion":1,"decks":[{"id":"x","title":"X","topics":["unknown_topic"],"targetGrade":5,"questionCount":5}],"integritySha256":"0000"}"""
        assertTrue(CustomStudyDeckEngine.importDecksJson(unknownTopic) is CustomDeckImportResult.Failure)
    }

    @Test
    fun generateQuestionsDeterministicallyCoversAllSevenTopics() {
        val deck = CustomStudyDeck(
            id = "all_topics",
            title = "All Topics Comprehensive",
            topics = CustomDeckTopic.entries.toSet(),
            targetGrade = 7,
            questionCount = 14,
        )
        val q1 = CustomStudyDeckEngine.generateQuestions(deck, seed = 42L)
        val q2 = CustomStudyDeckEngine.generateQuestions(deck, seed = 42L)
        assertEquals(14, q1.size)
        assertEquals(q1, q2)
        assertEquals(CustomDeckTopic.entries.toSet(), q1.map { it.topic }.toSet())

        q1.forEach { q ->
            assertEquals(4, q.choices.size)
            assertTrue(q.correctIndex in q.choices.indices)
            assertTrue(q.prompt.isNotBlank())
            assertTrue(q.explanation.isNotBlank())
        }
    }
}
