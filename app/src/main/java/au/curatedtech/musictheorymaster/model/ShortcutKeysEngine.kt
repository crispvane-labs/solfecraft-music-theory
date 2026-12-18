package au.curatedtech.musictheorymaster.model

import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.isAltPressed
import androidx.compose.ui.input.key.isCtrlPressed
import androidx.compose.ui.input.key.isShiftPressed
import androidx.compose.ui.input.key.key

enum class ShortcutArea(val label: String) {
    AUDIO("Audio"),
    HELP("Help"),
    LESSON("Lesson"),
    NAVIGATION("Navigation"),
    SETTINGS("Settings"),
    TOOLS("Tools"),
}

enum class ShortcutAction(
    val id: String,
    val label: String,
    val area: ShortcutArea,
    val description: String,
) {
    ANALYSIS_LAB(
        id = "analysis_lab",
        label = "Analysis Lab",
        area = ShortcutArea.LESSON,
        description = "Open the Functional Harmony & Analysis Lab on the Lesson tab",
    ),
    CIRCLE_OF_FIFTHS(
        id = "circle_of_fifths",
        label = "Circle of Fifths",
        area = ShortcutArea.TOOLS,
        description = "Jump to the Interactive Circle of Fifths Wheel on the Tools tab",
    ),
    CONCERT_A4_TONE(
        id = "concert_a4_tone",
        label = "Concert A4 Reference Tone",
        area = ShortcutArea.AUDIO,
        description = "Audition the calibrated Concert A4 tuning reference pitch",
    ),
    CUSTOM_DECKS(
        id = "custom_decks",
        label = "Custom Study Decks",
        area = ShortcutArea.LESSON,
        description = "Open your offline Custom Study Decks on the Lesson tab",
    ),
    DIATONIC_CHORDS(
        id = "diatonic_chords",
        label = "Diatonic Triads & 7th Chords",
        area = ShortcutArea.TOOLS,
        description = "Jump to the Diatonic Triads & 7th Chords Grid on the Tools tab",
    ),
    GUIDED_LESSONS(
        id = "guided_lessons",
        label = "Guided Lessons",
        area = ShortcutArea.LESSON,
        description = "Open Guided Music Theory Lessons on the Lesson tab",
    ),
    HARMONY_TAB(
        id = "harmony_tab",
        label = "Harmony Tab",
        area = ShortcutArea.NAVIGATION,
        description = "Switch to the Harmony & Ear Training tab",
    ),
    HELP_SHORTCUT_KEYS(
        id = "help_shortcut_keys",
        label = "Help: Shortcut Keys Guide",
        area = ShortcutArea.HELP,
        description = "Open the alphabetical Shortcut Keys guide in the Help menu",
    ),
    KEY_SIGNATURE_DRILL(
        id = "key_signature_drill",
        label = "Key Signature Drill",
        area = ShortcutArea.LESSON,
        description = "Launch the Key Signature identification drill",
    ),
    LESSON_TAB(
        id = "lesson_tab",
        label = "Lesson Tab",
        area = ShortcutArea.NAVIGATION,
        description = "Switch to the Lesson tab",
    ),
    MASTER_SEARCH_TAB(
        id = "master_search_tab",
        label = "Master Search Tab",
        area = ShortcutArea.NAVIGATION,
        description = "Switch to the Search tab and Pinned Features workspace",
    ),
    METRONOME_TOGGLE(
        id = "metronome_toggle",
        label = "Metronome: Start / Stop",
        area = ShortcutArea.AUDIO,
        description = "Start or stop the offline precision metronome",
    ),
    METRONOME_TAP_TEMPO(
        id = "metronome_tap_tempo",
        label = "Metronome: Tap Tempo",
        area = ShortcutArea.AUDIO,
        description = "Register a Tap Tempo beat for the metronome",
    ),
    MOCK_EXAM(
        id = "mock_exam",
        label = "Mock Exam",
        area = ShortcutArea.LESSON,
        description = "Open the timed graded Music Theory Mock Exam",
    ),
    PATH_TAB(
        id = "path_tab",
        label = "Path Tab",
        area = ShortcutArea.NAVIGATION,
        description = "Switch to the Path & Daily Progress tab",
    ),
    RHYTHM_DRILL(
        id = "rhythm_drill",
        label = "Rhythm Sight-Reading Drill",
        area = ShortcutArea.LESSON,
        description = "Launch the Rhythm Sight-Reading Drill on the Lesson tab",
    ),
    SATB_LAB(
        id = "satb_lab",
        label = "SATB Counterpoint Lab",
        area = ShortcutArea.LESSON,
        description = "Open the 4-voice SATB Counterpoint Checker on the Lesson tab",
    ),
    SETTINGS_SHORTCUT_KEYS(
        id = "settings_shortcut_keys",
        label = "Settings: Shortcut Keys",
        area = ShortcutArea.SETTINGS,
        description = "Jump directly to the Shortcut Keys customizer in Settings",
    ),
    SOUND_MUTE_TOGGLE(
        id = "sound_mute_toggle",
        label = "Sound & Audio: Mute / Unmute",
        area = ShortcutArea.AUDIO,
        description = "Toggle in-app audio synthesis on or off",
    ),
    SPEED_READER(
        id = "speed_reader",
        label = "Speed Note Reader",
        area = ShortcutArea.LESSON,
        description = "Launch the timed Speed Note Reader sight-reading sprint",
    ),
    STOP_ALL_AUDIO(
        id = "stop_all_audio",
        label = "Stop All Active Audio",
        area = ShortcutArea.AUDIO,
        description = "Immediately stop active Tonic Drone and Metronome playback",
    ),
    TONIC_DRONE_TOGGLE(
        id = "tonic_drone_toggle",
        label = "Tonic Drone: Start / Stop",
        area = ShortcutArea.AUDIO,
        description = "Start or stop the functional Tonic Drone",
    ),
    TOOLS_SETTINGS_TAB(
        id = "tools_settings_tab",
        label = "Tools & Settings Tab",
        area = ShortcutArea.NAVIGATION,
        description = "Switch to the Tools & Settings tab",
    ),
    WEAK_SPOT_REVIEW(
        id = "weak_spot_review",
        label = "Weak Spot Review",
        area = ShortcutArea.LESSON,
        description = "Open SM-2 spaced-repetition Weak Spot Review",
    );

    companion object {
        val alphabetical: List<ShortcutAction> by lazy {
            entries.sortedBy { it.label.lowercase() }
        }

        private val byId: Map<String, ShortcutAction> by lazy {
            entries.associateBy { it.id }
        }

        fun fromId(raw: String?): ShortcutAction? =
            raw?.trim()?.let(byId::get)
    }
}

