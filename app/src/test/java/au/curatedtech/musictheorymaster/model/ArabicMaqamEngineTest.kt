package au.curatedtech.musictheorymaster.model

import kotlin.math.pow
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ArabicMaqamEngineTest {

    @Test
    fun rastNeutralThirdAndSeventhDifferExactlyByQuarterTone() {
        val rast = ArabicMaqamEngine.catalog.first { it.id == "maqam_rast" }
        assertEquals(350, rast.degrees[2].cents24Edo)
        assertEquals(400, rast.degrees[2].cents12Tet)
        assertEquals(2, rast.quarterToneCount)

        val freqsQt = ArabicMaqamEngine.frequenciesHz(rast, rootMidi = 60, concertA4Hz = 440, quarterToneMode = true)
        val freqs12 = ArabicMaqamEngine.frequenciesHz(rast, rootMidi = 60, concertA4Hz = 440, quarterToneMode = false)
        val ratio = freqs12[2] / freqsQt[2]
        assertEquals(2.0.pow(50.0 / 1200.0), ratio, 0.002)
    }

    @Test
    fun allMaqamFrequenciesStayBoundedAcrossExtremeA4Settings() {
        ArabicMaqamEngine.catalog.forEach { spec ->
            listOf(100, 415, 440, 466, 999).forEach { a4 ->
                listOf(true, false).forEach { qt ->
                    val freqs = ArabicMaqamEngine.frequenciesHz(spec, 60, a4, qt)
                    assertEquals(8, freqs.size)
                    assertTrue(freqs.all { it in ArabicMaqamEngine.MIN_HZ..ArabicMaqamEngine.MAX_HZ })
                    assertTrue(ArabicMaqamEngine.sayrContourHz(spec, 60, a4, qt).size >= 5)
                }
            }
        }
    }

    @Test
    fun bayatiNeutralSecondIs150Cents() {
        val bayati = ArabicMaqamEngine.catalog.first { it.id == "maqam_bayati" }
        assertEquals(150, bayati.degrees[1].cents24Edo)
        assertTrue(bayati.degrees[1].isQuarterTone)
    }

    @Test
    fun quizQuestionsAreComplete() {
        assertEquals(6, ArabicMaqamEngine.quizQuestions.size)
        ArabicMaqamEngine.quizQuestions.forEach { q ->
            assertEquals(4, q.options.size)
            assertTrue(q.correctIndex in q.options.indices)
            assertTrue(q.explanation.isNotBlank())
        }
    }
}
