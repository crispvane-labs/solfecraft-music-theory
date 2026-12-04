package au.curatedtech.musictheorymaster.model

/**
 * Phase 9 Feature 67 — Zero-PII Family Practice Calendar (.ics RFC 5545) Generator.
 * Pure Kotlin (zero android.* or network imports).
 * Builds ergonomic play/rest calendar events (default 20m practice + 5m rest)
 * with strictly 0 ATTENDEE/ORGANIZER PII fields and deterministic example.org UIDs.
 */
data class PracticeRoutineIcsResult(
    val icsContent: String,
    val playMinutes: Int,
    val restMinutes: Int,
    val attendeeCount: Int,
    val zeroPii: Boolean,
    val validRfc5545: Boolean,
    val issues: List<String>,
    val parityToken: String
)

object FamilyCalendarIcsRoutineEngine {
    const val DEFAULT_PLAY_MINUTES = 20
    const val DEFAULT_REST_MINUTES = 5
    private val EMAIL_REGEX = Regex("[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,12}")
    private val PHONE_REGEX = Regex("(?:\\+?\\d[\\d\\s\\-()]{7,18}\\d)")
    private val URL_REGEX = Regex("(?i)https?://\\S+")
    private val ALLOWED_UID_SUFFIX = "@example.org"

    fun buildRoutineIcs(
        routineTitle: String = "Solfecraft Family Practice",
        startDateIso: String = "20261206T090000Z",
        playMinutes: Int = DEFAULT_PLAY_MINUTES,
        restMinutes: Int = DEFAULT_REST_MINUTES,
        repeatCount: Int = 5
    ): PracticeRoutineIcsResult {
        val clampedPlay = playMinutes.coerceIn(5, 45)
        val clampedRest = restMinutes.coerceIn(5, 15)
        val clampedCount = repeatCount.coerceIn(1, 30)
        val cleanTitle = sanitizeField(routineTitle).ifEmpty { "Solfecraft Family Practice" }
        val cleanStart = if (Regex("^\\d{8}T\\d{6}Z$").matches(startDateIso)) {
            startDateIso
        } else {
            "20261206T090000Z"
        }

        val ics = listOf(
            "BEGIN:VCALENDAR",
            "VERSION:2.0",
            "PRODID:-//Solfecraft//Offline Practice Routine//EN",
            "CALSCALE:GREGORIAN",
            "METHOD:PUBLISH",
            "BEGIN:VEVENT",
            "UID:solfecraft-routine-01$ALLOWED_UID_SUFFIX",
            "DTSTAMP:$cleanStart",
            "DTSTART:$cleanStart",
            "DURATION:PT${clampedPlay}M",
            "RRULE:FREQ=DAILY;COUNT=$clampedCount",
            "SUMMARY:$cleanTitle (${clampedPlay}m Play / ${clampedRest}m Rest)",
            "DESCRIPTION:Offline family practice block (${clampedPlay} min play followed by ${clampedRest} min posture & ear rest). Zero accounts or attendees.",
            "END:VEVENT",
            "END:VCALENDAR"
        ).joinToString("\r\n") + "\r\n"

        return auditIcs(ics, clampedPlay, clampedRest)
    }

    fun auditIcs(
        icsContent: String,
        playMinutes: Int = DEFAULT_PLAY_MINUTES,
        restMinutes: Int = DEFAULT_REST_MINUTES
    ): PracticeRoutineIcsResult {
        val issues = mutableListOf<String>()
        val lines = icsContent.split("\r\n", "\n").map { it.trim() }.filter { it.isNotEmpty() }
        val hasHeader = lines.firstOrNull() == "BEGIN:VCALENDAR" && lines.lastOrNull() == "END:VCALENDAR"
        val hasVersion = lines.any { it == "VERSION:2.0" }
        val hasVEvent = lines.any { it == "BEGIN:VEVENT" } && lines.any { it == "END:VEVENT" }
        val attendeeCount = lines.count {
            it.startsWith("ATTENDEE", ignoreCase = true) ||
                it.startsWith("ORGANIZER", ignoreCase = true) ||
                it.contains("MAILTO:", ignoreCase = true)
        }
        if (!hasHeader || !hasVersion || !hasVEvent) {
            issues += "Invalid RFC 5545 VCALENDAR/VEVENT envelope."
        }
        if (attendeeCount > 0) {
            issues += "Detected $attendeeCount ATTENDEE/ORGANIZER PII header(s)."
        }
        val nonUidText = lines.filterNot { it.startsWith("UID:") }.joinToString("\n")
        val hasLeakedPii = EMAIL_REGEX.containsMatchIn(nonUidText) ||
            PHONE_REGEX.containsMatchIn(nonUidText) ||
            URL_REGEX.containsMatchIn(nonUidText)
        if (hasLeakedPii) {
            issues += "Detected personal contact or URL inside calendar fields."
        }

        val zeroPii = attendeeCount == 0 && !hasLeakedPii
        val validRfc5545 = hasHeader && hasVersion && hasVEvent
        val token = "ICS-RFC5545-${playMinutes}mPlay${restMinutes}mRest-${attendeeCount}AttendeePII"
        return PracticeRoutineIcsResult(
            icsContent = icsContent,
            playMinutes = playMinutes,
            restMinutes = restMinutes,
            attendeeCount = attendeeCount,
            zeroPii = zeroPii,
            validRfc5545 = validRfc5545,
            issues = issues,
            parityToken = token
        )
    }

    private fun sanitizeField(raw: String): String {
        val noPii = raw
            .replace(EMAIL_REGEX, "")
            .replace(URL_REGEX, "")
            .replace(PHONE_REGEX, "")
            .replace("\r", " ")
            .replace("\n", " ")
            .replace(";", " ")
            .replace(",", " ")
            .trim()
        return noPii.take(48)
    }

    fun parityToken(): String = buildRoutineIcs().parityToken
}
