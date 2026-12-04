package au.curatedtech.musictheorymaster.ui.screens

import androidx.activity.compose.LocalActivityResultRegistryOwner
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AudioFile
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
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
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import au.curatedtech.musictheorymaster.audio.ExpressiveNoteEvent
import au.curatedtech.musictheorymaster.model.AsymmetricGrooveEngine
import au.curatedtech.musictheorymaster.model.AsymmetricGroovePreset
import au.curatedtech.musictheorymaster.model.GrooveVoiceRole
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
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun AsymmetricGrooveSection(
    onPlayExpressiveDemo: (List<ExpressiveNoteEvent>) -> Unit = {},
    onPlaySuccessChime: () -> Unit = {},
    onPlayErrorTone: () -> Unit = {},
    onRecordXpBonus: (Int) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val haptics = rememberCadenceHaptics()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val isInspection = LocalInspectionMode.current
    val hasRegistryOwner = LocalActivityResultRegistryOwner.current != null

    var selectedPreset by remember { mutableStateOf(AsymmetricGroovePreset.BalkanRachenitsa) }
    var bpm by remember(selectedPreset) { mutableIntStateOf(selectedPreset.defaultBpm) }
    var pattern by remember(selectedPreset) {
        mutableStateOf(AsymmetricGrooveEngine.buildPattern(selectedPreset, selectedPreset.defaultBpm))
    }
    var exportStatus by remember { mutableStateOf<String?>(null) }
    var exportError by remember { mutableStateOf(false) }

    var quizIdx by remember { mutableIntStateOf(0) }
    var selectedQuizOption by remember(quizIdx) { mutableStateOf<Int?>(null) }
    var quizVerified by remember(quizIdx) { mutableStateOf<Boolean?>(null) }
    var grooveSubMode by remember { mutableIntStateOf(0) }

    val midiLauncher = if (!isInspection && hasRegistryOwner) {
        rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("audio/midi")) { uri ->
            if (uri != null) {
                val snap = pattern.copy(bpm = bpm)
                scope.launch {
                    val outcome = withContext(Dispatchers.IO) {
                        runCatching {
                            val bytes = AsymmetricGrooveEngine.exportMidi(snap)
                            context.contentResolver.openOutputStream(uri)?.use { it.write(bytes) }
                                ?: error("Unable to open destination MIDI file.")
                            bytes.size
                        }
                    }
                    exportError = outcome.isFailure
                    exportStatus = if (outcome.isSuccess) {
                        "Exported ${snap.preset.label} .mid (${outcome.getOrThrow()} B)."
                    } else {
                        outcome.exceptionOrNull()?.message ?: "MIDI export failed."
                    }
                }
            }
        }
    } else {
        null
    }

    val livePattern = remember(pattern, bpm) { pattern.copy(bpm = bpm) }
    val activeQuiz = AsymmetricGrooveEngine.quizQuestions[
        quizIdx % AsymmetricGrooveEngine.quizQuestions.size,
    ]

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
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
                listOf(0 to "Asymmetric Grooves", 1 to "Euclidean Rings").forEach { (idx, label) ->
                    val sel = grooveSubMode == idx
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (sel) CadenceSelectedTint else CadenceSurfaceRecessed)
                            .border(1.dp, if (sel) CadenceEmerald else CadenceSurfaceRecessed, RoundedCornerShape(8.dp))
                            .clickable {
                                haptics.keyTap()
                                grooveSubMode = idx
                            }
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = if (sel) CadenceEmerald else CadenceOnSurfaceVariant,
                            maxLines = 1,
                        )
                    }
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                listOf(2 to "Swing & Tuplets", 3 to "Polymeter").forEach { (idx, label) ->
                    val sel = grooveSubMode == idx
                    val tint = if (idx == 2) CadenceAmberGold else CadenceSecondary
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (sel) CadenceSelectedTint else CadenceSurfaceRecessed)
                            .border(1.dp, if (sel) tint else CadenceSurfaceRecessed, RoundedCornerShape(8.dp))
                            .clickable {
                                haptics.keyTap()
                                grooveSubMode = idx
                            }
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = if (sel) tint else CadenceOnSurfaceVariant,
                            maxLines = 1,
                        )
                    }
                }
            }
        }

        if (grooveSubMode == 1) {
            EuclideanRhythmSection(
                onPlayExpressiveDemo = onPlayExpressiveDemo,
                onPlaySuccessChime = onPlaySuccessChime,
                onPlayErrorTone = onPlayErrorTone,
                onRecordXpBonus = onRecordXpBonus,
            )
            return@Column
        }

        if (grooveSubMode == 2) {
            TupletSwingSection(
                onPlayExpressiveDemo = onPlayExpressiveDemo,
                onPlaySuccessChime = onPlaySuccessChime,
                onPlayErrorTone = onPlayErrorTone,
                onRecordXpBonus = onRecordXpBonus,
            )
            return@Column
        }

        if (grooveSubMode == 3) {
            PolymeterPhaseSection(
                onPlayExpressiveDemo = onPlayExpressiveDemo,
                onPlaySuccessChime = onPlaySuccessChime,
                onPlayErrorTone = onPlayErrorTone,
                onRecordXpBonus = onRecordXpBonus,
            )
            return@Column
        }

        // 1. Header & Preset Picker
        CadenceCard(borderColor = CadenceEmerald.copy(alpha = 0.35f)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "ASYMMETRIC METER & GROOVE SEQUENCER",
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = CadenceEmerald,
                        letterSpacing = 0.8.sp,
                        fontWeight = FontWeight.Bold,
                    ),
                    modifier = Modifier.weight(1f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(modifier = Modifier.width(6.dp))
                CadenceTagChip(text = "${selectedPreset.meterText} • ${selectedPreset.groupingText}", accent = CadenceAmberGold)
            }

            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = selectedPreset.label,
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = CadenceOnSurface,
            )
            Text(
                text = selectedPreset.culturalOrigin,
                style = MaterialTheme.typography.bodySmall,
                color = CadenceOnSurfaceVariant,
            )

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                AsymmetricGroovePreset.entries.forEach { presetOption ->
                    val selected = presetOption == selectedPreset
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (selected) CadenceSelectedTint else CadenceSurfaceRecessed)
                            .border(
                                1.dp,
                                if (selected) CadencePrimary else CadenceCardBorder,
                                RoundedCornerShape(8.dp),
                            )
                            .clickable {
                                haptics.keyTap()
                                selectedPreset = presetOption
                            }
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                    ) {
                        Text(
                            text = presetOption.label,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            ),
                            color = if (selected) CadencePrimary else CadenceOnSurfaceVariant,
                            maxLines = 1,
                        )
                    }
                }
            }
        }

        // 2. Interactive Grouped Step Sequencer & BPM Card
        CadenceCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Step Matrix (Tap Step to Cycle Role)",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = CadenceOnSurface,
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(CadenceSurfaceFloating)
                            .border(1.dp, CadenceCardBorder, RoundedCornerShape(6.dp))
                            .clickable {
                                haptics.keyTap()
                                bpm = (bpm - 10).coerceIn(AsymmetricGrooveEngine.MIN_BPM, AsymmetricGrooveEngine.MAX_BPM)
                            }
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                    ) {
                        Text("-10", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = CadenceOnSurface)
                    }
                    Text(
                        text = "$bpm BPM",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = CadenceAmberGold,
                    )
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(CadenceSurfaceFloating)
                            .border(1.dp, CadenceCardBorder, RoundedCornerShape(6.dp))
                            .clickable {
                                haptics.keyTap()
                                bpm = (bpm + 10).coerceIn(AsymmetricGrooveEngine.MIN_BPM, AsymmetricGrooveEngine.MAX_BPM)
                            }
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                    ) {
                        Text("+10", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = CadenceOnSurface)
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "A = Accent (High)  •  S = Pulse (Mid)  •  G = Sub (Soft)  •  · = Rest",
                style = MaterialTheme.typography.labelSmall,
                color = CadenceOnSurfaceVariant,
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Group steps cleanly into rows of <= 8 steps preserving exact asymmetric subgroups
            val stepClusters = remember(selectedPreset, livePattern.steps) {
                buildStepClusters(selectedPreset.groupingSizes, livePattern.steps.size)
            }
            val clusterRows = remember(stepClusters) {
                packClustersIntoRows(stepClusters, maxStepsPerRow = 8)
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                clusterRows.forEach { rowClusters ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        rowClusters.forEach { clusterIndices ->
                            Row(
                                modifier = Modifier
                                    .weight(clusterIndices.size.toFloat())
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(CadenceSurfaceRecessed)
                                    .border(1.dp, CadenceCardBorder, RoundedCornerShape(10.dp))
                                    .padding(4.dp),
                                horizontalArrangement = Arrangement.spacedBy(3.dp),
                            ) {
                                clusterIndices.forEach { stepIdx ->
                                    val role = livePattern.steps[stepIdx]
                                    val roleBg = when (role) {
                                        GrooveVoiceRole.Accent -> CadenceAmberGold.copy(alpha = 0.25f)
                                        GrooveVoiceRole.Secondary -> CadenceSecondary.copy(alpha = 0.22f)
                                        GrooveVoiceRole.Ghost -> CadencePrimary.copy(alpha = 0.14f)
                                        GrooveVoiceRole.Rest -> CadenceSurfaceFloating.copy(alpha = 0.4f)
                                    }
                                    val roleFg = when (role) {
                                        GrooveVoiceRole.Accent -> CadenceAmberGold
                                        GrooveVoiceRole.Secondary -> CadenceSecondary
                                        GrooveVoiceRole.Ghost -> CadencePrimary
                                        GrooveVoiceRole.Rest -> CadenceOnSurfaceVariant
                                    }
                                    Column(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(7.dp))
                                            .background(roleBg)
                                            .border(1.dp, roleFg.copy(alpha = 0.55f), RoundedCornerShape(7.dp))
                                            .clickable {
                                                haptics.keyTap()
                                                pattern = AsymmetricGrooveEngine.toggleStepRole(livePattern, stepIdx)
                                            }
                                            .padding(vertical = 7.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                    ) {
                                        Text(
                                            text = "${stepIdx + 1}",
                                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                                            color = CadenceOnSurfaceVariant,
                                        )
                                        Text(
                                            text = role.shortCode,
                                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                            color = roleFg,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedButton(
                    onClick = {
                        haptics.keyTap()
                        pattern = AsymmetricGrooveEngine.buildPattern(selectedPreset, bpm)
                    },
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 9.dp),
                ) {
                    Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(14.dp), tint = CadenceOnSurfaceVariant)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Reset", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = CadenceOnSurfaceVariant)
                }

                Button(
                    onClick = {
                        haptics.keyTap()
                        onPlayExpressiveDemo(AsymmetricGrooveEngine.toExpressiveEvents(livePattern))
                    },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = CadencePrimary, contentColor = CadenceOnPrimary),
                ) {
                    Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Play 2-Bar Groove", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            OutlinedButton(
                onClick = {
                    haptics.keyTap()
                    if (midiLauncher != null) {
                        midiLauncher.launch("groove-${selectedPreset.id}.mid")
                    } else {
                        exportError = false
                        exportStatus = "MIDI picker unavailable in test preview."
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
                contentPadding = PaddingValues(vertical = 8.dp),
            ) {
                Icon(Icons.Filled.AudioFile, contentDescription = null, modifier = Modifier.size(15.dp), tint = CadenceSecondary)
                Spacer(modifier = Modifier.width(6.dp))
                Text("Export Groove .mid", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = CadenceSecondary)
            }

            exportStatus?.let { msg ->
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = msg,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (exportError) CadenceErrorVivid else CadenceEmerald,
                )
            }
        }

        // 3. Asymmetric Grouping Ear & Theory Quiz
        CadenceCard(borderColor = CadenceSecondary.copy(alpha = 0.28f)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Asymmetric Grouping Quiz",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = CadenceOnSurface,
                )
                OutlinedButton(
                    onClick = {
                        haptics.keyTap()
                        val sample = AsymmetricGrooveEngine.buildPattern(activeQuiz.samplePreset)
                        onPlayExpressiveDemo(AsymmetricGrooveEngine.toExpressiveEvents(sample))
                    },
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 5.dp),
                ) {
                    Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(14.dp), tint = CadenceSecondary)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Hear Sample", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = CadenceSecondary)
                }
            }

            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = activeQuiz.prompt,
                style = MaterialTheme.typography.bodySmall,
                color = CadenceOnSurface,
            )

            Spacer(modifier = Modifier.height(8.dp))
            activeQuiz.options.forEachIndexed { idx, optLabel ->
                val chosen = selectedQuizOption == idx
                val verified = quizVerified
                val isCorrectChoice = idx == activeQuiz.correctIndex
                val bg = when {
                    verified != null && isCorrectChoice -> CadenceEmerald.copy(alpha = 0.16f)
                    verified == false && chosen -> CadenceErrorVivid.copy(alpha = 0.14f)
                    chosen -> CadenceSelectedTint
                    else -> CadenceSurfaceRecessed
                }
                val bd = when {
                    verified != null && isCorrectChoice -> CadenceEmerald
                    verified == false && chosen -> CadenceErrorVivid
                    chosen -> CadencePrimary
                    else -> CadenceCardBorder
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 3.dp)
                        .clip(RoundedCornerShape(9.dp))
                        .background(bg)
                        .border(1.dp, bd, RoundedCornerShape(9.dp))
                        .clickable {
                            if (quizVerified == null) {
                                haptics.keyTap()
                                selectedQuizOption = idx
                                val ok = idx == activeQuiz.correctIndex
                                quizVerified = ok
                                if (ok) {
                                    onPlaySuccessChime()
                                    onRecordXpBonus(10)
                                } else {
                                    onPlayErrorTone()
                                }
                            }
                        }
                        .padding(horizontal = 12.dp, vertical = 9.dp),
                ) {
                    Text(
                        text = optLabel,
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = if (chosen) FontWeight.Bold else FontWeight.Medium),
                        color = CadenceOnSurface,
                    )
                }
            }

            if (quizVerified != null) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = activeQuiz.explanation,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (quizVerified == true) CadenceEmerald else CadenceAmberGold,
                )
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedButton(
                    onClick = {
                        haptics.keyTap()
                        quizIdx += 1
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(9.dp),
                ) {
                    Text("Next Grouping Quiz", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = CadencePrimary)
                }
            }
        }
    }
}

private fun buildStepClusters(groupingSizes: List<Int>, totalSteps: Int): List<List<Int>> {
    val result = mutableListOf<List<Int>>()
    var cursor = 0
    for (g in groupingSizes) {
        if (cursor >= totalSteps) break
        val end = (cursor + g).coerceAtMost(totalSteps)
        result.add((cursor until end).toList())
        cursor = end
    }
    if (cursor < totalSteps) {
        result.add((cursor until totalSteps).toList())
    }
    return result
}

private fun packClustersIntoRows(clusters: List<List<Int>>, maxStepsPerRow: Int): List<List<List<Int>>> {
    val rows = mutableListOf<List<List<Int>>>()
    var currentRow = mutableListOf<List<Int>>()
    var count = 0
    for (cluster in clusters) {
        if (currentRow.isNotEmpty() && count + cluster.size > maxStepsPerRow) {
            rows.add(currentRow)
            currentRow = mutableListOf()
            count = 0
        }
        currentRow.add(cluster)
        count += cluster.size
    }
    if (currentRow.isNotEmpty()) {
        rows.add(currentRow)
    }
    return rows
}
