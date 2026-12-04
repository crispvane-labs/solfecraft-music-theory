package au.curatedtech.musictheorymaster.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ScoreAttestationEngineTest {

    @Test
    fun signVerifyRoundTripRejectsContentTamperReceiptTamperWrongSecretAndOversize() {
        val payload = "MThd_CleanScoreSamplePayload_0123456789".toByteArray(Charsets.UTF_8)
        val secret = "Score-Attest-Key16!"

        val signed = ScoreAttestationEngine.issueAttestation(payload, secret)
        assertTrue(signed is AttestationSignResult.Success)
        val report = (signed as AttestationSignResult.Success).report
        assertEquals(ScoreAttestationEngine.FORMAT_VERSION, report.formatVersion)
        assertEquals(ScoreAttestationEngine.DEFAULT_KDF_ITERATIONS, report.kdfIterations)
        assertEquals(payload.size, report.payloadBytes)
        assertEquals(64, report.contentSha256Hex.length)
        assertTrue(report.receiptToken.startsWith("${ScoreAttestationEngine.FORMAT_VERSION}|"))

        val verified = ScoreAttestationEngine.verifyAttestation(payload, report.receiptToken, secret)
        assertTrue(verified is AttestationVerifyResult.Valid)
        val verifiedReport = (verified as AttestationVerifyResult.Valid).report
        assertEquals(report.contentSha256Hex, verifiedReport.contentSha256Hex)

        // 1-byte content mutation must fail SHA-256 verification.
        val tamperedPayload = payload.copyOf().also { it[0] = (it[0].toInt() xor 0x01).toByte() }
        val contentTampered = ScoreAttestationEngine.verifyAttestation(tamperedPayload, report.receiptToken, secret)
        assertTrue(contentTampered is AttestationVerifyResult.Invalid)

        // 1-character HMAC receipt mutation must fail constant-time tag verification.
        val lastChar = report.receiptToken.last()
        val flippedLast = if (lastChar == '0') '1' else '0'
        val tamperedReceipt = report.receiptToken.dropLast(1) + flippedLast
        val receiptTampered = ScoreAttestationEngine.verifyAttestation(payload, tamperedReceipt, secret)
        assertTrue(receiptTampered is AttestationVerifyResult.Invalid)

        // Wrong passphrase must fail verification.
        val wrongPass = ScoreAttestationEngine.verifyAttestation(payload, report.receiptToken, "Wrong-Secret-Key99!")
        assertTrue(wrongPass is AttestationVerifyResult.Invalid)

        // Short passphrase (< 8 chars) and > 64 KB payloads must be refused cleanly.
        assertTrue(ScoreAttestationEngine.issueAttestation(payload, "short") is AttestationSignResult.Failure)
        val oversizePayload = ByteArray(ScoreAttestationEngine.MAX_PAYLOAD_BYTES + 1) { 0x41 }
        assertTrue(ScoreAttestationEngine.issueAttestation(oversizePayload, secret) is AttestationSignResult.Failure)
        assertTrue(ScoreAttestationEngine.verifyAttestation(oversizePayload, report.receiptToken, secret) is AttestationVerifyResult.Invalid)

        // Low-iteration KDF downgrade in forged receipt must be rejected before key derivation.
        val forgedParts = report.receiptToken.split('|').toMutableList()
        forgedParts[1] = "1000"
        val downgraded = ScoreAttestationEngine.verifyAttestation(payload, forgedParts.joinToString("|"), secret)
        assertTrue(downgraded is AttestationVerifyResult.Invalid)

        // Built-in in-memory self-test must pass cleanly.
        assertTrue(ScoreAttestationEngine.runInMemorySelfTest() is AttestationVerifyResult.Valid)
    }
}
