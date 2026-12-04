package au.curatedtech.musictheorymaster.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs

class ConductingRubatoEngineTest {

    @Test
    fun conductingPatternsAndAgogicCurvesRespectPhraseDurationAndClamps() {
        ConductingMeterPattern.entries.forEach { pat ->
            assertEquals(pat.beatsPerBar, pat.ictusPoints.size)
            val steady = ConductingRubatoEngine.buildTempoCurve(pat, TempoCurveKind.Steady, baseBpm = 96)
            val rubato = ConductingRubatoEngine.buildTempoCurve(pat, TempoCurveKind.ChopinRubato, baseBpm = 96)
            assertEquals(pat.beatsPerBar * 2, steady.size)
            assertEquals(steady.size, rubato.size)

            val steadyTotal = steady.sumOf { it.actualMs }.toDouble()
            val rubatoTotal = rubato.sumOf { it.actualMs }.toDouble()
            val driftRatio = abs(rubatoTotal - steadyTotal) / steadyTotal
            assertTrue("Rubato phrase total drifted by $driftRatio", driftRatio <= 0.03)

            val accel = ConductingRubatoEngine.buildTempoCurve(pat, TempoCurveKind.Accelerando, baseBpm = 84)
            assertTrue(accel.last().effectiveBpm > accel.first().effectiveBpm)
            val rit = ConductingRubatoEngine.buildTempoCurve(pat, TempoCurveKind.Ritardando, baseBpm = 84)
            assertTrue(rit.last().effectiveBpm < rit.first().effectiveBpm)
        }

        val extreme = ConductingRubatoEngine.buildTempoCurve(ConductingMeterPattern.SevenEight223, TempoCurveKind.Ritardando, baseBpm = -999)
        assertTrue(extreme.all { it.actualMs in 180..2200 })
        val expressive = ConductingRubatoEngine.toExpressiveEvents(extreme, ConductingMeterPattern.SevenEight223)
        assertEquals(extreme.size, expressive.size)
        assertTrue(ConductingRubatoEngine.quizQuestions.size >= 6)
    }
}
