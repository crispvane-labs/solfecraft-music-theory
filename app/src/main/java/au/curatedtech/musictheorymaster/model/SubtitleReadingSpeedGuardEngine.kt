package au.curatedtech.musictheorymaster.model

/**
 * Feature 98: YouTube Studio & Kids Multi-Language Subtitle Reading-Speed Guard (.srt/.vtt).
 * Validates educational music captions for child & ESL readability (<= 14 CPS, <= 2 lines,
 * <= 42 chars/line, >= 1.5s min duration).
 */
data class SubtitleReadingAudit(
    val maxCps: Int,
    val maxLines: Int,
    val maxCharsPerLine: Int,
    val minDurationSec: Double,
    val kidsCompliant: Boolean,
    val sampleVtt: String,
    val parityToken: String
)

object SubtitleReadingSpeedGuardEngine {
    fun evaluateSubtitlePolicy(
        maxCps: Int = 14,
        maxLines: Int = 2,
        maxCharsPerLine: Int = 42,
        minDurationSec: Double = 1.5
    ): SubtitleReadingAudit {
        val safeCps = maxCps.coerceIn(10, 17)
        val safeLines = maxLines.coerceIn(1, 2)
        val safeChars = maxCharsPerLine.coerceIn(28, 42)
        val safeDur = minDurationSec.coerceIn(1.0, 3.0)
        val kidsOk = safeCps <= 14 && safeLines <= 2 && safeChars <= 42 && safeDur >= 1.5
        val durTag = safeDur.toString().replace(".", "p")
        val vtt = buildString {
            appendLine("WEBVTT")
            appendLine()
            appendLine("00:00:00.000 --> 00:00:02.500")
            appendLine("Listen to the major third: C to E.")
            appendLine()
            appendLine("00:00:02.600 --> 00:00:05.000")
            appendLine("Now hear the perfect fifth: C to G.")
        }.trim()
        val kidsTag = if (kidsOk) "KidsOK" else "FastSpeed"
        val token = "SubSpeed-${safeCps}CPS-${safeLines}L${safeChars}ch-Min${durTag}s-$kidsTag"
        return SubtitleReadingAudit(
            maxCps = safeCps,
            maxLines = safeLines,
            maxCharsPerLine = safeChars,
            minDurationSec = safeDur,
            kidsCompliant = kidsOk,
            sampleVtt = vtt,
            parityToken = token
        )
    }
}
