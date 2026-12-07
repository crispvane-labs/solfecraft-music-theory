package au.curatedtech.musictheorymaster.ui.screens

import android.Manifest
import android.content.Intent
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.LocalActivityResultRegistryOwner
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.outlined.Headphones
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.NotificationsNone
import androidx.compose.material.icons.outlined.TouchApp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import au.curatedtech.musictheorymaster.audio.MetronomeTimeSignature
import au.curatedtech.musictheorymaster.data.DailyGoalPreset
import au.curatedtech.musictheorymaster.data.DailyStreakTracker
import au.curatedtech.musictheorymaster.data.LearnerProfileSanitizer
import au.curatedtech.musictheorymaster.data.RoutineTargetScreen
import au.curatedtech.musictheorymaster.data.StudyPlanAction
import au.curatedtech.musictheorymaster.data.UserProgress
import au.curatedtech.musictheorymaster.model.MasterSearchCatalog
import au.curatedtech.musictheorymaster.model.MusicTheoryCatalog
import au.curatedtech.musictheorymaster.ui.components.MasterAppSearchBox
import kotlinx.coroutines.launch
import au.curatedtech.musictheorymaster.model.RhythmComboTier
import au.curatedtech.musictheorymaster.model.RhythmDrillCatalog
import au.curatedtech.musictheorymaster.model.TheoryLesson
import au.curatedtech.musictheorymaster.notifications.PracticeNotificationHelper
import au.curatedtech.musictheorymaster.notifications.PracticeReminderScheduler
import au.curatedtech.musictheorymaster.ui.components.CadenceCard
import au.curatedtech.musictheorymaster.ui.components.CadenceSectionHeader
import au.curatedtech.musictheorymaster.ui.components.CadenceTagChip
import au.curatedtech.musictheorymaster.ui.components.CircularDailyTargetRing
import au.curatedtech.musictheorymaster.ui.components.rememberCadenceHaptics
import au.curatedtech.musictheorymaster.ui.theme.CadenceAmberGold
import au.curatedtech.musictheorymaster.ui.theme.CadenceCanvasBase
import au.curatedtech.musictheorymaster.ui.theme.CadenceCardBorder
import au.curatedtech.musictheorymaster.ui.theme.CadenceCardSurface
import au.curatedtech.musictheorymaster.ui.theme.CadenceDoneTint
import au.curatedtech.musictheorymaster.ui.theme.CadenceElectricViolet
import au.curatedtech.musictheorymaster.ui.theme.CadenceEmerald
import au.curatedtech.musictheorymaster.ui.theme.CadenceHeroEnd
import au.curatedtech.musictheorymaster.ui.theme.CadenceHeroStart
import au.curatedtech.musictheorymaster.ui.theme.CadenceLuminousCyan
import au.curatedtech.musictheorymaster.ui.theme.CadenceOnPrimary
import au.curatedtech.musictheorymaster.ui.theme.CadenceOnSurface
import au.curatedtech.musictheorymaster.ui.theme.CadenceOnSurfaceVariant
import au.curatedtech.musictheorymaster.ui.theme.CadenceOutline
import au.curatedtech.musictheorymaster.ui.theme.CadencePrimary
import au.curatedtech.musictheorymaster.ui.theme.CadenceSecondary
import au.curatedtech.musictheorymaster.ui.theme.CadenceSelectedTint
import au.curatedtech.musictheorymaster.ui.theme.CadenceSubtleHairline
import au.curatedtech.musictheorymaster.ui.theme.CadenceSurfaceContainerHigh
import au.curatedtech.musictheorymaster.ui.theme.CadenceSurfaceFloating
import au.curatedtech.musictheorymaster.ui.theme.CadenceSurfaceRecessed
import au.curatedtech.musictheorymaster.ui.theme.MusicTheoryMasterTheme
import kotlin.math.roundToInt

private enum class PathNodeState {
    Mastered,
    Active,
    Ready,
}

private data class CurriculumNode(
    val lesson: TheoryLesson,
    val title: String,
    val subtitle: String,
    val state: PathNodeState,
)

