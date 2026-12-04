package au.curatedtech.musictheorymaster.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.sin

class Phase7CreatorMusicologyXrEnginesTest {

    @Test
    fun phase7CanonicalSixRuntimeParityVectorMatches() {
        val parity = SpatialXrClassroomRubricEngine.computePhase7ParityVector()
        println("KOTLIN_PHASE7_PARITY=$parity")
        assertEquals(SpatialXrClassroomRubricEngine.EXPECTED_PHASE7_PARITY, parity)
    }

    @Test
    fun creatorCueSheetAndProceduralStemVerifyBoundaries() {
        val good = CreatorCueSheetLufsEngine.evaluateCueSheetAndLoudness()
        assertTrue(good.isChapterValid)
        assertEquals(0, good.normalizationAttenuationTenthsDb)

        val missingZero = CreatorCueSheetLufsEngine.evaluateCueSheetAndLoudness(
            chapters = listOf(
                CreatorChapterEntry(5, "Late Start"),
                CreatorChapterEntry(20, "Second"),
                CreatorChapterEntry(40, "Third"),
            ),
            measuredLufsTenths = -110,
            truePeakTenthsDb = -4,
        )
        assertFalse(missingZero.isChapterValid)
        assertEquals(30, missingZero.normalizationAttenuationTenthsDb)
        assertEquals("PeakTrim", missingZero.peakStatus)

        val stem = ProceduralSafeBackingStemEngine.sealStem()
        assertEquals("af2d1948e58f2dfb6fa5fd0cb81e5cfea52c88926cfc951a127a8704366eb729", stem.provenanceHashHex)
        val wav = ProceduralSafeBackingStemEngine.synthesizeBoundedWavBytes(stem.spec, 500)
        assertTrue(wav.size > 44)
        assertEquals("RIFF", String(wav, 0, 4, Charsets.US_ASCII))
        assertEquals("WAVE", String(wav, 8, 4, Charsets.US_ASCII))
    }

    @Test
    fun bloggerHtmlAndStudyBriefEnforceSafetyAndPiiRedaction() {
        val report = BloggerLessonHtmlExporterEngine.buildSemanticLessonHtml()
        assertTrue(report.scriptFreeVerified)
        assertEquals(1, report.apa7NoteCount)
        assertEquals(0, report.duplicateReferenceCount)
        assertTrue(report.html.contains("clamp(16px"))
        assertTrue(report.html.contains("<em>Note.</em>"))

        val brief = SanitizedAiStudyPromptEngine.buildStudyBrief(
            learnerNote = "Check cadence for teacher@example.com at +61 412 345 678",
        )
        assertEquals(2, brief.piiRedactedCount)
        assertFalse(brief.markdownBrief.contains("teacher@example.com"))
        assertTrue(brief.markdownBrief.contains("[REDACTED_PII]"))
    }

    @Test
    fun gamelanFftTemperamentsAndXrRubricVerifyAccuracyAndPiiGate() {
        val pelog = OceaniaGamelanTuningEngine.buildTuningProfile(GamelanLaras.PELOG_SEVEN)
        assertEquals(7, pelog.frequenciesHz.size)
        assertTrue(pelog.scalaSclText.contains("120.0000"))
        assertTrue(pelog.icipNotice.contains("ICIP"))

        // Synthetic 440 Hz sine wave -> 1024-pt FFT peak within 1 bin (~47 Hz at 48 kHz)
        val sr = 48_000
        val sine440 = DoubleArray(1024) { i -> sin(2.0 * PI * 440.0 * i / sr) }
        val peakHz = HelmholtzOvertoneSpectrumEngine.detectPeakBinHz(sine440, sr)
        assertTrue("Expected peak near 440 Hz, got $peakHz", abs(peakHz - 440) <= 50)

        val werck = HistoricalTemperamentContinuoEngine.realizeContinuo(HistoricalTemperament.WERCKMEISTER_III)
        val pythag = HistoricalTemperamentContinuoEngine.realizeContinuo(HistoricalTemperament.PYTHAGOREAN)
        assertEquals(696, werck.fifthCgCentsRounded)
        assertEquals(702, pythag.fifthCgCentsRounded)
        assertEquals(listOf(52, 55, 59, 60), werck.realizedMidiNotes)

        assertTrue(SpatialXrClassroomRubricEngine.validateAnonCode("student@example.com").isFailure)
        assertTrue(SpatialXrClassroomRubricEngine.validateAnonCode("=CMD()").isFailure)
        val rubric = SpatialXrClassroomRubricEngine.buildSpatialRubric().getOrThrow()
        assertTrue(rubric.csvText.contains("STU-042,AC9AMU8E01,92,960,56"))
    }
}
