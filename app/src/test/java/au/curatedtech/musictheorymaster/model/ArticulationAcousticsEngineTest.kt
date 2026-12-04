package au.curatedtech.musictheorymaster.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ArticulationAcousticsEngineTest {

    @Test
    fun phraseEventsScaleDurationAndGapsAcrossArticulationsAndClampBpm() {
        val legato = ArticulationAcousticsEngine.buildPhraseEvents(ArticulationStyle.Legato, bpm = 120)
        val stacc = ArticulationAcousticsEngine.buildPhraseEvents(ArticulationStyle.Staccatissimo, bpm = 120)
        assertEquals(8, legato.size)
        assertEquals(8, stacc.size)
        assertTrue(legato.first().durationMs > stacc.first().durationMs * 3)
        assertTrue(stacc.first().gapMs > legato.first().gapMs)

        val extreme = ArticulationAcousticsEngine.buildPhraseEvents(ArticulationStyle.Sforzando, bpm = -999)
        assertTrue(extreme.all { it.durationMs >= 35 && it.gapMs >= 10 })
    }

    @Test
    fun envelopeSamplesRespectBoundsAndGateDropOff() {
        for (style in ArticulationStyle.entries) {
            val env = ArticulationAcousticsEngine.envelopeSamples(style, points = 32)
            assertEquals(32, env.size)
            assertTrue(env.all { it in 0f..1f })
            if (style.gateFraction < 0.85) {
                assertEquals(0f, env.last(), 0.0001f)
            }
        }
        assertEquals(6, ArticulationAcousticsEngine.quizQuestions.size)
    }
}
