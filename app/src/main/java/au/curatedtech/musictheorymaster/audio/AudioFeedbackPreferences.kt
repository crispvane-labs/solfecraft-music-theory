package au.curatedtech.musictheorymaster.audio

data class AudioFeedbackPreferences(
    val soundEnabled: Boolean = true,
    val chimesEnabled: Boolean = true,
    val hapticsEnabled: Boolean = true,
) {
    val canPlayInstrument: Boolean
        get() = soundEnabled

    val canPlayFeedbackChime: Boolean
        get() = soundEnabled && chimesEnabled

    val canTriggerHaptics: Boolean
        get() = hapticsEnabled

    val summaryLabel: String
        get() = when {
            soundEnabled && chimesEnabled && hapticsEnabled -> "All On"
            !soundEnabled && !hapticsEnabled -> "Silent"
            else -> "Custom"
        }
}
