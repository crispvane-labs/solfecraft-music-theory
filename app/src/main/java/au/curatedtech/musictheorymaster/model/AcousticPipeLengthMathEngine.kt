package au.curatedtech.musictheorymaster.model

import kotlin.math.roundToInt

/**
 * Feature 112: Zero-Mic Acoustic Pipe-Length & Organ-Rank Wavelength Calculator.
 * Computes open-pipe (L = c / 2f) and stopped-pipe (L = c / 4f) resonant lengths at 20°C
 * (c = 343 m/s) with pure-tone audition and zero microphone or sensor permissions.
 */
data class PipeLengthCalculation(
    val frequencyHz: Double,
    val openPipeMm: Double,
    val stoppedPipeMm: Double,
    val parityToken: String
)

object AcousticPipeLengthMathEngine {
    const val SPEED_OF_SOUND_M_PER_S: Double = 343.0

    const val EXPECTED_PHASE14_PARITY: String =
        "MetricMod-120to160BPM-4to3-NoMic|" +
            "LoudGuard-14LUFS-m1p0dBTP-Fade50ms-KidsOK|" +
            "ModalSwap-CMaj-4borrow-iv_bVI_bVII-Offline|" +
            "BlogAlt-WCAG111-AltOK-CLS0-APA7Note1-AdsOK|" +
            "MTM_MASTERY_V1-FreeOnly-85pct-4tier-PII0|" +
            "LedgerSVG-A4-8strips-InkSave-RFC6962OK|" +
            "ScaleGuard-WCAG144-200pct-Focus2px-NeutralUI|" +
            "PipeMath-A440Hz-Open390mm-Stop195mm-NoMic"

    fun computePipeLengths(
        frequencyHz: Double = 440.0,
        noteLabel: String = "A"
    ): PipeLengthCalculation {
        val safeF = frequencyHz.coerceIn(55.0, 2000.0)
        val openMm = (SPEED_OF_SOUND_M_PER_S / (2.0 * safeF)) * 1000.0
        val stopMm = (SPEED_OF_SOUND_M_PER_S / (4.0 * safeF)) * 1000.0
        val token = "PipeMath-${noteLabel}${safeF.roundToInt()}Hz-Open${openMm.roundToInt()}mm-Stop${stopMm.roundToInt()}mm-NoMic"
        return PipeLengthCalculation(
            frequencyHz = safeF,
            openPipeMm = openMm,
            stoppedPipeMm = stopMm,
            parityToken = token
        )
    }

    fun computePhase14ParityVector(): String = listOf(
        MetricModulationConverterEngine.computeModulation(120, 4, 3).parityToken,
        LoudnessTruePeakGuardEngine.evaluateMaster(14, -1.0, 50).parityToken,
        ModalInterchangeExplorerEngine.exploreCMajorBorrowed().parityToken,
        BlogImageAltApa7VerifierEngine.auditFigure().parityToken,
        FreeTierMasteryVerifierEngine.verifyMasteryPlan().parityToken,
        PrintableLedgerLineStripsEngine.buildLedgerSheet().parityToken,
        TextScaleFocusRingGuardEngine.evaluateProfile(200, 2, true).parityToken,
        computePipeLengths(440.0, "A").parityToken
    ).joinToString("|")
}
