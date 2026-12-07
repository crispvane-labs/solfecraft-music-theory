package au.curatedtech.musictheorymaster.ui.screens

import android.os.SystemClock
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.Piano
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material.icons.outlined.TouchApp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import au.curatedtech.musictheorymaster.audio.ExpressiveNoteEvent
import au.curatedtech.musictheorymaster.audio.MetronomeBeatAccent
import au.curatedtech.musictheorymaster.audio.MetronomeTimeSignature
import au.curatedtech.musictheorymaster.data.UserProgress
import au.curatedtech.musictheorymaster.data.WeakSpotCategory
import au.curatedtech.musictheorymaster.model.CustomDeckImportResult
import au.curatedtech.musictheorymaster.model.CustomStudyDeck
import au.curatedtech.musictheorymaster.model.CustomStudyDeckEngine
import au.curatedtech.musictheorymaster.model.KeyLabelMode
import au.curatedtech.musictheorymaster.model.KeySignatureSpec
import au.curatedtech.musictheorymaster.model.MockExamScorer
import au.curatedtech.musictheorymaster.model.MusicTheoryCatalog
import au.curatedtech.musictheorymaster.model.RhythmDrillCatalog
import au.curatedtech.musictheorymaster.model.RhythmDrillScore
import au.curatedtech.musictheorymaster.model.RhythmFeel
import au.curatedtech.musictheorymaster.model.RhythmPracticeStyle
import au.curatedtech.musictheorymaster.model.RhythmScorer
import au.curatedtech.musictheorymaster.model.StaffClefMode
import au.curatedtech.musictheorymaster.model.StaffNoteCatalog
import au.curatedtech.musictheorymaster.model.MasterSearchCatalog
import au.curatedtech.musictheorymaster.ui.components.CadenceCard
import au.curatedtech.musictheorymaster.ui.components.LocalMasterSearchAnchorRegistry
import au.curatedtech.musictheorymaster.ui.components.MasterSearchAnchor
import au.curatedtech.musictheorymaster.ui.components.MasterSearchAnchorRegistry
import au.curatedtech.musictheorymaster.ui.components.masterSearchAnchor
import au.curatedtech.musictheorymaster.ui.components.masterSearchScrollContainer
import au.curatedtech.musictheorymaster.ui.components.CadenceTagChip
import au.curatedtech.musictheorymaster.ui.components.MusicalStaveCanvas
import au.curatedtech.musictheorymaster.ui.components.RhythmNotationCanvas
import au.curatedtech.musictheorymaster.ui.components.SegmentedStepBar
import au.curatedtech.musictheorymaster.ui.components.SingleNoteStaveCanvas
import au.curatedtech.musictheorymaster.ui.components.TouchPianoKeybed
import au.curatedtech.musictheorymaster.ui.components.rememberCadenceHaptics
import au.curatedtech.musictheorymaster.ui.theme.CadenceAmberGold
import au.curatedtech.musictheorymaster.ui.theme.CadenceCanvasBase
import au.curatedtech.musictheorymaster.ui.theme.CadenceCardBorder
import au.curatedtech.musictheorymaster.ui.theme.CadenceCardSurface
import au.curatedtech.musictheorymaster.ui.theme.CadenceDoneTint
import au.curatedtech.musictheorymaster.ui.theme.CadenceElectricViolet
import au.curatedtech.musictheorymaster.ui.theme.CadenceEmerald
import au.curatedtech.musictheorymaster.ui.theme.CadenceErrorVivid
import au.curatedtech.musictheorymaster.ui.theme.CadenceHeroStart
import au.curatedtech.musictheorymaster.ui.theme.CadenceLuminousCyan
import au.curatedtech.musictheorymaster.ui.theme.CadenceOnEmerald
import au.curatedtech.musictheorymaster.ui.theme.CadenceOnPrimary
import au.curatedtech.musictheorymaster.ui.theme.CadenceOnSecondary
import au.curatedtech.musictheorymaster.ui.theme.CadenceOnSurface
import au.curatedtech.musictheorymaster.ui.theme.CadenceOnSurfaceVariant
import au.curatedtech.musictheorymaster.ui.theme.CadenceOutline
import au.curatedtech.musictheorymaster.ui.theme.CadencePrimary
import au.curatedtech.musictheorymaster.ui.theme.CadenceSecondary
import au.curatedtech.musictheorymaster.ui.theme.CadenceSelectedTint
import au.curatedtech.musictheorymaster.ui.theme.CadenceSurfaceContainerHigh
import au.curatedtech.musictheorymaster.ui.theme.CadenceSurfaceFloating
import au.curatedtech.musictheorymaster.ui.theme.CadenceSurfaceRecessed
import au.curatedtech.musictheorymaster.ui.theme.MusicTheoryMasterTheme
import au.curatedtech.musictheorymaster.viewmodel.LessonTabMode
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.math.roundToLong
import kotlin.random.Random

