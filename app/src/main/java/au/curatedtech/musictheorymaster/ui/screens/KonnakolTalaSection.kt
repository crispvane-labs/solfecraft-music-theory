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
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import au.curatedtech.musictheorymaster.audio.ExpressiveNoteEvent
import au.curatedtech.musictheorymaster.model.CarnaticTalaPreset
import au.curatedtech.musictheorymaster.model.KonnakolJati
import au.curatedtech.musictheorymaster.model.KonnakolTalaEngine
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
fun KonnakolTalaSection(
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

    var tala by remember { mutableStateOf(CarnaticTalaPreset.AdiTala8) }
    var jati by remember { mutableStateOf(KonnakolJati.Chatusra4) }
    var phrasePulses by remember(tala) { mutableIntStateOf(tala.defaultPhrasePulses) }
    var gapPulses by remember(tala) { mutableIntStateOf(tala.defaultGapPulses) }
    var exportStatus by remember { mutableStateOf<String?>(null) }
    var exportError by remember { mutableStateOf(false) }

    var quizIdx by remember { mutableIntStateOf(0) }
    var selectedOpt by remember(quizIdx) { mutableStateOf<Int?>(null) }
    var verified by remember(quizIdx) { mutableStateOf<Boolean?>(null) }
    val activeQuiz = KonnakolTalaEngine.quizQuestions[quizIdx % KonnakolTalaEngine.quizQuestions.size]

    val grid = remember(tala, jati) { KonnakolTalaEngine.buildTalaGrid(tala, jati) }
    val tihai = remember(tala, jati, phrasePulses, gapPulses) {
        KonnakolTalaEngine.solveTihai(tala, jati, phrasePulses, gapPulses)
    }

    val midiLauncher = if (!isInspection && hasRegistryOwner) {
        rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("audio/midi")) { uri ->
            if (uri != null) {
                val snapTala = tala
                val snapJati = jati
                scope.launch {
                    val outcome = withContext(Dispatchers.IO) {
                        runCatching {
                            val midi = KonnakolTalaEngine.exportMidi(snapTala, snapJati, snapTala.defaultBpm)
                            context.contentResolver.openOutputStream(uri)?.use { it.write(midi) }
                                ?: error("Unable to open MIDI file.")
                            midi.size
                        }
                    }
                    exportError = outcome.isFailure
                    exportStatus = if (outcome.isSuccess) {
                        "Exported Konnakol Tala .mid (${outcome.getOrDefault(0)} B)."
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
                        text = "KONNAKOL & CARNATIC TALA / TIHAI LAB",
                        style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.7.sp, fontWeight = FontWeight.Bold),
                        color = CadenceSecondary,
                    )
                    Text(
                        text = "${tala.label} • ${jati.label}",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = CadenceOnSurface,
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                CadenceTagChip(
                    text = if (tihai.landsOnSam) "Sam ✓" else "Pulse ${tihai.landingPulse1Based}",
                    accent = if (tihai.landsOnSam) CadenceEmerald else CadenceAmberGold,
                )
            }

            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "${tala.groupingLabel}. ${tala.summary}",
                style = MaterialTheme.typography.bodySmall,
                color = CadenceOnSurfaceVariant,
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Tala presets
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                CarnaticTalaPreset.entries.forEach { preset ->
                    val sel = preset == tala
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(if (sel) CadenceSelectedTint else CadenceSurfaceFloating)
                            .border(1.dp, if (sel) CadencePrimary else CadenceCardBorder, CircleShape)
                            .clickable {
                                haptics.keyTap()
                                tala = preset
                                exportStatus = null
                            }
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                    ) {
                        Text(preset.shortLabel, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = if (sel) CadencePrimary else CadenceOnSurfaceVariant, maxLines = 1)
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Jati syllable grouping chips
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                KonnakolJati.entries.forEach { j ->
                    val sel = j == jati
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (sel) CadenceSelectedTint else CadenceSurfaceRecessed)
                            .border(1.dp, if (sel) CadenceSecondary else CadenceCardBorder, RoundedCornerShape(8.dp))
                            .clickable {
                                haptics.keyTap()
                                jati = j
                            }
                            .padding(vertical = 6.dp, horizontal = 2.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(j.shortLabel, style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp, fontWeight = FontWeight.Bold), color = if (sel) CadenceSecondary else CadenceOnSurfaceVariant, maxLines = 1)
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Tala Beat Grid with Sam & Clap Markers
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                grid.forEach { cell ->
                    val borderCol = when {
                        cell.isSam -> CadenceAmberGold
                        cell.isSubAccent -> CadenceEmerald
                        else -> CadenceCardBorder
                    }
                    Column(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(CadenceSurfaceFloating)
                            .border(1.dp, borderCol, RoundedCornerShape(8.dp))
                            .padding(horizontal = 8.dp, vertical = 6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text("B${cell.beatIndex0 + 1} (${cell.angaLabel})", style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp, fontWeight = FontWeight.Bold), color = borderCol)
                        Text(cell.syllablesText, style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp), color = CadenceOnSurface, maxLines = 1)
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Tihai Solver box
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(CadenceSurfaceRecessed)
                    .border(1.dp, CadenceCardBorder, RoundedCornerShape(10.dp))
                    .padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                Text(
                    text = "3× Tihai Solver: ${tihai.formulaLine}",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = if (tihai.landsOnSam) CadenceEmerald else CadenceAmberGold,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(7.dp))
                            .background(CadenceSurfaceFloating)
                            .border(1.dp, CadenceCardBorder, RoundedCornerShape(7.dp))
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text("−", modifier = Modifier.clickable { haptics.keyTap(); if (phrasePulses > 3) phrasePulses -= 1 }.padding(horizontal = 4.dp), fontWeight = FontWeight.Bold, color = CadenceSecondary)
                        Text("P=$phrasePulses", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = CadenceOnSurface)
                        Text("+", modifier = Modifier.clickable { haptics.keyTap(); if (phrasePulses < 15) phrasePulses += 1 }.padding(horizontal = 4.dp), fontWeight = FontWeight.Bold, color = CadenceSecondary)
                    }
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(7.dp))
                            .background(CadenceSurfaceFloating)
                            .border(1.dp, CadenceCardBorder, RoundedCornerShape(7.dp))
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text("−", modifier = Modifier.clickable { haptics.keyTap(); if (gapPulses > 0) gapPulses -= 1 }.padding(horizontal = 4.dp), fontWeight = FontWeight.Bold, color = CadenceSecondary)
                        Text("G=$gapPulses", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = CadenceOnSurface)
                        Text("+", modifier = Modifier.clickable { haptics.keyTap(); if (gapPulses < 6) gapPulses += 1 }.padding(horizontal = 4.dp), fontWeight = FontWeight.Bold, color = CadenceSecondary)
                    }
                }
                Text(
                    text = tihai.spokenPreview,
                    style = MaterialTheme.typography.bodySmall,
                    color = CadenceOnSurfaceVariant,
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Button(
                    onClick = {
                        haptics.confirm()
                        onPlayExpressiveDemo(KonnakolTalaEngine.toCycleExpressiveDemo(tala, jati, tala.defaultBpm))
                        onRecordXpBonus(10)
                    },
                    modifier = Modifier.weight(1.25f),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 5.dp, vertical = 10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = CadencePrimary, contentColor = CadenceOnPrimary),
                ) {
                    Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(15.dp))
                    Spacer(modifier = Modifier.width(3.dp))
                    Text("Hear Konnakol Cycle", style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp, fontWeight = FontWeight.Bold), maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis)
                }
                OutlinedButton(
                    onClick = {
                        haptics.keyTap()
                        onPlayExpressiveDemo(KonnakolTalaEngine.toTihaiExpressiveDemo(tihai, tala.defaultBpm))
                    },
                    modifier = Modifier.weight(0.95f),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 5.dp, vertical = 10.dp),
                ) {
                    Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = null, modifier = Modifier.size(14.dp), tint = CadenceSecondary)
                    Spacer(modifier = Modifier.width(3.dp))
                    Text("Hear Tihai 3×", style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp, fontWeight = FontWeight.Bold), color = CadenceSecondary, maxLines = 1, softWrap = false)
                }
                OutlinedButton(
                    onClick = {
                        haptics.keyTap()
                        if (midiLauncher != null) {
                            midiLauncher.launch("${tala.id}.mid")
                        } else {
                            exportError = false
                            exportStatus = "MIDI picker unavailable in test preview."
                        }
                    },
                    modifier = Modifier.weight(0.8f),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 4.dp, vertical = 10.dp),
                ) {
                    Icon(Icons.Filled.AudioFile, contentDescription = null, modifier = Modifier.size(14.dp), tint = CadenceAmberGold)
                    Spacer(modifier = Modifier.width(3.dp))
                    Text("Tala .mid", style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp, fontWeight = FontWeight.Bold), color = CadenceAmberGold, maxLines = 1, softWrap = false)
                }
            }

            exportStatus?.let { msg ->
                Spacer(modifier = Modifier.height(6.dp))
                Text(text = msg, style = MaterialTheme.typography.bodySmall, color = if (exportError) CadenceErrorVivid else CadenceEmerald)
            }
        }

        // Quiz Card
        CadenceCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(text = "Konnakol & Tihai Drill", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = CadenceOnSurface)
                CadenceTagChip(text = "Q${(quizIdx % KonnakolTalaEngine.quizQuestions.size) + 1}/${KonnakolTalaEngine.quizQuestions.size}", accent = CadenceAmberGold)
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = activeQuiz.prompt, style = MaterialTheme.typography.bodyMedium, color = CadenceOnSurface)
            Spacer(modifier = Modifier.height(8.dp))
            activeQuiz.options.forEachIndexed { idx, opt ->
                val isSel = selectedOpt == idx
                val isCorrect = idx == activeQuiz.correctIndex
                val borderCol = when {
                    verified != null && isCorrect -> CadenceEmerald
                    verified != null && isSel && !isCorrect -> CadenceErrorVivid
                    isSel -> CadencePrimary
                    else -> CadenceCardBorder
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 3.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (isSel) CadenceSelectedTint else CadenceSurfaceFloating)
                        .border(1.dp, borderCol, RoundedCornerShape(10.dp))
                        .clickable(enabled = verified == null) {
                            selectedOpt = idx
                            val ok = idx == activeQuiz.correctIndex
                            verified = ok
                            if (ok) {
                                haptics.confirm()
                                onPlaySuccessChime()
                                onRecordXpBonus(20)
                            } else {
                                haptics.reject()
                                onPlayErrorTone()
                            }
                        }
                        .padding(horizontal = 12.dp, vertical = 9.dp),
                ) {
                    Text(text = opt, style = MaterialTheme.typography.bodySmall, color = CadenceOnSurface)
                }
            }
            if (verified != null) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(text = activeQuiz.explanation, style = MaterialTheme.typography.bodySmall, color = if (verified == true) CadenceEmerald else CadenceAmberGold)
                Spacer(modifier = Modifier.height(8.dp))
                Button(
                    onClick = {
                        haptics.keyTap()
                        quizIdx = (quizIdx + 1) % KonnakolTalaEngine.quizQuestions.size
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = CadenceSecondary, contentColor = CadenceOnPrimary),
                ) {
                    Text("Next Konnakol Question", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
                }
            }
        }
    }
}
