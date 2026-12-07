package au.curatedtech.musictheorymaster.model

import kotlin.math.abs
import kotlin.math.ln
import kotlin.math.pow
import kotlin.math.roundToInt

/**
 * Feature 240: Zero-Mic Acoustic Just-vs-12TET Perfect-Fifth Beat-Rate Lab & Phase 30 Parity Aggregator.
 * Compares C4-G4 12-TET (392.00 Hz) vs Just 3:2 (392.44 Hz): 0.89 Hz beat rate, -2c tempered fifth.
 */
object FifthBeatRateEngine {
    const val EXPECTED_PHASE30_PARITY: String =
        "DotEighth-3to1-375ms125ms-120BPM-NoMic|" +
            "Headroom-m1dBTP-0Clips-m14LUFS-KidsOK|" +
            "TriSub-G7_Db7-SharedBF-6st-Offline|" +
            "BlogPart-WCAG312-LangItDe-APA7Note1-AdsOK|" +
            "MTM_MODE_V1-FreeOnly-IonDorMixAeo-0PII|" +
            "QualDeckSVG-A4-8cards-InkSave-RFC6962OK|" +
            "TxtSpace-WCAG1412-1p5LH-0Clip-NeutralUI|" +
            "FifthBeat-G4_392p00-Just392p44-0p89Hz-m2c-NoMic"

    fun freqHz(midi: Int): Double = 440.0 * 2.0.pow((midi - 69) / 12.0)

    fun justFifthHz(rootMidi: Int): Double = freqHz(rootMidi) * 1.5

    fun fifthBeatRateHz(rootMidi: Int = 60): Double {
        val fRoot = freqHz(rootMidi)
        val fTet5 = freqHz(rootMidi + 7)
        return abs(2.0 * fTet5 - 3.0 * fRoot)
    }

    fun temperedFifthCentsOffset(): Int {
        val fTet5 = freqHz(67)
        val fJust5 = justFifthHz(60)
        return (1200.0 * (ln(fTet5 / fJust5) / ln(2.0))).roundToInt()
    }

    private fun fmt2(v: Double): String {
        val hundredths = (v * 100.0).roundToInt()
        val whole = hundredths / 100
        val frac = (hundredths % 100).toString().padStart(2, '0')
        return "${whole}p$frac"
    }

    fun canonicalSummaryToken(): String {
        val gTet = fmt2(freqHz(67))
        val gJust = fmt2(justFifthHz(60))
        val beat = fmt2(fifthBeatRateHz(60))
        val c = temperedFifthCentsOffset()
        val cTok = if (c < 0) "m${-c}c" else "p${c}c"
        return "FifthBeat-G4_$gTet-Just$gJust-${beat}Hz-$cTok-NoMic"
    }

    fun computePhase30ParityVector(): String = listOf(
        DottedEighthLabEngine.canonicalSummaryToken(),
        HeadroomClipGuardEngine.canonicalSummaryToken(),
        TritoneSubLabEngine.canonicalSummaryToken(),
        BlogLangPartVerifierEngine.canonicalSummaryToken(),
        FreeTierModeDrillEngine.canonicalSummaryToken(),
        PrintableChordQualDeckEngine.canonicalSummaryToken(),
        TextSpacingGuardEngine.canonicalSummaryToken(),
        canonicalSummaryToken()
    ).joinToString("|")
}