@Composable
fun LessonScreen(
    activeLessonId: String = "unit_3_major_scale",
    activeKeyId: String = "C",
    lessonMode: LessonTabMode = LessonTabMode.GuidedLesson,
    progress: UserProgress = UserProgress(),
    onSelectLessonMode: (LessonTabMode) -> Unit = {},
    onSelectLesson: (String) -> Unit = {},
    onSelectKey: (String) -> Unit = {},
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
    metronomeBpm: Int = 100,
    metronomeTimeSignature: MetronomeTimeSignature = MetronomeTimeSignature.FourFour,
    metronomeSwingEnabled: Boolean = false,
    onToggleMetronomeSwing: (Boolean) -> Unit = {},
    onBpmChange: (Int) -> Unit = {},
    onSelectMetronomeTimeSignature: (MetronomeTimeSignature) -> Unit = {},
    onPlayMetronomeTick: (MetronomeBeatAccent) -> Unit = {},
    onPlayRhythmTap: () -> Unit = {},
    onRecordRhythmDrillResult: (Int, Int, Boolean, Int, String?) -> Unit = { _, _, _, _, _ -> },
    onSelectStaffClefMode: (StaffClefMode) -> Unit = {},
    onSelectKeyLabelMode: (KeyLabelMode) -> Unit = {},
    onAuditionChord: (List<Int>, Boolean) -> Unit = { _, _ -> },
    onPlayEarSequence: (List<List<Int>>, Int) -> Unit = { _, _ -> },
    onPlayExpressiveDemo: (List<ExpressiveNoteEvent>) -> Unit = {},
    onRecordDrillXpBonus: (Int) -> Unit = {},
    onRecordLessonWeakSpot: (String, String, String, Boolean) -> Unit = { _, _, _, _ -> },
    onCompleteMockExam: (Int, Int, Int) -> Unit = { _, _, _ -> },
    midiDeviceName: String? = null,
    externalMidiNoteId: String? = null,
    externalMidiNonce: Int = 0,
    initialRhythmStyle: RhythmPracticeStyle = RhythmPracticeStyle.SightReading,
    initialRhythmMeasures: Int = 1,
    initialRhythmScore: RhythmDrillScore? = null,
    onSaveCustomDeck: (CustomStudyDeck) -> Unit = {},
    onDeleteCustomDeck: (String) -> Unit = {},
    onExportCustomDecksJson: suspend () -> String = { CustomStudyDeckEngine.exportDecksJson(progress.savedCustomDecks) },
    onImportCustomDecksJson: suspend (String) -> CustomDeckImportResult = { CustomStudyDeckEngine.importDecksJson(it) },
    pendingMasterJump: MasterSearchCatalog.MasterJumpCommand? = null,
    pendingMasterJumpNonce: Int = 0,
    onConsumeMasterJump: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val haptics = rememberCadenceHaptics()
    val scrollState = rememberScrollState()
    val anchorRegistry = remember { MasterSearchAnchorRegistry() }
    var localMode by remember(lessonMode) { mutableStateOf(lessonMode) }
    var localLessonId by remember(activeLessonId) { mutableStateOf(activeLessonId) }
    var localKeyId by remember(activeKeyId) { mutableStateOf(activeKeyId) }
    var speedSubMode by remember { mutableIntStateOf(0) }
    var satbJumpIndex by remember { mutableStateOf<Int?>(null) }
    var analysisJumpIndex by remember { mutableStateOf<Int?>(null) }
    var transposerJumpIndex by remember { mutableStateOf<Int?>(null) }
    var termsJumpSubMode by remember { mutableStateOf<Int?>(null) }
    var termsJumpQuery by remember { mutableStateOf<String?>(null) }
    var subJumpNonce by remember { mutableIntStateOf(0) }

    LaunchedEffect(pendingMasterJump, pendingMasterJumpNonce) {
        val cmd = pendingMasterJump ?: return@LaunchedEffect
        if (cmd.tab != MasterSearchCatalog.JumpTab.LESSON) return@LaunchedEffect
        cmd.lessonModeName?.let { modeName ->
            LessonTabMode.entries.firstOrNull { it.name == modeName }?.let { localMode = it }
        }
        cmd.lessonId?.let { localLessonId = it }
        cmd.transposedKeyId?.let { localKeyId = it }
        cmd.speedSubMode?.let { speedSubMode = it.coerceIn(0, 2) }
        satbJumpIndex = cmd.satbSubTabIndex
        analysisJumpIndex = cmd.analysisSubTabIndex
        transposerJumpIndex = cmd.transposerSubTabIndex
        termsJumpSubMode = cmd.termsSubModeIndex
        termsJumpQuery = cmd.termsInitialQuery
        subJumpNonce++

        val anchor = cmd.anchorId
        if (anchor == null) {
            scrollState.animateScrollTo(0)
        } else {
            var y: Int? = anchorRegistry.resolveScrollY(anchor)
            var attempts = 0
            while (y == null && attempts < 16) {
                kotlinx.coroutines.delay(35)
                y = anchorRegistry.resolveScrollY(anchor)
                attempts++
            }
            scrollState.animateScrollTo(y ?: 0)
        }
        onConsumeMasterJump()
    }
    var localClefMode by remember(progress.staffClefMode) { mutableStateOf(progress.staffClefMode) }
    var localKeyLabelMode by remember(progress.keyLabelMode) { mutableStateOf(progress.keyLabelMode) }

    val currentLesson = MusicTheoryCatalog.lessonFor(localLessonId, localKeyId, localClefMode)
    val steps = currentLesson.steps
    val currentStepIndex = progress.stepIndexFor(currentLesson.id, currentLesson.keyId)
    val isCompleted = currentStepIndex >= steps.size
    val activeStep = steps[currentStepIndex.coerceIn(0, steps.lastIndex)]

    var selectedNoteId by remember(currentLesson.id, currentLesson.keyId, localClefMode, currentStepIndex) {
        mutableStateOf<String?>(null)
    }
    var lastCheckFeedback by remember(currentLesson.id, currentLesson.keyId, localClefMode, currentStepIndex) {
        mutableStateOf<String?>(null)
    }
    var lastCheckPassed by remember(currentLesson.id, currentLesson.keyId, localClefMode, currentStepIndex) {
        mutableStateOf<Boolean?>(null)
    }
    var keybedOctaveShift by remember(currentLesson.id, currentLesson.keyId, localClefMode) {
        mutableIntStateOf(0)
    }

    LaunchedEffect(externalMidiNonce) {
        if (externalMidiNonce > 0 && externalMidiNoteId != null && localMode == LessonTabMode.GuidedLesson) {
            selectedNoteId = externalMidiNoteId
            lastCheckFeedback = null
            lastCheckPassed = null
        }
    }

    CompositionLocalProvider(LocalMasterSearchAnchorRegistry provides anchorRegistry) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(CadenceCanvasBase)
            .verticalScroll(scrollState)
            .masterSearchScrollContainer(anchorRegistry)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        // 0. Mode Switch Row 1 (Lessons | Speed Reader | Rhythm) + Row 2 (Key Signatures | Weak Spots)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(CadenceSurfaceRecessed)
                .border(1.dp, CadenceCardBorder, RoundedCornerShape(12.dp))
                .padding(4.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                LessonModeTabButton(
                    label = "Lessons",
                    icon = Icons.Filled.School,
                    selected = localMode == LessonTabMode.GuidedLesson,
                    onClick = {
                        haptics.keyTap()
                        localMode = LessonTabMode.GuidedLesson
                        onSelectLessonMode(LessonTabMode.GuidedLesson)
                    },
                    modifier = Modifier.weight(1f),
                )
                LessonModeTabButton(
                    label = "Speed Reader",
                    icon = Icons.Filled.Bolt,
                    selected = localMode == LessonTabMode.SpeedReader,
                    onClick = {
                        haptics.keyTap()
                        localMode = LessonTabMode.SpeedReader
                        onSelectLessonMode(LessonTabMode.SpeedReader)
                    },
                    modifier = Modifier.weight(1.15f),
                )
                LessonModeTabButton(
                    label = "Rhythm",
                    icon = Icons.Outlined.Timer,
                    selected = localMode == LessonTabMode.RhythmDrill,
                    onClick = {
                        haptics.keyTap()
                        localMode = LessonTabMode.RhythmDrill
                        onSelectLessonMode(LessonTabMode.RhythmDrill)
                    },
                    modifier = Modifier.weight(1f),
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                LessonModeTabButton(
                    label = "Key Signatures",
                    icon = Icons.Filled.MusicNote,
                    selected = localMode == LessonTabMode.KeySignatures,
                    onClick = {
                        haptics.keyTap()
                        localMode = LessonTabMode.KeySignatures
                        onSelectLessonMode(LessonTabMode.KeySignatures)
                    },
                    modifier = Modifier.weight(1.1f),
                )
                LessonModeTabButton(
                    label = "Weak Spots",
                    icon = Icons.Filled.AutoAwesome,
                    selected = localMode == LessonTabMode.WeakSpotReview,
                    onClick = {
                        haptics.keyTap()
                        localMode = LessonTabMode.WeakSpotReview
                        onSelectLessonMode(LessonTabMode.WeakSpotReview)
                    },
                    modifier = Modifier.weight(1f),
                )
                LessonModeTabButton(
                    label = "Mock Exam",
                    icon = Icons.Filled.CheckCircle,
                    selected = localMode == LessonTabMode.MockExam,
                    onClick = {
                        haptics.keyTap()
                        localMode = LessonTabMode.MockExam
                        onSelectLessonMode(LessonTabMode.MockExam)
                    },
                    modifier = Modifier.weight(1f),
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                LessonModeTabButton(
                    label = "Terms & Signs",
                    icon = Icons.Filled.LibraryMusic,
                    selected = localMode == LessonTabMode.TermsLab,
                    onClick = {
                        haptics.keyTap()
                        localMode = LessonTabMode.TermsLab
                        onSelectLessonMode(LessonTabMode.TermsLab)
                    },
                    modifier = Modifier.weight(1f),
                )
                LessonModeTabButton(
                    label = "Transposer",
                    icon = Icons.Filled.AutoAwesome,
                    selected = localMode == LessonTabMode.Transposer,
                    onClick = {
                        haptics.keyTap()
                        localMode = LessonTabMode.Transposer
                        onSelectLessonMode(LessonTabMode.Transposer)
                    },
                    modifier = Modifier.weight(1f),
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                LessonModeTabButton(
                    label = "SATB Lab",
                    icon = Icons.Filled.AutoAwesome,
                    selected = localMode == LessonTabMode.SatbLab,
                    onClick = {
                        haptics.keyTap()
                        localMode = LessonTabMode.SatbLab
                        onSelectLessonMode(LessonTabMode.SatbLab)
                    },
                    modifier = Modifier.weight(1f),
                )
                LessonModeTabButton(
                    label = "Analysis",
                    icon = Icons.Filled.LibraryMusic,
                    selected = localMode == LessonTabMode.AnalysisLab,
                    onClick = {
                        haptics.keyTap()
                        localMode = LessonTabMode.AnalysisLab
                        onSelectLessonMode(LessonTabMode.AnalysisLab)
                    },
                    modifier = Modifier.weight(1f),
                )
                LessonModeTabButton(
                    label = "My Decks",
                    icon = Icons.Filled.School,
                    selected = localMode == LessonTabMode.CustomDecks,
                    onClick = {
                        haptics.keyTap()
                        localMode = LessonTabMode.CustomDecks
                        onSelectLessonMode(LessonTabMode.CustomDecks)
                    },
                    modifier = Modifier.weight(1f),
                )
            }
        }

        if (localMode == LessonTabMode.SatbLab) {
            MasterSearchAnchor("lesson:satb_mode", pinKey = "lesson-satb-sub-${satbJumpIndex ?: 0}") {
                SatbHarmonySection(
                    onPlayProgression = onPlayEarSequence,
                    onAuditionChord = onAuditionChord,
                    onPlaySuccessChime = onPlaySuccessChime,
                    onPlayErrorTone = onPlayErrorTone,
                    onRecordXpBonus = onRecordDrillXpBonus,
                    initialSubTabIndex = satbJumpIndex,
                    initialSubTabNonce = subJumpNonce,
                )
            }
            return@Column
        }

        if (localMode == LessonTabMode.AnalysisLab) {
            MasterSearchAnchor("lesson:analysis_mode", pinKey = "lesson-analysis-sub-${analysisJumpIndex ?: 0}") {
                AnalysisLabSection(
                    onPlayProgression = onPlayEarSequence,
                    onPlaySuccessChime = onPlaySuccessChime,
                    onPlayErrorTone = onPlayErrorTone,
                    onRecordXpBonus = onRecordDrillXpBonus,
                    initialSubTabIndex = analysisJumpIndex,
                    initialSubTabNonce = subJumpNonce,
                )
            }
            return@Column
        }

        if (localMode == LessonTabMode.CustomDecks) {
            MasterSearchAnchor("lesson:custom_decks_mode", pinKey = "lesson-mode-custom-decks") {
                CustomStudyDecksSection(
                    savedDecks = progress.savedCustomDecks,
                    onSaveCustomDeck = onSaveCustomDeck,
                    onDeleteCustomDeck = onDeleteCustomDeck,
                    onExportCustomDecksJson = onExportCustomDecksJson,
                    onImportCustomDecksJson = onImportCustomDecksJson,
                    onPlayAudioSequence = onPlayEarSequence,
                    onPlaySuccessChime = onPlaySuccessChime,
                    onPlayErrorTone = onPlayErrorTone,
                    onRecordXpBonus = onRecordDrillXpBonus,
                )
            }
            return@Column
        }

        if (localMode == LessonTabMode.TermsLab) {
            MasterSearchAnchor("lesson:terms_mode", pinKey = "lesson-mode-terms-lab") {
                MusicalTermsSection(
                    onPlayExpressiveDemo = onPlayExpressiveDemo,
                    onPlaySuccessChime = onPlaySuccessChime,
                    onPlayErrorTone = onPlayErrorTone,
                    onRecordXpBonus = onRecordDrillXpBonus,
                    onRecordWeakSpotOutcome = { key, category, label, correct ->
                        onRecordLessonWeakSpot(key, category.id, label, correct)
                    },
                    initialSubModeIndex = termsJumpSubMode,
                    initialSearchQuery = termsJumpQuery,
                    initialJumpNonce = subJumpNonce,
                )
            }
            return@Column
        }

        if (localMode == LessonTabMode.Transposer) {
            MasterSearchAnchor("lesson:transposer_mode", pinKey = "lesson-transposer-sub-${transposerJumpIndex ?: 0}") {
                TranspositionSection(
                    onPlayAudioSequence = onPlayEarSequence,
                    onPlaySuccessChime = onPlaySuccessChime,
                    onPlayErrorTone = onPlayErrorTone,
                    onRecordXpBonus = onRecordDrillXpBonus,
                    onRecordWeakSpotOutcome = { key, category, label, correct ->
                        onRecordLessonWeakSpot(key, category.id, label, correct)
                    },
                    initialSubTabIndex = transposerJumpIndex,
                    initialSubTabNonce = subJumpNonce,
                )
            }
            return@Column
        }

        if (localMode == LessonTabMode.KeySignatures) {
            MasterSearchAnchor("lesson:keysig_mode", pinKey = "lesson-mode-key-signatures") {
                KeySignatureDrillSection(
                    initialClefMode = localClefMode,
                    onAuditionTonic = { notes -> onAuditionChord(notes, true) },
                    onPlaySuccessChime = onPlaySuccessChime,
                    onPlayErrorTone = onPlayErrorTone,
                    onRecordKeySigResult = { spec: KeySignatureSpec, correct: Boolean, xp: Int ->
                        if (correct && xp > 0) onRecordDrillXpBonus(xp)
                        onRecordLessonWeakSpot("keysig_${spec.id}", "keysig", spec.majorName, correct)
                    },
                )
            }
            return@Column
        }

        if (localMode == LessonTabMode.WeakSpotReview) {
            MasterSearchAnchor("lesson:weakspot_mode", pinKey = "lesson-mode-weak-spots") {
                WeakSpotReviewSection(
                    progress = progress,
                    onPlayAudioSequence = onPlayEarSequence,
                    onPlaySuccessChime = onPlaySuccessChime,
                    onPlayErrorTone = onPlayErrorTone,
                    onRecordWeakSpotOutcome = { key, category, label, correct ->
                        onRecordLessonWeakSpot(key, category.id, label, correct)
                    },
                    onRecordXpBonus = onRecordDrillXpBonus,
                )
            }
            return@Column
        }

        if (localMode == LessonTabMode.MockExam) {
            MasterSearchAnchor("lesson:mockexam_mode", pinKey = "lesson-mode-mock-exam") {
                MockExamSection(
                    progress = progress,
                    onPlayAudioSequence = onPlayEarSequence,
                    onPlaySuccessChime = onPlaySuccessChime,
                    onPlayErrorTone = onPlayErrorTone,
                    onRecordWeakSpotOutcome = { key, category, label, correct ->
                        onRecordLessonWeakSpot(key, category.id, label, correct)
                    },
                    onCompleteMockExam = onCompleteMockExam,
                )
            }
            return@Column
        }

        if (localMode == LessonTabMode.SpeedReader) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(CadenceSurfaceRecessed)
                    .border(1.dp, CadenceCardBorder, RoundedCornerShape(10.dp))
                    .padding(3.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                listOf("Speed Note Reader", "8-Bar Etude Flow", "Chord Play").forEachIndexed { idx, label ->
                    val selected = speedSubMode == idx
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (selected) CadenceSelectedTint else Color.Transparent)
                            .clickable {
                                haptics.keyTap()
                                speedSubMode = idx
                            }
                            .padding(vertical = 7.dp, horizontal = 4.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                            ),
                            color = if (selected) CadencePrimary else CadenceOnSurfaceVariant,
                            maxLines = 1,
                            softWrap = false,
                        )
                    }
                }
            }
            if (speedSubMode == 0) {
                MasterSearchAnchor("lesson:speed_notes", pinKey = "lesson-mode-speed-reader") {
                SpeedNoteReaderSection(
                    progress = progress,
                    clefMode = localClefMode,
                    keyLabelMode = localKeyLabelMode,
                    midiDeviceName = midiDeviceName,
                    externalMidiNoteId = externalMidiNoteId,
                    externalMidiNonce = externalMidiNonce,
                    onSelectClefMode = { mode ->
                        localClefMode = mode
                        onSelectStaffClefMode(mode)
                    },
                    onSelectKeyLabelMode = { mode ->
                        localKeyLabelMode = mode
                        onSelectKeyLabelMode(mode)
                    },
                    onPlayNote = onPlayNote,
                    onPlaySuccessChime = onPlaySuccessChime,
                    onPlayErrorTone = onPlayErrorTone,
                    onRecordSpeedDrillResult = onRecordSpeedDrillResult,
                    onRecordNoteWeakSpot = { noteId, hit ->
                        onRecordLessonWeakSpot(
                            "note_${localClefMode.id}_$noteId",
                            WeakSpotCategory.Note.id,
                            "${localClefMode.shortLabel} ${StaffNoteCatalog.pitchLabelForNote(noteId, false)}",
                            hit,
                        )
                    },
                    onBackToLessons = {
                        localMode = LessonTabMode.GuidedLesson
                        onSelectLessonMode(LessonTabMode.GuidedLesson)
                    },
                )
                }
            } else if (speedSubMode == 1) {
                MasterSearchAnchor("lesson:speed_etudes", pinKey = "lesson-speed-sub-etudes") {
                SightReadingEtudeSection(
                    clefMode = localClefMode,
                    keyLabelMode = localKeyLabelMode,
                    midiDeviceName = midiDeviceName,
                    externalMidiNoteId = externalMidiNoteId,
                    externalMidiNonce = externalMidiNonce,
                    onSelectClefMode = { mode ->
                        localClefMode = mode
                        onSelectStaffClefMode(mode)
                    },
                    onPlayNote = onPlayNote,
                    onPlayEtude = onPlayEarSequence,
                    onPlaySuccessChime = onPlaySuccessChime,
                    onPlayErrorTone = onPlayErrorTone,
                    onRecordXpBonus = onRecordDrillXpBonus,
                )
                }
            } else {
                MasterSearchAnchor("lesson:speed_chords", pinKey = "lesson-speed-sub-chords") {
                ChordSightPlayingSection(
                    keyLabelMode = localKeyLabelMode,
                    midiDeviceName = midiDeviceName,
                    externalMidiNoteId = externalMidiNoteId,
                    externalMidiNonce = externalMidiNonce,
                    onPlayNote = onPlayNote,
                    onPlayChordSequence = onPlayEarSequence,
                    onPlaySuccessChime = onPlaySuccessChime,
                    onPlayErrorTone = onPlayErrorTone,
                    onRecordXpBonus = onRecordDrillXpBonus,
                )
                }
            }
            return@Column
        }

        if (localMode == LessonTabMode.RhythmDrill) {
            RhythmSightReadingSection(
                progress = progress,
                metronomeBpm = metronomeBpm,
                metronomeTimeSignature = metronomeTimeSignature,
                metronomeSwingEnabled = metronomeSwingEnabled,
                onToggleSwing = onToggleMetronomeSwing,
                onBpmChange = onBpmChange,
                onSelectMetronomeTimeSignature = onSelectMetronomeTimeSignature,
                onPlayMetronomeTick = onPlayMetronomeTick,
                onPlayRhythmTap = onPlayRhythmTap,
                onRecordRhythmDrillResult = onRecordRhythmDrillResult,
                onRecordRhythmWeakSpot = { meterLabel, meterId, passed ->
                    onRecordLessonWeakSpot("rhythm_$meterId", WeakSpotCategory.Rhythm.id, "$meterLabel Rhythm", passed)
                },
                onPlayEarSequence = onPlayEarSequence,
                onPlayExpressiveDemo = onPlayExpressiveDemo,
                onPlaySuccessChime = onPlaySuccessChime,
                onPlayErrorTone = onPlayErrorTone,
                onRecordDrillXpBonus = onRecordDrillXpBonus,
                initialRhythmStyle = initialRhythmStyle,
                initialRhythmMeasures = initialRhythmMeasures,
                initialRhythmScore = initialRhythmScore,
            )
            return@Column
        }

        // Unit Quick Selector (5 Interactive Curriculum Units)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            MusicTheoryCatalog.curriculumLessons.forEachIndexed { idx, lesson ->
                val isSelectedUnit = lesson.id == currentLesson.id
                val isUnitDone = lesson.id in progress.completedLessonIds
                val shortChipLabel = when (idx) {
                    0 -> "1. Staff"
                    1 -> "2. Intervals"
                    2 -> "3. C Major"
                    3 -> "4. C Minor"
                    4 -> "5. 7th Chords"
                    5 -> "6. Harm. Min"
                    6 -> "7. Modes"
                    7 -> "8. Dom. 7th"
                    8 -> "9. Mel. Min"
                    9 -> "10. Cadences"
                    10 -> "11. Sec. Dom"
                    else -> "12. Modulate"
                }
                Row(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(
                            when {
                                isSelectedUnit -> CadenceElectricViolet.copy(alpha = 0.25f)
                                isUnitDone -> CadenceDoneTint
                                else -> CadenceSurfaceFloating
                            },
                        )
                        .border(
                            width = if (isSelectedUnit) 1.5.dp else 1.dp,
                            color = when {
                                isSelectedUnit -> CadencePrimary
                                isUnitDone -> CadenceSecondary.copy(alpha = 0.55f)
                                else -> CadenceCardBorder
                            },
                            shape = CircleShape,
                        )
                        .clickable {
                            haptics.keyTap()
                            localLessonId = lesson.id
                            onSelectLesson(lesson.id)
                        }
                        .padding(horizontal = 12.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    if (isUnitDone) {
                        Icon(
                            imageVector = Icons.Filled.CheckCircle,
                            contentDescription = null,
                            tint = CadenceSecondary,
                            modifier = Modifier.size(13.dp),
                        )
                    }
                    Text(
                        text = shortChipLabel,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = when {
                            isSelectedUnit -> CadencePrimary
                            isUnitDone -> CadenceSecondary
                            else -> CadenceOnSurfaceVariant
                        },
                    )
                }
            }
        }

        // 12-Key Transposition Strip (for Major & Natural Minor scale lessons)
        if (currentLesson.supportsTransposition) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .masterSearchAnchor("lesson:key_strip", anchorRegistry)
                    .horizontalScroll(rememberScrollState()),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(
                    text = "KEY:",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.7.sp,
                    ),
                    color = CadenceOutline,
                    modifier = Modifier.padding(end = 2.dp),
                )
                MusicTheoryCatalog.transpositionKeys.forEach { keyOption ->
                    val isKeySelected = keyOption.id == currentLesson.keyId
                    val hasCompletedKey = progress.stepIndexFor(currentLesson.id, keyOption.id) >= currentLesson.steps.size
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(
                                when {
                                    isKeySelected -> CadenceSecondary.copy(alpha = 0.22f)
                                    hasCompletedKey -> CadenceEmerald.copy(alpha = 0.14f)
                                    else -> CadenceSurfaceRecessed
                                },
                            )
                            .border(
                                width = if (isKeySelected) 1.5.dp else 1.dp,
                                color = when {
                                    isKeySelected -> CadenceSecondary
                                    hasCompletedKey -> CadenceEmerald.copy(alpha = 0.55f)
                                    else -> CadenceCardBorder
                                },
                                shape = RoundedCornerShape(8.dp),
                            )
                            .semantics { contentDescription = "Key ${keyOption.majorDisplayName}" }
                            .clickable {
                                haptics.keyTap()
                                localKeyId = keyOption.id
                                onSelectKey(keyOption.id)
                                onPlayNote(MusicTheoryCatalog.canonicalNoteId(keyOption.tonicMidi))
                            }
                            .padding(horizontal = 10.dp, vertical = 5.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = keyOption.shortLabel,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = when {
                                isKeySelected -> CadenceSecondary
                                hasCompletedKey -> CadenceEmerald
                                else -> CadenceOnSurfaceVariant
                            },
                        )
                    }
                }
            }
        }

        // 1. Lesson Header & Dynamic Step Bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(CadenceSurfaceFloating)
                    .border(1.dp, CadenceCardBorder, CircleShape)
                    .clickable {
                        haptics.keyTap()
                        onResetLesson(currentLesson.id)
                    },
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = if (isCompleted) Icons.Filled.Refresh else Icons.Filled.Pause,
                    contentDescription = if (isCompleted) "Restart lesson" else "Reset lesson",
                    tint = CadenceOnSurfaceVariant,
                    modifier = Modifier.size(18.dp),
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = currentLesson.unitTag,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = CadenceSecondary,
                )
                Text(
                    text = currentLesson.title,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = CadenceOnSurface,
                )
            }
            val badgeCount = if (isCompleted) "${steps.size}/${steps.size}" else "${activeStep.stepNumber}/${steps.size}"
            CadenceTagChip(
                text = "$badgeCount steps",
                accent = if (isCompleted) CadenceEmerald else CadenceOnSurfaceVariant,
                containerAlpha = 0.14f,
                borderAlpha = 0.25f,
            )
        }

        SegmentedStepBar(
            totalSteps = steps.size,
            completedCount = currentStepIndex.coerceIn(0, steps.size),
            activeIndex = currentStepIndex.coerceAtMost(steps.lastIndex),
        )

        // 2. Lesson Guide Card
        MasterSearchAnchor("lesson:lesson_guide", pinKey = "curriculum-lesson-${currentLesson.id}") {
        CadenceCard(
            backgroundBrush = Brush.verticalGradient(
                listOf(CadenceHeroStart, CadenceCardSurface),
            ),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top,
            ) {
                Text(
                    text = currentLesson.title,
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                    color = CadenceOnSurface,
                    modifier = Modifier.weight(1f),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Row(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(CadenceAmberGold.copy(alpha = 0.14f))
                        .border(1.dp, CadenceAmberGold.copy(alpha = 0.35f), CircleShape)
                        .padding(horizontal = 10.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Icon(
                        imageVector = Icons.Filled.AutoAwesome,
                        contentDescription = null,
                        tint = CadenceAmberGold,
                        modifier = Modifier.size(12.dp),
                    )
                    Text(
                        text = currentLesson.formulaBadge,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = CadenceAmberGold,
                    )
                }
            }
            Spacer(modifier = Modifier.height(12.dp))

            val pattern = currentLesson.formulaNodes.mapNotNull { it.stepTag }
            if (pattern.isNotEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(CadenceSurfaceRecessed)
                        .border(1.dp, CadenceCardBorder, RoundedCornerShape(12.dp))
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = "Unit Construction Pattern:",
                        style = MaterialTheme.typography.bodySmall,
                        color = CadenceOnSurfaceVariant,
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        pattern.forEachIndexed { idx, step ->
                            val isAccent = step == "H" || step == "m3" || step.startsWith("Line")
                            val isCurrent = !isCompleted && idx == currentStepIndex
                            Box(
                                modifier = Modifier
                                    .widthIn(min = if (pattern.size > 6) 28.dp else 44.dp)
                                    .height(28.dp)
                                    .clip(RoundedCornerShape(7.dp))
                                    .background(
                                        when {
                                            idx < currentStepIndex -> CadenceEmerald.copy(alpha = 0.22f)
                                            isAccent -> CadenceLuminousCyan.copy(alpha = 0.24f)
                                            else -> CadenceElectricViolet.copy(alpha = 0.24f)
                                        },
                                    )
                                    .border(
                                        width = if (isCurrent) 1.5.dp else 1.dp,
                                        color = when {
                                            isCurrent -> CadenceAmberGold
                                            idx < currentStepIndex -> CadenceEmerald.copy(alpha = 0.6f)
                                            isAccent -> CadenceSecondary.copy(alpha = 0.6f)
                                            else -> CadencePrimary.copy(alpha = 0.4f)
                                        },
                                        shape = RoundedCornerShape(7.dp),
                                    )
                                    .padding(horizontal = 4.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = step,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontSize = if (step.length > 2) 9.sp else 11.sp,
                                        fontWeight = FontWeight.Bold,
                                    ),
                                    color = when {
                                        idx < currentStepIndex -> CadenceEmerald
                                        isAccent -> CadenceSecondary
                                        else -> CadencePrimary
                                    },
                                )
                            }
                            if (idx < pattern.lastIndex) {
                                Text(text = "-", style = MaterialTheme.typography.labelSmall, color = CadenceOutline)
                            }
                        }
                    }
                    Text(
                        text = currentLesson.pathSubtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = CadenceOnSurfaceVariant,
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (isCompleted) CadenceEmerald.copy(alpha = 0.14f) else CadenceSelectedTint)
                    .border(
                        1.dp,
                        if (isCompleted) CadenceEmerald.copy(alpha = 0.5f) else CadencePrimary.copy(alpha = 0.28f),
                        RoundedCornerShape(12.dp),
                    )
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Icon(
                    imageVector = if (isCompleted) Icons.Filled.CheckCircle else Icons.AutoMirrored.Filled.HelpOutline,
                    contentDescription = null,
                    tint = if (isCompleted) CadenceEmerald else CadencePrimary,
                    modifier = Modifier.size(18.dp),
                )
                Text(
                    text = if (isCompleted) {
                        buildAnnotatedString {
                            withStyle(SpanStyle(color = CadenceEmerald, fontWeight = FontWeight.Bold)) {
                                append("${currentLesson.title} Mastered! ")
                            }
                            append("Play any piano key freely or listen to the full musical sequence below.")
                        }
                    } else if (activeStep.promptOverride != null) {
                        buildAnnotatedString {
                            append(activeStep.promptOverride)
                        }
                    } else {
                        buildAnnotatedString {
                            append("Current step: Find the ")
                            withStyle(SpanStyle(color = CadenceSecondary, fontWeight = FontWeight.Bold)) {
                                append(activeStep.intervalType)
                            }
                            append("\nfrom ")
                            withStyle(SpanStyle(color = CadencePrimary, fontWeight = FontWeight.Bold)) {
                                append(MusicTheoryCatalog.displayNoteName(activeStep.fromNoteId, currentLesson.preferFlats))
                            }
                            append(" to reach the next target note.")
                        }
                    },
                    style = MaterialTheme.typography.bodySmall.copy(lineHeight = 18.sp),
                    color = CadenceOnSurface,
                )
            }
        }
        }

        // 3. Musical Stave Notation Card (Treble / Bass / Grand Staff)
        MasterSearchAnchor("lesson:musical_stave") {
        CadenceCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(
                        imageVector = Icons.Filled.LibraryMusic,
                        contentDescription = null,
                        tint = CadencePrimary,
                        modifier = Modifier.size(16.dp),
                    )
                    Text(
                        text = when (localClefMode) {
                            StaffClefMode.Treble -> "TREBLE CLEF NOTATION"
                            StaffClefMode.Bass -> "BASS CLEF NOTATION"
                            StaffClefMode.Alto -> "ALTO C-CLEF NOTATION"
                            StaffClefMode.Tenor -> "TENOR C-CLEF NOTATION"
                            StaffClefMode.GrandStaff -> "GRAND STAFF NOTATION"
                        },
                        style = MaterialTheme.typography.labelSmall.copy(
                            letterSpacing = 0.6.sp,
                            fontWeight = FontWeight.Bold,
                        ),
                        color = CadenceOnSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = currentLesson.keySignatureLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = CadenceSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            StaffClefSelectorRow(
                selectedMode = localClefMode,
                onSelectMode = { mode ->
                    haptics.keyTap()
                    localClefMode = mode
                    selectedNoteId = null
                    lastCheckFeedback = null
                    lastCheckPassed = null
                    onSelectStaffClefMode(mode)
                },
            )
            Spacer(modifier = Modifier.height(10.dp))
            MusicalStaveCanvas(
                selectedNoteId = selectedNoteId,
                stepIndex = currentStepIndex,
                lesson = currentLesson,
                clefMode = localClefMode,
            )
        }
        }

        // 4. Compact Non-Overflowing Formula Flow Strip (Polish Fix #3)
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "FORMULA FLOW",
                style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.8.sp),
                color = CadenceOnSurfaceVariant,
            )
            val nodes = currentLesson.formulaNodes
            val activeTargetSlot = if (isCompleted) nodes.size else currentStepIndex + 1
            val isCompactEight = nodes.size >= 8
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(if (isCompactEight) 2.dp else 4.dp),
            ) {
                nodes.forEachIndexed { idx, node ->
                    val label = when {
                        idx < activeTargetSlot -> node.displayLabel
                        idx == activeTargetSlot -> selectedNoteId?.let { selId ->
                            if (selId == activeStep.targetNoteId) {
                                node.displayLabel
                            } else {
                                MusicTheoryCatalog.displayNoteName(selId, currentLesson.preferFlats)
                            }
                        } ?: "?"
                        else -> node.displayLabel
                    }
                    val bg = when {
                        idx < activeTargetSlot - 1 -> CadenceSecondary
                        idx == activeTargetSlot - 1 -> CadencePrimary
                        idx == activeTargetSlot -> if (selectedNoteId == activeStep.targetNoteId) {
                            CadenceEmerald
                        } else {
                            CadenceAmberGold.copy(alpha = 0.20f)
                        }
                        else -> CadenceSurfaceFloating
                    }
                    val txtColor = when {
                        idx < activeTargetSlot - 1 -> CadenceOnSecondary
                        idx == activeTargetSlot - 1 -> CadenceOnPrimary
                        idx == activeTargetSlot -> if (selectedNoteId == activeStep.targetNoteId) {
                            CadenceOnEmerald
                        } else {
                            CadenceAmberGold
                        }
                        else -> CadenceOnSurfaceVariant
                    }
                    val borderColor = when {
                        idx == activeTargetSlot -> if (selectedNoteId == activeStep.targetNoteId) {
                            CadenceEmerald
                        } else {
                            CadenceAmberGold.copy(alpha = 0.6f)
                        }
                        else -> Color.Transparent
                    }
                    Box(
                        modifier = Modifier
                            .widthIn(min = if (isCompactEight) 24.dp else 32.dp)
                            .height(if (isCompactEight) 25.dp else 28.dp)
                            .clip(RoundedCornerShape(7.dp))
                            .background(bg)
                            .border(1.dp, borderColor, RoundedCornerShape(7.dp))
                            .padding(horizontal = if (label.length > 2) 6.dp else 4.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = if (isCompactEight) 10.sp else 11.sp,
                                fontWeight = FontWeight.Bold,
                            ),
                            color = txtColor,
                        )
                    }
                    if (idx < nodes.lastIndex) {
                        val tag = node.stepTag
                        val arrowText = if (tag != null) "${tag}›" else "→"
                        Text(
                            text = arrowText,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = if (isCompactEight) 9.sp else 10.sp,
                            ),
                            color = if (idx < activeTargetSlot) CadenceSecondary else CadenceOutline,
                        )
                    }
                }
            }
        }

        // 5. Touch Keybed Card (Plays real piano audio + haptics on tap)
        MasterSearchAnchor("lesson:touch_keybed") {
        CadenceCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Piano,
                        contentDescription = null,
                        tint = CadenceSecondary,
                        modifier = Modifier.size(16.dp),
                    )
                    Text(
                        text = "Touch Keybed",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = CadenceOnSurface,
                    )
                }
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(CadenceAmberGold.copy(alpha = 0.14f))
                        .border(1.dp, CadenceAmberGold.copy(alpha = 0.35f), RoundedCornerShape(10.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.TouchApp,
                        contentDescription = null,
                        tint = CadenceAmberGold,
                        modifier = Modifier.size(13.dp),
                    )
                    Text(
                        text = "Tap key to play note",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                        color = CadenceAmberGold,
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))

            val pianoWindow = MusicTheoryCatalog.pianoWindowFor(currentLesson.tonicMidi)
            val shiftedMinWhite = (pianoWindow.minWhiteMidi + keybedOctaveShift * 12).coerceIn(36, 72)
            val windowSpan = (pianoWindow.maxWhiteMidi - pianoWindow.minWhiteMidi).coerceAtLeast(12)
            val shiftedMaxWhite = (shiftedMinWhite + windowSpan).coerceAtMost(84)

            KeybedControlStrip(
                keyLabelMode = localKeyLabelMode,
                onSelectKeyLabelMode = { mode ->
                    haptics.keyTap()
                    localKeyLabelMode = mode
                    onSelectKeyLabelMode(mode)
                },
                octaveShift = keybedOctaveShift,
                onOctaveDelta = { delta ->
                    haptics.keyTap()
                    keybedOctaveShift = (keybedOctaveShift + delta).coerceIn(-1, 1)
                },
                onOctaveReset = {
                    haptics.keyTap()
                    keybedOctaveShift = 0
                },
            )

            if (midiDeviceName != null) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    CadenceTagChip(text = "USB MIDI: $midiDeviceName", accent = CadenceEmerald)
                }
            }
            Spacer(modifier = Modifier.height(8.dp))

            TouchPianoKeybed(
                selectedNoteId = selectedNoteId,
                onNoteSelected = { tapped ->
                    haptics.keyTap()
                    onPlayNote(tapped)
                    selectedNoteId = tapped
                    lastCheckFeedback = null
                    lastCheckPassed = null
                },
                completedNoteIds = if (isCompleted) {
                    currentLesson.formulaNodes.map { it.noteId }
                } else {
                    activeStep.completedNoteIds
                },
                nextTargetNoteId = if (isCompleted) null else activeStep.targetNoteId,
                preferFlats = currentLesson.preferFlats,
                minWhiteMidi = shiftedMinWhite,
                maxWhiteMidi = shiftedMaxWhite,
                keyLabelMode = localKeyLabelMode,
            )

            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(CadenceSurfaceRecessed)
                    .border(1.dp, CadenceCardBorder, RoundedCornerShape(10.dp))
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(
                        imageVector = Icons.Filled.MusicNote,
                        contentDescription = null,
                        tint = CadenceSecondary,
                        modifier = Modifier.size(15.dp),
                    )
                    val displayName = selectedNoteId?.let {
                        MusicTheoryCatalog.displayNoteName(it, currentLesson.preferFlats)
                    } ?: "None"
                    Text(
                        text = "Selected: $displayName",
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                        color = CadenceOnSurface,
                    )
                }
                val stepsDist = selectedNoteId?.let {
                    MusicTheoryCatalog.semitoneDistanceFrom(activeStep.fromNoteId, it)
                } ?: 0
                Text(
                    text = "Distance: $stepsDist ${if (stepsDist == 1) "semitone" else "semitones"}",
                    style = MaterialTheme.typography.labelSmall,
                    color = CadenceAmberGold,
                )
            }
        }
        }

        // 6. Hear Built Notes & Target Interval Card
        CadenceCard(contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp)) {
            val builtLabels = activeStep.completedNoteIds.takeLast(2).joinToString(" & ") {
                MusicTheoryCatalog.displayNoteName(it, currentLesson.preferFlats)
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .clickable {
                            haptics.keyTap()
                            if (isCompleted) {
                                onPlayLessonCompletion(currentLesson.id)
                            } else {
                                onPlaySequence(activeStep.completedNoteIds)
                            }
                        }
                        .padding(4.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(CadenceDoneTint)
                            .border(1.dp, CadenceSecondary.copy(alpha = 0.45f), CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                            contentDescription = "Hear notes",
                            tint = CadenceSecondary,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                    Column {
                        Text(
                            text = if (isCompleted) "Hear Full Unit" else "Hear $builtLabels",
                            style = MaterialTheme.typography.titleMedium.copy(fontSize = 14.sp),
                            color = CadenceOnSurface,
                        )
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(3.dp),
                            verticalAlignment = Alignment.Bottom,
                        ) {
                            listOf(6.dp, 12.dp, 8.dp, 10.dp, 5.dp).forEach { barH ->
                                Box(
                                    modifier = Modifier
                                        .width(3.dp)
                                        .height(barH)
                                        .clip(CircleShape)
                                        .background(CadenceSecondary),
                                )
                            }
                        }
                    }
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = if (isCompleted) "UNIT COMPLETE" else "TARGET INTERVAL",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                        color = CadenceOnSurfaceVariant,
                    )
                    Text(
                        text = if (isCompleted) currentLesson.title else activeStep.intervalType.substringBefore(" ("),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = if (isCompleted) CadenceEmerald else CadenceAmberGold,
                    )
                    Text(
                        text = if (isCompleted) {
                            currentLesson.formulaBadge
                        } else {
                            val keyWord = if (activeStep.semitones == 1) "Key" else "Keys"
                            val fromLabel = MusicTheoryCatalog.displayNoteName(
                                activeStep.fromNoteId,
                                currentLesson.preferFlats,
                            )
                            "${activeStep.semitones} $keyWord Right of $fromLabel"
                        },
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                        color = CadenceSecondary,
                    )
                }
            }
        }

        // Inline check feedback if verified
        lastCheckFeedback?.let { feedback ->
            val accent = if (lastCheckPassed == true) CadenceEmerald else CadenceErrorVivid
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(accent.copy(alpha = 0.14f))
                    .border(1.dp, accent.copy(alpha = 0.55f), RoundedCornerShape(12.dp))
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(
                    imageVector = Icons.Filled.CheckCircle,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(18.dp),
                )
                Text(
                    text = feedback,
                    style = MaterialTheme.typography.bodySmall,
                    color = CadenceOnSurface,
                )
            }
        }

        // 7. Primary Bottom Action Row
        if (isCompleted) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Button(
                    onClick = {
                        haptics.confirm()
                        onPlayLessonCompletion(currentLesson.id)
                    },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CadencePrimary,
                        contentColor = CadenceOnPrimary,
                    ),
                ) {
                    Icon(imageVector = Icons.Filled.PlayArrow, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Play Full Sequence",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        modifier = Modifier.padding(vertical = 4.dp),
                    )
                }
                OutlinedButton(
                    onClick = {
                        haptics.keyTap()
                        onResetLesson(currentLesson.id)
                    },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = CadenceSecondary),
                ) {
                    Icon(imageVector = Icons.Filled.Refresh, contentDescription = null)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Restart", modifier = Modifier.padding(vertical = 4.dp))
                }
            }
        } else {
            val activeSelection = selectedNoteId
            Button(
                onClick = {
                    if (activeSelection != null) {
                        val passed = onSubmitLessonStep(currentLesson.id, currentStepIndex, activeSelection)
                        if (passed) {
                            haptics.confirm()
                            selectedNoteId = null
                            lastCheckPassed = true
                            lastCheckFeedback = "Nice! +10 XP earned."
                        } else {
                            haptics.reject()
                            val noteLabel = MusicTheoryCatalog.displayNoteName(
                                activeSelection,
                                currentLesson.preferFlats,
                            )
                            val fromLabel = MusicTheoryCatalog.displayNoteName(
                                activeStep.fromNoteId,
                                currentLesson.preferFlats,
                            )
                            val dist = MusicTheoryCatalog.semitoneDistanceFrom(activeStep.fromNoteId, activeSelection)
                            lastCheckPassed = false
                            lastCheckFeedback =
                                "Not quite — $noteLabel is $dist semitone(s) from $fromLabel (need ${activeStep.semitones} right)."
                        }
                    }
                },
                enabled = activeSelection != null,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = CadencePrimary,
                    contentColor = CadenceOnPrimary,
                    disabledContainerColor = CadenceSurfaceContainerHigh,
                    disabledContentColor = CadenceOnSurfaceVariant,
                ),
            ) {
                Icon(imageVector = Icons.Filled.CheckCircle, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (activeSelection == null) {
                        "Select Note on Piano"
                    } else {
                        "Check ${MusicTheoryCatalog.displayNoteName(activeSelection, currentLesson.preferFlats)}"
                    },
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    modifier = Modifier.padding(vertical = 4.dp),
                )
            }
        }
    }
    }
}

