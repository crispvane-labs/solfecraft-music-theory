package au.curatedtech.musictheorymaster.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class StringAcousticsEngineTest {

    @Test
    fun naturalAndArtificialHarmonicsComputeExactPartials() {
        // Violin A4 (69) + 1/3 node (+7 = E5/76) -> sounds +19 = E6/88
        val nat = StringAcousticsEngine.computeNaturalHarmonic(
            OrchestralStringInstrument.Violin,
            stringIndex = 2,
            nodeSpec = NaturalHarmonicSpec.ThirdString1_3,
        )
        assertEquals(69, nat.openStringMidi)
        assertEquals(76, nat.touchNodeMidi)
        assertEquals(88, nat.soundingMidi)

        // Cello G2 (43) stopped +2 (A2 = 45), touch +4th (50) -> sounds A4 (+24 = 69)
        val art = StringAcousticsEngine.computeArtificialTouchFourth(
            OrchestralStringInstrument.Cello,
            stringIndex = 1,
            stoppedOffsetSt = 2,
        )
        assertEquals(45, art.stoppedMidi)
        assertEquals(50, art.touchNodeMidi)
        assertEquals(69, art.soundingMidi)
    }

    @Test
    fun doubleStopValidatorDetectsSameStringNonAdjacentStretchAndCleanOpenResonance() {
        val sameStr = StringAcousticsEngine.evaluateDoubleStop(
            OrchestralStringInstrument.Violin, 0, 2, 0, 5,
        )
        assertEquals(DoubleStopPlayabilityGrade.Impossible, sameStr.grade)

        val nonAdj = StringAcousticsEngine.evaluateDoubleStop(
            OrchestralStringInstrument.Violin, 0, 2, 2, 3,
        )
        assertEquals(DoubleStopPlayabilityGrade.RolledOnly, nonAdj.grade)

        val bassStretch = StringAcousticsEngine.evaluateDoubleStop(
            OrchestralStringInstrument.DoubleBass, 0, 1, 1, 7,
        )
        assertEquals(DoubleStopPlayabilityGrade.StretchCaution, bassStretch.grade)

        val openClean = StringAcousticsEngine.evaluateDoubleStop(
            OrchestralStringInstrument.Violin, 1, 0, 2, 0,
        )
        assertEquals(DoubleStopPlayabilityGrade.Comfortable, openClean.grade)
        assertTrue(openClean.usesOpenStringResonance)
        assertEquals(6, StringAcousticsEngine.quizQuestions.size)
    }
}
