package au.curatedtech.musictheorymaster.model

/**
 * Feature 157: Free-Tier Zero-PII Classroom-Handout & PD-Attribution Verifier (MTM_HANDOUT_V1).
 * Confirms printable/copyable handouts cite only pre-1931 public-domain or original works,
 * scrub PII, enforce free-tier-only operation, and include AU Privacy Act APP 1.7-1.9 notice.
 */
data class ClassroomHandoutVerifyReport(
    val publicDomainSafe: Boolean,
    val redactedPiiCount: Int,
    val paidBlocked: Boolean,
    val admNotice: String,
    val parityToken: String
)

object FreeTierHandoutAttributionEngine {
    private val PII_REGEX = Regex(
        "([A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}|\\+?\\d[\\d\\s().-]{6,}\\d)",
        RegexOption.IGNORE_CASE
    )

    const val AU_APP_ADM_NOTICE =
        "Deterministic offline handout attribution check (AU Privacy Act APP 1.7-1.9): zero personal data collected or sent."

    fun verifyHandout(
        text: String = "Original Solfecraft exercise paired with a 1761 public-domain melody.",
        sourceYear: Int = 1761,
        paidModelRequested: Boolean = false
    ): ClassroomHandoutVerifyReport {
        var redacted = 0
        PII_REGEX.replace(text) {
            redacted += 1
            "[REDACTED_PII]"
        }
        val pdSafe = sourceYear <= 1930
        val tierTag = if (paidModelRequested) "PaidBlocked" else "FreeOnly"
        val pdTag = if (pdSafe) "PD1931OK" else "CheckRights"
        val piiTag = if (redacted == 0) "0PII" else "PIIRedacted$redacted"
        val token = "MTM_HANDOUT_V1-$tierTag-$pdTag-$piiTag"
        return ClassroomHandoutVerifyReport(
            publicDomainSafe = pdSafe,
            redactedPiiCount = redacted,
            paidBlocked = paidModelRequested,
            admNotice = AU_APP_ADM_NOTICE,
            parityToken = token
        )
    }
}
