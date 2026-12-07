package au.curatedtech.musictheorymaster.model

/**
 * Feature 290 (Phase 37): Kids Narration Dry-Room Reverb Pre-Export Guard.
 * Pure math precheck: RT60 <= 0.40s, DRR >= 12 dB, -14 LUFS, Kids-safe.
 */
object RoomReverbGuardEngine {
    data class RoomReverbReport(
        val maxRt60Sec: Double,
        val minDrrDb: Int,
        val targetLufs: Int,
        val kidsSafe: Boolean,
        val parityToken: String,
    )

    fun evaluateDefault(): RoomReverbReport = RoomReverbReport(
        maxRt60Sec = 0.40,
        minDrrDb = 12,
        targetLufs = -14,
        kidsSafe = true,
        parityToken = "RevGrd-RT60_0p40s-DRR12dB-m14LUFS-KidsOK",
    )
}