@Composable
fun PathScreen(
    progress: UserProgress = UserProgress(),
    onToggleSound: () -> Unit = {},
    onCycleVoice: () -> Unit = {},
    onResumeLesson: () -> Unit = {},
    onOpenHarmony: () -> Unit = {},
    onSelectLesson: (String) -> Unit = { _ -> onResumeLesson() },
    onOpenSpeedReader: () -> Unit = onResumeLesson,
    onOpenRhythmDrill: () -> Unit = onResumeLesson,
    onOpenKeySignatureDrill: () -> Unit = onResumeLesson,
    onOpenWeakSpotReview: () -> Unit = onResumeLesson,
    onOpenMockExam: () -> Unit = onResumeLesson,
    onSetReminderEnabled: (Boolean) -> Unit = {},
    onSetReminderTime: (Int, Int) -> Unit = { _, _ -> },
    onSendTestReminder: () -> Boolean = { true },
    onSetDailyTargetXp: (Int) -> Unit = {},
    onSetLearnerName: (String) -> Unit = {},
    backgroundStopSignal: Int = 0,
    onPlayRoutineChime: () -> Unit = {},
    onOpenTermsLab: () -> Unit = onResumeLesson,
    onOpenTransposer: () -> Unit = onResumeLesson,
    onPlaySmartMixAudio: (List<List<Int>>, Int) -> Unit = { _, _ -> },
    onRecordSmartMixXp: (Int) -> Unit = {},
    onPlayErrorTone: () -> Unit = {},
    onJumpToMasterTarget: (MasterSearchCatalog.MasterJumpTarget) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val haptics = rememberCadenceHaptics()
    val scrollState = rememberScrollState()
    val coroutineScope = rememberCoroutineScope()
    var showNameDialog by remember { mutableStateOf(false) }
    var draftLearnerName by remember(progress.learnerName) { mutableStateOf(progress.learnerName) }
    val activeLesson = MusicTheoryCatalog.lessonById(progress.activeLessonId)
    val activeStepIndex = progress.stepIndexFor(activeLesson.id)
    val totalSteps = activeLesson.steps.size.coerceAtLeast(1)
    val scalePercent = ((activeStepIndex.coerceIn(0, totalSteps).toFloat() / totalSteps) * 100f).roundToInt()
    val twoBarMilestones = RhythmDrillCatalog.twoBarMilestoneProgress(progress.completedTwoBarIds)
    val rhythmComboTier = RhythmComboTier.forCombo(progress.bestRhythmCombo)

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(CadenceCanvasBase)
            .verticalScroll(scrollState)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        // 1. Hero Greeting Card
        CadenceCard(
            borderColor = CadenceElectricViolet.copy(alpha = 0.28f),
            backgroundBrush = Brush.linearGradient(
                listOf(CadenceHeroStart, CadenceCardSurface, CadenceHeroEnd),
            ),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                CadenceTagChip(
                    text = "• Harmonic Path: Level 2",
                    accent = CadencePrimary,
                    containerAlpha = 0.16f,
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Row(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(CadenceSurfaceFloating)
                            .border(1.dp, CadenceCardBorder, CircleShape)
                            .clickable {
                                haptics.keyTap()
                                onCycleVoice()
                            }
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.MusicNote,
                            contentDescription = "Cycle synth voice",
                            tint = CadencePrimary,
                            modifier = Modifier.size(13.dp),
                        )
                        Text(
                            text = progress.synthVoice.shortLabel,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = CadenceOnSurface,
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(
                                if (progress.soundEnabled) {
                                    CadenceSecondary.copy(alpha = 0.22f)
                                } else {
                                    CadenceSurfaceFloating
                                },
                            )
                            .border(
                                1.dp,
                                if (progress.soundEnabled) {
                                    CadenceSecondary.copy(alpha = 0.45f)
                                } else {
                                    CadenceCardBorder
                                },
                                CircleShape,
                            )
                            .clickable {
                                haptics.keyTap()
                                onToggleSound()
                            },
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = if (progress.soundEnabled) {
                                Icons.AutoMirrored.Filled.VolumeUp
                            } else {
                                Icons.AutoMirrored.Filled.VolumeOff
                            },
                            contentDescription = if (progress.soundEnabled) "Mute sound" else "Unmute sound",
                            tint = if (progress.soundEnabled) CadenceSecondary else CadenceOutline,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = "Welcome back, ${progress.learnerDisplayName}! 👋",
                    style = MaterialTheme.typography.headlineLarge.copy(fontSize = 24.sp),
                    color = CadenceOnSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .clip(CircleShape)
                        .background(CadenceSurfaceFloating)
                        .border(1.dp, CadenceCardBorder, CircleShape)
                        .semantics { contentDescription = "Edit learner name" }
                        .clickable {
                            haptics.keyTap()
                            draftLearnerName = progress.learnerName
                            showNameDialog = true
                        },
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Filled.Edit,
                        contentDescription = null,
                        tint = CadenceOnSurfaceVariant,
                        modifier = Modifier.size(14.dp),
                    )
                }
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = LearnerProfileSanitizer.dynamicGreetingSubtitle(
                    progress = progress,
                    dueWeakSpotCount = progress.dueWeakSpots.size,
                ),
                style = MaterialTheme.typography.bodyMedium,
                color = CadenceOnSurfaceVariant,
            )
        }

        if (showNameDialog) {
            AlertDialog(
                onDismissRequest = { showNameDialog = false },
                containerColor = CadenceCardSurface,
                titleContentColor = CadenceOnSurface,
                textContentColor = CadenceOnSurfaceVariant,
                title = {
                    Text(
                        text = "Personalize Greeting",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    )
                },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "Stored privately on this device only. Leave blank for \"Musician\".",
                            style = MaterialTheme.typography.bodySmall,
                        )
                        OutlinedTextField(
                            value = draftLearnerName,
                            onValueChange = { input ->
                                draftLearnerName = input.take(LearnerProfileSanitizer.MAX_LEARNER_NAME_LENGTH)
                            },
                            singleLine = true,
                            label = { Text("Your Name") },
                            supportingText = {
                                Text(
                                    "${LearnerProfileSanitizer.sanitizeLearnerName(draftLearnerName).length}/${LearnerProfileSanitizer.MAX_LEARNER_NAME_LENGTH}",
                                )
                            },
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                },
                confirmButton = {
                    TextButton(
                        onClick = {
                            haptics.confirm()
                            onSetLearnerName(draftLearnerName)
                            showNameDialog = false
                        },
                    ) {
                        Text("Save", color = CadenceSecondary, fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showNameDialog = false }) {
                        Text("Cancel", color = CadenceOnSurfaceVariant)
                    }
                },
            )
        }

        // 1b. Single Master Search Box (below "Welcome back, Musician!")
        MasterAppSearchBox(
            onSelectTarget = { target ->
                haptics.keyTap()
                when (target) {
                    MasterSearchCatalog.MasterJumpTarget.PATH_LEARNER_PROFILE -> {
                        draftLearnerName = progress.learnerName
                        showNameDialog = true
                    }
                    MasterSearchCatalog.MasterJumpTarget.PATH_DAILY_GOAL -> {
                        coroutineScope.launch { scrollState.animateScrollTo(260) }
                    }
                    MasterSearchCatalog.MasterJumpTarget.PATH_STREAK_REMINDER -> {
                        coroutineScope.launch { scrollState.animateScrollTo(680) }
                    }
                    else -> onJumpToMasterTarget(target)
                }
            },
        )

        // 2. Daily Target & 7-Day Streak Card
        CadenceCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                CircularDailyTargetRing(
                    progress = progress.dailyProgressFraction,
                    percentageText = "${progress.dailyPercentInt}%",
                )
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Text(
                            text = "Daily Target",
                            style = MaterialTheme.typography.headlineSmall,
                            color = CadenceOnSurface,
                        )
                        Text(
                            text = "${progress.dailyExercisesDone} / ${progress.dailyTargetExercises} done",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = CadenceAmberGold,
                        )
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Earned +${progress.dailyXpEarned} / ${progress.dailyTargetXp} XP today",
                        style = MaterialTheme.typography.bodySmall,
                        color = CadenceOnSurfaceVariant,
                    )
                }
                val goalDone = progress.xpLeftToday == 0
                val badgeAccent = if (goalDone) CadenceEmerald else CadenceAmberGold
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .background(badgeAccent.copy(alpha = 0.14f))
                        .border(1.dp, badgeAccent.copy(alpha = 0.35f), RoundedCornerShape(14.dp))
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Star,
                        contentDescription = null,
                        tint = badgeAccent,
                        modifier = Modifier.size(13.dp),
                    )
                    Text(
                        text = if (goalDone) "Goal\nMet!" else "${progress.xpLeftToday} XP\nleft",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 11.sp,
                            lineHeight = 13.sp,
                            fontWeight = FontWeight.Bold,
                        ),
                        color = badgeAccent,
                    )
                }
            }
            Spacer(modifier = Modifier.height(14.dp))
            val activePreset = DailyGoalPreset.fromXp(progress.dailyTargetXp)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "DAILY XP GOAL",
                    style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.7.sp),
                    color = CadenceOnSurfaceVariant,
                )
                Text(
                    text = "${activePreset.subtitle} • ${activePreset.exerciseTarget} exercises",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = CadencePrimary,
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                DailyGoalPreset.entries.forEach { preset ->
                    val selected = preset.xpTarget == progress.dailyTargetXp
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(9.dp))
                            .background(
                                if (selected) {
                                    CadencePrimary.copy(alpha = 0.20f)
                                } else {
                                    CadenceSurfaceFloating
                                },
                            )
                            .border(
                                1.dp,
                                if (selected) CadencePrimary.copy(alpha = 0.58f) else CadenceCardBorder,
                                RoundedCornerShape(9.dp),
                            )
                            .semantics {
                                contentDescription = "Daily goal ${preset.xpTarget} XP"
                            }
                            .clickable {
                                haptics.keyTap()
                                onSetDailyTargetXp(preset.xpTarget)
                            }
                            .padding(horizontal = 4.dp, vertical = 7.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = preset.label,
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
            Spacer(modifier = Modifier.height(14.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                val weekDays = DailyStreakTracker.buildWeekDayStates(
                    practicedDatesIso = progress.practicedDatesIso,
                    streakDays = progress.streakDays,
                    practicedTodayFallback = progress.dailyXpEarned > 0,
                )
                weekDays.forEach { dayStatus ->
                    val completed = dayStatus.isCompleted
                    val today = dayStatus.isToday
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(
                                when {
                                    today -> CadenceDoneTint
                                    completed -> CadenceSurfaceFloating
                                    else -> CadenceSurfaceRecessed
                                },
                            )
                            .border(
                                1.dp,
                                when {
                                    today -> CadenceSecondary.copy(alpha = 0.65f)
                                    completed -> CadenceCardBorder
                                    else -> CadenceSubtleHairline
                                },
                                RoundedCornerShape(10.dp),
                            )
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Text(
                                text = dayStatus.label,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (today) CadenceSecondary else CadenceOnSurfaceVariant,
                            )
                            Box(
                                modifier = Modifier.height(14.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                when {
                                    completed -> Icon(
                                        imageVector = Icons.Filled.LocalFireDepartment,
                                        contentDescription = null,
                                        tint = CadenceAmberGold,
                                        modifier = Modifier.size(14.dp),
                                    )
                                    today -> Box(
                                        modifier = Modifier
                                            .size(12.dp)
                                            .clip(CircleShape)
                                            .border(1.5.dp, CadenceSecondary, CircleShape),
                                    )
                                    else -> Box(
                                        modifier = Modifier
                                            .size(6.dp)
                                            .clip(CircleShape)
                                            .background(CadenceSurfaceContainerHigh),
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // 2b. Daily Streak Reminder Card
        DailyStreakReminderCard(
            progress = progress,
            onSetReminderEnabled = onSetReminderEnabled,
            onSetReminderTime = onSetReminderTime,
            onSendTestReminder = onSendTestReminder,
        )

        // 3. Featured Active Lesson Card
        CadenceCard(
            borderColor = CadenceElectricViolet.copy(alpha = 0.35f),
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
                    text = activeLesson.unitTag,
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = CadencePrimary,
                        letterSpacing = 0.8.sp,
                        lineHeight = 15.sp,
                    ),
                    modifier = Modifier.weight(1f),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Row(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(CadenceSurfaceFloating)
                        .border(1.dp, CadenceCardBorder, CircleShape)
                        .padding(horizontal = 10.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Schedule,
                        contentDescription = null,
                        tint = CadenceOnSurfaceVariant,
                        modifier = Modifier.size(12.dp),
                    )
                    Text(
                        text = "${activeLesson.steps.size} steps",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                        color = CadenceOnSurfaceVariant,
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = activeLesson.title,
                style = MaterialTheme.typography.headlineMedium,
                color = CadenceOnSurface,
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = activeLesson.formulaBadge,
                style = MaterialTheme.typography.labelMedium,
                color = CadenceSecondary,
            )
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(CadenceSurfaceRecessed)
                    .border(1.dp, CadenceCardBorder, RoundedCornerShape(12.dp))
                    .padding(horizontal = 10.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                val pattern = activeLesson.formulaNodes.mapNotNull { it.stepTag }.ifEmpty {
                    listOf("W", "W", "H", "W", "W", "W", "H")
                }
                pattern.forEachIndexed { idx, step ->
                    val isHalf = step == "H" || step == "m3"
                    Box(
                        modifier = Modifier
                            .width(if (pattern.size > 6) 28.dp else 44.dp)
                            .height(28.dp)
                            .clip(RoundedCornerShape(7.dp))
                            .background(
                                if (isHalf) {
                                    CadenceLuminousCyan.copy(alpha = 0.24f)
                                } else {
                                    CadenceSurfaceContainerHigh
                                },
                            )
                            .border(
                                1.dp,
                                if (isHalf) CadenceSecondary.copy(alpha = 0.6f) else CadenceCardBorder,
                                RoundedCornerShape(7.dp),
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = step,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = if (step.length > 2) 9.sp else 11.sp,
                                fontWeight = FontWeight.Bold,
                            ),
                            color = if (isHalf) CadenceSecondary else CadenceOnSurface,
                        )
                    }
                    if (idx < pattern.lastIndex) {
                        Text(
                            text = "–",
                            style = MaterialTheme.typography.labelSmall,
                            color = CadenceOutline,
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = "Module Progress",
                    style = MaterialTheme.typography.bodySmall,
                    color = CadenceOnSurfaceVariant,
                )
                Text(
                    text = "$scalePercent% Completed",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = CadencePrimary,
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(7.dp)
                    .clip(CircleShape)
                    .background(CadenceSurfaceFloating),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth((scalePercent / 100f).coerceIn(0.08f, 1f))
                        .fillMaxHeight()
                        .clip(CircleShape)
                        .background(
                            Brush.horizontalGradient(listOf(CadencePrimary, CadenceSecondary)),
                        ),
                )
            }
            Spacer(modifier = Modifier.height(14.dp))
            Button(
                onClick = {
                    haptics.keyTap()
                    onSelectLesson(activeLesson.id)
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = CadencePrimary,
                    contentColor = CadenceOnPrimary,
                ),
            ) {
                Icon(imageVector = Icons.Filled.PlayArrow, contentDescription = null)
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (activeStepIndex >= totalSteps) "Review Lesson" else "Resume Lesson",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    modifier = Modifier.padding(vertical = 4.dp),
                )
            }
        }

        // 4. Curriculum Path (All 5 Playable Units)
        val curriculumNodes = MusicTheoryCatalog.curriculumLessons.map { lesson ->
            val isMastered = lesson.id in progress.completedLessonIds
            val isActive = lesson.id == activeLesson.id
            val nodeState = when {
                isActive -> PathNodeState.Active
                isMastered -> PathNodeState.Mastered
                else -> PathNodeState.Ready
            }
            val sub = if (isMastered) {
                "Mastered • Tap to replay"
            } else {
                lesson.pathSubtitle
            }
            CurriculumNode(
                lesson = lesson,
                title = lesson.title,
                subtitle = sub,
                state = nodeState,
            )
        }
        CadenceCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Text(
                        text = "Curriculum Path",
                        style = MaterialTheme.typography.headlineSmall,
                        color = CadenceOnSurface,
                    )
                    Text(
                        text = "All ${curriculumNodes.size} Harmony Units Interactive",
                        style = MaterialTheme.typography.bodySmall,
                        color = CadenceOnSurfaceVariant,
                    )
                }
                CadenceTagChip(
                    text = "${progress.completedLessonIds.size} of ${curriculumNodes.size} done",
                    accent = CadencePrimary,
                )
            }
            Spacer(modifier = Modifier.height(14.dp))

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                curriculumNodes.forEachIndexed { idx, node ->
                    CurriculumNodeRow(
                        node = node,
                        showTopLine = idx > 0,
                        showBottomLine = idx < curriculumNodes.lastIndex,
                        onClickUnit = {
                            haptics.keyTap()
                            onSelectLesson(node.lesson.id)
                        },
                    )
                }
            }
        }

        // 5. Daily Drills (2-column cards)
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            CadenceSectionHeader(
                title = "Daily Drills",
                trailing = "Quick Practice",
                trailingColor = CadenceSecondary,
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Max),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                CadenceCard(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clickable {
                            haptics.keyTap()
                            onOpenHarmony()
                        },
                    contentPadding = PaddingValues(14.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(CadenceLuminousCyan.copy(alpha = 0.16f)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Headphones,
                                contentDescription = null,
                                tint = CadenceSecondary,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                        CadenceTagChip(text = "+20 XP", accent = CadenceSecondary)
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "5-Min Ear Workout",
                        style = MaterialTheme.typography.titleMedium,
                        color = CadenceOnSurface,
                    )
                    Text(
                        text = "Triads & 7th chords",
                        style = MaterialTheme.typography.bodySmall,
                        color = CadenceOnSurfaceVariant,
                    )
                    Spacer(modifier = Modifier.weight(1f))
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "Start Drill →",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = CadenceSecondary,
                    )
                }

                CadenceCard(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clickable {
                            haptics.keyTap()
                            onOpenSpeedReader()
                        },
                    contentPadding = PaddingValues(14.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(CadenceElectricViolet.copy(alpha = 0.18f)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Filled.MusicNote,
                                contentDescription = null,
                                tint = CadencePrimary,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                        CadenceTagChip(
                            text = if (progress.bestSpeedScore > 0) "${progress.bestSpeedAccuracy}%" else "45s",
                            accent = CadencePrimary,
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "Speed Note Reader",
                        style = MaterialTheme.typography.titleMedium,
                        color = CadenceOnSurface,
                    )
                    Text(
                        text = if (progress.bestSpeedScore > 0) {
                            "Best: ${progress.bestSpeedScore}/10 • ${progress.bestSpeedAccuracy}%"
                        } else {
                            "10-note sprint drill"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = CadenceOnSurfaceVariant,
                    )
                    Spacer(modifier = Modifier.weight(1f))
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "Play Sprint →",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = CadencePrimary,
                    )
                }
            }

            // Rhythm Sight-Reading Quick Card
            CadenceCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        haptics.keyTap()
                        onOpenRhythmDrill()
                    },
                contentPadding = PaddingValues(14.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(CadenceEmerald.copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.TouchApp,
                            contentDescription = null,
                            tint = CadenceEmerald,
                            modifier = Modifier.size(19.dp),
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Rhythm Sight-Reading",
                            style = MaterialTheme.typography.titleMedium,
                            color = CadenceOnSurface,
                        )
                        Text(
                            text = if (progress.bestRhythmAccuracy > 0) {
                                val comboSuffix = if (progress.bestRhythmCombo > 0) {
                                    " • Combo ${progress.bestRhythmCombo}×"
                                } else {
                                    ""
                                }
                                "${progress.metronomeTimeSignature.label} • Best ${progress.bestRhythmAccuracy}%$comboSuffix"
                            } else {
                                "1-Bar & 2-Bar drills in ${progress.metronomeTimeSignature.label} time"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = CadenceOnSurfaceVariant,
                        )
                    }
                    Text(
                        text = "Tap Drill →",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = CadenceEmerald,
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(CadenceSurfaceRecessed)
                        .border(1.dp, CadenceCardBorder, RoundedCornerShape(12.dp))
                        .padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "2-BAR MILESTONES",
                            style = MaterialTheme.typography.labelSmall.copy(
                                letterSpacing = 0.7.sp,
                                fontWeight = FontWeight.Bold,
                            ),
                            color = CadenceOnSurfaceVariant,
                        )
                        Text(
                            text = "${twoBarMilestones.completedCount} / ${twoBarMilestones.totalCount} mastered",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = if (twoBarMilestones.completedCount >= twoBarMilestones.totalCount) {
                                CadenceEmerald
                            } else {
                                CadenceSecondary
                            },
                        )
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(CircleShape)
                            .background(CadenceSurfaceFloating),
                    ) {
                        if (twoBarMilestones.completedCount > 0) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(twoBarMilestones.progressFraction.coerceIn(0.08f, 1f))
                                    .fillMaxHeight()
                                    .clip(CircleShape)
                                    .background(
                                        Brush.horizontalGradient(listOf(CadenceEmerald, CadenceSecondary)),
                                    ),
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        RhythmDrillCatalog.twoBarSupportedMeters.forEach { meter ->
                            val mastered = meter in twoBarMilestones.masteredMeters
                            Row(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(
                                        if (mastered) CadenceEmerald.copy(alpha = 0.18f) else CadenceSurfaceFloating,
                                    )
                                    .border(
                                        1.dp,
                                        if (mastered) CadenceEmerald.copy(alpha = 0.55f) else CadenceCardBorder,
                                        RoundedCornerShape(8.dp),
                                    )
                                    .semantics {
                                        contentDescription = if (mastered) {
                                            "Meter ${meter.label} mastered"
                                        } else {
                                            "Meter ${meter.label} locked"
                                        }
                                    }
                                    .padding(vertical = 5.dp),
                                horizontalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterHorizontally),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                if (mastered) {
                                    Icon(
                                        imageVector = Icons.Filled.CheckCircle,
                                        contentDescription = null,
                                        tint = CadenceEmerald,
                                        modifier = Modifier.size(11.dp),
                                    )
                                }
                                Text(
                                    text = meter.label,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontSize = 11.sp,
                                        fontWeight = if (mastered) FontWeight.Bold else FontWeight.Medium,
                                    ),
                                    color = if (mastered) CadenceEmerald else CadenceOnSurfaceVariant,
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = if (progress.bestRhythmCombo > 0) {
                                "Best Combo: ${progress.bestRhythmCombo}× • ${rhythmComboTier.label}"
                            } else {
                                "Best Combo: 0× • 80%+ starts streak"
                            },
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = if (progress.bestRhythmCombo > 0) CadenceEmerald else CadenceOnSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        CadenceTagChip(
                            text = if (progress.bestRhythmCombo >= 2) {
                                "${rhythmComboTier.multiplierLabel} XP"
                            } else {
                                "Max 2.0×"
                            },
                            accent = if (progress.bestRhythmCombo >= 2) CadenceEmerald else CadencePrimary,
                        )
                    }
                }
            }

            // Key Signatures & Weak Spot Refresher Quick Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Max),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                CadenceCard(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clickable {
                            haptics.keyTap()
                            onOpenKeySignatureDrill()
                        },
                    contentPadding = PaddingValues(14.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        CadenceTagChip(text = "0–7 ♯/♭", accent = CadencePrimary)
                        Text(
                            text = "Drill →",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = CadencePrimary,
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "Key Signatures",
                        style = MaterialTheme.typography.titleMedium,
                        color = CadenceOnSurface,
                    )
                    Text(
                        text = "Major & relative minor pairs",
                        style = MaterialTheme.typography.bodySmall,
                        color = CadenceOnSurfaceVariant,
                    )
                }

                CadenceCard(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clickable {
                            haptics.keyTap()
                            onOpenWeakSpotReview()
                        },
                    contentPadding = PaddingValues(14.dp),
                ) {
                    val dueCount = progress.dueWeakSpots.size
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        CadenceTagChip(
                            text = if (dueCount > 0) "$dueCount Due" else "2-Min",
                            accent = if (dueCount > 0) CadenceAmberGold else CadenceSecondary,
                        )
                        Text(
                            text = "Tune-Up →",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = CadenceSecondary,
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "Weak Spot Review",
                        style = MaterialTheme.typography.titleMedium,
                        color = CadenceOnSurface,
                    )
                    Text(
                        text = if (dueCount > 0) "$dueCount topic(s) need practice" else "Targeted mixed refresher",
                        style = MaterialTheme.typography.bodySmall,
                        color = CadenceOnSurfaceVariant,
                    )
                }
            }

            // Timed Mock Exam Card (Grades 1–5)
            CadenceCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        haptics.keyTap()
                        onOpenMockExam()
                    },
                contentPadding = PaddingValues(14.dp),
            ) {
                val highestExam = progress.bestExamScores.values.maxOrNull()
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Text(
                                text = "Mock Exam Simulator",
                                style = MaterialTheme.typography.titleMedium,
                                color = CadenceOnSurface,
                            )
                            CadenceTagChip(
                                text = if (highestExam != null) "Best $highestExam%" else "Grades 1–5",
                                accent = CadencePrimary,
                            )
                        }
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = "Timed multi-domain exam with Pass / Merit / Distinction grading",
                            style = MaterialTheme.typography.bodySmall,
                            color = CadenceOnSurfaceVariant,
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Exam →",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = CadencePrimary,
                    )
                }
            }
        }

        // 5b. 100% Local Practice Heatmap & Today's Study Plan
        StudyAnalyticsCard(
            progress = progress,
            onActionSelected = { action ->
                when (action) {
                    StudyPlanAction.WeakSpots -> onOpenWeakSpotReview()
                    StudyPlanAction.ActiveLesson -> onResumeLesson()
                    StudyPlanAction.SpeedReader -> onOpenSpeedReader()
                    StudyPlanAction.RhythmDrill -> onOpenRhythmDrill()
                    StudyPlanAction.HarmonyLab -> onOpenHarmony()
                    StudyPlanAction.MockExam -> onOpenMockExam()
                }
            },
        )

        // 5c. Guided Practice Routines Timer
        PracticeRoutineCard(
            backgroundStopSignal = backgroundStopSignal,
            onPlayBlockChime = onPlayRoutineChime,
            onLaunchRoutineTarget = { target ->
                when (target) {
                    RoutineTargetScreen.SightReading -> onOpenSpeedReader()
                    RoutineTargetScreen.KeySignatures -> onOpenKeySignatureDrill()
                    RoutineTargetScreen.Rhythm -> onOpenRhythmDrill()
                    RoutineTargetScreen.EarLab -> onOpenHarmony()
                    RoutineTargetScreen.WeakSpots -> onOpenWeakSpotReview()
                    RoutineTargetScreen.TermsLab -> onOpenTermsLab()
                    RoutineTargetScreen.Transposer -> onOpenTransposer()
                }
            },
        )

        // 5d. Adaptive Mastery Heatmap & Smart 10Q Mix
        AdaptiveMasteryHeatmapCard(
            progress = progress,
            onPlayAudio = onPlaySmartMixAudio,
            onPlaySuccessChime = onPlayRoutineChime,
            onPlayErrorTone = onPlayErrorTone,
            onRecordXpBonus = onRecordSmartMixXp,
        )

        // 5e. Phase 1 Neuro-Symbolic Diagnostics & Per-Item SM-2 Confusion Matrix
        ExplainWhyDiagnosticCard(
            onPlayAudio = onPlaySmartMixAudio,
        )
        SpacedRepetitionConfusionCard()
        KeysLockModulationCard(
            onPlayCadence = { chords -> onPlaySmartMixAudio(chords, 650) },
        )

        // 5f. Phase 3 International Exam Boards & Hybrid Bluebook Simulators
        AbrsmExamBridgeCard(
            onPlayAudioSequence = onPlaySmartMixAudio,
        )
        GlobalExamBoardsCard(
            onPlayAudioSequence = onPlaySmartMixAudio,
        )
        ApBluebookExamCard(
            onPlayAudioSequence = onPlaySmartMixAudio,
        )

        // 5g. Phase 4 Global Numbered Notation & Hybrid RTL/LTR Interface Isolation
        JianpuAngkaStudioCard(
            onPlayAudioSequence = onPlaySmartMixAudio,
        )
        HybridRtlIsolationCard()

        // 5h. Phase 5 Hands-Free Commuter Ear Suite & Interactive Home-Screen Micro-Drill Widget
        CommuterHandsFreeEarCard(
            onPlayAudioSequence = onPlaySmartMixAudio,
        )
        HomeWidgetMicroDrillCard()

        // 5i. Phase 6 Zero-Mic Monophonic Pitch Monitor & Offline MTM_LESSON_V1 Curriculum Packs
        MonophonicPitchMonitorCard(
            onPlayAudioSequence = onPlaySmartMixAudio,
        )
        CustomCurriculumPackCard(
            onPlayAudioSequence = onPlaySmartMixAudio,
        )

        // 5j. Phase 7 Sanitized AI Study Briefs & Android XR / Classroom Rubric Packager
        SanitizedAiStudyPromptCard(
            onPlayAudioSequence = onPlaySmartMixAudio,
        )
        SpatialXrClassroomRubricCard(
            onPlayAudioSequence = onPlaySmartMixAudio,
        )

        // 5k. Phase 8 Kids Chime/Curwen Studio & Socratic AI Tutor Ground-Truth Verifier
        YoungBeginnerChimeCurwenCard(
            onPlayAudioSequence = onPlaySmartMixAudio,
        )
        GroundedSocraticTutorVerifierCard(
            onPlayAudioSequence = onPlaySmartMixAudio,
        )

        // 5l. Phase 9 Family Calendar .ics Routine & Grounded ABC Score Citation Verifier
        FamilyCalendarIcsRoutineCard(
            onPlayAudioSequence = onPlaySmartMixAudio,
        )
        GroundedMusicSheetCitationCard(
            onPlayAudioSequence = onPlaySmartMixAudio,
        )

        // 5m. Phase 10 Free-Tier Gemini Rubric Packet & Printable A4 Circle-of-Fifths Craft Wheel
        FreeTierGeminiRubricPacketCard(
            onPlayAudioSequence = onPlaySmartMixAudio,
        )
        PrintableCircleOfFifthsCraftCard(
            onPlayAudioSequence = onPlaySmartMixAudio,
        )

        // 5n. Phase 11 Zero-PII Practice-Plan Diff Verifier & Printable A4 Rhythm-Fraction Pie & Dial
        FreeTierPracticePlanDiffCard(
            onPlayAudioSequence = onPlaySmartMixAudio,
        )
        PrintableRhythmPieDialCard(
            onPlayAudioSequence = onPlaySmartMixAudio,
        )

        // 5o. Phase 12 Free-Tier Quiz Distractor Verifier & Printable A4 Theory Dominoes
        FreeTierQuizDistractorVerifierCard()
        PrintableDominoesCutoutCard()

        // 5p. Phase 13 Free-Tier Curriculum-Alignment Verifier & Printable A4 Key-Signature Bingo
        FreeTierCurriculumAlignCard()
        PrintableKeySignatureBingoCard()

        // 5q. Phase 14 Free-Tier Mastery Progression Verifier & Printable A4 Ledger-Line Strips
        FreeTierMasteryVerifierCard()
        PrintableLedgerLineStripsCard()

        // 5r. Phase 15 Gentle-Goal Verifier & Printable A4 Rhythm Ostinato Cards
        FreeTierGentleGoalVerifierCard()
        PrintableOstinatoCardsCard()

        // 5s. Phase 16 Inclusive-Vocab Verifier & Printable A4 Chord-Inversion Deck
        FreeTierInclusiveVocabCard()
        PrintableChordInversionDeckCard()

        // 5t. Phase 17 Practice-Note Scrubber & Printable A4 Solfege Ladder Strips
        FreeTierPracticeNoteSafeCard()
        PrintableSolfegeLadderCard()

        // 5u. Phase 18 Jargon-Explainer Verifier & Printable A4 Dynamic/Articulation Cards
        FreeTierJargonExplainerCard()
        PrintableDynamicArticulationCard()

        // 5v. Phase 19 Growth-Mindset Verifier & Printable A4 Tempo-Marking Cards
        FreeTierEncouragementVerifierCard()
        PrintableTempoReferenceDeckCard()

        // 5w. Phase 20 Classroom-Handout Verifier & Printable A4 Clef Landmark Cards
        FreeTierHandoutAttributionCard()
        PrintableClefLandmarkDeckCard()

        // 5x. Phase 21 Attention-Pace Verifier & Printable A4 Interval Reference Cards
        FreeTierAttentionPaceCard()
        PrintableIntervalReferenceDeckCard()

        // 5y. Phase 22 Warmup-Cooldown Verifier & Printable A4 Scale-Mode Reference Cards
        FreeTierWarmupRoutineCard()
        PrintableScaleModeDeckCard()

        // 5z. Phase 23 Sight-Reading Difficulty-Ramp Verifier & Printable A4 Key-Signature Deck
        FreeTierSightReadRampCard()
        PrintableKeySigDeckCard()

        // 5aa. Phase 24 Ear-Interval Set Verifier & Printable A4 Rhythm-Value & Rest Deck
        FreeTierEarIntervalSetCard()
        PrintableRhythmRestDeckCard()

        // 5ab. Phase 25 Milestone-Review Verifier & Printable A4 Cadence Reference Deck
        FreeTierMilestoneReviewCard()
        PrintableCadenceDeckCard()

        // 5ac. Phase 26 Repertoire-Balance Verifier & Printable A4 Ornament Reference Deck
        FreeTierRepertoireBalanceCard()
        PrintableOrnamentDeckCard()

        // 5ad. Phase 27 Harmonic-Progression Drill Verifier & Printable A4 Musical-Form Deck
        FreeTierProgDrillCard()
        PrintableFormDeckCard()

        // 5ae. Phase 28 Cadence Ear-Training Drill Pack & Printable A4 Interval-Inversion Deck
        FreeTierCadenceDrillCard()
        PrintableInvDeckCard()

        // 5af. Phase 29 Circle-of-Fifths Key-Sig Drill & Printable A4 Scale-Degree Deck
        FreeTierKeySigDrillCard()
        PrintableDegreeDeckCard()

        // 5ag. Phase 30 Mode Ear-Training Drill Pack & Printable A4 Chord-Quality Deck
        FreeTierModeDrillCard()
        PrintableChordQualDeckCard()

        // 5ah. Phase 31 Chord-Inversion Drill Pack & Printable A4 Time-Signature Deck
        FreeTierInvDrillCard()
        PrintableMeterDeckCard()

        // 5ai. Phase 32 Interval-Quality Drill Pack & Printable A4 Articulation Deck
        FreeTierIntQualDrillCard()
        PrintableArticDeckCard()

        // 5aj. Phase 33 Scale-Quality Drill Pack & Printable A4 Clef/Ledger Reference Deck
        FreeTierScaleDrillCard()
        PrintableClefRefDeckCard()

        // 5ak. Phase 34 Triad-Quality Drill Pack & Printable A4 Circle-of-Fifths Key Deck
        FreeTierTriadDrillCard()
        PrintableKeyCircleDeckCard()

        // 5al. Phase 35 Seventh-Chord Drill Pack & Printable A4 Interval Reference Deck
        FreeTierSeventhDrillCard()
        PrintableIntervalDeckCard()

        // 5am. Phase 36 Cadence-Type Drill Pack & Printable A4 Tempo-Marking Deck
        FreeTierCadenceTypeDrillCard()
        PrintableTempoDeckCard()

        // 5an. Phase 37 Rhythm-Grid Drill Pack & Printable A4 Dynamics Reference Deck
        FreeTierRhythmGridDrillCard()
        PrintableDynamicsDeckCard()

        // 5ao. Phase 38 Scale-Degree Drill Pack & Printable A4 Expression/Tempo Terms Deck
        FreeTierScaleDegreeDrillCard()
        PrintableTempoTermsDeckCard()

        // 6. Lifetime Harmony Mastery Footer Card
        CadenceCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "LIFETIME HARMONY MASTERY",
                    style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.7.sp),
                    color = CadenceOnSurfaceVariant,
                )
                Text(
                    text = "All-Time",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = CadenceAmberGold,
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Max),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                MasteryStatTile(
                    value = "${progress.notesIdentified}",
                    label = "Notes\nIdentified",
                    accent = CadenceSecondary,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                )
                MasteryStatTile(
                    value = "${progress.scalesMastered}",
                    label = "Scales\nMastered",
                    accent = CadencePrimary,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                )
                MasteryStatTile(
                    value = "${progress.earAccuracyPercent}%",
                    label = "Ear\nAccuracy",
                    accent = CadenceAmberGold,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Max),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                MasteryStatTile(
                    value = if (progress.bestRhythmCombo > 0) "${progress.bestRhythmCombo}×" else "—",
                    label = "Best\nCombo",
                    accent = CadenceEmerald,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                )
                MasteryStatTile(
                    value = "${twoBarMilestones.completedCount}/${twoBarMilestones.totalCount}",
                    label = "2-Bar\nPhrases",
                    accent = CadenceSecondary,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                )
                MasteryStatTile(
                    value = if (progress.bestRhythmAccuracy > 0) "${progress.bestRhythmAccuracy}%" else "—",
                    label = "Best\nRhythm",
                    accent = CadencePrimary,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                )
            }
        }
    }
}

