package au.curatedtech.musictheorymaster.model

/**
 * Feature 208: Zero-Mic Acoustic Equal-Temperament Cents-Per-Semitone Lab & Phase 26 Parity Aggregator.
 * Pure-math 12-TET interval cents: semitones * 100 -> m2=100c, M3=400c, P5=700c, P8=1200c.
 */
object AcousticSemitoneCentsEngine {
    const val EXPECTED_PHASE26_PARITY: String =
        "DotQtrPulse-9_8_3b-12_8_4b-NoMic|" +
            "DcOffset-0p00-m1p0dBTP-48kHz-KidsOK|" +
            "AugDimLab-CAug_4p4-CDim_3p3-Offline|" +
            "BlogTime-WCAG22AA-ISO8601-APA7Note1-AdsOK|" +
            "MTM_REP_V1-FreeOnly-30_30_40-0PII|" +
            "OrnDeckSVG-A4-8cards-InkSave-RFC6962OK|" +
            "TapAlt-WCAG251-SingleTap-0PinchLock-NeutralUI|" +
            "TetCents-m2_100-M3_400-P5_700-P8_1200-NoMic"

    fun centsForSemitones(semitones: Int): Int = semitones * 100

    fun canonicalSummaryToken(): String {
        val m2 = centsForSemitones(1)
        val m3 = centsForSemitones(4)
        val p5 = centsForSemitones(7)
        val p8 = centsForSemitones(12)
        return "TetCents-m2_$m2-M3_$m3-P5_$p5-P8_$p8-NoMic"
    }

    fun computePhase26ParityVector(): String = listOf(
        DottedQuarterPulseEngine.canonicalSummaryToken(),
        AudioDcOffsetPrecheckEngine.canonicalSummaryToken(),
        AugDimTriadLabEngine.canonicalSummaryToken(),
        BlogTimeFreshnessVerifierEngine.canonicalSummaryToken(),
        FreeTierRepertoireBalanceEngine.canonicalSummaryToken(),
        PrintableOrnamentDeckEngine.canonicalSummaryToken(),
        SingleTapAltGuardEngine.canonicalSummaryToken(),
        canonicalSummaryToken()
    ).joinToString("|")
}
