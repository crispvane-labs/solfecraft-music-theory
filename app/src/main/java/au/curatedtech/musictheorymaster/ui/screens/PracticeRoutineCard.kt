package au.curatedtech.musictheorymaster.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import au.curatedtech.musictheorymaster.data.PracticeRoutineCatalog
import au.curatedtech.musictheorymaster.data.RoutineTargetScreen
import au.curatedtech.musictheorymaster.ui.components.CadenceCard
import au.curatedtech.musictheorymaster.ui.components.CadenceTagChip
import au.curatedtech.musictheorymaster.ui.components.rememberCadenceHaptics
import au.curatedtech.musictheorymaster.ui.theme.CadenceAmberGold
import au.curatedtech.musictheorymaster.ui.theme.CadenceCardBorder
import au.curatedtech.musictheorymaster.ui.theme.CadenceCardSurface
import au.curatedtech.musictheorymaster.ui.theme.CadenceEmerald
import au.curatedtech.musictheorymaster.ui.theme.CadenceHeroEnd
import au.curatedtech.musictheorymaster.ui.theme.CadenceHeroStart
import au.curatedtech.musictheorymaster.ui.theme.CadenceOnPrimary
import au.curatedtech.musictheorymaster.ui.theme.CadenceOnSurface
import au.curatedtech.musictheorymaster.ui.theme.CadenceOnSurfaceVariant
import au.curatedtech.musictheorymaster.ui.theme.CadenceOutline
import au.curatedtech.musictheorymaster.ui.theme.CadencePrimary
import au.curatedtech.musictheorymaster.ui.theme.CadenceSecondary
import au.curatedtech.musictheorymaster.ui.theme.CadenceSelectedTint
import au.curatedtech.musictheorymaster.ui.theme.CadenceSurfaceFloating
import au.curatedtech.musictheorymaster.ui.theme.CadenceSurfaceRecessed
import au.curatedtech.musictheorymaster.ui.theme.JetBrainsMonoFontFamily
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive

