package au.curatedtech.musictheorymaster.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class MessiaenModesEngineTest {

    @Test
    fun limitedTranspositionCountsMatchExactMathematicalTheory() {
        assertEquals(2, MessiaenModesEngine.distinctTranspositionCount(MessiaenModeType.Mode1))
        assertEquals(3, MessiaenModesEngine.distinctTranspositionCount(MessiaenModeType.Mode2))
        assertEquals(4, MessiaenModesEngine.distinctTranspositionCount(MessiaenModeType.Mode3))
        assertEquals(6, MessiaenModesEngine.distinctTranspositionCount(MessiaenModeType.Mode4))
        assertEquals(6, MessiaenModesEngine.distinctTranspositionCount(MessiaenModeType.Mode5))
        assertEquals(6, MessiaenModesEngine.distinctTranspositionCount(MessiaenModeType.Mode6))
        assertEquals(6, MessiaenModesEngine.distinctTranspositionCount(MessiaenModeType.Mode7))

        MessiaenModeType.entries.forEach { mode ->
            assertEquals(
                "Mismatch for ${mode.shortLabel}",
                mode.expectedTranspositions,
                MessiaenModesEngine.distinctTranspositionCount(mode),
            )
        }
        assertEquals("T0 ≡ T3 ≡ T6 ≡ T9", MessiaenModesEngine.buildScale(MessiaenModeType.Mode2, 0).equivalenceLabel)
        assertEquals("T0 ≡ T4 ≡ T8", MessiaenModesEngine.buildScale(MessiaenModeType.Mode3, 0).equivalenceLabel)
    }

    @Test
    fun extremeTranspositionsClampAndExportsAreValid() {
        val instLow = MessiaenModesEngine.buildScale(MessiaenModeType.Mode3, -99)
        val instHigh = MessiaenModesEngine.buildScale(MessiaenModeType.Mode2, 999)
        assertTrue(instLow.normalizedTransposition in 0..3)
        assertTrue(instHigh.normalizedTransposition in 0..2)
        assertTrue(instLow.ascendingMidis.all { it in 48..84 })
        assertTrue(instHigh.chordVoicings.all { it.second.isNotEmpty() && it.second.all { m -> m in 48..84 } })

        val midi = MessiaenModesEngine.exportMidi(MessiaenModeType.Mode2, 1)
        assertEquals("MThd", String(midi.sliceArray(0..3), Charsets.US_ASCII))

        val xml = MessiaenModesEngine.exportMusicXml(MessiaenModeType.Mode6, 2)
        assertTrue("<score-partwise" in xml)
        assertFalse("<!ENTITY" in xml || "<!DOCTYPE" in xml)
    }
}
