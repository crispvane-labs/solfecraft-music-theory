package au.curatedtech.musictheorymaster.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import au.curatedtech.musictheorymaster.audio.AudioFeedbackPreferences
import au.curatedtech.musictheorymaster.audio.MetronomeTimeSignature
import au.curatedtech.musictheorymaster.audio.SynthVoice
import au.curatedtech.musictheorymaster.model.CustomDeckImportResult
import au.curatedtech.musictheorymaster.model.CustomProgressionPreset
import au.curatedtech.musictheorymaster.model.CustomStudyDeck
import au.curatedtech.musictheorymaster.model.CustomStudyDeckEngine
import au.curatedtech.musictheorymaster.model.KeyLabelMode
import au.curatedtech.musictheorymaster.model.MockExamScorer
import au.curatedtech.musictheorymaster.model.MusicTheoryCatalog
import au.curatedtech.musictheorymaster.model.ProgressionBuilderEngine
import au.curatedtech.musictheorymaster.model.ProgressionSlot
import au.curatedtech.musictheorymaster.model.ShortcutKeysEngine
import au.curatedtech.musictheorymaster.model.StaffClefMode
import au.curatedtech.musictheorymaster.ui.theme.AppThemeMode
import au.curatedtech.musictheorymaster.widget.PinnedToolsLauncherWidgetProvider
import au.curatedtech.musictheorymaster.widget.StreakMicroDrillWidgetProvider
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.io.IOException
import java.time.Instant
import java.time.LocalDate
import java.time.temporal.ChronoUnit
import kotlin.math.roundToInt

private val Context.cadenceDataStore by preferencesDataStore(name = "cadence_progress")

data class UserProgress(
    val xpTotal: Int = 1280,
    val dailyXpEarned: Int = 45,
    val dailyTargetXp: Int = 60,
    val dailyExercisesDone: Int = 4,
    val dailyTargetExercises: Int = 5,
    val streakDays: Int = 14,
    val notesIdentified: Int = 142,
    val scalesMastered: Int = 6,
    val earCorrect: Int = 91,
    val earTotal: Int = 100,
    val currentScaleStepIndex: Int = 1,
    val soundEnabled: Boolean = true,
    val chimesEnabled: Boolean = true,
    val hapticsEnabled: Boolean = true,
    val activeLessonId: String = "unit_3_major_scale",
    val completedLessonIds: Set<String> = setOf("unit_1_staff", "unit_2_intervals"),
    val lessonSteps: Map<String, Int> = emptyMap(),
    val activeKeyId: String = "C",
    val transposedSteps: Map<String, Int> = emptyMap(),
    val synthVoiceId: String = SynthVoice.AcousticGrand.id,
    val bestSpeedScore: Int = 0,
    val bestSpeedAccuracy: Int = 0,
    val reminderEnabled: Boolean = false,
    val reminderHour: Int = 19,
    val reminderMinute: Int = 30,
    val lastPracticeDateIso: String = "",
    val dailyCounterDateIso: String = "",
    val practicedDatesIso: Set<String> = emptySet(),
    val metronomeTimeSignatureId: String = MetronomeTimeSignature.FourFour.id,
    val bestRhythmAccuracy: Int = 0,
    val rhythmDrillsCompleted: Int = 0,
    val bestDictationAccuracy: Int = 0,
    val bestRhythmCombo: Int = 0,
    val completedTwoBarIds: Set<String> = emptySet(),
    val staffClefModeId: String = StaffClefMode.Treble.id,
    val learnerName: String = "",
    val keyLabelModeId: String = KeyLabelMode.All.id,
    val weakSpotRecords: List<WeakSpotRecord> = emptyList(),
    val bestExamScores: Map<Int, Int> = emptyMap(),
    val savedCustomProgressions: List<CustomProgressionPreset> = emptyList(),
    val savedCustomDecks: List<CustomStudyDeck> = emptyList(),
    val concertA4Hz: Int = 440,
    val themeModeId: String = AppThemeMode.MidnightDark.id,
    val pinnedFeatureIds: List<String> = emptyList(),
    val shortcutKeyBindings: Map<String, String> = ShortcutKeysEngine.DEFAULT_BINDINGS,
) {
    val pinnedFeatureIdSet: Set<String>
        get() = pinnedFeatureIds.toSet()
    val themeMode: AppThemeMode
        get() = AppThemeMode.byId(themeModeId)

    val dueWeakSpots: List<WeakSpotRecord>
        get() = WeakSpotTracker.dueRecords(weakSpotRecords)

    val synthVoice: SynthVoice
        get() = SynthVoice.byId(synthVoiceId)

    val staffClefMode: StaffClefMode
        get() = StaffClefMode.byId(staffClefModeId)

    val keyLabelMode: KeyLabelMode
        get() = KeyLabelMode.byId(keyLabelModeId)

    val learnerDisplayName: String
        get() = LearnerProfileSanitizer.displayNameOrDefault(learnerName)

    val learnerInitials: String
        get() = LearnerProfileSanitizer.initialsFor(learnerName)

    val metronomeTimeSignature: MetronomeTimeSignature
        get() = MetronomeTimeSignature.byId(metronomeTimeSignatureId)

    val audioFeedback: AudioFeedbackPreferences
        get() = AudioFeedbackPreferences(
            soundEnabled = soundEnabled,
            chimesEnabled = chimesEnabled,
            hapticsEnabled = hapticsEnabled,
        )

    val dailyProgressFraction: Float
        get() = (dailyXpEarned.toFloat() / dailyTargetXp.coerceAtLeast(1)).coerceIn(0f, 1f)

    val dailyPercentInt: Int
        get() = (dailyProgressFraction * 100f).roundToInt()

    val xpLeftToday: Int
        get() = (dailyTargetXp - dailyXpEarned).coerceAtLeast(0)

    val earAccuracyPercent: Int
        get() = ((earCorrect.toFloat() / earTotal.coerceAtLeast(1)) * 100f).roundToInt().coerceIn(0, 100)

    fun stepIndexFor(lessonId: String, keyId: String = "C"): Int =
        if (keyId != "C" && MusicTheoryCatalog.lessonById(lessonId).supportsTransposition) {
            transposedSteps["${lessonId}_$keyId"] ?: 0
        } else if (lessonId == activeLessonId) {
            lessonSteps[lessonId] ?: currentScaleStepIndex
        } else {
            lessonSteps[lessonId] ?: MusicTheoryCatalog.lessonById(lessonId).defaultStepIndex
        }
}

