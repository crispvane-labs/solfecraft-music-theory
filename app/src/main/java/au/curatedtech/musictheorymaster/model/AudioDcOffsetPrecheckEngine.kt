package au.curatedtech.musictheorymaster.model

import kotlin.math.abs

/**
 * Feature 202: YouTube Studio & Kids Audio-Sample-Peak & DC-Offset Precheck.
 * Deterministic offline check verifying 0.00 DC offset, -1.0 dBTP ceiling, and 48 kHz sample rate.
 */
data class AudioDcOffsetResult(
    val dcOffset: Double,
    val truePeakDbtp: Double,
    val sampleRateKhz: Int,
    val kidsSafe: Boolean
)

object AudioDcOffsetPrecheckEngine {
    fun evaluateMaster(
        dcOffset: Double = 0.00,
        truePeakDbtp: Double = -1.0,
        sampleRateKhz: Int = 48
    ): AudioDcOffsetResult {
        val safe = abs(dcOffset) <= 0.005 && truePeakDbtp <= -1.0 && sampleRateKhz >= 48
        return AudioDcOffsetResult(dcOffset, truePeakDbtp, sampleRateKhz, safe)
    }

    fun canonicalSummaryToken(): String {
        val r = evaluateMaster()
        val dcStr = "%.2f".format(java.util.Locale.US, abs(r.dcOffset)).replace('.', 'p')
        val tpStr = "m" + "%.1f".format(java.util.Locale.US, abs(r.truePeakDbtp)).replace('.', 'p')
        val tag = if (r.kidsSafe) "KidsOK" else "Review"
        return "DcOffset-$dcStr-${tpStr}dBTP-${r.sampleRateKhz}kHz-$tag"
    }
}
