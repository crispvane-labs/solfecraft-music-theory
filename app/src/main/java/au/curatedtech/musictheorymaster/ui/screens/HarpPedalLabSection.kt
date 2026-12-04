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
import androidx.compose.material.icons.filled.Description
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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import au.curatedtech.musictheorymaster.model.HarpGlissandoPreset
import au.curatedtech.musictheorymaster.model.HarpPedalEngine
import au.curatedtech.musictheorymaster.model.HarpPedalLetter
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
fun HarpPedalLabSection(
    onPlayAudioSequence: (List<List<Int>>, Int) -> Unit = { _, _ -> },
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

    var selectedPreset by remember { mutableStateOf(HarpGlissandoPreset.C9Enharmonic) }
    var customPositions by remember(selectedPreset) { mutableStateOf(selectedPreset.diagramPositions) }
    var exportStatus by remember { mutableStateOf<String?>(null) }
    var exportError by remember { mutableStateOf(false) }

    var quizIdx by remember { mutableIntStateOf(0) }
    var selectedOpt by remember(quizIdx) { mutableStateOf<Int?>(null) }
    var verified by remember(quizIdx) { mutableStateOf<Boolean?>(null) }
    val activeQuiz = HarpPedalEngine.quizQuestions[quizIdx % HarpPedalEngine.quizQuestions.size]

    val state = remember(customPositions) {
        HarpPedalEngine.evaluateState(customPositions)
    }

    val midiLauncher = if (!isInspection && hasRegistryOwner) {
        rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("audio/midi")) { uri ->
            if (uri != null) {
                val snap = state
                val pLabel = selectedPreset.shortLabel
                scope.launch {
                    val res = withContext(Dispatchers.IO) {
                        runCatching {
                            val bytes = HarpPedalEngine.exportMidi(snap, pLabel)
                            context.contentResolver.openOutputStream(uri)?.use { it.write(bytes) } ?: error("Unable to write MIDI.")
                            bytes.size
                        }
                    }
                    exportError = res.isFailure
                    exportStatus = if (res.isSuccess) "Exported Harp Gliss .mid (${res.getOrDefault(0)} B)." else res.exceptionOrNull()?.message
                }
            }
        }
    } else null

    val xmlLauncher = if (!isInspection && hasRegistryOwner) {
        rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/vnd.recordare.musicxml+xml")) { uri ->
            if (uri != null) {
                val snap = state
                val pLabel = selectedPreset.shortLabel
                scope.launch {
                    val res = withContext(Dispatchers.IO) {
                        runCatching {
                            val xml = HarpPedalEngine.exportMusicXml(snap, pLabel)
                            context.contentResolver.openOutputStream(uri)?.use { it.write(xml.toByteArray(Charsets.UTF_8)) }
                                ?: error("Unable to write MusicXML.")
                            xml.length
                        }
                    }
                    exportError = res.isFailure
                    exportStatus = if (res.isSuccess) "Exported Harp Gliss MusicXML (${res.getOrDefault(0)} chars)." else res.exceptionOrNull()?.message
                }
            }
        }
    } else null

    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        CadenceCard(borderColor = if (state.footConflictWarning == null) CadenceSecondary.copy(alpha = 0.35f) else CadenceAmberGold.copy(alpha = 0.5f)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "CONCERT HARP 7-PEDAL & GLISSANDO LAB",
                        style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.8.sp, fontWeight = FontWeight.Bold),
                        color = CadenceSecondary,
                    )
                    Text(
                        text = "${selectedPreset.shortLabel} • ${state.uniqueToneCount} Pitch Classes",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = CadenceOnSurface,
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                CadenceTagChip(
                    text = if (state.footConflictWarning != null) "Foot Bottleneck" else "Clean Gliss ✓",
                    accent = if (state.footConflictWarning != null) CadenceErrorVivid else CadenceEmerald,
                )
            }

            Spacer(modifier = Modifier.height(6.dp))
            Text(text = selectedPreset.description, style = MaterialTheme.typography.bodySmall, color = CadenceOnSurfaceVariant)
            Spacer(modifier = Modifier.height(8.dp))

            Row(modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                HarpGlissandoPreset.entries.forEach { preset ->
                    val sel = preset == selectedPreset
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (sel) CadenceSelectedTint else CadenceSurfaceFloating)
                            .border(1.dp, if (sel) CadencePrimary else CadenceCardBorder, RoundedCornerShape(8.dp))
                            .clickable {
                                haptics.keyTap()
                                selectedPreset = preset
                            }
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                    ) {
                        Text(preset.shortLabel, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = if (sel) CadencePrimary else CadenceOnSurfaceVariant, maxLines = 1, softWrap = false)
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Compose Canvas Harp Pedal Box Diagram (D C B | E F G A) + Tappable Pedal Tiles
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(CadenceSurfaceRecessed)
                    .border(1.dp, CadenceCardBorder, RoundedCornerShape(10.dp))
                    .padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text("Left Foot (D C B)  |  Right Foot (E F G A)", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = CadenceSecondary)
                    Text("Tap pedal to cycle (♭ / ♮ / ♯)", style = MaterialTheme.typography.labelSmall, color = CadenceOnSurfaceVariant)
                }

                Canvas(modifier = Modifier.fillMaxWidth().height(54.dp)) {
                    val pad = 12.dp.toPx()
                    val span = (size.width - pad * 2).coerceAtLeast(10f)
                    val midY = size.height * 0.5f
                    // Crossbar + divider between index 2 (B) and 3 (E)
                    drawLine(CadenceCardBorder, Offset(pad, midY), Offset(size.width - pad, midY), strokeWidth = 2.5.dp.toPx())
                    val divX = pad + span * (3f / 7f)
                    drawLine(CadenceAmberGold, Offset(divX, 4.dp.toPx()), Offset(divX, size.height - 4.dp.toPx()), strokeWidth = 2.5.dp.toPx(), cap = StrokeCap.Round)

                    val slotW = span / 7f
                    HarpPedalLetter.entries.forEachIndexed { idx, letter ->
                        val pos = state.positions[letter] ?: return@forEachIndexed
                        val cx = pad + slotW * (idx + 0.5f)
                        val cy = when (pos.notchIndexTopToBottom) {
                            0 -> 11.dp.toPx()
                            1 -> midY
                            else -> size.height - 11.dp.toPx()
                        }
                        drawLine(
                            color = CadenceOnSurfaceVariant.copy(alpha = 0.45f),
                            start = Offset(cx, midY),
                            end = Offset(cx, cy),
                            strokeWidth = 3.dp.toPx(),
                            cap = StrokeCap.Round,
                        )
                        drawCircle(
                            color = when (pos.notchIndexTopToBottom) {
                                0 -> CadenceSecondary
                                1 -> CadenceEmerald
                                else -> CadenceAmberGold
                            },
                            radius = 6.5.dp.toPx(),
                            center = Offset(cx, cy),
                        )
                    }
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    HarpPedalLetter.entries.forEach { letter ->
                        val pos = state.positions[letter] ?: return@forEach
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(7.dp))
                                .background(CadenceSurfaceFloating)
                                .border(1.dp, CadenceCardBorder, RoundedCornerShape(7.dp))
                                .clickable {
                                    haptics.keyTap()
                                    val mutable = customPositions.toMutableMap()
                                    mutable[letter] = pos.nextCycle()
                                    customPositions = mutable
                                }
                                .padding(vertical = 5.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = "${letter.letter}${pos.symbol}",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp, fontWeight = FontWeight.Bold),
                                color = CadencePrimary,
                                maxLines = 1,
                            )
                        }
                    }
                }

                if (state.enharmonicSynonyms.isNotEmpty()) {
                    Text(
                        text = "Enharmonic Synonyms: ${state.enharmonicSynonyms.joinToString(" • ")}",
                        style = MaterialTheme.typography.labelSmall,
                        color = CadenceAmberGold,
                    )
                }
                state.footConflictWarning?.let { warn ->
                    Text(text = warn, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = CadenceErrorVivid)
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = {
                        haptics.keyTap()
                        onPlayAudioSequence(state.glissandoMidis.map { listOf(it) }, 176)
                    },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 8.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = CadencePrimary, contentColor = CadenceOnPrimary),
                ) {
                    Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Hear Harp Glissando", fontSize = 11.sp, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
                }
                OutlinedButton(
                    onClick = {
                        haptics.keyTap()
                        onPlayAudioSequence(state.glissandoMidis.take(7).map { listOf(it) }, 120)
                    },
                    modifier = Modifier.weight(0.85f),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 8.dp),
                ) {
                    Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = null, modifier = Modifier.size(15.dp), tint = CadenceSecondary)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("1-Octave Sweep", fontSize = 11.sp, color = CadenceSecondary, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = {
                        haptics.keyTap()
                        midiLauncher?.launch("harp_${selectedPreset.id}.mid")
                    },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 8.dp),
                ) {
                    Icon(Icons.Filled.AudioFile, contentDescription = null, modifier = Modifier.size(15.dp), tint = CadenceSecondary)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Harp .mid", fontSize = 11.5.sp, color = CadenceSecondary, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
                }
                OutlinedButton(
                    onClick = {
                        haptics.keyTap()
                        xmlLauncher?.launch("harp_${selectedPreset.id}.musicxml")
                    },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 8.dp),
                ) {
                    Icon(Icons.Filled.Description, contentDescription = null, modifier = Modifier.size(15.dp), tint = CadenceSecondary)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Harp .xml", fontSize = 11.5.sp, color = CadenceSecondary, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
                }
            }

            exportStatus?.let { msg ->
                Spacer(modifier = Modifier.height(6.dp))
                Text(msg, style = MaterialTheme.typography.labelSmall, color = if (exportError) CadenceErrorVivid else CadenceEmerald)
            }
        }

        // Drill Card
        CadenceCard {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Harp Pedals & Glissando Drill", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = CadenceOnSurface)
                CadenceTagChip(text = "Q${(quizIdx % HarpPedalEngine.quizQuestions.size) + 1}/${HarpPedalEngine.quizQuestions.size}", accent = CadenceAmberGold)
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
                        quizIdx = (quizIdx + 1) % HarpPedalEngine.quizQuestions.size
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = CadencePrimary, contentColor = CadenceOnPrimary),
                ) {
                    Text("Next Harp Question", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
