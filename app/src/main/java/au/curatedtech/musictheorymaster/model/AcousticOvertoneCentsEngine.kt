package au.curatedtech.musictheorymaster.model

import kotlin.math.ln
import kotlin.math.roundToInt

/**
 * Feature 200: Zero-Mic Acoustic Harmonic-Overtone Interval-Cents Lab & Phase 25 Parity Aggregator.
 * Pure-math harmonic overtone cents above fundamental: 1200 * log2(n) -> H2=1200c, H3=1902c, H4=2400c, H5=2786c.
 */
object AcousticOvertoneCentsEngine {
    const val EXPECTED_PHASE25_PARITY: String =
        "MeterShift-3_4to4_4-7Beats-NoMic|" +
            "NoiseFloor-m60dBFS-Trim1s-KidsOK|" +
            "SymScale-WT6-OctDim8-Offline|" +
            "BlogLang-WCAG311-enAU-LinearDOM-APA7Note1-AdsOK|" +
            "MTM_MILESTONE_V1-FreeOnly-D1_3_7_14-0PII|" +
            "CadenceDeckSVG-A4-8cards-InkSave-RFC6962OK|" +
            "NonTextUI-WCAG1411-4p2to1-0HiddenBorder-NeutralUI|" +
            "OvertoneCents-H2_1200-H3_1902-H4_2400-H5_2786-NoMic"

    fun harmonicCents(harmonicNumber: Int): Int =
        (1200.0 * (ln(harmonicNumber.toDouble()) / ln(2.0))).roundToInt()

    fun canonicalSummaryToken(): String {
        val h2 = harmonicCents(2)
        val h3 = harmonicCents(3)
        val h4 = harmonicCents(4)
        val h5 = harmonicCents(5)
        return "OvertoneCents-H2_$h2-H3_$h3-H4_$h4-H5_$h5-NoMic"
    }

    fun computePhase25ParityVector(): String = listOf(
        CrossAccentMeterShiftEngine.canonicalSummaryToken(),
        NoiseFloorTrimPrecheckEngine.canonicalSummaryToken(),
        SymmetricalScaleLabEngine.canonicalSummaryToken(),
        BlogLangOrderVerifierEngine.canonicalSummaryToken(),
        FreeTierMilestoneReviewEngine.canonicalSummaryToken(),
        PrintableCadenceDeckEngine.canonicalSummaryToken(),
        NonTextContrastGuardEngine.canonicalSummaryToken(),
        canonicalSummaryToken()
    ).joinToString("|")
}
