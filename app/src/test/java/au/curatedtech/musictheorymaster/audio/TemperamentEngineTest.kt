package au.curatedtech.musictheorymaster.audio

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs

class TemperamentEngineTest {

    @Test
    fun justIntonationProducesPureHarmonicRatiosOverTonic() {
        val c4 = TemperamentEngine.frequencyHz(60, HistoricalTemperament.JustIntonation5Limit, rootPitchClass = 0)
        val e4 = TemperamentEngine.frequencyHz(64, HistoricalTemperament.JustIntonation5Limit, rootPitchClass = 0)
        val g4 = TemperamentEngine.frequencyHz(67, HistoricalTemperament.JustIntonation5Limit, rootPitchClass = 0)
        assertTrue(abs((e4 / c4) - 1.25) < 0.001)
        assertTrue(abs((g4 / c4) - 1.50) < 0.001)
    }

    @Test
    fun pythagoreanProducesPureFifthsAndWideMajorThird() {
        val c4 = TemperamentEngine.frequencyHz(60, HistoricalTemperament.Pythagorean, rootPitchClass = 0)
        val e4 = TemperamentEngine.frequencyHz(64, HistoricalTemperament.Pythagorean, rootPitchClass = 0)
        assertTrue(abs((e4 / c4) - (81.0 / 64.0)) < 0.001)
    }

    @Test
    fun equal12TetMatchesMidiToFrequencyAndSynthesisClampsExtremesSafely() {
        val a4 = TemperamentEngine.frequencyHz(69, HistoricalTemperament.Equal12Tet, concertA4Hz = 440.0)
        assertEquals(440.0, a4, 0.01)

        val nanSafe = TemperamentEngine.frequencyHz(
            midiNote = 999,
            temperament = HistoricalTemperament.WerckmeisterIII,
            rootPitchClass = -42,
            concertA4Hz = Double.NaN,
            extraCents = Double.POSITIVE_INFINITY,
        )
        assertTrue(nanSafe.isFinite() && nanSafe in 20.0..8_000.0)

        val pcm = PianoSynthesizer.synthesizeFrequencies(
            frequenciesHz = listOf(Double.NaN, -10.0, 261.63, 327.03, 392.0) + List(100) { 440.0 },
            durationMs = 120,
            sampleRate = 16_000,
        )
        assertEquals((120 * 16_000) / 1000, pcm.size)
        assertEquals(0, PianoSynthesizer.synthesizeFrequencies(listOf(Double.NaN, -5.0)).size)
    }

    @Test
    fun allIntonationQuizQuestionsAndTemperamentsAreValid() {
        HistoricalTemperament.entries.forEach { t ->
            assertEquals(12, t.centOffsets.size)
        }
        assertEquals(6, TemperamentEngine.intonationQuiz.size)
        TemperamentEngine.intonationQuiz.forEach { q ->
            assertEquals(4, q.options.size)
            assertEquals(4, q.options.distinct().size)
            assertTrue(q.correctIndex in 0..3)
            assertTrue(q.freqsA.isNotEmpty() && q.freqsB.isNotEmpty())
        }
    }
}
