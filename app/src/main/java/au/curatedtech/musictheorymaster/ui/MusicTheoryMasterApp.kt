package au.curatedtech.musictheorymaster.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import au.curatedtech.musictheorymaster.audio.ExpressiveNoteEvent
import au.curatedtech.musictheorymaster.audio.MetronomeBeatAccent
import au.curatedtech.musictheorymaster.audio.MetronomeTimeSignature
import au.curatedtech.musictheorymaster.audio.SynthVoice
import au.curatedtech.musictheorymaster.data.BackupImportResult
import au.curatedtech.musictheorymaster.data.PinVerifyOutcome
import au.curatedtech.musictheorymaster.data.ProgressBackupCodec
import au.curatedtech.musictheorymaster.data.SecurityAuditSnapshot
import au.curatedtech.musictheorymaster.data.StudioPinStatus
import au.curatedtech.musictheorymaster.data.StudioProfileEngine
import au.curatedtech.musictheorymaster.data.StudioProfileSummary
import au.curatedtech.musictheorymaster.data.UserProgress
import au.curatedtech.musictheorymaster.data.WeakSpotCategory
import au.curatedtech.musictheorymaster.midi.MidiConnectionState
import au.curatedtech.musictheorymaster.model.CustomDeckImportResult
import au.curatedtech.musictheorymaster.model.CustomProgressionPreset
import au.curatedtech.musictheorymaster.model.CustomStudyDeck
import au.curatedtech.musictheorymaster.model.CustomStudyDeckEngine
import au.curatedtech.musictheorymaster.model.KeyLabelMode
import au.curatedtech.musictheorymaster.model.MasterSearchCatalog
import au.curatedtech.musictheorymaster.model.MusicTheoryCatalog
import au.curatedtech.musictheorymaster.model.ProgressionSlot
import au.curatedtech.musictheorymaster.model.ShortcutAction
import au.curatedtech.musictheorymaster.model.ShortcutKeysEngine
import au.curatedtech.musictheorymaster.model.StaffClefMode
import au.curatedtech.musictheorymaster.navigation.CadenceDestination
import au.curatedtech.musictheorymaster.ui.components.CadenceTopBar
import au.curatedtech.musictheorymaster.ui.components.FeaturePinController
import au.curatedtech.musictheorymaster.ui.components.HelpShortcutKeysDialog
import au.curatedtech.musictheorymaster.ui.components.LocalFeaturePinController
import au.curatedtech.musictheorymaster.ui.components.LocalHapticsEnabled
import au.curatedtech.musictheorymaster.ui.screens.HarmonyScreen
import au.curatedtech.musictheorymaster.ui.screens.LessonScreen
import au.curatedtech.musictheorymaster.ui.screens.PathScreen
import au.curatedtech.musictheorymaster.ui.screens.SearchScreen
import au.curatedtech.musictheorymaster.ui.screens.ToolsScreen
import au.curatedtech.musictheorymaster.ui.theme.AppThemeMode
import au.curatedtech.musictheorymaster.ui.theme.CadenceCanvasBase
import au.curatedtech.musictheorymaster.ui.theme.CadenceElectricViolet
import au.curatedtech.musictheorymaster.ui.theme.CadenceOutline
import au.curatedtech.musictheorymaster.ui.theme.CadencePrimary
import au.curatedtech.musictheorymaster.ui.theme.CadenceSubtleHairline
import au.curatedtech.musictheorymaster.ui.theme.CadenceSurfaceContainerLowest
import au.curatedtech.musictheorymaster.ui.theme.MusicTheoryMasterTheme
import au.curatedtech.musictheorymaster.viewmodel.LessonTabMode
import au.curatedtech.musictheorymaster.viewmodel.MusicTheoryViewModel
import au.curatedtech.musictheorymaster.widget.WidgetDeepLinkTarget
import java.text.NumberFormat
import java.util.Locale

