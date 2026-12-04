package au.curatedtech.musictheorymaster.midi

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ScoreCadenceDetectorTest {

    @Test
    fun detectsModulationAndAuthenticDeceptivePlagalCadencesCleanly() {
        val cToG = ScoreCadenceDetector.scanPreset(CadenceDemoPreset.ClassicalModulationCtoG) as ScoreCadenceResult.Success
        assertTrue(cToG.report.hasModulation)
        assertTrue(cToG.report.cadences.any { it.cadenceType == DetectedCadenceType.PAC })

        val amDc = ScoreCadenceDetector.scanPreset(CadenceDemoPreset.MinorDeceptiveToPac) as ScoreCadenceResult.Success
        assertTrue(amDc.report.cadences.any { it.cadenceType == DetectedCadenceType.DC })
        assertTrue(amDc.report.cadences.any { it.cadenceType == DetectedCadenceType.PAC })

        val fPlagal = ScoreCadenceDetector.scanPreset(CadenceDemoPreset.PlagalAndHalfCadence) as ScoreCadenceResult.Success
        assertTrue(fPlagal.report.cadences.any { it.cadenceType == DetectedCadenceType.HC })
        assertTrue(fPlagal.report.cadences.any { it.cadenceType == DetectedCadenceType.PC })
        assertTrue(fPlagal.report.textReport.contains("Zero-PII"))
    }

    @Test
    fun blocksXxeDoctypeEntitiesAndOversizePayloads() {
        val xxeXml = """<?xml version="1.0"?><!DOCTYPE score-partwise [<!ENTITY ext SYSTEM "file:///etc/passwd">]><score-partwise><measure><note><pitch><step>C</step><octave>4</octave></pitch><duration>4</duration><type>whole</type></note></measure></score-partwise>"""
        assertTrue(ScoreCadenceDetector.scanText(xxeXml) is ScoreCadenceResult.Failure)

        val giant = ByteArray(ScoreCadenceDetector.MAX_IMPORT_BYTES + 256) { 0x41 }
        assertTrue(ScoreCadenceDetector.scanBytes(giant) is ScoreCadenceResult.Failure)
        assertEquals(65_536, ScoreCadenceDetector.MAX_IMPORT_BYTES)
    }
}
