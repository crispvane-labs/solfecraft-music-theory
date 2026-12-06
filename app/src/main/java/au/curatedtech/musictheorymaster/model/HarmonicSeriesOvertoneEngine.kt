package au.curatedtech.musictheorymaster.model

import kotlin.math.ln
import kotlin.math.roundToInt

/**
 * Feature 96: Zero-Mic Overtone Series & Harmonic-Ratio Ear Explorer (1:1 to 8:1 Pure Math).
 * Synthesizes exact harmonic multiples (f * n) from A2 (110 Hz) and computes cents deviation
 * from 12-TET under the WHO <= 75 dBA safe-listening cap with zero microphone permission.
 */
data class HarmonicPartial(
    val harmonicNumber: Int,
    val frequencyHz: Double,
    val centsFrom12Tet: Int
)

data class HarmonicSeriesExploration(
    val fundamentalLabel: String,
    val fundamentalHz: Double,
    val partials: List<HarmonicPartial>,
    val safeVolumeDba: Int,
    val parityToken: String
)

object HarmonicSeriesOvertoneEngine {
    const val EXPECTED_PHASE12_PARITY: String =
        "BreathPhrase-PD1567-4bars-2Breath-NonMed-NoMic|" +
            "AudioDesc-WCAG125-3cues-150WPM-14LUFS-KidsOK|" +
            "HandSpan-Child7st-RevoiceOK-0Strain-NonMed|" +
            "BlogFAQ-WCAG22AA-3QA-ClampSans-APA7Note1-AdsOK|" +
            "MTM_QUIZ_VERIFY_V1-FreeOnly-1Key3Dist-0Halluc-PII0|" +
            "DominoSVG-A4-12tiles-InkSave-RFC6962OK|" +
            "CalmDisplay-WCAG233-AAA7to1-0Anim-EInkDeXOK|" +
            "HarmSeries-A2_110Hz-H1to8-H7m31c-Safe75dB-NoMic"

    fun exploreSeries(
        fundamentalLabel: String = "A2",
        fundamentalHz: Double = 110.0,
        maxHarmonic: Int = 8,
        safeVolumeDba: Int = 75
    ): HarmonicSeriesExploration {
        val safeF0 = fundamentalHz.coerceIn(55.0, 440.0)
        val count = maxHarmonic.coerceIn(2, 8)
        val vol = safeVolumeDba.coerceIn(60, 75)
        val partials = (1..count).map { n ->
            val hz = safeF0 * n
            val exactSemitones = 12.0 * (ln(n.toDouble()) / ln(2.0))
            val nearestSemitone = exactSemitones.roundToInt()
            val centsOffset = ((exactSemitones - nearestSemitone) * 100.0).roundToInt()
            HarmonicPartial(
                harmonicNumber = n,
                frequencyHz = hz,
                centsFrom12Tet = centsOffset
            )
        }
        val h7Cents = partials.find { it.harmonicNumber == 7 }?.centsFrom12Tet ?: -31
        val h7Tag = if (h7Cents < 0) "H7m${-h7Cents}c" else "H7p${h7Cents}c"
        val token = "HarmSeries-${fundamentalLabel}_${safeF0.roundToInt()}Hz-H1to$count-$h7Tag-Safe${vol}dB-NoMic"
        return HarmonicSeriesExploration(
            fundamentalLabel = fundamentalLabel,
            fundamentalHz = safeF0,
            partials = partials,
            safeVolumeDba = vol,
            parityToken = token
        )
    }

    fun computePhase12ParityVector(): String = listOf(
        ChoralePhraseBreathingEngine.buildPlan(0).parityToken,
        AudioDescriptionScriptEngine.buildScript(150, 14, true).parityToken,
        HandSpanVoicingErgonomicsEngine.evaluateVoicing(listOf(60, 64, 67, 72), 7, "Child7st").parityToken,
        BlogFaqLinkLinterEngine.auditAndRenderFaq().parityToken,
        FreeTierQuizDistractorVerifierEngine.verifyQuizItem().parityToken,
        PrintableDominoesCutoutEngine.buildDominoSheet().parityToken,
        ReducedMotionEinkDisplayEngine.evaluateDisplayProfile(7.0, 0, true, true).parityToken,
        exploreSeries("A2", 110.0, 8, 75).parityToken
    ).joinToString("|")
}