@Composable
private fun CurriculumNodeRow(
    node: CurriculumNode,
    showTopLine: Boolean,
    showBottomLine: Boolean,
    onClickUnit: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .width(40.dp)
                .fillMaxHeight(),
            contentAlignment = Alignment.Center,
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Box(
                    modifier = Modifier
                        .width(2.dp)
                        .weight(1f)
                        .background(if (showTopLine) CadenceSurfaceContainerHigh else Color.Transparent),
                )
                Box(
                    modifier = Modifier
                        .width(2.dp)
                        .weight(1f)
                        .background(if (showBottomLine) CadenceSurfaceContainerHigh else Color.Transparent),
                )
            }
            val circleColor = when (node.state) {
                PathNodeState.Mastered -> CadenceDoneTint
                PathNodeState.Active -> CadencePrimary
                PathNodeState.Ready -> CadenceSurfaceRecessed
            }
            val borderColor = when (node.state) {
                PathNodeState.Mastered -> CadenceSecondary.copy(alpha = 0.6f)
                PathNodeState.Active -> CadenceElectricViolet
                PathNodeState.Ready -> CadenceSecondary.copy(alpha = 0.45f)
            }
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(circleColor)
                    .border(1.5.dp, borderColor, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                when (node.state) {
                    PathNodeState.Mastered -> Icon(
                        imageVector = Icons.Filled.CheckCircle,
                        contentDescription = null,
                        tint = CadenceSecondary,
                        modifier = Modifier.size(18.dp),
                    )
                    PathNodeState.Active -> Icon(
                        imageVector = Icons.Filled.MusicNote,
                        contentDescription = null,
                        tint = CadenceOnPrimary,
                        modifier = Modifier.size(18.dp),
                    )
                    PathNodeState.Ready -> Icon(
                        imageVector = Icons.Filled.PlayArrow,
                        contentDescription = null,
                        tint = CadenceSecondary,
                        modifier = Modifier.size(16.dp),
                    )
                }
            }
        }

        Spacer(modifier = Modifier.width(8.dp))

        val isActive = node.state == PathNodeState.Active
        val isMastered = node.state == PathNodeState.Mastered
        Row(
            modifier = Modifier
                .weight(1f)
                .clip(RoundedCornerShape(14.dp))
                .background(if (isActive) CadenceSelectedTint else CadenceSurfaceFloating.copy(alpha = 0.72f))
                .border(
                    1.dp,
                    if (isActive) CadencePrimary.copy(alpha = 0.55f) else CadenceCardBorder,
                    RoundedCornerShape(14.dp),
                )
                .clickable { onClickUnit() }
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = node.title,
                        style = MaterialTheme.typography.titleMedium.copy(fontSize = 14.sp),
                        color = CadenceOnSurface,
                    )
                    if (isActive) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(CadencePrimary.copy(alpha = 0.18f))
                                .padding(horizontal = 6.dp, vertical = 2.dp),
                        ) {
                            Text(
                                text = "ACTIVE",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                ),
                                color = CadencePrimary,
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(2.dp))
                if (isMastered) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        repeat(3) {
                            Icon(
                                imageVector = Icons.Filled.Star,
                                contentDescription = null,
                                tint = CadenceAmberGold,
                                modifier = Modifier.size(12.dp),
                            )
                        }
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = node.subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = CadenceAmberGold,
                        )
                    }
                } else {
                    Text(
                        text = node.subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = CadenceOnSurfaceVariant,
                    )
                }
            }
            Spacer(modifier = Modifier.width(8.dp))
            when (node.state) {
                PathNodeState.Mastered -> Icon(
                    imageVector = Icons.Filled.Verified,
                    contentDescription = "Replay lesson",
                    tint = CadenceSecondary,
                    modifier = Modifier.size(18.dp),
                )
                PathNodeState.Active -> Icon(
                    imageVector = Icons.Filled.PlayCircle,
                    contentDescription = "Open lesson",
                    tint = CadencePrimary,
                    modifier = Modifier.size(22.dp),
                )
                PathNodeState.Ready -> Icon(
                    imageVector = Icons.Filled.PlayCircle,
                    contentDescription = "Start lesson",
                    tint = CadenceOnSurfaceVariant,
                    modifier = Modifier.size(20.dp),
                )
            }
        }
    }
}

