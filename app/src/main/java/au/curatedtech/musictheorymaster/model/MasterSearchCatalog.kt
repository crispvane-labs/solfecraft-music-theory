package au.curatedtech.musictheorymaster.model

import au.curatedtech.musictheorymaster.audio.HistoricalTemperament
import au.curatedtech.musictheorymaster.audio.MetronomeTimeSignature
import au.curatedtech.musictheorymaster.audio.PureTuningInterval
import au.curatedtech.musictheorymaster.audio.SynthVoice
import au.curatedtech.musictheorymaster.audio.WavBouncePreset
import au.curatedtech.musictheorymaster.data.DailyGoalPreset
import au.curatedtech.musictheorymaster.data.WorksheetTemplate
import au.curatedtech.musictheorymaster.ui.theme.AppThemeMode
import java.text.Normalizer

/**
 * Single Master Search Catalog for Solfecraft: Music Theory (400/400 features).
 *
 * Exhaustively indexes:
 * - All 4 primary navigation tabs (Path, Lesson, Harmony, Tools)
 * - Every screen section and inline card across PathScreen, LessonScreen, HarmonyScreen & ToolsScreen
 * - Every user setting, preference toggle, and enum value in UserProgress & Studio Preferences
 * - All 11 LessonTabMode modes and all nested sub-tabs (SpeedReader x3, SATB x6, Analysis x10,
 *   Transposer x6, TermsLab x3, Modulation x3, String Acoustics x3)
 * - All 12 EarDeckMode ear-training modes, 7 AdvancedEar sub-modes, and 11 JazzHarmony sub-labs
 * - All 12 Guided Curriculum Lessons, 12 Transposition Keys, 12 Circle-of-Fifths Keys,
 *   all Scale Formulas, Chord Progression Presets, and all MusicalTermsCatalog glossary terms
 * - All 96 individual Flagship Features (305–400) across Pillars 1–8, Bundled Open-License Notices,
 *   StudioHubCatalog studios, and all 354 individual Phase 1–38 feature cards.
 */
object MasterSearchCatalog {

    enum class JumpTab(val label: String) {
        PATH("Path"),
        LESSON("Lesson"),
        HARMONY("Harmony"),
        TOOLS("Tools"),
        SEARCH("Search"),
    }

    data class MasterJumpCommand(
        val tab: JumpTab,
        val badge: String = tab.label,
        val anchorId: String? = null,
        val lessonModeName: String? = null,
        val lessonId: String? = null,
        val transposedKeyId: String? = null,
        val speedSubMode: Int? = null,
        val satbSubTabIndex: Int? = null,
        val analysisSubTabIndex: Int? = null,
        val transposerSubTabIndex: Int? = null,
        val termsSubModeIndex: Int? = null,
        val termsInitialQuery: String? = null,
        val earDeckMode: EarDeckMode? = null,
        val toolsScaleQuery: String? = null,
        val toolsScaleCategory: ScaleCategory? = null,
        val featureId400: Int? = null,
        val openPathProfileDialog: Boolean = false,
    )

    data class MasterSearchItem(
        val id: String,
        val title: String,
        val subtitle: String,
        val command: MasterJumpCommand,
        val keywords: List<String>,
        val priorityBoost: Int = 0,
    )

    private data class IndexedEntry(
        val item: MasterSearchItem,
        val normTitle: String,
        val strippedTitle: String,
        val normSubtitle: String,
        val normBadge: String,
        val normKeywords: List<String>,
        val joinedAll: String,
        val strippedAll: String,
    )

    fun normalizeForSearch(raw: String): String {
        if (raw.isEmpty()) return ""
        val decomposed = Normalizer.normalize(raw, Normalizer.Form.NFKD)
            .replace(Regex("\\p{InCombiningDiacriticalMarks}+"), "")
        return decomposed
            .lowercase()
            .replace('♯', '#')
            .replace('♭', 'b')
            .replace('♮', ' ')
            .replace('–', '-')
            .replace('—', '-')
            .replace('→', '-')
            .replace('’', '\'')
            .replace(Regex("\\b([a-g])\\s+sharp\\b"), "$1#")
            .replace(Regex("\\b([a-g])\\s+flat\\b"), "$1b")
            .replace(Regex("\\s+"), " ")
            .trim()
    }

    private fun stripPunct(norm: String): String =
        norm.replace(Regex("[^a-z0-9#]"), "")

    val items: List<MasterSearchItem> by lazy { buildAllItems() }

    private val itemsById: Map<String, MasterSearchItem> by lazy {
        items.associateBy { it.id }
    }

    private val primaryItemByAnchor: Map<String, MasterSearchItem> by lazy {
        val map = LinkedHashMap<String, MasterSearchItem>()
        items.sortedByDescending { it.priorityBoost }.forEach { item ->
            val anchor = item.command.anchorId
            if (anchor != null && anchor !in map) {
                map[anchor] = item
            }
        }
        map
    }

    fun resolvePinnedItem(pinKey: String): MasterSearchItem? =
        itemsById[pinKey] ?: primaryItemByAnchor[pinKey]

    fun resolvePinnedItems(pinnedKeys: List<String>): List<Pair<String, MasterSearchItem>> =
        pinnedKeys.mapNotNull { key ->
            resolvePinnedItem(key)?.let { key to it }
        }

    private val indexedEntries: List<IndexedEntry> by lazy {
        items.map { item ->
            val nt = normalizeForSearch(item.title)
            val ns = normalizeForSearch(item.subtitle)
            val nb = normalizeForSearch(item.command.badge)
            val nks = item.keywords.map { normalizeForSearch(it) }.filter { it.isNotEmpty() }
            val joined = buildString {
                append(nt).append(' ')
                append(ns).append(' ')
                append(nb).append(' ')
                append(item.id.lowercase()).append(' ')
                nks.forEach { append(it).append(' ') }
            }
            IndexedEntry(
                item = item,
                normTitle = nt,
                strippedTitle = stripPunct(nt),
                normSubtitle = ns,
                normBadge = nb,
                normKeywords = nks,
                joinedAll = joined,
                strippedAll = stripPunct(joined),
            )
        }
    }

    fun countMatches(query: String): Int = executeSearch(query, limit = Int.MAX_VALUE).size

    fun search(query: String, limit: Int = 40): List<MasterSearchItem> =
        executeSearch(query, limit)

    private fun executeSearch(query: String, limit: Int): List<MasterSearchItem> {
        val normQuery = normalizeForSearch(query)
        if (normQuery.isEmpty()) return emptyList()
        val tokens = normQuery.split(' ').filter { it.isNotEmpty() }
        if (tokens.isEmpty()) return emptyList()
        val strippedQuery = stripPunct(normQuery)

        return indexedEntries
            .mapNotNull { entry ->
                val allMatch = tokens.all { tok ->
                    val sTok = stripPunct(tok)
                    entry.joinedAll.contains(tok) || (sTok.length >= 2 && entry.strippedAll.contains(sTok))
                }
                if (!allMatch) return@mapNotNull null

                val firstTok = tokens.first()
                val baseRank = when {
                    entry.normTitle == normQuery -> 0
                    strippedQuery.length >= 2 && entry.strippedTitle == strippedQuery -> 1
                    entry.normKeywords.any { it == normQuery } -> 2
                    entry.normTitle.startsWith(normQuery) -> 3
                    entry.normTitle.startsWith(firstTok) -> 4
                    entry.normTitle.split(' ', '-', '/', '(', ')').any { it == firstTok } -> 5
                    entry.normKeywords.any { it == firstTok } -> 6
                    entry.normTitle.contains(normQuery) -> 7
                    entry.normTitle.contains(firstTok) -> 8
                    entry.normKeywords.any { it.startsWith(firstTok) } -> 9
                    else -> 10
                }
                val finalScore = baseRank * 10 - entry.item.priorityBoost
                finalScore to entry.item
            }
            .sortedWith(compareBy<Pair<Int, MasterSearchItem>> { it.first }.thenBy { it.second.title })
            .take(limit)
            .map { it.second }
    }

