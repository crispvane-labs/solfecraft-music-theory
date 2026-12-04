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
import au.curatedtech.musictheorymaster.model.WorldScalesEngine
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
fun WorldScalesCard(
    concertA4Hz: Int = 440,
    onPlayScaleFormula: (List<Int>) -> Unit = {},
    onPlayFrequencies: (List<Double>, Boolean) -> Unit = { _, _ -> },
    onPlaySuccessChime: () -> Unit = {},
    onPlayErrorTone: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val haptics = rememberCadenceHaptics()
    var rootIdx by remember { mutableIntStateOf(0) }
    val (rootLabel, rootMidi) = WorldScalesEngine.rootOptions[rootIdx.coerceIn(0, WorldScalesEngine.rootOptions.lastIndex)]
    var scaleIdx by remember { mutableIntStateOf(0) }
    val selectedScale = WorldScalesEngine.catalog[scaleIdx.coerceIn(0, WorldScalesEngine.catalog.lastIndex)]

    val pitchNames = remember(rootMidi, selectedScale) {
        WorldScalesEngine.scalePitchNames(rootMidi, selectedScale)
    }

    var quizIdx by remember { mutableIntStateOf(0) }
    var selectedOpt by remember(quizIdx) { mutableStateOf<Int?>(null) }
    val question = WorldScalesEngine.quizQuestions[quizIdx.coerceIn(0, WorldScalesEngine.quizQuestions.lastIndex)]
    var worldSubTab by remember { mutableIntStateOf(0) }

    CadenceCard(modifier = modifier) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            listOf("World Scales", "Maqam & Ajnas").forEachIndexed { idx, label ->
                val sel = worldSubTab == idx
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (sel) CadenceSelectedTint else CadenceSurfaceFloating)
                        .border(1.dp, if (sel) CadencePrimary else CadenceCardBorder, RoundedCornerShape(10.dp))
                        .clickable {
                            haptics.keyTap()
                            worldSubTab = idx
                        }
                        .padding(horizontal = 8.dp, vertical = 8.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.5.sp, fontWeight = FontWeight.Bold),
                        color = if (sel) CadencePrimary else CadenceOnSurfaceVariant,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        if (worldSubTab == 1) {
            ArabicMaqamSection(
                concertA4Hz = concertA4Hz,
                onPlayFrequencies = onPlayFrequencies,
                onPlaySuccessChime = onPlaySuccessChime,
                onPlayErrorTone = onPlayErrorTone,
            )
            return@CadenceCard
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "WORLD SCALES & GLOBAL MODE ATLAS",
                    style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.7.sp, fontWeight = FontWeight.Bold),
                    color = CadenceSecondary,
                )
                Text(
                    text = "${selectedScale.name} (Root $rootLabel)",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = CadenceOnSurface,
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            CadenceTagChip(text = selectedScale.region, accent = CadenceAmberGold)
        }

        Spacer(modifier = Modifier.height(8.dp))

        // 6 Root Note Chips in one Row (C4..A4 avoids bare "C" collisions)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            WorldScalesEngine.rootOptions.forEachIndexed { idx, (lbl, _) ->
                val active = idx == rootIdx
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (active) CadenceSelectedTint else CadenceSurfaceFloating)
                        .border(1.dp, if (active) CadencePrimary else CadenceCardBorder, RoundedCornerShape(8.dp))
                        .clickable {
                            haptics.keyTap()
                            rootIdx = idx
                        }
                        .padding(vertical = 6.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(lbl, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = if (active) CadencePrimary else CadenceOnSurfaceVariant)
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // 5 x 2 Global Scale Grid
        WorldScalesEngine.catalog.chunked(2).forEachIndexed { rIdx, rowScales ->
            if (rIdx > 0) Spacer(modifier = Modifier.height(5.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                rowScales.forEach { entry ->
                    val active = entry.id == selectedScale.id
                    val entryIndex = WorldScalesEngine.catalog.indexOf(entry)
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(9.dp))
                            .background(if (active) CadenceSelectedTint else CadenceSurfaceRecessed)
                            .border(1.dp, if (active) CadencePrimary else CadenceCardBorder, RoundedCornerShape(9.dp))
                            .clickable {
                                haptics.keyTap()
                                scaleIdx = entryIndex
                            }
                            .padding(horizontal = 8.dp, vertical = 6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text(
                            text = entry.shortName,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = if (active) CadencePrimary else CadenceOnSurface,
                            maxLines = 1,
                            softWrap = false,
                        )
                        Text(
                            text = entry.region,
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp),
                            color = CadenceOnSurfaceVariant,
                            maxLines = 1,
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Step Formula & Pitches Card
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(CadenceSurfaceFloating)
                .border(1.dp, CadenceCardBorder, RoundedCornerShape(10.dp))
                .padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp),
        ) {
            Text(
                text = "Steps: ${selectedScale.stepFormula}",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = CadenceSecondary,
            )
            Text(
                text = "Notes: ${pitchNames.joinToString(" – ")}",
                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                color = CadenceEmerald,
            )
            Text(
                text = selectedScale.characterNote,
                style = MaterialTheme.typography.bodySmall,
                color = CadenceOnSurfaceVariant,
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Button(
                onClick = {
                    haptics.keyTap()
                    val rootedOffsets = WorldScalesEngine.scaleMidis(rootMidi, selectedScale).map { it - 60 }
                    onPlayScaleFormula(rootedOffsets)
                },
                modifier = Modifier.weight(1.1f),
                shape = RoundedCornerShape(10.dp),
                contentPadding = PaddingValues(horizontal = 6.dp, vertical = 10.dp),
                colors = ButtonDefaults.buttonColors(containerColor = CadencePrimary, contentColor = CadenceOnPrimary),
            ) {
                Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Hear World Scale", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), maxLines = 1, softWrap = false)
            }
            OutlinedButton(
                onClick = {
                    haptics.keyTap()
                    val freqs = WorldScalesEngine.droneAndScaleFrequenciesHz(
                        rootMidi = rootMidi,
                        scale = selectedScale,
                        concertA4Hz = concertA4Hz.toDouble(),
                    )
                    onPlayFrequencies(freqs, true)
                },
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(10.dp),
                contentPadding = PaddingValues(horizontal = 6.dp, vertical = 10.dp),
            ) {
                Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = null, modifier = Modifier.size(15.dp), tint = CadenceSecondary)
                Spacer(modifier = Modifier.width(4.dp))
                Text("Hear With Drone", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = CadenceSecondary, maxLines = 1, softWrap = false)
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Compact 6Q World Scale Quiz
        Text(
            text = "WORLD SCALE QUIZ (${quizIdx + 1}/${WorldScalesEngine.quizQuestions.size})",
            style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.7.sp, fontWeight = FontWeight.Bold),
            color = CadenceSecondary,
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = question.prompt,
            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
            color = CadenceOnSurface,
        )
        Spacer(modifier = Modifier.height(6.dp))
        Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
            question.options.forEachIndexed { idx, opt ->
                val picked = selectedOpt == idx
                val revealed = selectedOpt != null
                val right = idx == question.correctIndex
                val borderCol = when {
                    revealed && right -> CadenceEmerald
                    revealed && picked && !right -> CadenceErrorVivid
                    else -> CadenceCardBorder
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(9.dp))
                        .background(CadenceSurfaceRecessed)
                        .border(1.dp, borderCol, RoundedCornerShape(9.dp))
                        .clickable(enabled = selectedOpt == null) {
                            selectedOpt = idx
                            if (right) {
                                haptics.confirm()
                                onPlaySuccessChime()
                            } else {
                                haptics.reject()
                                onPlayErrorTone()
                            }
                        }
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                ) {
                    Text(opt, style = MaterialTheme.typography.bodySmall, color = CadenceOnSurface)
                }
            }
        }
        selectedOpt?.let { picked ->
            Spacer(modifier = Modifier.height(6.dp))
            val ok = picked == question.correctIndex
            Text(
                text = (if (ok) "Correct: " else "Explanation: ") + question.explanation,
                style = MaterialTheme.typography.bodySmall,
                color = if (ok) CadenceEmerald else CadenceAmberGold,
            )
            Spacer(modifier = Modifier.height(6.dp))
            OutlinedButton(
                onClick = {
                    haptics.keyTap()
                    quizIdx = (quizIdx + 1) % WorldScalesEngine.quizQuestions.size
                    selectedOpt = null
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(9.dp),
            ) {
                Text("Next Scale Question", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = CadenceSecondary)
            }
        }
    }
}
