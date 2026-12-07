package au.curatedtech.musictheorymaster.model

/**
 * Feature 274 (Phase 35): Voiceover Sub-Bass Rumble High-Pass Pre-Export Guard.
 * Pure math precheck: 80 Hz HPF, -36 dBFS below 60 Hz, -14 LUFS, Kids-safe.
 */
object LowCutRumbleGuardEngine {
    data class RumbleGuardReport(
        val hpfCutoffHz: Int,
        val sub60MaxDbfs: Int,
        val targetLufs: Int,
        val kidsSafe: Boolean,
        val parityToken: String,
    )

    fun evaluateDefault(): RumbleGuardReport = RumbleGuardReport(
        hpfCutoffHz = 80,
        sub60MaxDbfs = -36,
        targetLufs = -14,
        kidsSafe = true,
        parityToken = "RumbGrd-HPF80Hz-m36dB-m14LUFS-KidsOK",
    )
}