@Composable
private fun MasteryStatTile(
    value: String,
    label: String,
    accent: Color,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(CadenceSurfaceRecessed)
            .border(1.dp, CadenceCardBorder, RoundedCornerShape(12.dp))
            .padding(horizontal = 8.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterVertically),
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold),
            color = accent,
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp, lineHeight = 14.sp),
            color = CadenceOnSurfaceVariant,
            textAlign = TextAlign.Center,
        )
    }
}

private enum class PendingNotificationAction {
    EnableReminder,
    SendTestPreview,
}

@Composable
private fun rememberNotificationPermissionRequester(
    canRequest: Boolean,
    onResult: (Boolean) -> Unit,
): (() -> Unit)? {
    if (!canRequest || Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
        return null
    }
    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = onResult,
    )
    return { launcher.launch(Manifest.permission.POST_NOTIFICATIONS) }
}

@Composable
private fun DailyStreakReminderCard(
    progress: UserProgress,
    onSetReminderEnabled: (Boolean) -> Unit,
    onSetReminderTime: (Int, Int) -> Unit,
    onSendTestReminder: () -> Boolean,
) {
    val haptics = rememberCadenceHaptics()
    val context = LocalContext.current
    val isPreviewMode = LocalInspectionMode.current
    val canRequestPermissions = !isPreviewMode && LocalActivityResultRegistryOwner.current != null

    var pendingAction by remember { mutableStateOf<PendingNotificationAction?>(null) }
    var statusMessage by remember { mutableStateOf<String?>(null) }
    var permissionDenied by remember { mutableStateOf(false) }

    val launchPermissionRequest = rememberNotificationPermissionRequester(
        canRequest = canRequestPermissions,
    ) { granted ->
        val action = pendingAction
        pendingAction = null
        if (granted) {
            permissionDenied = false
            when (action) {
                PendingNotificationAction.EnableReminder -> {
                    onSetReminderEnabled(true)
                    statusMessage = "Daily reminder active for ${
                        PracticeReminderScheduler.formatReminderTime(
                            progress.reminderHour,
                            progress.reminderMinute,
                        )
                    }."
                }
                PendingNotificationAction.SendTestPreview -> {
                    val sent = onSendTestReminder()
                    statusMessage = if (sent) {
                        "Test notification sent — check your notification shade!"
                    } else {
                        "Notification permission is required to post alerts."
                    }
                }
                null -> Unit
            }
        } else {
            permissionDenied = true
            onSetReminderEnabled(false)
            statusMessage = "Notifications blocked — enable in Android Settings to receive streak reminders."
        }
    }

    val triggerNotificationAction: (PendingNotificationAction) -> Unit = { action ->
        val hasPermission = isPreviewMode || PracticeNotificationHelper.hasNotificationPermission(context)
        if (hasPermission || Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
            permissionDenied = false
            when (action) {
                PendingNotificationAction.EnableReminder -> {
                    onSetReminderEnabled(true)
                    statusMessage = "Daily reminder active for ${
                        PracticeReminderScheduler.formatReminderTime(
                            progress.reminderHour,
                            progress.reminderMinute,
                        )
                    }."
                }
                PendingNotificationAction.SendTestPreview -> {
                    val sent = onSendTestReminder()
                    statusMessage = if (sent) {
                        "Test notification sent — check your notification shade!"
                    } else {
                        "Unable to post notification — check Android notification settings."
                    }
                }
            }
        } else if (launchPermissionRequest != null) {
            pendingAction = action
            launchPermissionRequest()
        } else {
            permissionDenied = true
            statusMessage = "Notifications require permission — enable in Android Settings."
        }
    }

    val formattedTime = PracticeReminderScheduler.formatReminderTime(
        progress.reminderHour,
        progress.reminderMinute,
    )

    CadenceCard(
        borderColor = if (progress.reminderEnabled) {
            CadenceSecondary.copy(alpha = 0.42f)
        } else {
            CadenceCardBorder
        },
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(11.dp))
                    .background(
                        if (progress.reminderEnabled) {
                            CadenceSecondary.copy(alpha = 0.16f)
                        } else {
                            CadenceSurfaceFloating
                        },
                    )
                    .border(
                        1.dp,
                        if (progress.reminderEnabled) {
                            CadenceSecondary.copy(alpha = 0.45f)
                        } else {
                            CadenceCardBorder
                        },
                        RoundedCornerShape(11.dp),
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = if (progress.reminderEnabled) {
                        Icons.Filled.NotificationsActive
                    } else {
                        Icons.Outlined.NotificationsNone
                    },
                    contentDescription = null,
                    tint = if (progress.reminderEnabled) CadenceSecondary else CadenceOnSurfaceVariant,
                    modifier = Modifier.size(19.dp),
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Daily Streak Reminder",
                    style = MaterialTheme.typography.titleMedium,
                    color = CadenceOnSurface,
                )
                Text(
                    text = when {
                        progress.reminderEnabled -> "Daily • $formattedTime"
                        progress.streakDays <= 0 -> "Start a new daily practice streak"
                        else -> "Protect your ${progress.streakDays}-day streak"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = if (progress.reminderEnabled) CadenceSecondary else CadenceOnSurfaceVariant,
                )
            }
            Switch(
                checked = progress.reminderEnabled,
                onCheckedChange = { checked ->
                    haptics.keyTap()
                    if (checked) {
                        triggerNotificationAction(PendingNotificationAction.EnableReminder)
                    } else {
                        onSetReminderEnabled(false)
                        permissionDenied = false
                        statusMessage = "Daily reminder paused."
                    }
                },
                colors = SwitchDefaults.colors(
                    checkedThumbColor = CadenceOnPrimary,
                    checkedTrackColor = CadenceSecondary,
                    uncheckedThumbColor = CadenceOnSurfaceVariant,
                    uncheckedTrackColor = CadenceSurfaceRecessed,
                    uncheckedBorderColor = CadenceCardBorder,
                ),
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(CadenceSurfaceRecessed)
                .border(1.dp, CadenceCardBorder, RoundedCornerShape(12.dp))
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                ReminderAdjustPill(
                    label = "-15m",
                    onClick = {
                        haptics.keyTap()
                        val (newH, newM) = PracticeReminderScheduler.shiftReminderTime(
                            progress.reminderHour,
                            progress.reminderMinute,
                            -15,
                        )
                        onSetReminderTime(newH, newM)
                        if (progress.reminderEnabled) {
                            statusMessage = "Daily reminder updated to ${
                                PracticeReminderScheduler.formatReminderTime(newH, newM)
                            }."
                        }
                    },
                )
                Text(
                    text = formattedTime,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = if (progress.reminderEnabled) CadenceSecondary else CadenceOnSurface,
                )
                ReminderAdjustPill(
                    label = "+15m",
                    onClick = {
                        haptics.keyTap()
                        val (newH, newM) = PracticeReminderScheduler.shiftReminderTime(
                            progress.reminderHour,
                            progress.reminderMinute,
                            15,
                        )
                        onSetReminderTime(newH, newM)
                        if (progress.reminderEnabled) {
                            statusMessage = "Daily reminder updated to ${
                                PracticeReminderScheduler.formatReminderTime(newH, newM)
                            }."
                        }
                    },
                )
            }

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(CadencePrimary.copy(alpha = 0.16f))
                    .border(1.dp, CadencePrimary.copy(alpha = 0.45f), RoundedCornerShape(10.dp))
                    .clickable {
                        haptics.keyTap()
                        triggerNotificationAction(PendingNotificationAction.SendTestPreview)
                    }
                    .padding(horizontal = 10.dp, vertical = 7.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "Send Test",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = CadencePrimary,
                    maxLines = 1,
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            PracticeReminderScheduler.presets.forEach { preset ->
                val selected = preset.hour == progress.reminderHour &&
                    preset.minute == progress.reminderMinute
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(9.dp))
                        .background(
                            if (selected) {
                                CadencePrimary.copy(alpha = 0.20f)
                            } else {
                                CadenceSurfaceFloating
                            },
                        )
                        .border(
                            1.dp,
                            if (selected) CadencePrimary.copy(alpha = 0.58f) else CadenceCardBorder,
                            RoundedCornerShape(9.dp),
                        )
                        .clickable {
                            haptics.keyTap()
                            onSetReminderTime(preset.hour, preset.minute)
                            if (progress.reminderEnabled) {
                                statusMessage = "Daily reminder updated to ${preset.label}."
                            }
                        }
                        .padding(horizontal = 4.dp, vertical = 7.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = preset.label,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 10.sp,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        ),
                        color = if (selected) CadencePrimary else CadenceOnSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }

        if (statusMessage != null) {
            Spacer(modifier = Modifier.height(10.dp))
            val feedbackColor = when {
                permissionDenied -> CadenceAmberGold
                progress.reminderEnabled -> CadenceEmerald
                else -> CadenceSecondary
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(feedbackColor.copy(alpha = 0.12f))
                    .border(1.dp, feedbackColor.copy(alpha = 0.35f), RoundedCornerShape(10.dp))
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = statusMessage.orEmpty(),
                    style = MaterialTheme.typography.bodySmall,
                    color = feedbackColor,
                    modifier = Modifier.weight(1f),
                )
                if (permissionDenied && !isPreviewMode) {
                    Spacer(modifier = Modifier.width(8.dp))
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(CadenceAmberGold.copy(alpha = 0.18f))
                            .border(
                                1.dp,
                                CadenceAmberGold.copy(alpha = 0.45f),
                                RoundedCornerShape(8.dp),
                            )
                            .clickable {
                                val intent = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
                                    putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
                                }
                                runCatching { context.startActivity(intent) }
                            }
                            .padding(horizontal = 8.dp, vertical = 5.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = "Open Settings",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = CadenceAmberGold,
                            maxLines = 1,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ReminderAdjustPill(
    label: String,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(CadenceSurfaceFloating)
            .border(1.dp, CadenceCardBorder, RoundedCornerShape(8.dp))
            .clickable { onClick() }
            .padding(horizontal = 8.dp, vertical = 6.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = CadenceOnSurfaceVariant,
            maxLines = 1,
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF0C0F17, heightDp = 1520)
@Composable
fun PathScreenPreview() {
    MusicTheoryMasterTheme {
        PathScreen()
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF0C0F17, heightDp = 1620)
@Composable
fun PathScreenMasteredPreview() {
    MusicTheoryMasterTheme {
        PathScreen(
            progress = UserProgress(
                bestRhythmAccuracy = 100,
                bestRhythmCombo = 5,
                completedTwoBarIds = RhythmDrillCatalog.twoBarChallenges.map { it.id }.toSet(),
            ),
        )
    }
}