object ShortcutKeysEngine {
    /**
     * Vanilla installation / first start-up default:
     * NO shortcut keys are assigned to any element/function of the app.
     */
    val DEFAULT_BINDINGS: Map<String, String> = emptyMap()

    const val UNASSIGNED_LABEL = "Unassigned"
    private const val MAX_BINDING_LENGTH = 32

    private val ALLOWED_BASE_KEYS: Set<String> = buildSet {
        ('A'..'Z').forEach { add(it.toString()) }
        ('0'..'9').forEach { add(it.toString()) }
        (1..12).forEach { add("F$it") }
        addAll(listOf("Space", "Esc", "Enter", "Tab", "Up", "Down", "Left", "Right"))
    }

    val quickPickPresets: List<String> = listOf(
        "Alt+1", "Alt+2", "Alt+3", "Alt+4", "Alt+5",
        "Ctrl+K", "Ctrl+M", "Ctrl+D", "Ctrl+H", "Ctrl+/",
        "Esc", "Space", "M", "D", "T", "S", "F1",
    ).filter { normalizeCombo(it) != null }

    fun normalizeCombo(raw: String?): String? {
        if (raw.isNullOrBlank() || raw.length > MAX_BINDING_LENGTH) return null
        val tokens = raw.split('+').map { it.trim() }.filter { it.isNotEmpty() }
        if (tokens.isEmpty() || tokens.size > 4) return null

        var ctrl = false
        var alt = false
        var shift = false
        var baseKey: String? = null

        for (token in tokens) {
            when (token.lowercase()) {
                "ctrl", "control" -> ctrl = true
                "alt", "option", "opt" -> alt = true
                "shift" -> shift = true
                else -> {
                    if (baseKey != null) return null
                    baseKey = normalizeBaseKey(token) ?: return null
                }
            }
        }

        val finalBase = baseKey ?: return null
        val parts = ArrayList<String>(4)
        if (ctrl) parts += "Ctrl"
        if (alt) parts += "Alt"
        if (shift) parts += "Shift"
        parts += finalBase
        return parts.joinToString("+")
    }

    private fun normalizeBaseKey(raw: String): String? {
        val lower = raw.trim().lowercase()
        val canonical = when (lower) {
            "esc", "escape" -> "Esc"
            "space", "spacebar" -> "Space"
            "enter", "return" -> "Enter"
            "tab" -> "Tab"
            "up", "arrowup" -> "Up"
            "down", "arrowdown" -> "Down"
            "left", "arrowleft" -> "Left"
            "right", "arrowright" -> "Right"
            else -> raw.trim().uppercase()
        }
        return if (canonical in ALLOWED_BASE_KEYS) canonical else null
    }

