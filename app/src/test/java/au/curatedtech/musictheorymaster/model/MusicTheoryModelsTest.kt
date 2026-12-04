package au.curatedtech.musictheorymaster.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class MusicTheoryModelsTest {

    @Test
    fun circleOfFifthsHasTwelveKeysWithSevenChordsEachAndCadences() {
        val keys = MusicTheoryCatalog.circleKeys
        assertEquals(12, keys.size)
        keys.forEach { key ->
            assertEquals("${key.majorName} should have 7 diatonic chords", 7, key.diatonicChords.size)
            assertEquals("${key.majorName} cadence should have 4 chords", 4, key.cadenceChordsMidi.size)
            key.diatonicChords.forEach { chord ->
                val expectedVoices = if (chord.roman == "V(7)") 4 else 3
                assertEquals("${key.majorName} ${chord.name} note count", expectedVoices, chord.midiNotes.size)
            }
        }
    }

    @Test
    fun gMajorMatchesExpectedRelativeMinorAndDiatonicChords() {
        val gMajor = MusicTheoryCatalog.circleKeys[1]
        assertEquals("G Major", gMajor.majorName)
        assertEquals("E Minor", gMajor.relativeMinor)
        assertEquals("1 Sharp (F♯) • Diatonic", gMajor.keySignatureLabel)
        assertEquals(
            listOf("G", "Am", "Bm", "C", "D7", "Em", "F♯dim"),
            gMajor.diatonicChords.map { it.name },
        )
    }

    @Test
    fun semitoneDistanceAndCMajorScaleStepsAreAccurate() {
        assertEquals(0, MusicTheoryCatalog.semitoneDistanceFromD("D"))
        assertEquals(1, MusicTheoryCatalog.semitoneDistanceFromD("D#"))
        assertEquals(2, MusicTheoryCatalog.semitoneDistanceFromD("E"))
        assertTrue(MusicTheoryCatalog.isTargetWholeStepFromD("E"))
        assertFalse(MusicTheoryCatalog.isTargetWholeStepFromD("D#"))

        val steps = MusicTheoryCatalog.cMajorScaleSteps
        assertEquals(7, steps.size)
        assertEquals(listOf(2, 2, 1, 2, 2, 2, 1), steps.map { it.semitones })
        assertEquals("C5", steps.last().targetNoteId)
    }

    @Test
    fun allScaleCategoriesContainPlayableFormulasAndSupportSearch() {
        ScaleCategory.entries.forEach { category ->
            val items = MusicTheoryCatalog.formulasFor(category, "")
            assertTrue("${category.label} should not be empty", items.isNotEmpty())
            items.forEach { item ->
                assertTrue("${item.name} should have MIDI intervals", item.midiIntervals.size >= 5)
            }
        }
        val bluesMatches = MusicTheoryCatalog.formulasFor(ScaleCategory.MajorMinor, "blues")
        assertEquals(1, bluesMatches.size)
        assertEquals("Blues Scale", bluesMatches.first().name)
    }

    @Test
    fun earQuizDeckHasTenValidQuestionsWithUniqueCorrectAnswers() {
        val deck = MusicTheoryCatalog.earQuizDeck
        assertEquals(10, deck.size)
        deck.forEach { question ->
            assertEquals(4, question.options.size)
            assertEquals(1, question.options.count { it.isCorrect })
            assertEquals(3, question.targetMidiNotes.size)
        }
        val firstCorrect = deck.first().options.first { it.isCorrect }
        assertEquals("B", firstCorrect.letter)
        assertEquals("C Minor Triad", firstCorrect.title)
    }

    @Test
    fun allTwelveCurriculumLessonsHaveValidPlayableSteps() {
        val lessons = MusicTheoryCatalog.curriculumLessons
        assertEquals(12, lessons.size)
        val validIds = MusicTheoryCatalog.pianoNotes.map { it.id }.toSet()
        lessons.forEach { lesson ->
            assertTrue("${lesson.id} should have steps", lesson.steps.isNotEmpty())
            assertTrue("${lesson.id} should have playback sequence", lesson.fullPlaybackChordsMidi.isNotEmpty())
            assertEquals(
                "${lesson.id} formulaNodes size",
                lesson.steps.size + 1,
                lesson.formulaNodes.size,
            )
            lesson.steps.forEachIndexed { idx, step ->
                assertTrue("${lesson.id} invalid fromNoteId ${step.fromNoteId}", step.fromNoteId in validIds)
                assertTrue("${lesson.id} invalid targetNoteId ${step.targetNoteId}", step.targetNoteId in validIds)
                assertEquals(
                    "${lesson.id} formula node ${idx + 1} noteId",
                    step.targetNoteId,
                    lesson.formulaNodes[idx + 1].noteId,
                )
                assertEquals(
                    "${lesson.id} step ${step.stepNumber} semitone mismatch",
                    step.semitones,
                    MusicTheoryCatalog.semitoneDistanceFrom(step.fromNoteId, step.targetNoteId),
                )
            }
        }
    }

    @Test
    fun cNaturalMinorLessonFollowsAeolianFormula() {
        val minorLesson = MusicTheoryCatalog.lessonById("unit_4_minor_scale")
        assertTrue(minorLesson.preferFlats)
        assertEquals(7, minorLesson.steps.size)
        assertEquals(listOf(2, 1, 2, 2, 1, 2, 2), minorLesson.steps.map { it.semitones })
        assertEquals("C5", minorLesson.steps.last().targetNoteId)
    }

    @Test
    fun seventhChordEarDeckHasEightValidFourNoteQuestions() {
        val deck = MusicTheoryCatalog.seventhEarQuizDeck
        assertEquals(8, deck.size)
        deck.forEach { question ->
            assertEquals(4, question.targetMidiNotes.size)
            assertEquals(4, question.options.size)
            assertEquals(1, question.options.count { it.isCorrect })
        }
        assertEquals("C Major 7th", deck[0].options.first { it.isCorrect }.title)
        assertEquals("G Dominant 7th", deck[1].options.first { it.isCorrect }.title)
        assertEquals("D Minor 7th", deck[2].options.first { it.isCorrect }.title)
        assertEquals("B Half-Dim 7th", deck[3].options.first { it.isCorrect }.title)
    }

    @Test
    fun speedReaderNotesSpanNaturalC4ToC5Octave() {
        val notes = MusicTheoryCatalog.speedReaderNoteIds
        assertEquals(listOf("C4", "D", "E", "F", "G", "A", "B", "C5"), notes)
        assertEquals(60, MusicTheoryCatalog.midiForNoteId(notes.first()))
        assertEquals(72, MusicTheoryCatalog.midiForNoteId(notes.last()))
    }

    @Test
    fun allTwelveTransposedMajorAndMinorLessonsHaveValidIntervalsAndWindows() {
        assertEquals(12, MusicTheoryCatalog.transpositionKeys.size)
        MusicTheoryCatalog.transpositionKeys.forEach { key ->
            val window = MusicTheoryCatalog.pianoWindowFor(key.tonicMidi)
            listOf(
                "unit_3_major_scale" to listOf(2, 2, 1, 2, 2, 2, 1),
                "unit_4_minor_scale" to listOf(2, 1, 2, 2, 1, 2, 2),
            ).forEach { (lessonId, expectedSemitones) ->
                val lesson = MusicTheoryCatalog.lessonFor(lessonId, key.id)
                assertEquals("${key.id} $lessonId step count", 7, lesson.steps.size)
                assertEquals("${key.id} $lessonId formula node count", 8, lesson.formulaNodes.size)
                assertEquals("${key.id} $lessonId intervals", expectedSemitones, lesson.steps.map { it.semitones })
                lesson.steps.forEachIndexed { idx, step ->
                    assertEquals(
                        "${key.id} $lessonId step ${idx + 1} distance",
                        step.semitones,
                        MusicTheoryCatalog.semitoneDistanceFrom(step.fromNoteId, step.targetNoteId),
                    )
                    assertEquals(lesson.formulaNodes[idx + 1].noteId, step.targetNoteId)
                }
                lesson.formulaNodes.forEach { node ->
                    val midi = MusicTheoryCatalog.midiForNoteId(node.noteId)
                    assertTrue(
                        "${key.id} $lessonId note ${node.noteId} ($midi) outside window ${window.minWhiteMidi}..${window.maxWhiteMidi}",
                        midi in window.minWhiteMidi..window.maxWhiteMidi,
                    )
                }
            }
        }
    }

    @Test
    fun canonicalNoteIdAndMidiRoundTripAcrossThreeOctaves() {
        assertEquals("C4", MusicTheoryCatalog.canonicalNoteId(60))
        assertEquals("C#", MusicTheoryCatalog.canonicalNoteId(61))
        assertEquals("B", MusicTheoryCatalog.canonicalNoteId(71))
        assertEquals("C5", MusicTheoryCatalog.canonicalNoteId(72))
        for (midi in 57..81) {
            val id = MusicTheoryCatalog.canonicalNoteId(midi)
            assertEquals("Round-trip failed for MIDI $midi -> $id", midi, MusicTheoryCatalog.midiForNoteId(id))
        }
    }

    @Test
    fun chordProgressionPresetsResolveValidChordsInAllTwelveKeys() {
        val presets = MusicTheoryCatalog.progressionPresets
        assertEquals(5, presets.size)
        MusicTheoryCatalog.circleKeys.forEach { circleKey ->
            presets.forEach { preset ->
                val chords = MusicTheoryCatalog.resolveProgressionChords(circleKey, preset.chordIndices)
                assertEquals("${circleKey.majorName} ${preset.name} count", 4, chords.size)
                chords.forEach { chord ->
                    assertTrue("${circleKey.majorName} ${chord.name} should have notes", chord.midiNotes.size >= 3)
                }
            }
        }
        val gMajor = MusicTheoryCatalog.circleKeys[1]
        val jazz251 = presets.first { it.id == "jazz_251" }
        assertEquals(
            listOf("Am", "D7", "G", "Em"),
            MusicTheoryCatalog.resolveProgressionChords(gMajor, jazz251.chordIndices).map { it.name },
        )
    }

    @Test
    fun unitsSixSevenAndEightCoverHarmonicMinorDorianAndDominantSeventhVoiceLeading() {
        val harmonicMinor = MusicTheoryCatalog.lessonById("unit_6_harmonic_minor")
        assertEquals(listOf(2, 1, 2, 2, 1, 3, 1), harmonicMinor.steps.map { it.semitones })
        assertTrue(MusicTheoryCatalog.lessonFor("unit_6_harmonic_minor", "C", StaffClefMode.Bass).keySignatureLabel.contains("Bass Clef"))

        val dorian = MusicTheoryCatalog.lessonById("unit_7_church_modes")
        assertEquals(listOf(2, 1, 2, 2, 2, 1, 2), dorian.steps.map { it.semitones })

        val dominant7 = MusicTheoryCatalog.lessonById("unit_8_dominant_sevenths")
        assertEquals(listOf(4, 3, 3, 2), dominant7.steps.map { it.semitones })

        val melodicMinor = MusicTheoryCatalog.lessonById("unit_9_melodic_minor")
        assertEquals(listOf(2, 1, 2, 2, 2, 2, 1), melodicMinor.steps.map { it.semitones })

        val pivot = MusicTheoryCatalog.lessonById("unit_12_pivot_modulation")
        assertEquals(6, pivot.steps.size)
        assertTrue(pivot.formulaNodes.any { it.noteId == "F#" })
    }
}
