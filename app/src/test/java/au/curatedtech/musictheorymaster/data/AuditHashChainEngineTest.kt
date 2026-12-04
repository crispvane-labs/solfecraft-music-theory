package au.curatedtech.musictheorymaster.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AuditHashChainEngineTest {

    @Test
    fun appendsAndVerifiesChainAndDetectsMidChainEditDeletionAndReorder() {
        val a1 = AuditHashChainEngine.appendEntry("", "START", "First practice log entry") as AuditChainAppendResult.Success
        val a2 = AuditHashChainEngine.appendEntry(a1.ledgerText, "DRILL", "Scored 100 on 7th inversions") as AuditChainAppendResult.Success
        val a3 = AuditHashChainEngine.appendEntry(a2.ledgerText, "EXPORT", "Exported clean score MusicXML") as AuditChainAppendResult.Success

        val verified = AuditHashChainEngine.verifyLedger(a3.ledgerText)
        assertTrue(verified is AuditChainVerifyResult.Valid && verified.entryCount == 3)

        val rows = a3.ledgerText.lines().toMutableList()
        // Mid-chain single char digest flip at row #2 (index 2)
        val flipped = rows[2].dropLast(1) + if (rows[2].last() == '0') '1' else '0'
        val badEdit = listOf(rows[0], rows[1], flipped, rows[3]).joinToString("\n")
        val editRes = AuditHashChainEngine.verifyLedger(badEdit) as AuditChainVerifyResult.Invalid
        assertEquals(2, editRes.failedEntryIndex1Based)

        // Entry deletion / splice (#2 dropped leaving #1 -> #3)
        val spliced = listOf(rows[0], rows[1], rows[3]).joinToString("\n")
        assertTrue(AuditHashChainEngine.verifyLedger(spliced) is AuditChainVerifyResult.Invalid)

        // Swapped rows (#2 and #3)
        val reordered = listOf(rows[0], rows[1], rows[3], rows[2]).joinToString("\n")
        assertTrue(AuditHashChainEngine.verifyLedger(reordered) is AuditChainVerifyResult.Invalid)
    }

    @Test
    fun blocksPiiOversizeAndSelfTestPassesCleanly() {
        assertTrue(AuditHashChainEngine.appendEntry("", "TEST", "mail person@example.com") is AuditChainAppendResult.Failure)
        assertTrue(AuditHashChainEngine.appendEntry("", "TEST", "visit https://example.org") is AuditChainAppendResult.Failure)
        assertTrue(AuditHashChainEngine.appendEntry("", "TEST", "phone 0412345678") is AuditChainAppendResult.Failure)
        assertTrue(AuditHashChainEngine.appendEntry("", "TEST", "/" + "Users/tester/secret") is AuditChainAppendResult.Failure)
        assertTrue(AuditHashChainEngine.verifyLedger("MTM_LOGCHAIN_V1\n" + "x".repeat(AuditHashChainEngine.MAX_LEDGER_BYTES + 10)) is AuditChainVerifyResult.Invalid)

        val self = AuditHashChainEngine.runInMemorySelfTest()
        assertTrue(self.passed)
        assertTrue(self.ledgerText.contains("MTM_LOGCHAIN_V1"))
    }
}
