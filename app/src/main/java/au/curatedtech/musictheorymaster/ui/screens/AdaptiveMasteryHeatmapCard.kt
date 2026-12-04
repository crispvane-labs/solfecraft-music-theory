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
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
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
import au.curatedtech.musictheorymaster.data.AdaptiveMasteryEngine
import au.curatedtech.musictheorymaster.data.MasteryTier
import au.curatedtech.musictheorymaster.data.UserProgress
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
fun AdaptiveMasteryHeatmapCard(
    progress: UserProgress,
    onPlayAudio: (List<List<Int>>, Int) -> Unit = { _, _ -> },
    onPlaySuccessChime: () -> Unit = {},
    onPlayErrorTone: () -> Unit = {},
    onRecordXpBonus: (Int) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val haptics = rememberCadenceHaptics()
    val tiles = remember(progress) { AdaptiveMasteryEngine.computeMasteryTiles(progress) }
    val weakestTile = remember(tiles) {
        tiles.minWithOrNull(compareBy({ it.scorePercent }, { -it.dueWeakCount })) ?: tiles.first()
    }

    var quizActive by remember { mutableStateOf(false) }
    var mixSeed by remember { mutableLongStateOf(1L) }
    val mixQuestions = remember(progress, mixSeed) {
        AdaptiveMasteryEngine.buildSmartDailyMix(progress, questionCount = 10, seed = mixSeed)
    }
    var currentIdx by remember(mixSeed) { mutableIntStateOf(0) }
    var selectedOpt by remember(mixSeed, currentIdx) { mutableStateOf<Int?>(null) }
    var correctCount by remember(mixSeed) { mutableIntStateOf(0) }
    var finished by remember(mixSeed) { mutableStateOf(false) }

    CadenceCard(modifier = modifier) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "ADAPTIVE MASTERY HEATMAP",
                    style = MaterialTheme.typography.labelSmall.copy(
                        letterSpacing = 0.8.sp,
                        fontWeight = FontWeight.Bold,
                    ),
                    color = CadenceSecondary,
                )
                Text(
                    text = "8-Domain Skill Matrix & Smart Daily Mix",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = CadenceOnSurface,
                )
            }
            Spacer(modifier = Modifier.width(6.dp))
            CadenceTagChip(
                text = "Focus: ${weakestTile.domain.shortLabel}",
                accent = CadenceAmberGold,
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        // 4 x 2 Color-Blind-Safe Tier Grid
        tiles.chunked(4).forEachIndexed { rowIdx, rowTiles ->
            if (rowIdx > 0) Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                rowTiles.forEach { tile ->
                    val tierColor = when (tile.tier) {
                        MasteryTier.NeedsFocus -> CadenceErrorVivid
                        MasteryTier.Building -> CadenceAmberGold
                        MasteryTier.Strong -> CadenceSecondary
                        MasteryTier.Mastered -> CadenceEmerald
                    }
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(tierColor.copy(alpha = 0.12f))
                            .border(1.dp, tierColor.copy(alpha = 0.45f), RoundedCornerShape(10.dp))
                            .padding(horizontal = 6.dp, vertical = 7.dp),
                    ) {
                        Text(
                            text = tile.domain.shortLabel,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = CadenceOnSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = "${tile.scorePercent}% ${tile.tier.symbol}",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = tierColor,
                            maxLines = 1,
                        )
                        Text(
                            text = tile.tier.label,
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            color = CadenceOnSurfaceVariant,
                            maxLines = 1,
                            softWrap = false,
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        if (!quizActive) {
            Button(
                onClick = {
                    haptics.keyTap()
                    mixSeed += 1L
                    quizActive = true
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = CadencePrimary,
                    contentColor = CadenceOnPrimary,
                ),
            ) {
                Icon(Icons.Filled.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Start Smart 10Q Mix",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    maxLines = 1,
                    softWrap = false,
                )
            }
        } else if (finished) {
            val xpEarned = correctCount * 3
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(CadenceSurfaceRecessed)
                    .border(1.dp, CadenceEmerald.copy(alpha = 0.5f), RoundedCornerShape(10.dp))
                    .padding(12.dp),
            ) {
                Text(
                    text = "Smart 10Q Mix Complete: $correctCount/${mixQuestions.size} (+${xpEarned} XP)",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = CadenceEmerald,
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Button(
                        onClick = {
                            haptics.keyTap()
                            mixSeed += 1L
                        },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 9.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = CadencePrimary, contentColor = CadenceOnPrimary),
                    ) {
                        Text("New 10Q Mix", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), maxLines = 1, softWrap = false)
                    }
                    OutlinedButton(
                        onClick = {
                            haptics.keyTap()
                            quizActive = false
                        },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 9.dp),
                    ) {
                        Text("Close", style = MaterialTheme.typography.labelMedium, color = CadenceOnSurfaceVariant, maxLines = 1, softWrap = false)
                    }
                }
            }
        } else {
            val q = mixQuestions[currentIdx.coerceIn(0, mixQuestions.lastIndex)]
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(CadenceSurfaceRecessed)
                    .border(1.dp, CadenceCardBorder, RoundedCornerShape(12.dp))
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Q${currentIdx + 1}/${mixQuestions.size} • ${q.domain.fullLabel}",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = CadenceSecondary,
                    )
                    Text(
                        text = "$correctCount pts",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = CadenceEmerald,
                    )
                }

                Text(
                    text = q.prompt,
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = CadenceOnSurface,
                )

                if (q.audioChords.isNotEmpty()) {
                    OutlinedButton(
                        onClick = {
                            haptics.keyTap()
                            onPlayAudio(q.audioChords, 520)
                        },
                        shape = RoundedCornerShape(9.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                    ) {
                        Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = null, modifier = Modifier.size(15.dp), tint = CadenceSecondary)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Hear Audio", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = CadenceSecondary)
                    }
                }

                q.options.forEachIndexed { idx, optLabel ->
                    val chosen = selectedOpt == idx
                    val revealed = selectedOpt != null
                    val isAnswer = idx == q.correctIndex
                    val borderCol = when {
                        revealed && isAnswer -> CadenceEmerald
                        revealed && chosen && !isAnswer -> CadenceErrorVivid
                        chosen -> CadencePrimary
                        else -> CadenceCardBorder
                    }
                    val bgCol = when {
                        revealed && isAnswer -> CadenceEmerald.copy(alpha = 0.14f)
                        revealed && chosen && !isAnswer -> CadenceErrorVivid.copy(alpha = 0.14f)
                        chosen -> CadenceSelectedTint
                        else -> CadenceSurfaceFloating
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(9.dp))
                            .background(bgCol)
                            .border(1.dp, borderCol, RoundedCornerShape(9.dp))
                            .clickable(enabled = !revealed) {
                                selectedOpt = idx
                                if (isAnswer) {
                                    haptics.confirm()
                                    correctCount += 1
                                    onPlaySuccessChime()
                                } else {
                                    haptics.reject()
                                    onPlayErrorTone()
                                }
                            }
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                    ) {
                        Text(
                            text = optLabel,
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                            color = CadenceOnSurface,
                        )
                    }
                }

                if (selectedOpt != null) {
                    Text(
                        text = q.explanation,
                        style = MaterialTheme.typography.bodySmall,
                        color = if (selectedOpt == q.correctIndex) CadenceEmerald else CadenceAmberGold,
                    )
                    Button(
                        onClick = {
                            haptics.keyTap()
                            if (currentIdx + 1 >= mixQuestions.size) {
                                finished = true
                                if (correctCount > 0) {
                                    onRecordXpBonus(correctCount * 3)
                                }
                            } else {
                                currentIdx += 1
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(9.dp),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 9.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = CadencePrimary, contentColor = CadenceOnPrimary),
                    ) {
                        Text(
                            text = if (currentIdx + 1 >= mixQuestions.size) "Finish Mix" else "Next Question",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            maxLines = 1,
                            softWrap = false,
                        )
                    }
                }
            }
        }
    }
}
