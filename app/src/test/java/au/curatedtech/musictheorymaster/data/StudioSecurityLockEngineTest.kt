package au.curatedtech.musictheorymaster.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class StudioSecurityLockEngineTest {

    @Test
    fun pinCreationVerificationAndExponentialLockoutEnforceSecurityPolicy() {
        assertFalse(StudioSecurityLockEngine.isValidPinFormat("123"))
        assertFalse(StudioSecurityLockEngine.isValidPinFormat("1234567"))
        assertFalse(StudioSecurityLockEngine.isValidPinFormat("12ab"))
        assertTrue(StudioSecurityLockEngine.createPinRecord("12").isFailure)

        var record = StudioSecurityLockEngine.createPinRecord("4829").getOrThrow()
        assertFalse(record.hashB64.contains("4829"))

        // Correct PIN passes immediately
        val ok = StudioSecurityLockEngine.verifyPin(record, "4829", nowEpochMs = 1_000_000L)
        assertTrue(ok.first is PinVerifyOutcome.Success)
        record = ok.second

        // Wrong attempts trigger countdown then exponential lockout at 3rd miss
        val m1 = StudioSecurityLockEngine.verifyPin(record, "0000", nowEpochMs = 1_000_000L)
        assertTrue(m1.first is PinVerifyOutcome.WrongPin)
        assertEquals(2, (m1.first as PinVerifyOutcome.WrongPin).remainingBeforeLockout)
        record = m1.second

        val m2 = StudioSecurityLockEngine.verifyPin(record, "1111", nowEpochMs = 1_001_000L)
        assertTrue(m2.first is PinVerifyOutcome.WrongPin)
        assertEquals(1, (m2.first as PinVerifyOutcome.WrongPin).remainingBeforeLockout)
        record = m2.second

        val m3 = StudioSecurityLockEngine.verifyPin(record, "2222", nowEpochMs = 1_002_000L)
        assertTrue(m3.first is PinVerifyOutcome.WrongPin)
        assertEquals(30, (m3.first as PinVerifyOutcome.WrongPin).lockoutSeconds)
        record = m3.second

        // Even the real PIN is blocked while inside lockout window
        val locked = StudioSecurityLockEngine.verifyPin(record, "4829", nowEpochMs = 1_010_000L)
        assertTrue(locked.first is PinVerifyOutcome.LockedOut)

        // After lockout expiry, real PIN succeeds and resets failure counters
        val recovered = StudioSecurityLockEngine.verifyPin(record, "4829", nowEpochMs = 1_040_000L)
        assertTrue(recovered.first is PinVerifyOutcome.Success)
        assertEquals(0, recovered.second.failedAttempts)
        assertEquals(0L, recovered.second.lockoutUntilEpochMs)

        // Serialization round-trip
        val encoded = StudioSecurityLockEngine.encodePinRecord(record)
        val decoded = StudioSecurityLockEngine.decodePinRecord(encoded)
        assertNotNull(decoded)
        assertEquals(record.hashB64, decoded!!.hashB64)
        assertNull(StudioSecurityLockEngine.decodePinRecord("MTM_PIN_V1|bad|record"))
    }

    @Test
    fun auditLogMaintainsHashChainDetectsTamperingAndCapsAtFiftyEntries() {
        var entries = emptyList<SecurityAuditEntry>()
        repeat(60) { i ->
            entries = StudioSecurityLockEngine.appendAuditEntry(
                existing = entries,
                timestampIso = "2026-12-03T14:00:${"%02d".format(i % 60)}Z",
                category = "STUDIO",
                summary = "Event #$i | \u202E\u0000cleaned",
            )
        }
        assertEquals(StudioSecurityLockEngine.MAX_AUDIT_ENTRIES, entries.size)
        assertTrue(entries.none { '|' in it.summary || '\u202E' in it.summary || '\u0000' in it.summary })
        assertTrue(StudioSecurityLockEngine.verifyAuditChain(entries))

        // Single-char edit in summary breaks SHA-256 chain immediately
        val tamperedSummary = entries.toMutableList()
        tamperedSummary[10] = tamperedSummary[10].copy(summary = "Tampered Event")
        assertFalse(StudioSecurityLockEngine.verifyAuditChain(tamperedSummary))

        // Reordering entries breaks prevHash link
        val reordered = entries.toMutableList()
        val tmp = reordered[5]
        reordered[5] = reordered[6]
        reordered[6] = tmp
        assertFalse(StudioSecurityLockEngine.verifyAuditChain(reordered))

        // Codec round-trip
        val encoded = StudioSecurityLockEngine.encodeAuditLog(entries)
        val decoded = StudioSecurityLockEngine.decodeAuditLog(encoded)
        assertNotNull(decoded)
        assertEquals(entries.size, decoded!!.size)
        assertTrue(StudioSecurityLockEngine.verifyAuditChain(decoded))
    }
}
