package au.curatedtech.musictheorymaster.model

import kotlin.math.abs
import kotlin.math.ln
import kotlin.math.pow
import kotlin.math.roundToInt

/**
 * Feature 256: Zero-Mic Acoustic Just-vs-12TET Perfect-Fourth Beat-Rate Lab & Phase 32 Parity Aggregator.
 * Compares C4-F4 12-TET (349.23 Hz) vs Just 4:3 (348.83 Hz): 1.18 Hz beat rate, +2c tempered fourth.
 */
object FourthBeatRateEngine {
    const val EXPECTED_PHASE32_PARITY: String =
        "QuinSep-5in4_100ms-4in4_125ms-120BPM-NoMic|" +
            "StBal-0p0dB-Corr0p90-m14LUFS-KidsOK|" +
            "QuartQuint-C4th_0510-C5th_0714-Offline|" +
            "BlogDet-WCAG412-DetSum-APA7Note1-AdsOK|" +
            "MTM_INTQUAL_V1-FreeOnly-m3M3P4P5-0PII|" +
            "ArticDeckSVG-A4-8cards-InkSave-RFC6962OK|" +
            "FocApp-WCAG2413-2dp-4p8to1-NeutralUI|" +
            "FourthBeat-F4_349p23-Just348p83-1p18Hz-p2c-NoMic"

    fun freqHz(midi: Int): Double = 440.0 * 2.0.pow((midi - 69) / 12.0)

    fun justPerfectFourthHz(rootMidi: Int): Double = freqHz(rootMidi) * (4.0 / 3.0)

    fun perfectFourthBeatRateHz(rootMidi: Int = 60): Double {
        val fRoot = freqHz(rootMidi)
        val fTet4 = freqHz(rootMidi + 5)
        return abs(3.0 * fTet4 - 4.0 * fRoot)
    }

    fun temperedFourthCentsOffset(): Int {
        val fTet4 = freqHz(65)
        val fJust4 = justPerfectFourthHz(60)
        return (1200.0 * (ln(fTet4 / fJust4) / ln(2.0))).roundToInt()
    }

    private fun fmt2(v: Double): String {
        val hundredths = (v * 100.0).roundToInt()
        val whole = hundredths / 100
        val frac = (hundredths % 100).toString().padStart(2, '0')
        return "${whole}p$frac"
    }

    fun canonicalSummaryToken(): String {
        val fTet = fmt2(freqHz(65))
        val fJust = fmt2(justPerfectFourthHz(60))
        val beat = fmt2(perfectFourthBeatRateHz(60))
        val c = temperedFourthCentsOffset()
        val cTok = if (c < 0) "m${-c}c" else "p${c}c"
        return "FourthBeat-F4_$fTet-Just$fJust-${beat}Hz-$cTok-NoMic"
    }

    fun computePhase32ParityVector(): String = listOf(
        IrrationalTupletEngine.canonicalSummaryToken(),
        StereoBalanceGuardEngine.canonicalSummaryToken(),
        QuartalQuintalLabEngine.canonicalSummaryToken(),
        BlogDetailsVerifierEngine.canonicalSummaryToken(),
        FreeTierIntQualDrillEngine.canonicalSummaryToken(),
        PrintableArticDeckEngine.canonicalSummaryToken(),
        FocusAppearGuardEngine.canonicalSummaryToken(),
        canonicalSummaryToken()
    ).joinToString("|")
}
