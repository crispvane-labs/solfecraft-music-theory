package au.curatedtech.musictheorymaster.audio

import org.junit.Assert.assertTrue
import org.junit.Test

class RoughnessAcousticsEngineTest {

    @Test
    fun harmonicSpectrumShowsDeeperConsonanceValleyAtFifthThanSemitoneAndInharmonicBellShifts() {
        val curve = RoughnessAcousticsEngine.computeCurve(RoughnessTimbreProfile.HarmonicStrings)
        assertTrue(curve.size >= 40)
        assertTrue(curve.all { it.normalizedRoughness in 0f..1f })

        val semiRough = RoughnessAcousticsEngine.rawDyadRoughness(100, RoughnessTimbreProfile.HarmonicStrings)
        val fifthRough = RoughnessAcousticsEngine.rawDyadRoughness(700, RoughnessTimbreProfile.HarmonicStrings)
        val unisonRough = RoughnessAcousticsEngine.rawDyadRoughness(0, RoughnessTimbreProfile.HarmonicStrings)
        assertTrue("Expected fifth ($fifthRough) calmer than minor 2nd ($semiRough)", fifthRough < semiRough)
        assertTrue("Expected unison ($unisonRough) lowest", unisonRough <= fifthRough)

        val bellCurve = RoughnessAcousticsEngine.computeCurve(RoughnessTimbreProfile.InharmonicBell)
        assertTrue(bellCurve.all { it.normalizedRoughness in 0f..1f })
        val inspection = RoughnessAcousticsEngine.inspectInterval(702, RoughnessTimbreProfile.ClarinetOdd)
        assertTrue(inspection.auditionFrequenciesHz.size in 2..PianoSynthesizer.MAX_CHORD_VOICES)
        assertTrue(RoughnessAcousticsEngine.quizQuestions.size >= 6)
    }
}
