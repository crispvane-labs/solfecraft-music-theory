package au.curatedtech.musictheorymaster.model

/**
 * Pure-Kotlin Bluetooth & Audio Output Route Latency Calibration Engine.
 * Zero Android SDK imports; classifies routes, computes outlier-trimmed tap latency offsets,
 * mutes distracting delayed tap echoes on high-latency routes, and compensates tap timestamps.
 */

enum class AudioOutputRouteType(
    val shortCode: String,
    val displayName: String,
    val isBluetooth: Boolean,
    val defaultOffsetMs: Int,
) {
    WIRED_HEADSET("WIRED", "Wired Headset / Aux", false, 8),
    USB_AUDIO("USB", "USB-C DAC / Audio", false, 12),
    BUILT_IN_SPEAKER("SPK", "Built-In Speaker", false, 18),
    BLUETOOTH_LE_AUDIO("BTLE", "Bluetooth LE Audio", true, 55),
    BLUETOOTH_A2DP("BT", "Bluetooth A2DP", true, 145),
}

data class LatencyCalibrationResult(
    val route: AudioOutputRouteType,
    val calibratedOffsetMs: Int,
    val muteTapEcho: Boolean,
    val trimmedSampleCount: Int,
    val statusBanner: String,
    val parityToken: String,
)

object BluetoothAudioLatencyEngine {

    const val MIN_OFFSET_MS = 0
    const val MAX_OFFSET_MS = 450
    const val ECHO_MUTE_THRESHOLD_MS = 45

    fun computeTrimmedOffsetMs(tapDeltasMs: List<Int>): Int {
        if (tapDeltasMs.isEmpty()) return 0
        val clamped = tapDeltasMs.map { it.coerceIn(MIN_OFFSET_MS, MAX_OFFSET_MS) }.sorted()
        val window = if (clamped.size >= 4) clamped.subList(1, clamped.size - 1) else clamped
        return window.sum() / window.size
    }

    fun calibrateRoute(
        route: AudioOutputRouteType,
        tapDeltasMs: List<Int>,
    ): LatencyCalibrationResult {
        val offset = if (tapDeltasMs.isEmpty()) {
            route.defaultOffsetMs
        } else {
            computeTrimmedOffsetMs(tapDeltasMs)
        }
        val muteEcho = route.isBluetooth || offset >= ECHO_MUTE_THRESHOLD_MS
        val trimmedCount = if (tapDeltasMs.size >= 4) tapDeltasMs.size - 2 else tapDeltasMs.size
        val echoTag = if (muteEcho) "EchoMute" else "EchoLive"
        val banner = if (muteEcho) {
            "${route.displayName} • ${offset}ms offset • Tap echo muted to prevent double-hit drag"
        } else {
            "${route.displayName} • ${offset}ms offset • Live low-latency tap echo enabled"
        }
        return LatencyCalibrationResult(
            route = route,
            calibratedOffsetMs = offset,
            muteTapEcho = muteEcho,
            trimmedSampleCount = trimmedCount,
            statusBanner = banner,
            parityToken = "${route.shortCode}-${offset}ms-$echoTag",
        )
    }

    fun compensateTapOnsetMs(rawTapMs: Long, offsetMs: Int): Long =
        (rawTapMs - offsetMs.coerceIn(MIN_OFFSET_MS, MAX_OFFSET_MS)).coerceAtLeast(0L)
}
