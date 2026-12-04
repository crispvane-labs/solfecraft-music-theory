package au.curatedtech.musictheorymaster.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BebopEnclosureEngineTest {

    @Test
    fun allPatternsAndPresetsStayWithinSoloAndCompingRegisterLimits() {
        BebopProgressionPreset.entries.forEach { preset ->
            BebopEnclosurePattern.entries.forEach { pattern ->
                BebopGuideTarget.entries.forEach { target ->
                    val phrase = BebopEnclosureEngine.generatePhrase(5, preset, pattern, target)
                    assertEquals(4, phrase.bars.size)
                    assertTrue(phrase.allNotes.size in 16..BebopEnclosureEngine.MAX_NOTES)
                    assertTrue(phrase.allNotes.all { it.midi in BebopEnclosureEngine.MIN_SOLO_MIDI..BebopEnclosureEngine.MAX_SOLO_MIDI })
                    assertTrue(phrase.allNotes.all { note -> note.compChordMidis.all { it in 48..76 } })
                    assertEquals(4, phrase.allNotes.count { it.isTarget })
                }
            }
        }
    }

    @Test
    fun parkerFourNoteEnclosureFramesTargetPitchCleanlyAndExportsValidArtifacts() {
        val phrase = BebopEnclosureEngine.generatePhrase(
            keyRootPc = 0, // C Major
            preset = BebopProgressionPreset.MajorTwoFiveOne,
            pattern = BebopEnclosurePattern.FourNotePivot,
            targetTone = BebopGuideTarget.Third,
        )
        // Bar 1 = Dm7 -> 3rd is F; pattern [+2, +1, -1, target] -> G, F#, E, F
        val bar1 = phrase.bars[0].notes
        val targetNote = bar1.first { it.isTarget }
        assertEquals(5, targetNote.midi % 12) // F
        assertEquals(7, bar1[0].midi % 12) // G
        assertEquals(6, bar1[1].midi % 12) // F#
        assertEquals(4, bar1[2].midi % 12) // E

        val seq = BebopEnclosureEngine.toPlaybackSequence(phrase, includeComping = true)
        assertTrue(seq.any { it.size > 1 })

        val midi = BebopEnclosureEngine.exportMidi(
            keyRootPc = 0,
            preset = BebopProgressionPreset.MajorTwoFiveOne,
            pattern = BebopEnclosurePattern.UpperDiatonicLowerHalf,
            targetTone = BebopGuideTarget.Seventh,
        )
        assertTrue(midi.size >= 14 && midi[0] == 'M'.code.toByte())

        val xml = BebopEnclosureEngine.exportMusicXml(
            keyRootPc = 10,
            preset = BebopProgressionPreset.Turnaround,
            pattern = BebopEnclosurePattern.DoubleChromaticBelow,
            targetTone = BebopGuideTarget.Third,
        )
        assertTrue(xml.contains("<score-partwise") && !xml.contains("<!ENTITY"))
        assertFalse(BebopEnclosureEngine.quizQuestions.size < 6)
    }
}
