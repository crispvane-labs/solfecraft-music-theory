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
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import au.curatedtech.musictheorymaster.model.RhythmTile
import au.curatedtech.musictheorymaster.model.RhythmicDictationEngine
import au.curatedtech.musictheorymaster.model.RhythmicDictationEvaluation
import au.curatedtech.musictheorymaster.ui.components.CadenceCard
import au.curatedtech.musictheorymaster.ui.components.CadenceTagChip
import au.curatedtech.musictheorymaster.ui.components.rememberCadenceHaptics
import au.curatedtech.musictheorymaster.ui.theme.CadenceAmberGold
import au.curatedtech.musictheorymaster.ui.theme.CadenceCardBorder
import au.curatedtech.musictheorymaster.ui.theme.CadenceEmerald
import au.curatedtech.musictheorymaster.ui.theme.CadenceErrorVivid
import au.curatedtech.musictheorymaster.ui.theme.CadenceOnPrimary
import au.curatedtech.musictheorymaster.ui.theme.CadenceOnSurface
import au.curatedtech.musictheorymaster.ui.theme.CadenceOnSurfaceVariant
import au.curatedtech.musictheorymaster.ui.theme.CadencePrimary
import au.curatedtech.musictheorymaster.ui.theme.CadenceSecondary
import au.curatedtech.musictheorymaster.ui.theme.CadenceSelectedTint
import au.curatedtech.musictheorymaster.ui.theme.CadenceSurfaceFloating
import au.curatedtech.musictheorymaster.ui.theme.CadenceSurfaceRecessed

