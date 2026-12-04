package au.curatedtech.musictheorymaster.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class WestAfricanBellEngineTest {

    @Test
    fun standardBellHasSevenStrokesSummingToTwelvePulses() {
        val analysis = WestAfricanBellEngine.analyze(
            preset = BellTimelinePreset.StandardBell,
            rotationSteps = 0,
            crossLayer = CrossPulseLayer.FourDottedQuarters,
        )
        assertEquals(7, analysis.bellHits.count { it })
        assertEquals(4, analysis.crossHits.count { it })
        assertEquals("2–2–1–2–2–2–1", analysis.ioiFormula)
        assertTrue(analysis.coincidenceCount >= 2)
    }

    @Test
    fun rotationWrapsCleanlyAcrossNegativeAndOversizeInputs() {
        val rotNeg = WestAfricanBellEngine.analyze(BellTimelinePreset.Bembe, rotationSteps = -12)
        val rotZero = WestAfricanBellEngine.analyze(BellTimelinePreset.Bembe, rotationSteps = 0)
        assertEquals(rotZero.bellHits, rotNeg.bellHits)

        val rotShift = WestAfricanBellEngine.analyze(BellTimelinePreset.StandardBell, rotationSteps = 17)
        assertEquals(5, rotShift.rotation)
        assertEquals(7, rotShift.bellHits.count { it })
    }

    @Test
    fun expressiveDemoAndMidiExportRespectBounds() {
        val analysis = WestAfricanBellEngine.analyze(BellTimelinePreset.Shiko, 0, CrossPulseLayer.SixQuarters)
        val events = WestAfricanBellEngine.toExpressiveDemo(analysis, bpm = 999, repeatCycles = 5)
        assertTrue(events.size <= WestAfricanBellEngine.MAX_EVENTS)

        val midi = WestAfricanBellEngine.exportMidi(analysis, bpm = 112)
        assertEquals("MThd", String(midi.copyOfRange(0, 4), Charsets.US_ASCII))
    }

    @Test
    fun quizQuestionsAreValid() {
        assertEquals(6, WestAfricanBellEngine.quizQuestions.size)
        WestAfricanBellEngine.quizQuestions.forEach { q ->
            assertEquals(4, q.options.size)
            assertTrue(q.correctIndex in q.options.indices)
        }
    }
}
