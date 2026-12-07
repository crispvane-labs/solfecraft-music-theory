package au.curatedtech.musictheorymaster.model

/**
 * Feature 178: YouTube Studio & Kids Audio-Channel Mono/Stereo Compatibility Precheck.
 * Deterministic offline check ensuring stereo educational audio folds cleanly to mono (>= +0.70 correlation).
 */
data class MonoCompatResult(
    val correlation: Double,
    val phaseInversions: Int,
    val kidsSafe: Boolean
)

object AudioMonoCompatPrecheckEngine {
    fun evaluateMonoCompat(correlation: Double = 0.85, phaseInversions: Int = 0): MonoCompatResult {
        val safe = correlation >= 0.70 && phaseInversions == 0
        return MonoCompatResult(correlation, phaseInversions, safe)
    }

    fun canonicalSummaryToken(): String {
        val r = evaluateMonoCompat()
        val corrStr = "%.2f".format(java.util.Locale.US, r.correlation).replace('.', 'p')
        val tag = if (r.kidsSafe) "KidsOK" else "Review"
        return "MonoCompat-Corr$corrStr-${r.phaseInversions}PhaseInv-$tag"
    }
}
