package au.curatedtech.musictheorymaster.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class KeySignatureCatalogTest {

    @Test
    fun catalogHasAllFifteenStandardKeySignaturesWithValidEngravingOffsets() {
        assertEquals(15, KeySignatureCatalog.allSignatures.size)
        KeySignatureCatalog.allSignatures.forEach { spec ->
            val treble = KeySignatureCatalog.accidentalOffsetsFor(spec, StaffClefMode.Treble)
            val bass = KeySignatureCatalog.accidentalOffsetsFor(spec, StaffClefMode.Bass)
            val alto = KeySignatureCatalog.accidentalOffsetsFor(spec, StaffClefMode.Alto)
            val tenor = KeySignatureCatalog.accidentalOffsetsFor(spec, StaffClefMode.Tenor)
            assertEquals("${spec.id} treble count", spec.count, treble.size)
            assertEquals("${spec.id} bass count", spec.count, bass.size)
            assertEquals("${spec.id} alto count", spec.count, alto.size)
            assertEquals("${spec.id} tenor count", spec.count, tenor.size)
            treble.forEach { off -> assertTrue("Treble offset $off out of range", off in 1..9) }
            bass.forEach { off -> assertTrue("Bass offset $off out of range", off in -1..7) }
            alto.forEach { off -> assertTrue("Alto offset $off out of range", off in 0..8) }
            tenor.forEach { off -> assertTrue("Tenor offset $off out of range", off in 2..8) }
        }
    }

    @Test
    fun drillDecksSupportMajorRelativeMinorAndMixedModes() {
        val majorDeck = KeySignatureCatalog.buildDrillDeck(KeySigDrillMode.Major, questionCount = 10)
        assertEquals(10, majorDeck.size)
        assertTrue(majorDeck.all { !it.askRelativeMinor && it.correctChoice == it.spec.majorName })

        val minorDeck = KeySignatureCatalog.buildDrillDeck(KeySigDrillMode.RelativeMinor, questionCount = 10)
        assertEquals(10, minorDeck.size)
        assertTrue(minorDeck.all { it.askRelativeMinor && it.correctChoice == it.spec.minorName })

        val mixedDeck = KeySignatureCatalog.buildDrillDeck(KeySigDrillMode.Mixed, questionCount = 10)
        assertTrue(mixedDeck.any { it.askRelativeMinor } && mixedDeck.any { !it.askRelativeMinor })
        mixedDeck.forEach { q ->
            assertEquals(4, q.choices.size)
            assertTrue(q.correctChoice in q.choices)
        }
    }
}
