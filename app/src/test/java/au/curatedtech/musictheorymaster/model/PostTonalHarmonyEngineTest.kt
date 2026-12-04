package au.curatedtech.musictheorymaster.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PostTonalHarmonyEngineTest {

    @Test
    fun canonicalSetsComputeExactPrimeFormAndIntervalVectors() {
        val cMajor = PostTonalHarmonyEngine.analyzePitchClassSet(listOf(0, 4, 7))
        assertEquals(listOf(0, 3, 7), cMajor.primeForm)
        assertEquals(listOf(0, 0, 1, 1, 1, 0), cMajor.intervalClassVector)

        val viennese = PostTonalHarmonyEngine.analyzePitchClassSet(listOf(0, 1, 6))
        assertEquals(listOf(0, 1, 6), viennese.primeForm)
        assertEquals(listOf(1, 0, 0, 0, 1, 1), viennese.intervalClassVector)

        val aug = PostTonalHarmonyEngine.analyzePitchClassSet(listOf(2, 6, 10))
        assertEquals(listOf(0, 4, 8), aug.primeForm)
        assertEquals(listOf(0, 0, 0, 3, 0, 0), aug.intervalClassVector)

        val quartal = PostTonalHarmonyEngine.analyzePitchClassSet(listOf(0, 5, 10, 3))
        assertEquals(listOf(0, 2, 5, 7), quartal.primeForm)
        assertEquals(listOf(0, 2, 1, 0, 3, 0), quartal.intervalClassVector)
    }

    @Test
    fun twelveToneMatricesProduceValidTwelveClassBijectionsInEveryRowAndCol() {
        val allTwelve = (0..11).toSet()
        PostTonalHarmonyEngine.rowPresets.forEach { preset ->
            val matrix = PostTonalHarmonyEngine.buildTwelveToneMatrix(preset.primeRow)
            assertEquals(12, matrix.grid.size)
            for (i in 0 until 12) {
                assertEquals(allTwelve, matrix.primeForm(i).toSet())
                assertEquals(allTwelve, matrix.retrogradeForm(i).toSet())
                assertEquals(allTwelve, matrix.inversionForm(i).toSet())
                assertEquals(allTwelve, matrix.retrogradeInversionForm(i).toSet())
            }
            assertEquals(preset.primeRow.reversed(), matrix.retrogradeForm(0))
        }
    }

    @Test
    fun handlesEmptyDuplicatesNegativesAndMalformedRowsSafely() {
        val empty = PostTonalHarmonyEngine.analyzePitchClassSet(emptyList())
        assertTrue(empty.primeForm.isEmpty())
        assertEquals(listOf(0, 0, 0, 0, 0, 0), empty.intervalClassVector)

        val negativeDups = PostTonalHarmonyEngine.analyzePitchClassSet(listOf(-12, 12, 24, -8, 16, 7))
        assertEquals(listOf(0, 3, 7), negativeDups.primeForm)

        val badMatrix = PostTonalHarmonyEngine.buildTwelveToneMatrix(listOf(0, 0, 0, 99))
        assertEquals((0..11).toSet(), badMatrix.primeForm(0).toSet())

        assertEquals(6, PostTonalHarmonyEngine.modernVoicings.size)
        assertEquals(6, PostTonalHarmonyEngine.quizQuestions.size)
        assertTrue(PostTonalHarmonyEngine.quizQuestions.all { it.options.size == 4 && it.correctIndex in 0..3 })
    }
}
