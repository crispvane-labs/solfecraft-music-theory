package au.curatedtech.musictheorymaster.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class GuitarCagedMatrixEngineTest {

    @Test
    fun cagedShapesAndDrop2InversionsProducePlayableGripsWithinFretBounds() {
        GuitarCagedMatrixEngine.rootChoices.forEach { (_, rootPc) ->
            CagedShapeKind.entries.forEach { shape ->
                CagedChordFamily.entries.forEach { fam ->
                    val solved = GuitarCagedMatrixEngine.solveCagedShape(rootPc, shape, fam)
                    assertEquals(6, solved.fretsLowToHigh.size)
                    assertTrue(solved.soundingMidis.isNotEmpty())
                    assertTrue(solved.soundingMidis.all { it in 40..84 })
                    assertTrue(solved.fretSpan <= 4)
                }
            }

            Drop2StringSet.entries.forEach { stringSet ->
                CagedChordFamily.entries.forEach { fam ->
                    val invRun = GuitarCagedMatrixEngine.buildAllDrop2InversionsRun(rootPc, stringSet, fam)
                    assertEquals(4, invRun.size)
                    invRun.forEach { voicing ->
                        assertEquals(4, voicing.soundingMidis.size)
                        assertTrue(voicing.soundingMidis == voicing.soundingMidis.sorted())
                        assertTrue(voicing.fretSpan <= 5)
                    }
                }
            }
        }

        val midi = GuitarCagedMatrixEngine.exportMidi(
            GuitarCagedMatrixEngine.buildAllDrop2InversionsRun(0, Drop2StringSet.Strings4321, CagedChordFamily.Maj7),
            "C Maj7 Drop-2 Run",
        )
        assertTrue(midi.size >= 14 && midi[0] == 'M'.code.toByte())
        assertFalse(GuitarCagedMatrixEngine.quizQuestions.size < 6)
    }
}
