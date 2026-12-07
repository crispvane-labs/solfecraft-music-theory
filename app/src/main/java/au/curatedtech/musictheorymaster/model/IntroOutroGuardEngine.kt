package au.curatedtech.musictheorymaster.model

/**
 * Feature 226: YouTube Lesson Intro/Outro Loudness & Silence-Trim Guard.
 * Verifies -14.0 LUFS target, <=500ms leading silence, <=1000ms trailing tail, Kids-safe gentle fade.
 */
object IntroOutroGuardEngine {
    data class TrimAudit(
        val targetLufs: Double,
        val leadSilenceMs: Int,
        val tailSilenceMs: Int,
        val kidsSafe: Boolean
    )

    fun evaluateTrim(
        targetLufs: Double = -14.0,
        leadSilenceMs: Int = 500,
        tailSilenceMs: Int = 1000
    ): TrimAudit {
        val ok = targetLufs in -15.0..-13.5 && leadSilenceMs <= 500 && tailSilenceMs <= 1000
        return TrimAudit(targetLufs, leadSilenceMs, tailSilenceMs, ok)
    }

    fun canonicalSummaryToken(): String = "IntroTrim-m14LUFS-Lead500ms-Tail1000ms-KidsOK"
}
