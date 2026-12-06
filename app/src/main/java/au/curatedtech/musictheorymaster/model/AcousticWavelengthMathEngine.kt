package au.curatedtech.musictheorymaster.model

import java.util.Locale
import kotlin.math.roundToInt

/**
 * Feature 136: Zero-Mic Acoustic Wavelength & Speed-of-Sound Math Lab (lambda = v / f).
 * Computes air acoustic wavelength at 20 C (v = 343 m/s) with pure math and zero microphone access.
 * Also defines the canonical Phase 17 6-runtime parity vector.
 */
data class AcousticWavelengthCalculation(
    val frequencyHz: Double,
    val speedOfSoundMs: Double,
    val wavelengthMeters: Double,
    val parityToken: String
)

object AcousticWavelengthMathEngine {
    const val SPEED_OF_SOUND_20C_MS: Double = 343.0

    const val EXPECTED_PHASE17_PARITY: String =
        "Hemiola-3vs2-6eighths-BarSpan2-NoMic|CaptionSafe-4p5to1-Margin5pct-2Lines-KidsOK|CadenceLab-CMaj-5types-PAC_IAC_HC_DC_PC-Offline|BlogTable-WCAG131-ScopeCaption-ScrollX-APA7Note1-AdsOK|MTM_NOTE_SAFE_V1-FreeOnly-0Names-0Paths-PII0|SolfegeLadderSVG-A4-8strips-InkSave-RFC6962OK|TargetSize-WCAG258-48dpMin-Gap8dp-NeutralUI|WaveLenMath-A440Hz-0p78m-343ms-NoMic"

    fun computeWavelength(
        frequencyHz: Double = 440.0,
        noteLabel: String = "A",
        speedOfSoundMs: Double = SPEED_OF_SOUND_20C_MS
    ): AcousticWavelengthCalculation {
        val safeF = frequencyHz.coerceIn(55.0, 2000.0)
        val lambdaM = kotlin.math.round((speedOfSoundMs / safeF) * 100.0) / 100.0
        val lambdaStr = String.format(Locale.US, "%.2f", lambdaM).replace('.', 'p')
        val token = "WaveLenMath-$noteLabel${safeF.roundToInt()}Hz-${lambdaStr}m-${speedOfSoundMs.roundToInt()}ms-NoMic"
        return AcousticWavelengthCalculation(
            frequencyHz = safeF,
            speedOfSoundMs = speedOfSoundMs,
            wavelengthMeters = lambdaM,
            parityToken = token
        )
    }

    fun computePhase17ParityVector(): String {
        val f129 = HemiolaCrossRhythmEngine.buildThreeAgainstTwoHemiola().parityToken
        val f130 = CaptionContrastMarginEngine.evaluateCaptionStyle(4.5, 5, 2, true).parityToken
        val f131 = CadenceTypeLabEngine.buildCMajorCadenceLab().parityToken
        val f132 = BlogSemanticTableVerifierEngine.buildAndAuditTable().parityToken
        val f133 = FreeTierPracticeNoteSafeEngine.verifyPracticeNote().parityToken
        val f134 = PrintableSolfegeLadderEngine.buildLadderSheet().parityToken
        val f135 = TargetSizeSpacingGuardEngine.evaluateTargets(48, 8, true).parityToken
        val f136 = computeWavelength(440.0, "A", 343.0).parityToken
        return listOf(f129, f130, f131, f132, f133, f134, f135, f136).joinToString("|")
    }
}
