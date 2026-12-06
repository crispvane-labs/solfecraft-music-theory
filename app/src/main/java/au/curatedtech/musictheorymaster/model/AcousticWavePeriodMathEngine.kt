package au.curatedtech.musictheorymaster.model

import java.util.Locale
import kotlin.math.roundToInt

/**
 * Feature 128: Zero-Mic Acoustic Octave-Doubling & Wave-Period Millisecond Lab.
 * Pure-math STEM acoustics lab computing exact wave periods (T = 1000 / f) across octaves
 * (A2 9.09 ms -> A3 4.55 ms -> A4 2.27 ms -> A5 1.14 ms) with zero microphone permission.
 */
data class WavePeriodCalculation(
    val frequencyHz: Double,
    val periodMs: Double,
    val octaveUpHz: Double,
    val octaveUpPeriodMs: Double,
    val parityToken: String
)

object AcousticWavePeriodMathEngine {
    const val EXPECTED_PHASE16_PARITY: String =
        "Syncopate-4_4-UpbeatAmp-Tied4to1-NoMic|" +
            "DescCheck-00_00-3ch10s-0Spam-KidsOK|" +
            "ChromPred-CMin-4chords-bII6_ItFrGer6-Offline|" +
            "BlogPrint-WCAG22AA-PrintCSS-ClampSans-APA7Note1-AdsOK|" +
            "MTM_INCLUSIVE_V1-FreeOnly-Max20w-0Bias-PII0|" +
            "ChordDeckSVG-A4-8cards-InkSave-RFC6962OK|" +
            "TooltipGuard-WCAG1413-EscDismiss-TapOK-NeutralUI|" +
            "PeriodMath-A440Hz-2p27ms-OctHalve-NoMic"

    fun computePeriod(
        frequencyHz: Double = 440.0,
        noteLabel: String = "A"
    ): WavePeriodCalculation {
        val safeF = frequencyHz.coerceIn(55.0, 2000.0)
        val period = 1000.0 / safeF
        val octF = safeF * 2.0
        val octP = 1000.0 / octF
        val pTag = String.format(Locale.US, "%.2f", period).replace(".", "p")
        val token = "PeriodMath-${noteLabel}${safeF.roundToInt()}Hz-${pTag}ms-OctHalve-NoMic"
        return WavePeriodCalculation(
            frequencyHz = safeF,
            periodMs = period,
            octaveUpHz = octF,
            octaveUpPeriodMs = octP,
            parityToken = token
        )
    }

    fun computePhase16ParityVector(): String = listOf(
        SyncopationSubdivisionEngine.buildUpbeatAnticipation().parityToken,
        DescriptionChapterHygieneEngine.evaluateDescription(listOf(0, 15, 35), 0, true).parityToken,
        ChromaticPredominantLabEngine.buildCMinorLab().parityToken,
        BlogPrintStylesheetVerifierEngine.buildAndAuditPrintCss().parityToken,
        FreeTierInclusiveVocabEngine.verifyLessonCopy().parityToken,
        PrintableChordInversionDeckEngine.buildChordDeckSheet().parityToken,
        HoverFreeTooltipGuardEngine.evaluateDisclosurePolicy(true, true, true).parityToken,
        computePeriod(440.0, "A").parityToken
    ).joinToString("|")
}
