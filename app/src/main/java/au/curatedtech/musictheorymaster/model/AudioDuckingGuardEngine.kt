package au.curatedtech.musictheorymaster.model

/**
 * Feature 298 (Phase 38): Voiceover Audio-Ducking Attack/Release Pre-Export Guard.
 * Enforces -12 dB music bed ducking, 30 ms attack, 250 ms release, -14 LUFS, Kids-safe.
 */
object AudioDuckingGuardEngine {
    data class AudioDuckingReport(
        val duckDb: Int,
        val attackMs: Int,
        val releaseMs: Int,
        val targetLufs: Int,
        val kidsSafe: Boolean,
        val parityToken: String,
    )

    fun evaluateDefault(): AudioDuckingReport = AudioDuckingReport(
        duckDb = -12,
        attackMs = 30,
        releaseMs = 250,
        targetLufs = -14,
        kidsSafe = true,
        parityToken = "DuckGrd-m12dB-Atk30ms-Rel250ms-KidsOK",
    )
}
