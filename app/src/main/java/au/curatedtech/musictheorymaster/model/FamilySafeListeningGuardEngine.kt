package au.curatedtech.musictheorymaster.model

/**
 * Pure-Kotlin WHO / ITU-T H.870 Child & Family Safe-Listening Dosimeter (75 dBA Child / 80 dBA Standard),
 * -6 dBFS Synthesis Gain Ceiling, and Neutral Arithmetic Parent Gate (zero birthdates/ages stored).
 */

data class SafeListeningDoseReport(
    val ceilingDba: Int,
    val weeklyAllowanceMinutes: Int,
    val usedMinutes: Int,
    val remainingPercent: Int,
    val gainCapDb: Int,
    val gainLinearScale: Double,
    val parentGateVerified: Boolean,
    val quietHoursActive: Boolean,
    val parityToken: String,
)

object FamilySafeListeningGuardEngine {

    const val CHILD_CEILING_DBA = 75
    const val STANDARD_CEILING_DBA = 80
    const val WEEKLY_ALLOWANCE_MINUTES = 2_400 // 40 hours/week per WHO ITU-T H.870

    fun verifyNeutralParentGate(factorA: Int, factorB: Int, answer: Int): Boolean {
        val safeA = factorA.coerceIn(2, 12)
        val safeB = factorB.coerceIn(2, 12)
        return safeA * safeB == answer
    }

    fun isQuietHoursActive(hour24: Int, startHour: Int = 20, endHour: Int = 7): Boolean {
        val h = ((hour24 % 24) + 24) % 24
        return if (startHour > endHour) {
            h >= startHour || h < endHour
        } else {
            h in startHour until endHour
        }
    }

    fun evaluateSafeListening(
        childSensitiveMode: Boolean = true,
        usedMinutes: Int = 90,
        familyGainLock: Boolean = true,
        mathA: Int = 7,
        mathB: Int = 8,
        mathAnswer: Int = 56,
        hour24: Int = 16,
    ): SafeListeningDoseReport {
        val ceiling = if (childSensitiveMode) CHILD_CEILING_DBA else STANDARD_CEILING_DBA
        val clampedUsed = usedMinutes.coerceIn(0, WEEKLY_ALLOWANCE_MINUTES)
        val remainingPct = (((WEEKLY_ALLOWANCE_MINUTES - clampedUsed) * 100) / WEEKLY_ALLOWANCE_MINUTES).coerceIn(0, 100)
        val gainCapDb = if (familyGainLock) -6 else 0
        val gainLinear = if (familyGainLock) 0.50 else 1.00
        val parentOk = verifyNeutralParentGate(mathA, mathB, mathAnswer)
        val quietActive = isQuietHoursActive(hour24)
        val gateTag = if (parentOk) "ParentGateOK" else "ParentLocked"
        val token = "SafeEar-${ceiling}dB-GainCap${gainCapDb}dB-$gateTag"

        return SafeListeningDoseReport(
            ceilingDba = ceiling,
            weeklyAllowanceMinutes = WEEKLY_ALLOWANCE_MINUTES,
            usedMinutes = clampedUsed,
            remainingPercent = remainingPct,
            gainCapDb = gainCapDb,
            gainLinearScale = gainLinear,
            parentGateVerified = parentOk,
            quietHoursActive = quietActive,
            parityToken = token,
        )
    }
}
