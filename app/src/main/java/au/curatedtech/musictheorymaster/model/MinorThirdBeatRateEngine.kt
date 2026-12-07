package au.curatedtech.musictheorymaster.model

import kotlin.math.abs
import kotlin.math.ln
import kotlin.math.pow
import kotlin.math.roundToInt

/**
 * Feature 264: Zero-Mic Acoustic Just-vs-12TET Minor-Third Beat-Rate Lab & Phase 33 Parity Aggregator.
 * Compares C4-Eb4 12-TET (311.13 Hz) vs Just 6:5 (313.95 Hz): 14.12 Hz beat rate, -16c tempered minor third.
 */
object MinorThirdBeatRateEngine {
    const val EXPECTED_PHASE33_PARITY: String =
        "CrossRhy-4v3_12p-5v3_15p-NoMic|" +
            "CrestGrd-12dB-m1dBTP-m14LUFS-KidsOK|" +
            "UpStruct-DoverC_s11-FsoverC_6st-Offline|" +
            "BlogDfn-WCAG313-DfnId-APA7Note1-AdsOK|" +
            "MTM_SCALE_V1-FreeOnly-MajNatHarMel-0PII|" +
            "ClefRefSVG-A4-8cards-InkSave-RFC6962OK|" +
            "Reflow320-WCAG1410-0HorizScr-NeutralUI|" +
            "Min3Beat-Eb4_311p13-Just313p95-14p12Hz-m16c-NoMic"

    fun freqHz(midi: Int): Double = 440.0 * 2.0.pow((midi - 69) / 12.0)

    fun justMinorThirdHz(rootMidi: Int): Double = freqHz(rootMidi) * 1.2

    fun minorThirdBeatRateHz(rootMidi: Int = 60): Double {
        val fRoot = freqHz(rootMidi)
        val fTet3 = freqHz(rootMidi + 3)
        return abs(5.0 * fTet3 - 6.0 * fRoot)
    }

    fun temperedMinorThirdCentsOffset(): Int {
        val fTet3 = freqHz(63)
        val fJust3 = justMinorThirdHz(60)
        return (1200.0 * (ln(fTet3 / fJust3) / ln(2.0))).roundToInt()
    }

    private fun fmt2(v: Double): String {
        val hundredths = (v * 100.0).roundToInt()
        val whole = hundredths / 100
        val frac = (hundredths % 100).toString().padStart(2, '0')
        return "${whole}p$frac"
    }

    fun canonicalSummaryToken(): String {
        val ebTet = fmt2(freqHz(63))
        val ebJust = fmt2(justMinorThirdHz(60))
        val beat = fmt2(minorThirdBeatRateHz(60))
        val c = temperedMinorThirdCentsOffset()
        val cTok = if (c < 0) "m${-c}c" else "p${c}c"
        return "Min3Beat-Eb4_$ebTet-Just$ebJust-${beat}Hz-$cTok-NoMic"
    }

    fun computePhase33ParityVector(): String = listOf(
        CrossRhythmCalcEngine.canonicalSummaryToken(),
        CrestCeilingGuardEngine.canonicalSummaryToken(),
        UpperStructLabEngine.canonicalSummaryToken(),
        BlogDfnVerifierEngine.canonicalSummaryToken(),
        FreeTierScaleDrillEngine.canonicalSummaryToken(),
        PrintableClefRefDeckEngine.canonicalSummaryToken(),
        Reflow320GuardEngine.canonicalSummaryToken(),
        canonicalSummaryToken()
    ).joinToString("|")
}
