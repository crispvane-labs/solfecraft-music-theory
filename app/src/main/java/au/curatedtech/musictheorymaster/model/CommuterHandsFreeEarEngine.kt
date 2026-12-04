package au.curatedtech.musictheorymaster.model

/**
 * Pure-Kotlin Hands-Free "Pocket / Commuter" Listen-Only Ear Training Engine.
 * Orchestrates audio prompt -> configurable think pause -> local phonetic TTS reveal without mic/network.
 */

enum class CommuterMediaAction {
    TOGGLE_PLAY_PAUSE,
    REPLAY_PROMPT,
    NEXT_DRILL,
}

data class CommuterDrillCycle(
    val rootMidi: Int,
    val targetMidi: Int,
    val intervalSemitones: Int,
    val thinkPauseSec: Int,
    val spokenIntervalName: String,
    val ttsRevealScript: String,
    val parityToken: String,
)

object CommuterHandsFreeEarEngine {

    private val intervalNames = listOf(
        "perfect unison",
        "minor second",
        "major second",
        "minor third",
        "major third",
        "perfect fourth",
        "tritone",
        "perfect fifth",
        "minor sixth",
        "major sixth",
        "minor seventh",
        "major seventh",
        "perfect octave",
    )

    private val spokenPitchNames = listOf(
        "C", "C-sharp", "D", "E-flat", "E", "F", "F-sharp", "G", "A-flat", "A", "B-flat", "B",
    )

    fun intervalSpokenName(semitones: Int): String {
        val clamped = semitones.coerceIn(0, 12)
        return intervalNames[clamped]
    }

    fun spokenNoteLabel(midi: Int): String {
        val safeMidi = midi.coerceIn(21, 108)
        val pc = safeMidi % 12
        val octave = (safeMidi / 12) - 1
        return "${spokenPitchNames[pc]} $octave"
    }

    fun buildCommuterCycle(
        intervalSemitones: Int = 8,
        rootMidi: Int = 60,
        thinkPauseSec: Int = 4,
    ): CommuterDrillCycle {
        val safeInterval = intervalSemitones.coerceIn(0, 12)
        val safeRoot = rootMidi.coerceIn(36, 84)
        val target = (safeRoot + safeInterval).coerceAtMost(108)
        val safeThink = thinkPauseSec.coerceIn(1, 15)
        val name = intervalSpokenName(safeInterval)
        val script = "Answer: ascending $name, from ${spokenNoteLabel(safeRoot)} to ${spokenNoteLabel(target)}."
        return CommuterDrillCycle(
            rootMidi = safeRoot,
            targetMidi = target,
            intervalSemitones = safeInterval,
            thinkPauseSec = safeThink,
            spokenIntervalName = name,
            ttsRevealScript = script,
            parityToken = "Commuter-${safeThink}s-$name",
        )
    }

    fun mapHardwareKeyToAction(keyCodeName: String): CommuterMediaAction = when (keyCodeName.uppercase()) {
        "NEXT", "MEDIA_NEXT", "ARROW_RIGHT" -> CommuterMediaAction.NEXT_DRILL
        "PREVIOUS", "MEDIA_PREVIOUS", "ARROW_LEFT" -> CommuterMediaAction.REPLAY_PROMPT
        else -> CommuterMediaAction.TOGGLE_PLAY_PAUSE
    }
}