@Composable
private fun LessonModeTabButton(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .clip(RoundedCornerShape(9.dp))
            .background(if (selected) CadenceSelectedTint else Color.Transparent)
            .border(
                width = 1.dp,
                color = if (selected) CadencePrimary.copy(alpha = 0.65f) else Color.Transparent,
                shape = RoundedCornerShape(9.dp),
            )
            .clickable { onClick() }
            .padding(horizontal = 4.dp, vertical = 9.dp),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (selected) CadencePrimary else CadenceOnSurfaceVariant,
            modifier = Modifier.size(15.dp),
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 11.5.sp,
                fontWeight = FontWeight.Bold,
            ),
            color = if (selected) CadencePrimary else CadenceOnSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun StaffClefSelectorRow(
    selectedMode: StaffClefMode,
    onSelectMode: (StaffClefMode) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(CadenceSurfaceRecessed)
            .border(1.dp, CadenceCardBorder, RoundedCornerShape(10.dp))
            .padding(3.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = "CLEF",
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.5.sp,
            ),
            color = CadenceOutline,
            modifier = Modifier.padding(horizontal = 5.dp),
        )
        StaffClefMode.entries.forEach { mode ->
            val selected = mode == selectedMode
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(7.dp))
                    .background(if (selected) CadencePrimary.copy(alpha = 0.22f) else Color.Transparent)
                    .border(
                        width = 1.dp,
                        color = if (selected) CadencePrimary.copy(alpha = 0.65f) else Color.Transparent,
                        shape = RoundedCornerShape(7.dp),
                    )
                    .semantics { contentDescription = "Clef ${mode.label}" }
                    .clickable { onSelectMode(mode) }
                    .padding(vertical = 6.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = mode.shortLabel,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 11.sp,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                    ),
                    color = if (selected) CadencePrimary else CadenceOnSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun KeybedControlStrip(
    keyLabelMode: KeyLabelMode,
    onSelectKeyLabelMode: (KeyLabelMode) -> Unit,
    octaveShift: Int? = null,
    onOctaveDelta: (Int) -> Unit = {},
    onOctaveReset: () -> Unit = {},
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(CadenceSurfaceRecessed)
                .border(1.dp, CadenceCardBorder, RoundedCornerShape(10.dp))
                .padding(3.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "KEYS",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.6.sp,
                ),
                color = CadenceOutline,
                modifier = Modifier.padding(horizontal = 8.dp),
            )
            KeyLabelMode.entries.forEach { mode ->
                val selected = mode == keyLabelMode
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(7.dp))
                        .background(if (selected) CadenceSecondary.copy(alpha = 0.18f) else Color.Transparent)
                        .border(
                            width = 1.dp,
                            color = if (selected) CadenceSecondary.copy(alpha = 0.6f) else Color.Transparent,
                            shape = RoundedCornerShape(7.dp),
                        )
                        .semantics { contentDescription = "Key labels ${mode.label}" }
                        .clickable { onSelectKeyLabelMode(mode) }
                        .padding(vertical = 5.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = mode.shortLabel,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 11.sp,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        ),
                        color = if (selected) CadenceSecondary else CadenceOnSurfaceVariant,
                        maxLines = 1,
                    )
                }
            }
            if (octaveShift != null) {
                RhythmBpmPill("-8va") { onOctaveDelta(-1) }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(7.dp))
                        .background(if (octaveShift == 0) CadenceSurfaceFloating else CadenceAmberGold.copy(alpha = 0.18f))
                        .border(1.dp, CadenceCardBorder, RoundedCornerShape(7.dp))
                        .clickable { onOctaveReset() }
                        .padding(horizontal = 6.dp, vertical = 4.dp),
                ) {
                    Text(
                        text = if (octaveShift == 0) "0va" else "${if (octaveShift > 0) "+" else ""}${octaveShift}va",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold),
                        color = if (octaveShift == 0) CadenceOnSurfaceVariant else CadenceAmberGold,
                    )
                }
                RhythmBpmPill("+8va") { onOctaveDelta(1) }
            }
        }
    }
}

