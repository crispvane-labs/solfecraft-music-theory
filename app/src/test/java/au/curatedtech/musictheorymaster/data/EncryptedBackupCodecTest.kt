package au.curatedtech.musictheorymaster.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class EncryptedBackupCodecTest {

    @Test
    fun aesGcmRoundTripRestoresProgressAndRejectsTamperingOrWrongPassphrase() {
        val original = UserProgress(
            learnerName = "Cadence Encrypted",
            xpTotal = 2450,
            streakDays = 21,
            bestExamScores = mapOf(1 to 92, 6 to 89),
        )
        val plainJson = ProgressBackupCodec.encode(original)
        val passphrase = "Bach-Fugue-48-Secure!"
        val envelope = EncryptedBackupCodec.encryptJson(plainJson, passphrase).getOrThrow()

        assertTrue(envelope.contains(EncryptedBackupCodec.MAGIC_FORMAT))
        assertTrue(envelope.contains(EncryptedBackupCodec.KDF_ALGORITHM))

        val decoded = EncryptedBackupCodec.decryptToJson(envelope, passphrase)
        assertTrue(decoded is EncryptedBackupDecodeResult.Success)
        val restored = ProgressBackupCodec.decodeAndValidate(
            (decoded as EncryptedBackupDecodeResult.Success).plaintextJson,
            requireValidChecksum = true,
        )
        assertTrue(restored is BackupImportResult.Success)
        assertEquals(2450, (restored as BackupImportResult.Success).progress.xpTotal)

        // Wrong passphrase must fail
        val wrongPass = EncryptedBackupCodec.decryptToJson(envelope, "wrong-passphrase-123")
        assertTrue(wrongPass is EncryptedBackupDecodeResult.Failure)

        // Tampered ciphertext character must fail GCM authentication tag
        val flipped = run {
            val idx = envelope.indexOf("\"ciphertext_b64\": \"") + 19
            val ch = envelope[idx]
            val repl = if (ch == 'A') 'B' else 'A'
            envelope.substring(0, idx) + repl + envelope.substring(idx + 1)
        }
        assertTrue(EncryptedBackupCodec.decryptToJson(flipped, passphrase) is EncryptedBackupDecodeResult.Failure)
    }

    @Test
    fun rejectsShortLongPassphrasesAndKdfDosIterations() {
        val sampleJson = ProgressBackupCodec.encode(UserProgress())
        assertTrue(EncryptedBackupCodec.encryptJson(sampleJson, "short").isFailure)
        assertTrue(EncryptedBackupCodec.encryptJson(sampleJson, "X".repeat(200)).isFailure)
        assertTrue(EncryptedBackupCodec.encryptJson(sampleJson, "ValidPass123!", iterations = 100).isFailure)

        val validEnv = EncryptedBackupCodec.encryptJson(sampleJson, "ValidPass123!").getOrThrow()
        val dosHigh = validEnv.replace("\"iterations\": 120000", "\"iterations\": 9999999")
        assertTrue(EncryptedBackupCodec.decryptToJson(dosHigh, "ValidPass123!") is EncryptedBackupDecodeResult.Failure)

        val dosLow = validEnv.replace("\"iterations\": 120000", "\"iterations\": 100")
        assertTrue(EncryptedBackupCodec.decryptToJson(dosLow, "ValidPass123!") is EncryptedBackupDecodeResult.Failure)
    }

    @Test
    fun privacyAuditVerifiesZeroNetworkPermissionsAndFlagsInternet() {
        val clean = OfflinePrivacyAuditEngine.buildAudit(
            progress = UserProgress(xpTotal = 500, practicedDatesIso = setOf("2026-12-03")),
            declaredPermissions = listOf("android.permission.POST_NOTIFICATIONS"),
        )
        assertTrue(clean.offlineVerified)
        assertEquals(0, clean.flaggedPermissions.size)
        assertTrue(clean.estimatedBackupBytes > 0)
        assertEquals(1, clean.practicedDaysCount)

        val dirty = OfflinePrivacyAuditEngine.buildAudit(
            progress = UserProgress(),
            declaredPermissions = listOf("android.permission.POST_NOTIFICATIONS", "android.permission.INTERNET"),
        )
        assertFalse(dirty.offlineVerified)
        assertEquals(listOf("android.permission.INTERNET"), dirty.flaggedPermissions)
    }
}
