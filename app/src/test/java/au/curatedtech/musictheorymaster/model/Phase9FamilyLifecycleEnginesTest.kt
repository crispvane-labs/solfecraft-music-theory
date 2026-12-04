package au.curatedtech.musictheorymaster.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class Phase9FamilyLifecycleEnginesTest {

    @Test
    fun youtubeShortsSafeZoneValidates9x16AndBlocksYouthUnsafeCtas() {
        val ok = YouTubeShortsSafeZoneStaveEngine.evaluateLayout()
        assertEquals(864, ok.safeWidthPx)
        assertEquals(1040, ok.safeHeightPx)
        assertEquals(180, ok.durationSec)
        assertTrue(ok.youthSafe)
        assertTrue(ok.previewSvg.contains("viewBox=\"0 0 1080 1920\""))
        assertEquals("YTShorts-1080x1920-Safe864x1040-180s-YouthOK", ok.parityToken)

        val blocked = YouTubeShortsSafeZoneStaveEngine.evaluateLayout(
            durationSec = 240,
            overlayTitle = "Link in bio artist@example.com"
        )
        assertEquals(180, blocked.durationSec)
        assertFalse(blocked.youthSafe)
        assertTrue(blocked.warnings.isNotEmpty())
        assertFalse(blocked.previewSvg.contains("artist@example.com"))
    }

    @Test
    fun bloggerAdSenseClsGuardEnforcesZeroClsAndSingleApa7Note() {
        val html = BloggerAdSenseClsGuardEngine.buildZeroClsFigureHtml()
        val report = BloggerAdSenseClsGuardEngine.auditHtml(html)
        assertEquals(0.0, report.predictedCls, 0.0001)
        assertTrue(report.tfatSafe)
        assertEquals(1, report.apa7NoteCount)
        assertEquals(0, report.duplicateRefCount)
        assertTrue(report.issues.isEmpty())
        assertEquals("CLSGuard-0.000-Buf24px-TFATSafe-APA7Note1", report.parityToken)

        val badHtml = """<div style="position:fixed"><img src="x"/><figcaption><em>Note.</em> A</figcaption><p>Reference: dup</p><script>alert(1)</script></div>"""
        val badReport = BloggerAdSenseClsGuardEngine.auditHtml(badHtml, adBufferPx = 8)
        assertFalse(badReport.tfatSafe)
        assertTrue(badReport.predictedCls > 0.0)
        assertEquals(1, badReport.duplicateRefCount)
        assertTrue(badReport.issues.size >= 4)
    }

    @Test
    fun familyCalendarIcsBuildsRfc5545RoutineWithZeroAttendeePii() {
        val routine = FamilyCalendarIcsRoutineEngine.buildRoutineIcs(
            routineTitle = "Family Scale Check contact@example.com"
        )
        assertTrue(routine.validRfc5545)
        assertTrue(routine.zeroPii)
        assertEquals(0, routine.attendeeCount)
        assertFalse(routine.icsContent.contains("contact@example.com"))
        assertTrue(routine.icsContent.contains("DURATION:PT20M"))
        assertEquals("ICS-RFC5545-20mPlay5mRest-0AttendeePII", routine.parityToken)

        val polluted = routine.icsContent.replace("END:VEVENT", "ATTENDEE:MAILTO:parent@example.com\r\nEND:VEVENT")
        val audited = FamilyCalendarIcsRoutineEngine.auditIcs(polluted)
        assertFalse(audited.zeroPii)
        assertEquals(1, audited.attendeeCount)
    }

    @Test
    fun groundedMusicSheetCitationDetectsHallucinationsAndRedactsPii() {
        val ok = GroundedMusicSheetCitationEngine.verifyCitation()
        assertTrue(ok.anchorMatched)
        assertEquals(0, ok.redactedPiiCount)
        assertEquals(4, ok.barCount)
        assertEquals("MTM_ABC_V1-4bars-K:C-AnchorOK-0PII", ok.parityToken)

        val bad = GroundedMusicSheetCitationEngine.verifyCitation(
            claimedBarNumber = 2,
            claimedFirstNote = "G",
            claimedKeySignature = "D",
            learnerNote = "Ask student@example.com"
        )
        assertFalse(bad.anchorMatched)
        assertEquals(1, bad.redactedPiiCount)
        assertFalse(bad.summary.contains("student@example.com"))
    }

    @Test
    fun switchAccessStepScanHandlesDebounceAndWrapAround() {
        var state = SwitchAccessStepScanEngine.createState()
        assertEquals("SwitchScan-2Key-1200ms-Debounce250ms-WCAG22", SwitchAccessStepScanEngine.parityToken(state))
        state = SwitchAccessStepScanEngine.handleEvent(state, SwitchScanEvent.NEXT_ITEM, 1000L)
        assertEquals(1, state.focusedIndex)
        // Within 250ms debounce window -> ignored
        state = SwitchAccessStepScanEngine.handleEvent(state, SwitchScanEvent.NEXT_ITEM, 1100L)
        assertEquals(1, state.focusedIndex)
        assertEquals(1, state.suppressedBounceCount)
        // After debounce -> select accepted
        state = SwitchAccessStepScanEngine.handleEvent(state, SwitchScanEvent.SELECT_ITEM, 1300L)
        assertEquals(1, state.selectedIndex)
    }

    @Test
    fun schoolBandTransposerSwapsConcertBbAcrossWindsAndBrass() {
        val sheet = SchoolBandTransposerEngine.buildEnsembleSheet(concertPitchClass = 10)
        assertEquals("Bb", sheet.concertKeyLabel)
        assertEquals("BandSwap-ConcertBb-ClarC-AltoG-HornF", sheet.parityToken)
        assertTrue(sheet.parts.all { it.inStudentRange })
    }

    @Test
    fun dalcrozeMovementPostureBuildsSeatedSafeRoutineWithStretchInterval() {
        val routine = DalcrozeMovementPostureEngine.buildRoutine()
        assertEquals(4, routine.cues.size)
        assertEquals(15, routine.stretchReminderMin)
        assertTrue(routine.stationarySafetyConfirmed)
        assertEquals("Dalcroze-SeatedSafe-4cues-Stretch15m-Inclusive", routine.parityToken)

        val paused = DalcrozeMovementPostureEngine.buildRoutine(stationaryConfirmed = false)
        assertTrue(paused.parityToken.endsWith("PausedUntilStationary"))
    }

    @Test
    fun printableFlashcardsSealA4SvgWithRfc6962AndVerifyPhase9ParityVector() {
        val sheet = PrintableFlashcardGridEngine.buildA4FlashcardSheet()
        assertEquals("A4", sheet.pageFormat)
        assertEquals(8, sheet.cards.size)
        assertEquals(64, sheet.merkleRootHex.length)
        assertTrue(sheet.svgContent.contains("""fill="#FFFFFF""""))
        assertEquals("PrintSVG-A4-8cards-InkSave-RFC6962OK", sheet.parityToken)

        val parity = PrintableFlashcardGridEngine.computePhase9ParityVector()
        println("KOTLIN_PHASE9_PARITY=$parity")
        assertEquals(PrintableFlashcardGridEngine.EXPECTED_PHASE9_PARITY, parity)
    }
}