@Composable
fun RhythmicDictationSection(
    onPlayRhythmDictation: (List<Int>, Int, Int, Boolean, Int) -> Unit = { _, _, _, _, _ -> },
    onPlaySuccessChime: () -> Unit = {},
    onPlayErrorTone: () -> Unit = {},
    onRecordDictationResult: (Boolean, Int, String) -> Unit = { _, _, _ -> },
    modifier: Modifier = Modifier,
) {
    val haptics = rememberCadenceHaptics()
    var itemIdx by remember { mutableIntStateOf(0) }
    val item = RhythmicDictationEngine.items[itemIdx.coerceIn(0, RhythmicDictationEngine.items.lastIndex)]
    var enteredTiles by remember(item.id) { mutableStateOf<List<RhythmTile>>(emptyList()) }
    var evaluation by remember(item.id) { mutableStateOf<RhythmicDictationEvaluation?>(null) }

    val usedSteps = enteredTiles.sumOf { it.steps }
    val targetOnsets = remember(item.id) { RhythmicDictationEngine.tilesToOnsetSteps(item.targetTiles, item.totalSteps) }
    val enteredOnsets = remember(enteredTiles, item.id) {
        RhythmicDictationEngine.tilesToOnsetSteps(enteredTiles, item.totalSteps).toSet()
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        CadenceCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "RHYTHMIC DICTATION LAB",
                        style = MaterialTheme.typography.labelSmall.copy(
                            letterSpacing = 0.8.sp,
                            fontWeight = FontWeight.Bold,
                        ),
                        color = CadenceSecondary,
                    )
                    Text(
                        text = item.title,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = CadenceOnSurface,
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                CadenceTagChip(text = "${item.meterLabel} • ${item.bpm} BPM", accent = CadenceAmberGold)
            }

            Spacer(modifier = Modifier.height(10.dp))

            // 4x2 Groove Preset Selector
            RhythmicDictationEngine.items.chunked(4).forEachIndexed { rIdx, rowItems ->
                if (rIdx > 0) Spacer(modifier = Modifier.height(5.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    rowItems.forEach { entry ->
                        val active = entry.id == item.id
                        val entryIndex = RhythmicDictationEngine.items.indexOf(entry)
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (active) CadenceSelectedTint else CadenceSurfaceRecessed)
                                .border(1.dp, if (active) CadencePrimary else CadenceCardBorder, RoundedCornerShape(8.dp))
                                .clickable {
                                    haptics.keyTap()
                                    itemIdx = entryIndex
                                    val onsets = RhythmicDictationEngine.tilesToOnsetSteps(entry.targetTiles, entry.totalSteps)
                                    onPlayRhythmDictation(onsets, entry.totalSteps, entry.eighthStepMs, true, entry.pulseIntervalSteps)
                                }
                                .padding(vertical = 6.dp, horizontal = 4.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = "G${entryIndex + 1} (${entry.meterLabel})",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, fontSize = 10.5.sp),
                                color = if (active) CadencePrimary else CadenceOnSurfaceVariant,
                                maxLines = 1,
                                softWrap = false,
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Step Timeline Grid (each box = 1 eighth-note step)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                for (step in 0 until item.totalSteps) {
                    val isFilled = step < usedSteps
                    val isOnset = step in enteredOnsets
                    val isBeatStart = step % item.pulseIntervalSteps == 0
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(32.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(
                                when {
                                    isOnset -> CadencePrimary.copy(alpha = 0.25f)
                                    isFilled -> CadenceSecondary.copy(alpha = 0.14f)
                                    else -> CadenceSurfaceRecessed
                                },
                            )
                            .border(
                                width = if (isBeatStart) 1.5.dp else 1.dp,
                                color = if (isOnset) CadencePrimary else if (isBeatStart) CadenceAmberGold.copy(alpha = 0.6f) else CadenceCardBorder,
                                shape = RoundedCornerShape(6.dp),
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = when {
                                isOnset -> "●"
                                isFilled -> "–"
                                else -> ""
                            },
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = if (isOnset) CadencePrimary else CadenceSecondary,
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Filled: $usedSteps / ${item.totalSteps} eighth-note steps • Tiles: ${
                    if (enteredTiles.isEmpty()) "none" else enteredTiles.joinToString(" ") { it.symbol }
                }",
                style = MaterialTheme.typography.bodySmall,
                color = CadenceOnSurfaceVariant,
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Play Groove & Play With Pulse Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Button(
                    onClick = {
                        haptics.keyTap()
                        onPlayRhythmDictation(targetOnsets, item.totalSteps, item.eighthStepMs, false, item.pulseIntervalSteps)
                    },
                    modifier = Modifier.weight(1.2f),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = CadencePrimary, contentColor = CadenceOnPrimary),
                ) {
                    Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Play Groove", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), maxLines = 1, softWrap = false)
                }
                OutlinedButton(
                    onClick = {
                        haptics.keyTap()
                        onPlayRhythmDictation(targetOnsets, item.totalSteps, item.eighthStepMs, true, item.pulseIntervalSteps)
                    },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 10.dp),
                ) {
                    Text("With Pulse", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = CadenceSecondary, maxLines = 1, softWrap = false)
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // 3x2 Duration / Rest Palette
            RhythmTile.entries.chunked(3).forEachIndexed { rowIdx, tiles ->
                if (rowIdx > 0) Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    tiles.forEach { tile ->
                        val fits = usedSteps + tile.steps <= item.totalSteps
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(9.dp))
                                .background(CadenceSurfaceFloating)
                                .border(1.dp, if (fits) CadenceCardBorder else CadenceCardBorder.copy(alpha = 0.35f), RoundedCornerShape(9.dp))
                                .clickable(enabled = fits) {
                                    haptics.keyTap()
                                    enteredTiles = enteredTiles + tile
                                    evaluation = null
                                }
                                .padding(vertical = 7.dp, horizontal = 4.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Text(
                                text = tile.symbol,
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = if (fits) CadenceOnSurface else CadenceOnSurfaceVariant.copy(alpha = 0.4f),
                            )
                            Text(
                                text = tile.label,
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                color = if (fits) CadenceOnSurfaceVariant else CadenceOnSurfaceVariant.copy(alpha = 0.4f),
                                maxLines = 1,
                                softWrap = false,
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                OutlinedButton(
                    onClick = {
                        haptics.keyTap()
                        if (enteredTiles.isNotEmpty()) enteredTiles = enteredTiles.dropLast(1)
                        evaluation = null
                    },
                    enabled = enteredTiles.isNotEmpty(),
                    modifier = Modifier.weight(0.9f),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 4.dp, vertical = 9.dp),
                ) {
                    Icon(Icons.AutoMirrored.Filled.Backspace, contentDescription = "Undo", modifier = Modifier.size(15.dp))
                    Spacer(modifier = Modifier.width(3.dp))
                    Text("Undo", style = MaterialTheme.typography.labelSmall, maxLines = 1, softWrap = false)
                }
                OutlinedButton(
                    onClick = {
                        haptics.keyTap()
                        enteredTiles = emptyList()
                        evaluation = null
                    },
                    enabled = enteredTiles.isNotEmpty(),
                    modifier = Modifier.weight(0.8f),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 4.dp, vertical = 9.dp),
                ) {
                    Text("Clear", style = MaterialTheme.typography.labelSmall, maxLines = 1, softWrap = false)
                }
                Button(
                    onClick = {
                        val res = RhythmicDictationEngine.evaluate(item, enteredTiles)
                        evaluation = res
                        if (res.exactMatch) {
                            haptics.confirm()
                            onPlaySuccessChime()
                            onRecordDictationResult(true, 20, item.id)
                        } else {
                            haptics.reject()
                            onPlayErrorTone()
                            onRecordDictationResult(false, 0, item.id)
                        }
                    },
                    enabled = usedSteps == item.totalSteps,
                    modifier = Modifier.weight(1.3f),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 9.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = CadenceEmerald, contentColor = CadenceOnPrimary),
                ) {
                    Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(15.dp))
                    Spacer(modifier = Modifier.width(3.dp))
                    Text("Check Rhythm", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis)
                }
            }

            evaluation?.let { eval ->
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = if (eval.exactMatch) {
                        "Exact match! 100% rhythmic accuracy (+20 XP)"
                    } else {
                        "Score: ${eval.scorePercent}% (${eval.matchedOnsets}/${eval.totalTargetOnsets} onsets aligned) — target: ${item.targetTiles.joinToString(" ") { it.label }}"
                    },
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                    color = if (eval.exactMatch) CadenceEmerald else CadenceAmberGold,
                )
            }
        }
    }
}