@Composable
fun MusicTheoryMasterApp(
    viewModel: MusicTheoryViewModel = viewModel(),
    initialWidgetTarget: WidgetDeepLinkTarget? = null,
    initialWidgetPinKey: String? = null,
    widgetTargetNonce: Int = 0,
    modifier: Modifier = Modifier,
) {
    val progress by viewModel.progress.collectAsState()
    val studioProfiles by viewModel.studioProfiles.collectAsState()
    val studioPinStatus by viewModel.studioPinStatus.collectAsState()
    val securityAudit by viewModel.securityAudit.collectAsState()
    val lessonMode by viewModel.lessonMode.collectAsState()
    val metronomeRunning by viewModel.metronomeRunning.collectAsState()
    val metronomeBpm by viewModel.metronomeBpm.collectAsState()
    val metronomeBeat by viewModel.metronomeBeat.collectAsState()
    val metronomeTimeSignature by viewModel.metronomeTimeSignature.collectAsState()
    val metronomeSwingEnabled by viewModel.metronomeSwingEnabled.collectAsState()
    val droneRunning by viewModel.droneRunning.collectAsState()
    val droneRootPitchClass by viewModel.droneRootPitchClass.collectAsState()
    val droneIncludeFifth by viewModel.droneIncludeFifth.collectAsState()
    val backgroundStopSignal by viewModel.backgroundStopSignal.collectAsState()
    val midiState by viewModel.midiState.collectAsState()

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner, viewModel) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_STOP) {
                viewModel.onAppBackgrounded()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    var lastMidiNoteId by remember { mutableStateOf<String?>(null) }
    var lastMidiNonce by remember { mutableIntStateOf(0) }

    LaunchedEffect(viewModel) {
        viewModel.midiNoteEvents.collect { midi ->
            lastMidiNoteId = MusicTheoryCatalog.canonicalNoteId(midi)
            lastMidiNonce += 1
        }
    }

    MusicTheoryMasterTheme(themeMode = progress.themeMode) {
        MusicTheoryMasterScaffold(
            progress = progress,
            lessonMode = lessonMode,
            metronomeRunning = metronomeRunning,
            metronomeBpm = metronomeBpm,
            metronomeBeat = metronomeBeat,
            metronomeTimeSignature = metronomeTimeSignature,
            metronomeSwingEnabled = metronomeSwingEnabled,
            onToggleMetronomeSwing = viewModel::setMetronomeSwingEnabled,
            concertA4Hz = progress.concertA4Hz,
            droneRunning = droneRunning,
            droneRootPitchClass = droneRootPitchClass,
            droneIncludeFifth = droneIncludeFifth,
            onToggleDrone = viewModel::toggleDrone,
            onSelectDroneRoot = viewModel::setDroneRootPitchClass,
            onSetDroneIncludeFifth = viewModel::setDroneIncludeFifth,
            onSetConcertA4Hz = viewModel::setConcertA4Hz,
            onPlayConcertA4Reference = viewModel::playConcertA4Reference,
            onPlayPolyrhythmClick = viewModel::playPolyrhythmClick,
            onPlayFrequencies = viewModel::playFrequencies,
            onPlayRhythmDictation = viewModel::playRhythmDictation,
            onSetThemeMode = viewModel::setThemeMode,
            backgroundStopSignal = backgroundStopSignal,
            onToggleSound = viewModel::toggleSound,
            onSelectVoice = viewModel::selectSynthVoice,
            onSelectLessonMode = viewModel::setLessonMode,
            onOpenLesson = viewModel::openLesson,
            onSelectKey = viewModel::selectLessonKey,
            onOpenTransposedLesson = { keyId -> viewModel.openTransposedScaleLesson(keyId) },
            onOpenSpeedReader = viewModel::openSpeedReader,
            onPlayNote = viewModel::playPianoNote,
            onPlaySequence = viewModel::playScaleContextNotes,
            onPlayLessonCompletion = viewModel::playLessonCompletion,
            onSubmitLessonStep = viewModel::submitLessonStep,
            onResetLesson = viewModel::resetCurrentLesson,
            onPlaySuccessChime = viewModel::playSuccessChime,
            onPlayErrorTone = viewModel::playErrorTone,
            onRecordSpeedDrillResult = viewModel::recordSpeedDrillResult,
            onAuditionChord = viewModel::playChord,
            onPlayGuitarNote = viewModel::playGuitarFretNote,
            onSubmitEarAnswer = viewModel::submitEarAnswer,
            onToggleMetronome = viewModel::toggleMetronome,
            onBpmChange = viewModel::setMetronomeBpm,
            onTapTempo = viewModel::registerTapTempo,
            onPlayToolsChord = { notes -> viewModel.playChord(notes, arpeggiated = false) },
            onPlayCadence = viewModel::playCadence,
            onPlayScaleFormula = { intervals -> viewModel.playScaleFormula(intervals) },
            onSetReminderEnabled = viewModel::setDailyReminderEnabled,
            onSetReminderTime = viewModel::setDailyReminderTime,
            onSendTestReminder = viewModel::sendTestPracticeNotification,
            onSetDailyTargetXp = viewModel::setDailyTargetXp,
            onSetSoundEnabled = viewModel::setSoundEnabled,
            onSetChimesEnabled = viewModel::setChimesEnabled,
            onSetHapticsEnabled = viewModel::setHapticsEnabled,
            onSelectMetronomeTimeSignature = viewModel::setMetronomeTimeSignature,
            onOpenRhythmDrill = viewModel::openRhythmDrill,
            onPlayMetronomeTick = viewModel::playMetronomeBeat,
            onPlayRhythmTap = viewModel::playRhythmTapSound,
            onRecordRhythmDrillResult = viewModel::recordRhythmDrillResult,
            onSetStaffClefMode = viewModel::setStaffClefMode,
            onSetLearnerName = viewModel::setLearnerName,
            onSetKeyLabelMode = viewModel::setKeyLabelMode,
            onOpenKeySignatureDrill = viewModel::openKeySignatureDrill,
            onOpenWeakSpotReview = viewModel::openWeakSpotReview,
            onOpenMockExam = viewModel::openMockExam,
            onPlayEarSequence = viewModel::playEarSequence,
            onPlayExpressiveDemo = viewModel::playExpressiveDemo,
            onRecordDrillXpBonus = viewModel::recordDrillXpBonus,
            onRecordWeakSpotOutcome = viewModel::recordWeakSpotOutcome,
            onRecordMockExamResult = viewModel::recordMockExamResult,
            midiState = midiState,
            externalMidiNoteId = lastMidiNoteId,
            externalMidiNonce = lastMidiNonce,
            onRefreshMidiDevices = viewModel::refreshUsbMidiDevices,
            onExportProgressJson = viewModel::exportProgressJson,
            onImportProgressJson = viewModel::importProgressJson,
            onImportProgressJsonChecked = viewModel::importProgressJson,
            onResetAllProgress = viewModel::resetAllProgress,
            onSaveCustomProgression = viewModel::saveCustomProgression,
            onDeleteCustomProgression = viewModel::deleteCustomProgression,
            onSaveCustomDeck = viewModel::saveCustomDeck,
            onDeleteCustomDeck = viewModel::deleteCustomDeck,
            onExportCustomDecksJson = viewModel::exportCustomDecksJson,
            onImportCustomDecksJson = viewModel::importCustomDecksJson,
            studioProfiles = studioProfiles,
            onCreateStudioProfile = viewModel::createStudioProfile,
            onSwitchStudioProfile = viewModel::switchStudioProfile,
            onDeleteStudioProfile = viewModel::deleteStudioProfile,
            studioPinStatus = studioPinStatus,
            securityAudit = securityAudit,
            onEnableStudioPin = viewModel::enableStudioPin,
            onVerifyStudioPin = viewModel::verifyStudioPin,
            onDisableStudioPin = viewModel::disableStudioPin,
            onRecordAuditEvent = viewModel::recordAuditEvent,
            onClearWeakSpots = viewModel::clearWeakSpots,
            onClearMockExamScores = viewModel::clearMockExamScores,
            onClearCustomDecks = viewModel::clearCustomDecks,
            onTogglePinnedFeature = viewModel::togglePinnedFeature,
            onSetShortcutKeyBinding = viewModel::setShortcutKeyBinding,
            onClearAllShortcutKeyBindings = viewModel::clearAllShortcutKeyBindings,
            initialWidgetTarget = initialWidgetTarget,
            initialWidgetPinKey = initialWidgetPinKey,
            widgetTargetNonce = widgetTargetNonce,
            modifier = modifier,
        )
    }
}

