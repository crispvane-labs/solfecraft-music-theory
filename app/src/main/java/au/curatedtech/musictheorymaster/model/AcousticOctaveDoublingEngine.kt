package au.curatedtech.musictheorymaster.model

import kotlin.math.pow
import kotlin.math.roundToInt

/**
 * Feature 176: Zero-Mic Acoustic Octave-Doubling Frequency Lab & Phase 22 Parity Aggregator.
 * Pure-math f * 2^n octave doubling/halving (C4 261.63 -> C5 523.25 Hz, A4 440 -> A3 220 Hz).
 */
object AcousticOctaveDoublingEngine {
    const val EXPECTED_PHASE22_PARITY: String =
        "BackbeatLab-4_4_B2B4-6_8_B1B4-NoMic|" +
            "VideoSpec-1080p-30fps-8Mbps-KidsOK|" +
            "InvLab-CMaj-Root53-First6-Sec64-Offline|" +
            "BlogCode-WCAG22AA-PreCode-ScrollX-APA7Note1-AdsOK|" +
            "MTM_WARMUP_V1-FreeOnly-3m10m2m-0PII|" +
            "ModeDeckSVG-A4-8cards-InkSave-RFC6962OK|" +
            "LiveReg-WCAG413-Polite-0FocusSteal-NeutralUI|" +
            "OctaveMath-C4_261p63-C5_523p25-A3_220-NoMic"

    fun shiftOctaves(baseHz: Double, octaves: Int): Double =
        baseHz * 2.0.pow(octaves.toDouble())

    fun canonicalSummaryToken(): String {
        val c4 = 261.625565
        val c5 = shiftOctaves(c4, 1)
        val a3 = shiftOctaves(440.0, -1).roundToInt()
        val c4Str = "%.2f".format(java.util.Locale.US, c4).replace('.', 'p')
        val c5Str = "%.2f".format(java.util.Locale.US, c5).replace('.', 'p')
        return "OctaveMath-C4_$c4Str-C5_$c5Str-A3_$a3-NoMic"
    }

    fun computePhase22ParityVector(): String = listOf(
        BackbeatSubdivisionEngine.canonicalSummaryToken(),
        VideoMasterSpecPrecheckEngine.canonicalSummaryToken(),
        TriadInversionFiguredBassEngine.canonicalSummaryToken(),
        BlogCodeBlockVerifierEngine.canonicalSummaryToken(),
        FreeTierWarmupRoutineEngine.canonicalSummaryToken(),
        PrintableScaleModeDeckEngine.canonicalSummaryToken(),
        StatusLiveRegionGuardEngine.canonicalSummaryToken(),
        canonicalSummaryToken()
    ).joinToString("|")
}
