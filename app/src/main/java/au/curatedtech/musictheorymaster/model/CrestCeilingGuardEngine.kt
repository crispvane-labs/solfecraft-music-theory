package au.curatedtech.musictheorymaster.model

/**
 * Feature 258: YouTube Lesson Dynamic-Crest & Limiter Ceiling Guard.
 * Verifies 12.0 dB crest factor (>=8 dB avoids fatigue), -1.0 dBTP ceiling, -14.0 LUFS, Kids-safe.
 */
object CrestCeilingGuardEngine {
    data class CrestAudit(
        val crestFactorDb: Int,
        val limiterCeilingDbtp: Double,
        val integratedLufs: Double,
        val kidsSafe: Boolean
    )

    fun evaluateCrest(
        crestFactorDb: Int = 12,
        limiterCeilingDbtp: Double = -1.0,
        integratedLufs: Double = -14.0
    ): CrestAudit {
        val ok = crestFactorDb >= 8 && limiterCeilingDbtp <= -1.0 && integratedLufs in -15.0..-13.5
        return CrestAudit(crestFactorDb, limiterCeilingDbtp, integratedLufs, ok)
    }

    fun canonicalSummaryToken(): String = "CrestGrd-12dB-m1dBTP-m14LUFS-KidsOK"
}
