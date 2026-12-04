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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import au.curatedtech.musictheorymaster.audio.ExpressiveNoteEvent
import au.curatedtech.musictheorymaster.model.MicroTimingPocketEngine
import au.curatedtech.musictheorymaster.model.PocketGroovePreset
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
fun MicroTimingPocketSection(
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

    var preset by remember { mutableStateOf(PocketGroovePreset.DillaDrunkFeel) }
    var snareOffsetMs by remember(preset) { mutableIntStateOf(preset.defaultSnareOffsetMs) }
    var swingPct by remember(preset) { mutableIntStateOf(preset.defaultSwingPct) }
    var exportStatus by remember { mutableStateOf<String?>(null) }
    var exportError by remember { mutableStateOf(false) }

    var quizIdx by remember { mutableIntStateOf(0) }
    var selectedOpt by remember(quizIdx) { mutableStateOf<Int?>(null) }
    var verified by remember(quizIdx) { mutableStateOf<Boolean?>(null) }
    val activeQuiz = MicroTimingPocketEngine.quizQuestions[quizIdx % MicroTimingPocketEngine.quizQuestions.size]

    val analysis = remember(preset, snareOffsetMs, swingPct) {
        MicroTimingPocketEngine.analyze(preset, bpm = 92, customSnareOffsetMs = snareOffsetMs, customSwingPct = swingPct)
    }

    val midiLauncher = if (!isInspection && hasRegistryOwner) {
        rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("audio/midi")) { uri ->
            if (uri != null) {
                val snap = analysis
                scope.launch {
                    val res = withContext(Dispatchers.IO) {
                        runCatching {
                            val bytes = MicroTimingPocketEngine.exportMidi(snap)
                            context.contentResolver.openOutputStream(uri)?.use { it.write(bytes) } ?: error("Unable to write MIDI.")
                            bytes.size
                        }
                    }
                    exportError = res.isFailure
                    exportStatus = if (res.isSuccess) "Exported Pocket .mid (${res.getOrDefault(0)} B)." else res.exceptionOrNull()?.message
                }
            }
        }
    } else null

    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        CadenceCard(borderColor = CadenceAmberGold.copy(alpha = 0.35f)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "MICRO-TIMING & POCKET GROOVE LAB",
                        style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.8.sp, fontWeight = FontWeight.Bold),
                        color = CadenceSecondary,
                    )
                    Text(
                        text = "${preset.shortLabel} • ${analysis.swingPct}% Swing",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = CadenceOnSurface,
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                CadenceTagChip(
                    text = "${if (analysis.snareOffsetMs >= 0) "+" else ""}${analysis.snareOffsetMs} ms",
                    accent = CadenceAmberGold,
                )
            }

            Spacer(modifier = Modifier.height(6.dp))
            Text(text = analysis.guidanceNote, style = MaterialTheme.typography.bodySmall, color = CadenceOnSurfaceVariant)
            Spacer(modifier = Modifier.height(8.dp))

            Row(modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                PocketGroovePreset.entries.forEach { p ->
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
                        Text(p.shortLabel, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = if (sel) CadencePrimary else CadenceOnSurfaceVariant, maxLines = 1, softWrap = false)
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Swing ratio chips (50%, 58%, 62%, 67%, 75%)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                listOf(50, 58, 62, 67, 75).forEach { pct ->
                    val sel = swingPct == pct
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (sel) CadenceSecondary.copy(alpha = 0.2f) else CadenceSurfaceRecessed)
                            .border(1.dp, if (sel) CadenceSecondary else CadenceCardBorder, RoundedCornerShape(8.dp))
                            .clickable {
                                haptics.keyTap()
                                swingPct = pct
                            }
                            .padding(vertical = 5.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text("$pct%", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = if (sel) CadenceSecondary else CadenceOnSurfaceVariant)
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Snare ms offset control
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                listOf(-20, -10, 0, 18, 28).forEach { ms ->
                    val sel = snareOffsetMs == ms
                    val lbl = if (ms > 0) "+${ms}ms" else "${ms}ms"
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (sel) CadenceSelectedTint else CadenceSurfaceRecessed)
                            .border(1.dp, if (sel) CadenceAmberGold else CadenceCardBorder, RoundedCornerShape(8.dp))
                            .clickable {
                                haptics.keyTap()
                                snareOffsetMs = ms
                            }
                            .padding(vertical = 5.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(lbl, style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp, fontWeight = FontWeight.Bold), color = if (sel) CadenceAmberGold else CadenceOnSurfaceVariant, maxLines = 1)
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Millisecond Deviation Grid Canvas
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(CadenceSurfaceRecessed)
                    .border(1.dp, CadenceCardBorder, RoundedCornerShape(10.dp))
                    .padding(10.dp),
            ) {
                Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text("8-Subdivision Millisecond Deviation Grid", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = CadenceOnSurface)
                    Text(analysis.pocketLabel, style = MaterialTheme.typography.labelSmall, color = CadenceEmerald)
                }
                Spacer(modifier = Modifier.height(6.dp))
                Canvas(modifier = Modifier.fillMaxWidth().height(54.dp)) {
                    val pad = 12.dp.toPx()
                    val usable = (size.width - pad * 2).coerceAtLeast(10f)
                    val colW = usable / 8f
                    val centerY = size.height * 0.52f

                    analysis.points.forEachIndexed { idx, pt ->
                        val gridX = pad + colW * (idx + 0.5f)
                        drawLine(
                            color = CadenceCardBorder,
                            start = Offset(gridX, 6.dp.toPx()),
                            end = Offset(gridX, size.height - 6.dp.toPx()),
                            strokeWidth = 1.5.dp.toPx(),
                        )
                        val shiftPx = (pt.offsetMs / 60f) * (colW * 0.65f)
                        val dotCol = when (pt.voice) {
                            "Kick" -> CadenceEmerald
                            "Snare" -> CadenceAmberGold
                            else -> CadenceSecondary
                        }
                        drawCircle(
                            color = dotCol,
                            radius = 6.dp.toPx(),
                            center = Offset(gridX + shiftPx, centerY),
                        )
                    }
                }
                Text(
                    text = "Emerald = Kick • Gold = Snare backbeat (${analysis.snareOffsetMs} ms) • Cyan = Hat swing",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                    color = CadenceOnSurfaceVariant,
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = {
                        haptics.keyTap()
                        onPlayExpressiveDemo(MicroTimingPocketEngine.toExpressiveDemo(analysis, quantizedBaseline = false))
                    },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 8.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = CadencePrimary, contentColor = CadenceOnPrimary),
                ) {
                    Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Hear Pocket Groove", fontSize = 11.5.sp, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
                }
                OutlinedButton(
                    onClick = {
                        haptics.keyTap()
                        onPlayExpressiveDemo(MicroTimingPocketEngine.toExpressiveDemo(analysis, quantizedBaseline = true))
                    },
                    modifier = Modifier.weight(0.9f),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 8.dp),
                ) {
                    Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = null, modifier = Modifier.size(15.dp), tint = CadenceSecondary)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Hear Quantized", fontSize = 11.5.sp, color = CadenceSecondary, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            OutlinedButton(
                onClick = {
                    haptics.keyTap()
                    midiLauncher?.launch("pocket_${preset.id}.mid")
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
                contentPadding = PaddingValues(horizontal = 6.dp, vertical = 8.dp),
            ) {
                Icon(Icons.Filled.AudioFile, contentDescription = null, modifier = Modifier.size(15.dp), tint = CadenceSecondary)
                Spacer(modifier = Modifier.width(4.dp))
                Text("Pocket .mid", fontSize = 11.5.sp, color = CadenceSecondary, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
            }

            exportStatus?.let { msg ->
                Spacer(modifier = Modifier.height(6.dp))
                Text(msg, style = MaterialTheme.typography.labelSmall, color = if (exportError) CadenceErrorVivid else CadenceEmerald)
            }
        }

        // Drill Card
        CadenceCard {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Micro-Timing & Pocket Drill", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = CadenceOnSurface)
                CadenceTagChip(text = "Q${(quizIdx % MicroTimingPocketEngine.quizQuestions.size) + 1}/${MicroTimingPocketEngine.quizQuestions.size}", accent = CadenceAmberGold)
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(activeQuiz.prompt, style = MaterialTheme.typography.bodyMedium, color = CadenceOnSurface)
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
                    Text(optText, style = MaterialTheme.typography.bodySmall, color = CadenceOnSurface)
                }
            }
            if (verified != null) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(activeQuiz.explanation, style = MaterialTheme.typography.bodySmall, color = if (verified == true) CadenceEmerald else CadenceAmberGold)
                Spacer(modifier = Modifier.height(8.dp))
                Button(
                    onClick = {
                        haptics.keyTap()
                        quizIdx = (quizIdx + 1) % MicroTimingPocketEngine.quizQuestions.size
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = CadencePrimary, contentColor = CadenceOnPrimary),
                ) {
                    Text("Next Pocket Question", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
