package au.curatedtech.musictheorymaster.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import au.curatedtech.musictheorymaster.audio.CadenceSoundEngine
import au.curatedtech.musictheorymaster.audio.ExpressiveNoteEvent
import au.curatedtech.musictheorymaster.audio.MetronomeBeatAccent
import au.curatedtech.musictheorymaster.audio.MetronomeTimeSignature
import au.curatedtech.musictheorymaster.audio.SynthVoice
import au.curatedtech.musictheorymaster.data.BackupImportResult
import au.curatedtech.musictheorymaster.data.PinVerifyOutcome
import au.curatedtech.musictheorymaster.data.ProgressRepository
import au.curatedtech.musictheorymaster.data.SecurityAuditSnapshot
import au.curatedtech.musictheorymaster.data.StudioPinStatus
import au.curatedtech.musictheorymaster.data.StudioProfileEngine
import au.curatedtech.musictheorymaster.data.StudioProfileSummary
import au.curatedtech.musictheorymaster.data.UserProgress
import au.curatedtech.musictheorymaster.data.WeakSpotCategory
import au.curatedtech.musictheorymaster.midi.MidiConnectionState
import au.curatedtech.musictheorymaster.midi.UsbMidiInputManager
import au.curatedtech.musictheorymaster.model.CustomDeckImportResult
import au.curatedtech.musictheorymaster.model.CustomStudyDeck
import au.curatedtech.musictheorymaster.model.KeyLabelMode
import au.curatedtech.musictheorymaster.model.MusicTheoryCatalog
import au.curatedtech.musictheorymaster.model.ProgressionSlot
import au.curatedtech.musictheorymaster.model.StaffClefMode
import au.curatedtech.musictheorymaster.notifications.PracticeNotificationHelper
import au.curatedtech.musictheorymaster.notifications.PracticeReminderScheduler
import au.curatedtech.musictheorymaster.ui.theme.AppThemeMode
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

enum class LessonTabMode {
    GuidedLesson,
    SpeedReader,
    RhythmDrill,
    KeySignatures,
    WeakSpotReview,
    MockExam,
    TermsLab,
    Transposer,
    SatbLab,
    AnalysisLab,
    CustomDecks,
}

class MusicTheoryViewModel(application: Application) : AndroidViewModel(application) {

    private val appContext = application.applicationContext
    private val repository = ProgressRepository(appContext)
    private val soundEngine = CadenceSoundEngine(appContext)

    val progress: StateFlow<UserProgress> = repository.progressFlow
        .onEach {
            soundEngine.soundEnabled = it.soundEnabled
            soundEngine.chimesEnabled = it.chimesEnabled
            soundEngine.activeVoice = it.synthVoice
            soundEngine.concertA4Hz = it.concertA4Hz.toDouble()
            _metronomeTimeSignature.value = it.metronomeTimeSignature
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = UserProgress(),
        )

