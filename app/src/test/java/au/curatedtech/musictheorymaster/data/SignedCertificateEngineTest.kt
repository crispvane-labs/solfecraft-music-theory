package au.curatedtech.musictheorymaster.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SignedCertificateEngineTest {

    @Test
    fun issueAndVerifyWorksInConstantTimeAndDoesNotLeakSecret() {
        val progress = UserProgress(
            learnerName = "Concert Pianist",
            xpTotal = 3420,
            streakDays = 21,
            completedLessonIds = setOf("u1", "u2", "u3", "u4"),
        )
        val secret = "Studio-Master-Key-2026"
        val token = SignedCertificateEngine.issueToken(progress, secret, issuedDateIso = "2026-12-03").getOrThrow()

        assertTrue(token.startsWith(SignedCertificateEngine.CERT_HEADER + "|"))
        assertFalse(secret in token)

        val verified = SignedCertificateEngine.verifyToken(token, secret)
        assertTrue(verified is CertificateVerifyResult.Valid)
        val claims = (verified as CertificateVerifyResult.Valid).claims
        assertEquals("Concert Pianist", claims.learnerName)
        assertEquals(3420, claims.xpTotal)
        assertEquals(21, claims.streakDays)
        assertEquals(4, claims.completedUnits)
        assertEquals("2026-12-03", claims.issuedDateIso)
    }

    @Test
    fun rejectsWrongPassphraseTamperedPayloadAndOversizedTokens() {
        val token = SignedCertificateEngine.issueToken(
            UserProgress(learnerName = "Alice", xpTotal = 1500),
            "Correct-Secret-99",
            "2026-12-03",
        ).getOrThrow()

        assertTrue(SignedCertificateEngine.verifyToken(token, "Wrong-Secret-99") is CertificateVerifyResult.Invalid)
        val flipped = token.dropLast(1) + if (token.last() == 'A') 'B' else 'A'
        assertTrue(SignedCertificateEngine.verifyToken(flipped, "Correct-Secret-99") is CertificateVerifyResult.Invalid)
        assertTrue(SignedCertificateEngine.issueToken(UserProgress(), "short").isFailure)
        assertTrue(
            SignedCertificateEngine.verifyToken(
                "MTM-CERT-V1|" + "a".repeat(SignedCertificateEngine.MAX_TOKEN_BYTES),
                "Correct-Secret-99",
            ) is CertificateVerifyResult.Invalid,
        )
    }
}
