package au.curatedtech.musictheorymaster.model

import kotlin.math.abs
import kotlin.math.ln
import kotlin.math.pow
import kotlin.math.roundToInt

/**
 * Feature 304 (Phase 38): Just-vs-12TET Minor-Seventh Beat-Rate Lab & 6-Runtime Phase 38 Parity Aggregator.
 * Pure math: C4 (261.63 Hz) to Bb4 (466.16 Hz ET vs 470.93 Hz Just 9:5 -> 23.81 Hz beat, -18c).
 */
object MinorSeventhBeatRateEngine {
    const val EXPECTED_PHASE38_PARITY =
        "AddMet-9_8_2223-11_8_3332-NoMic|" +
            "DuckGrd-m12dB-Atk30ms-Rel250ms-KidsOK|" +
            "ShellLab-Cmaj7_C3E3B3-C7_C3E3Bb3-Offline|" +
            "BlogQuote-WCAG131-QuoteCite-APA7Note1-AdsOK|" +
            "MTM_SCALDEG_V1-FreeOnly-1_3_5_7-0PII|" +
            "ExprRefSVG-A4-8cards-InkSave-RFC6962OK|" +
            "RedEnt-WCAG337-0Retype-0Cloud-NeutralUI|" +
            "Min7Beat-Bb4_466p16-Just470p93-23p81Hz-m18c-NoMic"

    data class MinorSeventhBeatReport(
        val bb4EtHz: Double,
        val bb4JustHz: Double,
        val beatHz: Double,
        val centsDeviation: Int,
        val parityToken: String,
    )

    private fun midiToHz(midi: Int): Double = 440.0 * 2.0.pow((midi - 69) / 12.0)

    private fun fmt2(v: Double): String {
        val h = (v * 100.0).roundToInt()
        return "${h / 100}p${(h % 100).toString().padStart(2, '0')}"
    }

    fun evaluateDefault(): MinorSeventhBeatReport {
        val fC4 = midiToHz(60)
        val fBb4Et = midiToHz(70)
        val fBb4Just = fC4 * (9.0 / 5.0)
        val beat = abs(5.0 * fBb4Et - 9.0 * fC4)
        val cents = (1200.0 * (ln(fBb4Et / fBb4Just) / ln(2.0))).roundToInt()
        val cTok = if (cents < 0) "m${-cents}c" else "p${cents}c"
        val tok = "Min7Beat-Bb4_${fmt2(fBb4Et)}-Just${fmt2(fBb4Just)}-${fmt2(beat)}Hz-$cTok-NoMic"
        return MinorSeventhBeatReport(
            bb4EtHz = fBb4Et,
            bb4JustHz = fBb4Just,
            beatHz = beat,
            centsDeviation = cents,
            parityToken = tok,
        )
    }

    fun computePhase38ParityVector(): String = listOf(
        AdditiveMeterEngine.evaluateDefault().parityToken,
        AudioDuckingGuardEngine.evaluateDefault().parityToken,
        ShellVoicingLabEngine.evaluateDefault().parityToken,
        BlogBlockquoteVerifierEngine.evaluateDefault().parityToken,
        FreeTierScaleDegreeDrillEngine.evaluateDefault().parityToken,
        PrintableTempoTermsDeckEngine.evaluateDefault().parityToken,
        RedundantEntryGuardEngine.evaluateDefault().parityToken,
        evaluateDefault().parityToken,
    ).joinToString("|")
}