@Composable
fun MusicTheoryMasterScaffold(
    progress: UserProgress = UserProgress(),
    lessonMode: LessonTabMode = LessonTabMode.GuidedLesson,
    metronomeRunning: Boolean = false,
    metronomeBpm: Int = 100,
    metronomeBeat: Int = 0,
    metronomeTimeSignature: MetronomeTimeSignature = MetronomeTimeSignature.FourFour,
    metronomeSwingEnabled: Boolean = false,
    onToggleMetronomeSwing: (Boolean) -> Unit = {},
    concertA4Hz: Int = 440,
    droneRunning: Boolean = false,
    droneRootPitchClass: Int = 0,
    droneIncludeFifth: Boolean = true,
    onToggleDrone: () -> Unit = {},
    onSelectDroneRoot: (Int) -> Unit = {},
    onSetDroneIncludeFifth: (Boolean) -> Unit = {},
    onSetConcertA4Hz: (Int) -> Unit = {},
    onPlayConcertA4Reference: () -> Unit = {},
    onPlayPolyrhythmClick: (Boolean, Boolean) -> Unit = { _, _ -> },
    onPlayFrequencies: (List<Double>, Boolean) -> Unit = { _, _ -> },
    onPlayRhythmDictation: (List<Int>, Int, Int, Boolean, Int) -> Unit = { _, _, _, _, _ -> },
    onSetThemeMode: (AppThemeMode) -> Unit = {},
    backgroundStopSignal: Int = 0,
    onToggleSound: () -> Unit = {},
    onSelectVoice: (SynthVoice) -> Unit = {},
    onSelectLessonMode: (LessonTabMode) -> Unit = {},
    onOpenLesson: (String) -> Unit = {},
    onSelectKey: (String) -> Unit = {},
    onOpenTransposedLesson: (String) -> Unit = {},
    onOpenSpeedReader: () -> Unit = {},
    onPlayNote: (String) -> Unit = {},
    onPlaySequence: (List<String>) -> Unit = {},
    onPlayLessonCompletion: (String) -> Unit = {},
    onSubmitLessonStep: (String, Int, String) -> Boolean = { lessonId, stepIdx, noteId ->
        MusicTheoryCatalog.lessonById(lessonId).steps.getOrNull(stepIdx)?.targetNoteId == noteId
    },
    onResetLesson: (String) -> Unit = {},
    onPlaySuccessChime: () -> Unit = {},
    onPlayErrorTone: () -> Unit = {},
    onRecordSpeedDrillResult: (Int, Int) -> Unit = { _, _ -> },
    onAuditionChord: (List<Int>, Boolean) -> Unit = { _, _ -> },
    onPlayGuitarNote: (Int) -> Unit = {},
    onSubmitEarAnswer: (Boolean, Int, List<Int>) -> Unit = { _, _, _ -> },
    onToggleMetronome: () -> Unit = {},
    onBpmChange: (Int) -> Unit = {},
    onTapTempo: () -> Unit = {},
    onPlayToolsChord: (List<Int>) -> Unit = {},
    onPlayCadence: (List<List<Int>>) -> Unit = {},
    onPlayScaleFormula: (List<Int>) -> Unit = {},
    onSetReminderEnabled: (Boolean) -> Unit = {},
    onSetReminderTime: (Int, Int) -> Unit = { _, _ -> },
    onSendTestReminder: () -> Boolean = { true },
    onSetDailyTargetXp: (Int) -> Unit = {},
    onSetSoundEnabled: (Boolean) -> Unit = {},
    onSetChimesEnabled: (Boolean) -> Unit = {},
    onSetHapticsEnabled: (Boolean) -> Unit = {},
    onSelectMetronomeTimeSignature: (MetronomeTimeSignature) -> Unit = {},
    onOpenRhythmDrill: () -> Unit = {},
    onPlayMetronomeTick: (MetronomeBeatAccent) -> Unit = {},
    onPlayRhythmTap: () -> Unit = {},
    onRecordRhythmDrillResult: (Int, Int, Boolean, Int, String?) -> Unit = { _, _, _, _, _ -> },
    onSetStaffClefMode: (StaffClefMode) -> Unit = {},
    onSetLearnerName: (String) -> Unit = {},
    onSetKeyLabelMode: (KeyLabelMode) -> Unit = {},
    onOpenKeySignatureDrill: () -> Unit = {},
    onOpenWeakSpotReview: () -> Unit = {},
    onOpenMockExam: () -> Unit = {},
    onPlayEarSequence: (List<List<Int>>, Int) -> Unit = { _, _ -> },
    onPlayExpressiveDemo: (List<ExpressiveNoteEvent>) -> Unit = {},
    onRecordDrillXpBonus: (Int) -> Unit = {},
    onRecordWeakSpotOutcome: (String, WeakSpotCategory, String, Boolean) -> Unit = { _, _, _, _ -> },
    onRecordMockExamResult: (Int, Int, Int) -> Unit = { _, _, _ -> },
    midiState: MidiConnectionState = MidiConnectionState(),
    externalMidiNoteId: String? = null,
    externalMidiNonce: Int = 0,
    onRefreshMidiDevices: () -> Unit = {},
    onExportProgressJson: suspend () -> String = { ProgressBackupCodec.encode(UserProgress()) },
    onImportProgressJson: suspend (String) -> BackupImportResult = { ProgressBackupCodec.decodeAndValidate(it) },
    onImportProgressJsonChecked: (suspend (String, Boolean) -> BackupImportResult)? = null,
    onResetAllProgress: () -> Unit = {},
    onSaveCustomProgression: (String, List<ProgressionSlot>) -> Unit = { _, _ -> },
    onDeleteCustomProgression: (String) -> Unit = {},
    onSaveCustomDeck: (CustomStudyDeck) -> Unit = {},
    onDeleteCustomDeck: (String) -> Unit = {},
    onExportCustomDecksJson: suspend () -> String = { CustomStudyDeckEngine.exportDecksJson(emptyList()) },
    onImportCustomDecksJson: suspend (String) -> CustomDeckImportResult = { CustomStudyDeckEngine.importDecksJson(it) },
    studioProfiles: List<StudioProfileSummary> = StudioProfileEngine.defaultSummaries(progress),
    onCreateStudioProfile: (String) -> Unit = {},
    onSwitchStudioProfile: (String) -> Unit = {},
    onDeleteStudioProfile: (String) -> Unit = {},
    studioPinStatus: StudioPinStatus = StudioPinStatus(),
    securityAudit: SecurityAuditSnapshot = SecurityAuditSnapshot(),
    onEnableStudioPin: suspend (String) -> Result<Unit> = { Result.success(Unit) },
    onVerifyStudioPin: suspend (String) -> PinVerifyOutcome = { PinVerifyOutcome.Success },
    onDisableStudioPin: suspend (String) -> PinVerifyOutcome = { PinVerifyOutcome.Success },
    onRecordAuditEvent: suspend (String, String) -> Unit = { _, _ -> },
    onClearWeakSpots: () -> Unit = {},
    onClearMockExamScores: () -> Unit = {},
    onClearCustomDecks: () -> Unit = {},
    onTogglePinnedFeature: (String) -> Unit = {},
    onSetShortcutKeyBinding: (String, String?) -> Unit = { _, _ -> },
    onClearAllShortcutKeyBindings: () -> Unit = {},
    initialWidgetTarget: WidgetDeepLinkTarget? = null,
    initialWidgetPinKey: String? = null,
    widgetTargetNonce: Int = 0,
    modifier: Modifier = Modifier,
) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    val xpFormatted = NumberFormat.getNumberInstance(Locale.US).format(progress.xpTotal)
    var pendingMasterJump by remember { mutableStateOf<MasterSearchCatalog.MasterJumpCommand?>(null) }
    var pendingMasterJumpNonce by remember { mutableIntStateOf(0) }
    var showShortcutKeysHelpDialog by remember { mutableStateOf(false) }

    val navigateToTab: (CadenceDestination) -> Unit = { target ->
        navController.navigate(target.route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    val handleMasterJump: (MasterSearchCatalog.MasterJumpCommand) -> Unit = { cmd ->
        pendingMasterJump = cmd
        pendingMasterJumpNonce++
        cmd.lessonId?.let { onOpenLesson(it) }
        cmd.transposedKeyId?.let { onOpenTransposedLesson(it) }
        when (cmd.lessonModeName) {
            null -> Unit
            "SpeedReader" -> onOpenSpeedReader()
            "RhythmDrill" -> onOpenRhythmDrill()
            "KeySignatures" -> onOpenKeySignatureDrill()
            "WeakSpotReview" -> onOpenWeakSpotReview()
            "MockExam" -> onOpenMockExam()
            else -> LessonTabMode.entries
                .firstOrNull { it.name == cmd.lessonModeName }
                ?.let(onSelectLessonMode)
        }
        when (cmd.tab) {
            MasterSearchCatalog.JumpTab.PATH -> navigateToTab(CadenceDestination.Path)
            MasterSearchCatalog.JumpTab.LESSON -> navigateToTab(CadenceDestination.Lesson)
            MasterSearchCatalog.JumpTab.HARMONY -> navigateToTab(CadenceDestination.Harmony)
            MasterSearchCatalog.JumpTab.TOOLS -> navigateToTab(CadenceDestination.Tools)
            MasterSearchCatalog.JumpTab.SEARCH -> navigateToTab(CadenceDestination.Search)
        }
    }

    LaunchedEffect(initialWidgetTarget, initialWidgetPinKey, widgetTargetNonce) {
        when (initialWidgetTarget) {
            null -> Unit
            WidgetDeepLinkTarget.Path -> navigateToTab(CadenceDestination.Path)
            WidgetDeepLinkTarget.SpeedReader -> {
                onOpenSpeedReader()
                navigateToTab(CadenceDestination.Lesson)
            }
            WidgetDeepLinkTarget.RhythmDrill -> {
                onOpenRhythmDrill()
                navigateToTab(CadenceDestination.Lesson)
            }
            WidgetDeepLinkTarget.SatbLab -> {
                onSelectLessonMode(LessonTabMode.SatbLab)
                navigateToTab(CadenceDestination.Lesson)
            }
            WidgetDeepLinkTarget.AnalysisLab -> {
                onSelectLessonMode(LessonTabMode.AnalysisLab)
                navigateToTab(CadenceDestination.Lesson)
            }
            WidgetDeepLinkTarget.CustomDecks -> {
                onSelectLessonMode(LessonTabMode.CustomDecks)
                navigateToTab(CadenceDestination.Lesson)
            }
            WidgetDeepLinkTarget.Search -> navigateToTab(CadenceDestination.Search)
            WidgetDeepLinkTarget.PinnedFeature -> {
                val resolved = initialWidgetPinKey?.let(MasterSearchCatalog::resolvePinnedItem)
                if (resolved != null) {
                    handleMasterJump(resolved.command)
                } else {
                    navigateToTab(CadenceDestination.Search)
                }
            }
        }
    }

    val pinController = remember(progress.pinnedFeatureIds, onTogglePinnedFeature) {
        FeaturePinController(
            pinnedIds = progress.pinnedFeatureIdSet,
            onTogglePin = onTogglePinnedFeature,
        )
    }

    CompositionLocalProvider(
        LocalHapticsEnabled provides progress.hapticsEnabled,
        LocalFeaturePinController provides pinController,
    ) {
        BoxWithConstraints(
            modifier = modifier
                .fillMaxSize()
                .background(CadenceCanvasBase)
                .onPreviewKeyEvent { keyEvent ->
                    if (keyEvent.type != KeyEventType.KeyDown) return@onPreviewKeyEvent false
                    if (showShortcutKeysHelpDialog || progress.shortcutKeyBindings.isEmpty()) {
                        return@onPreviewKeyEvent false
                    }
                    val combo = ShortcutKeysEngine.formatKeyEvent(keyEvent) ?: return@onPreviewKeyEvent false
                    val action = ShortcutKeysEngine.matchAction(progress.shortcutKeyBindings, combo)
                        ?: return@onPreviewKeyEvent false
                    when (action) {
                        ShortcutAction.ANALYSIS_LAB -> {
                            onSelectLessonMode(LessonTabMode.AnalysisLab)
                            navigateToTab(CadenceDestination.Lesson)
                            true
                        }
                        ShortcutAction.CIRCLE_OF_FIFTHS -> {
                            handleMasterJump(
                                MasterSearchCatalog.MasterJumpCommand(
                                    tab = MasterSearchCatalog.JumpTab.TOOLS,
                                    anchorId = "tools:circle_of_fifths",
                                ),
                            )
                            true
                        }
                        ShortcutAction.CONCERT_A4_TONE -> {
                            onPlayConcertA4Reference()
                            true
                        }
                        ShortcutAction.CUSTOM_DECKS -> {
                            onSelectLessonMode(LessonTabMode.CustomDecks)
                            navigateToTab(CadenceDestination.Lesson)
                            true
                        }
                        ShortcutAction.DIATONIC_CHORDS -> {
                            handleMasterJump(
                                MasterSearchCatalog.MasterJumpCommand(
                                    tab = MasterSearchCatalog.JumpTab.TOOLS,
                                    anchorId = "tools:diatonic_chords",
                                ),
                            )
                            true
                        }
                        ShortcutAction.GUIDED_LESSONS -> {
                            onSelectLessonMode(LessonTabMode.GuidedLesson)
                            navigateToTab(CadenceDestination.Lesson)
                            true
                        }
                        ShortcutAction.HARMONY_TAB -> {
                            navigateToTab(CadenceDestination.Harmony)
                            true
                        }
                        ShortcutAction.HELP_SHORTCUT_KEYS -> {
                            showShortcutKeysHelpDialog = true
                            true
                        }
                        ShortcutAction.KEY_SIGNATURE_DRILL -> {
                            onOpenKeySignatureDrill()
                            navigateToTab(CadenceDestination.Lesson)
                            true
                        }
                        ShortcutAction.LESSON_TAB -> {
                            navigateToTab(CadenceDestination.Lesson)
                            true
                        }
                        ShortcutAction.MASTER_SEARCH_TAB -> {
                            navigateToTab(CadenceDestination.Search)
                            true
                        }
                        ShortcutAction.METRONOME_TOGGLE -> {
                            onToggleMetronome()
                            true
                        }
                        ShortcutAction.METRONOME_TAP_TEMPO -> {
                            onTapTempo()
                            true
                        }
                        ShortcutAction.MOCK_EXAM -> {
                            onOpenMockExam()
                            navigateToTab(CadenceDestination.Lesson)
                            true
                        }
                        ShortcutAction.PATH_TAB -> {
                            navigateToTab(CadenceDestination.Path)
                            true
                        }
                        ShortcutAction.RHYTHM_DRILL -> {
                            onOpenRhythmDrill()
                            navigateToTab(CadenceDestination.Lesson)
                            true
                        }
                        ShortcutAction.SATB_LAB -> {
                            onSelectLessonMode(LessonTabMode.SatbLab)
                            navigateToTab(CadenceDestination.Lesson)
                            true
                        }
                        ShortcutAction.SETTINGS_SHORTCUT_KEYS -> {
                            handleMasterJump(
                                MasterSearchCatalog.MasterJumpCommand(
                                    tab = MasterSearchCatalog.JumpTab.TOOLS,
                                    anchorId = "tools:ShortcutKeysSettingsCard",
                                ),
                            )
                            true
                        }
                        ShortcutAction.SOUND_MUTE_TOGGLE -> {
                            onToggleSound()
                            true
                        }
                        ShortcutAction.SPEED_READER -> {
                            onOpenSpeedReader()
                            navigateToTab(CadenceDestination.Lesson)
                            true
                        }
                        ShortcutAction.STOP_ALL_AUDIO -> {
                            val hadActiveAudio = droneRunning || metronomeRunning
                            if (droneRunning) onToggleDrone()
                            if (metronomeRunning) onToggleMetronome()
                            hadActiveAudio
                        }
                        ShortcutAction.TONIC_DRONE_TOGGLE -> {
                            onToggleDrone()
                            true
                        }
                        ShortcutAction.TOOLS_SETTINGS_TAB -> {
                            navigateToTab(CadenceDestination.Tools)
                            true
                        }
                        ShortcutAction.WEAK_SPOT_REVIEW -> {
                            onOpenWeakSpotReview()
                            navigateToTab(CadenceDestination.Lesson)
                            true
                        }
                    }
                },
        ) {
            val useNavigationRail = maxWidth >= 600.dp
            Scaffold(
                modifier = Modifier.fillMaxSize(),
                containerColor = CadenceCanvasBase,
                topBar = {
                    CadenceTopBar(
                        streakLabel = "${progress.streakDays}d",
                        xpLabel = xpFormatted,
                        initials = progress.learnerInitials,
                        onOpenShortcutKeysHelp = { showShortcutKeysHelpDialog = true },
                        onOpenShortcutKeysSettings = {
                            handleMasterJump(
                                MasterSearchCatalog.MasterJumpCommand(
                                    tab = MasterSearchCatalog.JumpTab.TOOLS,
                                    anchorId = "tools:ShortcutKeysSettingsCard",
                                ),
                            )
                        },
                    )
                },
                bottomBar = {
                    if (!useNavigationRail) {
                        Column {
                            HorizontalDivider(color = CadenceSubtleHairline, thickness = 1.dp)
                            NavigationBar(
                                containerColor = CadenceSurfaceContainerLowest,
                                tonalElevation = 0.dp,
                            ) {
                                CadenceDestination.entries.forEach { destination ->
                                    val selected = currentDestination?.hierarchy?.any {
                                        it.route == destination.route
                                    } == true
                                    NavigationBarItem(
                                        selected = selected,
                                        onClick = { navigateToTab(destination) },
                                        icon = {
                                            Icon(
                                                imageVector = if (selected) destination.selectedIcon else destination.icon,
                                                contentDescription = destination.label,
                                            )
                                        },
                                        label = {
                                            Text(
                                                text = destination.label,
                                                style = MaterialTheme.typography.labelSmall,
                                            )
                                        },
                                        colors = NavigationBarItemDefaults.colors(
                                            selectedIconColor = CadencePrimary,
                                            selectedTextColor = CadencePrimary,
                                            indicatorColor = CadenceElectricViolet.copy(alpha = 0.22f),
                                            unselectedIconColor = CadenceOutline,
                                            unselectedTextColor = CadenceOutline,
                                        ),
                                    )
                                }
                            }
                        }
                    }
                },
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                ) {
                    if (useNavigationRail) {
                        NavigationRail(
                            containerColor = CadenceSurfaceContainerLowest,
                        ) {
                            CadenceDestination.entries.forEach { destination ->
                                val selected = currentDestination?.hierarchy?.any {
                                    it.route == destination.route
                                } == true
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { navigateToTab(destination) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) destination.selectedIcon else destination.icon,
                                            contentDescription = destination.label,
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = destination.label,
                                            style = MaterialTheme.typography.labelSmall,
                                        )
                                    },
                                    colors = NavigationRailItemDefaults.colors(
                                        selectedIconColor = CadencePrimary,
                                        selectedTextColor = CadencePrimary,
                                        indicatorColor = CadenceElectricViolet.copy(alpha = 0.22f),
                                        unselectedIconColor = CadenceOutline,
                                        unselectedTextColor = CadenceOutline,
                                    ),
                                )
                            }
                        }
                        VerticalDivider(color = CadenceSubtleHairline, thickness = 1.dp)
                    }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                        contentAlignment = Alignment.TopCenter,
                    ) {
                        NavHost(
                            navController = navController,
                            startDestination = CadenceDestination.Path.route,
                            modifier = Modifier
                                .fillMaxHeight()
                                .widthIn(max = if (useNavigationRail) 1040.dp else 720.dp),
                        ) {
            composable(CadenceDestination.Path.route) {
                PathScreen(
                    progress = progress,
                    onToggleSound = onToggleSound,
                    onCycleVoice = { onSelectVoice(progress.synthVoice.next()) },
                    onResumeLesson = {
                        onSelectLessonMode(LessonTabMode.GuidedLesson)
                        navigateToTab(CadenceDestination.Lesson)
                    },
                    onOpenHarmony = { navigateToTab(CadenceDestination.Harmony) },
                    onSelectLesson = { lessonId ->
                        onOpenLesson(lessonId)
                        navigateToTab(CadenceDestination.Lesson)
                    },
                    onOpenSpeedReader = {
                        onOpenSpeedReader()
                        navigateToTab(CadenceDestination.Lesson)
                    },
                    onOpenRhythmDrill = {
                        onOpenRhythmDrill()
                        navigateToTab(CadenceDestination.Lesson)
                    },
                    onOpenKeySignatureDrill = {
                        onOpenKeySignatureDrill()
                        navigateToTab(CadenceDestination.Lesson)
                    },
                    onOpenWeakSpotReview = {
                        onOpenWeakSpotReview()
                        navigateToTab(CadenceDestination.Lesson)
                    },
                    onOpenMockExam = {
                        onOpenMockExam()
                        navigateToTab(CadenceDestination.Lesson)
                    },
                    onSetReminderEnabled = onSetReminderEnabled,
                    onSetReminderTime = onSetReminderTime,
                    onSendTestReminder = onSendTestReminder,
                    onSetDailyTargetXp = onSetDailyTargetXp,
                    onSetLearnerName = onSetLearnerName,
                    backgroundStopSignal = backgroundStopSignal,
                    onPlayRoutineChime = onPlaySuccessChime,
                    onOpenTermsLab = {
                        onSelectLessonMode(LessonTabMode.TermsLab)
                        navigateToTab(CadenceDestination.Lesson)
                    },
                    onOpenTransposer = {
                        onSelectLessonMode(LessonTabMode.Transposer)
                        navigateToTab(CadenceDestination.Lesson)
                    },
                    onPlaySmartMixAudio = onPlayEarSequence,
                    onRecordSmartMixXp = onRecordDrillXpBonus,
                    onPlayErrorTone = onPlayErrorTone,
                    pendingMasterJump = pendingMasterJump,
                    pendingMasterJumpNonce = pendingMasterJumpNonce,
                    onConsumeMasterJump = { pendingMasterJump = null },
                )
            }
            composable(CadenceDestination.Lesson.route) {
                LessonScreen(
                    activeLessonId = progress.activeLessonId,
                    activeKeyId = progress.activeKeyId,
                    lessonMode = lessonMode,
                    progress = progress,
                    onSelectLessonMode = onSelectLessonMode,
                    onSelectLesson = onOpenLesson,
                    onSelectKey = onSelectKey,
                    onPlayNote = onPlayNote,
                    onPlaySequence = onPlaySequence,
                    onPlayLessonCompletion = onPlayLessonCompletion,
                    onSubmitLessonStep = onSubmitLessonStep,
                    onResetLesson = onResetLesson,
                    onPlaySuccessChime = onPlaySuccessChime,
                    onPlayErrorTone = onPlayErrorTone,
                    onRecordSpeedDrillResult = onRecordSpeedDrillResult,
                    metronomeBpm = metronomeBpm,
                    metronomeTimeSignature = metronomeTimeSignature,
                    metronomeSwingEnabled = metronomeSwingEnabled,
                    onToggleMetronomeSwing = onToggleMetronomeSwing,
                    onBpmChange = onBpmChange,
                    onSelectMetronomeTimeSignature = onSelectMetronomeTimeSignature,
                    onPlayMetronomeTick = onPlayMetronomeTick,
                    onPlayRhythmTap = onPlayRhythmTap,
                    onRecordRhythmDrillResult = onRecordRhythmDrillResult,
                    onSelectStaffClefMode = onSetStaffClefMode,
                    onSelectKeyLabelMode = onSetKeyLabelMode,
                    onAuditionChord = onAuditionChord,
                    onPlayEarSequence = onPlayEarSequence,
                    onPlayExpressiveDemo = onPlayExpressiveDemo,
                    onRecordDrillXpBonus = onRecordDrillXpBonus,
                    onRecordLessonWeakSpot = { key, catId, label, ok ->
                        WeakSpotCategory.byId(catId)?.let { onRecordWeakSpotOutcome(key, it, label, ok) }
                    },
                    onCompleteMockExam = onRecordMockExamResult,
                    midiDeviceName = midiState.connectedDeviceName,
                    externalMidiNoteId = externalMidiNoteId,
                    externalMidiNonce = externalMidiNonce,
                    onSaveCustomDeck = onSaveCustomDeck,
                    onDeleteCustomDeck = onDeleteCustomDeck,
                    onExportCustomDecksJson = onExportCustomDecksJson,
                    onImportCustomDecksJson = onImportCustomDecksJson,
                    pendingMasterJump = pendingMasterJump,
                    pendingMasterJumpNonce = pendingMasterJumpNonce,
                    onConsumeMasterJump = { pendingMasterJump = null },
                )
            }
            composable(CadenceDestination.Search.route) {
                SearchScreen(
                    pinnedFeatureIds = progress.pinnedFeatureIds,
                    onTogglePinnedFeature = onTogglePinnedFeature,
                    onSelectCommand = handleMasterJump,
                )
            }
            composable(CadenceDestination.Harmony.route) {
                HarmonyScreen(
                    onAuditionChord = onAuditionChord,
                    onSubmitEarAnswer = onSubmitEarAnswer,
                    keyLabelMode = progress.keyLabelMode,
                    externalMidiNoteId = externalMidiNoteId,
                    externalMidiNonce = externalMidiNonce,
                    onPlayNote = onPlayNote,
                    onPlayEarSequence = onPlayEarSequence,
                    onPlayFrequencies = onPlayFrequencies,
                    onPlayRhythmDictation = onPlayRhythmDictation,
                    onPlayCadence = onPlayCadence,
                    onPlaySuccessChime = onPlaySuccessChime,
                    onPlayErrorTone = onPlayErrorTone,
                    onRecordDrillXpBonus = onRecordDrillXpBonus,
                    onRecordEarWeakSpot = { key, catId, label, ok ->
                        WeakSpotCategory.byId(catId)?.let { onRecordWeakSpotOutcome(key, it, label, ok) }
                    },
                    pendingMasterJump = pendingMasterJump,
                    pendingMasterJumpNonce = pendingMasterJumpNonce,
                    onConsumeMasterJump = { pendingMasterJump = null },
                )
            }
            composable(CadenceDestination.Search.route) {
                SearchScreen(
                    pinnedFeatureIds = progress.pinnedFeatureIds,
                    onTogglePinnedFeature = onTogglePinnedFeature,
                    onSelectCommand = handleMasterJump,
                )
            }
            composable(CadenceDestination.Tools.route) {
                ToolsScreen(
                    metronomeRunning = metronomeRunning,
                    metronomeBpm = metronomeBpm,
                    metronomeBeat = metronomeBeat,
                    metronomeTimeSignature = metronomeTimeSignature,
                    metronomeSwingEnabled = metronomeSwingEnabled,
                    onToggleMetronomeSwing = onToggleMetronomeSwing,
                    onToggleMetronome = onToggleMetronome,
                    onBpmChange = onBpmChange,
                    onTapTempo = onTapTempo,
                    onSelectMetronomeTimeSignature = onSelectMetronomeTimeSignature,
                    onPlayChord = onPlayToolsChord,
                    onPlayCadence = onPlayCadence,
                    onPlayScaleFormula = onPlayScaleFormula,
                    onAuditionProgressionChord = onAuditionChord,
                    onPracticeKeyInLesson = { keyId ->
                        onOpenTransposedLesson(keyId)
                        navigateToTab(CadenceDestination.Lesson)
                    },
                    selectedVoice = progress.synthVoice,
                    onSelectVoice = onSelectVoice,
                    soundEnabled = progress.soundEnabled,
                    chimesEnabled = progress.chimesEnabled,
                    hapticsEnabled = progress.hapticsEnabled,
                    onSetSoundEnabled = onSetSoundEnabled,
                    onSetChimesEnabled = onSetChimesEnabled,
                    onSetHapticsEnabled = onSetHapticsEnabled,
                    staffClefMode = progress.staffClefMode,
                    keyLabelMode = progress.keyLabelMode,
                    onSelectStaffClefMode = onSetStaffClefMode,
                    onSelectKeyLabelMode = onSetKeyLabelMode,
                    midiState = midiState,
                    onRefreshMidiDevices = onRefreshMidiDevices,
                    onExportProgressJson = onExportProgressJson,
                    onImportProgressJson = onImportProgressJson,
                    onResetAllProgress = onResetAllProgress,
                    savedCustomProgressions = progress.savedCustomProgressions,
                    onSaveCustomProgression = onSaveCustomProgression,
                    onDeleteCustomProgression = onDeleteCustomProgression,
                    onPlayGuitarNote = onPlayGuitarNote,
                    concertA4Hz = concertA4Hz,
                    droneRunning = droneRunning,
                    droneRootPitchClass = droneRootPitchClass,
                    droneIncludeFifth = droneIncludeFifth,
                    onToggleDrone = onToggleDrone,
                    onSelectDroneRoot = onSelectDroneRoot,
                    onSetDroneIncludeFifth = onSetDroneIncludeFifth,
                    onSetConcertA4Hz = onSetConcertA4Hz,
                    onPlayConcertA4Reference = onPlayConcertA4Reference,
                    onPlayPolyrhythmClick = onPlayPolyrhythmClick,
                    onPlayFrequencies = onPlayFrequencies,
                    onPlaySuccessChime = onPlaySuccessChime,
                    onPlayErrorTone = onPlayErrorTone,
                    backgroundStopSignal = backgroundStopSignal,
                    onImportProgressJsonChecked = onImportProgressJsonChecked,
                    onPlayNoteMidi = { midi -> onPlayNote(MusicTheoryCatalog.canonicalNoteId(midi)) },
                    externalMidiNoteId = externalMidiNoteId,
                    externalMidiNonce = externalMidiNonce,
                    selectedThemeMode = progress.themeMode,
                    onSelectThemeMode = onSetThemeMode,
                    progress = progress,
                    studioProfiles = studioProfiles,
                    onCreateStudioProfile = onCreateStudioProfile,
                    onSwitchStudioProfile = onSwitchStudioProfile,
                    onDeleteStudioProfile = onDeleteStudioProfile,
                    studioPinStatus = studioPinStatus,
                    securityAudit = securityAudit,
                    onEnableStudioPin = onEnableStudioPin,
                    onVerifyStudioPin = onVerifyStudioPin,
                    onDisableStudioPin = onDisableStudioPin,
                    onRecordAuditEvent = onRecordAuditEvent,
                    onClearWeakSpots = onClearWeakSpots,
                    onClearMockExamScores = onClearMockExamScores,
                    onClearCustomDecks = onClearCustomDecks,
                    onSetShortcutKeyBinding = onSetShortcutKeyBinding,
                    onClearAllShortcutKeyBindings = onClearAllShortcutKeyBindings,
                    onNavigateToStudioTab = { tab ->
                        when (tab) {
                            au.curatedtech.musictheorymaster.model.StudioHubCatalog.StudioTabTarget.LESSON -> navigateToTab(CadenceDestination.Lesson)
                            au.curatedtech.musictheorymaster.model.StudioHubCatalog.StudioTabTarget.HARMONY -> navigateToTab(CadenceDestination.Harmony)
                            au.curatedtech.musictheorymaster.model.StudioHubCatalog.StudioTabTarget.PATH -> navigateToTab(CadenceDestination.Path)
                            au.curatedtech.musictheorymaster.model.StudioHubCatalog.StudioTabTarget.TOOLS -> navigateToTab(CadenceDestination.Tools)
                        }
                    },
                    pendingMasterJump = pendingMasterJump,
                    pendingMasterJumpNonce = pendingMasterJumpNonce,
                    onConsumeMasterJump = { pendingMasterJump = null },
                )
            }
            composable(CadenceDestination.Search.route) {
                SearchScreen(
                    pinnedFeatureIds = progress.pinnedFeatureIds,
                    onTogglePinnedFeature = onTogglePinnedFeature,
                    onSelectCommand = handleMasterJump,
                )
            }
                        }
                    }
                }
            }

            if (showShortcutKeysHelpDialog) {
                HelpShortcutKeysDialog(
                    bindings = progress.shortcutKeyBindings,
                    onDismiss = { showShortcutKeysHelpDialog = false },
                    onOpenSettings = {
                        handleMasterJump(
                            MasterSearchCatalog.MasterJumpCommand(
                                tab = MasterSearchCatalog.JumpTab.TOOLS,
                                anchorId = "tools:ShortcutKeysSettingsCard",
                            ),
                        )
                    },
                )
            }
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF0C0F17)
@Composable
fun MusicTheoryMasterAppPreview() {
    MusicTheoryMasterTheme {
        MusicTheoryMasterScaffold()
    }
}
