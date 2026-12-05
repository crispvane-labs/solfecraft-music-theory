package au.curatedtech.musictheorymaster.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class Phase10StudioPedagogyEnginesTest {

    @Test
    fun youtubeStudioDubDuckValidatesSnrThumbnailAndBlocksClickbaitAndPii() {
        val ok = YouTubeStudioDubDuckEngine.evaluateDubAndThumbnail()
        assertEquals(-12, ok.duckingDb)
        assertEquals(-26.0, ok.duckedBedLufs, 0.001)
        assertEquals(14, ok.snrDb)
        assertTrue(ok.snrClear)
        assertTrue(ok.thumbSafe)
        assertTrue(ok.youthAndPolicySafe)
        assertEquals("YTStudio-DubDuck-12dB-SNR14dB-Thumb1280x720-SynthNone", ok.parityToken)

        val flagged = YouTubeStudioDubDuckEngine.evaluateDubAndThumbnail(
            duckingDb = -6,
            thumbBytes = 3_000_000,
            overlayTitle = "Shocking link in bio kid@example.com",
            hasRealisticSynthVoiceOrScene = true,
        )
        assertFalse(flagged.thumbSafe)
        assertFalse(flagged.youthAndPolicySafe)
        assertFalse(flagged.cleanTitle.contains("kid@example.com"))
        assertTrue(flagged.parityToken.endsWith("-SynthDiscloseReq"))
    }

    @Test
    fun googleAdsDestinationBloggerSvgEnforcesClampSansSingleApa7NoteAndAdsSafety() {
        val html = GoogleAdsDestinationBloggerSvgEngine.buildCompliantPostSnippet()
        val ok = GoogleAdsDestinationBloggerSvgEngine.auditDestinationAndHtml(html)
        assertTrue(ok.adsDestinationSafe)
        assertTrue(ok.hasClampSans)
        assertEquals(1, ok.apa7NoteCount)
        assertEquals(0, ok.duplicateRefCount)
        assertTrue(ok.issues.isEmpty())
        assertEquals("AdsDestOK-BlogSVG-600x160-ClampSans-APA7Note1-Ref0", ok.parityToken)

        val badHtml = """<div style="position:fixed"><p><b>Guaranteed mastery</b> via old.blogspot.com</p><figcaption><em>Note.</em> X</figcaption><p>Reference: dup</p><script>x()</script></div>"""
        val bad = GoogleAdsDestinationBloggerSvgEngine.auditDestinationAndHtml(badHtml, adBufferPx = 12)
        assertFalse(bad.adsDestinationSafe)
        assertEquals(1, bad.duplicateRefCount)
        assertTrue(bad.issues.size >= 5)
        assertTrue(bad.parityToken.startsWith("AdsDestBlock-"))
    }

    @Test
    fun freeTierGeminiRubricPacketEnforcesFreeOnlyRedactsPiiAndSealsMerkleRoot() {
        val ok = FreeTierGeminiRubricPacketEngine.buildRubricPacket()
        assertEquals("MTM_GEMINI_RUBRIC_V1", ok.formatVersion)
        assertEquals("free_or_offline_only", ok.tierPolicy)
        assertFalse(ok.confirmPaid)
        assertEquals(4, ok.items.size)
        assertEquals(0, ok.redactedPiiCount)
        assertEquals(64, ok.merkleRootHex.length)
        assertEquals("MTM_GEMINI_RUBRIC_V1-FreeOnly-4q-PII0-ADMTransparent", ok.parityToken)

        val leakedPath = "/" + "Users" + "/sample/notes.txt"
        val sanitized = FreeTierGeminiRubricPacketEngine.buildRubricPacket(
            studyTopicNote = "Check student@example.com at $leakedPath",
            confirmPaid = true,
        )
        assertEquals(2, sanitized.redactedPiiCount)
        assertFalse(sanitized.sanitizedTopicNote.contains("student@example.com"))
        assertTrue(sanitized.parityToken.contains("-PaidBlocked-"))
    }

    @Test
    fun wcagDragFreeSingleTapBuilderSupportsSlotTapNudgeAndBoundedUndo() {
        var st = WcagDragFreeSingleTapBuilderEngine.createState()
        assertTrue(st.wcag257Compliant)
        assertEquals("WCAG257-NoDrag1Tap-48dpGap8dp-4slots-Undo8", st.parityToken)

        st = WcagDragFreeSingleTapBuilderEngine.selectSlot(st, 1)
        st = WcagDragFreeSingleTapBuilderEngine.nudgeActiveSlot(st, 2)
        assertEquals(66, st.slots[1])
        assertEquals(1, st.undoStack.size)

        st = WcagDragFreeSingleTapBuilderEngine.undo(st)
        assertEquals(64, st.slots[1])
        assertTrue(st.undoStack.isEmpty())
    }

    @Test
    fun guidonianHexachordEvaluatesThreeHexachordsAndDetectsParallelFifths() {
        val ok = GuidonianHexachordModalEngine.evaluateFamilyDuet()
        assertEquals(3, ok.hexachords.size)
        assertTrue(ok.allConsonant)
        assertTrue(ok.hasContraryOrObliqueMotion)
        assertEquals(0, ok.parallelFifthOctaveCount)
        assertEquals("GuidoHex3-GammaUt-Duet4bars-ContraryOK-0Par58", ok.parityToken)

        val parallelBad = GuidonianHexachordModalEngine.evaluateFamilyDuet(
            cantusMidi = listOf(60, 62, 64, 65),
            comesMidi = listOf(67, 69, 71, 72),
        )
        assertEquals(3, parallelBad.parallelFifthOctaveCount)
        assertFalse(parallelBad.hasContraryOrObliqueMotion)
    }

    @Test
    fun classroomSabineReverbComputesRt60ForTreatedAndUntreatedRooms() {
        val treated = ClassroomSabineReverbPlannerEngine.evaluateRoom()
        assertEquals(36.0, treated.volumeM3, 0.001)
        assertEquals("0.48", treated.rt60Formatted)
        assertTrue(treated.meetsClassroomClarityTarget)
        assertEquals("SabineRT60-36m3-0.48s-ClearSpeech-SafeVol70dB", treated.parityToken)

        val bareTile = ClassroomSabineReverbPlannerEngine.evaluateRoom(
            totalSabinsM2 = ClassroomSabineReverbPlannerEngine.UNTREATED_TILE_SABINS,
        )
        assertFalse(bareTile.meetsClassroomClarityTarget)
        assertEquals("EchoRisk", bareTile.clarityTag)
    }

    @Test
    fun healthyWindStringPacerEnforcesRatioCapAndNonMedicalFraming() {
        val plan = HealthyWindStringPacerEngine.buildPacerPlan()
        assertEquals("1to1", plan.ratioTag)
        assertEquals(10, plan.continuousEmbouchureCapMin)
        assertTrue(plan.nonMedicalDisclaimer.contains("not medical advice"))
        assertEquals("WindStringSafe-Ratio1to1-Cap10m-BowWB_LH_UH-NonMed", plan.parityToken)

        val custom = HealthyWindStringPacerEngine.buildPacerPlan(
            presetId = "BowedStringSuzuki",
            playBars = 6,
            restBars = 3,
            embouchureCapMin = 99,
        )
        assertEquals("2to1", custom.ratioTag)
        assertEquals(20, custom.continuousEmbouchureCapMin)
    }

    @Test
    fun printableCircleOfFifthsCraftSealsA4SvgAndVerifiesPhase10ParityVector() {
        val sheet = PrintableCircleOfFifthsCraftEngine.buildA4CraftWheel()
        assertEquals("A4", sheet.pageFormat)
        assertEquals(12, sheet.keyCount)
        assertEquals(7, sheet.diatonicWindowDegrees.size)
        assertEquals(64, sheet.merkleRootHex.length)
        assertTrue(sheet.svgContent.contains("""viewBox="0 0 595 842""""))
        assertTrue(sheet.svgContent.contains("""fill="#FFFFFF""""))
        assertEquals("CraftWheelSVG-A4-12Keys-Window7-InkSave-RFC6962OK", sheet.parityToken)

        val parity = PrintableCircleOfFifthsCraftEngine.computePhase10ParityVector()
        println("KOTLIN_PHASE10_PARITY=$parity")
        assertEquals(PrintableCircleOfFifthsCraftEngine.EXPECTED_PHASE10_PARITY, parity)
    }
}