    val studioProfiles: StateFlow<List<StudioProfileSummary>> = repository.studioProfilesFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = StudioProfileEngine.defaultSummaries(UserProgress()),
        )

    val studioPinStatus: StateFlow<StudioPinStatus> = repository.studioPinStatusFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = StudioPinStatus(),
        )

    val securityAudit: StateFlow<SecurityAuditSnapshot> = repository.securityAuditFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = SecurityAuditSnapshot(),
        )

    private val _lessonMode = MutableStateFlow(LessonTabMode.GuidedLesson)
    val lessonMode: StateFlow<LessonTabMode> = _lessonMode.asStateFlow()

    private val _metronomeRunning = MutableStateFlow(false)
    val metronomeRunning: StateFlow<Boolean> = _metronomeRunning.asStateFlow()

    private val _metronomeBpm = MutableStateFlow(100)
    val metronomeBpm: StateFlow<Int> = _metronomeBpm.asStateFlow()

    private val _metronomeBeat = MutableStateFlow(0)
    val metronomeBeat: StateFlow<Int> = _metronomeBeat.asStateFlow()

    private val _metronomeTimeSignature = MutableStateFlow(MetronomeTimeSignature.FourFour)
    val metronomeTimeSignature: StateFlow<MetronomeTimeSignature> = _metronomeTimeSignature.asStateFlow()

    private val _metronomeSwingEnabled = MutableStateFlow(false)
    val metronomeSwingEnabled: StateFlow<Boolean> = _metronomeSwingEnabled.asStateFlow()

    private val _droneRunning = MutableStateFlow(false)
    val droneRunning: StateFlow<Boolean> = _droneRunning.asStateFlow()

    private val _droneRootPitchClass = MutableStateFlow(0)
    val droneRootPitchClass: StateFlow<Int> = _droneRootPitchClass.asStateFlow()

    private val _droneIncludeFifth = MutableStateFlow(true)
    val droneIncludeFifth: StateFlow<Boolean> = _droneIncludeFifth.asStateFlow()

    private val _backgroundStopSignal = MutableStateFlow(0)
    val backgroundStopSignal: StateFlow<Int> = _backgroundStopSignal.asStateFlow()

    private var metronomeJob: Job? = null
    private var lastTapMs: Long = 0L

    private val _midiNoteEvents = MutableSharedFlow<Int>(extraBufferCapacity = 32)
    val midiNoteEvents: SharedFlow<Int> = _midiNoteEvents.asSharedFlow()

    private val midiInputManager = UsbMidiInputManager(appContext) { midiNote ->
        handleIncomingMidiNote(midiNote)
    }
    val midiState: StateFlow<MidiConnectionState> = midiInputManager.state

    init {
        refreshDailyRollover()
        runCatching { midiInputManager.start() }
    }

    private fun handleIncomingMidiNote(midiNote: Int) {
        val clamped = midiNote.coerceIn(21, 108)
        soundEngine.playNote(clamped)
        _midiNoteEvents.tryEmit(clamped)
    }

    fun refreshUsbMidiDevices() {
        midiInputManager.refreshDevices()
    }

    fun refreshDailyRollover() {
        viewModelScope.launch {
            repository.syncDailyRollover()
        }
    }

    fun setLessonMode(mode: LessonTabMode) {
        _lessonMode.value = mode
    }

    fun openLesson(lessonId: String) {
        _lessonMode.value = LessonTabMode.GuidedLesson
        viewModelScope.launch {
            repository.selectLesson(lessonId)
        }
    }

    fun selectLessonKey(keyId: String) {
        viewModelScope.launch {
            repository.selectTranspositionKey(keyId)
        }
    }

    fun openTransposedScaleLesson(keyId: String, lessonId: String = "unit_3_major_scale") {
        _lessonMode.value = LessonTabMode.GuidedLesson
        viewModelScope.launch {
            repository.selectTransposedLesson(lessonId, keyId)
        }
    }

    fun openSpeedReader() {
        _lessonMode.value = LessonTabMode.SpeedReader
    }

    fun openRhythmDrill() {
        _lessonMode.value = LessonTabMode.RhythmDrill
    }

    fun openKeySignatureDrill() {
        _lessonMode.value = LessonTabMode.KeySignatures
    }

    fun openWeakSpotReview() {
        _lessonMode.value = LessonTabMode.WeakSpotReview
    }

    fun openMockExam() {
        _lessonMode.value = LessonTabMode.MockExam
    }

    fun playMetronomeBeat(accent: MetronomeBeatAccent) {
        soundEngine.playMetronomeTick(accent)
    }

    fun playRhythmTapSound() {
        soundEngine.playNote(72, durationMs = 130)
    }

    fun playPianoNote(noteId: String) {
        soundEngine.playNote(MusicTheoryCatalog.midiForNoteId(noteId))
    }

    fun playGuitarFretNote(midiNote: Int) {
        soundEngine.playNoteWithVoice(
            midiNote = midiNote,
            voice = SynthVoice.NylonPluck,
            durationMs = 760,
        )
    }

    fun playScaleContextNotes(noteIds: List<String>) {
        val sequence = noteIds.map { listOf(MusicTheoryCatalog.midiForNoteId(it)) }
        soundEngine.playSequence(sequence, stepDurationMs = 460)
    }

    fun playFullCMajorScale() {
        soundEngine.playSequence(MusicTheoryCatalog.cMajorFullScaleMidi, stepDurationMs = 360)
    }

    fun playLessonCompletion(lessonId: String) {
        val current = progress.value
        val lesson = MusicTheoryCatalog.lessonFor(lessonId, current.activeKeyId, current.staffClefMode)
        soundEngine.playSequence(lesson.fullPlaybackChordsMidi, stepDurationMs = 360)
    }

    fun playSuccessChime() {
        soundEngine.playSuccessChime()
    }

    fun playErrorTone() {
        soundEngine.playErrorTone()
    }

    fun playChord(midiNotes: List<Int>, arpeggiated: Boolean = false) {
        soundEngine.playChord(midiNotes, arpeggiated = arpeggiated)
    }

    fun playCadence(chords: List<List<Int>>) {
        soundEngine.playSequence(chords, stepDurationMs = 560)
    }

    fun playEarSequence(chords: List<List<Int>>, stepDurationMs: Int = 460) {
        soundEngine.playSequence(chords, stepDurationMs = stepDurationMs)
    }

    fun playExpressiveDemo(events: List<ExpressiveNoteEvent>) {
        soundEngine.playExpressiveDemo(events)
    }

    fun playScaleFormula(intervals: List<Int>, rootMidi: Int = 60) {
        val sequence = intervals.map { listOf(rootMidi + it) }
        soundEngine.playSequence(sequence, stepDurationMs = 350)
    }

    fun selectSynthVoice(voice: SynthVoice) {
        soundEngine.activeVoice = voice
        soundEngine.playChord(listOf(60, 64, 67, 71), arpeggiated = true)
        viewModelScope.launch {
            repository.setSynthVoice(voice.id)
        }
    }

    fun toggleSound() {
        setSoundEnabled(!progress.value.soundEnabled)
    }

    fun setSoundEnabled(enabled: Boolean) {
        soundEngine.soundEnabled = enabled
        if (!enabled) {
            stopDrone()
        }
        viewModelScope.launch {
            repository.setSoundEnabled(enabled)
        }
    }

    fun setChimesEnabled(enabled: Boolean) {
        soundEngine.chimesEnabled = enabled
        if (enabled && progress.value.soundEnabled) {
            soundEngine.playSuccessChime()
        }
        viewModelScope.launch {
            repository.setChimesEnabled(enabled)
        }
    }

    fun setHapticsEnabled(enabled: Boolean) {
        viewModelScope.launch {
            repository.setHapticsEnabled(enabled)
        }
    }

    fun setStaffClefMode(mode: StaffClefMode) {
        viewModelScope.launch {
            repository.setStaffClefMode(mode)
        }
    }

    fun setLearnerName(rawName: String) {
        viewModelScope.launch {
            repository.setLearnerName(rawName)
        }
    }

    fun setKeyLabelMode(mode: KeyLabelMode) {
        viewModelScope.launch {
            repository.setKeyLabelMode(mode)
        }
    }

    fun setDailyTargetXp(targetXp: Int) {
        viewModelScope.launch {
            repository.setDailyTargetXp(targetXp)
        }
    }

    fun setDailyReminderEnabled(enabled: Boolean) {
        val current = progress.value
        if (enabled) {
            PracticeReminderScheduler.scheduleDailyReminder(
                context = appContext,
                hour = current.reminderHour,
                minute = current.reminderMinute,
            )
        } else {
            PracticeReminderScheduler.cancelDailyReminder(appContext)
        }
        viewModelScope.launch {
            repository.setReminderEnabled(enabled)
        }
    }

    fun setDailyReminderTime(hour: Int, minute: Int) {
        val validHour = hour.coerceIn(0, 23)
        val validMinute = minute.coerceIn(0, 59)
        if (progress.value.reminderEnabled) {
            PracticeReminderScheduler.scheduleDailyReminder(
                context = appContext,
                hour = validHour,
                minute = validMinute,
            )
        }
        viewModelScope.launch {
            repository.setReminderTime(validHour, validMinute)
        }
    }

    fun sendTestPracticeNotification(): Boolean {
        return PracticeNotificationHelper.showPracticeReminderNotification(
            context = appContext,
            progress = progress.value,
            isPreview = true,
        )
    }

    fun submitLessonStep(lessonId: String, stepIndex: Int, selectedNoteId: String): Boolean {
        val currentProgress = progress.value
        val lesson = MusicTheoryCatalog.lessonFor(lessonId, currentProgress.activeKeyId, currentProgress.staffClefMode)
        val steps = lesson.steps
        val current = steps.getOrNull(stepIndex) ?: return false
        val isCorrect = selectedNoteId == current.targetNoteId
        if (isCorrect) {
            val completedLesson = stepIndex == steps.lastIndex
            if (completedLesson) {
                playLessonCompletion(lessonId)
            } else {
                soundEngine.playSuccessChime()
            }
            viewModelScope.launch {
                repository.recordLessonStepCorrect(
                    lessonId = lesson.id,
                    nextStepIndex = (stepIndex + 1).coerceAtMost(steps.size),
                    completedLesson = completedLesson,
                    keyId = lesson.keyId,
                )
            }
        } else {
            soundEngine.playErrorTone()
        }
        return isCorrect
    }

    fun submitScaleStep(stepIndex: Int, selectedNoteId: String): Boolean =
        submitLessonStep("unit_3_major_scale", stepIndex, selectedNoteId)

    fun resetCurrentLesson(lessonId: String = progress.value.activeLessonId) {
        val activeKeyId = progress.value.activeKeyId
        viewModelScope.launch {
            repository.resetLesson(lessonId, keyId = activeKeyId)
        }
    }

    fun resetScaleLesson() {
        viewModelScope.launch {
            repository.resetScaleLesson()
        }
    }

    fun recordSpeedDrillResult(correctCount: Int, totalAttempts: Int) {
        viewModelScope.launch {
            repository.recordSpeedDrillResult(correctCount, totalAttempts)
        }
    }

    fun recordRhythmDrillResult(
        accuracyPercent: Int,
        xpGain: Int,
        isDictation: Boolean = false,
        comboStreak: Int = 0,
        completedTwoBarId: String? = null,
    ) {
        if (accuracyPercent >= 70) {
            soundEngine.playSuccessChime()
        }
        viewModelScope.launch {
            repository.recordRhythmDrillResult(
                accuracyPercent = accuracyPercent,
                xpGain = xpGain,
                isDictation = isDictation,
                comboStreak = comboStreak,
                completedTwoBarId = completedTwoBarId,
            )
        }
    }

    fun submitEarAnswer(correct: Boolean, currentStreak: Int, targetMidiNotes: List<Int>) {
        if (correct) {
            soundEngine.playSuccessChime()
        } else {
            soundEngine.playChord(targetMidiNotes, arpeggiated = true)
        }
        val bonusXp = 15 + (currentStreak.coerceAtMost(5) * 2)
        viewModelScope.launch {
            repository.recordEarAnswer(correct = correct, bonusXp = bonusXp)
        }
    }

    fun recordDrillXpBonus(xpGain: Int) {
        viewModelScope.launch {
            repository.recordDrillXpBonus(xpGain)
        }
    }

    fun recordWeakSpotOutcome(
        itemKey: String,
        category: WeakSpotCategory,
        label: String,
        correct: Boolean,
    ) {
        viewModelScope.launch {
            repository.recordWeakSpotOutcome(
                itemKey = itemKey,
                category = category,
                label = label,
                correct = correct,
            )
        }
    }

    fun recordMockExamResult(
        gradeLevel: Int,
        scorePercent: Int,
        xpEarned: Int,
    ) {
        viewModelScope.launch {
            repository.recordMockExamResult(
                gradeLevel = gradeLevel,
                scorePercent = scorePercent,
                xpEarned = xpEarned,
            )
        }
    }

    fun saveCustomProgression(
        name: String,
        slots: List<ProgressionSlot>,
    ) {
        viewModelScope.launch {
            repository.saveCustomProgression(name = name, slots = slots)
        }
    }

    fun deleteCustomProgression(presetId: String) {
        viewModelScope.launch {
            repository.deleteCustomProgression(presetId)
        }
    }

    fun saveCustomDeck(deck: CustomStudyDeck) {
        viewModelScope.launch {
            repository.saveCustomDeck(deck)
        }
    }

    fun deleteCustomDeck(deckId: String) {
        viewModelScope.launch {
            repository.deleteCustomDeck(deckId)
        }
    }

    suspend fun exportCustomDecksJson(): String =
        repository.exportCustomDecksJson()

    suspend fun importCustomDecksJson(rawJson: String): CustomDeckImportResult =
        repository.importCustomDecksJson(rawJson)

    suspend fun exportProgressJson(): String =
        repository.exportProgressJson()

    suspend fun importProgressJson(
        rawJson: String,
        requireValidChecksum: Boolean = false,
    ): BackupImportResult =
        repository.importProgressJson(rawJson, requireValidChecksum = requireValidChecksum)

    fun onAppBackgrounded() {
        stopMetronome()
        stopDrone()
        soundEngine.stopAllActiveAudio()
        _backgroundStopSignal.value += 1
    }

    fun resetAllProgress() {
        PracticeReminderScheduler.cancelDailyReminder(appContext)
        viewModelScope.launch {
            repository.resetAllProgress()
        }
    }

    fun setMetronomeBpm(bpm: Int) {
        _metronomeBpm.value = bpm.coerceIn(40, 208)
    }

    fun registerTapTempo() {
        val now = System.currentTimeMillis()
        if (lastTapMs > 0L) {
            val delta = now - lastTapMs
            if (delta in 280L..1600L) {
                val calculated = (60_000.0 / delta.toDouble()).roundToInt()
                setMetronomeBpm(calculated)
            }
        }
        lastTapMs = now
    }

    fun setMetronomeTimeSignature(signature: MetronomeTimeSignature) {
        _metronomeTimeSignature.value = signature
        _metronomeBeat.value = 0
        viewModelScope.launch {
            repository.setMetronomeTimeSignature(signature.id)
        }
        if (_metronomeRunning.value) {
            startMetronome()
        }
    }

    fun setMetronomeSwingEnabled(enabled: Boolean) {
        _metronomeSwingEnabled.value = enabled
    }

    fun toggleMetronome() {
        if (_metronomeRunning.value) {
            stopMetronome()
        } else {
            startMetronome()
        }
    }

    private fun startMetronome() {
        metronomeJob?.cancel()
        _metronomeRunning.value = true
        metronomeJob = viewModelScope.launch {
            var beat = 0
            while (isActive && _metronomeRunning.value) {
                val signature = _metronomeTimeSignature.value
                val swing = _metronomeSwingEnabled.value && !signature.isCompoundOrAsymmetric
                beat %= signature.beatsPerMeasure
                _metronomeBeat.value = beat
                soundEngine.playMetronomeTick(signature.accentForBeat(beat))
                val intervalMs = signature.tickIntervalMs(_metronomeBpm.value)
                if (swing && intervalMs >= 260L) {
                    val swingWait = ((intervalMs * 2L) / 3L).coerceAtLeast(150L)
                    delay(swingWait)
                    if (isActive && _metronomeRunning.value) {
                        soundEngine.playMetronomeTick(MetronomeBeatAccent.Regular)
                        delay((intervalMs - swingWait).coerceAtLeast(80L))
                    }
                } else {
                    delay(intervalMs)
                }
                beat = (beat + 1) % signature.beatsPerMeasure
            }
        }
    }

    private fun stopMetronome() {
        _metronomeRunning.value = false
        metronomeJob?.cancel()
        metronomeJob = null
        _metronomeBeat.value = 0
    }

    fun toggleDrone() {
        if (_droneRunning.value) {
            stopDrone()
        } else {
            startDroneLocked()
        }
    }

    fun setDroneRootPitchClass(pitchClass: Int) {
        val safePc = ((pitchClass % 12) + 12) % 12
        _droneRootPitchClass.value = safePc
        if (_droneRunning.value) {
            startDroneLocked()
        }
    }

    fun setDroneIncludeFifth(includeFifth: Boolean) {
        _droneIncludeFifth.value = includeFifth
        if (_droneRunning.value) {
            startDroneLocked()
        }
    }

    fun setConcertA4Hz(hz: Int) {
        val safeHz = hz.coerceIn(415, 444)
        soundEngine.concertA4Hz = safeHz.toDouble()
        viewModelScope.launch {
            repository.setConcertA4Hz(safeHz)
        }
        if (_droneRunning.value) {
            startDroneLocked()
        }
    }

    fun setThemeMode(mode: AppThemeMode) {
        viewModelScope.launch {
            repository.setThemeMode(mode)
        }
    }

    fun createStudioProfile(name: String) {
        viewModelScope.launch {
            repository.createStudioProfile(name)
        }
    }

    fun switchStudioProfile(profileId: String) {
        viewModelScope.launch {
            repository.switchStudioProfile(profileId)
        }
    }

    fun deleteStudioProfile(profileId: String) {
        viewModelScope.launch {
            repository.deleteStudioProfile(profileId)
        }
    }

    suspend fun enableStudioPin(pin: String): Result<Unit> =
        repository.enableStudioPin(pin)

    suspend fun verifyStudioPin(pin: String): PinVerifyOutcome =
        repository.verifyStudioPin(pin)

    suspend fun disableStudioPin(currentPin: String): PinVerifyOutcome =
        repository.disableStudioPin(currentPin)

    suspend fun recordAuditEvent(category: String, summary: String) =
        repository.recordAuditEvent(category, summary)

    fun clearWeakSpots() {
        viewModelScope.launch {
            repository.clearWeakSpots()
        }
    }

    fun clearMockExamScores() {
        viewModelScope.launch {
            repository.clearMockExamScores()
        }
    }

    fun clearCustomDecks() {
        viewModelScope.launch {
            repository.clearCustomDecks()
        }
    }

    fun playConcertA4Reference() {
        soundEngine.playNote(midiNote = 69, durationMs = 1_250)
    }

    fun playPolyrhythmClick(playHighVoice: Boolean, playLowVoice: Boolean = false) {
        soundEngine.playPolyrhythmVoice(playHigh = playHighVoice, playLow = playLowVoice)
    }

    fun playFrequencies(frequenciesHz: List<Double>, arpeggiated: Boolean = false) {
        soundEngine.playFrequencies(frequenciesHz = frequenciesHz, arpeggiated = arpeggiated)
    }

    fun playRhythmDictation(
        onsetSteps: List<Int>,
        totalSteps: Int,
        stepDurationMs: Int = 220,
        includeMetronomePulse: Boolean = false,
        pulseIntervalSteps: Int = 2,
    ) {
        soundEngine.playRhythmDictation(
            onsetSteps = onsetSteps,
            totalSteps = totalSteps,
            stepDurationMs = stepDurationMs,
            includeMetronomePulse = includeMetronomePulse,
            pulseIntervalSteps = pulseIntervalSteps,
        )
    }

    private fun startDroneLocked() {
        if (!progress.value.soundEnabled) {
            stopDrone()
            return
        }
        _droneRunning.value = true
        val rootMidi = 48 + _droneRootPitchClass.value
        soundEngine.startDrone(rootMidi = rootMidi, includeFifth = _droneIncludeFifth.value)
    }

    fun stopDrone() {
        _droneRunning.value = false
        soundEngine.stopDrone()
    }

    fun togglePinnedFeature(featureId: String) {
        viewModelScope.launch {
            repository.togglePinnedFeature(featureId)
        }
    }

    fun setShortcutKeyBinding(actionId: String, rawCombo: String?) {
        viewModelScope.launch {
            repository.setShortcutKeyBinding(actionId = actionId, rawCombo = rawCombo)
        }
    }

    fun clearAllShortcutKeyBindings() {
        viewModelScope.launch {
            repository.clearAllShortcutKeyBindings()
        }
    }

    override fun onCleared() {
        stopMetronome()
        stopDrone()
        runCatching { midiInputManager.stop() }
        soundEngine.release()
        super.onCleared()
    }
}
