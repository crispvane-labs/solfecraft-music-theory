package au.curatedtech.musictheorymaster.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class GuitarFretboardMapperTest {

    @Test
    fun openStringAndFretMidiPositionsMatchStandardGuitarTuningAndClampSafely() {
        assertEquals(64, GuitarFretboardMapper.midiForStringAndFret(0, 0)) // High E4
        assertEquals(40, GuitarFretboardMapper.midiForStringAndFret(5, 0)) // Low E2
        assertEquals(45, GuitarFretboardMapper.midiForStringAndFret(5, 5)) // Low A2
        assertEquals(40, GuitarFretboardMapper.midiForStringAndFret(99, -5)) // Out-of-bounds safely clamped
        assertEquals(76, GuitarFretboardMapper.midiForStringAndFret(0, 50)) // Clamped to MAX_FRET
    }

    @Test
    fun mapsMajorScaleAndDiatonicSeventhChordsAccuratelyAcrossTwelveFrets() {
        val cMajorMarkers = GuitarFretboardMapper.mapScale(
            rootPitchClass = 0,
            intervals = listOf(0, 2, 4, 5, 7, 9, 11),
            preferFlats = false,
        )
        assertTrue(cMajorMarkers.any { it.stringIndex == 4 && it.fret == 3 && it.noteLabel == "C" && it.isRoot })
        assertTrue(cMajorMarkers.none { it.noteLabel.contains("♯") || it.noteLabel.contains("♭") })

        val g7Markers = GuitarFretboardMapper.mapChord(
            rootPitchClass = 7,
            chordMidiNotes = listOf(55, 59, 62, 65),
            preferFlats = true,
        )
        assertTrue(g7Markers.any { it.degreeLabel == "R" && it.noteLabel == "G" && it.isRoot })
        assertTrue(g7Markers.any { it.degreeLabel == "♭7" && it.noteLabel == "F" })
        assertTrue(g7Markers.all { it.isChordTone })
    }

    @Test
    fun supportsFourStringBassReentrantUkuleleAndCapoTranspositionFiltering() {
        assertEquals(43, GuitarFretboardMapper.midiForStringAndFret(0, 0, FretboardInstrument.Bass4)) // G2
        assertEquals(28, GuitarFretboardMapper.midiForStringAndFret(3, 0, FretboardInstrument.Bass4)) // E1
        assertEquals(33, GuitarFretboardMapper.midiForStringAndFret(3, 5, FretboardInstrument.Bass4)) // A1

        assertEquals(69, GuitarFretboardMapper.midiForStringAndFret(0, 0, FretboardInstrument.Ukulele4)) // A4
        assertEquals(67, GuitarFretboardMapper.midiForStringAndFret(3, 0, FretboardInstrument.Ukulele4)) // Reentrant High-G4

        val capo2Mapping = GuitarFretboardMapper.computeCapoMapping(
            soundingRootPitchClass = 9, // A
            capoFret = 2,
        )
        assertEquals("A", capo2Mapping.soundingKeyName)
        assertEquals(2, capo2Mapping.capoFret)
        assertEquals("G", capo2Mapping.chordShapeKeyName)
        assertTrue(capo2Mapping.summary.contains("Capo 2"))

        val clampedNeg = GuitarFretboardMapper.computeCapoMapping(soundingRootPitchClass = -1, capoFret = -4)
        assertEquals(0, clampedNeg.capoFret)
        assertEquals("B", clampedNeg.soundingKeyName)

        val capoScale = GuitarFretboardMapper.mapScale(
            rootPitchClass = 9,
            intervals = listOf(0, 2, 4, 5, 7, 9, 11),
            preferFlats = false,
            instrument = FretboardInstrument.Guitar6,
            capoFret = 2,
        )
        assertTrue(capoScale.isNotEmpty())
        assertTrue(capoScale.none { it.fret < 2 })

        val capoUkeChord = GuitarFretboardMapper.mapChord(
            rootPitchClass = 0,
            chordMidiNotes = listOf(60, 64, 67),
            preferFlats = false,
            instrument = FretboardInstrument.Ukulele4,
            capoFret = 3,
        )
        assertTrue(capoUkeChord.isNotEmpty())
        assertTrue(capoUkeChord.all { it.stringIndex in 0..3 && it.fret >= 3 })
    }
}
