package au.curatedtech.musictheorymaster.ui.screens

import android.os.SystemClock
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.outlined.TouchApp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import au.curatedtech.musictheorymaster.model.PolyrhythmAccuracyResult
import au.curatedtech.musictheorymaster.model.PolyrhythmEngine
import au.curatedtech.musictheorymaster.model.PolyrhythmRatio
import au.curatedtech.musictheorymaster.ui.components.CadenceCard
import au.curatedtech.musictheorymaster.ui.components.CadenceTagChip
import au.curatedtech.musictheorymaster.ui.components.rememberCadenceHaptics
import au.curatedtech.musictheorymaster.ui.theme.CadenceAmberGold
import au.curatedtech.musictheorymaster.ui.theme.CadenceCardBorder
import au.curatedtech.musictheorymaster.ui.theme.CadenceEmerald
import au.curatedtech.musictheorymaster.ui.theme.CadenceOnPrimary
import au.curatedtech.musictheorymaster.ui.theme.CadenceOnSurface
import au.curatedtech.musictheorymaster.ui.theme.CadenceOnSurfaceVariant
import au.curatedtech.musictheorymaster.ui.theme.CadenceOutline
import au.curatedtech.musictheorymaster.ui.theme.CadencePrimary
import au.curatedtech.musictheorymaster.ui.theme.CadenceSecondary
import au.curatedtech.musictheorymaster.ui.theme.CadenceSurfaceContainerHigh
import au.curatedtech.musictheorymaster.ui.theme.CadenceSurfaceContainerLowest
import au.curatedtech.musictheorymaster.ui.theme.CadenceSurfaceFloating
import au.curatedtech.musictheorymaster.ui.theme.CadenceSurfaceRecessed
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlin.math.roundToInt

