package au.curatedtech.musictheorymaster.data

import au.curatedtech.musictheorymaster.model.CustomDeckTopic
import au.curatedtech.musictheorymaster.model.CustomStudyDeck
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BackupDiffPiiGateEngineTest {

    @Test
    fun diffArchiveAgainstLiveAndTwoArchivesTrackExactDeltasAndRejectBadSecrets() {
        val baseProgress = UserProgress(
            learnerName = "Musician",
            xpTotal = 1000,
            streakDays = 10,
            completedLessonIds = setOf("unit_1_staff"),
            bestExamScores = mapOf(1 to 85),
        )
        val liveProgress = baseProgress.copy(
            xpTotal = 1250,
            streakDays = 12,
            completedLessonIds = setOf("unit_1_staff", "unit_2_intervals"),
            bestExamScores = mapOf(1 to 92),
        )

        val passA = "Vault-Alpha-Secret!"
        val passB = "Vault-Beta-Secret!!"
        val encA = EncryptedBackupCodec.encryptJson(ProgressBackupCodec.encode(baseProgress), passA).getOrThrow()
        val encB = EncryptedBackupCodec.encryptJson(ProgressBackupCodec.encode(liveProgress), passB).getOrThrow()

        val liveDiff = BackupDiffPiiGateEngine.diffArchiveAgainstLive(encA, passA, liveProgress)
        assertTrue(liveDiff is BackupDiffResult.Success)
        val report = (liveDiff as BackupDiffResult.Success).report
        assertEquals(250, report.xpDelta)
        assertEquals(listOf("unit_2_intervals"), report.addedLessons)
        assertFalse(report.parityMatch)
        assertEquals(7, report.examDeltas[1])

        val twoDiff = BackupDiffPiiGateEngine.diffTwoArchives(encA, passA, encB, passB)
        assertTrue(twoDiff is BackupDiffResult.Success)
        assertEquals(250, (twoDiff as BackupDiffResult.Success).report.xpDelta)

        assertTrue(BackupDiffPiiGateEngine.diffArchiveAgainstLive(encA, "Wrong-Secret-15", liveProgress) is BackupDiffResult.Failure)

        val selfTest = BackupDiffPiiGateEngine.runInMemoryDiffSelfTest(liveProgress)
        assertTrue(selfTest is BackupDiffResult.Success)
        assertEquals(120, (selfTest as BackupDiffResult.Success).report.xpDelta)
    }

    @Test
    fun piiGateDetectsStrayContactInfoAndCleanResealStripsFindings() {
        val dirtyProgress = UserProgress(
            learnerName = "test@example.com",
            xpTotal = 500,
            savedCustomDecks = listOf(
                CustomStudyDeck(
                    id = "d1",
                    title = "Call 0412345678",
                    topics = setOf(CustomDeckTopic.Intervals),
                    targetGrade = 3,
                    questionCount = 5,
                ),
            ),
        )

        val findings = BackupDiffPiiGateEngine.scanForPii(dirtyProgress)
        assertEquals(2, findings.size)

        val resealPass = "Clean-Vault-Passphrase!"
        val resealed = BackupDiffPiiGateEngine.resealSanitizedArchive(dirtyProgress, resealPass)
        assertTrue(resealed is ResealResult.Success)
        val okReseal = resealed as ResealResult.Success
        assertEquals(2, okReseal.removedFindingCount)

        val decoded = EncryptedBackupCodec.decryptToJson(okReseal.envelopeJson, resealPass) as EncryptedBackupDecodeResult.Success
        val parsed = ProgressBackupCodec.decodeAndValidate(decoded.plaintextJson, requireValidChecksum = true) as BackupImportResult.Success
        assertTrue(BackupDiffPiiGateEngine.scanForPii(parsed.progress).isEmpty())
        assertEquals(LearnerProfileSanitizer.DEFAULT_LEARNER_NAME, parsed.progress.learnerName)
    }
}