@Composable
fun PracticeRoutineCard(
    backgroundStopSignal: Int = 0,
    onPlayBlockChime: () -> Unit = {},
    onLaunchRoutineTarget: (RoutineTargetScreen) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val haptics = rememberCadenceHaptics()
    var selectedRoutineId by remember { mutableStateOf(PracticeRoutineCatalog.QuickWarmup5Min.id) }
    val routine = PracticeRoutineCatalog.byId(selectedRoutineId)
    var activeBlockIdx by remember { mutableIntStateOf(0) }
    val currentBlock = routine.blocks[activeBlockIdx.coerceIn(0, routine.blocks.lastIndex)]
    var remainingSeconds by remember { mutableIntStateOf(routine.blocks.first().durationSeconds) }
    var isRunning by remember { mutableStateOf(false) }
    var routineComplete by remember { mutableStateOf(false) }

    LaunchedEffect(backgroundStopSignal) {
        if (backgroundStopSignal > 0) {
            isRunning = false
        }
    }

    LaunchedEffect(isRunning, activeBlockIdx, selectedRoutineId) {
        while (isActive && isRunning) {
            delay(1_000L)
            if (!isRunning) break
            if (remainingSeconds > 1) {
                remainingSeconds -= 1
            } else {
                onPlayBlockChime()
                if (activeBlockIdx < routine.blocks.lastIndex) {
                    val nextIdx = activeBlockIdx + 1
                    activeBlockIdx = nextIdx
                    remainingSeconds = routine.blocks[nextIdx].durationSeconds
                } else {
                    remainingSeconds = 0
                    isRunning = false
                    routineComplete = true
                }
            }
        }
    }

    val totalBlockSecs = currentBlock.durationSeconds.coerceAtLeast(1)
    val blockElapsedFraction = ((totalBlockSecs - remainingSeconds).toFloat() / totalBlockSecs.toFloat())
        .coerceIn(0f, 1f)

    CadenceCard(
        modifier = modifier,
        borderColor = CadenceSecondary.copy(alpha = 0.28f),
        backgroundBrush = Brush.linearGradient(listOf(CadenceHeroStart, CadenceCardSurface, CadenceHeroEnd)),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "Guided Practice Routine",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = CadenceOnSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            Spacer(modifier = Modifier.width(8.dp))
            CadenceTagChip(
                text = routine.totalMinutesLabel,
                accent = if (routineComplete) CadenceEmerald else CadenceSecondary,
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = routine.subtitle,
            style = MaterialTheme.typography.bodySmall,
            color = CadenceOnSurfaceVariant,
        )

        Spacer(modifier = Modifier.height(10.dp))

        // Routine duration selector (5 min / 10 min / 15 min)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(CadenceSurfaceRecessed)
                .border(1.dp, CadenceCardBorder, RoundedCornerShape(10.dp))
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            PracticeRoutineCatalog.allRoutines.forEach { preset ->
                val selected = preset.id == routine.id
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (selected) CadenceSelectedTint else CadenceSurfaceRecessed)
                        .border(
                            1.dp,
                            if (selected) CadencePrimary else CadenceCardBorder,
                            RoundedCornerShape(8.dp),
                        )
                        .clickable {
                            haptics.keyTap()
                            isRunning = false
                            selectedRoutineId = preset.id
                            activeBlockIdx = 0
                            remainingSeconds = preset.blocks.first().durationSeconds
                            routineComplete = false
                        }
                        .padding(vertical = 8.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = preset.badge,
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = if (selected) CadencePrimary else CadenceOnSurfaceVariant,
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Active block display + countdown timer
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(CadenceSurfaceFloating)
                .border(1.dp, CadenceCardBorder, RoundedCornerShape(12.dp))
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (routineComplete) {
                            "SESSION COMPLETE"
                        } else {
                            "BLOCK ${activeBlockIdx + 1} OF ${routine.blocks.size}"
                        },
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = if (routineComplete) CadenceEmerald else CadenceAmberGold,
                    )
                    Text(
                        text = currentBlock.title,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = CadenceOnSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Text(
                    text = PracticeRoutineCatalog.formatTimerMmSs(remainingSeconds),
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                    ),
                    color = if (isRunning) CadenceSecondary else CadenceOnSurface,
                    modifier = Modifier.semantics {
                        contentDescription = "Routine timer ${PracticeRoutineCatalog.formatTimerMmSs(remainingSeconds)}"
                    },
                )
            }
            Text(
                text = currentBlock.focusTip,
                style = MaterialTheme.typography.bodySmall,
                color = CadenceOnSurfaceVariant,
            )
            LinearProgressIndicator(
                progress = { if (routineComplete) 1f else blockElapsedFraction },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp)),
                color = if (routineComplete) CadenceEmerald else CadenceSecondary,
                trackColor = CadenceSurfaceRecessed,
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Button(
                    onClick = {
                        haptics.keyTap()
                        if (routineComplete) {
                            activeBlockIdx = 0
                            remainingSeconds = routine.blocks.first().durationSeconds
                            routineComplete = false
                            isRunning = true
                        } else {
                            isRunning = !isRunning
                        }
                    },
                    modifier = Modifier.weight(1.2f),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isRunning) CadenceAmberGold else CadencePrimary,
                        contentColor = CadenceOnPrimary,
                    ),
                ) {
                    Icon(
                        imageVector = if (isRunning) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = when {
                            routineComplete -> "Restart"
                            isRunning -> "Pause"
                            else -> "Start Timer"
                        },
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        maxLines = 1,
                    )
                }
                OutlinedButton(
                    onClick = {
                        haptics.keyTap()
                        if (activeBlockIdx < routine.blocks.lastIndex) {
                            activeBlockIdx += 1
                            remainingSeconds = routine.blocks[activeBlockIdx].durationSeconds
                            routineComplete = false
                        } else {
                            isRunning = false
                            remainingSeconds = 0
                            routineComplete = true
                        }
                    },
                    modifier = Modifier.weight(0.9f),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                ) {
                    Icon(Icons.Filled.SkipNext, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(3.dp))
                    Text("Next Block", style = MaterialTheme.typography.labelSmall, maxLines = 1)
                }
                OutlinedButton(
                    onClick = {
                        haptics.keyTap()
                        isRunning = false
                        activeBlockIdx = 0
                        remainingSeconds = routine.blocks.first().durationSeconds
                        routineComplete = false
                    },
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                    modifier = Modifier.semantics { contentDescription = "Reset routine timer" },
                ) {
                    Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                }
            }
            OutlinedButton(
                onClick = {
                    haptics.keyTap()
                    onLaunchRoutineTarget(currentBlock.target)
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
            ) {
                if (routineComplete) {
                    Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = CadenceEmerald, modifier = Modifier.size(16.dp))
                } else {
                    Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = null, tint = CadenceSecondary, modifier = Modifier.size(16.dp))
                }
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Open Activity: ${currentBlock.title}",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = CadenceSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}
