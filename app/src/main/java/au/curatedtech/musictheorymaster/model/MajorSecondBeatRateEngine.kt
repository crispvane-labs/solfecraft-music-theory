package au.curatedtech.musictheorymaster.model

import kotlin.math.abs
import kotlin.math.ln
import kotlin.math.pow
import kotlin.math.roundToInt

/**
 * Feature 288 (Phase 36): Just-vs-12TET Major-Second Beat-Rate Lab & 6-Runtime Phase 36 Parity Aggregator.
 * Pure math: C4 (261.63 Hz) to D4 (293.66 Hz ET vs 294.33 Hz Just 9:8 -> 5.31 Hz beat, -4c).
 */
object MajorSecondBeatRateEngine {
    const val EXPECTED_PHASE36_PARITY =
        "AllaBrv-2_2x4-3_2x6-NoMic|" +
            "PopGrd-120Hz-m24dB-m14LUFS-KidsOK|" +
            "RootlessA-Cmaj9_E4G4B4D5-10st-Offline|" +
            "BlogVar-WCAG131-VarTag-APA7Note1-AdsOK|" +
            "MTM_CADTYPE_V1-FreeOnly-AuthPlagHalfDec-0PII|" +
            "TempoRefSVG-A4-8cards-InkSave-RFC6962OK|" +
            "TgtSpc-WCAG258-48dpMin-8dpGap-NeutralUI|" +
            "Maj2Beat-D4_293p66-Just294p33-5p31Hz-m4c-NoMic"

    data class MajorSecondBeatReport(
        val d4EtHz: Double,
        val d4JustHz: Double,
        val beatHz: Double,
        val centsDeviation: Int,
        val parityToken: String,
    )

    private fun midiToHz(midi: Int): Double = 440.0 * 2.0.pow((midi - 69) / 12.0)

    private fun fmt2(v: Double): String {
        val h = (v * 100.0).roundToInt()
        return "${h / 100}p${(h % 100).toString().padStart(2, '0')}"
    }

    fun evaluateDefault(): MajorSecondBeatReport {
        val fC4 = midiToHz(60)
        val fD4Et = midiToHz(62)
        val fD4Just = fC4 * (9.0 / 8.0)
        val beat = abs(8.0 * fD4Et - 9.0 * fC4)
        val cents = (1200.0 * (ln(fD4Et / fD4Just) / ln(2.0))).roundToInt()
        val cTok = if (cents < 0) "m${-cents}c" else "p${cents}c"
        val tok = "Maj2Beat-D4_${fmt2(fD4Et)}-Just${fmt2(fD4Just)}-${fmt2(beat)}Hz-$cTok-NoMic"
        return MajorSecondBeatReport(
            d4EtHz = fD4Et,
            d4JustHz = fD4Just,
            beatHz = beat,
            centsDeviation = cents,
            parityToken = tok,
        )
    }

    fun computePhase36ParityVector(): String = listOf(
        AllaBrevePulseEngine.evaluateDefault().parityToken,
        PlosivePopGuardEngine.evaluateDefault().parityToken,
        RootlessBillVoicingEngine.evaluateDefault().parityToken,
        BlogVarVerifierEngine.evaluateDefault().parityToken,
        FreeTierCadenceTypeDrillEngine.evaluateDefault().parityToken,
        PrintableTempoDeckEngine.evaluateDefault().parityToken,
        TargetSpaceGuardEngine.evaluateDefault().parityToken,
        evaluateDefault().parityToken,
    ).joinToString("|")
}
