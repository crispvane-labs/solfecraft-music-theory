package au.curatedtech.musictheorymaster.data

import au.curatedtech.musictheorymaster.model.MusicTheoryCatalog

object LearnerProfileSanitizer {

    const val MAX_LEARNER_NAME_LENGTH = 24
    const val MAX_SEARCH_QUERY_LENGTH = 64
    const val DEFAULT_LEARNER_NAME = "Musician"

    /**
     * Strips control/format/surrogate/private-use characters (including BiDi overrides and newlines),
     * collapses whitespace, and caps length at [MAX_LEARNER_NAME_LENGTH].
     */
    fun sanitizeLearnerName(raw: String): String {
        val cleaned = buildString {
            var lastWasSpace = false
            for (ch in raw) {
                val charType = Character.getType(ch)
                val isUnsafeControl = charType == Character.CONTROL.toInt() ||
                    charType == Character.FORMAT.toInt() ||
                    charType == Character.SURROGATE.toInt() ||
                    charType == Character.PRIVATE_USE.toInt() ||
                    charType == Character.UNASSIGNED.toInt()
                if (isUnsafeControl) {
                    continue
                }
                if (ch.isWhitespace()) {
                    if (isNotEmpty() && !lastWasSpace) {
                        append(' ')
                        lastWasSpace = true
                    }
                } else {
                    append(ch)
                    lastWasSpace = false
                }
            }
        }.trim()
        return cleaned.take(MAX_LEARNER_NAME_LENGTH).trimEnd()
    }

    /**
     * Sanitizes free-text search queries in ToolsScreen so oversized or control-char pastes are safe.
     */
    fun sanitizeSearchQuery(raw: String): String {
        val cleaned = raw.filterNot { ch ->
            val t = Character.getType(ch)
            t == Character.CONTROL.toInt() ||
                t == Character.FORMAT.toInt() ||
                t == Character.SURROGATE.toInt()
        }
        return cleaned.take(MAX_SEARCH_QUERY_LENGTH)
    }

    fun displayNameOrDefault(raw: String): String =
        sanitizeLearnerName(raw).ifEmpty { DEFAULT_LEARNER_NAME }

    fun initialsFor(raw: String): String {
        val name = displayNameOrDefault(raw)
        val words = name.split(' ').filter { it.isNotBlank() }
        return when {
            words.size >= 2 -> "${words[0].first().uppercaseChar()}${words[1].first().uppercaseChar()}"
            name.length >= 2 -> name.take(2).uppercase()
            else -> "${name.first().uppercaseChar()}M"
        }
    }

    fun dynamicGreetingSubtitle(
        progress: UserProgress,
        dueWeakSpotCount: Int = 0,
    ): String = when {
        !progress.soundEnabled ->
            "Audio muted — tap the speaker icon anytime to enable piano playback."
        dueWeakSpotCount > 0 ->
            "$dueWeakSpotCount weak ${if (dueWeakSpotCount == 1) "spot" else "spots"} ready for a 2-min tune-up."
        progress.xpLeftToday == 0 ->
            "Daily ${progress.dailyTargetXp} XP target complete! Keep the streak rolling."
        else -> {
            val activeTitle = MusicTheoryCatalog.lessonById(progress.activeLessonId).title
            "${progress.xpLeftToday} XP left today • Up next: $activeTitle"
        }
    }
}
