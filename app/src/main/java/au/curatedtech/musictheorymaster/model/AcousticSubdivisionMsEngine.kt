package au.curatedtech.musictheorymaster.model

import kotlin.math.roundToInt

/**
 * Feature 192: Zero-Mic Acoustic Beat-Subdivision Millisecond Lab & Phase 24 Parity Aggregator.
 * Pure-math 120 BPM subdivision timing (Quarter = 500 ms, Eighth = 250 ms, Sixteenth = 125 ms).
 */
object AcousticSubdivisionMsEngine {
    const val EXPECTED_PHASE24_PARITY: String =
        "PolyGrid-3vs2_LCM6-4vs3_LCM12-NoMic|" +
            "EndFade-2sOut-0LoudJump-16x9Safe-KidsOK|" +
            "PentaBlues-CMaj5-AMinBlues6_b5Eb-Offline|" +
            "BlogFig-WCAG22AA-LazyDims-APA7Note1-AdsOK|" +
            "MTM_EARSET_V1-FreeOnly-4IntSet-0PII|" +
            "RhythmRestSVG-A4-8cards-InkSave-RFC6962OK|" +
            "TitleGuard-WCAG242-UniqueTitle-0EmptyH-NeutralUI|" +
            "SubdivMs-120BPM-Q500-E250-S125-NoMic"

    fun subdivisionMs(bpm: Int, divisionsPerBeat: Int): Int =
        (60000.0 / bpm.toDouble() / divisionsPerBeat.toDouble()).roundToInt()

    fun canonicalSummaryToken(): String {
        val q = subdivisionMs(120, 1)
        val e = subdivisionMs(120, 2)
        val s = subdivisionMs(120, 4)
        return "SubdivMs-120BPM-Q$q-E$e-S$s-NoMic"
    }

    fun computePhase24ParityVector(): String = listOf(
        PolyrhythmGridTrainerEngine.canonicalSummaryToken(),
        EndCardFadePrecheckEngine.canonicalSummaryToken(),
        PentatonicBluesLabEngine.canonicalSummaryToken(),
        BlogFigureLazyVerifierEngine.canonicalSummaryToken(),
        FreeTierEarIntervalSetEngine.canonicalSummaryToken(),
        PrintableRhythmRestDeckEngine.canonicalSummaryToken(),
        PageTitleHeadingGuardEngine.canonicalSummaryToken(),
        canonicalSummaryToken()
    ).joinToString("|")
}
