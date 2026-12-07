package au.curatedtech.musictheorymaster.model

import kotlin.math.abs
import kotlin.math.ln
import kotlin.math.pow
import kotlin.math.roundToInt

/**
 * Feature 248: Zero-Mic Acoustic Just-vs-12TET Major-Third Beat-Rate Lab & Phase 31 Parity Aggregator.
 * Compares C4-E4 12-TET (329.63 Hz) vs Just 5:4 (327.03 Hz): 10.38 Hz beat rate, +14c tempered third.
 */
object ThirdBeatRateEngine {
    const val EXPECTED_PHASE31_PARITY: String =
        "DblDot-7to1-875ms125ms-120BPM-NoMic|" +
            "SmpRate-48kHz-24bit-0Alias-KidsOK|" +
            "AltDom-G7b9-G7s9-G7s5-Offline|" +
            "BlogCite-WCAG131-CiteTag-APA7Note1-AdsOK|" +
            "MTM_INV_V1-FreeOnly-R53_F6_S64-0PII|" +
            "MeterDeckSVG-A4-8cards-InkSave-RFC6962OK|" +
            "MotAlt-WCAG254-0ShakeOnly-TapOK-NeutralUI|" +
            "ThirdBeat-E4_329p63-Just327p03-10p38Hz-p14c-NoMic"

    fun freqHz(midi: Int): Double = 440.0 * 2.0.pow((midi - 69) / 12.0)

    fun justMajorThirdHz(rootMidi: Int): Double = freqHz(rootMidi) * 1.25

    fun majorThirdBeatRateHz(rootMidi: Int = 60): Double {
        val fRoot = freqHz(rootMidi)
        val fTet3 = freqHz(rootMidi + 4)
        return abs(4.0 * fTet3 - 5.0 * fRoot)
    }

    fun temperedThirdCentsOffset(): Int {
        val fTet3 = freqHz(64)
        val fJust3 = justMajorThirdHz(60)
        return (1200.0 * (ln(fTet3 / fJust3) / ln(2.0))).roundToInt()
    }

    private fun fmt2(v: Double): String {
        val hundredths = (v * 100.0).roundToInt()
        val whole = hundredths / 100
        val frac = (hundredths % 100).toString().padStart(2, '0')
        return "${whole}p$frac"
    }

    fun canonicalSummaryToken(): String {
        val eTet = fmt2(freqHz(64))
        val eJust = fmt2(justMajorThirdHz(60))
        val beat = fmt2(majorThirdBeatRateHz(60))
        val c = temperedThirdCentsOffset()
        val cTok = if (c < 0) "m${-c}c" else "p${c}c"
        return "ThirdBeat-E4_$eTet-Just$eJust-${beat}Hz-$cTok-NoMic"
    }

    fun computePhase31ParityVector(): String = listOf(
        DoubleDotLabEngine.canonicalSummaryToken(),
        SampleRateGuardEngine.canonicalSummaryToken(),
        AlteredDomLabEngine.canonicalSummaryToken(),
        BlogCiteRefVerifierEngine.canonicalSummaryToken(),
        FreeTierInvDrillEngine.canonicalSummaryToken(),
        PrintableMeterDeckEngine.canonicalSummaryToken(),
        MotionAltGuardEngine.canonicalSummaryToken(),
        canonicalSummaryToken()
    ).joinToString("|")
}
