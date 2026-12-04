package au.curatedtech.musictheorymaster.ui.screens

import androidx.activity.compose.LocalActivityResultRegistryOwner
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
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
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AudioFile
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
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import au.curatedtech.musictheorymaster.audio.ExpressiveNoteEvent
import au.curatedtech.musictheorymaster.model.BellTimelinePreset
import au.curatedtech.musictheorymaster.model.CrossPulseLayer
import au.curatedtech.musictheorymaster.model.WestAfricanBellEngine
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
fun WestAfricanBellSection(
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

    var preset by remember { mutableStateOf(BellTimelinePreset.StandardBell) }
    var crossLayer by remember { mutableStateOf(CrossPulseLayer.FourDottedQuarters) }
    var rotation by remember { mutableIntStateOf(0) }
    var exportStatus by remember { mutableStateOf<String?>(null) }
    var exportError by remember { mutableStateOf(false) }

    var quizIdx by remember { mutableIntStateOf(0) }
    var selectedOpt by remember(quizIdx) { mutableStateOf<Int?>(null) }
    var verified by remember(quizIdx) { mutableStateOf<Boolean?>(null) }
    val activeQuiz = WestAfricanBellEngine.quizQuestions[quizIdx % WestAfricanBellEngine.quizQuestions.size]

    val analysis = remember(preset, rotation, crossLayer) {
        WestAfricanBellEngine.analyze(preset, rotation, crossLayer)
    }

    val midiLauncher = if (!isInspection && hasRegistryOwner) {
        rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("audio/midi")) { uri ->
            if (uri != null) {
                val snap = analysis
                scope.launch {
                    val outcome = withContext(Dispatchers.IO) {
                        runCatching {
                            val bytes = WestAfricanBellEngine.exportMidi(snap, bpm = 112)
                            context.contentResolver.openOutputStream(uri)?.use { it.write(bytes) }
                                ?: error("Unable to write MIDI file.")
                            bytes.size
                        }
                    }
                    exportError = outcome.isFailure
                    exportStatus = if (outcome.isSuccess) {
                        "Exported 12/8 Bell .mid (${outcome.getOrDefault(0)} B)."
                    } else {
                        outcome.exceptionOrNull()?.message ?: "MIDI export failed."
                    }
                }
            }
        }
    } else {
        null
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        CadenceCard(borderColor = CadenceAmberGold.copy(alpha = 0.35f)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "WEST AFRICAN 12/8 BELL & CROSS-RHYTHM LAB",
                        style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.8.sp, fontWeight = FontWeight.Bold),
                        color = CadenceSecondary,
                    )
                    Text(
                        text = "${preset.shortLabel} • ${crossLayer.shortLabel}",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = CadenceOnSurface,
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                CadenceTagChip(text = "${analysis.coincidenceCount} Locks", accent = CadenceEmerald)
            }

            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "IOI Cycle: ${analysis.ioiFormula} • ${analysis.feltAsLabel}",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = CadenceAmberGold,
            )
            Text(
                text = preset.description,
                style = MaterialTheme.typography.bodySmall,
                color = CadenceOnSurfaceVariant,
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Timeline presets
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                BellTimelinePreset.entries.forEach { p ->
                    val sel = p == preset
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (sel) CadenceSelectedTint else CadenceSurfaceFloating)
                            .border(1.dp, if (sel) CadencePrimary else CadenceCardBorder, RoundedCornerShape(8.dp))
                            .clickable {
                                haptics.keyTap()
                                preset = p
                            }
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                    ) {
                        Text(
                            text = p.shortLabel,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = if (sel) CadencePrimary else CadenceOnSurfaceVariant,
                            maxLines = 1,
                            softWrap = false,
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Cross-pulse layer + Rotation selector
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                CrossPulseLayer.entries.forEach { layer ->
                    val sel = layer == crossLayer
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (sel) CadenceSecondary.copy(alpha = 0.2f) else CadenceSurfaceRecessed)
                            .border(1.dp, if (sel) CadenceSecondary else CadenceCardBorder, RoundedCornerShape(8.dp))
                            .clickable {
                                haptics.keyTap()
                                crossLayer = layer
                            }
                            .padding(horizontal = 9.dp, vertical = 5.dp),
                    ) {
                        Text(
                            text = layer.shortLabel,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = if (sel) CadenceSecondary else CadenceOnSurfaceVariant,
                            maxLines = 1,
                            softWrap = false,
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf(0, 2, 5, 7).forEach { rot ->
                    val sel = rotation == rot
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (sel) CadenceSelectedTint else CadenceSurfaceRecessed)
                            .border(1.dp, if (sel) CadenceAmberGold else CadenceCardBorder, RoundedCornerShape(8.dp))
                            .clickable {
                                haptics.keyTap()
                                rotation = rot
                            }
                            .padding(vertical = 5.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = if (rot == 0) "Rot 0" else "Rot +$rot",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = if (sel) CadenceAmberGold else CadenceOnSurfaceVariant,
                            maxLines = 1,
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // 12-Pulse Dual-Lane Bell & Cross-Pulse Grid Canvas
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(CadenceSurfaceRecessed)
                    .border(1.dp, CadenceCardBorder, RoundedCornerShape(10.dp))
                    .padding(10.dp),
            ) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Top: Gankogui Bell", style = MaterialTheme.typography.labelSmall, color = CadenceAmberGold)
                    Text("Bottom: Cross-Pulse", style = MaterialTheme.typography.labelSmall, color = CadenceSecondary)
                }
                Spacer(modifier = Modifier.height(6.dp))
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(62.dp),
                ) {
                    val cols = WestAfricanBellEngine.CYCLE_PULSES
                    val colW = size.width / cols
                    val boxW = colW * 0.72f
                    val boxH = 22.dp.toPx()

                    for (i in 0 until cols) {
                        val x = i * colW + (colW - boxW) * 0.5f
                        val isBell = analysis.bellHits[i]
                        val isCross = analysis.crossHits[i]
                        val lock = isBell && isCross

                        val bellColor = when {
                            lock -> CadenceEmerald
                            isBell -> CadenceAmberGold
                            else -> CadenceSurfaceFloating
                        }
                        val crossColor = when {
                            lock -> CadenceEmerald
                            isCross -> CadenceSecondary
                            else -> CadenceSurfaceFloating
                        }

                        drawRoundRect(
                            color = bellColor,
                            topLeft = Offset(x, 4.dp.toPx()),
                            size = Size(boxW, boxH),
                            cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx()),
                        )
                        drawRoundRect(
                            color = crossColor,
                            topLeft = Offset(x, 34.dp.toPx()),
                            size = Size(boxW, boxH),
                            cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx()),
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = {
                        haptics.keyTap()
                        onPlayExpressiveDemo(
                            WestAfricanBellEngine.toExpressiveDemo(analysis, bpm = 112, includeCrossDrum = true),
                        )
                    },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = CadencePrimary, contentColor = CadenceOnPrimary),
                ) {
                    Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Hear Bell + Drum", fontSize = 11.5.sp, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
                }
                OutlinedButton(
                    onClick = {
                        haptics.keyTap()
                        onPlayExpressiveDemo(
                            WestAfricanBellEngine.toExpressiveDemo(analysis, bpm = 112, includeCrossDrum = false),
                        )
                    },
                    modifier = Modifier.weight(0.78f),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 8.dp),
                ) {
                    Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = null, modifier = Modifier.size(15.dp), tint = CadenceSecondary)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Solo Bell", fontSize = 11.5.sp, color = CadenceSecondary, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            OutlinedButton(
                onClick = {
                    haptics.keyTap()
                    midiLauncher?.launch("bell_${preset.id}.mid")
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
            ) {
                Icon(Icons.Filled.AudioFile, contentDescription = null, modifier = Modifier.size(15.dp), tint = CadenceSecondary)
                Spacer(modifier = Modifier.width(5.dp))
                Text("Bell .mid", fontSize = 11.5.sp, color = CadenceSecondary, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
            }

            exportStatus?.let { msg ->
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = msg,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (exportError) CadenceErrorVivid else CadenceEmerald,
                )
            }
        }

        // Drill Card
        CadenceCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "12/8 Bell & Cross-Rhythm Drill",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = CadenceOnSurface,
                )
                CadenceTagChip(
                    text = "Q${(quizIdx % WestAfricanBellEngine.quizQuestions.size) + 1}/${WestAfricanBellEngine.quizQuestions.size}",
                    accent = CadenceAmberGold,
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(text = activeQuiz.prompt, style = MaterialTheme.typography.bodyMedium, color = CadenceOnSurface)
            Spacer(modifier = Modifier.height(8.dp))

            activeQuiz.options.forEachIndexed { optIdx, optText ->
                val isSelected = selectedOpt == optIdx
                val isCorrectOpt = optIdx == activeQuiz.correctIndex
                val borderCol = when {
                    verified != null && isCorrectOpt -> CadenceEmerald
                    verified != null && isSelected && !isCorrectOpt -> CadenceErrorVivid
                    isSelected -> CadencePrimary
                    else -> CadenceCardBorder
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 3.dp)
                        .clip(RoundedCornerShape(9.dp))
                        .background(CadenceSurfaceFloating)
                        .border(1.dp, borderCol, RoundedCornerShape(9.dp))
                        .clickable(enabled = verified == null) {
                            haptics.keyTap()
                            selectedOpt = optIdx
                            val ok = isCorrectOpt
                            verified = ok
                            if (ok) {
                                onPlaySuccessChime()
                                onRecordXpBonus(15)
                            } else {
                                onPlayErrorTone()
                            }
                        }
                        .padding(horizontal = 12.dp, vertical = 9.dp),
                ) {
                    Text(text = optText, style = MaterialTheme.typography.bodySmall, color = CadenceOnSurface)
                }
            }

            if (verified != null) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = activeQuiz.explanation,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (verified == true) CadenceEmerald else CadenceAmberGold,
                )
                Spacer(modifier = Modifier.height(8.dp))
                Button(
                    onClick = {
                        haptics.keyTap()
                        quizIdx = (quizIdx + 1) % WestAfricanBellEngine.quizQuestions.size
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = CadencePrimary, contentColor = CadenceOnPrimary),
                ) {
                    Text("Next Bell Question", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
