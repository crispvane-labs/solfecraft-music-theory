package au.curatedtech.musictheorymaster.model

import kotlin.math.abs
import kotlin.math.ln
import kotlin.math.pow
import kotlin.math.roundToInt

/**
 * Feature 296 (Phase 37): Just-vs-12TET Major-Seventh Beat-Rate Lab & 6-Runtime Phase 37 Parity Aggregator.
 * Pure math: C4 (261.63 Hz) to B4 (493.88 Hz ET vs 490.55 Hz Just 15:8 -> 26.68 Hz beat, +12c).
 */
object MajorSeventhBeatRateEngine {
    const val EXPECTED_PHASE37_PARITY =
        "OddSub-5_4_3p2-7_4_4p3-NoMic|" +
            "RevGrd-RT60_0p40s-DRR12dB-m14LUFS-KidsOK|" +
            "RootlessB-Cmaj9_B3D4E4G4-8st-Offline|" +
            "BlogMark-WCAG143-MarkTag-APA7Note1-AdsOK|" +
            "MTM_RHYGRID_V1-FreeOnly-W_H_Q_E-0PII|" +
            "DynRefSVG-A4-8cards-InkSave-RFC6962OK|" +
            "HelpLoc-WCAG326-4TabsFixed-0Net-NeutralUI|" +
            "Maj7Beat-B4_493p88-Just490p55-26p68Hz-p12c-NoMic"

    data class MajorSeventhBeatReport(
        val b4EtHz: Double,
        val b4JustHz: Double,
        val beatHz: Double,
        val centsDeviation: Int,
        val parityToken: String,
    )

    private fun midiToHz(midi: Int): Double = 440.0 * 2.0.pow((midi - 69) / 12.0)

    private fun fmt2(v: Double): String {
        val h = (v * 100.0).roundToInt()
        return "${h / 100}p${(h % 100).toString().padStart(2, '0')}"
    }

    fun evaluateDefault(): MajorSeventhBeatReport {
        val fC4 = midiToHz(60)
        val fB4Et = midiToHz(71)
        val fB4Just = fC4 * (15.0 / 8.0)
        val beat = abs(8.0 * fB4Et - 15.0 * fC4)
        val cents = (1200.0 * (ln(fB4Et / fB4Just) / ln(2.0))).roundToInt()
        val cTok = if (cents < 0) "m${-cents}c" else "p${cents}c"
        val tok = "Maj7Beat-B4_${fmt2(fB4Et)}-Just${fmt2(fB4Just)}-${fmt2(beat)}Hz-$cTok-NoMic"
        return MajorSeventhBeatReport(
            b4EtHz = fB4Et,
            b4JustHz = fB4Just,
            beatHz = beat,
            centsDeviation = cents,
            parityToken = tok,
        )
    }

    fun computePhase37ParityVector(): String = listOf(
        OddSubdivPulseEngine.evaluateDefault().parityToken,
        RoomReverbGuardEngine.evaluateDefault().parityToken,
        RootlessTypeBVoicingEngine.evaluateDefault().parityToken,
        BlogMarkVerifierEngine.evaluateDefault().parityToken,
        FreeTierRhythmGridDrillEngine.evaluateDefault().parityToken,
        PrintableDynamicsDeckEngine.evaluateDefault().parityToken,
        FixedHelpAnchorEngine.evaluateDefault().parityToken,
        evaluateDefault().parityToken,
    ).joinToString("|")
}
