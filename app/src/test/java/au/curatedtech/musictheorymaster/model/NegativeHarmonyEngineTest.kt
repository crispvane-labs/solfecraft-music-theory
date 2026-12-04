package au.curatedtech.musictheorymaster.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class NegativeHarmonyEngineTest {

    @Test
    fun mirrorPcIsSelfInverseAcrossAllKeysAndMapsTonicToDominant() {
        for (tonic in 0 until 12) {
            assertEquals(
                NegativeHarmonyEngine.normalizePc(tonic + 7),
                NegativeHarmonyEngine.mirrorPc(tonic, tonic),
            )
            assertEquals(
                tonic,
                NegativeHarmonyEngine.mirrorPc(tonic + 7, tonic),
            )
            for (pc in -24..36) {
                val mirroredTwice = NegativeHarmonyEngine.mirrorPc(
                    NegativeHarmonyEngine.mirrorPc(pc, tonic),
                    tonic,
                )
                assertEquals(NegativeHarmonyEngine.normalizePc(pc), mirroredTwice)
            }
        }
        assertEquals(6, NegativeHarmonyEngine.axisPairs(0).size)
    }

    @Test
    fun allPresetsProduceBoundedNegativesAndValidMidiMusicXmlExports() {
        NegativeHarmonyPreset.entries.forEach { preset ->
            val (orig, neg) = NegativeHarmonyEngine.buildComparison(tonicPc = 0, preset = preset)
            assertEquals(orig.size, neg.size)
            assertTrue(orig.size in 1..NegativeHarmonyEngine.MAX_SLOTS)
            neg.forEach { slot ->
                assertTrue(slot.midis.isNotEmpty() && slot.midis.all { it in 46..78 })
            }
            val midi = NegativeHarmonyEngine.exportNegativeMidi(tonicPc = 0, preset = preset)
            assertEquals("MThd", String(midi.take(4).toByteArray(), Charsets.US_ASCII))
            val xml = NegativeHarmonyEngine.exportNegativeMusicXml(tonicPc = 0, preset = preset)
            assertTrue("<score-partwise" in xml)
            assertFalse("<!DOCTYPE" in xml || "<!ENTITY" in xml)
        }
    }
}