@Composable
fun PolyrhythmTrainerCard(
    backgroundStopSignal: Int = 0,
    onPlayPolyrhythmStep: (playHighVoice: Boolean, playLowVoice: Boolean) -> Unit = { _, _ -> },
    modifier: Modifier = Modifier,
) {
    val haptics = rememberCadenceHaptics()
    var ratio by remember { mutableStateOf(PolyrhythmRatio.ThreeAgainstTwo) }
    var bpm by remember { mutableIntStateOf(88) }
    var running by remember { mutableStateOf(false) }
    var muteTop by remember { mutableStateOf(false) }
    var muteBottom by remember { mutableStateOf(false) }
    var activeSlot by remember { mutableIntStateOf(-1) }

    var tapCycleStartMs by remember { mutableLongStateOf(0L) }
    val topTaps = remember { mutableStateListOf<Long>() }
    val bottomTaps = remember { mutableStateListOf<Long>() }
    var accuracyResult by remember { mutableStateOf<PolyrhythmAccuracyResult?>(null) }

    val lcmSlots = remember(ratio) { PolyrhythmEngine.lcmSlots(ratio) }
    val topHits = remember(ratio) { PolyrhythmEngine.topHitSlots(ratio) }
    val bottomHits = remember(ratio) { PolyrhythmEngine.bottomHitSlots(ratio) }
    val cycleDurationMs = remember(ratio, bpm) { PolyrhythmEngine.cycleDurationMs(ratio, bpm) }

    LaunchedEffect(backgroundStopSignal) {
        if (backgroundStopSignal > 0) {
            running = false
            activeSlot = -1
        }
    }

    LaunchedEffect(running, ratio, bpm, muteTop, muteBottom) {
        if (!running) {
            activeSlot = -1
            return@LaunchedEffect
        }
        val slotMs = PolyrhythmEngine.slotIntervalMs(ratio, bpm)
        var slot = 0
        while (isActive && running) {
            activeSlot = slot
            val fireTop = (slot in topHits) && !muteTop
            val fireBottom = (slot in bottomHits) && !muteBottom
            if (fireTop || fireBottom) {
                onPlayPolyrhythmStep(fireTop, fireBottom)
            }
            delay(slotMs)
            slot = (slot + 1) % lcmSlots
        }
    }

    CadenceCard(
        modifier = modifier,
        borderColor = if (running) CadencePrimary.copy(alpha = 0.55f) else CadenceSecondary.copy(alpha = 0.35f),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "Polyrhythm & Cross-Rhythm Trainer",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = CadenceOnSurface,
                modifier = Modifier.weight(1f),
            )
            CadenceTagChip(
                text = "${ratio.label} • ${bpm} BPM",
                accent = if (running) CadenceEmerald else CadencePrimary,
            )
        }

        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = ratio.mnemonic,
            style = MaterialTheme.typography.bodySmall,
            color = CadenceOnSurfaceVariant,
        )

        Spacer(modifier = Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            PolyrhythmRatio.entries.forEach { option ->
                val selected = option == ratio
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(9.dp))
                        .background(if (selected) CadencePrimary.copy(alpha = 0.2f) else CadenceSurfaceFloating)
                        .border(
                            1.dp,
                            if (selected) CadencePrimary else CadenceCardBorder,
                            RoundedCornerShape(9.dp),
                        )
                        .clickable {
                            haptics.keyTap()
                            ratio = option
                            activeSlot = -1
                            topTaps.clear()
                            bottomTaps.clear()
                            tapCycleStartMs = 0L
                            accuracyResult = null
                        }
                        .padding(vertical = 8.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = option.label,
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.SemiBold,
                        ),
                        color = if (selected) CadencePrimary else CadenceOnSurfaceVariant,
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))
        PolyrhythmGridCanvas(
            totalSlots = lcmSlots,
            topHits = topHits,
            bottomHits = bottomHits,
            activeSlot = activeSlot,
            muteTop = muteTop,
            muteBottom = muteBottom,
        )

        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(9.dp))
                    .background(if (muteTop) CadenceSurfaceRecessed else CadenceAmberGold.copy(alpha = 0.16f))
                    .border(
                        1.dp,
                        if (muteTop) CadenceCardBorder else CadenceAmberGold.copy(alpha = 0.55f),
                        RoundedCornerShape(9.dp),
                    )
                    .clickable {
                        haptics.keyTap()
                        muteTop = !muteTop
                    }
                    .padding(horizontal = 8.dp, vertical = 7.dp),
                contentAlignment = Alignment.Center,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    Icon(
                        imageVector = if (muteTop) Icons.AutoMirrored.Filled.VolumeOff else Icons.AutoMirrored.Filled.VolumeUp,
                        contentDescription = null,
                        tint = if (muteTop) CadenceOutline else CadenceAmberGold,
                        modifier = Modifier.size(14.dp),
                    )
                    Text(
                        text = if (muteTop) "Top ${ratio.topCount}: Muted" else "Top ${ratio.topCount}: On",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = if (muteTop) CadenceOnSurfaceVariant else CadenceAmberGold,
                        maxLines = 1,
                    )
                }
            }
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(9.dp))
                    .background(if (muteBottom) CadenceSurfaceRecessed else CadenceSecondary.copy(alpha = 0.16f))
                    .border(
                        1.dp,
                        if (muteBottom) CadenceCardBorder else CadenceSecondary.copy(alpha = 0.55f),
                        RoundedCornerShape(9.dp),
                    )
                    .clickable {
                        haptics.keyTap()
                        muteBottom = !muteBottom
                    }
                    .padding(horizontal = 8.dp, vertical = 7.dp),
                contentAlignment = Alignment.Center,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    Icon(
                        imageVector = if (muteBottom) Icons.AutoMirrored.Filled.VolumeOff else Icons.AutoMirrored.Filled.VolumeUp,
                        contentDescription = null,
                        tint = if (muteBottom) CadenceOutline else CadenceSecondary,
                        modifier = Modifier.size(14.dp),
                    )
                    Text(
                        text = if (muteBottom) "Bot ${ratio.bottomCount}: Muted" else "Bot ${ratio.bottomCount}: On",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = if (muteBottom) CadenceOnSurfaceVariant else CadenceSecondary,
                        maxLines = 1,
                    )
                }
            }
            Button(
                onClick = {
                    haptics.keyTap()
                    running = !running
                },
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (running) CadenceSecondary else CadencePrimary,
                    contentColor = CadenceOnPrimary,
                ),
            ) {
                Icon(
                    imageVector = if (running) Icons.Filled.Stop else Icons.Filled.PlayArrow,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = if (running) "Stop" else "Play",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                )
            }
        }

        Slider(
            value = bpm.toFloat(),
            onValueChange = { bpm = it.roundToInt().coerceIn(PolyrhythmEngine.MIN_BPM, PolyrhythmEngine.MAX_BPM) },
            valueRange = PolyrhythmEngine.MIN_BPM.toFloat()..PolyrhythmEngine.MAX_BPM.toFloat(),
            colors = SliderDefaults.colors(
                thumbColor = CadencePrimary,
                activeTrackColor = CadencePrimary,
                inactiveTrackColor = CadenceSurfaceContainerHigh,
            ),
        )

        // Dual Independent Hand Tap Pads
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            fun registerHandTap(isTopHand: Boolean) {
                val now = SystemClock.elapsedRealtime()
                if (tapCycleStartMs == 0L || (now - tapCycleStartMs) > (cycleDurationMs + 300L)) {
                    tapCycleStartMs = now
                    topTaps.clear()
                    bottomTaps.clear()
                }
                val offset = (now - tapCycleStartMs).coerceAtLeast(0L)
                if (isTopHand) {
                    topTaps.add(offset)
                } else {
                    bottomTaps.add(offset)
                }
                onPlayPolyrhythmStep(isTopHand, !isTopHand)
                if (topTaps.isNotEmpty() || bottomTaps.isNotEmpty()) {
                    accuracyResult = PolyrhythmEngine.evaluateDualTapAccuracy(
                        ratio = ratio,
                        cycleDurationMs = cycleDurationMs,
                        topTapOffsetsMs = topTaps.toList(),
                        bottomTapOffsetsMs = bottomTaps.toList(),
                    )
                }
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(11.dp))
                    .background(CadenceSecondary.copy(alpha = 0.16f))
                    .border(1.2.dp, CadenceSecondary.copy(alpha = 0.5f), RoundedCornerShape(11.dp))
                    .clickable {
                        haptics.tick()
                        registerHandTap(isTopHand = false)
                    }
                    .padding(vertical = 12.dp, horizontal = 8.dp),
                contentAlignment = Alignment.Center,
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Outlined.TouchApp, contentDescription = null, tint = CadenceSecondary, modifier = Modifier.size(16.dp))
                    Text(
                        text = "Left Hand (${ratio.bottomCount})",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = CadenceSecondary,
                    )
                }
            }
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(11.dp))
                    .background(CadenceAmberGold.copy(alpha = 0.16f))
                    .border(1.2.dp, CadenceAmberGold.copy(alpha = 0.5f), RoundedCornerShape(11.dp))
                    .clickable {
                        haptics.tick()
                        registerHandTap(isTopHand = true)
                    }
                    .padding(vertical = 12.dp, horizontal = 8.dp),
                contentAlignment = Alignment.Center,
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Outlined.TouchApp, contentDescription = null, tint = CadenceAmberGold, modifier = Modifier.size(16.dp))
                    Text(
                        text = "Right Hand (${ratio.topCount})",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = CadenceAmberGold,
                    )
                }
            }
        }

        accuracyResult?.let { res ->
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(9.dp))
                    .background(CadenceSurfaceRecessed)
                    .border(1.dp, CadenceCardBorder, RoundedCornerShape(9.dp))
                    .padding(horizontal = 10.dp, vertical = 7.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = res.feedback,
                    style = MaterialTheme.typography.labelSmall,
                    color = CadenceOnSurface,
                    modifier = Modifier.weight(1f),
                )
                Spacer(modifier = Modifier.width(8.dp))
                CadenceTagChip(
                    text = "${res.combinedAccuracyPercent}%",
                    accent = if (res.combinedAccuracyPercent >= 75) CadenceEmerald else CadenceAmberGold,
                )
            }
        }
    }
}

