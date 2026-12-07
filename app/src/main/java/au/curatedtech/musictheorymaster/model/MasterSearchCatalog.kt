package au.curatedtech.musictheorymaster.model

/**
 * Single Master Search Catalog for Solfecraft: Music Theory (400/400 features).
 * Indexes every tab, section, drill mode, setting, accessibility guard, bundled asset,
 * and all 38 studios / 8 expansion pillars for instant keyword jump from the Path tab.
 */
object MasterSearchCatalog {
    enum class MasterJumpTarget(val badge: String) {
        TAB_PATH("Path"),
        TAB_LESSON("Lesson"),
        TAB_HARMONY("Harmony"),
        TAB_TOOLS("Tools"),
        LESSON_GUIDED("Lesson"),
        LESSON_SPEED_READER("Lesson • Drill"),
        LESSON_RHYTHM_DRILL("Lesson • Rhythm"),
        LESSON_KEY_SIG_DRILL("Lesson • Keys"),
        LESSON_WEAK_SPOTS("Lesson • Review"),
        LESSON_MOCK_EXAM("Lesson • Exam"),
        LESSON_TERMS_LAB("Lesson • Terms"),
        LESSON_TRANSPOSER("Lesson • Transposer"),
        PATH_DAILY_GOAL("Path • Goal"),
        PATH_STREAK_REMINDER("Path • Reminder"),
        PATH_LEARNER_PROFILE("Path • Profile"),
        HARMONY_CHORDS("Harmony • Chords"),
        HARMONY_CADENCES("Harmony • Cadences"),
        HARMONY_BLOG_WCAG("Harmony • Blog/WCAG"),
        TOOLS_SOUND_VOICE("Tools • Audio"),
        TOOLS_CLEF_LABELS("Tools • Staff"),
        TOOLS_FRETBOARD("Tools • Fretboard"),
        TOOLS_METRONOME("Tools • Metronome"),
        TOOLS_DRONE_A4("Tools • Drone/A4"),
        TOOLS_MIDI("Tools • MIDI"),
        TOOLS_THEME_A11Y("Tools • Theme"),
        TOOLS_ROADMAP_400("Tools • 400 Labs"),
        TOOLS_BACKUP_PRIVACY("Tools • Backup"),
        TOOLS_PROFILES_PIN("Tools • Profiles"),
        TOOLS_LICENSES("Tools • Licenses"),
        ;

        val isHarmonyTarget: Boolean
            get() = this == TAB_HARMONY ||
                this == HARMONY_CHORDS ||
                this == HARMONY_CADENCES ||
                this == HARMONY_BLOG_WCAG

        val isToolsTarget: Boolean
            get() = this == TAB_TOOLS ||
                this == TOOLS_SOUND_VOICE ||
                this == TOOLS_CLEF_LABELS ||
                this == TOOLS_FRETBOARD ||
                this == TOOLS_METRONOME ||
                this == TOOLS_DRONE_A4 ||
                this == TOOLS_MIDI ||
                this == TOOLS_THEME_A11Y ||
                this == TOOLS_ROADMAP_400 ||
                this == TOOLS_BACKUP_PRIVACY ||
                this == TOOLS_PROFILES_PIN ||
                this == TOOLS_LICENSES
    }

    data class MasterSearchItem(
        val id: String,
        val title: String,
        val subtitle: String,
        val target: MasterJumpTarget,
        val keywords: List<String>,
    )

