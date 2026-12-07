package au.curatedtech.musictheorymaster.model

import kotlin.math.pow
import kotlin.math.roundToInt

/**
 * Feature 232: Zero-Mic Acoustic Octave-Doubling Ratio Lab & Phase 29 Parity Aggregator.
 * Pure-math f(n) = 440 * 2^((n - 69) / 12): A2=110 Hz, A3=220 Hz, A4=440 Hz, A5=880 Hz.
 */
object OctaveRatioTableEngine {
    const val EXPECTED_PHASE29_PARITY: String =
        "OffBeat-4_4-Slots1357-300ms-NoMic|" +
            "IntroTrim-m14LUFS-Lead500ms-Tail1000ms-KidsOK|" +
            "NinthLab-Cmaj9-Cm9-C9-Offline|" +
            "BlogMeas-WCAG247-75ch-APA7Note1-AdsOK|" +
            "MTM_KEYSIG_V1-FreeOnly-C0_G1s_D2s_F1b-0PII|" +
            "DegDeckSVG-A4-8cards-InkSave-RFC6962OK|" +
            "TabOrder-WCAG243-Seq0-0PosTab-NeutralUI|" +
            "OctRatio-A2_110-A3_220-A4_440-A5_880-NoMic"

    fun freqHz(midi: Int): Double = 440.0 * 2.0.pow((midi - 69) / 12.0)

    fun canonicalSummaryToken(): String {
        val a2 = freqHz(45).roundToInt()
        val a3 = freqHz(57).roundToInt()
        val a4 = freqHz(69).roundToInt()
        val a5 = freqHz(81).roundToInt()
        return "OctRatio-A2_$a2-A3_$a3-A4_$a4-A5_$a5-NoMic"
    }

    fun computePhase29ParityVector(): String = listOf(
        OffbeatGrooveEngine.canonicalSummaryToken(),
        IntroOutroGuardEngine.canonicalSummaryToken(),
        NinthChordLabEngine.canonicalSummaryToken(),
        BlogMeasureVerifierEngine.canonicalSummaryToken(),
        FreeTierKeySigDrillEngine.canonicalSummaryToken(),
        PrintableDegreeDeckEngine.canonicalSummaryToken(),
        TabOrderGuardEngine.canonicalSummaryToken(),
        canonicalSummaryToken()
    ).joinToString("|")
}
