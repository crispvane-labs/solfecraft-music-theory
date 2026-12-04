package au.curatedtech.musictheorymaster.model

import kotlin.math.abs
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SightSingingEngineTest {

    @Test
    fun `generatePhrase is deterministic and honors difficulty step bounds`() {
        for (diff in PhraseDifficulty.entries) {
            for (seed in 0..3) {
                val p1 = SightSingingEngine.generatePhrase(0, SolfegePhraseMode.Major, diff, seed)
                val p2 = SightSingingEngine.generatePhrase(0, SolfegePhraseMode.Major, diff, seed)
                assertEquals(p1, p2)
                assertEquals(diff.noteCount, p1.steps.size)
                for (i in 1 until p1.steps.size) {
                    val gap = abs(p1.steps[i].degreeIndex - p1.steps[i - 1].degreeIndex)
                    assertTrue(
                        "Step gap $gap exceeded max ${diff.maxLeapDegrees} for ${diff.name} seed $seed",
                        gap <= diff.maxLeapDegrees,
                    )
                }
                val lastDeg = p1.steps.last().degreeIndex
                assertTrue("Expected tonic resolution (0 or 7), got $lastDeg", lastDeg == 0 || lastDeg == 7)
            }
        }
    }

    @Test
    fun `minor and modal solfege modes apply chromatic movable-Do inflections`() {
        assertEquals("Me", SightSingingEngine.syllableForDegree(SolfegePhraseMode.NaturalMinor, 2))
        assertEquals("Le", SightSingingEngine.syllableForDegree(SolfegePhraseMode.NaturalMinor, 5))
        assertEquals("Te", SightSingingEngine.syllableForDegree(SolfegePhraseMode.NaturalMinor, 6))

        assertEquals("Ti", SightSingingEngine.syllableForDegree(SolfegePhraseMode.HarmonicMinor, 6))
        assertEquals("La", SightSingingEngine.syllableForDegree(SolfegePhraseMode.Dorian, 5))
        assertEquals("Mi", SightSingingEngine.syllableForDegree(SolfegePhraseMode.Mixolydian, 2))
        assertEquals("Te", SightSingingEngine.syllableForDegree(SolfegePhraseMode.Mixolydian, 6))
    }

    @Test
    fun `evaluateSyllableGuess scores exact matches and partial mistakes cleanly`() {
        val phrase = SightSingingEngine.generatePhrase(0, SolfegePhraseMode.Major, PhraseDifficulty.Stepwise, 0)
        val exactDegrees = phrase.steps.map { it.degreeIndex }
        val exactEval = SightSingingEngine.evaluateSyllableGuess(phrase, exactDegrees)
        assertEquals(phrase.steps.size, exactEval.exactMatches)
        assertEquals(100, exactEval.accuracyPct)
        assertTrue(exactEval.stepCorrectFlags.all { it })

        val perturbed = exactDegrees.toMutableList()
        perturbed[1] = (perturbed[1] + 2) % 8
        val partialEval = SightSingingEngine.evaluateSyllableGuess(phrase, perturbed)
        assertEquals(phrase.steps.size - 1, partialEval.exactMatches)
        assertFalse(partialEval.stepCorrectFlags[1])
    }

    @Test
    fun `keyOptions clamp safely and produce non-empty audio and export payloads`() {
        val phrase = SightSingingEngine.generatePhrase(-5, SolfegePhraseMode.Dorian, PhraseDifficulty.Triadic, 99)
        assertEquals("C", phrase.keyLabel)
        val seq = SightSingingEngine.cadencePlusPhraseMidi(phrase)
        assertEquals(4 + phrase.steps.size, seq.size)

        val midi = SightSingingEngine.exportMidi(phrase)
        assertTrue(midi.size > 20)
        assertEquals('M'.code.toByte(), midi[0])
        assertEquals('T'.code.toByte(), midi[1])
        assertEquals('h'.code.toByte(), midi[2])
        assertEquals('d'.code.toByte(), midi[3])

        val xml = SightSingingEngine.exportMusicXml(phrase)
        assertTrue(xml.contains("<score-partwise"))
        assertFalse(xml.contains("<!ENTITY"))
    }
}
