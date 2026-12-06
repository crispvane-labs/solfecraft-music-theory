package au.curatedtech.musictheorymaster.model

import kotlin.math.log10
import kotlin.math.roundToInt

/**
 * Feature 120: Zero-Mic Acoustic Decibel-Ratio & Inverse-Square Distance Lab.
 * Pure-math STEM acoustics lab demonstrating -6 dB drop per doubling of distance
 * (80 dB at 1 m -> 74 dB at 2 m -> 68 dB at 4 m, safely under WHO 75 dBA) with zero mic permission.
 */
data class DecibelDistanceCalculation(
    val refSplDbAt1m: Int,
    val splAt2mDb: Int,
    val splAt4mDb: Int,
    val whoSafeLimitDb: Int,
    val parityToken: String
)

object AcousticDecibelDistanceEngine {
    const val EXPECTED_PHASE15_PARITY: String =
        "CompMeter-6_8vs3_4-2dotted-3plus3-NoMic|" +
            "EndScreen-1920x1080-20sSafe-0Clickbait-KidsOK|" +
            "SecDom-CMaj-3targets-V7ofV_vi_ii-Offline|" +
            "BlogCrumb-WCAG248-3levels-CanonicalOK-APA7Note1-AdsOK|" +
            "MTM_GENTLE_GOAL_V1-FreeOnly-0DarkPat-10mGoal-PII0|" +
            "OstinatoSVG-A4-6cards-InkSave-RFC6962OK|" +
            "TapCancel-WCAG252-UpEvent-UndoOK-NeutralUI|" +
            "DecibelMath-1m80dB-2m74dB-4m68dB-Safe75dB-NoMic"

    fun computeInverseSquareDrop(
        refSplDbAt1m: Int = 80,
        whoSafeLimitDb: Int = 75
    ): DecibelDistanceCalculation {
        val safeRef = refSplDbAt1m.coerceIn(50, 100)
        val at2m = (safeRef - 20.0 * log10(2.0)).roundToInt()
        val at4m = (safeRef - 20.0 * log10(4.0)).roundToInt()
        val token = "DecibelMath-1m${safeRef}dB-2m${at2m}dB-4m${at4m}dB-Safe${whoSafeLimitDb}dB-NoMic"
        return DecibelDistanceCalculation(
            refSplDbAt1m = safeRef,
            splAt2mDb = at2m,
            splAt4mDb = at4m,
            whoSafeLimitDb = whoSafeLimitDb,
            parityToken = token
        )
    }

    fun computePhase15ParityVector(): String = listOf(
        CompoundMeterGroupingEngine.buildSixEightVsThreeFour().parityToken,
        EndScreenSafeZoneGuardEngine.evaluateOutro(1920, 1080, 20, 0, true).parityToken,
        SecondaryDominantBuilderEngine.buildCMajorTargets().parityToken,
        BlogBreadcrumbCanonicalVerifierEngine.auditBreadcrumb().parityToken,
        FreeTierGentleGoalVerifierEngine.verifyGoalPolicy().parityToken,
        PrintableOstinatoCardsEngine.buildOstinatoSheet().parityToken,
        PointerCancellationUndoGuardEngine.evaluateInteractionPolicy(true, true, true).parityToken,
        computeInverseSquareDrop(80, 75).parityToken
    ).joinToString("|")
}
