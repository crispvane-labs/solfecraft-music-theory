package au.curatedtech.musictheorymaster.model

import kotlin.math.ln
import kotlin.math.roundToInt

/**
 * Feature 216: Zero-Mic Acoustic Concert-Pitch Calibration Lab & Phase 27 Parity Aggregator.
 * Pure-math cent offset from A4 = 440 Hz: 1200 * log2(f / 440) -> A415=-101c, A440=0c, A442=+8c.
 */
object AcousticConcertPitchEngine {
    const val EXPECTED_PHASE27_PARITY: String =
        "CutTime-4_4_4q-2_2_2h-NoMic|" +
            "LraSpec-m14LUFS-LRA6p5LU-KidsOK|" +
            "SusAddLab-Csus2-Csus4-Cadd9-Offline|" +
            "BlogAbbr-WCAG314-AbbrTitle-APA7Note1-AdsOK|" +
            "MTM_PROG_V1-FreeOnly-I_V_vi_IV-0PII|" +
            "FormDeckSVG-A4-8cards-InkSave-RFC6962OK|" +
            "KeyTrap-WCAG214-RemapOK-0BrowserTrap-NeutralUI|" +
            "PitchCal-A415_m101c-A440_0c-A442_p8c-NoMic"

    fun centsOffsetFrom440(freqHz: Double): Int =
        (1200.0 * (ln(freqHz / 440.0) / ln(2.0))).roundToInt()

    fun canonicalSummaryToken(): String {
        val c415 = centsOffsetFrom440(415.0)
        val c440 = centsOffsetFrom440(440.0)
        val c442 = centsOffsetFrom440(442.0)
        val s415 = if (c415 < 0) "m${-c415}c" else "p${c415}c"
        val s442 = if (c442 >= 0) "p${c442}c" else "m${-c442}c"
        return "PitchCal-A415_$s415-A440_${c440}c-A442_$s442-NoMic"
    }

    fun computePhase27ParityVector(): String = listOf(
        CutTimePulseEngine.canonicalSummaryToken(),
        LoudnessRangePrecheckEngine.canonicalSummaryToken(),
        SuspendedAdd9LabEngine.canonicalSummaryToken(),
        BlogAbbrVerifierEngine.canonicalSummaryToken(),
        FreeTierProgDrillEngine.canonicalSummaryToken(),
        PrintableFormDeckEngine.canonicalSummaryToken(),
        CharShortcutGuardEngine.canonicalSummaryToken(),
        canonicalSummaryToken()
    ).joinToString("|")
}
