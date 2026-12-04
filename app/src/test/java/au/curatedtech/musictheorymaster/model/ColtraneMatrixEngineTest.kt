package au.curatedtech.musictheorymaster.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ColtraneMatrixEngineTest {

    @Test
    fun fourAxesFormEquilateralMajorThirdTrianglesWithValidMidiExports() {
        val coveredPitchClasses = mutableSetOf<Int>()
        for (axis in ColtraneAxis.entries) {
            assertEquals(3, axis.tonicPitchClasses.size)
            val diffs = listOf(
                ((axis.tonicPitchClasses[1] - axis.tonicPitchClasses[0]) % 12 + 12) % 12,
                ((axis.tonicPitchClasses[2] - axis.tonicPitchClasses[1]) % 12 + 12) % 12,
            )
            // Equilateral triangle spaced by 4 or 8 semitones around the chromatic circle
            assertTrue(diffs.all { it == 4 || it == 8 })
            coveredPitchClasses.addAll(axis.tonicPitchClasses)

            for (style in ColtranePatternStyle.entries) {
                val prog = ColtraneMatrixEngine.buildProgression(axis, style)
                assertTrue(prog.steps.size >= 7)
                assertTrue(prog.steps.all { s -> s.midis.all { it in 48..76 } })
            }
        }
        assertEquals(12, coveredPitchClasses.size)

        val gs = ColtraneMatrixEngine.buildProgression(ColtraneAxis.BGEb, ColtranePatternStyle.GiantStepsCycle)
        val midi = ColtraneMatrixEngine.exportMidi(gs)
        assertEquals("MThd", String(midi.sliceArray(0..3), Charsets.US_ASCII))
        assertEquals(6, ColtraneMatrixEngine.quizQuestions.size)
    }
}