@Composable
private fun SpeedNoteReaderSection(
    progress: UserProgress,
    clefMode: StaffClefMode,
    keyLabelMode: KeyLabelMode,
    midiDeviceName: String? = null,
    externalMidiNoteId: String? = null,
    externalMidiNonce: Int = 0,
    onSelectClefMode: (StaffClefMode) -> Unit,
    onSelectKeyLabelMode: (KeyLabelMode) -> Unit,
    onPlayNote: (String) -> Unit,
    onPlaySuccessChime: () -> Unit,
    onPlayErrorTone: () -> Unit,
    onRecordSpeedDrillResult: (Int, Int) -> Unit,
    onRecordNoteWeakSpot: (String, Boolean) -> Unit = { _, _ -> },
    onBackToLessons: () -> Unit,
) {
    val haptics = rememberCadenceHaptics()
    val coroutineScope = rememberCoroutineScope()
    val totalNotes = 10
    val sprintDurationSeconds = 45

    var sprintRunKey by remember { mutableIntStateOf(0) }
    var promptNotes by remember(sprintRunKey, clefMode) {
        mutableStateOf(generateSprintNotes(totalNotes, clefMode))
    }
    var grandStaffLowOctave by remember(clefMode) { mutableStateOf(false) }
    var questionIdx by remember(sprintRunKey, clefMode) { mutableIntStateOf(0) }
    var secondsLeft by remember(sprintRunKey, clefMode) { mutableIntStateOf(sprintDurationSeconds) }
    var correctCount by remember(sprintRunKey, clefMode) { mutableIntStateOf(0) }
    var attemptsCount by remember(sprintRunKey, clefMode) { mutableIntStateOf(0) }
    var sprintStreak by remember(sprintRunKey, clefMode) { mutableIntStateOf(0) }
    var tappedNoteId by remember(sprintRunKey, clefMode) { mutableStateOf<String?>(null) }
    var lastTapCorrect by remember(sprintRunKey, clefMode) { mutableStateOf<Boolean?>(null) }
    var isAdvancing by remember(sprintRunKey, clefMode) { mutableStateOf(false) }
    var sprintFinished by remember(sprintRunKey, clefMode) { mutableStateOf(false) }
    var hasRecordedRun by remember(sprintRunKey, clefMode) { mutableStateOf(false) }

    LaunchedEffect(sprintRunKey, sprintFinished) {
        while (!sprintFinished && secondsLeft > 0) {
            delay(1_000L)
            if (!sprintFinished) {
                secondsLeft -= 1
                if (secondsLeft <= 0) {
                    sprintFinished = true
                }
            }
        }
    }

    LaunchedEffect(sprintFinished) {
        if (sprintFinished && !hasRecordedRun) {
            hasRecordedRun = true
            onRecordSpeedDrillResult(correctCount, attemptsCount)
        }
    }

    val targetNoteId = promptNotes.getOrElse(questionIdx.coerceIn(0, totalNotes - 1)) { "C4" }
    val liveAccuracy = if (attemptsCount > 0) {
        ((correctCount.toFloat() / attemptsCount.toFloat()) * 100f).roundToInt().coerceIn(0, 100)
    } else {
        100
    }

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        // Sprint Telemetry Header
        CadenceCard(
            borderColor = CadenceElectricViolet.copy(alpha = 0.35f),
            backgroundBrush = Brush.verticalGradient(
                listOf(CadenceHeroStart, CadenceCardSurface),
            ),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Text(
                        text = "SPEED NOTE READER SPRINT",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = CadenceSecondary,
                            letterSpacing = 0.8.sp,
                            fontWeight = FontWeight.Bold,
                        ),
                    )
                    Text(
                        text = if (sprintFinished) {
                            "Sprint Complete"
                        } else {
                            "Note ${(questionIdx + 1).coerceAtMost(totalNotes)} of $totalNotes"
                        },
                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                        color = CadenceOnSurface,
                    )
                }
                val timerAccent = when {
                    secondsLeft <= 10 -> CadenceErrorVivid
                    else -> CadenceEmerald
                }
                Row(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(timerAccent.copy(alpha = 0.16f))
                        .border(1.dp, timerAccent.copy(alpha = 0.45f), CircleShape)
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Schedule,
                        contentDescription = null,
                        tint = timerAccent,
                        modifier = Modifier.size(14.dp),
                    )
                    Text(
                        text = "${secondsLeft}s",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = timerAccent,
                    )
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            SegmentedStepBar(
                totalSteps = totalNotes,
                completedCount = questionIdx.coerceIn(0, totalNotes),
                activeIndex = questionIdx.coerceAtMost(totalNotes - 1),
            )
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                CadenceTagChip(
                    text = "$correctCount/$totalNotes Hits • Streak $sprintStreak",
                    accent = CadenceAmberGold,
                )
                Text(
                    text = if (progress.bestSpeedScore > 0) {
                        "Best: ${progress.bestSpeedScore}/10 (${progress.bestSpeedAccuracy}%)"
                    } else {
                        "Accuracy: $liveAccuracy%"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = CadenceOnSurfaceVariant,
                )
            }
        }

        if (sprintFinished) {
            val earnedXp = (correctCount * 4).coerceAtLeast(5)
            CadenceCard(
                borderColor = CadenceEmerald.copy(alpha = 0.45f),
                backgroundBrush = Brush.verticalGradient(
                    listOf(CadenceDoneTint, CadenceCardSurface),
                ),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Icon(
                        imageVector = Icons.Filled.CheckCircle,
                        contentDescription = null,
                        tint = CadenceEmerald,
                        modifier = Modifier.size(26.dp),
                    )
                    Column {
                        Text(
                            text = if (secondsLeft <= 0) "Time's Up!" else "All $totalNotes Notes Read!",
                            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                            color = CadenceOnSurface,
                        )
                        Text(
                            text = "Accuracy $liveAccuracy% • +$earnedXp XP saved",
                            style = MaterialTheme.typography.bodySmall,
                            color = CadenceEmerald,
                        )
                    }
                }
                Spacer(modifier = Modifier.height(14.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Button(
                        onClick = {
                            haptics.keyTap()
                            sprintRunKey += 1
                        },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = CadencePrimary,
                            contentColor = CadenceOnPrimary,
                        ),
                    ) {
                        Icon(imageVector = Icons.Filled.Refresh, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Play Again",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            modifier = Modifier.padding(vertical = 4.dp),
                        )
                    }
                    OutlinedButton(
                        onClick = {
                            haptics.keyTap()
                            onBackToLessons()
                        },
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = CadenceSecondary),
                    ) {
                        Text("Lessons", modifier = Modifier.padding(vertical = 4.dp))
                    }
                }
            }
        } else {
            // Live Staff Sight-Reading Card
            CadenceCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "READ STAFF & TAP PIANO KEY",
                        style = MaterialTheme.typography.labelSmall.copy(
                            letterSpacing = 0.7.sp,
                            fontWeight = FontWeight.Bold,
                        ),
                        color = CadenceOnSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = when (clefMode) {
                            StaffClefMode.Treble -> "C4 – C5 Natural"
                            StaffClefMode.Bass -> "C3 – C4 Natural"
                            StaffClefMode.Alto -> "F3 – G4 Natural"
                            StaffClefMode.Tenor -> "D3 – E4 Natural"
                            StaffClefMode.GrandStaff -> "C3 – C5 Grand Staff"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = CadenceSecondary,
                        maxLines = 1,
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                StaffClefSelectorRow(
                    selectedMode = clefMode,
                    onSelectMode = { mode ->
                        haptics.keyTap()
                        onSelectClefMode(mode)
                    },
                )
                Spacer(modifier = Modifier.height(10.dp))
                SingleNoteStaveCanvas(
                    targetNoteId = targetNoteId,
                    feedbackCorrect = lastTapCorrect,
                    clefMode = clefMode,
                )
            }

            // Blind Touch Piano Keybed (with clef octave & exam label controls)
            val keyWindow = when {
                clefMode == StaffClefMode.Bass -> StaffNoteCatalog.bassKeyWindow()
                clefMode == StaffClefMode.Alto -> StaffNoteCatalog.altoKeyWindow()
                clefMode == StaffClefMode.Tenor -> StaffNoteCatalog.tenorKeyWindow()
                clefMode == StaffClefMode.GrandStaff && grandStaffLowOctave -> StaffNoteCatalog.bassKeyWindow()
                else -> StaffNoteCatalog.trebleKeyWindow()
            }
            CadenceCard {
                KeybedControlStrip(
                    keyLabelMode = keyLabelMode,
                    onSelectKeyLabelMode = { mode ->
                        haptics.keyTap()
                        onSelectKeyLabelMode(mode)
                    },
                )
                if (clefMode == StaffClefMode.GrandStaff) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(CadenceSurfaceRecessed)
                            .border(1.dp, CadenceCardBorder, RoundedCornerShape(10.dp))
                            .padding(3.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        listOf(true to "LH Bass (C3–C4)", false to "RH Treble (C4–C5)").forEach { (isLow, label) ->
                            val selected = grandStaffLowOctave == isLow
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(7.dp))
                                    .background(if (selected) CadencePrimary.copy(alpha = 0.2f) else Color.Transparent)
                                    .border(
                                        1.dp,
                                        if (selected) CadencePrimary.copy(alpha = 0.6f) else Color.Transparent,
                                        RoundedCornerShape(7.dp),
                                    )
                                    .clickable {
                                        haptics.keyTap()
                                        grandStaffLowOctave = isLow
                                    }
                                    .padding(vertical = 5.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontSize = 11.sp,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                    ),
                                    color = if (selected) CadencePrimary else CadenceOnSurfaceVariant,
                                    maxLines = 1,
                                )
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                val submitNoteAttempt: (String, Boolean) -> Unit = { tapped, playAudio ->
                    if (!isAdvancing && !sprintFinished) {
                        haptics.keyTap()
                        if (playAudio) onPlayNote(tapped)
                        val hit = tapped == targetNoteId
                        onRecordNoteWeakSpot(targetNoteId, hit)
                        tappedNoteId = tapped
                        lastTapCorrect = hit
                        attemptsCount += 1
                        if (hit) {
                            correctCount += 1
                            sprintStreak += 1
                            haptics.confirm()
                            onPlaySuccessChime()
                        } else {
                            sprintStreak = 0
                            haptics.reject()
                            onPlayErrorTone()
                        }
                        isAdvancing = true
                        coroutineScope.launch {
                            delay(420L)
                            if (questionIdx + 1 >= totalNotes) {
                                questionIdx = totalNotes
                                sprintFinished = true
                            } else {
                                questionIdx += 1
                            }
                            tappedNoteId = null
                            lastTapCorrect = null
                            isAdvancing = false
                        }
                    }
                }
                LaunchedEffect(externalMidiNonce) {
                    if (externalMidiNonce > 0 && externalMidiNoteId != null) {
                        submitNoteAttempt(externalMidiNoteId, false)
                    }
                }
                if (midiDeviceName != null) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 6.dp),
                    ) {
                        CadenceTagChip(text = "USB MIDI: $midiDeviceName", accent = CadenceEmerald)
                    }
                }
                TouchPianoKeybed(
                    selectedNoteId = tappedNoteId,
                    onNoteSelected = { tapped -> submitNoteAttempt(tapped, true) },
                    completedNoteIds = emptyList(),
                    nextTargetNoteId = null,
                    selectedCorrect = lastTapCorrect,
                    minWhiteMidi = keyWindow.minWhiteMidi,
                    maxWhiteMidi = keyWindow.maxWhiteMidi,
                    keyLabelMode = keyLabelMode,
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = when (lastTapCorrect) {
                            true -> "✓ Spot on!"
                            false -> "Target was ${StaffNoteCatalog.pitchLabelForNote(targetNoteId, false)}"
                            null -> when (clefMode) {
                                StaffClefMode.Bass -> "Keys match Bass C3 up to Middle C (C4)."
                                StaffClefMode.Alto -> "Middle C (C4) sits on center line 3 (F3 – G4)."
                                StaffClefMode.Tenor -> "Middle C (C4) sits on fourth line 4 (D3 – E4)."
                                StaffClefMode.GrandStaff -> "Pick Bass or Treble octave, then tap matching key."
                                StaffClefMode.Treble -> "Keys match Middle C (C4) up to Treble C5."
                            }
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = when (lastTapCorrect) {
                            true -> CadenceEmerald
                            false -> CadenceErrorVivid
                            null -> CadenceOnSurfaceVariant
                        },
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Restart",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = CadenceSecondary,
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .clickable {
                                haptics.keyTap()
                                sprintRunKey += 1
                            }
                            .padding(horizontal = 6.dp, vertical = 2.dp),
                    )
                }
            }
        }
    }
}

