package au.curatedtech.musictheorymaster.model

/**
 * Phase 9 Feature 71 — Inclusive Dalcroze Seated Movement & Posture Rhythm Game.
 * Pure Kotlin (zero android.* or network imports).
 * Generates wheelchair/seated-accessible rhythmic movement cues with 15-minute ergonomic
 * stretch reminders, strictly stationary/parked safety gating, and zero camera/gyro sensors.
 */
enum class DalcrozePostureMode(val token: String, val label: String) {
    SEATED_SAFE("SeatedSafe", "Seated / Wheelchair-Accessible"),
    STANDING_CLASSROOM("StandingSafe", "Standing Classroom")
}

data class DalcrozeBeatCue(
    val beatNumber: Int,
    val actionLabel: String,
    val accessibilityNote: String,
    val midiPitch: Int
)

data class DalcrozeRoutinePlan(
    val postureMode: DalcrozePostureMode,
    val stretchReminderMin: Int,
    val stationarySafetyConfirmed: Boolean,
    val cues: List<DalcrozeBeatCue>,
    val auditionSequence: List<List<Int>>,
    val parityToken: String
)

object DalcrozeMovementPostureEngine {
    const val DEFAULT_STRETCH_INTERVAL_MIN = 15

    fun buildRoutine(
        postureMode: DalcrozePostureMode = DalcrozePostureMode.SEATED_SAFE,
        stretchReminderMin: Int = DEFAULT_STRETCH_INTERVAL_MIN,
        stationaryConfirmed: Boolean = true
    ): DalcrozeRoutinePlan {
        val clampedStretch = stretchReminderMin.coerceIn(10, 30)
        val cues = when (postureMode) {
            DalcrozePostureMode.SEATED_SAFE -> listOf(
                DalcrozeBeatCue(1, "Lap Tap (Downbeat)", "Gentle palm tap on lap or tray", 60),
                DalcrozeBeatCue(2, "Soft Clap", "Relaxed wrists, zero shoulder strain", 64),
                DalcrozeBeatCue(3, "Shoulder Roll", "Slow seated upper-body pulse", 67),
                DalcrozeBeatCue(4, "Open-Hand Breath", "Calm exhale and finger release", 72)
            )
            DalcrozePostureMode.STANDING_CLASSROOM -> listOf(
                DalcrozeBeatCue(1, "Heel Tap", "Stationary grounded beat in place", 60),
                DalcrozeBeatCue(2, "Soft Clap", "Chest-level relaxed clap", 64),
                DalcrozeBeatCue(3, "Side Sway", "Gentle balanced weight shift", 67),
                DalcrozeBeatCue(4, "Arms Lower & Rest", "Posture check and calm breath", 72)
            )
        }
        val inclusiveTag = if (stationaryConfirmed) "Inclusive" else "PausedUntilStationary"
        val token = "Dalcroze-${postureMode.token}-${cues.size}cues-Stretch${clampedStretch}m-$inclusiveTag"
        return DalcrozeRoutinePlan(
            postureMode = postureMode,
            stretchReminderMin = clampedStretch,
            stationarySafetyConfirmed = stationaryConfirmed,
            cues = cues,
            auditionSequence = cues.map { listOf(it.midiPitch) },
            parityToken = token
        )
    }

    fun parityToken(): String = buildRoutine().parityToken
}
