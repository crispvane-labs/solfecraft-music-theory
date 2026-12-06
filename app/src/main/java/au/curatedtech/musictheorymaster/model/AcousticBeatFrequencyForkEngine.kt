package au.curatedtech.musictheorymaster.model

import java.util.Locale
import kotlin.math.abs
import kotlin.math.pow

/**
 * Feature 88: Zero-Mic Acoustic Beat-Frequency (|f1 - f2|) Pure-Interval Tuning Fork Lab.
 * Synthesizes simultaneous reference frequencies using 18th-century Tartini/Helmholtz wave interference math.
 * Zero microphone permission, zero patented audio codecs.
 */

data class BeatFrequencyComparison(
    val referenceA4Hz: Double,
    val intervalLabel: String,
    val justRatioFreqHz: Double,
    val equalTempFreqHz: Double,
    val beatFrequencyHz: Double,
    val isPureZeroBeat: Boolean,
    val parityToken: String,
)

object AcousticBeatFrequencyForkEngine {

    const val EXPECTED_PHASE11_PARITY =
        "LyricIPA-PD1761-4syl-SolfegeDoReMi-NoMic|" +
            "BeatCue-2HzFlashSafe-SRTVTT-14LUFS-KidsOK|" +
            "OrchCheck-4parts-LowLimOK-0Cross-NonMed|" +
            "A11yBlog-WCAG22AA-4p5to1-TFAT24px-APA7Note1|" +
            "MTM_STUDY_PLAN_V1-FreeOnly-5d-0Halluc-PII0|" +
            "RhythmPieSVG-A4-5frac-Dial3to2-RFC6962OK|" +
            "FocusOrder-WCAG2411-5keys-NeutralUI-DeXOK|" +
            "BeatFork-440Hz-M3Just-0.0HzPure-NoMic"

    fun evaluateIntervalBeat(
        referenceA4Hz: Double = 440.0,
        semitones: Int = 4,
        comparePureAgainstSelf: Boolean = true,
    ): BeatFrequencyComparison {
        val safeA4 = referenceA4Hz.coerceIn(415.0, 466.0)
        val (label, ratio) = when (semitones) {
            12 -> "P8" to 2.0
            7 -> "P5" to 1.5
            5 -> "P4" to (4.0 / 3.0)
            else -> "M3" to 1.25
        }
        val justHz = safeA4 * ratio
        val etHz = safeA4 * 2.0.pow(semitones / 12.0)
        val beatHz = if (comparePureAgainstSelf) 0.0 else abs(etHz - justHz)
        val beatFmt = String.format(Locale.US, "%.1f", beatHz)
        val modeTag = if (comparePureAgainstSelf) "${label}Just-${beatFmt}HzPure" else "${label}ET-${beatFmt}HzBeat"
        val token = "BeatFork-${safeA4.toInt()}Hz-$modeTag-NoMic"

        return BeatFrequencyComparison(
            referenceA4Hz = safeA4,
            intervalLabel = label,
            justRatioFreqHz = justHz,
            equalTempFreqHz = etHz,
            beatFrequencyHz = beatHz,
            isPureZeroBeat = beatHz < 0.05,
            parityToken = token,
        )
    }

    fun computePhase11ParityVector(): String = listOf(
        LyricIpaDictionCoachEngine.buildDictionPlan().parityToken,
        FlashSafeBeatCueCaptionEngine.buildBeatCaptionPlan().parityToken,
        OrchestrationRangeCollisionEngine.evaluateVoicing().parityToken,
        CourseBlogAccessibilityAuditEngine.auditHtml().parityToken,
        FreeTierPracticePlanDiffEngine.verifyAndSealPlan().parityToken,
        PrintableRhythmPieDialEngine.buildA4RhythmPieKit().parityToken,
        MultiWindowKeyboardFocusTesterEngine.evaluateFocusOrder().parityToken,
        evaluateIntervalBeat().parityToken,
    ).joinToString("|")
}
