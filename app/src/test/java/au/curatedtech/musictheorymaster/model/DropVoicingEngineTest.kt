package au.curatedtech.musictheorymaster.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DropVoicingEngineTest {

    @Test
    fun closePositionRotatesCleanlyThroughAllFourInversions() {
        val root = DropVoicingEngine.buildVoicing(0, DropChordQuality.Maj7, DropInversion.Root, DropVoicingLayout.Close)
        val first = DropVoicingEngine.buildVoicing(0, DropChordQuality.Maj7, DropInversion.First, DropVoicingLayout.Close)
        val second = DropVoicingEngine.buildVoicing(0, DropChordQuality.Maj7, DropInversion.Second, DropVoicingLayout.Close)
        val third = DropVoicingEngine.buildVoicing(0, DropChordQuality.Maj7, DropInversion.Third, DropVoicingLayout.Close)

        assertEquals(listOf(60, 64, 67, 71), root.voicedMidis)
        assertEquals(listOf(64, 67, 71, 72), first.voicedMidis)
        assertEquals(listOf(67, 71, 72, 76), second.voicedMidis)
        assertEquals(listOf(71, 72, 76, 79), third.voicedMidis)
    }

    @Test
    fun drop2Drop3Drop24AndLockedHandsTransformPredictably() {
        val d2 = DropVoicingEngine.buildVoicing(0, DropChordQuality.Maj7, DropInversion.Root, DropVoicingLayout.Drop2)
        val d3 = DropVoicingEngine.buildVoicing(0, DropChordQuality.Maj7, DropInversion.Root, DropVoicingLayout.Drop3)
        val d24 = DropVoicingEngine.buildVoicing(0, DropChordQuality.Maj7, DropInversion.Root, DropVoicingLayout.Drop2And4)
        val lh = DropVoicingEngine.buildVoicing(0, DropChordQuality.Maj7, DropInversion.Root, DropVoicingLayout.LockedHands)

        // Close root Cmaj7 = 60, 64, 67, 71
        assertEquals(listOf(55, 60, 64, 71), d2.voicedMidis)
        assertEquals(listOf(52, 60, 67, 71), d3.voicedMidis)
        assertEquals(listOf(48, 55, 64, 71), d24.voicedMidis)
        assertEquals(listOf(59, 60, 64, 67, 71), lh.voicedMidis)
        assertEquals(5, lh.voicedMidis.size)
        assertTrue(d24.spanSemitones > d2.spanSemitones)

        val lowClose = DropVoicingEngine.buildVoicing(
            0,
            DropChordQuality.Maj7,
            DropInversion.Root,
            DropVoicingLayout.Close,
            octaveShiftSt = -12,
        )
        assertTrue(lowClose.hasLowIntervalWarning)
    }

    @Test
    fun lockedHandsSixthDiminishedScaleAlternatesTonicAndPassingDim7() {
        val majorScale = DropVoicingEngine.buildLockedHandsScale(rootPc = 0, isMinor = false)
        assertEquals(8, majorScale.size)
        assertFalse(majorScale[0].isPassingDim7)
        assertTrue(majorScale[1].isPassingDim7)
        assertFalse(majorScale[2].isPassingDim7)
        assertTrue(majorScale[3].isPassingDim7)
        assertTrue(majorScale.all { step -> step.voicedMidis.all { it in 36..96 } })
    }

    @Test
    fun boundsClampingAndSafeExportsWorkCleanly() {
        val clamped = DropVoicingEngine.buildVoicing(-123, DropChordQuality.Dom7, DropInversion.Second, DropVoicingLayout.Drop2)
        val scale = DropVoicingEngine.buildLockedHandsScale(-123, isMinor = true)
        assertTrue(clamped.rootPc in 0..11)
        assertTrue(clamped.voicedMidis.all { it in 21..108 })

        val midi = DropVoicingEngine.exportMidi(clamped, scale)
        assertEquals("MThd", String(midi.sliceArray(0..3), Charsets.US_ASCII))
        val xml = DropVoicingEngine.exportMusicXml(clamped, scale)
        assertTrue("<score-partwise" in xml)
        assertFalse("<!DOCTYPE" in xml)
        assertEquals(6, DropVoicingEngine.quizQuestions.size)
    }
}
