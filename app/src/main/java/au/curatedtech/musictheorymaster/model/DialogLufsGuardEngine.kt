package au.curatedtech.musictheorymaster.model

/**
 * Feature 218: YouTube Podcast & Lesson LUFS + True-Peak Dialog Guard.
 * Verifies -14.0 LUFS integrated, -1.0 dBTP ceiling, >=18 dB voice-over-backing clarity, Kids-safe.
 */
object DialogLufsGuardEngine {
    data class DialogAudit(
        val integratedLufs: Double,
        val truePeakDbtp: Double,
        val voiceClarityDb: Int,
        val kidsSafe: Boolean
    )

    fun evaluateMix(
        integratedLufs: Double = -14.0,
        truePeakDbtp: Double = -1.0,
        voiceClarityDb: Int = 18
    ): DialogAudit {
        val ok = integratedLufs in -15.0..-13.5 && truePeakDbtp <= -1.0 && voiceClarityDb >= 18
        return DialogAudit(integratedLufs, truePeakDbtp, voiceClarityDb, ok)
    }

    fun canonicalSummaryToken(): String = "DlgLufs-m14LUFS-m1dBTP-Clr18dB-KidsOK"
}
