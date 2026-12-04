package au.curatedtech.musictheorymaster.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class Phase3ExamBrailleEnginesTest {

    @Test
    fun abrsmAndGlobalBoardsVerifyBandsDiatonicSpellingAndFrenchTerms() {
        assertEquals(AbrsmTier.Distinction, AbrsmExamBridgeEngine.evaluateScore(65).tier)
        assertEquals(AbrsmTier.Merit, AbrsmExamBridgeEngine.evaluateScore(60).tier)
        assertEquals(AbrsmTier.Pass, AbrsmExamBridgeEngine.evaluateScore(50).tier)
        assertEquals(AbrsmTier.BelowPass, AbrsmExamBridgeEngine.evaluateScore(49).tier)
        assertEquals("crotchet", AbrsmExamBridgeEngine.britishTermFor("quarter"))

        val m3 = AbrsmExamBridgeEngine.evaluateDiatonicInterval("A3", "C#4")
        val d4 = AbrsmExamBridgeEngine.evaluateDiatonicInterval("A3", "Db4")
        assertEquals("M3", m3.shortName)
        assertEquals(4, m3.semitones)
        assertEquals("d4", d4.shortName)
        assertEquals(4, d4.semitones)

        assertEquals("dièse", GlobalExamBoardsEngine.rcmFrenchTerm("sharp"))
        assertEquals("bémol", GlobalExamBoardsEngine.rcmFrenchTerm("flat"))
        assertEquals(3, GlobalExamBoard.entries.size)
        assertEquals(2, GlobalExamBoardsEngine.amebComparisons.size)
    }

    @Test
    fun apBluebookAndSatbAutoGraderRespectCapsAndToggles() {
        val ap = ApBluebookExamEngine.evaluateComposite(80, 90)
        assertEquals(5, ap.apScore)
        assertEquals("AP5-85", ap.badge)

        var budget = ApReplayBudget(playsUsed = 0)
        repeat(3) {
            val res = ApBluebookExamEngine.consumeReplay(budget)
            assertTrue(res.second)
            budget = res.first
        }
        assertTrue(budget.locked)
        assertFalse(ApBluebookExamEngine.consumeReplay(budget).second)

        val faultyReport = SatbCounterpointGraderEngine.gradeProgression(
            SatbCounterpointGraderEngine.faultyParallelChorale,
            SatbRuleConfig(),
        )
        assertEquals("P5+P8", faultyReport.summaryCode)
        assertFalse(faultyReport.isClean)

        val disabledReport = SatbCounterpointGraderEngine.gradeProgression(
            SatbCounterpointGraderEngine.faultyParallelChorale,
            SatbRuleConfig(checkParallelFifths = false, checkParallelOctaves = false),
        )
        assertEquals("CLEAN", disabledReport.summaryCode)
        assertTrue(disabledReport.isClean)

        val cleanReport = SatbCounterpointGraderEngine.gradeProgression(
            SatbCounterpointGraderEngine.cleanContrastingChorale,
        )
        assertEquals("CLEAN", cleanReport.summaryCode)
        assertEquals(listOf(72, 74), SatbCounterpointGraderEngine.extractSoloVoice(
            SatbCounterpointGraderEngine.faultyParallelChorale,
            SatbVoicePart.Soprano,
        ))
    }

    @Test
    fun classroomPackagerMsnBrailleAndContextEarMeetContractAndSafety() {
        val packJson = OfflineClassroomPackagerEngine.encodeAssignmentPackJson(
            OfflineClassroomPackagerEngine.starterPack,
        )
        assertTrue(packJson.contains("MTM_CLASSROOM_PACK_V1"))

        val csv = OfflineClassroomPackagerEngine.exportAnonymousGradebookCsv(
            OfflineClassroomPackagerEngine.starterEntries,
        )
        assertTrue(csv.startsWith("ANON_CODE,PACK_ID,SCORE_PCT,TIER,CHECKSUM_8\n"))
        assertTrue(csv.contains("STU-042,MTM-ABRSM5-A,87,Distinction,"))

        var rejectedEmail = false
        try {
            OfflineClassroomPackagerEngine.validateAnonCode("student@example.com")
        } catch (_: IllegalArgumentException) {
            rejectedEmail = true
        }
        assertTrue(rejectedEmail)

        var rejectedFormula = false
        try {
            OfflineClassroomPackagerEngine.validateAnonCode("=CMD()")
        } catch (_: IllegalArgumentException) {
            rejectedFormula = true
        }
        assertTrue(rejectedFormula)

        val msn = ModifiedStaveNotationEngine.computeReflowLayout(8, 360, 1.5)
        assertEquals("2bps-4sys", msn.summaryCode)

        val brf = MusicBrailleConverterEngine.midiNotesToBanaBrf(listOf(72, 74, 76, 77), BrailleDuration.Half)
        assertEquals(".nopq", brf)
        assertEquals(listOf(72, 74, 76, 77), MusicBrailleConverterEngine.banaBrfToMidiNotes(brf))

        val xml = MusicBrailleConverterEngine.banaBrfToMusicXml(brf)
        assertFalse(xml.contains("<!DOCTYPE"))
        assertEquals(".nopq", MusicBrailleConverterEngine.musicXmlToBanaBrf(xml))

        var blockedXxe = false
        try {
            MusicBrailleConverterEngine.musicXmlToBanaBrf("<!DOCTYPE score-partwise><score-partwise/>")
        } catch (_: IllegalArgumentException) {
            blockedXxe = true
        }
        assertTrue(blockedXxe)

        val perkins = MusicBrailleConverterEngine.decodePerkinsDots(setOf(1, 4, 5, 6))
        assertEquals('?', perkins.brfChar)
        assertEquals("C-qtr", perkins.label)

        val parity = ContextEnsembleEarEngine.computePhase3ParityVector()
        println("KOTLIN_PHASE3_PARITY=$parity")
        assertEquals(
            "Distinction|M3|d4|dièse|AP5-85|P5+P8|ANON_CODE|2bps-4sys|.nopq|72,74,76,77|C-qtr|72->71,65->64",
            parity,
        )
    }
}
