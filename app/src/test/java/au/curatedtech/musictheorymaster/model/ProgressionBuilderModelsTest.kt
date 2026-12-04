package au.curatedtech.musictheorymaster.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ProgressionBuilderModelsTest {

    @Test
    fun resolvesDiatonicSecondaryDominantsAndBorrowedChordsInMultipleKeys() {
        val gMajorTonic = 67
        val vOfV = ProgressionSlot(RomanChordToken.V_of_V.id, ChordInversion.RootPosition)
        assertEquals("A7", ProgressionBuilderEngine.resolveChordSymbol(gMajorTonic, preferFlats = false, slot = vOfV))
        assertEquals(listOf(69, 73, 76, 79), ProgressionBuilderEngine.resolveSlotMidi(gMajorTonic, vOfV))

        val bVIIFirstInv = ProgressionSlot(RomanChordToken.bVII.id, ChordInversion.FirstInversion)
        assertEquals("F", ProgressionBuilderEngine.resolveChordSymbol(gMajorTonic, preferFlats = false, slot = bVIIFirstInv))
        val invertedMidi = ProgressionBuilderEngine.resolveSlotMidi(gMajorTonic, bVIIFirstInv)
        assertEquals(listOf(81, 84, 89), invertedMidi)
    }

    @Test
    fun encodeAndDecodeEnforceSlotLimitsSanitizationAndAllowlists() {
        val noisyPresets = (1..12).map { idx ->
            CustomProgressionPreset(
                id = "../evil$idx",
                name = "Jazz\u202E\n Idea #$idx LongNameThatShouldTruncateSafely",
                slots = List(12) { ProgressionSlot(RomanChordToken.V7.id, ChordInversion.FirstInversion) },
            )
        }
        val encoded = ProgressionBuilderEngine.encodePresets(noisyPresets)
        val decoded = ProgressionBuilderEngine.decodePresets(encoded)
        assertEquals(ProgressionBuilderEngine.MAX_SAVED_PRESETS, decoded.size)
        decoded.forEach { preset ->
            assertEquals(ProgressionBuilderEngine.MAX_SLOTS, preset.slots.size)
            assertTrue('\n' !in preset.name && '\u202E' !in preset.name)
            assertTrue(".." !in preset.id)
        }

        val badTokensDecoded = ProgressionBuilderEngine.decodePresets(
            "ok|Test|bad_token:root,I:first,ii7:unknown_inv",
        )
        assertEquals(1, badTokensDecoded.size)
        assertEquals(2, badTokensDecoded.first().slots.size)
        assertEquals(RomanChordToken.I.id, badTokensDecoded.first().slots[0].tokenId)
        assertEquals(ChordInversion.FirstInversion, badTokensDecoded.first().slots[0].inversion)
        assertEquals(RomanChordToken.ii7.id, badTokensDecoded.first().slots[1].tokenId)
        assertEquals(ChordInversion.RootPosition, badTokensDecoded.first().slots[1].inversion)
    }
}
