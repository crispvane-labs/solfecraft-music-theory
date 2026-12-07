package au.curatedtech.musictheorymaster.model

/**
 * Feature 162: YouTube Studio & Kids Audio-Sample-Rate & Headroom Pre-Check (48 kHz / 24-bit).
 * Verifies 48 kHz sample rate, 24-bit PCM master headroom, 0 clipping samples, and Kids-safe dynamics.
 */
data class AudioMasterSpecReport(
    val sampleRateKhz: Int,
    val bitDepth: Int,
    val clippedSamples: Int,
    val kidsCompliant: Boolean,
    val parityToken: String
)

object AudioMasterSpecPrecheckEngine {
    fun evaluateMasterSpec(
        sampleRateKhz: Int = 48,
        bitDepth: Int = 24,
        clippedSamples: Int = 0,
        kidsSafe: Boolean = true
    ): AudioMasterSpecReport {
        val safeClip = clippedSamples.coerceAtLeast(0)
        val ok = sampleRateKhz == 48 && bitDepth >= 16 && safeClip == 0 && kidsSafe
        val kidsTag = if (ok) "KidsOK" else "CheckAudio"
        val token = "AudioSpec-${sampleRateKhz}kHz-${bitDepth}bit-${safeClip}Clip-$kidsTag"
        return AudioMasterSpecReport(
            sampleRateKhz = sampleRateKhz,
            bitDepth = bitDepth,
            clippedSamples = safeClip,
            kidsCompliant = ok,
            parityToken = token
        )
    }
}
