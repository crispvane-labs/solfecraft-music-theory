package au.curatedtech.musictheorymaster.model

import kotlin.math.abs
import kotlin.math.ln
import kotlin.math.pow
import kotlin.math.roundToInt

/**
 * Feature 280 (Phase 35): Just-vs-12TET Minor-Sixth Beat-Rate Lab & 6-Runtime Phase 35 Parity Aggregator.
 * Pure math: C4 (261.63 Hz) to Ab4 (415.30 Hz ET vs 418.60 Hz Just 8:5 -> 16.48 Hz beat, -14c).
 */
object MinorSixthBeatRateEngine {
    const val EXPECTED_PHASE35_PARITY =
        "CompDot-12_8x12-4_4x8-NoMic|" +
            "RumbGrd-HPF80Hz-m36dB-m14LUFS-KidsOK|" +
            "Drop3Lab-Cmaj7_E3C4G4B4-19st-Offline|" +
            "BlogSamp-WCAG131-SampTag-APA7Note1-AdsOK|" +
            "MTM_SEVENTH_V1-FreeOnly-MajMinDomHd-0PII|" +
            "IntRefSVG-A4-8cards-InkSave-RFC6962OK|" +
            "DragAlt-WCAG257-0DragOnly-Tap100-NeutralUI|" +
            "Min6Beat-Ab4_415p30-Just418p60-16p48Hz-m14c-NoMic"

    data class MinorSixthBeatReport(
        val ab4EtHz: Double,
        val ab4JustHz: Double,
        val beatHz: Double,
        val centsDeviation: Int,
        val parityToken: String,
    )

    private fun midiToHz(midi: Int): Double = 440.0 * 2.0.pow((midi - 69) / 12.0)

    private fun fmt2(v: Double): String {
        val h = (v * 100.0).roundToInt()
        return "${h / 100}p${(h % 100).toString().padStart(2, '0')}"
    }

    fun evaluateDefault(): MinorSixthBeatReport {
        val fC4 = midiToHz(60)
        val fAb4Et = midiToHz(68)
        val fAb4Just = fC4 * (8.0 / 5.0)
        val beat = abs(5.0 * fAb4Et - 8.0 * fC4)
        val cents = (1200.0 * (ln(fAb4Et / fAb4Just) / ln(2.0))).roundToInt()
        val cTok = if (cents < 0) "m${-cents}c" else "p${cents}c"
        val tok = "Min6Beat-Ab4_${fmt2(fAb4Et)}-Just${fmt2(fAb4Just)}-${fmt2(beat)}Hz-$cTok-NoMic"
        return MinorSixthBeatReport(
            ab4EtHz = fAb4Et,
            ab4JustHz = fAb4Just,
            beatHz = beat,
            centsDeviation = cents,
            parityToken = tok,
        )
    }

    fun computePhase35ParityVector(): String = listOf(
        CompoundDotEngine.evaluateDefault().parityToken,
        LowCutRumbleGuardEngine.evaluateDefault().parityToken,
        DropThreeVoicingEngine.evaluateDefault().parityToken,
        BlogSampVerifierEngine.evaluateDefault().parityToken,
        FreeTierSeventhDrillEngine.evaluateDefault().parityToken,
        PrintableIntervalDeckEngine.evaluateDefault().parityToken,
        DragFreeVerifyEngine.evaluateDefault().parityToken,
        evaluateDefault().parityToken,
    ).joinToString("|")
}
