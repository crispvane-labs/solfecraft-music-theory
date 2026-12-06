package au.curatedtech.musictheorymaster.model

import java.util.Locale
import kotlin.math.ln

/**
 * Feature 144: Zero-Mic Acoustic Octave & Cent-Deviation Ratio Lab (1200 * log2(f2 / f1)).
 * Computes exact pitch distance in cents for pure ratios (e.g. 3:2 fifth = 701.96 c, +1.96 c vs 12-TET)
 * with pure math and zero microphone access. Also defines the canonical Phase 18 parity vector.
 */
data class CentDeviationCalculation(
    val baseHz: Double,
    val targetHz: Double,
    val cents: Double,
    val deviationFrom12TetCents: Double,
    val parityToken: String
)

object AcousticCentDeviationMathEngine {
    const val EXPECTED_PHASE18_PARITY: String =
        "DotRhythm-4_4-Dot1p5x-DblDot1p75x-NoMic|TitleLang-BCP47enAU-Max70ch-0AllCaps-KidsOK|SuspLab-CMaj-4types-43_98_76_23-Offline|BlogHead-WCAG246-1H1-NoSkip-APA7Note1-AdsOK|MTM_JARGON_V1-FreeOnly-GlossOK-0Unexplained-PII0|DynArtSVG-A4-8cards-InkSave-RFC6962OK|ErrPrev-WCAG334-ConfirmUndo-0AutoLoss-NeutralUI|CentMath-P5_3to2-701p96c-Plus1p96c-NoMic"

    fun computePureFifthCents(baseHz: Double = 440.0): CentDeviationCalculation {
        val safeBase = baseHz.coerceIn(55.0, 2000.0)
        val targetHz = safeBase * 1.5
        val rawCents = 1200.0 * (ln(targetHz / safeBase) / ln(2.0))
        val cents = kotlin.math.round(rawCents * 100.0) / 100.0
        val dev = kotlin.math.round((cents - 700.0) * 100.0) / 100.0
        val centsStr = String.format(Locale.US, "%.2f", cents).replace('.', 'p')
        val devStr = String.format(Locale.US, "%.2f", dev).replace('.', 'p')
        val token = "CentMath-P5_3to2-${centsStr}c-Plus${devStr}c-NoMic"
        return CentDeviationCalculation(
            baseHz = safeBase,
            targetHz = targetHz,
            cents = cents,
            deviationFrom12TetCents = dev,
            parityToken = token
        )
    }

    fun computePhase18ParityVector(): String {
        val f137 = DottedRhythmSubdivisionEngine.buildDottedFourFourLab().parityToken
        val f138 = TitleLanguageHygieneEngine.evaluateTitleAndLang().parityToken
        val f139 = SuspensionResolutionLabEngine.buildCMajorSuspensionLab().parityToken
        val f140 = BlogHeadingHierarchyVerifierEngine.buildAndAuditHeadings().parityToken
        val f141 = FreeTierJargonExplainerEngine.verifyFamilyGlossCopy().parityToken
        val f142 = PrintableDynamicArticulationEngine.buildDynamicCardsSheet().parityToken
        val f143 = ErrorPreventionUndoGuardEngine.evaluatePolicy(true, 0, true).parityToken
        val f144 = computePureFifthCents(440.0).parityToken
        return listOf(f137, f138, f139, f140, f141, f142, f143, f144).joinToString("|")
    }
}
