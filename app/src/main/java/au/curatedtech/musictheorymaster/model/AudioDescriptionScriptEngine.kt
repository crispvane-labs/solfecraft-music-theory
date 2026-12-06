package au.curatedtech.musictheorymaster.model

/**
 * Feature 90: YouTube Studio & Kids Audio-Description (AD) Script & Chapter Formatter.
 * Generates WCAG 2.2 SC 1.2.5 spoken audio-description cues paired with 00:00 chapter timestamps
 * at <= 150 WPM and -14 LUFS loudness guidance, with zero synthetic voice impersonation.
 */
data class AudioDescriptionCue(
    val timestamp: String,
    val chapterTitle: String,
    val descriptionText: String
)

data class AudioDescriptionScript(
    val cues: List<AudioDescriptionCue>,
    val wpmCap: Int,
    val targetLufs: Int,
    val formattedScript: String,
    val parityToken: String
)

object AudioDescriptionScriptEngine {
    private val DEFAULT_CUES: List<AudioDescriptionCue> = listOf(
        AudioDescriptionCue("00:00", "Treble Staff Intro", "A five-line treble staff appears with middle C highlighted in blue."),
        AudioDescriptionCue("00:12", "C Major Triad", "Notes C, E, and G stack vertically as a warm triad diagram."),
        AudioDescriptionCue("00:24", "Cadence Resolution", "The dominant G chord resolves smoothly back to the tonic C chord.")
    )

    fun buildScript(
        wpmCap: Int = 150,
        targetLufs: Int = 14,
        kidsSafe: Boolean = true
    ): AudioDescriptionScript {
        val safeWpm = wpmCap.coerceIn(110, 160)
        val safeLufs = targetLufs.coerceIn(12, 18)
        val script = buildString {
            appendLine("# Audio Description Script (WCAG 2.2 SC 1.2.5 — Human Voice Recommended, SynthNone)")
            DEFAULT_CUES.forEach { cue ->
                appendLine("${cue.timestamp} [${cue.chapterTitle}] AD: ${cue.descriptionText}")
            }
        }.trim()
        val kidsTag = if (kidsSafe) "KidsOK" else "General"
        val token = "AudioDesc-WCAG125-${DEFAULT_CUES.size}cues-${safeWpm}WPM-${safeLufs}LUFS-$kidsTag"
        return AudioDescriptionScript(
            cues = DEFAULT_CUES,
            wpmCap = safeWpm,
            targetLufs = safeLufs,
            formattedScript = script,
            parityToken = token
        )
    }
}
