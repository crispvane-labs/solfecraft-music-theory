package au.curatedtech.musictheorymaster.model

import kotlin.math.roundToInt

/**
 * Feature 168: Zero-Mic Acoustic Beat-Interval-to-BPM Math Lab (60000 / ms).
 * Converts inter-onset interval duration in milliseconds to exact BPM (500 ms -> 120 BPM,
 * 1000 ms -> 60 BPM) with pure math and zero microphone access.
 * Also defines the canonical Phase 21 6-runtime parity vector.
 */
data class BeatIntervalBpmCalculation(
    val intervalMs: Int,
    val bpm: Int,
    val parityToken: String
)

object AcousticBeatIntervalBpmEngine {
    const val EXPECTED_PHASE21_PARITY: String =
        "AsymMeter-5_8_3p2-7_8_2p2p3-NoMic|AudioSpec-48kHz-24bit-0Clip-KidsOK|Dia7Lab-CMaj-7chords-Maj7Min7Dom7HalfDim-Offline|BlogGloss-WCAG22AA-DL_DT_DD-APA7Note1-AdsOK|MTM_PACE_V1-FreeOnly-5to15m-Rest2m-0PII|IntDeckSVG-A4-8cards-InkSave-RFC6962OK|FocusClear-WCAG2411-16dpPad-0Obscured-NeutralUI|BpmMath-500ms_120BPM-1000ms_60BPM-NoMic"

    fun msToBpm(intervalMs: Int): Int {
        val safeMs = intervalMs.coerceIn(200, 2000)
        return (60000.0 / safeMs).roundToInt()
    }

    fun computeReferencePair(fastMs: Int = 500, slowMs: Int = 1000): BeatIntervalBpmCalculation {
        val fastBpm = msToBpm(fastMs)
        val slowBpm = msToBpm(slowMs)
        val token = "BpmMath-${fastMs}ms_${fastBpm}BPM-${slowMs}ms_${slowBpm}BPM-NoMic"
        return BeatIntervalBpmCalculation(
            intervalMs = fastMs,
            bpm = fastBpm,
            parityToken = token
        )
    }

    fun computePhase21ParityVector(): String {
        val f161 = AsymmetricMeterGroupingEngine.buildAsymmetricMeters().parityToken
        val f162 = AudioMasterSpecPrecheckEngine.evaluateMasterSpec(48, 24, 0, true).parityToken
        val f163 = DiatonicSeventhQualityLabEngine.buildCMajorSeventhsLab().parityToken
        val f164 = BlogGlossaryListVerifierEngine.buildAndAuditGlossary().parityToken
        val f165 = FreeTierAttentionPaceEngine.verifyLessonPace().parityToken
        val f166 = PrintableIntervalReferenceDeckEngine.buildIntervalDeckSheet().parityToken
        val f167 = FocusClearanceGuardEngine.evaluateFocusClearance(16, 0, true).parityToken
        val f168 = computeReferencePair(500, 1000).parityToken
        return listOf(f161, f162, f163, f164, f165, f166, f167, f168).joinToString("|")
    }
}
