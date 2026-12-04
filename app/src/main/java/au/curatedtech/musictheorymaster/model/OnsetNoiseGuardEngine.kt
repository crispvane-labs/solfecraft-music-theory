package au.curatedtech.musictheorymaster.model

/**
 * Pure-Kotlin Rhythm Clap/Tap Onset Detector with Bluetooth Delay & Room-Noise Guard.
 * Detects refractory-gated amplitude peaks and recommends zero-lag Touch/MIDI fallback under high noise or BT delay.
 */

data class OnsetGuardAnalysis(
    val detectedOnsetIndices: List<Int>,
    val hitCount: Int,
    val snrDb: Int,
    val bluetoothOffsetMs: Int,
    val recommendTouchOrMidiGuard: Boolean,
    val guardMessage: String,
    val parityToken: String,
)

object OnsetNoiseGuardEngine {

    const val MIN_CLEAN_SNR_DB = 12
    const val BT_GUARD_OFFSET_MS = 45

    fun analyzeEnvelope(
        envelopeFrames: List<Int> = listOf(8, 9, 85, 12, 10, 92, 11, 88),
        threshold: Int = 40,
        minGapFrames: Int = 2,
        bluetoothOffsetMs: Int = 145,
        snrDb: Int = 9,
    ): OnsetGuardAnalysis {
        val gap = minGapFrames.coerceAtLeast(1)
        val hits = mutableListOf<Int>()
        var lastHit = -gap - 1
        for (idx in envelopeFrames.indices) {
            if (envelopeFrames[idx] >= threshold && idx - lastHit >= gap) {
                hits.add(idx)
                lastHit = idx
            }
        }
        val guardNeeded = bluetoothOffsetMs >= BT_GUARD_OFFSET_MS || snrDb < MIN_CLEAN_SNR_DB
        val guardTag = if (guardNeeded) "GuardTouchMidi" else "AcousticClear"
        val msg = if (guardNeeded) {
            "High room noise (${snrDb}dB SNR) or Bluetooth delay (${bluetoothOffsetMs}ms) — switched to zero-lag Touch/MIDI input"
        } else {
            "Clean acoustic envelope (${snrDb}dB SNR, ${bluetoothOffsetMs}ms route) — ${hits.size} crisp onsets detected"
        }
        return OnsetGuardAnalysis(
            detectedOnsetIndices = hits,
            hitCount = hits.size,
            snrDb = snrDb,
            bluetoothOffsetMs = bluetoothOffsetMs,
            recommendTouchOrMidiGuard = guardNeeded,
            guardMessage = msg,
            parityToken = "Onset-${hits.size}hits-$guardTag",
        )
    }
}
