package au.curatedtech.musictheorymaster.model

/**
 * Pure-Kotlin Wake-Safe Practice Session Controller for Long Tanpura Drones & Metronomes.
 * Computes drift-free elapsed beats from monotonic elapsed milliseconds and enforces battery-safe caps.
 */

data class WakeSafeSessionSnapshot(
    val keepScreenOnActive: Boolean,
    val capMinutes: Int,
    val elapsedBeats: Long,
    val autoStopReached: Boolean,
    val summaryLine: String,
    val parityToken: String,
)

object WakeSafePracticeSessionEngine {

    const val MIN_CAP_MINUTES = 5
    const val MAX_CAP_MINUTES = 120

    fun evaluateSession(
        active: Boolean,
        elapsedMs: Long,
        bpm: Int,
        capMinutes: Int = 45,
    ): WakeSafeSessionSnapshot {
        val safeCap = capMinutes.coerceIn(MIN_CAP_MINUTES, MAX_CAP_MINUTES)
        val safeBpm = bpm.coerceIn(20, 300)
        val safeElapsed = elapsedMs.coerceAtLeast(0L)
        val capMs = safeCap.toLong() * 60_000L
        val cappedElapsed = safeElapsed.coerceAtMost(capMs)
        val autoStopped = safeElapsed >= capMs
        val keepAwake = active && !autoStopped
        val beats = (cappedElapsed * safeBpm.toLong()) / 60_000L
        val status = if (keepAwake) {
            "Wake-safe guard ON • Cap ${safeCap}m • $beats beats tracked"
        } else if (autoStopped) {
            "Battery cap (${safeCap}m) reached • Screen wake released"
        } else {
            "Standby • Cap ${safeCap}m • Zero background service permissions"
        }
        return WakeSafeSessionSnapshot(
            keepScreenOnActive = keepAwake,
            capMinutes = safeCap,
            elapsedBeats = beats,
            autoStopReached = autoStopped,
            summaryLine = status,
            parityToken = "Wake${safeCap}m-${beats}b",
        )
    }
}
