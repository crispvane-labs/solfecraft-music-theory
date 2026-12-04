package au.curatedtech.musictheorymaster.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class BackupRotationEngineTest {

    @Test
    fun passphraseEntropyGradesWeakSequentialStrongAnd12WordVault() {
        val weak = BackupRotationEngine.estimatePassphraseStrength("1234")
        assertEquals(StrengthGrade.Weak, weak.grade)
        assertFalse(weak.isRecommendedForVault)

        val seqWarn = BackupRotationEngine.estimatePassphraseStrength("abcd1234abcd")
        assertTrue(seqWarn.warnings.any { it.contains("predictable") })

        val phrase = BackupRecoveryVaultEngine.generateRecoveryPhrase()
        val phraseReport = BackupRotationEngine.estimatePassphraseStrength(phrase)
        assertEquals(StrengthGrade.Vault, phraseReport.grade)
        assertTrue(phraseReport.estimatedEntropyBits >= 88.0)
        assertTrue(phraseReport.isRecommendedForVault)
    }

    @Test
    fun rotationReEncryptsUnderNewSecretAndRejectsOldOrInvalidSecrets() {
        val progress = UserProgress(
            xpTotal = 880,
            completedLessonIds = setOf("unit_1_staff", "unit_3_major_scale"),
        )
        val selfTest = BackupRotationEngine.runInMemoryRotationSelfTest(progress)
        assertTrue(selfTest is BackupRotationResult.Success)
        val rep = (selfTest as BackupRotationResult.Success).report
        assertNotEquals(rep.oldEnvelopeDigestHex, rep.newEnvelopeDigestHex)
        assertEquals(880, rep.recoveredXpTotal)
        assertEquals(2, rep.recoveredLessonsCount)

        val enc = EncryptedBackupCodec.encryptJson(
            ProgressBackupCodec.encode(progress),
            "Old-Vault-Key-2026!",
        ).getOrThrow()

        // Same secret rejected
        assertTrue(
            BackupRotationEngine.rotateEncryptedBackup(enc, "Old-Vault-Key-2026!", "Old-Vault-Key-2026!") is BackupRotationResult.Failure,
        )
        // Too-short new secret rejected
        assertTrue(
            BackupRotationEngine.rotateEncryptedBackup(enc, "Old-Vault-Key-2026!", "short") is BackupRotationResult.Failure,
        )
        // Wrong old secret rejected
        assertTrue(
            BackupRotationEngine.rotateEncryptedBackup(enc, "Wrong-Old-Secret", "New-Vault-Key-2027!") is BackupRotationResult.Failure,
        )
        // Valid rotation succeeds and new envelope rejects old secret
        val rotated = BackupRotationEngine.rotateEncryptedBackup(enc, "Old-Vault-Key-2026!", "New-Vault-Key-2027!")
        assertTrue(rotated is BackupRotationResult.Success)
        val newEnv = (rotated as BackupRotationResult.Success).report.rotatedEnvelopeJson
        assertTrue(EncryptedBackupCodec.decryptToJson(newEnv, "Old-Vault-Key-2026!") is EncryptedBackupDecodeResult.Failure)
        assertTrue(EncryptedBackupCodec.decryptToJson(newEnv, "New-Vault-Key-2027!") is EncryptedBackupDecodeResult.Success)
    }
}
