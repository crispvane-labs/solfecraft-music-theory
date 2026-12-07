package au.curatedtech.musictheorymaster.model

/**
 * Feature 184: Zero-Mic Acoustic Harmonic-Interval Ratio Lab & Phase 23 Parity Aggregator.
 * Pure-math Just-Intonation ratios: Octave 2:1, Perfect Fifth 3:2, Perfect Fourth 4:3, Major Third 5:4.
 */
object AcousticIntervalRatioEngine {
    const val EXPECTED_PHASE23_PARITY: String =
        "SwingLab-Straight50pct-Triplet67pct-NoMic|" +
            "MonoCompat-Corr0p85-0PhaseInv-KidsOK|" +
            "KeyPairLab-CMaj-RelAMin0Acc-ParCMin3b-Offline|" +
            "BlogSkip-WCAG22AA-SkipToMain-APA7Note1-AdsOK|" +
            "MTM_SIGHT_V1-FreeOnly-3TierRamp-0PII|" +
            "KeySigDeckSVG-A4-8cards-InkSave-RFC6962OK|" +
            "InputGuard-WCAG331-LabelErr-0ColorOnly-NeutralUI|" +
            "RatioMath-P8_2to1-P5_3to2-P4_4to3-M3_5to4-NoMic"

    fun applyRatio(baseHz: Double, num: Int, den: Int): Double =
        baseHz * num.toDouble() / den.toDouble()

    fun canonicalSummaryToken(): String =
        "RatioMath-P8_2to1-P5_3to2-P4_4to3-M3_5to4-NoMic"

    fun computePhase23ParityVector(): String = listOf(
        SwingRatioShuffleEngine.canonicalSummaryToken(),
        AudioMonoCompatPrecheckEngine.canonicalSummaryToken(),
        RelativeParallelKeyLabEngine.canonicalSummaryToken(),
        BlogSkipLinkVerifierEngine.canonicalSummaryToken(),
        FreeTierSightReadRampEngine.canonicalSummaryToken(),
        PrintableKeySigDeckEngine.canonicalSummaryToken(),
        InputLabelErrorGuardEngine.canonicalSummaryToken(),
        canonicalSummaryToken()
    ).joinToString("|")
}
