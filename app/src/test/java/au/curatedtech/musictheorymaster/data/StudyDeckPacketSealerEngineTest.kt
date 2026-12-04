package au.curatedtech.musictheorymaster.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class StudyDeckPacketSealerEngineTest {

    @Test
    fun sealsAndUnsealsStudyDeckCleanlyWhileBlockingTamperAndWrongPassphrase() {
        val title = "Modal Interchange Notes"
        val notes = "iv7 borrowed from parallel Aeolian; bVI-bVII-I Picardy cadence."
        val pass = "CorrectHorseBattery18!"

        val sealed = StudyDeckPacketSealerEngine.sealDeck(
            deckTitle = title,
            deckNotes = notes,
            passphrase = pass,
            iterations = StudyDeckPacketSealerEngine.MIN_ITERATIONS,
        ) as StudyDeckSealResult.Success
        assertTrue(sealed.packetJson.contains("MTM_DECK_V1"))

        val unsealed = StudyDeckPacketSealerEngine.unsealDeck(sealed.packetJson, pass) as StudyDeckUnsealResult.Success
        assertEquals(title, unsealed.deckTitle)
        assertEquals(notes, unsealed.deckNotes)

        assertTrue(StudyDeckPacketSealerEngine.unsealDeck(sealed.packetJson, "WrongPassword99!") is StudyDeckUnsealResult.Failure)

        val tamperedAad = sealed.packetJson.replace(sealed.deckTag, "dk_000000000000")
        assertTrue(StudyDeckPacketSealerEngine.unsealDeck(tamperedAad, pass) is StudyDeckUnsealResult.Failure)

        val tamperedCipher = sealed.packetJson.replace("\"ciphertext_b64\": \"", "\"ciphertext_b64\": \"AA")
        assertTrue(StudyDeckPacketSealerEngine.unsealDeck(tamperedCipher, pass) is StudyDeckUnsealResult.Failure)
    }

    @Test
    fun preSealPiiGateAndIterationBoundsEnforcedAndSelfTestPasses() {
        val pass = "SafeDeckPassphrase18!"
        assertTrue(StudyDeckPacketSealerEngine.sealDeck("Deck", "mail user@example.org", pass) is StudyDeckSealResult.Failure)
        assertTrue(StudyDeckPacketSealerEngine.sealDeck("Deck", "visit https://example.com", pass) is StudyDeckSealResult.Failure)
        assertTrue(StudyDeckPacketSealerEngine.sealDeck("Deck", "call 0412345678", pass) is StudyDeckSealResult.Failure)
        assertTrue(StudyDeckPacketSealerEngine.sealDeck("Deck", "/" + "Users/tester/docs", pass) is StudyDeckSealResult.Failure)
        assertTrue(StudyDeckPacketSealerEngine.sealDeck("Deck", "Clean theory notes", "short") is StudyDeckSealResult.Failure)
        assertTrue(StudyDeckPacketSealerEngine.sealDeck("Deck", "Clean theory notes", pass, iterations = 10_000) is StudyDeckSealResult.Failure)

        val selfTest = StudyDeckPacketSealerEngine.runInMemorySelfTest()
        assertTrue(selfTest.passed)
    }
}