    fun sanitizeBindings(raw: Map<String, String>): Map<String, String> {
        if (raw.isEmpty()) return emptyMap()
        val clean = LinkedHashMap<String, String>()
        val usedCombos = HashSet<String>()
        for (action in ShortcutAction.alphabetical) {
            val normalized = normalizeCombo(raw[action.id]) ?: continue
            if (usedCombos.add(normalized)) {
                clean[action.id] = normalized
            }
        }
        return clean
    }

    fun assignBinding(
        current: Map<String, String>,
        actionId: String,
        rawCombo: String?,
    ): Map<String, String> {
        val action = ShortcutAction.fromId(actionId) ?: return current
        val next = LinkedHashMap(sanitizeBindings(current))
        if (rawCombo.isNullOrBlank()) {
            next.remove(action.id)
            return next
        }
        val normalized = normalizeCombo(rawCombo) ?: return next
        // Ensure one-to-one uniqueness: remove any other action holding this exact combo
        val conflictingKey = next.entries.firstOrNull { it.key != action.id && it.value == normalized }?.key
        if (conflictingKey != null) {
            next.remove(conflictingKey)
        }
        next[action.id] = normalized
        return next
    }

    fun findConflict(
        current: Map<String, String>,
        actionId: String,
        rawCombo: String?,
    ): ShortcutAction? {
        val normalized = normalizeCombo(rawCombo) ?: return null
        val conflictId = current.entries.firstOrNull { it.key != actionId && it.value == normalized }?.key
        return ShortcutAction.fromId(conflictId)
    }

    fun matchAction(
        bindings: Map<String, String>,
        combo: String?,
    ): ShortcutAction? {
        if (bindings.isEmpty()) return null
        val normalized = normalizeCombo(combo) ?: return null
        val actionId = bindings.entries.firstOrNull { it.value == normalized }?.key ?: return null
        return ShortcutAction.fromId(actionId)
    }

    fun encode(bindings: Map<String, String>): String {
        val clean = sanitizeBindings(bindings)
        if (clean.isEmpty()) return ""
        return clean.entries.joinToString("|") { (id, combo) -> "$id=$combo" }
    }

    fun decode(raw: String?): Map<String, String> {
        if (raw.isNullOrBlank()) return emptyMap()
        val parsed = LinkedHashMap<String, String>()
        raw.split('|').forEach { entry ->
            val idx = entry.indexOf('=')
            if (idx <= 0 || idx >= entry.lastIndex) return@forEach
            val id = entry.substring(0, idx).trim()
            val combo = entry.substring(idx + 1).trim()
            if (ShortcutAction.fromId(id) != null) {
                parsed[id] = combo
            }
        }
        return sanitizeBindings(parsed)
    }

    fun formatKeyEvent(event: KeyEvent): String? {
        val base = composeKeyToName(event.key) ?: return null
        val parts = ArrayList<String>(4)
        if (event.isCtrlPressed) parts += "Ctrl"
        if (event.isAltPressed) parts += "Alt"
        if (event.isShiftPressed) parts += "Shift"
        parts += base
        return normalizeCombo(parts.joinToString("+"))
    }

    private fun composeKeyToName(key: Key): String? = when (key) {
        Key.A -> "A"
        Key.B -> "B"
        Key.C -> "C"
        Key.D -> "D"
        Key.E -> "E"
        Key.F -> "F"
        Key.G -> "G"
        Key.H -> "H"
        Key.I -> "I"
        Key.J -> "J"
        Key.K -> "K"
        Key.L -> "L"
        Key.M -> "M"
        Key.N -> "N"
        Key.O -> "O"
        Key.P -> "P"
        Key.Q -> "Q"
        Key.R -> "R"
        Key.S -> "S"
        Key.T -> "T"
        Key.U -> "U"
        Key.V -> "V"
        Key.W -> "W"
        Key.X -> "X"
        Key.Y -> "Y"
        Key.Z -> "Z"
        Key.Zero -> "0"
        Key.One -> "1"
        Key.Two -> "2"
        Key.Three -> "3"
        Key.Four -> "4"
        Key.Five -> "5"
        Key.Six -> "6"
        Key.Seven -> "7"
        Key.Eight -> "8"
        Key.Nine -> "9"
        Key.F1 -> "F1"
        Key.F2 -> "F2"
        Key.F3 -> "F3"
        Key.F4 -> "F4"
        Key.F5 -> "F5"
        Key.F6 -> "F6"
        Key.F7 -> "F7"
        Key.F8 -> "F8"
        Key.F9 -> "F9"
        Key.F10 -> "F10"
        Key.F11 -> "F11"
        Key.F12 -> "F12"
        Key.Spacebar -> "Space"
        Key.Escape -> "Esc"
        Key.Enter -> "Enter"
        Key.Tab -> "Tab"
        Key.DirectionUp -> "Up"
        Key.DirectionDown -> "Down"
        Key.DirectionLeft -> "Left"
        Key.DirectionRight -> "Right"
        else -> null
    }
}
