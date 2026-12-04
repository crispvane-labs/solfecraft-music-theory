package au.curatedtech.musictheorymaster.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BackupRecoveryVaultEngineTest {

    @Test
    fun wordListHasExactly256UniqueLowercaseAsciiWords() {
        assertEquals(256, BackupRecoveryVaultEngine.WORD_LIST.size)
        assertEquals(256, BackupRecoveryVaultEngine.WORD_LIST.distinct().size)
        BackupRecoveryVaultEngine.WORD_LIST.forEach { w ->
            assertTrue("Word '$w' must be lowercase ASCII", w.matches(Regex("[a-z]+")))
        }
    }

    @Test
    fun generatedPhrasePassesChecksumAndRejectsTamperOrControlChars() {
        val phrase = BackupRecoveryVaultEngine.generateRecoveryPhrase()
        val ok = BackupRecoveryVaultEngine.verifyPhrase(phrase)
        assertTrue(ok.isValid)
        assertEquals(12, ok.wordCount)

        // Replace last word (checksum) with a different valid word
        val words = phrase.split(" ").toMutableList()
        val altWord = BackupRecoveryVaultEngine.WORD_LIST.first { it != words.last() }
        words[words.lastIndex] = altWord
        val tampered = BackupRecoveryVaultEngine.verifyPhrase(words.joinToString(" "))
        assertFalse(tampered.isValid)

        // Check BiDi stripping preserves genuine phrase tokens cleanly vs oversized input rejection
        val withBidi = "\u202E$phrase\u2066"
        assertTrue(BackupRecoveryVaultEngine.verifyPhrase(withBidi).isValid)

        val oversized = "accent ".repeat(100)
        assertFalse(BackupRecoveryVaultEngine.verifyPhrase(oversized).isValid)
    }

    @Test
    fun inMemoryEncryptedDryRunVerifiesSnapshotWithoutTamper() {
        val progress = UserProgress(
            xpTotal = 1420,
            streakDays = 9,
            completedLessonIds = setOf("unit_1_staff", "unit_3_major_scale"),
        )
        val selfTest = BackupRecoveryVaultEngine.runInMemorySelfTest(progress)
        assertTrue(selfTest is DryRunVerifyResult.Success)
        val report = (selfTest as DryRunVerifyResult.Success).report
        assertEquals(EncryptedBackupCodec.DEFAULT_KDF_ITERATIONS, report.kdfIterations)
        assertTrue(report.sha256IntegrityVerified)
        assertEquals(1420, report.recoveredXpTotal)
        assertEquals(2, report.recoveredLessonsCount)
        assertEquals(9, report.recoveredStreakDays)

        // Wrong passphrase must fail dry-run cleanly
        val json = ProgressBackupCodec.encode(progress)
        val enc = EncryptedBackupCodec.encryptJson(json, "correct-horse-battery").getOrThrow()
        val wrong = BackupRecoveryVaultEngine.verifyEncryptedBackupDryRun(enc, "wrong-passphrase")
        assertTrue(wrong is DryRunVerifyResult.Failure)
    }
}
