package au.curatedtech.musictheorymaster.model

import kotlin.math.pow
import kotlin.math.roundToInt

/**
 * Feature 224: Zero-Mic Acoustic Equal-Temperament Semitone Frequency Table Lab & Phase 28 Parity Aggregator.
 * Pure-math f(n) = 440 * 2^((n - 69) / 12): C4=261.63 Hz, E4=329.63 Hz, G4=392.00 Hz, A4=440.00 Hz.
 */
object SemitoneFreqTableEngine {
    const val EXPECTED_PHASE28_PARITY: String =
        "TripFeel-Straight50-Trip33-Shuf67-NoMic|" +
            "DlgLufs-m14LUFS-m1dBTP-Clr18dB-KidsOK|" +
            "SixthLab-C6_0479-Cm6_0379-Offline|" +
            "BlogLand-WCAG131-MainArtNav-APA7Note1-AdsOK|" +
            "MTM_CADENCE_V1-FreeOnly-PAC_IAC_HC_DC-0PII|" +
            "InvDeckSVG-A4-8cards-InkSave-RFC6962OK|" +
            "TimeGuard-WCAG221-Pause10x-0AutoExp-NeutralUI|" +
            "SemiFreq-C4_261p63-E4_329p63-G4_392p00-NoMic"

    fun freqHz(midi: Int): Double = 440.0 * 2.0.pow((midi - 69) / 12.0)

    private fun formatHzToken(midi: Int): String {
        val hundredths = (freqHz(midi) * 100.0).roundToInt()
        val whole = hundredths / 100
        val frac = (hundredths % 100).toString().padStart(2, '0')
        return "${whole}p$frac"
    }

    fun canonicalSummaryToken(): String =
        "SemiFreq-C4_${formatHzToken(60)}-E4_${formatHzToken(64)}-G4_${formatHzToken(67)}-NoMic"

    fun computePhase28ParityVector(): String = listOf(
        TripletFeelEngine.canonicalSummaryToken(),
        DialogLufsGuardEngine.canonicalSummaryToken(),
        SixthChordLabEngine.canonicalSummaryToken(),
        BlogLandmarkVerifierEngine.canonicalSummaryToken(),
        FreeTierCadenceDrillEngine.canonicalSummaryToken(),
        PrintableInvDeckEngine.canonicalSummaryToken(),
        TimingPauseGuardEngine.canonicalSummaryToken(),
        canonicalSummaryToken()
    ).joinToString("|")
}
