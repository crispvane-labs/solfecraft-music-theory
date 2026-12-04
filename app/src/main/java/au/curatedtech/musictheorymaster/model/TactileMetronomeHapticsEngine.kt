package au.curatedtech.musictheorymaster.model

/**
 * Pure-Kotlin Silent Tactile Metronome, Polyrhythm & Pitch-Lock Haptics Engine.
 * Generates deterministic subdivision pulse timelines and sensory-calm haptic intensity profiles.
 */

enum class TactilePulseKind {
    NONE,
    DOWNBEAT_BOTH,
    PRIMARY_PULSE,
    SECONDARY_PULSE,
}

data class TactilePulseStep(
    val stepIndex: Int,
    val kind: TactilePulseKind,
    val amplitude: Int,
)

data class TactilePolyrhythmSchedule(
    val primaryPulses: Int,
    val secondaryPulses: Int,
    val cycleSteps: Int,
    val silentAudioMode: Boolean,
    val steps: List<TactilePulseStep>,
    val activeStepIndices: List<Int>,
    val parityToken: String,
)

object TactileMetronomeHapticsEngine {

    fun buildPolyrhythmSchedule(
        primaryPulses: Int = 3,
        secondaryPulses: Int = 2,
        cycleSteps: Int = 6,
        silentAudioMode: Boolean = true,
        sensoryCalm: Boolean = false,
    ): TactilePolyrhythmSchedule {
        val p1 = primaryPulses.coerceIn(1, 12)
        val p2 = secondaryPulses.coerceIn(1, 12)
        val stepsCount = cycleSteps.coerceIn(2, 48)
        val stride1 = (stepsCount / p1).coerceAtLeast(1)
        val stride2 = (stepsCount / p2).coerceAtLeast(1)
        val scale = if (sensoryCalm) 65 else 100

        val steps = (0 until stepsCount).map { idx ->
            val hit1 = idx % stride1 == 0
            val hit2 = idx % stride2 == 0
            val kind = when {
                hit1 && hit2 -> TactilePulseKind.DOWNBEAT_BOTH
                hit1 -> TactilePulseKind.PRIMARY_PULSE
                hit2 -> TactilePulseKind.SECONDARY_PULSE
                else -> TactilePulseKind.NONE
            }
            val baseAmp = when (kind) {
                TactilePulseKind.DOWNBEAT_BOTH -> 240
                TactilePulseKind.PRIMARY_PULSE -> 175
                TactilePulseKind.SECONDARY_PULSE -> 125
                TactilePulseKind.NONE -> 0
            }
            TactilePulseStep(
                stepIndex = idx,
                kind = kind,
                amplitude = (baseAmp * scale) / 100,
            )
        }
        val active = steps.filter { it.kind != TactilePulseKind.NONE }.map { it.stepIndex }
        val modeTag = if (silentAudioMode) "HapticSilent" else "HapticHybrid"
        return TactilePolyrhythmSchedule(
            primaryPulses = p1,
            secondaryPulses = p2,
            cycleSteps = stepsCount,
            silentAudioMode = silentAudioMode,
            steps = steps,
            activeStepIndices = active,
            parityToken = "${p1}x${p2}-${active.joinToString(",")}-$modeTag",
        )
    }

    fun pitchLockCue(centError: Int, toleranceCents: Int = 6): String {
        val absErr = if (centError < 0) -centError else centError
        return when {
            absErr <= toleranceCents -> "PITCH_LOCKED_CONFIRM"
            centError > 0 -> "SHARP_TICK_HIGH"
            else -> "FLAT_TICK_LOW"
        }
    }
}
