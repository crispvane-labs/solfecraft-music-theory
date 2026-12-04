package au.curatedtech.musictheorymaster.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class OrchestrationVoicingEngineTest {

    @Test
    fun allEnsemblesAndDistributionsStayWithinPhysicalRangesAndScoreAccurately() {
        ChamberEnsemble.entries.forEach { ens ->
            VoicingDistribution.entries.forEach { dist ->
                val card = OrchestrationVoicingEngine.scoreEnsemble(
                    ensemble = ens,
                    distribution = dist,
                    keyRootPc = -17,
                    minorChord = dist.ordinal % 2 == 1,
                )
                assertEquals(4, card.assignments.size)
                assertTrue(card.balanceScorePercent in 0..100)
                card.assignments.forEach { slot ->
                    assertTrue(slot.assignedMidi in slot.minMidi..slot.maxMidi)
                    assertTrue(slot.assignedMidi in 28..96)
                    assertFalse(slot.rating == TessituraRating.OutOfRange)
                }
            }
        }
    }

    @Test
    fun exportsValidMidiAndXxeFreeMusicXml() {
        val card = OrchestrationVoicingEngine.scoreEnsemble(
            ChamberEnsemble.BrassQuartet,
            VoicingDistribution.OctaveSpread,
            keyRootPc = 5,
            minorChord = false,
        )
        val midi = OrchestrationVoicingEngine.exportMidi("Brass Blend", card)
        assertEquals("MThd", String(midi.take(4).toByteArray(), Charsets.US_ASCII))
        val xml = OrchestrationVoicingEngine.exportMusicXml("Brass Blend", card)
        assertTrue("<score-partwise" in xml)
        assertFalse("<!DOCTYPE" in xml || "<!ENTITY" in xml)
    }
}
