package au.curatedtech.musictheorymaster.model

import kotlin.math.pow
import kotlin.math.roundToInt

/**
 * Feature 104: Zero-Mic Acoustic String-Length & Fret-Ratio STEM Calculator.
 * Computes exact 12-TET fret positions (L - L / 2^(n/12)) alongside Pythagorean 2/3 (P5)
 * and 3/4 (P4) string-length ratios with zero microphone or camera permissions.
 */
data class StringFretCalculation(
    val scaleLengthMm: Double,
    val fretNumber: Int,
    val distanceFromNutMm: Double,
    val pythagoreanFifthFromBridgeMm: Double,
    val pythagoreanFourthFromBridgeMm: Double,
    val parityToken: String
)

object AcousticStringFretMathEngine {
    const val EXPECTED_PHASE13_PARITY: String =
        "OrnamentLab-PD1720-4orn-TrillUpper-NoMic|" +
            "SubSpeed-14CPS-2L42ch-Min1p5s-KidsOK|" +
            "VoiceHint-V7toI-TiDo_FaMi-0Par58-Offline|" +
            "BlogTOC-WCAG22AA-4sec-2min-APA7Note1-AdsOK|" +
            "MTM_CURR_ALIGN_V1-FreeOnly-Grade1to5-0Drift-PII0|" +
            "BingoSVG-A4-4x4_16cells-InkSave-RFC6962OK|" +
            "SplitGuard-WCAG134-PortraitLand-48dp-NeutralUI|" +
            "FretMath-650mm-Fret12_325mm-PythP5-NoMic"

    fun computeFretPosition(
        scaleLengthMm: Double = 650.0,
        fretNumber: Int = 12
    ): StringFretCalculation {
        val safeL = scaleLengthMm.coerceIn(200.0, 1200.0)
        val safeFret = fretNumber.coerceIn(1, 24)
        val distFromNut = safeL - (safeL / 2.0.pow(safeFret / 12.0))
        val pythP5 = safeL * (2.0 / 3.0)
        val pythP4 = safeL * (3.0 / 4.0)
        val token = "FretMath-${safeL.roundToInt()}mm-Fret${safeFret}_${distFromNut.roundToInt()}mm-PythP5-NoMic"
        return StringFretCalculation(
            scaleLengthMm = safeL,
            fretNumber = safeFret,
            distanceFromNutMm = distFromNut,
            pythagoreanFifthFromBridgeMm = pythP5,
            pythagoreanFourthFromBridgeMm = pythP4,
            parityToken = token
        )
    }

    fun computePhase13ParityVector(): String = listOf(
        BaroqueOrnamentRealizerEngine.buildReport(0, 67).parityToken,
        SubtitleReadingSpeedGuardEngine.evaluateSubtitlePolicy(14, 2, 42, 1.5).parityToken,
        VoiceLeadingResolutionHintEngine.analyzeV7ToICadence().parityToken,
        BlogTocReadingTimeLinterEngine.buildAccessibleToc().parityToken,
        FreeTierCurriculumAlignEngine.verifyOutline().parityToken,
        PrintableKeySignatureBingoEngine.buildBingoBoard().parityToken,
        SplitOrientationTouchGuardEngine.evaluateLayoutPolicy(true, 48, true).parityToken,
        computeFretPosition(650.0, 12).parityToken
    ).joinToString("|")
}
