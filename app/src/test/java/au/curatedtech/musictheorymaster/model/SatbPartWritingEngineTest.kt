package au.curatedtech.musictheorymaster.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SatbPartWritingEngineTest {

    @Test
    fun allReferenceSolutionsPassWithZeroVoiceLeadingFaults() {
        SatbPartWritingEngine.exercises.forEach { ex ->
            val refGrade = SatbPartWritingEngine.gradeExercise(ex, ex.referenceChords)
            assertTrue("Reference ${ex.id} failed: ${refGrade.voiceLeadingIssues} / ${refGrade.chordToneNotes}", refGrade.passed)
            assertEquals(100, refGrade.scorePercent)

            val starterGrade = SatbPartWritingEngine.gradeExercise(ex, ex.startingChords)
            assertFalse("Starter ${ex.id} should contain faults before editing", starterGrade.passed)
            assertTrue(starterGrade.scorePercent < 100)
        }
    }

    @Test
    fun nudgeVoiceKeepsBassLockedClampsRangesAndExportsSafely() {
        val ex = SatbPartWritingEngine.exercises.first()
        val lockedBass = SatbPartWritingEngine.nudgeVoice(ex.referenceChords, 0, SatbVoice.Bass, +5)
        assertEquals(ex.referenceChords[0].bassMidi, lockedBass[0].bassMidi)

        val clampedSoprano = SatbPartWritingEngine.nudgeVoice(ex.referenceChords, 0, SatbVoice.Soprano, +12)
        val extraClamped = SatbPartWritingEngine.nudgeVoice(clampedSoprano, 0, SatbVoice.Soprano, +12)
        assertTrue(extraClamped[0].sopranoMidi in SatbVoice.Soprano.minMidi..SatbVoice.Soprano.maxMidi)

        val midi = SatbPartWritingEngine.exportMidi("Test SATB", ex.referenceChords)
        assertEquals("MThd", String(midi.take(4).toByteArray(), Charsets.US_ASCII))
        val xml = SatbPartWritingEngine.exportMusicXml("Test SATB", ex.referenceChords)
        assertTrue("<score-partwise" in xml && "<!DOCTYPE" !in xml)
    }
}
