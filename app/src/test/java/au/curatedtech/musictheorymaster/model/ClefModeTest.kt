package au.curatedtech.musictheorymaster.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ClefModeTest {

    @Test
    fun placementForNoteCalculatesAccurateDiatonicOffsetsAcrossClefs() {
        val e4Treble = StaffNoteCatalog.placementForNote("E", preferFlats = false, clefMode = StaffClefMode.Treble)
        assertEquals(0, e4Treble.diatonicOffset)
        assertEquals(StaffClefMode.Treble, e4Treble.assignedClef)

        val middleCTreble = StaffNoteCatalog.placementForNote("C4", preferFlats = false, clefMode = StaffClefMode.Treble)
        assertEquals(-2, middleCTreble.diatonicOffset)

        val g2Bass = StaffNoteCatalog.placementForNote("G2", preferFlats = false, clefMode = StaffClefMode.Bass)
        assertEquals(0, g2Bass.diatonicOffset)
        assertEquals(StaffClefMode.Bass, g2Bass.assignedClef)

        val f3Bass = StaffNoteCatalog.placementForNote("F3", preferFlats = false, clefMode = StaffClefMode.Bass)
        assertEquals(6, f3Bass.diatonicOffset)

        val c3Bass = StaffNoteCatalog.placementForNote("C3", preferFlats = false, clefMode = StaffClefMode.Bass)
        assertEquals(3, c3Bass.diatonicOffset)

        val middleCBass = StaffNoteCatalog.placementForNote("C4", preferFlats = false, clefMode = StaffClefMode.Bass)
        assertEquals(10, middleCBass.diatonicOffset)
    }

    @Test
    fun grandStaffRoutesSubMiddleCToBassAndMiddleCPlusToTreble() {
        val b3Grand = StaffNoteCatalog.placementForNote("B3", preferFlats = false, clefMode = StaffClefMode.GrandStaff)
        assertEquals(StaffClefMode.Bass, b3Grand.assignedClef)
        assertEquals(9, b3Grand.diatonicOffset)

        val c4Grand = StaffNoteCatalog.placementForNote("C4", preferFlats = false, clefMode = StaffClefMode.GrandStaff)
        assertEquals(StaffClefMode.Treble, c4Grand.assignedClef)
        assertEquals(-2, c4Grand.diatonicOffset)
    }

    @Test
    fun bassClefLessonsTransposeOneOctaveDownPreservingIntervals() {
        MusicTheoryCatalog.curriculumLessons.forEach { baseLesson ->
            val bassLesson = MusicTheoryCatalog.lessonFor(
                lessonId = baseLesson.id,
                keyId = "C",
                clefMode = StaffClefMode.Bass,
            )
            assertEquals(baseLesson.tonicMidi - 12, bassLesson.tonicMidi)
            assertEquals(baseLesson.steps.size, bassLesson.steps.size)
            bassLesson.steps.forEach { step ->
                assertEquals(
                    "Bass clef semitones must stay identical in ${bassLesson.id}",
                    step.semitones,
                    MusicTheoryCatalog.semitoneDistanceFrom(step.fromNoteId, step.targetNoteId),
                )
            }
        }
    }

    @Test
    fun speedReaderPoolsCoverTrebleBassAndGrandStaffRanges() {
        val treble = StaffNoteCatalog.speedReaderPoolFor(StaffClefMode.Treble)
        val bass = StaffNoteCatalog.speedReaderPoolFor(StaffClefMode.Bass)
        val grand = StaffNoteCatalog.speedReaderPoolFor(StaffClefMode.GrandStaff)

        assertEquals(8, treble.size)
        assertEquals("C4", treble.first())
        assertEquals("C5", treble.last())

        assertEquals(8, bass.size)
        assertEquals("C3", bass.first())
        assertEquals("C4", bass.last())

        assertEquals(15, grand.size)
        assertTrue("C3" in grand && "C4" in grand && "C5" in grand)
    }

    @Test
    fun altoAndTenorCClefsAnchorMiddleCOnLineThreeAndLineFour() {
        val c4Alto = StaffNoteCatalog.placementForNote("C4", preferFlats = false, clefMode = StaffClefMode.Alto)
        assertEquals(StaffClefMode.Alto, c4Alto.assignedClef)
        assertEquals(4, c4Alto.diatonicOffset)

        val f3Alto = StaffNoteCatalog.placementForNote("F3", preferFlats = false, clefMode = StaffClefMode.Alto)
        assertEquals(0, f3Alto.diatonicOffset)

        val c4Tenor = StaffNoteCatalog.placementForNote("C4", preferFlats = false, clefMode = StaffClefMode.Tenor)
        assertEquals(StaffClefMode.Tenor, c4Tenor.assignedClef)
        assertEquals(6, c4Tenor.diatonicOffset)

        val d3Tenor = StaffNoteCatalog.placementForNote("D3", preferFlats = false, clefMode = StaffClefMode.Tenor)
        assertEquals(0, d3Tenor.diatonicOffset)

        val altoPool = StaffNoteCatalog.speedReaderPoolFor(StaffClefMode.Alto)
        val tenorPool = StaffNoteCatalog.speedReaderPoolFor(StaffClefMode.Tenor)
        assertTrue("F3" in altoPool && "C4" in altoPool && "G" in altoPool)
        assertTrue("D3" in tenorPool && "C4" in tenorPool && "E" in tenorPool)
    }
}