    private fun buildAllItems(): List<MasterSearchItem> {
        val list = ArrayList<MasterSearchItem>(800)

        // =========================================================================
        // 1. ALL 4 PRIMARY TABS
        // =========================================================================
        list += MasterSearchItem(
            id = "tab-path",
            title = "Path Tab (Home & Curriculum Roadmap)",
            subtitle = "Welcome banner, daily XP goal, streak reminder, units 1–12, drills & printable decks",
            command = MasterJumpCommand(tab = JumpTab.PATH, badge = "Tab • Path", anchorId = "path:hero_welcome"),
            keywords = listOf("path", "home", "tab", "roadmap", "curriculum", "overview", "dashboard", "main", "welcome"),
            priorityBoost = 5,
        )
        list += MasterSearchItem(
            id = "tab-lesson",
            title = "Lesson Tab (11 Modes, Drills, SATB & Analysis)",
            subtitle = "Guided lessons, speed reader, rhythm, key signatures, weak spots, exam, terms, transposer, SATB, analysis & custom decks",
            command = MasterJumpCommand(tab = JumpTab.LESSON, badge = "Tab • Lesson", lessonModeName = "GuidedLesson"),
            keywords = listOf("lesson", "lessons", "tab", "learn", "practice", "study", "courses", "interactive"),
            priorityBoost = 5,
        )
        list += MasterSearchItem(
            id = "tab-harmony",
            title = "Harmony Tab (12 Ear Decks, Voicings & Blog Verifiers)",
            subtitle = "Intervals, triads, 7ths, inversions, cadences, solfege, jazz harmony, dictation, Riyaz & APA 7/WCAG verifiers",
            command = MasterJumpCommand(tab = JumpTab.HARMONY, badge = "Tab • Harmony"),
            keywords = listOf("harmony", "tab", "ear", "ear training", "aural", "chords", "voicings", "progressions"),
            priorityBoost = 5,
        )
        list += MasterSearchItem(
            id = "tab-tools",
            title = "Tools & Settings Tab (Metronome, MIDI, Preferences & 400 Labs)",
            subtitle = "Circle of fifths, synth voice, sound/haptics, clef, scales, fretboard, metronome, drone/A4, MIDI, themes, backup, PIN & 400 features",
            command = MasterJumpCommand(tab = JumpTab.TOOLS, badge = "Tab • Tools"),
            keywords = listOf("tools", "settings", "tab", "preferences", "options", "configuration", "config", "utilities", "studio"),
            priorityBoost = 5,
        )
        list += MasterSearchItem(
            id = "tab-search",
            title = "Search Tab (Master Search Box & Pinned Features)",
            subtitle = "Search every tab, section, feature & setting or launch your pinned features",
            command = MasterJumpCommand(tab = JumpTab.SEARCH, badge = "Tab • Search"),
            keywords = listOf("search", "search tab", "find", "lookup", "pinned", "pinned features", "favorites", "starred", "bookmarks", "magnifying glass", "tab"),
            priorityBoost = 5,
        )

        // =========================================================================
        // 2. PATH TAB INLINE SECTIONS & PATH SETTINGS
        // =========================================================================
        list += MasterSearchItem(
            id = "setting-learner-name",
            title = "Edit Learner Name & Welcome Profile",
            subtitle = "Change display name on 'Welcome back, Musician!' banner (100% local, zero PII transmitted)",
            command = MasterJumpCommand(tab = JumpTab.PATH, badge = "Path • Setting", anchorId = "path:hero_welcome", openPathProfileDialog = true),
            keywords = listOf("name", "learner", "display name", "profile", "musician", "welcome", "edit name", "rename", "avatar", "initials", "settings"),
            priorityBoost = 4,
        )
        list += MasterSearchItem(
            id = "setting-quick-sound-voice",
            title = "Quick Sound Mute & Synth Voice Switcher (Path Hero)",
            subtitle = "One-tap mute/unmute audio and cycle Grand / Rhodes / Nylon voice on Path top card",
            command = MasterJumpCommand(tab = JumpTab.PATH, badge = "Path • Audio", anchorId = "path:hero_welcome"),
            keywords = listOf("mute", "unmute", "quick sound", "volume icon", "cycle voice", "hero sound", "top bar", "xp", "streak badge"),
            priorityBoost = 3,
        )
        list += MasterSearchItem(
            id = "setting-daily-xp-goal",
            title = "Daily XP Target & 7-Day Streak Goal",
            subtitle = "Choose 30 XP (Casual), 60 XP (Regular), 90 XP (Serious), or 120 XP (Intense) daily goal",
            command = MasterJumpCommand(tab = JumpTab.PATH, badge = "Path • Setting", anchorId = "path:daily_goal"),
            keywords = listOf("daily target", "daily goal", "xp", "30 xp", "60 xp", "90 xp", "120 xp", "casual", "regular", "serious", "intense", "streak", "7-day", "settings"),
            priorityBoost = 4,
        )
        DailyGoalPreset.entries.forEach { preset ->
            list += MasterSearchItem(
                id = "setting-goal-${preset.xpTarget}",
                title = "Daily XP Goal: ${preset.label} (${preset.subtitle} • ${preset.exerciseTarget} exercises)",
                subtitle = "Set daily practice target to ${preset.xpTarget} XP on the Path tab",
                command = MasterJumpCommand(tab = JumpTab.PATH, badge = "Path • Goal", anchorId = "path:daily_goal"),
                keywords = listOf("daily goal", "xp", "${preset.xpTarget}", preset.label, preset.subtitle, "${preset.exerciseTarget} exercises", "target", "settings"),
                priorityBoost = 2,
            )
        }
        list += MasterSearchItem(
            id = "setting-streak-reminder",
            title = "Daily Streak Reminder & Practice Notifications",
            subtitle = "Toggle daily reminder, adjust time (-15m/+15m, 8:00 AM, 12:30 PM, 7:30 PM, 9:00 PM) or Send Test",
            command = MasterJumpCommand(tab = JumpTab.PATH, badge = "Path • Setting", anchorId = "path:DailyStreakReminderCard"),
            keywords = listOf("reminder", "daily streak reminder", "notification", "notifications", "alert", "alarm", "time", "8:00 am", "12:30 pm", "7:30 pm", "9:00 pm", "send test", "settings"),
            priorityBoost = 4,
        )
        list += MasterSearchItem(
            id = "section-path-active-lesson",
            title = "Featured Active Lesson Card",
            subtitle = "Resume your current guided music theory lesson directly from Path",
            command = MasterJumpCommand(tab = JumpTab.PATH, badge = "Path • Section", anchorId = "path:active_lesson"),
            keywords = listOf("active lesson", "resume", "continue lesson", "featured lesson", "up next", "current unit"),
            priorityBoost = 3,
        )
        list += MasterSearchItem(
            id = "section-path-curriculum",
            title = "Curriculum Path (Units 1–12 Roadmap)",
            subtitle = "Browse all 12 playable music theory units from Musical Staff to Pivot Modulation",
            command = MasterJumpCommand(tab = JumpTab.PATH, badge = "Path • Section", anchorId = "path:curriculum_units"),
            keywords = listOf("curriculum", "units", "playable units", "roadmap", "course map", "all units", "syllabus"),
            priorityBoost = 3,
        )
        list += MasterSearchItem(
            id = "section-path-daily-drills",
            title = "Daily Quick Drills Grid (Path Shortcut Cards)",
            subtitle = "Quick-launch Speed Reader, Ear Lab, Rhythm Sight-Reading, Key Signatures, Weak Spots & Timed Mock Exam",
            command = MasterJumpCommand(tab = JumpTab.PATH, badge = "Path • Section", anchorId = "path:daily_drills"),
            keywords = listOf("daily drills", "quick drills", "practice cards", "quick launch", "refresher", "sprint"),
            priorityBoost = 3,
        )
        list += MasterSearchItem(
            id = "section-path-lifetime-mastery",
            title = "Lifetime Harmony Mastery & Stats Footer",
            subtitle = "View total notes identified, scales mastered, ear accuracy, and lifetime XP summary",
            command = MasterJumpCommand(tab = JumpTab.PATH, badge = "Path • Stats", anchorId = "path:lifetime_mastery"),
            keywords = listOf("lifetime", "mastery", "stats", "statistics", "notes identified", "scales mastered", "ear accuracy", "footer", "summary"),
            priorityBoost = 3,
        )

        // =========================================================================
        // 3. ALL 11 LESSON TAB MODES + NESTED SUB-TABS & INLINE SECTIONS
        // =========================================================================
        list += MasterSearchItem(
            id = "lesson-mode-guided",
            title = "Guided Theory Lessons (Interactive Stave & Keybed)",
            subtitle = "Step-by-step interactive scale, interval, chord, cadence & modulation builder",
            command = MasterJumpCommand(tab = JumpTab.LESSON, badge = "Lesson • Mode", lessonModeName = "GuidedLesson"),
            keywords = listOf("guided lesson", "interactive lesson", "step by step", "scale formula", "build notes", "stave", "keybed"),
            priorityBoost = 4,
        )
        list += MasterSearchItem(
            id = "lesson-section-12key-strip",
            title = "12-Key Lesson Transposition Strip",
            subtitle = "Practice Major & Natural Minor scale lessons in all 12 keys on the Lesson tab",
            command = MasterJumpCommand(tab = JumpTab.LESSON, badge = "Lesson • Keys", anchorId = "lesson:key_strip", lessonModeName = "GuidedLesson"),
            keywords = listOf("12-key", "transposition strip", "all 12 keys", "switch key", "scale key"),
            priorityBoost = 2,
        )
        list += MasterSearchItem(
            id = "lesson-section-stave",
            title = "Musical Stave Notation Card (Treble / Bass / Alto / Tenor / Grand)",
            subtitle = "Interactive vector staff notation with live clef switching and step highlights",
            command = MasterJumpCommand(tab = JumpTab.LESSON, badge = "Lesson • Stave", anchorId = "lesson:musical_stave", lessonModeName = "GuidedLesson"),
            keywords = listOf("musical stave", "staff notation", "stave card", "ledger lines", "noteheads", "grand staff"),
            priorityBoost = 2,
        )
        list += MasterSearchItem(
            id = "lesson-section-keybed",
            title = "Interactive Touch Piano Keybed & Octave Shifter",
            subtitle = "Playable multi-octave piano keyboard with haptics, note labels & external MIDI input",
            command = MasterJumpCommand(tab = JumpTab.LESSON, badge = "Lesson • Piano", anchorId = "lesson:touch_keybed", lessonModeName = "GuidedLesson"),
            keywords = listOf("touch keybed", "piano keyboard", "virtual piano", "octave shift", "play notes", "keys"),
            priorityBoost = 3,
        )

        // Speed Reader + 3 sub-modes
        list += MasterSearchItem(
            id = "lesson-mode-speed-reader",
            title = "Speed Note Reader (Timed Sight-Reading Sprint)",
            subtitle = "60-second timed staff note identification across Treble, Bass, Alto, Tenor & Grand Staff",
            command = MasterJumpCommand(tab = JumpTab.LESSON, badge = "Lesson • Speed", lessonModeName = "SpeedReader", speedSubMode = 0),
            keywords = listOf("speed reader", "speed note reader", "sight reading", "flashcards", "note sprint", "timed drill", "staff reading"),
            priorityBoost = 4,
        )
        list += MasterSearchItem(
            id = "lesson-speed-sub-etudes",
            title = "Sight-Reading Melodic Etudes (Grades 1–5)",
            subtitle = "Graded melodic sight-reading phrases on the staff inside Speed Reader",
            command = MasterJumpCommand(tab = JumpTab.LESSON, badge = "Lesson • Etudes", lessonModeName = "SpeedReader", speedSubMode = 1),
            keywords = listOf("sight reading etudes", "etudes", "melodic sight reading", "graded phrases", "grade 1", "grade 5", "speed submode"),
            priorityBoost = 3,
        )
        list += MasterSearchItem(
            id = "lesson-speed-sub-chords",
            title = "Chord Sight-Playing & Harmonic Reading Drill",
            subtitle = "Read and play triads, inversions & 7th chords directly from staff notation",
            command = MasterJumpCommand(tab = JumpTab.LESSON, badge = "Lesson • Chords", lessonModeName = "SpeedReader", speedSubMode = 2),
            keywords = listOf("chord sight playing", "chord reading", "sight play chords", "block chord reading", "harmonic sight reading"),
            priorityBoost = 3,
        )

        // Rhythm Drill + sub-labs
        list += MasterSearchItem(
            id = "lesson-mode-rhythm",
            title = "Rhythm Sight-Reading, Ear Dictation & Odd-Meter Tap Lab",
            subtitle = "Count-in tap pad, rhythm ear dictation, beaming, hemiola, clave, Euclidean & Konnakol",
            command = MasterJumpCommand(tab = JumpTab.LESSON, badge = "Lesson • Rhythm", lessonModeName = "RhythmDrill"),
            keywords = listOf("rhythm drill", "rhythm sight reading", "tap pad", "rhythm dictation", "count-in", "polyrhythm", "odd meter", "5/4", "7/8", "9/8", "11/8", "aksak"),
            priorityBoost = 4,
        )
        list += MasterSearchItem(
            id = "lesson-rhythm-conducting",
            title = "Meter Beaming, Conducting Patterns & Rubato Curves",
            subtitle = "Standard 2/3/4/6-beat conducting gestures, beam grouping rules & rubato phrasing",
            command = MasterJumpCommand(tab = JumpTab.LESSON, badge = "Lesson • Meter", anchorId = "lesson:MeterBeamingSection", lessonModeName = "RhythmDrill"),
            keywords = listOf("conducting", "rubato", "beaming", "meter beaming", "baton", "tempo curve", "accelerando", "ritardando"),
            priorityBoost = 3,
        )
        list += MasterSearchItem(
            id = "lesson-rhythm-clave-pocket",
            title = "Hemiola, Son/Rumba Clave & Micro-Timing Pocket Lab",
            subtitle = "3:2 hemiola, 3-2/2-3 Afro-Cuban clave, backbeat & laid-back/pushed micro-timing",
            command = MasterJumpCommand(tab = JumpTab.LESSON, badge = "Lesson • Groove", anchorId = "lesson:HemiolaSyncopationSection", lessonModeName = "RhythmDrill"),
            keywords = listOf("hemiola", "clave", "son clave", "rumba clave", "bossanova", "backbeat", "micro-timing", "pocket", "syncopation", "dilla"),
            priorityBoost = 3,
        )
        list += MasterSearchItem(
            id = "lesson-rhythm-euclidean-konnakol",
            title = "Asymmetric Grooves, Euclidean Rhythms, West African Bell & Konnakol",
            subtitle = "Bjorklund E(k,n) Euclidean pulses, 12/8 standard bell, polymeter phase & South Indian Solkattu/Konnakol",
            command = MasterJumpCommand(tab = JumpTab.LESSON, badge = "Lesson • World", anchorId = "lesson:AsymmetricGrooveSection", lessonModeName = "RhythmDrill"),
            keywords = listOf("euclidean", "west african bell", "agogo", "polymeter", "tuplet", "swing", "konnakol", "tala", "solkattu", "takadimi", "aksak"),
            priorityBoost = 3,
        )
        list += MasterSearchItem(
            id = "lesson-rhythm-metric-modulation",
            title = "Elliott Carter Metric Modulation & Tempo Pivot Calculator",
            subtitle = "Compute exact new BPM across tuplet/dotted note-value pivots",
            command = MasterJumpCommand(tab = JumpTab.LESSON, badge = "Lesson • Pivot", anchorId = "lesson:MetricModulationSection", lessonModeName = "RhythmDrill"),
            keywords = listOf("metric modulation", "tempo pivot", "elliott carter", "l'istesso tempo", "dotted quarter equals"),
            priorityBoost = 3,
        )

        // Key Signatures, Weak Spots, Mock Exam, Custom Decks
        list += MasterSearchItem(
            id = "lesson-mode-key-signatures",
            title = "Key Signature Drill (Order of Sharps, Flats & Relative Minors)",
            subtitle = "Identify 0–7 sharps/flats, F–C–G–D–A–E–B / B–E–A–D–G–C–F & major/minor pairs",
            command = MasterJumpCommand(tab = JumpTab.LESSON, badge = "Lesson • Keys", lessonModeName = "KeySignatures"),
            keywords = listOf("key signature", "key signatures", "sharps", "flats", "order of sharps", "order of flats", "fcgdaeb", "beadgcf", "relative minor"),
            priorityBoost = 4,
        )
        list += MasterSearchItem(
            id = "lesson-mode-weak-spots",
            title = "Weak Spot Review (SM-2 Spaced-Repetition Queue)",
            subtitle = "Targeted mastery drills for missed notes, intervals, chords, rhythms & key signatures",
            command = MasterJumpCommand(tab = JumpTab.LESSON, badge = "Lesson • Review", lessonModeName = "WeakSpotReview"),
            keywords = listOf("weak spot", "weak spots", "review", "spaced repetition", "sm-2", "sm2", "due items", "mistakes", "refresher"),
            priorityBoost = 4,
        )
        list += MasterSearchItem(
            id = "lesson-mode-mock-exam",
            title = "Graded Music Theory Mock Exam (Grades 1–5)",
            subtitle = "Timed comprehensive offline theory exam covering pitch, rhythm, keys, scales, chords & terms",
            command = MasterJumpCommand(tab = JumpTab.LESSON, badge = "Lesson • Exam", lessonModeName = "MockExam"),
            keywords = listOf("mock exam", "exam", "graded exam", "grade 1", "grade 2", "grade 3", "grade 4", "grade 5", "test", "quiz", "assessment", "certificate"),
            priorityBoost = 4,
        )
        list += MasterSearchItem(
            id = "lesson-mode-custom-decks",
            title = "Custom Study Decks Builder & JSON Deck Exchange",
            subtitle = "Create, practice, import & export custom music theory flashcard decks offline",
            command = MasterJumpCommand(tab = JumpTab.LESSON, badge = "Lesson • Decks", lessonModeName = "CustomDecks"),
            keywords = listOf("custom decks", "custom study decks", "flashcard builder", "deck json", "create deck", "import deck", "export deck", "study cards"),
            priorityBoost = 4,
        )

        // Musical Terms Lab + 3 sub-modes
        list += MasterSearchItem(
            id = "lesson-mode-terms-lab",
            title = "Musical Terms, Dynamics & Foreign Expressions Glossary",
            subtitle = "Searchable Italian, German, French & Latin performance directions with audio demos",
            command = MasterJumpCommand(tab = JumpTab.LESSON, badge = "Lesson • Terms", lessonModeName = "TermsLab", termsSubModeIndex = 0),
            keywords = listOf("musical terms", "terms lab", "glossary", "dictionary", "italian", "german", "french", "tempo terms", "dynamics", "expressions"),
            priorityBoost = 4,
        )
        list += MasterSearchItem(
            id = "lesson-terms-flashcards",
            title = "Musical Terms Flashcard Quiz (Grades 1–5)",
            subtitle = "Interactive multiple-choice quiz on Italian/German/French music terminology",
            command = MasterJumpCommand(tab = JumpTab.LESSON, badge = "Lesson • Terms", lessonModeName = "TermsLab", termsSubModeIndex = 1),
            keywords = listOf("terms quiz", "terms flashcards", "vocabulary quiz", "italian terms test"),
            priorityBoost = 3,
        )
        list += MasterSearchItem(
            id = "lesson-terms-ornaments",
            title = "Baroque & Classical Ornamentation & Articulation Lab",
            subtitle = "Trill, mordent, turn, appoggiatura, acciaccatura & acoustic envelope articulations",
            command = MasterJumpCommand(tab = JumpTab.LESSON, badge = "Lesson • Ornaments", lessonModeName = "TermsLab", termsSubModeIndex = 2),
            keywords = listOf("ornaments", "ornamentation", "trill", "mordent", "gruppetto", "turn", "appoggiatura", "acciaccatura", "grace note", "staccato", "tenuto", "marcato"),
            priorityBoost = 3,
        )

        // Transposer + 6 sub-tabs
        val transposerTabs = listOf(
            Triple(0, "Instrument & Key Transposer (Concert <-> Written Pitch)", listOf("transposer", "transpose", "concert pitch", "written pitch", "bb clarinet", "eb alto sax", "f horn", "a clarinet", "tenor sax")),
            Triple(1, "Instrument Transposition Quiz & Speed Drill", listOf("transposition quiz", "transposer drill", "concert to written quiz")),
            Triple(2, "Orchestral Instrument Atlas, Brass Valves & Timpani Acoustics", listOf("instrument atlas", "brass acoustics", "valves", "overtone series", "percussion", "timpani", "ranges", "clef atlas")),
            Triple(3, "Orchestral Score Reading, C-Clefs & Pedal Harp Diagram Lab", listOf("orchestral score", "score reading", "alto clef", "tenor clef", "harp pedals", "double action harp", "glissando")),
            Triple(4, "Orchestration Voicing, Woodwind Bore Acoustics & Doubling Lab", listOf("orchestration", "woodwind acoustics", "cylindrical bore", "conical bore", "clarinet overblows 12th", "flute", "oboe", "bassoon")),
            Triple(5, "Orchestral String Acoustics (Harmonics & Double Stops)", listOf("string acoustics", "natural harmonics", "artificial harmonics", "double stops", "violin", "viola", "cello", "double bass", "sul ponticello")),
        )
        transposerTabs.forEach { (idx, title, kws) ->
            list += MasterSearchItem(
                id = "lesson-transposer-sub-$idx",
                title = title,
                subtitle = "Lesson Tab • Transposer & Organology Studio",
                command = MasterJumpCommand(tab = JumpTab.LESSON, badge = "Lesson • Transposer", lessonModeName = "Transposer", transposerSubTabIndex = idx),
                keywords = kws,
                priorityBoost = if (idx == 0) 4 else 3,
            )
        }
        TransposingInstrument.entries.forEach { inst ->
            list += MasterSearchItem(
                id = "transposing-inst-${inst.id}",
                title = "Transpose for ${inst.label}",
                subtitle = inst.ruleSummary,
                command = MasterJumpCommand(tab = JumpTab.LESSON, badge = "Lesson • ${inst.shortLabel}", lessonModeName = "Transposer", transposerSubTabIndex = 0),
                keywords = listOf("transpose", "transposing", inst.label, inst.shortLabel, inst.ruleSummary),
                priorityBoost = 2,
            )
        }

        // SATB Harmony & Counterpoint Lab + 6 sub-tabs
        val satbTabs = listOf(
            Triple(0, "SATB 4-Part Voice-Leading Workbench", listOf("satb", "4-part", "four-part", "voice leading", "soprano", "alto", "tenor", "bass", "parallel fifths", "parallel octaves", "chorale")),
            Triple(1, "SATB Spot & Fix Voice-Leading Error Drill", listOf("spot and fix", "voice leading errors", "hidden fifths", "voice crossing", "spacing error", "doubled leading tone")),
            Triple(2, "Species Counterpoint Grader (1st to 5th Species / Florid)", listOf("species counterpoint", "first species", "second species", "third species", "fourth species", "fifth species", "florid", "cantus firmus", "fux")),
            Triple(3, "Baroque Fugue Subject, Real/Tonal Answer & Stretto Lab", listOf("fugue", "fugue lab", "real answer", "tonal answer", "countersubject", "stretto", "exposition")),
            Triple(4, "SATB Part-Writing & Roman Numeral Realizer", listOf("part writing", "part-writing", "realize roman numerals", "satb realization")),
            Triple(5, "Canon & Double / Invertible Counterpoint Lab (8ve, 10th, 12th)", listOf("canon", "crab canon", "mensuration canon", "double counterpoint", "invertible counterpoint", "at the twelfth", "at the tenth")),
        )
        satbTabs.forEach { (idx, title, kws) ->
            list += MasterSearchItem(
                id = "lesson-satb-sub-$idx",
                title = title,
                subtitle = "Lesson Tab • SATB & Counterpoint Studio",
                command = MasterJumpCommand(tab = JumpTab.LESSON, badge = "Lesson • SATB", lessonModeName = "SatbLab", satbSubTabIndex = idx),
                keywords = kws,
                priorityBoost = if (idx == 0) 4 else 3,
            )
        }

        // Analysis Lab + 10 sub-tabs
        val analysisTabs = listOf(
            Triple(0, "Figured Bass Realization & Thoroughbass Lab (6, 6/4, 7, 6/5, 4/3, 4/2)", listOf("analysis lab", "figured bass", "thoroughbass", "basso continuo", "6/4", "6/5", "4/3", "4/2", "inversion figures")),
            Triple(1, "Non-Chord Tones, Suspensions (4–3, 7–6, 9–8) & Harmonic Sequences", listOf("non-chord tones", "passing tone", "neighbor tone", "suspension", "retardation", "anticipation", "escape tone", "echappee", "cambiata", "pedal point", "sequence")),
            Triple(2, "Musical Form, Period/Sentence Phrase Structure, Ground Bass & Motifs", listOf("musical form", "phrase", "period", "sentence", "binary", "ternary", "rondo", "sonata", "ground bass", "chaconne", "passacaglia", "motif")),
            Triple(3, "Post-Tonal Pitch-Class Set Theory & Forte Prime-Form Calculator", listOf("post-tonal", "pitch class set", "pc set", "forte", "prime form", "interval vector", "icv", "normal order", "atonal")),
            Triple(4, "Modulation Lab (Pivot Chord, Chromatic Pre-Dominants, N6, Aug6 & Ear)", listOf("modulation", "pivot chord", "common tone modulation", "neapolitan", "n6", "augmented sixth", "it+6", "fr+6", "ger+6", "cto7")),
            Triple(5, "Neo-Riemannian Tonnetz (P/L/R) & Coltrane Giant Steps Matrix", listOf("tonnetz", "neo-riemannian", "plr", "parallel", "leittonwechsel", "relative", "hexatonic", "coltrane", "giant steps", "coltrane changes")),
            Triple(6, "12-Tone Serial Matrix (P0 / I0 / R0 / RI0 Twelve-Tone Row Builder)", listOf("12-tone", "twelve-tone", "serialism", "serial matrix", "tone row", "dodecaphonic", "p0", "i0", "r0", "ri0", "schoenberg", "webern")),
            Triple(7, "Schenkerian Reduction (Foreground, Middleground & Ursatz 3–2–1)", listOf("schenkerian", "ursatz", "urlinie", "bassbrechung", "foreground", "middleground", "background", "prolongation", "zug")),
            Triple(8, "Galant Partimento Schemata (Prinner, Romanesca, Monte, Fonte & Rule of Octave)", listOf("partimento", "rule of the octave", "galant", "schemata", "prinner", "romanesca", "monte", "fonte", "fenaroli", "renaissance modes")),
            Triple(9, "Messiaen Modes of Limited Transposition & Symmetric Scales", listOf("messiaen", "modes of limited transposition", "octatonic", "whole tone", "diminished scale", "augmented scale", "symmetric scale")),
        )
        analysisTabs.forEach { (idx, title, kws) ->
            list += MasterSearchItem(
                id = "lesson-analysis-sub-$idx",
                title = title,
                subtitle = "Lesson Tab • Advanced Theory Analysis Studio",
                command = MasterJumpCommand(tab = JumpTab.LESSON, badge = "Lesson • Analysis", lessonModeName = "AnalysisLab", analysisSubTabIndex = idx),
                keywords = kws,
                priorityBoost = if (idx == 0) 4 else 3,
            )
        }

        // =========================================================================
        // 4. ALL 12 HARMONY EAR-TRAINING MODES + NESTED SUB-LABS & INLINE CARDS
        // =========================================================================
        EarDeckMode.entries.forEach { mode ->
            val extraKws = when (mode) {
                EarDeckMode.Intervals -> listOf("intervals", "interval ear", "m2", "M2", "m3", "M3", "P4", "tritone", "P5", "m6", "M6", "m7", "M7", "octave")
                EarDeckMode.MelodicRecall -> listOf("melodic recall", "melodic memory", "echo melody", "play back", "ear memory")
                EarDeckMode.Triads -> listOf("triads", "major triad", "minor triad", "diminished triad", "augmented triad", "chord quality")
                EarDeckMode.SeventhChords -> listOf("7th chords", "seventh chords", "maj7", "min7", "dom7", "half-diminished", "m7b5", "dim7")
                EarDeckMode.Inversions -> listOf("chord inversions", "root position", "first inversion", "second inversion", "third inversion", "bass note")
                EarDeckMode.Cadences -> listOf("cadences", "authentic cadence", "pac", "iac", "plagal", "half cadence", "deceptive cadence")
                EarDeckMode.Solfege -> listOf("solfege", "scale degrees", "movable do", "do re mi fa sol la ti", "functional ear", "tendency tones")
                EarDeckMode.AdvancedEar -> listOf("advanced ear", "color chords", "add9", "sus2", "sus4", "6/9", "compound intervals", "9th", "11th", "13th", "2-voice", "contrapuntal motion", "cents", "intonation", "voicing density", "tension color")
                EarDeckMode.JazzHarmony -> listOf("jazz harmony", "jazz voicings", "drop 2", "drop 3", "rootless", "bill evans", "shell voicings", "barry harris", "6th diminished", "big band soli", "polychords", "upper structure", "quartal", "so what", "gospel", "neo-soul", "walking bass", "bebop enclosure", "chord scale")
                EarDeckMode.MelodicDictation -> listOf("melodic dictation", "staff dictation", "transcribe melody", "notate melody")
                EarDeckMode.HarmonicDictation -> listOf("harmonic dictation", "chord dictation", "roman numeral dictation", "progression ear", "seventh inversion ear")
                EarDeckMode.RhythmicDictation -> listOf("rhythmic dictation", "rhythm ear", "transcribe rhythm", "rhythm tiles")
            }
            list += MasterSearchItem(
                id = "harmony-eardeck-${mode.name.lowercase()}",
                title = "Harmony Ear Lab: ${mode.label}",
                subtitle = "${mode.badgeLabel} • Interactive ear-training deck on Harmony tab",
                command = MasterJumpCommand(tab = JumpTab.HARMONY, badge = "Harmony • Ear", anchorId = "harmony:ear_mode_grid", earDeckMode = mode),
                keywords = listOf("ear", "aural", mode.label, mode.badgeLabel) + extraKws,
                priorityBoost = 4,
            )
        }
        list += MasterSearchItem(
            id = "harmony-audition-hero",
            title = "Chord Audition Studio (Block Chord vs. Arpeggio)",
            subtitle = "Toggle Block Chord / Arpeggio audition and hear harmonic color in context",
            command = MasterJumpCommand(tab = JumpTab.HARMONY, badge = "Harmony • Audio", anchorId = "harmony:audition_hero", earDeckMode = EarDeckMode.Triads),
            keywords = listOf("block chord", "arpeggio", "audition", "hear chord", "chord quiz", "hearts", "ear streak"),
            priorityBoost = 2,
        )
        list += MasterSearchItem(
            id = "harmony-voicing-architecture",
            title = "Voicing Architecture & Keyboard Pitch-Class Visualizer",
            subtitle = "Inspect interval formula, third color & highlighted piano keys on Harmony tab",
            command = MasterJumpCommand(tab = JumpTab.HARMONY, badge = "Harmony • Voicing", anchorId = "harmony:voicing_architecture"),
            keywords = listOf("voicing architecture", "chord formula", "pitch classes", "interval stack", "chord diagram"),
            priorityBoost = 3,
        )

        // =========================================================================
        // 5. TOOLS & SETTINGS INLINE SECTIONS + EVERY SETTING ENUM VALUE
        // =========================================================================
        list += MasterSearchItem(
            id = "tools-circle-of-fifths",
            title = "Interactive Circle of Fifths Wheel",
            subtitle = "Tap all 12 major & relative minor keys, hear tonic chords/cadences & launch transposed lessons",
            command = MasterJumpCommand(tab = JumpTab.TOOLS, badge = "Tools • Circle", anchorId = "tools:circle_of_fifths"),
            keywords = listOf("circle of fifths", "fifths wheel", "key wheel", "12 keys", "relative minor", "key signature wheel"),
            priorityBoost = 4,
        )
        list += MasterSearchItem(
            id = "tools-diatonic-chords",
            title = "Diatonic Triads & 7th Chords Grid",
            subtitle = "Tap I–ii–iii–IV–V–vi–vii° in any key with Root / 1st / 2nd Inversion & Cadence playback",
            command = MasterJumpCommand(tab = JumpTab.TOOLS, badge = "Tools • Chords", anchorId = "tools:diatonic_chords"),
            keywords = listOf("diatonic triads", "diatonic chords", "roman numerals", "chord grid", "root position", "first inversion", "second inversion"),
            priorityBoost = 4,
        )
        list += MasterSearchItem(
            id = "tools-progression-pad",
            title = "Interactive 4-Slot Chord Progression Pad & Looper",
            subtitle = "Build, loop, arpeggiate & save custom progressions in any key",
            command = MasterJumpCommand(tab = JumpTab.TOOLS, badge = "Tools • Pad", anchorId = "tools:progression_pad"),
            keywords = listOf("progression pad", "chord looper", "4-slot", "custom progression", "ii-v-i", "pop axis", "canon", "50s ballad"),
            priorityBoost = 4,
        )
        list += MasterSearchItem(
            id = "setting-synth-voice",
            title = "Synth Voice & ADSR Timbre Settings",
            subtitle = "Switch between Acoustic Grand, Warm Rhodes & Nylon Pluck overtone profiles",
            command = MasterJumpCommand(tab = JumpTab.TOOLS, badge = "Tools • Setting", anchorId = "tools:synth_voice"),
            keywords = listOf("synth voice", "timbre", "adsr", "instrument sound", "piano sound", "tone", "settings"),
            priorityBoost = 4,
        )
        SynthVoice.entries.forEach { voice ->
            list += MasterSearchItem(
                id = "setting-voice-${voice.id}",
                title = "Synth Voice: ${voice.label} (${voice.tag})",
                subtitle = voice.description,
                command = MasterJumpCommand(tab = JumpTab.TOOLS, badge = "Tools • Voice", anchorId = "tools:synth_voice"),
                keywords = listOf("voice", "synth", "sound", voice.id, voice.label, voice.shortLabel, voice.tag, "settings"),
                priorityBoost = 3,
            )
        }
        list += MasterSearchItem(
            id = "setting-sound-chimes-haptics",
            title = "Sound, Success Chimes & Haptics Preferences",
            subtitle = "Toggle master piano audio, lesson/quiz chimes, and tactile key-tap vibration feedback",
            command = MasterJumpCommand(tab = JumpTab.TOOLS, badge = "Tools • Setting", anchorId = "tools:sound_haptics"),
            keywords = listOf("sound", "audio", "chimes", "sound effects", "sfx", "haptics", "vibration", "tactile", "mute", "feedback", "settings", "preferences"),
            priorityBoost = 4,
        )
        list += MasterSearchItem(
            id = "setting-clef-keylabels",
            title = "Keybed Note Labels & Staff Clef Preferences",
            subtitle = "Switch Treble, Bass, Alto, Tenor or Grand Staff and All / C-Only / Hidden (Exam) key labels",
            command = MasterJumpCommand(tab = JumpTab.TOOLS, badge = "Tools • Setting", anchorId = "tools:clef_labels"),
            keywords = listOf("clef", "staff clef", "keybed labels", "note labels", "piano labels", "exam mode hidden", "c-only", "settings", "preferences"),
            priorityBoost = 4,
        )
        StaffClefMode.entries.forEach { clef ->
            list += MasterSearchItem(
                id = "setting-clef-${clef.id}",
                title = "Staff Clef Setting: ${clef.label}",
                subtitle = "Set notation staff display to ${clef.label} in Tools & Settings",
                command = MasterJumpCommand(tab = JumpTab.TOOLS, badge = "Tools • Clef", anchorId = "tools:clef_labels"),
                keywords = listOf("clef", clef.id, clef.label, clef.shortLabel, "staff", "c-clef", "settings"),
                priorityBoost = 3,
            )
        }
        KeyLabelMode.entries.forEach { kl ->
            list += MasterSearchItem(
                id = "setting-keylabel-${kl.id}",
                title = "Piano Key Labels: ${kl.label}",
                subtitle = "Configure virtual keyboard note label visibility (${kl.label})",
                command = MasterJumpCommand(tab = JumpTab.TOOLS, badge = "Tools • Labels", anchorId = "tools:clef_labels"),
                keywords = listOf("key labels", "note names", kl.id, kl.label, kl.shortLabel, "blind keybed", "settings"),
                priorityBoost = 3,
            )
        }
        list += MasterSearchItem(
            id = "tools-scale-formulas",
            title = "Interactive Scale & Mode Formulas Reference",
            subtitle = "Filter Major/Minor, Church Modes & Pentatonic/Blues formulas and tap any scale to audition",
            command = MasterJumpCommand(tab = JumpTab.TOOLS, badge = "Tools • Scales", anchorId = "tools:scale_formulas"),
            keywords = listOf("scale formulas", "scales", "church modes", "pentatonic", "blues scale", "ionian", "dorian", "phrygian", "lydian", "mixolydian", "aeolian"),
            priorityBoost = 4,
        )
        list += MasterSearchItem(
            id = "tools-fretboard",
            title = "Guitar, Bass & Ukulele Fretboard Visualizer (Capo 0–11)",
            subtitle = "Map scales & chords across 6-string guitar, 4-string bass & ukulele with capo transposition",
            command = MasterJumpCommand(tab = JumpTab.TOOLS, badge = "Tools • Fretboard", anchorId = "tools:fretboard"),
            keywords = listOf("fretboard", "guitar", "bass guitar", "ukulele", "capo", "strings", "standard tuning", "eadgbe", "gcea"),
            priorityBoost = 4,
        )
        FretboardInstrument.entries.forEach { fb ->
            list += MasterSearchItem(
                id = "tools-fretboard-${fb.id}",
                title = "Fretboard Instrument: ${fb.label}",
                subtitle = "${fb.tuningSummary} • Interactive scale & chord neck mapper",
                command = MasterJumpCommand(tab = JumpTab.TOOLS, badge = "Tools • Neck", anchorId = "tools:fretboard"),
                keywords = listOf("fretboard", fb.id, fb.label, fb.shortLabel, fb.tuningSummary),
                priorityBoost = 2,
            )
        }
        list += MasterSearchItem(
            id = "setting-metronome",
            title = "Practice Metronome, Tap Tempo, Swing & Time Signatures",
            subtitle = "40–220 BPM precision pulse with visual beat LEDs, swing toggle, tap tempo & 8 meters",
            command = MasterJumpCommand(tab = JumpTab.TOOLS, badge = "Tools • Metronome", anchorId = "tools:metronome"),
            keywords = listOf("metronome", "bpm", "tempo", "tap tempo", "swing", "time signature", "click track", "pulse", "beat", "settings"),
            priorityBoost = 4,
        )
        MetronomeTimeSignature.entries.forEach { ts ->
            list += MasterSearchItem(
                id = "setting-meter-${ts.id}",
                title = "Metronome Meter: ${ts.label} (${ts.groupingLabel})",
                subtitle = "${ts.beatsPerMeasure} beats per measure • Practice Metronome time signature",
                command = MasterJumpCommand(tab = JumpTab.TOOLS, badge = "Tools • ${ts.label}", anchorId = "tools:metronome"),
                keywords = listOf("metronome", "meter", "time signature", ts.label, ts.groupingLabel, "waltz", "compound", "odd meter", "settings"),
                priorityBoost = 2,
            )
        }
        list += MasterSearchItem(
            id = "setting-drone-concert-a4",
            title = "Sustained Practice Drone & Concert A4 Pitch Calibration (415–444 Hz)",
            subtitle = "12-note root + perfect-fifth drone and Baroque 415 / 432 / Standard 440 / 442 / 444 Hz reference",
            command = MasterJumpCommand(tab = JumpTab.TOOLS, badge = "Tools • Setting", anchorId = "tools:drone_a4"),
            keywords = listOf("drone", "sustained drone", "concert pitch", "a4", "415", "415 hz", "baroque pitch", "432", "432 hz", "440", "440 hz", "442", "442 hz", "444", "444 hz", "calibration", "tuning reference", "settings"),
            priorityBoost = 4,
        )
        list += MasterSearchItem(
            id = "setting-usb-midi",
            title = "Offline USB & Hardware MIDI Keyboard Input",
            subtitle = "Connect plug-and-play USB-OTG MIDI controllers for Guided Lessons, Speed Reader & Ear Lab",
            command = MasterJumpCommand(tab = JumpTab.TOOLS, badge = "Tools • MIDI", anchorId = "tools:usb_midi"),
            keywords = listOf("midi", "usb midi", "midi keyboard", "controller", "otg", "hardware keyboard", "refresh midi", "external midi", "settings"),
            priorityBoost = 4,
        )
        list += MasterSearchItem(
            id = "setting-appearance-theme",
            title = "Appearance, Color Theme & Accessibility Display Mode",
            subtitle = "Choose Midnight, Sheet Paper, High Contrast, E-Ink Paper, or Dyslexia Pastel theme",
            command = MasterJumpCommand(tab = JumpTab.TOOLS, badge = "Tools • Setting", anchorId = "tools:theme_a11y"),
            keywords = listOf("theme", "appearance", "dark mode", "light mode", "color scheme", "display", "high contrast", "e-ink", "eink", "dyslexia", "pastel", "sheet paper", "midnight", "accessibility", "settings"),
            priorityBoost = 4,
        )
        AppThemeMode.entries.forEach { tm ->
            list += MasterSearchItem(
                id = "setting-theme-${tm.id}",
                title = "Theme Mode: ${tm.label} (${tm.subtitle})",
                subtitle = "Switch app color palette to ${tm.label} in Appearance & Accessibility",
                command = MasterJumpCommand(tab = JumpTab.TOOLS, badge = "Tools • Theme", anchorId = "tools:theme_a11y"),
                keywords = listOf("theme", "mode", "color", tm.id, tm.label, tm.subtitle, "appearance", "settings"),
                priorityBoost = 3,
            )
        }
        list += MasterSearchItem(
            id = "setting-backup-encrypted-reset",
            title = "Progress Backup, AES-GCM Encrypted (.mtmenc) Vault & Reset",
            subtitle = "Export/import JSON or password-encrypted .mtmenc backups, verify checksums, or reset all progress",
            command = MasterJumpCommand(tab = JumpTab.TOOLS, badge = "Tools • Backup", anchorId = "tools:backup_safety"),
            keywords = listOf("backup", "restore", "export json", "import json", "encrypted backup", "mtmenc", ".mtmenc", "aes-gcm", "pbkdf2", "checksum", "reset progress", "factory reset", "clear data", "settings"),
            priorityBoost = 4,
        )
        list += MasterSearchItem(
            id = "setting-teacher-csv-report",
            title = "Teacher Progress Report Export (CSV & Plain-Text Share)",
            subtitle = "Export zero-PII curriculum, exam, rhythm & weak-spot summary CSV via Android SAF or Share Sheet",
            command = MasterJumpCommand(tab = JumpTab.TOOLS, badge = "Tools • Export", anchorId = "tools:teacher_csv"),
            keywords = listOf("teacher report", "csv", "export csv", "progress report", "share summary", "classroom report", "spreadsheet"),
            priorityBoost = 3,
        )
        list += MasterSearchItem(
            id = "setting-privacy-self-audit",
            title = "Offline Privacy & Local Storage Self-Audit",
            subtitle = "Verify zero network permissions, zero ad/analytics SDKs, local DataStore isolation & selective clear",
            command = MasterJumpCommand(tab = JumpTab.TOOLS, badge = "Tools • Privacy", anchorId = "tools:privacy_audit"),
            keywords = listOf("privacy audit", "local storage", "zero pii", "no internet", "clear weak spots", "clear exam scores", "clear custom decks", "data safety", "gdpr", "coppa", "settings"),
            priorityBoost = 4,
        )
        list += MasterSearchItem(
            id = "setting-shortcut-keys",
            title = "Settings: Shortcut Keys Customizer",
            subtitle = "Assign, change, or clear keyboard shortcuts for all app elements (A–Z; default none assigned)",
            command = MasterJumpCommand(tab = JumpTab.TOOLS, badge = "Tools • Setting", anchorId = "tools:ShortcutKeysSettingsCard"),
            keywords = listOf("shortcut", "shortcut keys", "shortcuts", "keyboard", "keybindings", "hotkeys", "help", "settings", "remap", "custom keys"),
            priorityBoost = 5,
        )
        list += MasterSearchItem(
            id = "setting-about-privacy-policy-licenses",
            title = "About Solfecraft, Privacy Policy & Open-Source Font Licenses",
            subtitle = "Read full offline Privacy Policy, version info, and SIL OFL / Apache-2.0 / CC0 attributions",
            command = MasterJumpCommand(tab = JumpTab.TOOLS, badge = "Tools • About", anchorId = "tools:about_licenses"),
            keywords = listOf("about", "privacy policy", "version", "terms", "open source licenses", "font licenses", "credits", "legal", "attribution", "settings"),
            priorityBoost = 4,
        )

        // Worksheet PDF templates & WAV Bounce presets
        WorksheetTemplate.entries.forEach { tpl ->
            list += MasterSearchItem(
                id = "tools-pdf-tpl-${tpl.id}",
                title = "Printable PDF Worksheet: ${tpl.label}",
                subtitle = tpl.description,
                command = MasterJumpCommand(tab = JumpTab.TOOLS, badge = "Tools • PDF", anchorId = "tools:PrintableWorksheetCard"),
                keywords = listOf("pdf", "worksheet", "manuscript", "staff paper", "printable", tpl.label, tpl.shortLabel),
                priorityBoost = 2,
            )
        }
        WavBouncePreset.entries.forEach { wav ->
            list += MasterSearchItem(
                id = "tools-wav-preset-${wav.id}",
                title = "16-Bit WAV Audio Bounce: ${wav.title}",
                subtitle = wav.description,
                command = MasterJumpCommand(tab = JumpTab.TOOLS, badge = "Tools • WAV", anchorId = "tools:WavBounceExportCard"),
                keywords = listOf("wav", "audio bounce", "export wav", "44.1 khz", "pcm", wav.shortLabel, wav.title),
                priorityBoost = 2,
            )
        }
        HistoricalTemperament.entries.forEach { temp ->
            list += MasterSearchItem(
                id = "tools-temperament-${temp.name.lowercase()}",
                title = "Historical Temperament: ${temp.name}",
                subtitle = "Compare cent offsets, wolf fifths & pure thirds in Temperament Lab",
                command = MasterJumpCommand(tab = JumpTab.TOOLS, badge = "Tools • Tuning", anchorId = "tools:TemperamentLabCard"),
                keywords = listOf("temperament", "historical tuning", temp.name, "pythagorean", "meantone", "werckmeister", "kirnberger", "vallotti", "young", "equal temperament"),
                priorityBoost = 2,
            )
        }
        PureTuningInterval.entries.forEach { pti ->
            list += MasterSearchItem(
                id = "tools-pure-interval-${pti.name.lowercase()}",
                title = "Just Intonation vs. 12-TET Beat Trainer: ${pti.name}",
                subtitle = "Audition pure ratio vs. equal-tempered acoustic beating",
                command = MasterJumpCommand(tab = JumpTab.TOOLS, badge = "Tools • Just", anchorId = "tools:AcousticTuningTrainerCard"),
                keywords = listOf("just intonation", "acoustic beats", "pure interval", pti.name),
                priorityBoost = 1,
            )
        }

        // =========================================================================
        // 6. ALL 12 CURRICULUM LESSONS, 12 KEYS, SCALES, PROGRESSIONS & TERMS
        // =========================================================================
        MusicTheoryCatalog.curriculumLessons.forEach { lesson ->
            list += MasterSearchItem(
                id = "curriculum-lesson-${lesson.id}",
                title = "${lesson.unitTag}: ${lesson.title}",
                subtitle = "${lesson.pathSubtitle} • ${lesson.formulaBadge}",
                command = MasterJumpCommand(
                    tab = JumpTab.LESSON,
                    badge = "Lesson • ${lesson.unitTag.substringBefore(" •")}",
                    lessonModeName = "GuidedLesson",
                    lessonId = lesson.id,
                ),
                keywords = listOf("lesson", "unit", lesson.id, lesson.unitTag, lesson.title, lesson.pathSubtitle, lesson.formulaBadge),
                priorityBoost = 3,
            )
        }
        MusicTheoryCatalog.transpositionKeys.forEach { tKey ->
            list += MasterSearchItem(
                id = "transposed-key-${tKey.id.lowercase()}",
                title = "Key Practice: ${tKey.majorDisplayName} / ${tKey.minorDisplayName}",
                subtitle = "${tKey.keySignatureSummary} • Open transposed scale lesson in ${tKey.shortLabel}",
                command = MasterJumpCommand(
                    tab = JumpTab.LESSON,
                    badge = "Key • ${tKey.shortLabel}",
                    lessonModeName = "GuidedLesson",
                    transposedKeyId = tKey.id,
                ),
                keywords = listOf("key", tKey.shortLabel, tKey.majorDisplayName, tKey.minorDisplayName, tKey.keySignatureSummary),
                priorityBoost = 2,
            )
        }
        MusicTheoryCatalog.scaleFormulas.distinctBy { it.name }.forEach { sf ->
            list += MasterSearchItem(
                id = "scale-formula-${sf.name.lowercase().replace(Regex("[^a-z0-9]+"), "-")}",
                title = "Scale Formula: ${sf.name}",
                subtitle = "${sf.tag} • Pattern ${sf.pattern} • Degrees ${sf.degrees}",
                command = MasterJumpCommand(
                    tab = JumpTab.TOOLS,
                    badge = "Tools • Scale",
                    anchorId = "tools:scale_formulas",
                    toolsScaleQuery = sf.name.substringBefore(" ("),
                    toolsScaleCategory = sf.category,
                ),
                keywords = listOf("scale", "formula", "mode", sf.name, sf.tag, sf.pattern, sf.degrees, sf.category.label),
                priorityBoost = 2,
            )
        }
        MusicTheoryCatalog.progressionPresets.forEach { preset ->
            list += MasterSearchItem(
                id = "progression-preset-${preset.id}",
                title = "Chord Progression Preset: ${preset.name} (${preset.tag})",
                subtitle = preset.description,
                command = MasterJumpCommand(tab = JumpTab.TOOLS, badge = "Tools • Pad", anchorId = "tools:progression_pad"),
                keywords = listOf("progression", "chord progression", preset.id, preset.name, preset.tag, preset.description),
                priorityBoost = 2,
            )
        }
        MusicalTermsCatalog.allTerms.forEach { term ->
            list += MasterSearchItem(
                id = "musical-term-${term.id}",
                title = "${term.term} (${term.language} • ${term.category.label})",
                subtitle = "Grade ${term.grade}: ${term.shortMeaning}",
                command = MasterJumpCommand(
                    tab = JumpTab.LESSON,
                    badge = "Terms • G${term.grade}",
                    lessonModeName = "TermsLab",
                    termsSubModeIndex = 0,
                    termsInitialQuery = term.term,
                ),
                keywords = listOf("term", "glossary", term.term, term.language, term.category.label, term.shortMeaning, term.symbolHint, "grade ${term.grade}"),
                priorityBoost = 1,
            )
        }

        // =========================================================================
        // 7. ALL 96 FLAGSHIP FEATURES (305–400) ACROSS PILLARS 1–8 + LICENSES + HUB
        // =========================================================================
        Pillar1AcousticInstrumentsEngine.banks.forEach { bank ->
            list += MasterSearchItem(
                id = "feature-${bank.featureId}",
                title = "Feature #${bank.featureId}: ${bank.name}",
                subtitle = "Pillar 1 • ${bank.family} • ${bank.license} (${bank.sourceTag}) • Safe-SPL ${bank.maxLufs} LUFS",
                command = MasterJumpCommand(tab = JumpTab.TOOLS, badge = "Tools • #${bank.featureId}", anchorId = "tools:pillar1", featureId400 = bank.featureId),
                keywords = listOf("feature ${bank.featureId}", "#${bank.featureId}", "f${bank.featureId}", "pillar 1", "instrument", bank.id, bank.name, bank.family, bank.license, bank.sourceTag),
                priorityBoost = 3,
            )
        }
        Pillar2OfflineAiEngines.modules.forEach { mod ->
            list += MasterSearchItem(
                id = "feature-${mod.featureId}",
                title = "Feature #${mod.featureId}: ${mod.title}",
                subtitle = "Pillar 2 Offline AI • ${mod.runtime} • ${mod.license} • ${mod.summaryOutput}",
                command = MasterJumpCommand(tab = JumpTab.TOOLS, badge = "Tools • #${mod.featureId}", anchorId = "tools:pillar2", featureId400 = mod.featureId),
                keywords = listOf("feature ${mod.featureId}", "#${mod.featureId}", "f${mod.featureId}", "pillar 2", "offline ai", "litert", "tflite", mod.id, mod.title, mod.runtime, mod.license),
                priorityBoost = 3,
            )
        }
        Pillar3PublicDomainScoresEngine.corpora.forEach { corp ->
            list += MasterSearchItem(
                id = "feature-${corp.featureId}",
                title = "Feature #${corp.featureId}: ${corp.title}",
                subtitle = "Pillar 3 Public Domain • ${corp.composerOrOrigin} (${corp.year}) • ${corp.license}",
                command = MasterJumpCommand(tab = JumpTab.TOOLS, badge = "Tools • #${corp.featureId}", anchorId = "tools:pillar3", featureId400 = corp.featureId),
                keywords = listOf("feature ${corp.featureId}", "#${corp.featureId}", "f${corp.featureId}", "pillar 3", "public domain", "anthology", "scores", corp.id, corp.title, corp.composerOrOrigin, "${corp.year}", corp.license),
                priorityBoost = 3,
            )
        }
        Pillar4AcousticsPart1Engine.modules.forEach { stem ->
            list += MasterSearchItem(
                id = "feature-${stem.featureId}",
                title = "Feature #${stem.featureId}: ${stem.title}",
                subtitle = "Pillar 4 Acoustics • RT60 ${stem.rt60Seconds}s • ${stem.targetLufs} LUFS • ${stem.license}",
                command = MasterJumpCommand(tab = JumpTab.TOOLS, badge = "Tools • #${stem.featureId}", anchorId = "tools:pillar4_part1", featureId400 = stem.featureId),
                keywords = listOf("feature ${stem.featureId}", "#${stem.featureId}", "f${stem.featureId}", "pillar 4", "convolution ir", "reverb", "rt60", stem.id, stem.title, stem.license),
                priorityBoost = 3,
            )
        }
        Pillar4AcousticsPart2Engine.stems.forEach { stem ->
            list += MasterSearchItem(
                id = "feature-${stem.featureId}",
                title = "Feature #${stem.featureId}: ${stem.title}",
                subtitle = "Pillar 4 Groove/Timbre • Meter ${stem.meter} • ${stem.targetLufs} LUFS • ${stem.license}",
                command = MasterJumpCommand(tab = JumpTab.TOOLS, badge = "Tools • #${stem.featureId}", anchorId = "tools:pillar4_part2", featureId400 = stem.featureId),
                keywords = listOf("feature ${stem.featureId}", "#${stem.featureId}", "f${stem.featureId}", "pillar 4", "groove stem", "safe spl", stem.id, stem.title, stem.meter, stem.license),
                priorityBoost = 3,
            )
        }
        Pillar5EngravingFontsEngine.assets.forEach { asset ->
            list += MasterSearchItem(
                id = "feature-${asset.featureId}",
                title = "Feature #${asset.featureId}: ${asset.title}",
                subtitle = "Pillar 5 Engraving • ${asset.format} • ${asset.license} (${asset.budgetMb} MB cap)",
                command = MasterJumpCommand(tab = JumpTab.TOOLS, badge = "Tools • #${asset.featureId}", anchorId = "tools:pillar5", featureId400 = asset.featureId),
                keywords = listOf("feature ${asset.featureId}", "#${asset.featureId}", "f${asset.featureId}", "pillar 5", "smufl", "engraving", "font", "charts", asset.id, asset.title, asset.format, asset.license),
                priorityBoost = 3,
            )
        }
        Pillar6DictionaryCorporaEngine.corpora.forEach { corp ->
            list += MasterSearchItem(
                id = "feature-${corp.featureId}",
                title = "Feature #${corp.featureId}: ${corp.title}",
                subtitle = "Pillar 6 Knowledge Corpus • ${corp.languageCount} language(s) • Trademark-neutral",
                command = MasterJumpCommand(tab = JumpTab.TOOLS, badge = "Tools • #${corp.featureId}", anchorId = "tools:pillar6", featureId400 = corp.featureId),
                keywords = listOf("feature ${corp.featureId}", "#${corp.featureId}", "f${corp.featureId}", "pillar 6", "corpus", "encyclopedia", "dictionary", "ipa", corp.id, corp.title),
                priorityBoost = 3,
            )
        }
        Pillar7StudioAccessibilityEngine.modules.forEach { ux ->
            list += MasterSearchItem(
                id = "feature-${ux.featureId}",
                title = "Feature #${ux.featureId}: ${ux.title}",
                subtitle = "Pillar 7 Studio UX & Accessibility • ${ux.wcagRef} • Zero-PII",
                command = MasterJumpCommand(tab = JumpTab.TOOLS, badge = "Tools • #${ux.featureId}", anchorId = "tools:pillar7", featureId400 = ux.featureId),
                keywords = listOf("feature ${ux.featureId}", "#${ux.featureId}", "f${ux.featureId}", "pillar 7", "accessibility", "studio ux", ux.id, ux.title, ux.wcagRef),
                priorityBoost = 3,
            )
        }
        Pillar8GovernancePrintEngine.modules.forEach { gov ->
            list += MasterSearchItem(
                id = "feature-${gov.featureId}",
                title = "Feature #${gov.featureId}: ${gov.title}",
                subtitle = "Pillar 8 Governance & 400/400 Parity • 100% Offline Verified",
                command = MasterJumpCommand(tab = JumpTab.TOOLS, badge = "Tools • #${gov.featureId}", anchorId = "tools:pillar8", featureId400 = gov.featureId),
                keywords = listOf("feature ${gov.featureId}", "#${gov.featureId}", "f${gov.featureId}", "pillar 8", "governance", "400/400", gov.id, gov.title),
                priorityBoost = 3,
            )
        }
        BundledAssetLicenseInspector.notices.forEachIndexed { idx, notice ->
            list += MasterSearchItem(
                id = "bundled-license-${notice.id}",
                title = "Bundled Asset: ${notice.title} (${notice.licenseId})",
                subtitle = "Asset: ${notice.assetPath} • sha256:${notice.sha256Prefix}",
                command = MasterJumpCommand(
                    tab = JumpTab.TOOLS,
                    badge = "License • ${notice.licenseId}",
                    anchorId = "tools:bundled_license_inspector",
                    featureId400 = 1000 + idx,
                ),
                keywords = listOf("bundled asset", "open license", "spdx", notice.id, notice.title, notice.licenseId, notice.assetPath, notice.sha256Prefix),
                priorityBoost = 3,
            )
        }
        StudioHubCatalog.entries.forEach { entry ->
            val jumpTab = when (entry.targetTab) {
                StudioHubCatalog.StudioTabTarget.PATH -> JumpTab.PATH
                StudioHubCatalog.StudioTabTarget.LESSON -> JumpTab.LESSON
                StudioHubCatalog.StudioTabTarget.HARMONY -> JumpTab.HARMONY
                StudioHubCatalog.StudioTabTarget.TOOLS -> JumpTab.TOOLS
            }
            val anchor = when (entry.id) {
                "plan-p1-instruments" -> "tools:pillar1"
                "plan-p2-offline-ai" -> "tools:pillar2"
                "plan-p3-pd-scores" -> "tools:pillar3"
                "plan-p4-acoustics-grooves" -> "tools:pillar4_part1"
                "plan-p4b-grooves-spl" -> "tools:pillar4_part2"
                "plan-p5-smufl-braille" -> "tools:pillar5"
                "plan-p6-dictionaries-exams" -> "tools:pillar6"
                "plan-p7-studio-hub-ux" -> "tools:pillar7"
                "plan-p8-governance-print" -> "tools:pillar8"
                else -> null
            }
            list += MasterSearchItem(
                id = "studio-hub-${entry.id}",
                title = entry.title,
                subtitle = "${entry.phaseRange} • ${entry.featureCount} features",
                command = MasterJumpCommand(
                    tab = jumpTab,
                    badge = "${jumpTab.label} • Studio",
                    anchorId = anchor,
                    lessonModeName = if (jumpTab == JumpTab.LESSON) "RhythmDrill" else null,
                ),
                keywords = entry.keywords + listOf(entry.phaseRange, entry.category.label),
                priorityBoost = 1,
            )
        }

        // =========================================================================
        // 8. ALL 354 INDIVIDUAL PER-CARD SCREEN ITEMS ACROSS ALL 4 SCREENS
        // =========================================================================
        list.addAll(MasterSearchScreenItems.items)

        return list
    }
}
