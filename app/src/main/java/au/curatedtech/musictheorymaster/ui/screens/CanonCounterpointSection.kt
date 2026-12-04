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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import au.curatedtech.musictheorymaster.model.CanonCounterpointEngine
import au.curatedtech.musictheorymaster.model.CanonScore
import au.curatedtech.musictheorymaster.model.CanonType
import au.curatedtech.musictheorymaster.model.InvertibleInterval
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
import au.curatedtech.musictheorymaster.ui.theme.CadenceOutline
import au.curatedtech.musictheorymaster.ui.theme.CadencePrimary
import au.curatedtech.musictheorymaster.ui.theme.CadenceSecondary
import au.curatedtech.musictheorymaster.ui.theme.CadenceSelectedTint
import au.curatedtech.musictheorymaster.ui.theme.CadenceSurfaceFloating
import au.curatedtech.musictheorymaster.ui.theme.CadenceSurfaceRecessed
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun CanonCounterpointSection(
    onPlayProgression: (List<List<Int>>, Int) -> Unit = { _, _ -> },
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

    var presetIdx by remember { mutableIntStateOf(0) }
    var canonType by remember { mutableStateOf(CanonType.Octave) }
    var entryDelay by remember { mutableIntStateOf(2) }
    var invInterval by remember { mutableStateOf(InvertibleInterval.Octave8ve) }
    var exportStatus by remember { mutableStateOf<String?>(null) }
    var exportError by remember { mutableStateOf(false) }
    var doubleCounterpointMode by remember { mutableStateOf(false) }

    val activePreset = CanonCounterpointEngine.presets[
        presetIdx.coerceIn(0, CanonCounterpointEngine.presets.lastIndex),
    ]
    val canonScore = remember(activePreset, canonType, entryDelay) {
        CanonCounterpointEngine.generateCanon(activePreset, canonType, entryDelay)
    }
    val invertibleReport = remember(activePreset, invInterval) {
        CanonCounterpointEngine.analyzeInvertibility(
            upperMidis = activePreset.cleanInvertibleCounterUpper,
            lowerMidis = activePreset.cleanInvertibleCounterLower,
            interval = invInterval,
        )
    }

    val midiLauncher = if (!isInspection && hasRegistryOwner) {
        rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("audio/midi")) { uri ->
            if (uri != null) {
                val snap = canonScore
                scope.launch {
                    val outcome = withContext(Dispatchers.IO) {
                        runCatching {
                            val bytes = CanonCounterpointEngine.exportMidi(snap)
                            context.contentResolver.openOutputStream(uri)?.use { it.write(bytes) }
                                ?: error("Unable to open destination MIDI file.")
                            bytes.size
                        }
                    }
                    exportError = outcome.isFailure
                    exportStatus = if (outcome.isSuccess) {
                        "Exported Canon .mid (${outcome.getOrThrow()} B)."
                    } else {
                        outcome.exceptionOrNull()?.message ?: "MIDI export failed."
                    }
                }
            }
        }
    } else {
        null
    }

    val xmlLauncher = if (!isInspection && hasRegistryOwner) {
        rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/vnd.recordare.musicxml+xml")) { uri ->
            if (uri != null) {
                val snap = canonScore
                scope.launch {
                    val outcome = withContext(Dispatchers.IO) {
                        runCatching {
                            val xml = CanonCounterpointEngine.exportMusicXml(snap)
                            context.contentResolver.openOutputStream(uri)?.use {
                                it.write(xml.toByteArray(Charsets.UTF_8))
                            } ?: error("Unable to open destination MusicXML file.")
                        }
                    }
                    exportError = outcome.isFailure
                    exportStatus = if (outcome.isSuccess) {
                        "Exported Canon MusicXML (XXE-safe 4.0)."
                    } else {
                        outcome.exceptionOrNull()?.message ?: "MusicXML export failed."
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
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(CadenceSurfaceRecessed)
                .border(1.dp, CadenceCardBorder, RoundedCornerShape(10.dp))
                .padding(3.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            listOf(false to "Canon Studio", true to "Double Counterpoint").forEach { (isDc, label) ->
                val sel = doubleCounterpointMode == isDc
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (sel) CadenceSelectedTint else CadenceSurfaceRecessed)
                        .border(1.dp, if (sel) CadenceSecondary else CadenceSurfaceRecessed, RoundedCornerShape(8.dp))
                        .clickable {
                            haptics.keyTap()
                            doubleCounterpointMode = isDc
                        }
                        .padding(vertical = 8.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = if (sel) CadenceSecondary else CadenceOnSurfaceVariant,
                        maxLines = 1,
                    )
                }
            }
        }

        if (doubleCounterpointMode) {
            DoubleCounterpointSection(
                onPlayProgression = onPlayProgression,
                onPlaySuccessChime = onPlaySuccessChime,
                onPlayErrorTone = onPlayErrorTone,
                onRecordXpBonus = onRecordXpBonus,
            )
        } else {
            // 1. Imitative Canon Studio
            CadenceCard(borderColor = CadencePrimary.copy(alpha = 0.28f)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "CANON & INVERTIBLE COUNTERPOINT STUDIO",
                        style = MaterialTheme.typography.labelSmall.copy(
                            letterSpacing = 0.8.sp,
                            fontWeight = FontWeight.Bold,
                        ),
                        color = CadenceSecondary,
                    )
                    Text(
                        text = "${activePreset.label} • ${canonType.label}",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = CadenceOnSurface,
                    )
                }
                CadenceTagChip(text = "Delay ${canonScore.entryDelaySteps}b", accent = CadenceAmberGold)
            }

            Spacer(modifier = Modifier.height(4.dp))
            Text(text = canonType.description, style = MaterialTheme.typography.bodySmall, color = CadenceOnSurfaceVariant)

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                CanonCounterpointEngine.presets.forEachIndexed { idx, p ->
                    val selected = idx == presetIdx
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(if (selected) CadenceSelectedTint else CadenceSurfaceFloating)
                            .border(1.dp, if (selected) CadencePrimary else CadenceCardBorder, CircleShape)
                            .clickable {
                                haptics.keyTap()
                                presetIdx = idx
                            }
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                    ) {
                        Text(
                            text = p.label,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = if (selected) CadencePrimary else CadenceOnSurfaceVariant,
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                CanonType.entries.forEach { t ->
                    val selected = t == canonType
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (selected) CadenceSecondary.copy(alpha = 0.2f) else CadenceSurfaceRecessed)
                            .border(1.dp, if (selected) CadenceSecondary else CadenceCardBorder, RoundedCornerShape(8.dp))
                            .clickable {
                                haptics.keyTap()
                                canonType = t
                            }
                            .padding(horizontal = 9.dp, vertical = 6.dp),
                    ) {
                        Text(
                            text = t.label,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium),
                            color = if (selected) CadenceSecondary else CadenceOnSurfaceVariant,
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            CanonPianoRollCanvas(
                score = canonScore,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(112.dp),
            )

            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("Amber = Dux", style = MaterialTheme.typography.labelSmall, color = CadenceAmberGold)
                    Text("Teal = Comes", style = MaterialTheme.typography.labelSmall, color = CadenceSecondary)
                }
                if (canonType != CanonType.Retrograde) {
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        listOf(1, 2, 3).forEach { delayOpt ->
                            val sel = delayOpt == entryDelay
                            Text(
                                text = "${delayOpt}b",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = if (sel) CadencePrimary else CadenceOnSurfaceVariant,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(5.dp))
                                    .background(if (sel) CadenceSelectedTint else CadenceSurfaceRecessed)
                                    .clickable {
                                        haptics.keyTap()
                                        entryDelay = delayOpt
                                    }
                                    .padding(horizontal = 6.dp, vertical = 2.dp),
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Button(
                onClick = {
                    haptics.keyTap()
                    onPlayProgression(canonScore.playbackChords, 440)
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(containerColor = CadencePrimary, contentColor = CadenceOnPrimary),
            ) {
                Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Hear Canon (${canonType.label})", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
            }

            Spacer(modifier = Modifier.height(6.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedButton(
                    onClick = {
                        haptics.keyTap()
                        if (midiLauncher != null) {
                            midiLauncher.launch("canon-${activePreset.id}-${canonType.id}.mid")
                        } else {
                            exportError = false
                            exportStatus = "MIDI picker unavailable in test preview."
                        }
                    },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 8.dp),
                ) {
                    Icon(Icons.Filled.AudioFile, contentDescription = null, modifier = Modifier.size(15.dp), tint = CadenceSecondary)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Export Canon .mid", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = CadenceSecondary, maxLines = 1, softWrap = false)
                }
                OutlinedButton(
                    onClick = {
                        haptics.keyTap()
                        if (xmlLauncher != null) {
                            xmlLauncher.launch("canon-${activePreset.id}-${canonType.id}.musicxml")
                        } else {
                            exportError = false
                            exportStatus = "MusicXML picker unavailable in test preview."
                        }
                    },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 8.dp),
                ) {
                    Icon(Icons.Filled.Description, contentDescription = null, modifier = Modifier.size(15.dp), tint = CadenceSecondary)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Export Canon .xml", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = CadenceSecondary, maxLines = 1, softWrap = false)
                }
            }

            exportStatus?.let { msg ->
                Spacer(modifier = Modifier.height(4.dp))
                Text(text = msg, style = MaterialTheme.typography.bodySmall, color = if (exportError) CadenceErrorVivid else CadenceEmerald)
            }
        }

        // 2. Double Counterpoint Invertibility Checker
        CadenceCard(
            borderColor = if (invertibleReport.isCleanlyInvertible) CadenceEmerald.copy(alpha = 0.35f) else CadenceAmberGold.copy(alpha = 0.35f),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Invertible Counterpoint Checker",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = CadenceOnSurface,
                    modifier = Modifier.weight(1f),
                )
                CadenceTagChip(
                    text = "${invertibleReport.scorePercent}% Clean",
                    accent = if (invertibleReport.isCleanlyInvertible) CadenceEmerald else CadenceAmberGold,
                )
            }

            Spacer(modifier = Modifier.height(4.dp))
            Text(text = invInterval.ruleSummary, style = MaterialTheme.typography.bodySmall, color = CadenceOnSurfaceVariant)
            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                InvertibleInterval.entries.forEach { opt ->
                    val selected = opt == invInterval
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (selected) CadenceSelectedTint else CadenceSurfaceRecessed)
                            .border(1.dp, if (selected) CadencePrimary else CadenceCardBorder, RoundedCornerShape(8.dp))
                            .clickable {
                                haptics.keyTap()
                                invInterval = opt
                            }
                            .padding(vertical = 7.dp, horizontal = 4.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = opt.label,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium),
                            color = if (selected) CadencePrimary else CadenceOnSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                invertibleReport.stepAudits.forEach { audit ->
                    val ok = audit.issueNote == null
                    Column(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (ok) CadenceEmerald.copy(alpha = 0.14f) else CadenceErrorVivid.copy(alpha = 0.14f))
                            .border(1.dp, if (ok) CadenceEmerald else CadenceErrorVivid, RoundedCornerShape(8.dp))
                            .padding(horizontal = 8.dp, vertical = 5.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text(
                            text = audit.origIntervalLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = CadenceOnSurfaceVariant,
                        )
                        Text(
                            text = "↓",
                            style = MaterialTheme.typography.labelSmall,
                            color = CadenceSecondary,
                        )
                        Text(
                            text = audit.invIntervalLabel,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = if (ok) CadenceEmerald else CadenceErrorVivid,
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = invertibleReport.summary,
                style = MaterialTheme.typography.bodySmall,
                color = if (invertibleReport.isCleanlyInvertible) CadenceEmerald else CadenceAmberGold,
            )

            Spacer(modifier = Modifier.height(8.dp))
            OutlinedButton(
                onClick = {
                    haptics.keyTap()
                    onPlayProgression(invertibleReport.invertedChords, 460)
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
            ) {
                Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(15.dp), tint = CadenceSecondary)
                Spacer(modifier = Modifier.width(6.dp))
                Text("Hear Inverted Voices (${invInterval.label})", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = CadenceSecondary)
            }
        }
        }
    }
}