class ProgressRepository(
    private val context: Context,
    private val todayProvider: () -> LocalDate = { LocalDate.now() },
    private val dataStore: DataStore<Preferences> = context.cadenceDataStore,
) {

    private object Keys {
        val XP_TOTAL = intPreferencesKey("xp_total")
        val DAILY_XP = intPreferencesKey("daily_xp_earned")
        val DAILY_DONE = intPreferencesKey("daily_exercises_done")
        val STREAK_DAYS = intPreferencesKey("streak_days")
        val NOTES_IDENTIFIED = intPreferencesKey("notes_identified")
        val SCALES_MASTERED = intPreferencesKey("scales_mastered")
        val EAR_CORRECT = intPreferencesKey("ear_correct")
        val EAR_TOTAL = intPreferencesKey("ear_total")
        val SCALE_STEP_INDEX = intPreferencesKey("scale_step_index")
        val SOUND_ENABLED = booleanPreferencesKey("sound_enabled")
        val CHIMES_ENABLED = booleanPreferencesKey("chimes_enabled")
        val HAPTICS_ENABLED = booleanPreferencesKey("haptics_enabled")
        val ACTIVE_LESSON_ID = stringPreferencesKey("active_lesson_id")
        val ACTIVE_KEY_ID = stringPreferencesKey("active_key_id")
        val COMPLETED_LESSON_IDS = stringSetPreferencesKey("completed_lesson_ids")
        val SYNTH_VOICE_ID = stringPreferencesKey("synth_voice_id")
        val BEST_SPEED_SCORE = intPreferencesKey("best_speed_score")
        val BEST_SPEED_ACCURACY = intPreferencesKey("best_speed_accuracy")
        val REMINDER_ENABLED = booleanPreferencesKey("reminder_enabled")
        val REMINDER_HOUR = intPreferencesKey("reminder_hour")
        val REMINDER_MINUTE = intPreferencesKey("reminder_minute")
        val LAST_PRACTICE_DATE = stringPreferencesKey("last_practice_date")
        val DAILY_COUNTER_DATE = stringPreferencesKey("daily_counter_date")
        val PRACTICED_DATES = stringSetPreferencesKey("practiced_dates")
        val DAILY_TARGET_XP = intPreferencesKey("daily_target_xp")
        val METRONOME_METER_ID = stringPreferencesKey("metronome_meter_id")
        val BEST_RHYTHM_ACCURACY = intPreferencesKey("best_rhythm_accuracy")
        val RHYTHM_DRILLS_COMPLETED = intPreferencesKey("rhythm_drills_completed")
        val BEST_DICTATION_ACCURACY = intPreferencesKey("best_dictation_accuracy")
        val BEST_RHYTHM_COMBO = intPreferencesKey("best_rhythm_combo")
        val COMPLETED_TWO_BAR_IDS = stringSetPreferencesKey("completed_two_bar_ids")
        val STAFF_CLEF_MODE_ID = stringPreferencesKey("staff_clef_mode_id")
        val LEARNER_NAME = stringPreferencesKey("learner_name")
        val KEY_LABEL_MODE_ID = stringPreferencesKey("key_label_mode_id")
        val WEAK_SPOTS_SERIALIZED = stringPreferencesKey("weak_spot_stats_v1")
        val BEST_EXAM_SCORES = stringPreferencesKey("best_exam_scores")
        val CUSTOM_PROGRESSIONS_SERIALIZED = stringPreferencesKey("custom_progressions_v1")
        val CUSTOM_DECKS_SERIALIZED = stringPreferencesKey("custom_decks_v1")
        val CONCERT_A4_HZ = intPreferencesKey("concert_a4_hz")
        val THEME_MODE_ID = stringPreferencesKey("theme_mode_id")
        val STUDIO_PROFILES_JSON = stringPreferencesKey("studio_profiles_v1")
        val STUDIO_PIN_RECORD = stringPreferencesKey("studio_pin_v1")
        val SECURITY_AUDIT_LOG = stringPreferencesKey("security_audit_log_v1")
        val PINNED_FEATURE_IDS = stringPreferencesKey("pinned_feature_ids_v1")
        val SHORTCUT_KEY_BINDINGS = stringPreferencesKey("shortcut_key_bindings_v1")

        fun lessonStepKey(lessonId: String) = intPreferencesKey("lesson_step_$lessonId")
        fun transposedStepKey(lessonId: String, keyId: String) = intPreferencesKey("lesson_step_${lessonId}_$keyId")
    }

    private fun readStreakSnapshot(prefs: Preferences): DailyStreakSnapshot =
        DailyStreakSnapshot(
            dailyXpEarned = prefs[Keys.DAILY_XP] ?: 45,
            dailyExercisesDone = prefs[Keys.DAILY_DONE] ?: 4,
            streakDays = prefs[Keys.STREAK_DAYS] ?: 14,
            lastPracticeDateIso = prefs[Keys.LAST_PRACTICE_DATE] ?: "",
            dailyCounterDateIso = prefs[Keys.DAILY_COUNTER_DATE] ?: "",
            practicedDatesIso = prefs[Keys.PRACTICED_DATES] ?: emptySet(),
        )

    private fun writeStreakSnapshot(
        prefs: MutablePreferences,
        snapshot: DailyStreakSnapshot,
    ) {
        prefs[Keys.DAILY_XP] = snapshot.dailyXpEarned
        prefs[Keys.DAILY_DONE] = snapshot.dailyExercisesDone
        prefs[Keys.STREAK_DAYS] = snapshot.streakDays
        prefs[Keys.LAST_PRACTICE_DATE] = snapshot.lastPracticeDateIso
        prefs[Keys.DAILY_COUNTER_DATE] = snapshot.dailyCounterDateIso
        prefs[Keys.PRACTICED_DATES] = snapshot.practicedDatesIso
    }

    val progressFlow: Flow<UserProgress> = dataStore.data
        .catch { e -> if (e is IOException) emit(emptyPreferences()) else throw e }
        .map { prefs -> mapPrefsToUserProgress(prefs) }

    val studioProfilesFlow: Flow<List<StudioProfileSummary>> = dataStore.data
        .catch { e -> if (e is IOException) emit(emptyPreferences()) else throw e }
        .map { prefs ->
            val current = mapPrefsToUserProgress(prefs)
            StudioProfileEngine.toSummaries(prefs[Keys.STUDIO_PROFILES_JSON], current)
        }

    val studioPinStatusFlow: Flow<StudioPinStatus> = dataStore.data
        .catch { e -> if (e is IOException) emit(emptyPreferences()) else throw e }
        .map { prefs ->
            val rec = StudioSecurityLockEngine.decodePinRecord(prefs[Keys.STUDIO_PIN_RECORD])
            StudioPinStatus(
                isEnabled = rec != null,
                failedAttempts = rec?.failedAttempts ?: 0,
                lockoutUntilEpochMs = rec?.lockoutUntilEpochMs ?: 0L,
            )
        }

    val securityAuditFlow: Flow<SecurityAuditSnapshot> = dataStore.data
        .catch { e -> if (e is IOException) emit(emptyPreferences()) else throw e }
        .map { prefs ->
            val raw = prefs[Keys.SECURITY_AUDIT_LOG]
            if (raw.isNullOrBlank()) {
                SecurityAuditSnapshot(entries = emptyList(), chainVerified = true)
            } else {
                val entries = StudioSecurityLockEngine.decodeAuditLog(raw)
                if (entries == null) {
                    SecurityAuditSnapshot(entries = emptyList(), chainVerified = false)
                } else {
                    SecurityAuditSnapshot(
                        entries = entries,
                        chainVerified = StudioSecurityLockEngine.verifyAuditChain(entries),
                    )
                }
            }
        }

    private fun mapPrefsToUserProgress(prefs: Preferences): UserProgress {
        val activeLessonId = prefs[Keys.ACTIVE_LESSON_ID] ?: "unit_3_major_scale"
        val activeKeyId = prefs[Keys.ACTIVE_KEY_ID] ?: "C"
        val stepsMap = MusicTheoryCatalog.curriculumLessons.associate { lesson ->
            val fallback = if (lesson.id == "unit_3_major_scale") {
                prefs[Keys.SCALE_STEP_INDEX] ?: lesson.defaultStepIndex
            } else {
                lesson.defaultStepIndex
            }
            lesson.id to (prefs[Keys.lessonStepKey(lesson.id)] ?: fallback)
        }
        val transposedMap = buildMap {
            MusicTheoryCatalog.curriculumLessons.filter { it.supportsTransposition }.forEach { lesson ->
                MusicTheoryCatalog.transpositionKeys.filter { it.id != "C" }.forEach { key ->
                    val stored = prefs[Keys.transposedStepKey(lesson.id, key.id)] ?: 0
                    put("${lesson.id}_${key.id}", stored)
                }
            }
        }
        val activeStep = stepsMap[activeLessonId] ?: (prefs[Keys.SCALE_STEP_INDEX] ?: 1)
        val reconciled = DailyStreakTracker.reconcileForDate(
            snapshot = readStreakSnapshot(prefs),
            today = todayProvider(),
        )
        val goalPreset = DailyGoalPreset.fromXp(
            prefs[Keys.DAILY_TARGET_XP] ?: DailyGoalPreset.Regular.xpTarget,
        )
        return UserProgress(
            xpTotal = prefs[Keys.XP_TOTAL] ?: 1280,
            dailyXpEarned = reconciled.dailyXpEarned,
            dailyTargetXp = goalPreset.xpTarget,
            dailyExercisesDone = reconciled.dailyExercisesDone,
            dailyTargetExercises = goalPreset.exerciseTarget,
            streakDays = reconciled.streakDays,
            notesIdentified = prefs[Keys.NOTES_IDENTIFIED] ?: 142,
            scalesMastered = prefs[Keys.SCALES_MASTERED] ?: 6,
            earCorrect = prefs[Keys.EAR_CORRECT] ?: 91,
            earTotal = prefs[Keys.EAR_TOTAL] ?: 100,
            currentScaleStepIndex = activeStep,
            soundEnabled = prefs[Keys.SOUND_ENABLED] ?: true,
            chimesEnabled = prefs[Keys.CHIMES_ENABLED] ?: true,
            hapticsEnabled = prefs[Keys.HAPTICS_ENABLED] ?: true,
            activeLessonId = activeLessonId,
            completedLessonIds = prefs[Keys.COMPLETED_LESSON_IDS] ?: setOf("unit_1_staff", "unit_2_intervals"),
            lessonSteps = stepsMap,
            activeKeyId = activeKeyId,
            transposedSteps = transposedMap,
            synthVoiceId = prefs[Keys.SYNTH_VOICE_ID] ?: SynthVoice.AcousticGrand.id,
            bestSpeedScore = prefs[Keys.BEST_SPEED_SCORE] ?: 0,
            bestSpeedAccuracy = prefs[Keys.BEST_SPEED_ACCURACY] ?: 0,
            reminderEnabled = prefs[Keys.REMINDER_ENABLED] ?: false,
            reminderHour = (prefs[Keys.REMINDER_HOUR] ?: 19).coerceIn(0, 23),
            reminderMinute = (prefs[Keys.REMINDER_MINUTE] ?: 30).coerceIn(0, 59),
            lastPracticeDateIso = reconciled.lastPracticeDateIso,
            dailyCounterDateIso = reconciled.dailyCounterDateIso,
            practicedDatesIso = reconciled.practicedDatesIso,
            metronomeTimeSignatureId = prefs[Keys.METRONOME_METER_ID] ?: MetronomeTimeSignature.FourFour.id,
            bestRhythmAccuracy = prefs[Keys.BEST_RHYTHM_ACCURACY] ?: 0,
            rhythmDrillsCompleted = prefs[Keys.RHYTHM_DRILLS_COMPLETED] ?: 0,
            bestDictationAccuracy = prefs[Keys.BEST_DICTATION_ACCURACY] ?: 0,
            bestRhythmCombo = prefs[Keys.BEST_RHYTHM_COMBO] ?: 0,
            completedTwoBarIds = prefs[Keys.COMPLETED_TWO_BAR_IDS] ?: emptySet(),
            staffClefModeId = StaffClefMode.byId(prefs[Keys.STAFF_CLEF_MODE_ID] ?: StaffClefMode.Treble.id).id,
            learnerName = LearnerProfileSanitizer.sanitizeLearnerName(prefs[Keys.LEARNER_NAME] ?: ""),
            keyLabelModeId = KeyLabelMode.byId(prefs[Keys.KEY_LABEL_MODE_ID] ?: KeyLabelMode.All.id).id,
            weakSpotRecords = WeakSpotTracker.decode(prefs[Keys.WEAK_SPOTS_SERIALIZED] ?: ""),
            bestExamScores = MockExamScorer.decodeExamScores(prefs[Keys.BEST_EXAM_SCORES] ?: ""),
            savedCustomProgressions = ProgressionBuilderEngine.decodePresets(
                prefs[Keys.CUSTOM_PROGRESSIONS_SERIALIZED] ?: "",
            ),
            savedCustomDecks = CustomStudyDeckEngine.decodeDecksCompact(
                prefs[Keys.CUSTOM_DECKS_SERIALIZED] ?: "",
            ),
            concertA4Hz = (prefs[Keys.CONCERT_A4_HZ] ?: 440).coerceIn(415, 444),
            themeModeId = AppThemeMode.byId(prefs[Keys.THEME_MODE_ID] ?: AppThemeMode.MidnightDark.id).id,
            pinnedFeatureIds = PinnedFeaturesCodec.decode(prefs[Keys.PINNED_FEATURE_IDS]),
            shortcutKeyBindings = ShortcutKeysEngine.decode(prefs[Keys.SHORTCUT_KEY_BINDINGS]),
        )
    }

    suspend fun syncDailyRollover(today: LocalDate = todayProvider()) {
        dataStore.edit { prefs ->
            val raw = readStreakSnapshot(prefs)
            val reconciled = DailyStreakTracker.reconcileForDate(raw, today)
            val unseeded = prefs[Keys.DAILY_COUNTER_DATE].isNullOrEmpty()
            if (unseeded || raw != reconciled) {
                writeStreakSnapshot(prefs, reconciled)
            }
        }
        StreakMicroDrillWidgetProvider.requestUpdate(context)
    }

    suspend fun selectTranspositionKey(keyId: String) {
        val validKey = MusicTheoryCatalog.transpositionKeyById(keyId)
        dataStore.edit { prefs ->
            prefs[Keys.ACTIVE_KEY_ID] = validKey.id
        }
    }

    suspend fun selectTransposedLesson(lessonId: String, keyId: String) {
        val validLesson = MusicTheoryCatalog.lessonById(lessonId)
        val validKey = MusicTheoryCatalog.transpositionKeyById(keyId)
        dataStore.edit { prefs ->
            prefs[Keys.ACTIVE_LESSON_ID] = validLesson.id
            prefs[Keys.ACTIVE_KEY_ID] = validKey.id
        }
    }

    suspend fun selectLesson(lessonId: String) {
        val validLesson = MusicTheoryCatalog.lessonById(lessonId)
        dataStore.edit { prefs ->
            prefs[Keys.ACTIVE_LESSON_ID] = validLesson.id
            val existingStep = prefs[Keys.lessonStepKey(validLesson.id)]
                ?: if (validLesson.id == "unit_3_major_scale") {
                    prefs[Keys.SCALE_STEP_INDEX] ?: validLesson.defaultStepIndex
                } else {
                    validLesson.defaultStepIndex
                }
            val resetIfFinished = if (existingStep >= validLesson.steps.size) 0 else existingStep
            prefs[Keys.lessonStepKey(validLesson.id)] = resetIfFinished
            prefs[Keys.SCALE_STEP_INDEX] = resetIfFinished
        }
    }

    suspend fun recordLessonStepCorrect(
        lessonId: String,
        nextStepIndex: Int,
        completedLesson: Boolean,
        keyId: String = "C",
    ) {
        val baseLesson = MusicTheoryCatalog.lessonById(lessonId)
        val isTransposed = keyId != "C" && baseLesson.supportsTransposition
        dataStore.edit { prefs ->
            val xpGain = if (completedLesson) 20 else 10
            val updated = DailyStreakTracker.recordPracticeActivity(
                snapshot = readStreakSnapshot(prefs),
                today = todayProvider(),
                xpGain = xpGain,
                exercisesIncrement = if (completedLesson) 1 else 0,
            )
            writeStreakSnapshot(prefs, updated)
            prefs[Keys.XP_TOTAL] = (prefs[Keys.XP_TOTAL] ?: 1280) + xpGain
            prefs[Keys.NOTES_IDENTIFIED] = (prefs[Keys.NOTES_IDENTIFIED] ?: 142) + 1
            prefs[Keys.ACTIVE_LESSON_ID] = lessonId
            if (isTransposed) {
                prefs[Keys.ACTIVE_KEY_ID] = keyId
                prefs[Keys.transposedStepKey(lessonId, keyId)] = nextStepIndex
            } else {
                prefs[Keys.SCALE_STEP_INDEX] = nextStepIndex
                prefs[Keys.lessonStepKey(lessonId)] = nextStepIndex
            }
            if (completedLesson) {
                if (!isTransposed) {
                    val prevCompleted = prefs[Keys.COMPLETED_LESSON_IDS] ?: setOf("unit_1_staff", "unit_2_intervals")
                    prefs[Keys.COMPLETED_LESSON_IDS] = prevCompleted + lessonId
                }
                prefs[Keys.SCALES_MASTERED] = (prefs[Keys.SCALES_MASTERED] ?: 6) + 1
            }
        }
        StreakMicroDrillWidgetProvider.requestUpdate(context)
    }

    suspend fun recordScaleStepCorrect(nextStepIndex: Int, completedScale: Boolean) {
        recordLessonStepCorrect(
            lessonId = "unit_3_major_scale",
            nextStepIndex = nextStepIndex,
            completedLesson = completedScale,
        )
    }

    suspend fun recordSpeedDrillResult(correctCount: Int, totalAttempts: Int) {
        val accuracy = if (totalAttempts > 0) {
            ((correctCount.toFloat() / totalAttempts.toFloat()) * 100f).roundToInt().coerceIn(0, 100)
        } else {
            0
        }
        val xpGain = (correctCount * 4).coerceAtLeast(5)
        dataStore.edit { prefs ->
            val updated = DailyStreakTracker.recordPracticeActivity(
                snapshot = readStreakSnapshot(prefs),
                today = todayProvider(),
                xpGain = xpGain,
                exercisesIncrement = 1,
            )
            writeStreakSnapshot(prefs, updated)
            prefs[Keys.XP_TOTAL] = (prefs[Keys.XP_TOTAL] ?: 1280) + xpGain
            prefs[Keys.NOTES_IDENTIFIED] = (prefs[Keys.NOTES_IDENTIFIED] ?: 142) + correctCount
            val prevBestScore = prefs[Keys.BEST_SPEED_SCORE] ?: 0
            if (correctCount > prevBestScore) {
                prefs[Keys.BEST_SPEED_SCORE] = correctCount
            }
            val prevBestAcc = prefs[Keys.BEST_SPEED_ACCURACY] ?: 0
            if (accuracy > prevBestAcc) {
                prefs[Keys.BEST_SPEED_ACCURACY] = accuracy
            }
        }
        StreakMicroDrillWidgetProvider.requestUpdate(context)
    }

    suspend fun recordRhythmDrillResult(
        accuracyPercent: Int,
        xpGain: Int,
        isDictation: Boolean = false,
        comboStreak: Int = 0,
        completedTwoBarId: String? = null,
    ) {
        val validXp = xpGain.coerceAtLeast(1)
        dataStore.edit { prefs ->
            val updated = DailyStreakTracker.recordPracticeActivity(
                snapshot = readStreakSnapshot(prefs),
                today = todayProvider(),
                xpGain = validXp,
                exercisesIncrement = 1,
            )
            writeStreakSnapshot(prefs, updated)
            prefs[Keys.XP_TOTAL] = (prefs[Keys.XP_TOTAL] ?: 1280) + validXp
            val nextRhythm = RhythmProgressTracker.recordDrillResult(
                snapshot = RhythmProgressSnapshot(
                    bestRhythmAccuracy = prefs[Keys.BEST_RHYTHM_ACCURACY] ?: 0,
                    rhythmDrillsCompleted = prefs[Keys.RHYTHM_DRILLS_COMPLETED] ?: 0,
                    bestDictationAccuracy = prefs[Keys.BEST_DICTATION_ACCURACY] ?: 0,
                    bestRhythmCombo = prefs[Keys.BEST_RHYTHM_COMBO] ?: 0,
                    completedTwoBarIds = prefs[Keys.COMPLETED_TWO_BAR_IDS] ?: emptySet(),
                ),
                accuracyPercent = accuracyPercent,
                isDictation = isDictation,
                comboStreak = comboStreak,
                completedTwoBarId = completedTwoBarId,
            )
            prefs[Keys.RHYTHM_DRILLS_COMPLETED] = nextRhythm.rhythmDrillsCompleted
            prefs[Keys.BEST_RHYTHM_ACCURACY] = nextRhythm.bestRhythmAccuracy
            prefs[Keys.BEST_DICTATION_ACCURACY] = nextRhythm.bestDictationAccuracy
            prefs[Keys.BEST_RHYTHM_COMBO] = nextRhythm.bestRhythmCombo
            prefs[Keys.COMPLETED_TWO_BAR_IDS] = nextRhythm.completedTwoBarIds
        }
        StreakMicroDrillWidgetProvider.requestUpdate(context)
    }

    suspend fun recordEarAnswer(correct: Boolean, bonusXp: Int) {
        dataStore.edit { prefs ->
            prefs[Keys.EAR_TOTAL] = (prefs[Keys.EAR_TOTAL] ?: 100) + 1
            val raw = readStreakSnapshot(prefs)
            val updated = if (correct) {
                prefs[Keys.EAR_CORRECT] = (prefs[Keys.EAR_CORRECT] ?: 91) + 1
                prefs[Keys.XP_TOTAL] = (prefs[Keys.XP_TOTAL] ?: 1280) + bonusXp
                DailyStreakTracker.recordPracticeActivity(
                    snapshot = raw,
                    today = todayProvider(),
                    xpGain = bonusXp,
                    exercisesIncrement = 1,
                )
            } else {
                DailyStreakTracker.reconcileForDate(raw, todayProvider())
            }
            writeStreakSnapshot(prefs, updated)
        }
    }

    suspend fun recordDrillXpBonus(xpGain: Int) {
        val validXp = xpGain.coerceIn(1, 500)
        dataStore.edit { prefs ->
            val raw = readStreakSnapshot(prefs)
            val updated = DailyStreakTracker.recordPracticeActivity(
                snapshot = raw,
                today = todayProvider(),
                xpGain = validXp,
                exercisesIncrement = 1,
            )
            writeStreakSnapshot(prefs, updated)
            prefs[Keys.XP_TOTAL] = (prefs[Keys.XP_TOTAL] ?: 1280) + validXp
        }
        StreakMicroDrillWidgetProvider.requestUpdate(context)
    }

    suspend fun setSoundEnabled(enabled: Boolean) {
        dataStore.edit { prefs ->
            prefs[Keys.SOUND_ENABLED] = enabled
        }
    }

    suspend fun setChimesEnabled(enabled: Boolean) {
        dataStore.edit { prefs ->
            prefs[Keys.CHIMES_ENABLED] = enabled
        }
    }

    suspend fun setHapticsEnabled(enabled: Boolean) {
        dataStore.edit { prefs ->
            prefs[Keys.HAPTICS_ENABLED] = enabled
        }
    }

    suspend fun setSynthVoice(voiceId: String) {
        val valid = SynthVoice.byId(voiceId)
        dataStore.edit { prefs ->
            prefs[Keys.SYNTH_VOICE_ID] = valid.id
        }
    }

    suspend fun setReminderEnabled(enabled: Boolean) {
        dataStore.edit { prefs ->
            prefs[Keys.REMINDER_ENABLED] = enabled
        }
    }

    suspend fun setReminderTime(hour: Int, minute: Int) {
        val validHour = hour.coerceIn(0, 23)
        val validMinute = minute.coerceIn(0, 59)
        dataStore.edit { prefs ->
            prefs[Keys.REMINDER_HOUR] = validHour
            prefs[Keys.REMINDER_MINUTE] = validMinute
        }
    }

    suspend fun setDailyTargetXp(targetXp: Int) {
        val preset = DailyGoalPreset.fromXp(targetXp)
        dataStore.edit { prefs ->
            prefs[Keys.DAILY_TARGET_XP] = preset.xpTarget
        }
    }

    suspend fun setMetronomeTimeSignature(meterId: String) {
        val valid = MetronomeTimeSignature.byId(meterId)
        dataStore.edit { prefs ->
            prefs[Keys.METRONOME_METER_ID] = valid.id
        }
    }

    suspend fun setStaffClefMode(mode: StaffClefMode) {
        dataStore.edit { prefs ->
            prefs[Keys.STAFF_CLEF_MODE_ID] = mode.id
        }
    }

    suspend fun setLearnerName(rawName: String) {
        val sanitized = LearnerProfileSanitizer.sanitizeLearnerName(rawName)
        dataStore.edit { prefs ->
            prefs[Keys.LEARNER_NAME] = sanitized
        }
    }

    suspend fun setKeyLabelMode(mode: KeyLabelMode) {
        dataStore.edit { prefs ->
            prefs[Keys.KEY_LABEL_MODE_ID] = mode.id
        }
    }

    suspend fun recordWeakSpotOutcome(
        itemKey: String,
        category: WeakSpotCategory,
        label: String,
        correct: Boolean,
    ) {
        val epochDay = todayProvider().toEpochDay()
        dataStore.edit { prefs ->
            val current = WeakSpotTracker.decode(prefs[Keys.WEAK_SPOTS_SERIALIZED] ?: "")
            val updated = WeakSpotTracker.recordOutcome(
                records = current,
                itemKey = itemKey,
                category = category,
                label = label,
                correct = correct,
                todayEpochDay = epochDay,
            )
            prefs[Keys.WEAK_SPOTS_SERIALIZED] = WeakSpotTracker.encode(updated)
        }
    }

    suspend fun recordMockExamResult(
        gradeLevel: Int,
        scorePercent: Int,
        xpEarned: Int,
    ) {
        val safeGrade = gradeLevel.coerceIn(1, 8)
        val safeScore = scorePercent.coerceIn(0, 100)
        val safeXp = xpEarned.coerceIn(5, 300)
        dataStore.edit { prefs ->
            val raw = readStreakSnapshot(prefs)
            val updated = DailyStreakTracker.recordPracticeActivity(
                snapshot = raw,
                today = todayProvider(),
                xpGain = safeXp,
                exercisesIncrement = 1,
            )
            writeStreakSnapshot(prefs, updated)
            prefs[Keys.XP_TOTAL] = (prefs[Keys.XP_TOTAL] ?: 1280) + safeXp
            val currentScores = MockExamScorer.decodeExamScores(prefs[Keys.BEST_EXAM_SCORES] ?: "").toMutableMap()
            val prev = currentScores[safeGrade] ?: 0
            if (safeScore >= prev) {
                currentScores[safeGrade] = safeScore
            }
            prefs[Keys.BEST_EXAM_SCORES] = MockExamScorer.encodeExamScores(currentScores)
        }
    }

    suspend fun saveCustomProgression(
        name: String,
        slots: List<ProgressionSlot>,
    ) {
        dataStore.edit { prefs ->
            val current = ProgressionBuilderEngine.decodePresets(prefs[Keys.CUSTOM_PROGRESSIONS_SERIALIZED] ?: "")
            val id = "custom_${System.currentTimeMillis()}"
            val sanitized = ProgressionBuilderEngine.sanitizePreset(
                CustomProgressionPreset(id = id, name = name, slots = slots),
            ) ?: return@edit
            val updated = (listOf(sanitized) + current).take(ProgressionBuilderEngine.MAX_SAVED_PRESETS)
            prefs[Keys.CUSTOM_PROGRESSIONS_SERIALIZED] = ProgressionBuilderEngine.encodePresets(updated)
        }
    }

    suspend fun deleteCustomProgression(presetId: String) {
        dataStore.edit { prefs ->
            val current = ProgressionBuilderEngine.decodePresets(prefs[Keys.CUSTOM_PROGRESSIONS_SERIALIZED] ?: "")
            val filtered = current.filterNot { it.id == presetId }
            prefs[Keys.CUSTOM_PROGRESSIONS_SERIALIZED] = ProgressionBuilderEngine.encodePresets(filtered)
        }
    }

    suspend fun saveCustomDeck(deck: CustomStudyDeck) {
        dataStore.edit { prefs ->
            val current = CustomStudyDeckEngine.decodeDecksCompact(prefs[Keys.CUSTOM_DECKS_SERIALIZED] ?: "")
            val sanitized = CustomStudyDeckEngine.sanitizeDeck(deck, current.size) ?: return@edit
            val updated = (listOf(sanitized) + current.filterNot { it.id == sanitized.id })
                .take(CustomStudyDeckEngine.MAX_SAVED_DECKS)
            prefs[Keys.CUSTOM_DECKS_SERIALIZED] = CustomStudyDeckEngine.encodeDecksCompact(updated)
        }
    }

    suspend fun deleteCustomDeck(deckId: String) {
        dataStore.edit { prefs ->
            val current = CustomStudyDeckEngine.decodeDecksCompact(prefs[Keys.CUSTOM_DECKS_SERIALIZED] ?: "")
            val filtered = current.filterNot { it.id == deckId }
            prefs[Keys.CUSTOM_DECKS_SERIALIZED] = CustomStudyDeckEngine.encodeDecksCompact(filtered)
        }
    }

    suspend fun exportCustomDecksJson(): String =
        CustomStudyDeckEngine.exportDecksJson(progressFlow.first().savedCustomDecks)

    suspend fun importCustomDecksJson(rawJson: String): CustomDeckImportResult {
        val result = CustomStudyDeckEngine.importDecksJson(rawJson)
        if (result !is CustomDeckImportResult.Success) return result
        dataStore.edit { prefs ->
            val current = CustomStudyDeckEngine.decodeDecksCompact(prefs[Keys.CUSTOM_DECKS_SERIALIZED] ?: "")
            val importedIds = result.decks.map { it.id }.toSet()
            val merged = (result.decks + current.filterNot { it.id in importedIds })
                .take(CustomStudyDeckEngine.MAX_SAVED_DECKS)
            prefs[Keys.CUSTOM_DECKS_SERIALIZED] = CustomStudyDeckEngine.encodeDecksCompact(merged)
        }
        return result
    }

    suspend fun setConcertA4Hz(hz: Int) {
        dataStore.edit { prefs ->
            prefs[Keys.CONCERT_A4_HZ] = hz.coerceIn(415, 444)
        }
    }

    suspend fun setThemeMode(mode: AppThemeMode) {
        dataStore.edit { prefs ->
            prefs[Keys.THEME_MODE_ID] = mode.id
        }
    }

    suspend fun exportProgressJson(): String =
        ProgressBackupCodec.encode(progressFlow.first())

    private fun applyUserProgressToPrefs(
        prefs: MutablePreferences,
        imported: UserProgress,
    ) {
        prefs[Keys.XP_TOTAL] = imported.xpTotal
        prefs[Keys.DAILY_XP] = imported.dailyXpEarned
        prefs[Keys.DAILY_TARGET_XP] = imported.dailyTargetXp
        prefs[Keys.DAILY_DONE] = imported.dailyExercisesDone
        prefs[Keys.STREAK_DAYS] = imported.streakDays
        prefs[Keys.NOTES_IDENTIFIED] = imported.notesIdentified
        prefs[Keys.SCALES_MASTERED] = imported.scalesMastered
        prefs[Keys.EAR_CORRECT] = imported.earCorrect
        prefs[Keys.EAR_TOTAL] = imported.earTotal
        prefs[Keys.SCALE_STEP_INDEX] = imported.currentScaleStepIndex
        prefs[Keys.SOUND_ENABLED] = imported.soundEnabled
        prefs[Keys.CHIMES_ENABLED] = imported.chimesEnabled
        prefs[Keys.HAPTICS_ENABLED] = imported.hapticsEnabled
        prefs[Keys.ACTIVE_LESSON_ID] = imported.activeLessonId
        prefs[Keys.ACTIVE_KEY_ID] = imported.activeKeyId
        prefs[Keys.COMPLETED_LESSON_IDS] = imported.completedLessonIds
        imported.lessonSteps.forEach { (lessonId, step) ->
            prefs[Keys.lessonStepKey(lessonId)] = step
        }
        imported.transposedSteps.forEach { (mapKey, step) ->
            val splitIdx = mapKey.lastIndexOf('_')
            if (splitIdx > 0) {
                val lId = mapKey.substring(0, splitIdx)
                val kId = mapKey.substring(splitIdx + 1)
                prefs[Keys.transposedStepKey(lId, kId)] = step
            }
        }
        prefs[Keys.SYNTH_VOICE_ID] = imported.synthVoiceId
        prefs[Keys.BEST_SPEED_SCORE] = imported.bestSpeedScore
        prefs[Keys.BEST_SPEED_ACCURACY] = imported.bestSpeedAccuracy
        prefs[Keys.REMINDER_ENABLED] = imported.reminderEnabled
        prefs[Keys.REMINDER_HOUR] = imported.reminderHour
        prefs[Keys.REMINDER_MINUTE] = imported.reminderMinute
        prefs[Keys.LAST_PRACTICE_DATE] = imported.lastPracticeDateIso
        prefs[Keys.DAILY_COUNTER_DATE] = imported.dailyCounterDateIso
        prefs[Keys.PRACTICED_DATES] = imported.practicedDatesIso
        prefs[Keys.METRONOME_METER_ID] = imported.metronomeTimeSignatureId
        prefs[Keys.BEST_RHYTHM_ACCURACY] = imported.bestRhythmAccuracy
        prefs[Keys.RHYTHM_DRILLS_COMPLETED] = imported.rhythmDrillsCompleted
        prefs[Keys.BEST_DICTATION_ACCURACY] = imported.bestDictationAccuracy
        prefs[Keys.BEST_RHYTHM_COMBO] = imported.bestRhythmCombo
        prefs[Keys.COMPLETED_TWO_BAR_IDS] = imported.completedTwoBarIds
        prefs[Keys.STAFF_CLEF_MODE_ID] = imported.staffClefModeId
        prefs[Keys.LEARNER_NAME] = imported.learnerName
        prefs[Keys.KEY_LABEL_MODE_ID] = imported.keyLabelModeId
        prefs[Keys.WEAK_SPOTS_SERIALIZED] = WeakSpotTracker.encode(imported.weakSpotRecords)
        prefs[Keys.BEST_EXAM_SCORES] = MockExamScorer.encodeExamScores(imported.bestExamScores)
        prefs[Keys.CUSTOM_PROGRESSIONS_SERIALIZED] = ProgressionBuilderEngine.encodePresets(
            imported.savedCustomProgressions,
        )
        prefs[Keys.CUSTOM_DECKS_SERIALIZED] = CustomStudyDeckEngine.encodeDecksCompact(
            imported.savedCustomDecks,
        )
        prefs[Keys.CONCERT_A4_HZ] = imported.concertA4Hz.coerceIn(415, 444)
        prefs[Keys.THEME_MODE_ID] = AppThemeMode.byId(imported.themeModeId).id
        prefs[Keys.PINNED_FEATURE_IDS] = PinnedFeaturesCodec.encode(imported.pinnedFeatureIds)
        prefs[Keys.SHORTCUT_KEY_BINDINGS] = ShortcutKeysEngine.encode(imported.shortcutKeyBindings)
    }

    private fun appendAuditToPrefs(
        prefs: MutablePreferences,
        category: String,
        summary: String,
    ) {
        val existing = StudioSecurityLockEngine.decodeAuditLog(prefs[Keys.SECURITY_AUDIT_LOG]) ?: emptyList()
        val nowIso = Instant.now().truncatedTo(ChronoUnit.SECONDS).toString()
        val next = StudioSecurityLockEngine.appendAuditEntry(
            existing = existing,
            timestampIso = nowIso,
            category = category,
            summary = summary,
        )
        prefs[Keys.SECURITY_AUDIT_LOG] = StudioSecurityLockEngine.encodeAuditLog(next)
    }

    suspend fun importProgressJson(
        rawJson: String,
        requireValidChecksum: Boolean = false,
    ): BackupImportResult {
        val result = ProgressBackupCodec.decodeAndValidate(
            rawJson = rawJson,
            requireValidChecksum = requireValidChecksum,
        )
        if (result !is BackupImportResult.Success) return result
        val imported = result.progress
        dataStore.edit { prefs ->
            val preservedProfiles = prefs[Keys.STUDIO_PROFILES_JSON]
            val preservedPin = prefs[Keys.STUDIO_PIN_RECORD]
            val preservedAudit = prefs[Keys.SECURITY_AUDIT_LOG]
            prefs.clear()
            applyUserProgressToPrefs(prefs, imported)
            if (preservedProfiles != null) {
                prefs[Keys.STUDIO_PROFILES_JSON] = preservedProfiles
            }
            if (preservedPin != null) {
                prefs[Keys.STUDIO_PIN_RECORD] = preservedPin
            }
            if (preservedAudit != null) {
                prefs[Keys.SECURITY_AUDIT_LOG] = preservedAudit
            }
            appendAuditToPrefs(prefs, category = "BACKUP", summary = "Progress backup imported")
        }
        StreakMicroDrillWidgetProvider.requestUpdate(context)
        PinnedToolsLauncherWidgetProvider.requestUpdate(context)
        return result
    }

    suspend fun createStudioProfile(name: String): Result<String> {
        var outcome: Result<String> = Result.failure(IllegalStateException("Unable to create studio profile."))
        dataStore.edit { prefs ->
            val current = mapPrefsToUserProgress(prefs)
            val preservedPin = prefs[Keys.STUDIO_PIN_RECORD]
            val preservedAudit = prefs[Keys.SECURITY_AUDIT_LOG]
            val created = StudioProfileEngine.createProfile(
                rawStore = prefs[Keys.STUDIO_PROFILES_JSON],
                currentProgress = current,
                requestedName = name,
            )
            outcome = created.map { (nextStore, nextProgress) ->
                prefs.clear()
                applyUserProgressToPrefs(prefs, nextProgress)
                prefs[Keys.STUDIO_PROFILES_JSON] = StudioProfileEngine.encodeStore(nextStore)
                if (preservedPin != null) {
                    prefs[Keys.STUDIO_PIN_RECORD] = preservedPin
                }
                if (preservedAudit != null) {
                    prefs[Keys.SECURITY_AUDIT_LOG] = preservedAudit
                }
                appendAuditToPrefs(prefs, category = "PROFILE", summary = "Created studio profile")
                nextProgress.learnerName
            }
        }
        if (outcome.isSuccess) {
            StreakMicroDrillWidgetProvider.requestUpdate(context)
        }
        return outcome
    }

    suspend fun switchStudioProfile(profileId: String): Result<String> {
        var outcome: Result<String> = Result.failure(IllegalStateException("Unable to switch studio profile."))
        dataStore.edit { prefs ->
            val current = mapPrefsToUserProgress(prefs)
            val preservedPin = prefs[Keys.STUDIO_PIN_RECORD]
            val preservedAudit = prefs[Keys.SECURITY_AUDIT_LOG]
            val switched = StudioProfileEngine.switchProfile(
                rawStore = prefs[Keys.STUDIO_PROFILES_JSON],
                currentProgress = current,
                targetProfileId = profileId,
            )
            outcome = switched.map { (nextStore, nextProgress) ->
                prefs.clear()
                applyUserProgressToPrefs(prefs, nextProgress)
                prefs[Keys.STUDIO_PROFILES_JSON] = StudioProfileEngine.encodeStore(nextStore)
                if (preservedPin != null) {
                    prefs[Keys.STUDIO_PIN_RECORD] = preservedPin
                }
                if (preservedAudit != null) {
                    prefs[Keys.SECURITY_AUDIT_LOG] = preservedAudit
                }
                appendAuditToPrefs(prefs, category = "PROFILE", summary = "Switched active studio profile")
                StudioProfileEngine.sanitizeProfileName(nextProgress.learnerName)
            }
        }
        if (outcome.isSuccess) {
            StreakMicroDrillWidgetProvider.requestUpdate(context)
        }
        return outcome
    }

    suspend fun deleteStudioProfile(profileId: String): Result<String> {
        var outcome: Result<String> = Result.failure(IllegalStateException("Unable to delete studio profile."))
        dataStore.edit { prefs ->
            val current = mapPrefsToUserProgress(prefs)
            val updated = StudioProfileEngine.deleteProfile(
                rawStore = prefs[Keys.STUDIO_PROFILES_JSON],
                currentProgress = current,
                targetProfileId = profileId,
            )
            outcome = updated.map { nextStore ->
                prefs[Keys.STUDIO_PROFILES_JSON] = StudioProfileEngine.encodeStore(nextStore)
                appendAuditToPrefs(prefs, category = "PROFILE", summary = "Deleted studio profile")
                profileId
            }
        }
        return outcome
    }

    suspend fun enableStudioPin(pin: String): Result<Unit> {
        val created = StudioSecurityLockEngine.createPinRecord(pin)
        val record = created.getOrElse { return Result.failure(it) }
        dataStore.edit { prefs ->
            prefs[Keys.STUDIO_PIN_RECORD] = StudioSecurityLockEngine.encodePinRecord(record)
            appendAuditToPrefs(prefs, category = "PIN", summary = "Studio PIN protection enabled")
        }
        return Result.success(Unit)
    }

    suspend fun verifyStudioPin(pin: String): PinVerifyOutcome {
        var outcome: PinVerifyOutcome = PinVerifyOutcome.Success
        dataStore.edit { prefs ->
            val record = StudioSecurityLockEngine.decodePinRecord(prefs[Keys.STUDIO_PIN_RECORD])
            if (record == null) {
                outcome = PinVerifyOutcome.Success
            } else {
                val (verifyOutcome, updatedRecord) = StudioSecurityLockEngine.verifyPin(
                    record = record,
                    candidatePin = pin,
                )
                prefs[Keys.STUDIO_PIN_RECORD] = StudioSecurityLockEngine.encodePinRecord(updatedRecord)
                outcome = verifyOutcome
                val auditSummary = when (verifyOutcome) {
                    PinVerifyOutcome.Success -> "Studio PIN verified"
                    is PinVerifyOutcome.WrongPin -> if (verifyOutcome.lockoutSeconds > 0) {
                        "Studio PIN locked out (${verifyOutcome.lockoutSeconds}s)"
                    } else {
                        "Failed studio PIN check"
                    }
                    is PinVerifyOutcome.LockedOut -> "PIN attempt blocked during lockout"
                    is PinVerifyOutcome.InvalidFormat -> "Malformed studio PIN entry rejected"
                }
                appendAuditToPrefs(prefs, category = "PIN", summary = auditSummary)
            }
        }
        return outcome
    }

    suspend fun disableStudioPin(currentPin: String): PinVerifyOutcome {
        var outcome: PinVerifyOutcome = PinVerifyOutcome.Success
        dataStore.edit { prefs ->
            val record = StudioSecurityLockEngine.decodePinRecord(prefs[Keys.STUDIO_PIN_RECORD])
            if (record == null) {
                prefs.remove(Keys.STUDIO_PIN_RECORD)
                outcome = PinVerifyOutcome.Success
            } else {
                val (verifyOutcome, updatedRecord) = StudioSecurityLockEngine.verifyPin(
                    record = record,
                    candidatePin = currentPin,
                )
                outcome = verifyOutcome
                if (verifyOutcome == PinVerifyOutcome.Success) {
                    prefs.remove(Keys.STUDIO_PIN_RECORD)
                    appendAuditToPrefs(prefs, category = "PIN", summary = "Studio PIN protection disabled")
                } else {
                    prefs[Keys.STUDIO_PIN_RECORD] = StudioSecurityLockEngine.encodePinRecord(updatedRecord)
                    appendAuditToPrefs(prefs, category = "PIN", summary = "Failed attempt to disable studio PIN")
                }
            }
        }
        return outcome
    }

    suspend fun recordAuditEvent(
        category: String,
        summary: String,
    ) {
        dataStore.edit { prefs ->
            appendAuditToPrefs(prefs, category = category, summary = summary)
        }
    }

    suspend fun clearWeakSpots() {
        dataStore.edit { prefs ->
            prefs.remove(Keys.WEAK_SPOTS_SERIALIZED)
            appendAuditToPrefs(prefs, category = "VAULT", summary = "Cleared weak-spot review queue")
        }
        StreakMicroDrillWidgetProvider.requestUpdate(context)
    }

    suspend fun clearMockExamScores() {
        dataStore.edit { prefs ->
            prefs.remove(Keys.BEST_EXAM_SCORES)
            appendAuditToPrefs(prefs, category = "VAULT", summary = "Cleared mock exam score history")
        }
    }

    suspend fun clearCustomDecks() {
        dataStore.edit { prefs ->
            prefs.remove(Keys.CUSTOM_DECKS_SERIALIZED)
            appendAuditToPrefs(prefs, category = "VAULT", summary = "Cleared custom study decks")
        }
    }

    suspend fun resetAllProgress() {
        dataStore.edit { prefs ->
            val preservedProfiles = prefs[Keys.STUDIO_PROFILES_JSON]
            val preservedPin = prefs[Keys.STUDIO_PIN_RECORD]
            val preservedAudit = prefs[Keys.SECURITY_AUDIT_LOG]
            prefs.clear()
            if (preservedProfiles != null) {
                prefs[Keys.STUDIO_PROFILES_JSON] = preservedProfiles
            }
            if (preservedPin != null) {
                prefs[Keys.STUDIO_PIN_RECORD] = preservedPin
            }
            if (preservedAudit != null) {
                prefs[Keys.SECURITY_AUDIT_LOG] = preservedAudit
            }
            appendAuditToPrefs(prefs, category = "RESET", summary = "Local progress reset to baseline")
        }
        StreakMicroDrillWidgetProvider.requestUpdate(context)
    }

    suspend fun resetLesson(lessonId: String, keyId: String = "C") {
        val baseLesson = MusicTheoryCatalog.lessonById(lessonId)
        val isTransposed = keyId != "C" && baseLesson.supportsTransposition
        dataStore.edit { prefs ->
            if (isTransposed) {
                prefs[Keys.transposedStepKey(lessonId, keyId)] = 0
            } else {
                prefs[Keys.lessonStepKey(lessonId)] = 0
                val active = prefs[Keys.ACTIVE_LESSON_ID] ?: "unit_3_major_scale"
                if (active == lessonId) {
                    prefs[Keys.SCALE_STEP_INDEX] = 0
                }
            }
        }
    }

    suspend fun resetScaleLesson() {
        dataStore.edit { prefs ->
            val active = prefs[Keys.ACTIVE_LESSON_ID] ?: "unit_3_major_scale"
            prefs[Keys.SCALE_STEP_INDEX] = 0
            prefs[Keys.lessonStepKey(active)] = 0
        }
    }

    suspend fun togglePinnedFeature(featureId: String) {
        val clean = PinnedFeaturesCodec.sanitizeId(featureId) ?: return
        dataStore.edit { prefs ->
            val current = PinnedFeaturesCodec.decode(prefs[Keys.PINNED_FEATURE_IDS])
            val updated = PinnedFeaturesCodec.toggle(current, clean)
            prefs[Keys.PINNED_FEATURE_IDS] = PinnedFeaturesCodec.encode(updated)
        }
        PinnedToolsLauncherWidgetProvider.requestUpdate(context)
    }

    suspend fun setShortcutKeyBinding(actionId: String, rawCombo: String?) {
        dataStore.edit { prefs ->
            val current = ShortcutKeysEngine.decode(prefs[Keys.SHORTCUT_KEY_BINDINGS])
            val updated = ShortcutKeysEngine.assignBinding(
                current = current,
                actionId = actionId,
                rawCombo = rawCombo,
            )
            prefs[Keys.SHORTCUT_KEY_BINDINGS] = ShortcutKeysEngine.encode(updated)
        }
    }

    suspend fun clearAllShortcutKeyBindings() {
        dataStore.edit { prefs ->
            prefs.remove(Keys.SHORTCUT_KEY_BINDINGS)
        }
    }
}

object PinnedFeaturesCodec {
    private const val MAX_PINNED = 500
    private val VALID_ID_REGEX = Regex("^[A-Za-z0-9:_.-]{1,120}$")

    fun sanitizeId(raw: String): String? {
        val trimmed = raw.trim()
        return if (VALID_ID_REGEX.matches(trimmed)) trimmed else null
    }

    fun encode(ids: List<String>): String =
        ids.mapNotNull(::sanitizeId).distinct().take(MAX_PINNED).joinToString("|")

    fun decode(raw: String?): List<String> {
        if (raw.isNullOrBlank()) return emptyList()
        return raw.split('|').mapNotNull(::sanitizeId).distinct().take(MAX_PINNED)
    }

    fun toggle(current: List<String>, featureId: String): List<String> {
        val clean = sanitizeId(featureId) ?: return current
        return if (clean in current) {
            current.filterNot { it == clean }
        } else {
            (current + clean).distinct().take(MAX_PINNED)
        }
    }
}
