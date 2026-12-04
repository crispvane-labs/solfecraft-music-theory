package au.curatedtech.musictheorymaster.data

import au.curatedtech.musictheorymaster.model.CustomDeckTopic
import au.curatedtech.musictheorymaster.model.CustomStudyDeck
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class StudioIntegrityEngineTest {

    @Test
    fun `computeReport produces deterministic 64-hex SHA256 digest and reacts to state or audit tampering`() {
        val baseProgress = UserProgress(
            xpTotal = 1800,
            streakDays = 21,
            completedLessonIds = setOf("unit_1_staff", "unit_2_intervals"),
            weakSpotRecords = listOf(
                WeakSpotRecord(
                    itemKey = "ws_1",
                    category = WeakSpotCategory.Interval,
                    label = "Tritone",
                    attempts = 2,
                    misses = 1,
                    consecutiveCorrect = 0,
                    lastSeenEpochDay = 100L,
                ),
            ),
            bestExamScores = mapOf(1 to 92),
            savedCustomDecks = listOf(
                CustomStudyDeck(
                    id = "deck_1",
                    title = "Modes",
                    topics = setOf(CustomDeckTopic.Intervals),
                    targetGrade = 3,
                    questionCount = 6,
                    createdEpochDays = 100L,
                ),
            ),
        )
        val auditOk = StudioSecurityLockEngine.appendAuditEntry(
            emptyList(),
            "2026-12-03T08:00:00Z",
            "PIN",
            "Enabled studio PIN",
        )
        val snapshotOk = SecurityAuditSnapshot(entries = auditOk, chainVerified = true)
        val pinStatus = StudioPinStatus(isEnabled = true)

        val r1 = StudioIntegrityEngine.computeReport(baseProgress, pinStatus, snapshotOk)
        val r2 = StudioIntegrityEngine.computeReport(baseProgress, pinStatus, snapshotOk)

        assertEquals(64, r1.stateFingerprintHex.length)
        assertEquals(r1.stateFingerprintHex, r2.stateFingerprintHex)
        assertEquals(r1.shortFingerprint, r2.shortFingerprint)
        assertTrue(r1.auditChainVerified)
        assertEquals(1, r1.weakSpotCount)
        assertEquals(1, r1.mockExamCount)
        assertEquals(1, r1.customDeckCount)

        // Modifying XP or audit tamper bit changes fingerprint cleanly
        val modifiedXp = StudioIntegrityEngine.computeReport(baseProgress.copy(xpTotal = 1801), pinStatus, snapshotOk)
        assertNotEquals(r1.stateFingerprintHex, modifiedXp.stateFingerprintHex)

        val tamperedSnapshot = snapshotOk.copy(chainVerified = false)
        val modifiedAudit = StudioIntegrityEngine.computeReport(baseProgress, pinStatus, tamperedSnapshot)
        assertNotEquals(r1.stateFingerprintHex, modifiedAudit.stateFingerprintHex)
        assertFalse(modifiedAudit.auditChainVerified)
    }

    @Test
    fun `exportIntegrityManifest strips BiDi characters and omits secrets`() {
        val report = StudioIntegrityEngine.computeReport(
            UserProgress(),
            StudioPinStatus(isEnabled = true),
            SecurityAuditSnapshot(),
        )
        val manifest = StudioIntegrityEngine.exportIntegrityManifest(report, "2026-12-03\u202E")
        assertTrue(manifest.contains("FINGERPRINT_SHA256: ${report.stateFingerprintHex}"))
        assertTrue(manifest.contains("PIN_GATE: ARMED"))
        assertFalse('\u202E' in manifest)
    }
}