private fun generateSprintNotes(
    count: Int,
    clefMode: StaffClefMode = StaffClefMode.Treble,
): List<String> {
    val pool = StaffNoteCatalog.speedReaderPoolFor(clefMode)
    val result = mutableListOf<String>()
    var previous = ""
    repeat(count) {
        val candidates = pool.filter { it != previous }
        val picked = candidates[Random.nextInt(candidates.size)]
        result.add(picked)
        previous = picked
    }
    return result
}

private enum class RhythmRunPhase {
    Idle,
    CountIn,
    Demoing,
    Listening,
    Scored,
}

@Composable
private fun RhythmSightReadingSection(
    progress: UserProgress,
    metronomeBpm: Int,
    metronomeTimeSignature: MetronomeTimeSignature,
    metronomeSwingEnabled: Boolean = false,
    onToggleSwing: (Boolean) -> Unit = {},
    onBpmChange: (Int) -> Unit,
    onSelectMetronomeTimeSignature: (MetronomeTimeSignature) -> Unit,
    onPlayMetronomeTick: (MetronomeBeatAccent) -> Unit,
    onPlayRhythmTap: () -> Unit,
    onRecordRhythmDrillResult: (Int, Int, Boolean, Int, String?) -> Unit,
    onRecordRhythmWeakSpot: (String, String, Boolean) -> Unit = { _, _, _ -> },
    onPlayEarSequence: (List<List<Int>>, Int) -> Unit = { _, _ -> },
    onPlayExpressiveDemo: (List<ExpressiveNoteEvent>) -> Unit = {},
    onPlaySuccessChime: () -> Unit = {},
    onPlayErrorTone: () -> Unit = {},
    onRecordDrillXpBonus: (Int) -> Unit = {},
    initialRhythmStyle: RhythmPracticeStyle = RhythmPracticeStyle.SightReading,
    initialRhythmMeasures: Int = 1,
    initialRhythmScore: RhythmDrillScore? = null,
) {
    val haptics = rememberCadenceHaptics()
    var practiceStyle by remember(initialRhythmStyle) { mutableStateOf(initialRhythmStyle) }
    var showBeamingLab by remember { mutableStateOf(false) }
    var showMetricModLab by remember { mutableStateOf(false) }
    var showGrooveLab by remember { mutableStateOf(false) }
    var showHemiolaLab by remember { mutableStateOf(false) }
    var challengeMeasures by remember(initialRhythmMeasures) {
        mutableIntStateOf(initialRhythmMeasures.coerceIn(1, 2))
    }
    var localMeter by remember(metronomeTimeSignature) { mutableStateOf(metronomeTimeSignature) }
    var localBpm by remember(metronomeBpm) { mutableIntStateOf(metronomeBpm.coerceIn(50, 180)) }
    var localSwing by remember(metronomeSwingEnabled) { mutableStateOf(metronomeSwingEnabled) }

    val patternsForMeter = remember(localMeter, challengeMeasures) {
        RhythmDrillCatalog.patternsFor(localMeter, measureCount = challengeMeasures)
            .ifEmpty { RhythmDrillCatalog.patternsFor(localMeter, measureCount = 1) }
    }
    var selectedPatternId by remember(localMeter, challengeMeasures) {
        mutableStateOf(patternsForMeter.first().id)
    }
    val pattern = patternsForMeter.firstOrNull { it.id == selectedPatternId } ?: patternsForMeter.first()

    var phase by remember(initialRhythmScore) {
        mutableStateOf(if (initialRhythmScore != null) RhythmRunPhase.Scored else RhythmRunPhase.Idle)
    }
    var runTrigger by remember { mutableIntStateOf(0) }
    var isDemoRun by remember { mutableStateOf(false) }
    var countInBeat by remember { mutableIntStateOf(0) }
    var playheadBeat by remember { mutableStateOf<Float?>(null) }
    var liveTapFeedback by remember(initialRhythmScore, initialRhythmStyle) {
        mutableStateOf(
            initialRhythmScore?.let { s ->
                val comboNote = if (s.comboStreak >= 2) {
                    " • ${s.comboStreak}× Combo (${formatComboMultiplier(s.comboMultiplier)})!"
                } else {
                    ""
                }
                if (initialRhythmStyle == RhythmPracticeStyle.EarDictation) {
                    "Dictation revealed: ${s.accuracyPercent}% (+${s.xpEarned} XP)$comboNote"
                } else {
                    "Scored ${s.accuracyPercent}% (+${s.xpEarned} XP)$comboNote"
                }
            },
        )
    }
    var lastScore by remember(initialRhythmScore) { mutableStateOf(initialRhythmScore) }
    var activeComboStreak by remember(initialRhythmScore) { mutableIntStateOf(initialRhythmScore?.comboStreak ?: 0) }
    var measureStartElapsedMs by remember { mutableLongStateOf(0L) }
    val tapOffsetsMs = remember { mutableListOf<Long>() }

    fun resetActiveRun() {
        runTrigger = 0
        phase = RhythmRunPhase.Idle
        countInBeat = 0
        playheadBeat = null
        liveTapFeedback = null
        lastScore = null
        tapOffsetsMs.clear()
    }

    LaunchedEffect(runTrigger) {
        if (runTrigger <= 0) return@LaunchedEffect
        val activePattern = pattern
        val activeBpm = localBpm
        val activeStyle = practiceStyle
        val activeCombo = activeComboStreak
        val activeSwing = localSwing
        val demoMode = isDemoRun
        val beatMs = activePattern.meter.tickIntervalMs(activeBpm).toDouble()
        val beatsPerBar = activePattern.meter.beatsPerMeasure
        val totalMeasures = activePattern.measureCount.coerceAtLeast(1)
        val totalBarBeats = beatsPerBar * totalMeasures
        val phraseDurationMs = (totalBarBeats.toDouble() * beatMs).roundToLong()

        lastScore = null
        tapOffsetsMs.clear()
        playheadBeat = null
        liveTapFeedback = if (demoMode) "Listen to the count-in…" else "Get ready on beat 1…"

        val countInStartMs = SystemClock.elapsedRealtime()
        for (beatIdx in 0 until beatsPerBar) {
            if (!isActive) return@LaunchedEffect
            phase = RhythmRunPhase.CountIn
            countInBeat = beatIdx + 1
            onPlayMetronomeTick(activePattern.meter.accentForBeat(beatIdx))
            val nextBeatTargetMs = countInStartMs + ((beatIdx + 1) * beatMs).roundToLong()
            while (isActive && SystemClock.elapsedRealtime() < nextBeatTargetMs) {
                delay(16L)
            }
        }

        val expectedOffsets = RhythmScorer.expectedTapTimesMs(activePattern, activeBpm, swingEnabled = activeSwing)

        if (demoMode || activeStyle == RhythmPracticeStyle.EarDictation) {
            if (!isActive) return@LaunchedEffect
            val listenStartMs = SystemClock.elapsedRealtime()
            countInBeat = 0
            phase = RhythmRunPhase.Demoing
            liveTapFeedback = if (demoMode && activeStyle == RhythmPracticeStyle.EarDictation) {
                "Replaying hidden pattern…"
            } else if (activeStyle == RhythmPracticeStyle.EarDictation) {
                "Listen Carefully… tap-back begins on next beat 1!"
            } else {
                "Playing pattern demo…"
            }

            var nextListenBeat = 0
            var nextListenTap = 0
            while (isActive) {
                val elapsed = (SystemClock.elapsedRealtime() - listenStartMs).coerceAtLeast(0L)
                while (nextListenBeat < totalBarBeats && elapsed >= (nextListenBeat * beatMs).roundToLong()) {
                    onPlayMetronomeTick(activePattern.meter.accentForBeat(nextListenBeat))
                    nextListenBeat += 1
                }
                while (nextListenTap < expectedOffsets.size && elapsed >= expectedOffsets[nextListenTap]) {
                    onPlayRhythmTap()
                    nextListenTap += 1
                }
                playheadBeat = (elapsed.toDouble() / beatMs).toFloat().coerceAtMost(totalBarBeats.toFloat())
                if (elapsed >= phraseDurationMs) {
                    break
                }
                delay(16L)
            }

            if (demoMode) {
                if (!isActive) return@LaunchedEffect
                playheadBeat = null
                phase = RhythmRunPhase.Idle
                liveTapFeedback = if (activeStyle == RhythmPracticeStyle.EarDictation) {
                    "Pattern replayed — tap Start Dictation to perform!"
                } else {
                    "Demo complete — tap Start Drill to play!"
                }
                return@LaunchedEffect
            }
        }

        if (!isActive) return@LaunchedEffect
        val liveStartMs = SystemClock.elapsedRealtime()
        measureStartElapsedMs = liveStartMs
        countInBeat = 0
        phase = RhythmRunPhase.Listening
        liveTapFeedback = if (activeStyle == RhythmPracticeStyle.EarDictation) {
            "Your Turn — Tap It Back!"
        } else {
            "Tap the pad along with the notation!"
        }

        var nextBeatClick = 0
        val tailGraceMs = 140L

        while (isActive) {
            val elapsed = (SystemClock.elapsedRealtime() - liveStartMs).coerceAtLeast(0L)
            while (nextBeatClick < totalBarBeats && elapsed >= (nextBeatClick * beatMs).roundToLong()) {
                onPlayMetronomeTick(activePattern.meter.accentForBeat(nextBeatClick))
                nextBeatClick += 1
            }
            playheadBeat = (elapsed.toDouble() / beatMs).toFloat().coerceAtMost(totalBarBeats.toFloat())
            if (elapsed >= phraseDurationMs + tailGraceMs) {
                break
            }
            delay(16L)
        }

        if (!isActive) return@LaunchedEffect
        playheadBeat = null
        val result = RhythmScorer.evaluateDrill(
            pattern = activePattern,
            bpm = activeBpm,
            tapTimesMs = tapOffsetsMs.toList(),
            practiceStyle = activeStyle,
            currentComboStreak = activeCombo,
            swingEnabled = activeSwing,
        )
        lastScore = result
        activeComboStreak = result.comboStreak
        phase = RhythmRunPhase.Scored
        onRecordRhythmDrillResult(
            result.accuracyPercent,
            result.xpEarned,
            activeStyle == RhythmPracticeStyle.EarDictation,
            result.comboStreak,
            activePattern.id.takeIf { activePattern.measureCount > 1 },
        )
        onRecordRhythmWeakSpot(
            activePattern.meter.label,
            activePattern.meter.id,
            result.accuracyPercent >= 80,
        )
        val comboNote = if (result.comboStreak >= 2) {
            " • ${result.comboStreak}× Combo (${formatComboMultiplier(result.comboMultiplier)})!"
        } else {
            ""
        }
        liveTapFeedback = if (activeStyle == RhythmPracticeStyle.EarDictation) {
            "Dictation revealed: ${result.accuracyPercent}% (+${result.xpEarned} XP)$comboNote"
        } else {
            "Scored ${result.accuracyPercent}% (+${result.xpEarned} XP)$comboNote"
        }
    }

    val isRunning = phase == RhythmRunPhase.CountIn || phase == RhythmRunPhase.Listening || phase == RhythmRunPhase.Demoing
    val isEarDictation = practiceStyle == RhythmPracticeStyle.EarDictation
    val concealNotation = isEarDictation && phase != RhythmRunPhase.Scored
    val evaluationsByBeat = lastScore?.evaluations?.associate { it.targetBeatOffset to it.judgment } ?: emptyMap()
    val currentBarNumber = playheadBeat?.let { beat ->
        ((beat / localMeter.beatsPerMeasure.toFloat()).toInt() + 1).coerceIn(1, challengeMeasures)
    } ?: 1

    // Style & Beaming / Metric Modulation Lab Selector (2x2 clean layout)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(CadenceSurfaceRecessed)
            .border(1.dp, CadenceCardBorder, RoundedCornerShape(10.dp))
            .padding(3.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            RhythmPracticeStyle.entries.forEach { styleOption ->
                val selected = !showBeamingLab && !showMetricModLab && !showGrooveLab && !showHemiolaLab && practiceStyle == styleOption
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (selected) CadencePrimary.copy(alpha = 0.22f) else Color.Transparent)
                        .border(
                            1.dp,
                            if (selected) CadencePrimary.copy(alpha = 0.55f) else Color.Transparent,
                            RoundedCornerShape(8.dp),
                        )
                        .clickable {
                            haptics.keyTap()
                            resetActiveRun()
                            showBeamingLab = false
                            showMetricModLab = false
                            showGrooveLab = false
                            showHemiolaLab = false
                            practiceStyle = styleOption
                        }
                        .padding(vertical = 7.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = styleOption.label,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 11.sp,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        ),
                        color = if (selected) CadencePrimary else CadenceOnSurfaceVariant,
                        maxLines = 1,
                    )
                }
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(8.dp))
                    .background(if (showBeamingLab) CadenceSecondary.copy(alpha = 0.22f) else Color.Transparent)
                    .border(
                        1.dp,
                        if (showBeamingLab) CadenceSecondary.copy(alpha = 0.55f) else Color.Transparent,
                        RoundedCornerShape(8.dp),
                    )
                    .clickable {
                        haptics.keyTap()
                        resetActiveRun()
                        showMetricModLab = false
                        showGrooveLab = false
                        showHemiolaLab = false
                        showBeamingLab = true
                    }
                    .padding(vertical = 7.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "Meter & Beaming",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 11.sp,
                        fontWeight = if (showBeamingLab) FontWeight.Bold else FontWeight.Medium,
                    ),
                    color = if (showBeamingLab) CadenceSecondary else CadenceOnSurfaceVariant,
                    maxLines = 1,
                )
            }
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(8.dp))
                    .background(if (showMetricModLab) CadenceAmberGold.copy(alpha = 0.22f) else Color.Transparent)
                    .border(
                        1.dp,
                        if (showMetricModLab) CadenceAmberGold.copy(alpha = 0.55f) else Color.Transparent,
                        RoundedCornerShape(8.dp),
                    )
                    .clickable {
                        haptics.keyTap()
                        resetActiveRun()
                        showBeamingLab = false
                        showGrooveLab = false
                        showHemiolaLab = false
                        showMetricModLab = true
                    }
                    .padding(vertical = 7.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "Metric Mod",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 11.sp,
                        fontWeight = if (showMetricModLab) FontWeight.Bold else FontWeight.Medium,
                    ),
                    color = if (showMetricModLab) CadenceAmberGold else CadenceOnSurfaceVariant,
                    maxLines = 1,
                )
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(8.dp))
                    .background(if (showGrooveLab) CadenceEmerald.copy(alpha = 0.22f) else Color.Transparent)
                    .border(
                        1.dp,
                        if (showGrooveLab) CadenceEmerald.copy(alpha = 0.55f) else Color.Transparent,
                        RoundedCornerShape(8.dp),
                    )
                    .clickable {
                        haptics.keyTap()
                        resetActiveRun()
                        showBeamingLab = false
                        showMetricModLab = false
                        showHemiolaLab = false
                        showGrooveLab = true
                    }
                    .padding(vertical = 7.dp, horizontal = 4.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "Groove Lab (7/8, 9/8 & Clave)",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 10.5.sp,
                        fontWeight = if (showGrooveLab) FontWeight.Bold else FontWeight.Medium,
                    ),
                    color = if (showGrooveLab) CadenceEmerald else CadenceOnSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(8.dp))
                    .background(if (showHemiolaLab) CadencePrimary.copy(alpha = 0.22f) else Color.Transparent)
                    .border(
                        1.dp,
                        if (showHemiolaLab) CadencePrimary.copy(alpha = 0.55f) else Color.Transparent,
                        RoundedCornerShape(8.dp),
                    )
                    .clickable {
                        haptics.keyTap()
                        resetActiveRun()
                        showBeamingLab = false
                        showMetricModLab = false
                        showGrooveLab = false
                        showHemiolaLab = true
                    }
                    .padding(vertical = 7.dp, horizontal = 4.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "Hemiola & Cross-Accent",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 10.5.sp,
                        fontWeight = if (showHemiolaLab) FontWeight.Bold else FontWeight.Medium,
                    ),
                    color = if (showHemiolaLab) CadencePrimary else CadenceOnSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }

    if (showBeamingLab) {
        Spacer(modifier = Modifier.height(10.dp))
        MasterSearchAnchor("lesson:MeterBeamingSection") {
        MeterBeamingSection(
            onPlayPulseSequence = onPlayEarSequence,
            onPlayExpressiveDemo = onPlayExpressiveDemo,
            onPlaySuccessChime = onPlaySuccessChime,
            onPlayErrorTone = onPlayErrorTone,
            onRecordXpBonus = onRecordDrillXpBonus,
        )
        }
        return
    }

    if (showMetricModLab) {
        Spacer(modifier = Modifier.height(10.dp))
        MasterSearchAnchor("lesson:MetricModulationSection") {
        MetricModulationSection(
            onPlayExpressiveDemo = onPlayExpressiveDemo,
            onPlaySuccessChime = onPlaySuccessChime,
            onPlayErrorTone = onPlayErrorTone,
            onRecordXpBonus = onRecordDrillXpBonus,
        )
        }
        return
    }

    if (showGrooveLab) {
        Spacer(modifier = Modifier.height(10.dp))
        MasterSearchAnchor("lesson:AsymmetricGrooveSection") {
        AsymmetricGrooveSection(
            onPlayExpressiveDemo = onPlayExpressiveDemo,
            onPlaySuccessChime = onPlaySuccessChime,
            onPlayErrorTone = onPlayErrorTone,
            onRecordXpBonus = onRecordDrillXpBonus,
        )
        }
        return
    }

    if (showHemiolaLab) {
        Spacer(modifier = Modifier.height(10.dp))
        MasterSearchAnchor("lesson:HemiolaSyncopationSection") {
        HemiolaSyncopationSection(
            onPlayExpressiveDemo = onPlayExpressiveDemo,
            onPlaySuccessChime = onPlaySuccessChime,
            onPlayErrorTone = onPlayErrorTone,
            onRecordXpBonus = onRecordDrillXpBonus,
        )
        }
        return
    }

    Spacer(modifier = Modifier.height(10.dp))

    // 1. Header & Meter / BPM Controls Card
    CadenceCard(borderColor = CadenceSecondary.copy(alpha = 0.35f)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = if (isEarDictation) "RHYTHM EAR DICTATION" else "RHYTHM SIGHT-READING",
                style = MaterialTheme.typography.labelSmall.copy(
                    color = CadenceSecondary,
                    letterSpacing = 0.8.sp,
                    fontWeight = FontWeight.Bold,
                ),
            )
            CadenceTagChip(
                text = if (isEarDictation) {
                    if (progress.bestDictationAccuracy > 0) "Best: ${progress.bestDictationAccuracy}%" else "+10 Ear Bonus"
                } else {
                    if (progress.bestRhythmAccuracy > 0) "Best: ${progress.bestRhythmAccuracy}%" else "Tap Drill"
                },
                accent = CadencePrimary,
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = if (concealNotation) "Mystery ${localMeter.label} Rhythm" else pattern.title,
            style = MaterialTheme.typography.headlineMedium,
            color = CadenceOnSurface,
        )
        Text(
            text = if (concealNotation) {
                val barText = if (challengeMeasures > 1) "$challengeMeasures bars" else "1 bar"
                "Listen to $barText, then tap it back in groove before reveal"
            } else {
                pattern.subtitle
            },
            style = MaterialTheme.typography.bodySmall,
            color = CadenceOnSurfaceVariant,
        )

        Spacer(modifier = Modifier.height(2.dp))

        // Phrase Length Toggle (1 Bar | 2-Bar Challenge)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(CadenceSurfaceRecessed)
                .border(1.dp, CadenceCardBorder, RoundedCornerShape(10.dp))
                .padding(3.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            listOf(1 to "1 Bar", 2 to "2-Bar Challenge").forEach { (bars, label) ->
                val selected = challengeMeasures == bars
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (selected) CadenceSecondary.copy(alpha = 0.22f) else Color.Transparent)
                        .border(
                            1.dp,
                            if (selected) CadenceSecondary.copy(alpha = 0.55f) else Color.Transparent,
                            RoundedCornerShape(8.dp),
                        )
                        .clickable {
                            haptics.keyTap()
                            resetActiveRun()
                            if (bars == 2 && RhythmDrillCatalog.patternsFor(localMeter, 2).isEmpty()) {
                                localMeter = MetronomeTimeSignature.FourFour
                                onSelectMetronomeTimeSignature(MetronomeTimeSignature.FourFour)
                            }
                            challengeMeasures = bars
                        }
                        .padding(vertical = 7.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        ),
                        color = if (selected) CadenceSecondary else CadenceOnSurfaceVariant,
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Feel Toggle (Straight | Swing 2:1)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(CadenceSurfaceRecessed)
                .border(1.dp, CadenceCardBorder, RoundedCornerShape(10.dp))
                .padding(3.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            RhythmFeel.entries.forEach { feelOption ->
                val isSwingOpt = feelOption == RhythmFeel.Swing
                val selected = localSwing == isSwingOpt
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (selected) CadenceAmberGold.copy(alpha = 0.2f) else Color.Transparent)
                        .border(
                            1.dp,
                            if (selected) CadenceAmberGold.copy(alpha = 0.55f) else Color.Transparent,
                            RoundedCornerShape(8.dp),
                        )
                        .clickable {
                            haptics.keyTap()
                            resetActiveRun()
                            localSwing = isSwingOpt
                            onToggleSwing(isSwingOpt)
                        }
                        .padding(vertical = 6.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = feelOption.label,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        ),
                        color = if (selected) CadenceAmberGold else CadenceOnSurfaceVariant,
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Time signature selector + BPM stepper synced with ToolsScreen metronome
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            MetronomeTimeSignature.entries.chunked(4).forEach { meterRow ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    meterRow.forEach { meter ->
                        val selected = meter == localMeter
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(9.dp))
                                .background(
                                    if (selected) CadenceSecondary.copy(alpha = 0.18f) else CadenceSurfaceFloating,
                                )
                                .border(
                                    1.dp,
                                    if (selected) CadenceSecondary.copy(alpha = 0.6f) else CadenceCardBorder,
                                    RoundedCornerShape(9.dp),
                                )
                                .clickable {
                                    haptics.keyTap()
                                    resetActiveRun()
                                    localMeter = meter
                                    if (challengeMeasures > 1 && RhythmDrillCatalog.patternsFor(meter, 2).isEmpty()) {
                                        challengeMeasures = 1
                                    }
                                    onSelectMetronomeTimeSignature(meter)
                                }
                                .padding(vertical = 7.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = meter.label,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                ),
                                color = if (selected) CadenceSecondary else CadenceOnSurfaceVariant,
                                maxLines = 1,
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(11.dp))
                .background(CadenceSurfaceRecessed)
                .border(1.dp, CadenceCardBorder, RoundedCornerShape(11.dp))
                .padding(horizontal = 10.dp, vertical = 7.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = localMeter.groupingLabel,
                style = MaterialTheme.typography.labelSmall,
                color = CadenceOnSurfaceVariant,
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                RhythmBpmPill("-5") {
                    haptics.keyTap()
                    val nextBpm = (localBpm - 5).coerceIn(50, 180)
                    localBpm = nextBpm
                    onBpmChange(nextBpm)
                }
                Text(
                    text = "$localBpm BPM",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = CadenceSecondary,
                )
                RhythmBpmPill("+5") {
                    haptics.keyTap()
                    val nextBpm = (localBpm + 5).coerceIn(50, 180)
                    localBpm = nextBpm
                    onBpmChange(nextBpm)
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Live Combo Streak Strip
        val activeMultiplier = RhythmScorer.comboMultiplierFor(activeComboStreak)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(
                    if (activeComboStreak >= 2) CadenceEmerald.copy(alpha = 0.14f) else CadenceSurfaceRecessed,
                )
                .border(
                    1.dp,
                    if (activeComboStreak >= 2) CadenceEmerald.copy(alpha = 0.45f) else CadenceCardBorder,
                    RoundedCornerShape(10.dp),
                )
                .padding(horizontal = 10.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = when {
                    activeComboStreak >= 2 -> "Combo Streak: ${activeComboStreak}× (${formatComboMultiplier(activeMultiplier)} XP)"
                    activeComboStreak == 1 -> "Combo Streak: 1× (1 more 80%+ for 1.25×)"
                    else -> "Combo Streak: Ready (80%+ builds XP)"
                },
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = if (activeComboStreak >= 2) CadenceEmerald else CadenceOnSurfaceVariant,
            )
            Text(
                text = if (progress.bestRhythmCombo > 0) "Best: ${progress.bestRhythmCombo}×" else "Max 2.0×",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                color = CadenceSecondary,
            )
        }

        if (isEarDictation) {
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(9.dp))
                        .background(CadencePrimary.copy(alpha = 0.16f))
                        .border(1.dp, CadencePrimary.copy(alpha = 0.45f), RoundedCornerShape(9.dp))
                        .clickable {
                            haptics.keyTap()
                            val nextPattern = RhythmDrillCatalog.nextPattern(
                                localMeter,
                                pattern.id,
                                measureCount = challengeMeasures,
                            )
                            resetActiveRun()
                            selectedPatternId = nextPattern.id
                        }
                        .padding(horizontal = 12.dp, vertical = 7.dp),
                ) {
                    Text(
                        text = "New Mystery Pattern",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = CadencePrimary,
                    )
                }
                CadenceTagChip(
                    text = pattern.difficultyTag,
                    accent = CadenceSecondary,
                )
            }
        } else if (patternsForMeter.size > 1) {
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                patternsForMeter.forEach { item ->
                    val isSelected = item.id == pattern.id
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(9.dp))
                            .background(
                                if (isSelected) CadencePrimary.copy(alpha = 0.2f) else CadenceSurfaceFloating,
                            )
                            .border(
                                1.dp,
                                if (isSelected) CadencePrimary else CadenceCardBorder,
                                RoundedCornerShape(9.dp),
                            )
                            .clickable {
                                haptics.keyTap()
                                resetActiveRun()
                                selectedPatternId = item.id
                            }
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                    ) {
                        Text(
                            text = item.title,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            ),
                            color = if (isSelected) CadencePrimary else CadenceOnSurfaceVariant,
                        )
                    }
                }
            }
        }
    }

    // 2. Vector Rhythm Staff Card + Count-in / Demo / Start Controls
    CadenceCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = when (phase) {
                    RhythmRunPhase.Idle -> when {
                        isEarDictation -> "Hidden Rhythm Dictation"
                        challengeMeasures > 1 -> "2-Bar Sight-Reading"
                        else -> "1-Bar Sight-Reading"
                    }
                    RhythmRunPhase.CountIn -> "Count-In: Beat $countInBeat of ${localMeter.beatsPerMeasure}"
                    RhythmRunPhase.Demoing -> if (challengeMeasures > 1) {
                        val actionLabel = if (isEarDictation) "Listen" else "Demo"
                        "$actionLabel • Bar $currentBarNumber of $challengeMeasures"
                    } else if (isEarDictation) {
                        "Listen Carefully…"
                    } else {
                        "Listening Demo…"
                    }
                    RhythmRunPhase.Listening -> if (challengeMeasures > 1) {
                        val tapLabel = if (isEarDictation) "Tap Back" else "Tap Now"
                        "$tapLabel • Bar $currentBarNumber of $challengeMeasures"
                    } else if (isEarDictation) {
                        "Your Turn — Tap It Back!"
                    } else {
                        "Tap Now!"
                    }
                    RhythmRunPhase.Scored -> when {
                        isEarDictation -> "Revealed & Scored"
                        challengeMeasures > 1 -> "2-Bar Phrase Complete"
                        else -> "Measure Complete"
                    }
                },
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = when (phase) {
                    RhythmRunPhase.Listening -> CadenceEmerald
                    RhythmRunPhase.CountIn -> CadenceAmberGold
                    RhythmRunPhase.Scored -> CadenceSecondary
                    else -> CadenceOnSurface
                },
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            Spacer(modifier = Modifier.width(8.dp))
            CadenceTagChip(
                text = pattern.difficultyTag,
                accent = CadencePrimary,
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        RhythmNotationCanvas(
            pattern = pattern,
            playheadBeat = playheadBeat,
            evaluationsByBeat = evaluationsByBeat,
            concealNotation = concealNotation,
        )

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            OutlinedButton(
                onClick = {
                    haptics.keyTap()
                    if (isRunning) {
                        runTrigger = 0
                        phase = RhythmRunPhase.Idle
                        countInBeat = 0
                        playheadBeat = null
                    } else {
                        isDemoRun = true
                        runTrigger += 1
                    }
                },
                shape = RoundedCornerShape(12.dp),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (isEarDictation) "Hear Again" else "Demo",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                )
            }

            Button(
                onClick = {
                    haptics.keyTap()
                    if (isRunning) {
                        runTrigger = 0
                        phase = RhythmRunPhase.Idle
                        countInBeat = 0
                        playheadBeat = null
                        liveTapFeedback = "Drill stopped."
                    } else {
                        isDemoRun = false
                        runTrigger += 1
                    }
                },
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isRunning) CadenceAmberGold else CadencePrimary,
                    contentColor = CadenceOnPrimary,
                ),
            ) {
                Icon(
                    imageVector = if (isRunning) Icons.Filled.Stop else Icons.Filled.PlayArrow,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = when {
                        isRunning && isEarDictation -> "Stop Dictation"
                        isRunning -> "Stop Drill"
                        phase == RhythmRunPhase.Scored && isEarDictation -> "Retry Dictation"
                        phase == RhythmRunPhase.Scored -> "Retry Drill"
                        isEarDictation -> "Start Dictation"
                        else -> "Start Drill"
                    },
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                )
            }
        }
    }

    // 3. Large Responsive Tap Pad
    val padHighlightColor = when (phase) {
        RhythmRunPhase.Listening -> CadenceEmerald
        RhythmRunPhase.CountIn -> CadenceAmberGold
        else -> CadencePrimary
    }
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(114.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(
                Brush.linearGradient(
                    listOf(
                        padHighlightColor.copy(alpha = if (phase == RhythmRunPhase.Listening) 0.28f else 0.16f),
                        CadenceSurfaceFloating,
                    ),
                ),
            )
            .border(
                width = if (phase == RhythmRunPhase.Listening) 2.dp else 1.dp,
                color = padHighlightColor.copy(alpha = if (phase == RhythmRunPhase.Listening) 0.85f else 0.4f),
                shape = RoundedCornerShape(18.dp),
            )
            .semantics { contentDescription = "Tap rhythm pad" }
            .clickable {
                haptics.keyTap()
                onPlayRhythmTap()
                when (phase) {
                    RhythmRunPhase.Listening -> {
                        val tapMs = (SystemClock.elapsedRealtime() - measureStartElapsedMs).coerceAtLeast(0L)
                        tapOffsetsMs.add(tapMs)
                        val expected = RhythmScorer.expectedTapTimesMs(pattern, localBpm)
                        val nearestDelta = expected.minByOrNull { abs(it - tapMs) }?.let { tapMs - it } ?: 0L
                        liveTapFeedback = when {
                            abs(nearestDelta) <= 85L -> "Tap ${tapOffsetsMs.size}: Locked in! (${nearestDelta}ms)"
                            nearestDelta < 0L -> "Tap ${tapOffsetsMs.size}: Slightly early (${nearestDelta}ms)"
                            else -> "Tap ${tapOffsetsMs.size}: Slightly late (+${nearestDelta}ms)"
                        }
                    }
                    RhythmRunPhase.CountIn -> {
                        liveTapFeedback = "Wait for beat 1 after count-in $countInBeat…"
                    }
                    else -> {
                        liveTapFeedback = "Warm-up tap! Hit Start Drill when ready."
                    }
                }
            }
            .padding(horizontal = 16.dp),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(
                    imageVector = Icons.Outlined.TouchApp,
                    contentDescription = null,
                    tint = padHighlightColor,
                    modifier = Modifier.size(22.dp),
                )
                Text(
                    text = if (phase == RhythmRunPhase.CountIn) "COUNT-IN: $countInBeat" else "TAP RHYTHM",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 1.sp,
                    ),
                    color = CadenceOnSurface,
                )
            }
            Text(
                text = liveTapFeedback ?: "Tap here on every note; hold silent across rests",
                style = MaterialTheme.typography.bodySmall,
                color = if (phase == RhythmRunPhase.Listening) CadenceEmerald else CadenceOnSurfaceVariant,
                textAlign = TextAlign.Center,
            )
        }
    }

    // 4. Score Breakdown Card
    val score = lastScore
    if (score != null && phase == RhythmRunPhase.Scored) {
        CadenceCard(borderColor = CadenceEmerald.copy(alpha = 0.45f)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Rhythm Accuracy: ${score.accuracyPercent}%",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = if (score.accuracyPercent >= 80) CadenceEmerald else CadenceAmberGold,
                )
                CadenceTagChip(text = "+${score.xpEarned} XP", accent = CadenceEmerald)
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Perfect: ${score.perfectCount}  •  Good: ${score.goodCount}  •  Missed: ${score.missCount}  •  Avg ±${score.averageErrorMs}ms",
                style = MaterialTheme.typography.bodySmall,
                color = CadenceOnSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                CadenceTagChip(
                    text = if (score.comboStreak > 0) {
                        "Combo ${score.comboStreak}× • ${formatComboMultiplier(score.comboMultiplier)} XP"
                    } else {
                        "80%+ Starts Combo"
                    },
                    accent = if (score.comboStreak >= 2) CadenceEmerald else CadenceSecondary,
                )
                if (pattern.measureCount > 1 && score.accuracyPercent >= 60) {
                    CadenceTagChip(
                        text = "+5 XP 2-Bar Bonus",
                        accent = CadencePrimary,
                    )
                }
            }
            if (score.extraTaps > 0) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "${score.extraTaps} extra tap(s) outside note beats",
                    style = MaterialTheme.typography.labelSmall,
                    color = CadenceAmberGold,
                )
            }
            if (patternsForMeter.size > 1) {
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedButton(
                    onClick = {
                        haptics.keyTap()
                        val idx = patternsForMeter.indexOfFirst { it.id == pattern.id }
                        val nextPattern = patternsForMeter[(idx + 1) % patternsForMeter.size]
                        resetActiveRun()
                        selectedPatternId = nextPattern.id
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                ) {
                    Text(
                        text = if (isEarDictation) {
                            "Next Mystery ${localMeter.label} Pattern →"
                        } else {
                            "Next ${localMeter.label} Pattern →"
                        },
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    )
                }
            }
        }
    }

    Spacer(modifier = Modifier.height(10.dp))
    MasterSearchAnchor("lesson:TakadimiKodalyGhostCard") {
    TakadimiKodalyGhostCard(
        onPlayEarSequence = onPlayEarSequence,
    )
    }
    Spacer(modifier = Modifier.height(10.dp))
    MasterSearchAnchor("lesson:BluetoothLatencyWizardCard") {
    BluetoothLatencyWizardCard(
        onPlayEarSequence = onPlayEarSequence,
    )
    }
    Spacer(modifier = Modifier.height(10.dp))
    MasterSearchAnchor("lesson:TactileMetronomeHapticsCard") {
    TactileMetronomeHapticsCard()
    }
    Spacer(modifier = Modifier.height(10.dp))
    MasterSearchAnchor("lesson:WakeSafeDroneSessionCard") {
    WakeSafeDroneSessionCard()
    }
    Spacer(modifier = Modifier.height(10.dp))
    MasterSearchAnchor("lesson:OnsetNoiseGuardCard") {
    OnsetNoiseGuardCard(
        onPlayEarSequence = onPlayEarSequence,
    )
    }
    Spacer(modifier = Modifier.height(10.dp))
    MasterSearchAnchor("lesson:FastMixerLowLatencyCard") {
    FastMixerLowLatencyCard()
    }
    Spacer(modifier = Modifier.height(10.dp))
    MasterSearchAnchor("lesson:CreatorCueSheetLufsCard") {
    CreatorCueSheetLufsCard(
        onPlayEarSequence = onPlayEarSequence,
    )
    }
    Spacer(modifier = Modifier.height(10.dp))
    MasterSearchAnchor("lesson:ProceduralSafeBackingStemCard") {
    ProceduralSafeBackingStemCard(
        onPlayEarSequence = onPlayEarSequence,
    )
    }
    Spacer(modifier = Modifier.height(10.dp))
    MasterSearchAnchor("lesson:YouTubeWebVttKidsCaptionCard") {
    YouTubeWebVttKidsCaptionCard(
        onPlayEarSequence = onPlayEarSequence,
    )
    }
    Spacer(modifier = Modifier.height(10.dp))
    MasterSearchAnchor("lesson:LivingRoomTvFamilyQuizCard") {
    LivingRoomTvFamilyQuizCard(
        onPlayEarSequence = onPlayEarSequence,
    )
    }
    Spacer(modifier = Modifier.height(10.dp))
    MasterSearchAnchor("lesson:YouTubeShortsSafeZoneStaveCard") {
    YouTubeShortsSafeZoneStaveCard(
        onPlayEarSequence = onPlayEarSequence,
    )
    }
    Spacer(modifier = Modifier.height(10.dp))
    MasterSearchAnchor("lesson:DalcrozeMovementPostureCard") {
    DalcrozeMovementPostureCard(
        onPlayEarSequence = onPlayEarSequence,
    )
    }
    Spacer(modifier = Modifier.height(10.dp))
    MasterSearchAnchor("lesson:YouTubeStudioDubDuckCard") {
    YouTubeStudioDubDuckCard(
        onPlayEarSequence = onPlayEarSequence,
    )
    }
    Spacer(modifier = Modifier.height(10.dp))
    MasterSearchAnchor("lesson:ClassroomSabineReverbPlannerCard") {
    ClassroomSabineReverbPlannerCard(
        onPlayEarSequence = onPlayEarSequence,
    )
    }
    Spacer(modifier = Modifier.height(10.dp))
    MasterSearchAnchor("lesson:LyricIpaDictionCoachCard") {
    LyricIpaDictionCoachCard(
        onPlayEarSequence = onPlayEarSequence,
    )
    }
    Spacer(modifier = Modifier.height(10.dp))
    MasterSearchAnchor("lesson:FlashSafeBeatCueCaptionCard") {
    FlashSafeBeatCueCaptionCard(
        onPlayEarSequence = onPlayEarSequence,
    )
    }
    Spacer(modifier = Modifier.height(10.dp))
    MasterSearchAnchor("lesson:ChoralePhraseBreathingCard") {
    ChoralePhraseBreathingCard(
        onPlayPhrase = onPlayEarSequence,
    )
    }
    Spacer(modifier = Modifier.height(10.dp))
    MasterSearchAnchor("lesson:AudioDescriptionScriptCard") {
    AudioDescriptionScriptCard()
    }
    Spacer(modifier = Modifier.height(10.dp))
    MasterSearchAnchor("lesson:BaroqueOrnamentRealizerCard") {
    BaroqueOrnamentRealizerCard(
        onPlayOrnament = onPlayEarSequence,
    )
    }
    Spacer(modifier = Modifier.height(10.dp))
    MasterSearchAnchor("lesson:SubtitleReadingSpeedGuardCard") {
    SubtitleReadingSpeedGuardCard()
    }
    Spacer(modifier = Modifier.height(10.dp))
    MasterSearchAnchor("lesson:MetricModulationConverterCard") {
    MetricModulationConverterCard(
        onPlayPulse = onPlayEarSequence,
    )
    }
    Spacer(modifier = Modifier.height(10.dp))
    MasterSearchAnchor("lesson:LoudnessTruePeakGuardCard") {
    LoudnessTruePeakGuardCard()
    }
    Spacer(modifier = Modifier.height(10.dp))
    MasterSearchAnchor("lesson:CompoundMeterGroupingCard") {
    CompoundMeterGroupingCard(
        onPlayMeter = onPlayEarSequence,
    )
    }
    Spacer(modifier = Modifier.height(10.dp))
    MasterSearchAnchor("lesson:EndScreenSafeZoneGuardCard") {
    EndScreenSafeZoneGuardCard()
    }
    Spacer(modifier = Modifier.height(10.dp))
    MasterSearchAnchor("lesson:SyncopationSubdivisionCard") {
    SyncopationSubdivisionCard(
        onPlayPattern = onPlayEarSequence,
    )
    }
    Spacer(modifier = Modifier.height(10.dp))
    MasterSearchAnchor("lesson:DescriptionChapterHygieneCard") {
    DescriptionChapterHygieneCard()
    }
    Spacer(modifier = Modifier.height(10.dp))
    MasterSearchAnchor("lesson:HemiolaCrossRhythmCard") {
    HemiolaCrossRhythmCard(
        onPlayPattern = onPlayEarSequence,
    )
    }
    Spacer(modifier = Modifier.height(10.dp))
    MasterSearchAnchor("lesson:CaptionContrastMarginCard") {
    CaptionContrastMarginCard()
    }
    Spacer(modifier = Modifier.height(10.dp))
    MasterSearchAnchor("lesson:DottedRhythmSubdivisionCard") {
    DottedRhythmSubdivisionCard(
        onPlayPattern = onPlayEarSequence,
    )
    }
    Spacer(modifier = Modifier.height(10.dp))
    MasterSearchAnchor("lesson:TitleLanguageHygieneCard") {
    TitleLanguageHygieneCard()
    }
    Spacer(modifier = Modifier.height(10.dp))
    MasterSearchAnchor("lesson:TupletRatioTrainerCard") {
    TupletRatioTrainerCard(
        onPlayPattern = onPlayEarSequence,
    )
    }
    Spacer(modifier = Modifier.height(10.dp))
    MasterSearchAnchor("lesson:ThumbnailContrastCoverageCard") {
    ThumbnailContrastCoverageCard()
    }
    Spacer(modifier = Modifier.height(10.dp))
    MasterSearchAnchor("lesson:AnacrusisPickupTrainerCard") {
    AnacrusisPickupTrainerCard(
        onPlayPattern = onPlayEarSequence,
    )
    }
    Spacer(modifier = Modifier.height(10.dp))
    MasterSearchAnchor("lesson:PlaylistSequenceHygieneCard") {
    PlaylistSequenceHygieneCard()
    }
    Spacer(modifier = Modifier.height(10.dp))
    MasterSearchAnchor("lesson:AsymmetricMeterGroupingCard") {
    AsymmetricMeterGroupingCard(
        onPlayPattern = onPlayEarSequence,
    )
    }
    Spacer(modifier = Modifier.height(10.dp))
    MasterSearchAnchor("lesson:AudioMasterSpecPrecheckCard") {
    AudioMasterSpecPrecheckCard()
    }
    Spacer(modifier = Modifier.height(10.dp))
    MasterSearchAnchor("lesson:BackbeatSubdivisionCard") {
    BackbeatSubdivisionCard(
        onPlayPattern = onPlayEarSequence,
    )
    }
    Spacer(modifier = Modifier.height(10.dp))
    MasterSearchAnchor("lesson:VideoMasterSpecPrecheckCard") {
    VideoMasterSpecPrecheckCard()
    }
    Spacer(modifier = Modifier.height(10.dp))
    MasterSearchAnchor("lesson:SwingRatioShuffleCard") {
    SwingRatioShuffleCard(
        onPlayPattern = onPlayEarSequence,
    )
    }
    Spacer(modifier = Modifier.height(10.dp))
    MasterSearchAnchor("lesson:AudioMonoCompatPrecheckCard") {
    AudioMonoCompatPrecheckCard()
    }
    Spacer(modifier = Modifier.height(10.dp))
    MasterSearchAnchor("lesson:PolyrhythmGridTrainerCard") {
    PolyrhythmGridTrainerCard(
        onPlayPattern = onPlayEarSequence,
    )
    }
    Spacer(modifier = Modifier.height(10.dp))
    MasterSearchAnchor("lesson:EndCardFadePrecheckCard") {
    EndCardFadePrecheckCard()
    }
    Spacer(modifier = Modifier.height(10.dp))
    MasterSearchAnchor("lesson:CrossAccentMeterShiftCard") {
    CrossAccentMeterShiftCard(
        onPlayPattern = onPlayEarSequence,
    )
    }
    Spacer(modifier = Modifier.height(10.dp))
    MasterSearchAnchor("lesson:NoiseFloorTrimPrecheckCard") {
    NoiseFloorTrimPrecheckCard()
    }
    Spacer(modifier = Modifier.height(10.dp))
    MasterSearchAnchor("lesson:DottedQuarterPulseCard") {
    DottedQuarterPulseCard(
        onPlayPattern = onPlayEarSequence,
    )
    }
    Spacer(modifier = Modifier.height(10.dp))
    MasterSearchAnchor("lesson:AudioDcOffsetPrecheckCard") {
    AudioDcOffsetPrecheckCard()
    }
    Spacer(modifier = Modifier.height(10.dp))
    MasterSearchAnchor("lesson:CutTimePulseCard") {
    CutTimePulseCard(
        onPlayPattern = onPlayEarSequence,
    )
    }
    Spacer(modifier = Modifier.height(10.dp))
    MasterSearchAnchor("lesson:LoudnessRangePrecheckCard") {
    LoudnessRangePrecheckCard()
    }
    Spacer(modifier = Modifier.height(10.dp))
    MasterSearchAnchor("lesson:TripletFeelCard") {
    TripletFeelCard(
        onPlayPattern = onPlayEarSequence,
    )
    }
    Spacer(modifier = Modifier.height(10.dp))
    MasterSearchAnchor("lesson:DialogLufsGuardCard") {
    DialogLufsGuardCard()
    }
    Spacer(modifier = Modifier.height(10.dp))
    MasterSearchAnchor("lesson:OffbeatGrooveCard") {
    OffbeatGrooveCard(
        onPlayPattern = onPlayEarSequence,
    )
    }
    Spacer(modifier = Modifier.height(10.dp))
    MasterSearchAnchor("lesson:IntroOutroGuardCard") {
    IntroOutroGuardCard()
    }
    Spacer(modifier = Modifier.height(10.dp))
    MasterSearchAnchor("lesson:DottedEighthLabCard") {
    DottedEighthLabCard(
        onPlayPattern = onPlayEarSequence,
    )
    }
    Spacer(modifier = Modifier.height(10.dp))
    MasterSearchAnchor("lesson:HeadroomClipGuardCard") {
    HeadroomClipGuardCard()
    }
    Spacer(modifier = Modifier.height(10.dp))
    MasterSearchAnchor("lesson:DoubleDotLabCard") {
    DoubleDotLabCard(
        onPlayPattern = onPlayEarSequence,
    )
    }
    Spacer(modifier = Modifier.height(10.dp))
    MasterSearchAnchor("lesson:SampleRateGuardCard") {
    SampleRateGuardCard()
    }
    Spacer(modifier = Modifier.height(10.dp))
    MasterSearchAnchor("lesson:IrrationalTupletCard") {
    IrrationalTupletCard(
        onPlayPattern = onPlayEarSequence,
    )
    }
    Spacer(modifier = Modifier.height(10.dp))
    MasterSearchAnchor("lesson:StereoBalanceGuardCard") {
    StereoBalanceGuardCard()
    }
    Spacer(modifier = Modifier.height(10.dp))
    MasterSearchAnchor("lesson:CrossRhythmCalcCard") {
    CrossRhythmCalcCard(
        onPlayPattern = onPlayEarSequence,
    )
    }
    Spacer(modifier = Modifier.height(10.dp))
    MasterSearchAnchor("lesson:CrestCeilingGuardCard") {
    CrestCeilingGuardCard()
    }
    Spacer(modifier = Modifier.height(10.dp))
    MasterSearchAnchor("lesson:MetricGridCard") {
    MetricGridCard(
        onPlayPattern = onPlayEarSequence,
    )
    }
    Spacer(modifier = Modifier.height(10.dp))
    MasterSearchAnchor("lesson:SibilanceGuardCard") {
    SibilanceGuardCard()
    }
    Spacer(modifier = Modifier.height(10.dp))
    MasterSearchAnchor("lesson:CompoundDotCard") {
    CompoundDotCard(
        onPlayPattern = onPlayEarSequence,
    )
    }
    Spacer(modifier = Modifier.height(10.dp))
    MasterSearchAnchor("lesson:LowCutRumbleGuardCard") {
    LowCutRumbleGuardCard()
    }
    Spacer(modifier = Modifier.height(10.dp))
    MasterSearchAnchor("lesson:AllaBrevePulseCard") {
    AllaBrevePulseCard(
        onPlayPattern = onPlayEarSequence,
    )
    }
    Spacer(modifier = Modifier.height(10.dp))
    MasterSearchAnchor("lesson:PlosivePopGuardCard") {
    PlosivePopGuardCard()
    }
    Spacer(modifier = Modifier.height(10.dp))
    MasterSearchAnchor("lesson:OddSubdivPulseCard") {
    OddSubdivPulseCard(
        onPlayPattern = onPlayEarSequence,
    )
    }
    Spacer(modifier = Modifier.height(10.dp))
    MasterSearchAnchor("lesson:RoomReverbGuardCard") {
    RoomReverbGuardCard()
    }
    Spacer(modifier = Modifier.height(10.dp))
    MasterSearchAnchor("lesson:AdditiveMeterCard") {
    AdditiveMeterCard(
        onPlayPattern = onPlayEarSequence,
    )
    }
    Spacer(modifier = Modifier.height(10.dp))
    MasterSearchAnchor("lesson:AudioDuckingGuardCard") {
    AudioDuckingGuardCard()
    }
}

