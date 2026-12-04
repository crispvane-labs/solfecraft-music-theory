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
import au.curatedtech.musictheorymaster.model.ModulationLabEngine
import au.curatedtech.musictheorymaster.model.ModulationType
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

private enum class ModulationSubMode(val label: String) {
    Lab("Modulation Lab"),
    PreDom("Chromatic Pre-Dom"),
    Ear("Modulation Ear"),
}

@Composable
fun ModulationLabSection(
    onPlayProgression: (List<List<Int>>, Int) -> Unit = { _, _ -> },
    onPlaySuccessChime: () -> Unit = {},
    onPlayErrorTone: () -> Unit = {},
    onRecordXpBonus: (Int) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val haptics = rememberCadenceHaptics()
    var activeType by remember { mutableStateOf(ModulationType.PivotChord) }
    val filteredExamples = remember(activeType) {
        ModulationLabEngine.examples.filter { it.type == activeType }.ifEmpty { ModulationLabEngine.examples }
    }
    var exampleIdx by remember(activeType) { mutableIntStateOf(0) }
    val example = filteredExamples[exampleIdx.coerceIn(0, filteredExamples.lastIndex)]

    var fromKeyPc by remember { mutableIntStateOf(0) } // C
    var toKeyPc by remember { mutableIntStateOf(7) } // G
    val keyChoices = remember {
        listOf(0 to "C", 7 to "G", 2 to "D", 5 to "F", 10 to "B♭", 3 to "E♭")
    }
    val sharedPivots = remember(fromKeyPc, toKeyPc) {
        ModulationLabEngine.findSharedPivotChords(fromKeyPc, toKeyPc)
    }

    var quizIdx by remember { mutableIntStateOf(0) }
    var selectedOpt by remember(quizIdx) { mutableStateOf<Int?>(null) }
    val question = ModulationLabEngine.quizQuestions[quizIdx.coerceIn(0, ModulationLabEngine.quizQuestions.lastIndex)]
    var subMode by remember { mutableStateOf(ModulationSubMode.Lab) }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(CadenceSurfaceRecessed)
                .border(1.dp, CadenceCardBorder, RoundedCornerShape(10.dp))
                .padding(3.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            ModulationSubMode.entries.forEach { mode ->
                val sel = subMode == mode
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (sel) CadenceSelectedTint else CadenceSurfaceRecessed)
                        .border(1.dp, if (sel) CadenceSecondary else CadenceSurfaceRecessed, RoundedCornerShape(8.dp))
                        .clickable {
                            haptics.keyTap()
                            subMode = mode
                        }
                        .padding(horizontal = 3.dp, vertical = 8.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = mode.label,
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp, fontWeight = FontWeight.Bold),
                        color = if (sel) CadenceSecondary else CadenceOnSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }

        if (subMode == ModulationSubMode.PreDom) {
            ChromaticPreDominantSection(
                onPlayProgression = onPlayProgression,
                onPlaySuccessChime = onPlaySuccessChime,
                onPlayErrorTone = onPlayErrorTone,
                onRecordXpBonus = onRecordXpBonus,
            )
            return@Column
        }

        if (subMode == ModulationSubMode.Ear) {
            ModulationEarSection(
                onPlayProgression = onPlayProgression,
                onPlaySuccessChime = onPlaySuccessChime,
                onPlayErrorTone = onPlayErrorTone,
                onRecordXpBonus = onRecordXpBonus,
            )
            return@Column
        }

        CadenceCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "MODULATION & PIVOT-CHORD LAB",
                        style = MaterialTheme.typography.labelSmall.copy(
                            letterSpacing = 0.8.sp,
                            fontWeight = FontWeight.Bold,
                        ),
                        color = CadenceSecondary,
                    )
                    Text(
                        text = example.title,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = CadenceOnSurface,
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                CadenceTagChip(text = "${example.fromKey} → ${example.toKey}", accent = CadenceAmberGold)
            }

            Spacer(modifier = Modifier.height(10.dp))

            // 2x2 Type Grid
            ModulationType.entries.chunked(2).forEachIndexed { rowIdx, rowTypes ->
                if (rowIdx > 0) Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    rowTypes.forEach { t ->
                        val selected = t == activeType
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(9.dp))
                                .background(if (selected) CadenceSelectedTint else CadenceSurfaceRecessed)
                                .border(
                                    1.dp,
                                    if (selected) CadencePrimary else CadenceCardBorder,
                                    RoundedCornerShape(9.dp),
                                )
                                .clickable {
                                    haptics.keyTap()
                                    activeType = t
                                }
                                .padding(horizontal = 8.dp, vertical = 7.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = t.shortLabel,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = if (selected) CadencePrimary else CadenceOnSurfaceVariant,
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }

            if (filteredExamples.size > 1) {
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    filteredExamples.forEachIndexed { idx, ex ->
                        val active = idx == exampleIdx
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (active) CadenceSecondary.copy(alpha = 0.16f) else CadenceSurfaceFloating)
                                .border(1.dp, if (active) CadenceSecondary else CadenceCardBorder, RoundedCornerShape(8.dp))
                                .clickable {
                                    haptics.keyTap()
                                    exampleIdx = idx
                                    onPlayProgression(ModulationLabEngine.playbackChords(ex), 620)
                                }
                                .padding(horizontal = 6.dp, vertical = 6.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = "${ex.fromKey.substringBefore(" ")} → ${ex.toKey.substringBefore(" ")}",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = if (active) CadenceSecondary else CadenceOnSurfaceVariant,
                                maxLines = 1,
                                softWrap = false,
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Dual-Key Pivot Strip
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                example.steps.forEach { step ->
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (step.isPivot) CadenceAmberGold.copy(alpha = 0.16f) else CadenceSurfaceRecessed)
                            .border(
                                1.dp,
                                if (step.isPivot) CadenceAmberGold else CadenceCardBorder,
                                RoundedCornerShape(10.dp),
                            )
                            .padding(horizontal = 4.dp, vertical = 7.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text(
                            text = step.romanOldKey,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = CadenceSecondary,
                            maxLines = 1,
                        )
                        Text(
                            text = step.chordSymbol,
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = CadenceOnSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = step.romanNewKey ?: "—",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = if (step.isPivot) CadenceAmberGold else CadencePrimary,
                            maxLines = 1,
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = example.pivotExplanation,
                style = MaterialTheme.typography.bodySmall,
                color = CadenceOnSurfaceVariant,
            )

            Spacer(modifier = Modifier.height(10.dp))
            Button(
                onClick = {
                    haptics.keyTap()
                    onPlayProgression(ModulationLabEngine.playbackChords(example), 640)
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                colors = ButtonDefaults.buttonColors(containerColor = CadencePrimary, contentColor = CadenceOnPrimary),
            ) {
                Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Hear Modulation",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    maxLines = 1,
                    softWrap = false,
                )
            }
        }

        // Shared Pivot Calculator Card
        CadenceCard {
            Text(
                text = "SHARED PIVOT FINDER (MAJOR KEYS)",
                style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.7.sp, fontWeight = FontWeight.Bold),
                color = CadenceEmerald,
            )
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("From:", style = MaterialTheme.typography.labelSmall, color = CadenceOnSurfaceVariant)
                keyChoices.forEach { (pc, name) ->
                    val active = fromKeyPc == pc
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(7.dp))
                            .background(if (active) CadenceSelectedTint else CadenceSurfaceRecessed)
                            .border(1.dp, if (active) CadencePrimary else CadenceCardBorder, RoundedCornerShape(7.dp))
                            .clickable {
                                haptics.keyTap()
                                fromKeyPc = pc
                            }
                            .padding(vertical = 5.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(name, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = if (active) CadencePrimary else CadenceOnSurface)
                    }
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("To:  ", style = MaterialTheme.typography.labelSmall, color = CadenceOnSurfaceVariant)
                keyChoices.forEach { (pc, name) ->
                    val active = toKeyPc == pc
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(7.dp))
                            .background(if (active) CadenceEmerald.copy(alpha = 0.16f) else CadenceSurfaceRecessed)
                            .border(1.dp, if (active) CadenceEmerald else CadenceCardBorder, RoundedCornerShape(7.dp))
                            .clickable {
                                haptics.keyTap()
                                toKeyPc = pc
                            }
                            .padding(vertical = 5.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(name, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = if (active) CadenceEmerald else CadenceOnSurface)
                    }
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = if (fromKeyPc == toKeyPc) {
                    "Pick two distinct keys above to list all shared diatonic pivot chords."
                } else if (sharedPivots.isEmpty()) {
                    "0 diatonic shared triads — use a Common-Tone or Chromatic Mediant modulation."
                } else {
                    "Shared Pivots: ${sharedPivots.joinToString("  •  ")}"
                },
                style = MaterialTheme.typography.bodySmall,
                color = if (sharedPivots.isEmpty() || fromKeyPc == toKeyPc) CadenceAmberGold else CadenceEmerald,
            )
        }

        // Modulation Quiz Card
        CadenceCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "MODULATION QUIZ (${quizIdx + 1}/${ModulationLabEngine.quizQuestions.size})",
                    style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.7.sp, fontWeight = FontWeight.Bold),
                    color = CadenceSecondary,
                )
                OutlinedButton(
                    onClick = {
                        haptics.keyTap()
                        onPlayProgression(question.audioChords, 560)
                    },
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                ) {
                    Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = null, modifier = Modifier.size(14.dp), tint = CadenceSecondary)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Hear Example", style = MaterialTheme.typography.labelSmall, color = CadenceSecondary)
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = question.prompt,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                color = CadenceOnSurface,
            )
            Spacer(modifier = Modifier.height(8.dp))
            question.options.forEachIndexed { idx, opt ->
                val chosen = selectedOpt == idx
                val revealed = selectedOpt != null
                val isCorrect = idx == question.correctIndex
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 3.dp)
                        .clip(RoundedCornerShape(9.dp))
                        .background(
                            when {
                                revealed && isCorrect -> CadenceEmerald.copy(alpha = 0.14f)
                                revealed && chosen -> CadenceErrorVivid.copy(alpha = 0.14f)
                                else -> CadenceSurfaceFloating
                            },
                        )
                        .border(
                            1.dp,
                            when {
                                revealed && isCorrect -> CadenceEmerald
                                revealed && chosen -> CadenceErrorVivid
                                else -> CadenceCardBorder
                            },
                            RoundedCornerShape(9.dp),
                        )
                        .clickable(enabled = !revealed) {
                            selectedOpt = idx
                            if (isCorrect) {
                                haptics.confirm()
                                onPlaySuccessChime()
                                onRecordXpBonus(15)
                            } else {
                                haptics.reject()
                                onPlayErrorTone()
                            }
                        }
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                ) {
                    Text(opt, style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold), color = CadenceOnSurface)
                }
            }
            if (selectedOpt != null) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = question.explanation,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (selectedOpt == question.correctIndex) CadenceEmerald else CadenceAmberGold,
                )
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedButton(
                    onClick = {
                        haptics.keyTap()
                        quizIdx = (quizIdx + 1) % ModulationLabEngine.quizQuestions.size
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(9.dp),
                ) {
                    Text("Next Modulation Question", style = MaterialTheme.typography.labelMedium, color = CadencePrimary)
                }
            }
        }
    }
}
