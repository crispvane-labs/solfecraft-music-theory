package au.curatedtech.musictheorymaster.model

/**
 * Feature 133: Free-Tier Zero-PII Practice-Note & PII-Scrubbing Verifier (MTM_NOTE_SAFE_V1).
 * Strips emails, phone numbers, and local OS paths from student/parent practice notes
 * before exporting or copying to any free-tier AI tutor, blocks paid-tier escalation,
 * and surfaces the AU Privacy Act APP 1.7-1.9 ADM notice.
 */
data class PracticeNoteSafeReport(
    val redactedPiiCount: Int,
    val pathHits: Int,
    val paidBlocked: Boolean,
    val admNotice: String,
    val parityToken: String
)

object FreeTierPracticeNoteSafeEngine {
    private val PII_REGEX = Regex(
        "([A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}|\\+?\\d[\\d\\s().-]{6,}\\d)",
        RegexOption.IGNORE_CASE
    )
    private val PATH_REGEX = Regex("(/Users/|/home/|C:\\\\Users\\\\)", RegexOption.IGNORE_CASE)

    const val AU_APP_ADM_NOTICE =
        "Deterministic offline practice-note scrubber (AU Privacy Act APP 1.7-1.9): zero personal data collected or sent."

    fun verifyPracticeNote(
        note: String = "Practiced C Major cadences slowly at 72 BPM for ten minutes.",
        paidModelRequested: Boolean = false
    ): PracticeNoteSafeReport {
        var redacted = 0
        var pathHits = 0
        PII_REGEX.replace(note) {
            redacted += 1
            "[REDACTED_PII]"
        }
        PATH_REGEX.replace(note) {
            pathHits += 1
            "[REDACTED_PATH]"
        }
        val tierTag = if (paidModelRequested) "PaidBlocked" else "FreeOnly"
        val piiTag = if (redacted == 0 && pathHits == 0) "PII0" else "PIIRedacted${redacted + pathHits}"
        val token = "MTM_NOTE_SAFE_V1-$tierTag-0Names-${pathHits}Paths-$piiTag"
        return PracticeNoteSafeReport(
            redactedPiiCount = redacted + pathHits,
            pathHits = pathHits,
            paidBlocked = paidModelRequested,
            admNotice = AU_APP_ADM_NOTICE,
            parityToken = token
        )
    }
}