private fun formatComboMultiplier(multiplier: Double): String = when {
    multiplier >= 2.0 -> "2.0×"
    multiplier >= 1.5 -> "1.5×"
    multiplier >= 1.25 -> "1.25×"
    else -> "1.0×"
}

@Composable
private fun RhythmBpmPill(
    label: String,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(7.dp))
            .background(CadenceSurfaceFloating)
            .border(1.dp, CadenceCardBorder, RoundedCornerShape(7.dp))
            .clickable { onClick() }
            .padding(horizontal = 8.dp, vertical = 4.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = CadenceOnSurface,
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF0C0F17, heightDp = 1280)
@Composable
fun LessonScreenPreview() {
    MusicTheoryMasterTheme {
        LessonScreen()
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF0C0F17, heightDp = 1520)
@Composable
fun LessonScreenScored2BarPreview() {
    val twoBar = RhythmDrillCatalog.twoBarChallenges.first { it.id == "rhythm_4_4_2bar_phrase" }
    val baseTaps = RhythmScorer.expectedTapTimesMs(twoBar, bpm = 100)
    val deltas = listOf(10L, -18L, 24L, 110L, -15L, 20L, -120L, 12L)
    val sampleScore = RhythmScorer.evaluateDrill(
        pattern = twoBar,
        bpm = 100,
        tapTimesMs = baseTaps.zip(deltas) { t, d -> (t + d).coerceAtLeast(0L) },
        currentComboStreak = 2,
    )
    MusicTheoryMasterTheme {
        LessonScreen(
            lessonMode = LessonTabMode.RhythmDrill,
            progress = UserProgress(
                bestRhythmAccuracy = sampleScore.accuracyPercent,
                bestRhythmCombo = sampleScore.comboStreak,
            ),
            initialRhythmMeasures = 2,
            initialRhythmScore = sampleScore,
        )
    }
}
