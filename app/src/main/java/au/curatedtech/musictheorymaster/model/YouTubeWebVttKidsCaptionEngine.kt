package au.curatedtech.musictheorymaster.model

/**
 * Pure-Kotlin YouTube Studio & "Made for Kids" W3C WebVTT Timed-Caption
 * and Synthetic-Media Disclosure Pre-Flight Engine.
 * Zero network I/O, zero PII, WCAG 2.2 AA caption timing (<= 42 chars/line, <= 2 lines/cue).
 */

data class WebVttCue(
    val startMs: Int,
    val endMs: Int,
    val text: String,
)

data class YouTubeKidsWebVttAudit(
    val cueCount: Int,
    val maxLineChars: Int,
    val isW3cTimingValid: Boolean,
    val isKidsCoppaSafe: Boolean,
    val requiresSyntheticDisclosure: Boolean,
    val vttText: String,
    val parityToken: String,
)

object YouTubeWebVttKidsCaptionEngine {

    const val MAX_LINE_CHARS = 42
    const val MAX_LINES_PER_CUE = 2

    private val unsafeKidsPattern = Regex(
        """([A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\.[A-Za-z]{2,}|@[A-Za-z0-9_]{2,}|https?://|www\.|\+?\d[\d\s().-]{6,}\d|\bbuy\s+now\b|\bclick\s+(the\s+)?link\b)""",
        RegexOption.IGNORE_CASE,
    )

    val DEFAULT_SOLFEGE_CUES = listOf(
        WebVttCue(0, 4_000, "Do - Mi - Sol: Major Triad Arpeggio"),
        WebVttCue(4_000, 8_000, "Fa - La - Do: Subdominant Lift"),
        WebVttCue(8_000, 12_000, "Sol - Ti - Re - Do: Authentic Home"),
    )

    fun formatMillisToVttTimestamp(ms: Int): String {
        val safe = ms.coerceAtLeast(0)
        val hours = safe / 3_600_000
        val minutes = (safe % 3_600_000) / 60_000
        val seconds = (safe % 60_000) / 1_000
        val millis = safe % 1_000
        return "${hours.toString().padStart(2, '0')}:${minutes.toString().padStart(2, '0')}:${seconds.toString().padStart(2, '0')}.${millis.toString().padStart(3, '0')}"
    }

    fun evaluateWebVttCaptions(
        cues: List<WebVttCue> = DEFAULT_SOLFEGE_CUES,
        hasRealisticVoiceOrLikenessClone: Boolean = false,
    ): YouTubeKidsWebVttAudit {
        var timingValid = cues.isNotEmpty()
        var kidsSafe = cues.isNotEmpty()
        var prevEnd = 0
        var longestLine = 0

        val sb = StringBuilder()
        sb.append("WEBVTT\n\n")

        cues.forEachIndexed { idx, cue ->
            val lines = cue.text.trim().split("\n").map { it.trim() }
            if (cue.startMs < 0 || cue.endMs <= cue.startMs || cue.startMs < prevEnd) {
                timingValid = false
            }
            prevEnd = maxOf(prevEnd, cue.endMs)
            if (lines.isEmpty() || lines.size > MAX_LINES_PER_CUE) {
                timingValid = false
            }
            for (line in lines) {
                if (line.isEmpty() || line.length > MAX_LINE_CHARS) {
                    timingValid = false
                }
                if (line.length > longestLine) {
                    longestLine = line.length
                }
                if (unsafeKidsPattern.containsMatchIn(line)) {
                    kidsSafe = false
                }
            }
            sb.append(idx + 1).append('\n')
            sb.append(formatMillisToVttTimestamp(cue.startMs))
                .append(" --> ")
                .append(formatMillisToVttTimestamp(cue.endMs))
                .append('\n')
            sb.append(lines.joinToString("\n")).append("\n\n")
        }

        val kidsTag = if (kidsSafe) "KidsSafe" else "Review"
        val wcagTag = if (timingValid) "WCAGAA" else "FixCue"
        val token = "VTT-${cues.size}cues-${MAX_LINE_CHARS}ch-$kidsTag-$wcagTag"

        return YouTubeKidsWebVttAudit(
            cueCount = cues.size,
            maxLineChars = longestLine,
            isW3cTimingValid = timingValid,
            isKidsCoppaSafe = kidsSafe,
            requiresSyntheticDisclosure = hasRealisticVoiceOrLikenessClone,
            vttText = sb.toString().trimEnd() + "\n",
            parityToken = token,
        )
    }
}
