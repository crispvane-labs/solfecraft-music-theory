package au.curatedtech.musictheorymaster.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class VoicingDensityEarEngineTest {

    @Test
    fun deckCoversAllFourTexturesWithBoundedMidiAndClearSpreadDistinctions() {
        val deck = VoicingDensityEarEngine.deck
        assertEquals(12, deck.size)
        assertEquals(VoicingTextureKind.entries.toSet(), deck.map { it.targetTexture }.toSet())
        assertTrue(deck.all { p -> p.midiNotes.all { it in 43..84 } })

        val closeSpan = deck.first { it.targetTexture == VoicingTextureKind.CloseTertian }.spanSemitones
        val openSpan = deck.first { it.targetTexture == VoicingTextureKind.OpenDropSpread }.spanSemitones
        assertTrue(openSpan > closeSpan + 10)
    }
}