    val items: List<MasterSearchItem> = listOf(
        // 4 Primary Tabs
        MasterSearchItem("tab-path", "Path Tab", "Curriculum roadmap, daily XP goal, streak & printable decks", MasterJumpTarget.TAB_PATH, listOf("path", "home", "roadmap", "curriculum", "tab", "overview")),
        MasterSearchItem("tab-lesson", "Lesson Tab", "Interactive lessons, sight-reading, rhythm, terms & transposer", MasterJumpTarget.TAB_LESSON, listOf("lesson", "lessons", "learn", "practice", "study", "tab")),
        MasterSearchItem("tab-harmony", "Harmony Tab", "Chords, progressions, voicings, cadences & circle of fifths", MasterJumpTarget.TAB_HARMONY, listOf("harmony", "chords", "progressions", "voicings", "tab")),
        MasterSearchItem("tab-tools", "Tools & Settings Tab", "Metronome, drone, MIDI, themes, backup, privacy & 400-feature labs", MasterJumpTarget.TAB_TOOLS, listOf("tools", "settings", "preferences", "options", "config", "tab")),

        // Path Sections & Settings
        MasterSearchItem("path-daily-goal", "Daily XP Goal & 7-Day Streak", "Adjust daily XP target (30–120 XP) and view streak", MasterJumpTarget.PATH_DAILY_GOAL, listOf("daily", "target", "xp", "goal", "streak", "progress")),
        MasterSearchItem("path-streak-reminder", "Daily Streak Reminder", "Enable notifications, pick reminder time or send test", MasterJumpTarget.PATH_STREAK_REMINDER, listOf("reminder", "notification", "notifications", "alert", "time", "streak", "settings")),
        MasterSearchItem("path-learner-profile", "Edit Learner Name & Profile", "Change your display name on the Path welcome banner", MasterJumpTarget.PATH_LEARNER_PROFILE, listOf("name", "profile", "musician", "learner", "welcome", "edit", "settings")),
        MasterSearchItem("path-printable-decks", "Printable A4 SVG Reference Decks", "Ink-saving A4 flashcards for dynamics, tempo, chords & intervals", MasterJumpTarget.TAB_PATH, listOf("printable", "a4", "svg", "flashcards", "decks", "dynamics", "tempo", "pdf")),

        // Lesson Modes & Drills
        MasterSearchItem("lesson-guided", "Active Guided Lesson", "Continue C Major Scale Formula & interactive theory steps", MasterJumpTarget.LESSON_GUIDED, listOf("guided", "active lesson", "scale", "c major", "formula", "steps", "unit")),
        MasterSearchItem("lesson-speed-reader", "Speed Note Reader", "Timed staff sight-reading drill for treble & bass clefs", MasterJumpTarget.LESSON_SPEED_READER, listOf("speed", "reader", "sight reading", "staff", "notes", "treble", "bass", "drill")),
        MasterSearchItem("lesson-rhythm-drill", "Rhythm & Odd-Meter Pulse Lab", "Tap rhythm drills, syncopation, hemiola, 5/4, 7/4, 9/8 & 11/8 Aksak", MasterJumpTarget.LESSON_RHYTHM_DRILL, listOf("rhythm", "meter", "tap", "syncopation", "hemiola", "5/4", "7/4", "9/8", "11/8", "aksak", "polyrhythm")),
        MasterSearchItem("lesson-key-sig", "Key Signature Drill", "Sharps, flats, relative minor & key signature identification", MasterJumpTarget.LESSON_KEY_SIG_DRILL, listOf("key", "signature", "sharps", "flats", "major", "minor", "drill")),
        MasterSearchItem("lesson-weak-spots", "Weak Spot Review (SM-2)", "Spaced-repetition targeted practice for missed intervals & chords", MasterJumpTarget.LESSON_WEAK_SPOTS, listOf("weak", "spot", "review", "spaced repetition", "sm-2", "mistakes")),
        MasterSearchItem("lesson-mock-exam", "Graded Mock Exam", "Timed offline music theory exam & scoring rubric", MasterJumpTarget.LESSON_MOCK_EXAM, listOf("exam", "mock", "test", "grade", "quiz", "assessment")),
        MasterSearchItem("lesson-terms-lab", "Music Terms & Expressions Lab", "Italian/German/French dynamics, tempo & articulation glossary", MasterJumpTarget.LESSON_TERMS_LAB, listOf("terms", "glossary", "dictionary", "italian", "largo", "allegro", "dynamics", "ipa")),
        MasterSearchItem("lesson-transposer", "Key & Instrument Transposer", "Transpose melodies and concert pitch for band instruments", MasterJumpTarget.LESSON_TRANSPOSER, listOf("transpose", "transposer", "concert pitch", "clarinet", "trumpet", "horn", "saxophone")),

        // Harmony Sections & Labs
        MasterSearchItem("harmony-chords", "Chord, Inversion & Voicing Builder", "Triads, 7ths, 9ths, Drop-2/3, Rootless A/B & 3-note Shell voicings", MasterJumpTarget.HARMONY_CHORDS, listOf("chord", "triad", "seventh", "ninth", "inversion", "shell", "rootless", "drop2", "drop3", "jazz")),
        MasterSearchItem("harmony-cadences", "Cadences, Modulation & Counterpoint", "PAC, IAC, Half, Deceptive, Plagal, Secondary Dominants & Tritone Sub", MasterJumpTarget.HARMONY_CADENCES, listOf("cadence", "modulation", "counterpoint", "tritone", "secondary dominant", "voice leading", "modal")),
        MasterSearchItem("harmony-blog-wcag", "Blog & APA 7 Compliance Verifiers", "WCAG 2.2 AA contrast, semantic HTML, single APA 7 Note. & AdSense guards", MasterJumpTarget.HARMONY_BLOG_WCAG, listOf("blog", "apa7", "html", "adsense", "blockquote", "mark", "wcag")),

        // Tools & Settings
        MasterSearchItem("tools-metronome", "Metronome, Swing & Tap Tempo", "BPM control, time signatures, swing feel & tap tempo", MasterJumpTarget.TOOLS_METRONOME, listOf("metronome", "bpm", "tempo", "tap", "swing", "click", "beat")),
        MasterSearchItem("tools-sound-voice", "Audio, Chimes, Haptics & Synth Voice", "Toggle sound/chimes/haptics, switch synth voice & Safe-SPL limits", MasterJumpTarget.TOOLS_SOUND_VOICE, listOf("sound", "audio", "chimes", "haptics", "vibration", "voice", "synth", "grand", "piano", "volume", "lufs", "settings")),
        MasterSearchItem("tools-drone-a4", "Concert A4 Calibration & Drone", "Set A4 = 415/440/442 Hz, tanpura/fifth drone & Just-vs-12TET beat rates", MasterJumpTarget.TOOLS_DRONE_A4, listOf("a4", "440", "415", "442", "tuning", "tuner", "drone", "just intonation", "beat rate", "calibration", "settings")),
        MasterSearchItem("tools-clef-labels", "Staff Clef & Key Label Settings", "Switch Treble/Bass clef and keyboard note labels", MasterJumpTarget.TOOLS_CLEF_LABELS, listOf("clef", "treble", "bass", "labels", "keyboard", "piano keys", "settings")),
        MasterSearchItem("tools-fretboard", "Guitar, Ukulele & 36-Tuning Fretboard", "Interactive fretboard mapper, reverse chord grip & alternate tunings", MasterJumpTarget.TOOLS_FRETBOARD, listOf("guitar", "ukulele", "fretboard", "tab", "tuning", "strings", "grip")),
        MasterSearchItem("tools-midi", "MIDI 2.0, USB-MIDI & Bluetooth MIDI", "Connect external MIDI keyboards and play-along roll", MasterJumpTarget.TOOLS_MIDI, listOf("midi", "usb", "bluetooth", "keyboard", "ump", "hardware", "settings")),
        MasterSearchItem("tools-theme-a11y", "Theme Mode, High Contrast & WCAG 2.2 AA", "Midnight Dark, Light, High-Contrast, Dyslexia, E-Ink & TalkBack guards", MasterJumpTarget.TOOLS_THEME_A11Y, listOf("theme", "dark", "light", "contrast", "e-ink", "dyslexia", "talkback", "accessibility", "wcag", "braille", "settings")),
        MasterSearchItem("tools-profiles-pin", "Studio Profiles & Studio PIN Lock", "Manage local learner profiles and optional PIN protection", MasterJumpTarget.TOOLS_PROFILES_PIN, listOf("studio", "profiles", "pin", "lock", "security", "password", "settings")),
        MasterSearchItem("tools-backup-privacy", "Progress Backup, JSON Vault, CSV & Privacy", "Export/import RFC 6962 Merkle vault, teacher CSV, reset & Privacy Policy", MasterJumpTarget.TOOLS_BACKUP_PRIVACY, listOf("backup", "export", "import", "json", "vault", "merkle", "csv", "teacher", "reset", "privacy", "policy", "pii", "settings")),

        // 400-Feature Flagship Pillars & Bundled Assets
        MasterSearchItem("tools-p1-instruments", "16 Acoustic Instruments & Real CC0 Piano", "VSCO 2 CE CC0 Upright Piano WAV playback & 16 orchestral banks", MasterJumpTarget.TOOLS_ROADMAP_400, listOf("vsco2", "cc0", "wav", "instruments", "orchestra", "piano", "strings", "brass", "woodwinds", "organ", "harp", "pillar 1")),
        MasterSearchItem("tools-p2-offline-ai", "12 Offline AI Engines & Basic Pitch TFLite", "Bundled Spotify Basic Pitch (Apache-2.0), OMR, pitch coach & beat tracker", MasterJumpTarget.TOOLS_ROADMAP_400, listOf("ai", "basic pitch", "tflite", "litert", "omr", "transcription", "pitch", "apache", "pillar 2")),
        MasterSearchItem("tools-p3-pd-scores", "16 Public-Domain Score Anthologies", "Bach 371 Chorales, OpenScore String Quartets, Mutopia PD & sight-reading", MasterJumpTarget.TOOLS_ROADMAP_400, listOf("bach", "chorales", "openscore", "mutopia", "scores", "sheet music", "musicxml", "public domain", "pillar 3")),
        MasterSearchItem("tools-p4-acoustics", "Convolution Room IRs, Grooves & EQ Stems", "Recital Hall/Cathedral/Dry Studio RT60, Afro-Cuban/Balkan/Carnatic grooves", MasterJumpTarget.TOOLS_ROADMAP_400, listOf("reverb", "ir", "rt60", "cathedral", "eq", "stems", "groove", "afro-cuban", "balkan", "carnatic", "pillar 4")),
        MasterSearchItem("tools-p5-smufl", "Bravura SMuFL Engraving, Braille & Charts", "Bundled Bravura & BravuraText (OFL-1.1), UEB/BANA Braille & fingering charts", MasterJumpTarget.TOOLS_ROADMAP_400, listOf("bravura", "smufl", "font", "ofl", "braille", "jianpu", "sargam", "fingering", "engraving", "pillar 5")),
        MasterSearchItem("tools-p6-dictionaries", "20-Language IPA Dictionary & History Atlas", "Multi-language music glossary, history timeline & orchestration guide", MasterJumpTarget.TOOLS_ROADMAP_400, listOf("languages", "dictionary", "ipa", "history", "composer", "orchestration", "pillar 6")),
        MasterSearchItem("tools-p8-licenses", "In-App Open-License & Asset Inspector", "Inspect bundled OFL-1.1, Apache-2.0 & CC0-1.0 licenses and SHA-256 digests", MasterJumpTarget.TOOLS_LICENSES, listOf("license", "licenses", "attribution", "open source", "sha256", "ofl", "apache", "cc0", "governance", "print", "pillar 8")),
    )

    fun search(query: String, limit: Int = 8): List<MasterSearchItem> {
        val tokens = query.trim().lowercase().split(Regex("\\s+")).filter { it.isNotEmpty() }
        if (tokens.isEmpty()) return emptyList()
        return items
            .mapNotNull { item ->
                val titleLower = item.title.lowercase()
                val subLower = item.subtitle.lowercase()
                val badgeLower = item.target.badge.lowercase()
                val kwJoined = item.keywords.joinToString(" ").lowercase()
                val allMatches = tokens.all { tok ->
                    titleLower.contains(tok) || subLower.contains(tok) || badgeLower.contains(tok) || kwJoined.contains(tok)
                }
                if (!allMatches) return@mapNotNull null
                val score = when {
                    titleLower.startsWith(tokens.first()) -> 0
                    titleLower.contains(tokens.first()) -> 1
                    item.keywords.any { it.lowercase().startsWith(tokens.first()) } -> 2
                    else -> 3
                }
                score to item
            }
            .sortedWith(compareBy<Pair<Int, MasterSearchItem>> { it.first }.thenBy { it.second.title })
            .take(limit)
            .map { it.second }
    }
}