@Composable
private fun CanonPianoRollCanvas(
    score: CanonScore,
    modifier: Modifier = Modifier,
) {
    val gridColor = CadenceOutline.copy(alpha = 0.25f)
    val duxColor = CadenceAmberGold
    val comesColor = CadenceSecondary

    Canvas(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(CadenceSurfaceRecessed)
            .border(1.dp, CadenceCardBorder, RoundedCornerShape(10.dp))
            .padding(8.dp),
    ) {
        val allNotes = (score.duxAligned.filterNotNull() + score.comesAligned.filterNotNull())
        if (allNotes.isEmpty()) return@Canvas
        val minM = (allNotes.minOrNull() ?: 48) - 2
        val maxM = (allNotes.maxOrNull() ?: 84) + 2
        val span = (maxM - minM).coerceAtLeast(12).toFloat()
        val totalCols = score.duxAligned.size.coerceAtLeast(1)
        val colW = size.width / totalCols.toFloat()

        for (c in 0..totalCols) {
            val x = c * colW
            drawLine(gridColor, Offset(x, 0f), Offset(x, size.height), strokeWidth = 1f)
        }

        fun yForMidi(midi: Int): Float {
            val frac = (midi - minM).toFloat() / span
            return size.height - 10f - frac * (size.height - 20f)
        }

        score.duxAligned.forEachIndexed { idx, midi ->
            if (midi != null) {
                drawRoundRect(
                    color = duxColor,
                    topLeft = Offset(idx * colW + 2f, yForMidi(midi) - 4f),
                    size = Size((colW - 4f).coerceAtLeast(4f), 8f),
                    cornerRadius = CornerRadius(4f, 4f),
                )
            }
        }
        score.comesAligned.forEachIndexed { idx, midi ->
            if (midi != null) {
                drawRoundRect(
                    color = comesColor,
                    topLeft = Offset(idx * colW + 2f, yForMidi(midi) + 5f),
                    size = Size((colW - 4f).coerceAtLeast(4f), 8f),
                    cornerRadius = CornerRadius(4f, 4f),
                )
            }
        }
    }
}