@Composable
private fun PolyrhythmGridCanvas(
    totalSlots: Int,
    topHits: Set<Int>,
    bottomHits: Set<Int>,
    activeSlot: Int,
    muteTop: Boolean,
    muteBottom: Boolean,
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(64.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(CadenceSurfaceContainerLowest)
            .border(1.dp, CadenceCardBorder, RoundedCornerShape(10.dp))
            .padding(horizontal = 8.dp, vertical = 6.dp),
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val safeTotal = totalSlots.coerceAtLeast(1)
            val gap = 3.dp.toPx()
            val cellW = ((size.width - gap * (safeTotal - 1)) / safeTotal).coerceAtLeast(4f)
            val rowH = (size.height - gap) / 2f

            for (slot in 0 until safeTotal) {
                val x = slot * (cellW + gap)
                val isCurrent = slot == activeSlot
                val isTopHit = slot in topHits
                val isBottomHit = slot in bottomHits

                val topColor = when {
                    isCurrent && isTopHit -> CadenceAmberGold
                    isCurrent -> CadencePrimary.copy(alpha = 0.25f)
                    isTopHit -> CadenceAmberGold.copy(alpha = if (muteTop) 0.22f else 0.55f)
                    else -> CadenceSurfaceContainerHigh.copy(alpha = 0.55f)
                }
                drawRoundRect(
                    color = topColor,
                    topLeft = Offset(x, 0f),
                    size = Size(cellW, rowH),
                    cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx()),
                )

                val bottomColor = when {
                    isCurrent && isBottomHit -> CadenceSecondary
                    isCurrent -> CadencePrimary.copy(alpha = 0.25f)
                    isBottomHit -> CadenceSecondary.copy(alpha = if (muteBottom) 0.22f else 0.55f)
                    else -> CadenceSurfaceContainerHigh.copy(alpha = 0.55f)
                }
                drawRoundRect(
                    color = bottomColor,
                    topLeft = Offset(x, rowH + gap),
                    size = Size(cellW, rowH),
                    cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx()),
                )
            }
        }
    }
}
