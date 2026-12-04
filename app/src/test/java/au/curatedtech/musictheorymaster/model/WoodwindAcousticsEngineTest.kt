package au.curatedtech.musictheorymaster.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class WoodwindAcousticsEngineTest {

    @Test
    fun clarinetStoppedCylinderUsesThirdHarmonicTwelfthAndWeakEvenPartials() {
        val clar = WoodwindInstrumentSpec.ClarinetBb
        assertEquals(19, clar.boreType.overblowSemitones)
        assertTrue(clar.boreType.partialAmplitudes[1] < 0.15f) // H2 strongly suppressed
        assertTrue(clar.boreType.partialAmplitudes[2] > 0.75f) // H3 strongly resonant

        val altoSax = WoodwindInstrumentSpec.AltoSaxEb
        assertEquals(12, altoSax.boreType.overblowSemitones)
        assertEquals(-9, altoSax.concertMinusWrittenSemitones)
    }

    @Test
    fun allWoodwindRegistersRemainBoundedAndProduceAuditionSequences() {
        WoodwindInstrumentSpec.entries.forEach { inst ->
            inst.registers.indices.forEach { regIdx ->
                val rep = WoodwindAcousticsEngine.inspectRegister(inst, regIdx)
                assertTrue(rep.lowConcertMidi in WoodwindAcousticsEngine.MIN_WW_MIDI..WoodwindAcousticsEngine.MAX_WW_MIDI)
                assertTrue(rep.highConcertMidi in rep.lowConcertMidi..WoodwindAcousticsEngine.MAX_WW_MIDI)
                val jump = WoodwindAcousticsEngine.buildOverblowJumpSequence(inst, regIdx)
                assertEquals(3, jump.size)
                assertTrue(WoodwindAcousticsEngine.buildRegisterSpanSequence(inst, regIdx).isNotEmpty())
            }
        }
        assertFalse(WoodwindAcousticsEngine.quizQuestions.size < 6)
    }
}
