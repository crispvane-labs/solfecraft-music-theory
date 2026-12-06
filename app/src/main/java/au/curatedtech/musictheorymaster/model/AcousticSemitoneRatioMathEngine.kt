package au.curatedtech.musictheorymaster.model

import java.util.Locale
import kotlin.math.pow
import kotlin.math.roundToInt

/**
 * Feature 152: Zero-Mic Acoustic Semitone-Ratio & 12-TET Twelfth-Root Math Lab (2^(1/12)).
 * Computes the exact equal-temperament semitone factor (1.0595) and next semitone frequency
 * (A4 440.00 Hz -> A#4 466.16 Hz) with pure math and zero microphone access.
 * Also defines the canonical Phase 19 6-runtime parity vector.
 */
data class SemitoneRatioCalculation(
    val baseHz: Double,
    val semitoneFactor: Double,
    val nextSemitoneHz: Double,
    val parityToken: String
)

object AcousticSemitoneRatioMathEngine {
    const val EXPECTED_PHASE19_PARITY: String =
        "TupletLab-3in2_0p67x-5in4_0p80x-NoMic|ThumbGuard-1280x720-4p5to1-Text20pct-KidsOK|PedalLab-CMaj-TonicC_DomG-4chords-Offline|BlogLink-WCAG244-0Generic-NoOpener-APA7Note1-AdsOK|MTM_ENCOURAGE_V1-FreeOnly-GrowthOK-0Shame-PII0|TempoDeckSVG-A4-8cards-InkSave-RFC6962OK|HelpGuard-WCAG326-ConsistentPos-Offline0Net-NeutralUI|TetRatio-2pow1_12-1p0595-A440_As466-NoMic"

    fun computeSemitoneStep(baseHz: Double = 440.0): SemitoneRatioCalculation {
        val safeBase = baseHz.coerceIn(55.0, 2000.0)
        val rawFactor = 2.0.pow(1.0 / 12.0)
        val factorRounded = kotlin.math.round(rawFactor * 10000.0) / 10000.0
        val nextHz = kotlin.math.round((safeBase * rawFactor) * 100.0) / 100.0
        val factorStr = String.format(Locale.US, "%.4f", factorRounded).replace('.', 'p')
        val token = "TetRatio-2pow1_12-$factorStr-A${safeBase.roundToInt()}_As${nextHz.roundToInt()}-NoMic"
        return SemitoneRatioCalculation(
            baseHz = safeBase,
            semitoneFactor = factorRounded,
            nextSemitoneHz = nextHz,
            parityToken = token
        )
    }

    fun computePhase19ParityVector(): String {
        val f145 = TupletRatioTrainerEngine.buildTripletAndQuintupletLab().parityToken
        val f146 = ThumbnailContrastCoverageEngine.evaluateThumbnail(1280, 720, 4.5, 20, true).parityToken
        val f147 = PedalPointBassLabEngine.buildCMajorPedalLab().parityToken
        val f148 = BlogLinkPurposeVerifierEngine.buildAndAuditLinks().parityToken
        val f149 = FreeTierEncouragementVerifierEngine.verifyEncouragement().parityToken
        val f150 = PrintableTempoReferenceDeckEngine.buildTempoDeckSheet().parityToken
        val f151 = ConsistentHelpGuardEngine.evaluateHelpPolicy(true, true, true).parityToken
        val f152 = computeSemitoneStep(440.0).parityToken
        return listOf(f145, f146, f147, f148, f149, f150, f151, f152).joinToString("|")
    }
}
