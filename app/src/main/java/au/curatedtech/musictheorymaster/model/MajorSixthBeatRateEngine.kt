package au.curatedtech.musictheorymaster.model

import kotlin.math.abs
import kotlin.math.ln
import kotlin.math.pow
import kotlin.math.roundToInt

/**
 * Feature 272 (Phase 34): Just-vs-12TET Major-Sixth Beat-Rate Lab & 6-Runtime Phase 34 Parity Aggregator.
 * Pure math: C4 (261.63 Hz) to A4 (440.00 Hz ET vs 436.04 Hz Just 5:3 -> 11.87 Hz beat, +16c).
 */
object MajorSixthBeatRateEngine {
    const val EXPECTED_PHASE34_PARITY =
        "MetGrid-6_8x6-9_8x9-NoMic|" +
            "SibGrd-5to8kHz-m18dB-m14LUFS-KidsOK|" +
            "Drop2Lab-Cmaj7_G3C4E4B4-16st-Offline|" +
            "BlogKbd-WCAG131-KbdTag-APA7Note1-AdsOK|" +
            "MTM_TRIAD_V1-FreeOnly-MajMinDimAug-0PII|" +
            "KeyCircSVG-A4-8cards-InkSave-RFC6962OK|" +
            "FocVis-WCAG2412-0Overlap-100Vis-NeutralUI|" +
            "Maj6Beat-A4_440p00-Just436p04-11p87Hz-p16c-NoMic"

    data class MajorSixthBeatReport(
        val a4EtHz: Double,
        val a4JustHz: Double,
        val beatHz: Double,
        val centsDeviation: Int,
        val parityToken: String,
    )

    private fun midiToHz(midi: Int): Double = 440.0 * 2.0.pow((midi - 69) / 12.0)

    private fun fmt2(v: Double): String {
        val h = (v * 100.0).roundToInt()
        return "${h / 100}p${(h % 100).toString().padStart(2, '0')}"
    }

    fun evaluateDefault(): MajorSixthBeatReport {
        val fC4 = midiToHz(60)
        val fA4Et = midiToHz(69)
        val fA4Just = fC4 * (5.0 / 3.0)
        val beat = abs(3.0 * fA4Et - 5.0 * fC4)
        val cents = (1200.0 * (ln(fA4Et / fA4Just) / ln(2.0))).roundToInt()
        val cTok = if (cents < 0) "m${-cents}c" else "p${cents}c"
        val tok = "Maj6Beat-A4_${fmt2(fA4Et)}-Just${fmt2(fA4Just)}-${fmt2(beat)}Hz-$cTok-NoMic"
        return MajorSixthBeatReport(
            a4EtHz = fA4Et,
            a4JustHz = fA4Just,
            beatHz = beat,
            centsDeviation = cents,
            parityToken = tok,
        )
    }

    fun computePhase34ParityVector(): String = listOf(
        MetricGridEngine.evaluateDefault().parityToken,
        SibilanceGuardEngine.evaluateDefault().parityToken,
        DropTwoVoicingEngine.evaluateDefault().parityToken,
        BlogKbdVerifierEngine.evaluateDefault().parityToken,
        FreeTierTriadDrillEngine.evaluateDefault().parityToken,
        PrintableKeyCircleDeckEngine.evaluateDefault().parityToken,
        FocusNotObscuredEngine.evaluateDefault().parityToken,
        evaluateDefault().parityToken,
    ).joinToString("|")
}
