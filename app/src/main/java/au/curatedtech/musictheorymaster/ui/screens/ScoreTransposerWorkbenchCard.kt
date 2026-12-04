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
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.UploadFile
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
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import au.curatedtech.musictheorymaster.midi.SafeScoreImporter
import au.curatedtech.musictheorymaster.midi.ScoreTransposeResult
import au.curatedtech.musictheorymaster.midi.ScoreTransposerWorkbench
import au.curatedtech.musictheorymaster.midi.TransposeTargetInstrument
import au.curatedtech.musictheorymaster.midi.TransposerDemoPreset
import au.curatedtech.musictheorymaster.midi.VoiceSplitMode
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
fun ScoreTransposerWorkbenchCard(
    onPlayProgression: (List<List<Int>>) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val haptics = rememberCadenceHaptics()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val isInspection = LocalInspectionMode.current
    val hasRegistryOwner = LocalActivityResultRegistryOwner.current != null

    var selectedPreset by remember { mutableStateOf(TransposerDemoPreset.ChoraleCMajor) }
    var externalBytes by remember { mutableStateOf<ByteArray?>(null) }
    var semitoneShift by remember { mutableIntStateOf(2) }
    var splitMode by remember { mutableStateOf(VoiceSplitMode.FullScore) }
    var statusText by remember { mutableStateOf<String?>(null) }
    var isErrorStatus by remember { mutableStateOf(false) }

    val result = remember(selectedPreset, externalBytes, semitoneShift, splitMode) {
        val raw = externalBytes
        if (raw != null) {
            ScoreTransposerWorkbench.transformBytes(raw, semitoneShift, splitMode)
        } else {
            ScoreTransposerWorkbench.transformPreset(selectedPreset, semitoneShift, splitMode)
        }
    }
    val report = (result as? ScoreTransposeResult.Success)?.report

    val importLauncher = if (!isInspection && hasRegistryOwner) {
        rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
            if (uri != null) {
                scope.launch {
                    val outcome = withContext(Dispatchers.IO) {
                        runCatching {
                            context.contentResolver.openInputStream(uri)?.use { stream ->
                                SafeScoreImporter.readBoundedBytes(stream)
                            } ?: Result.failure(IllegalArgumentException("Unable to open selected score file."))
                        }.getOrElse { Result.failure(it) }
                    }
                    outcome.fold(
                        onSuccess = { bytes ->
                            val check = withContext(Dispatchers.Default) {
                                ScoreTransposerWorkbench.transformBytes(bytes, semitoneShift, splitMode)
                            }
                            when (check) {
                                is ScoreTransposeResult.Success -> {
                                    externalBytes = bytes
                                    isErrorStatus = false
                                    statusText = "Imported ${check.report.sourceTitle} safely (${bytes.size} B)."
                                }
                                is ScoreTransposeResult.Failure -> {
                                    isErrorStatus = true
                                    statusText = check.reason
                                }
                            }
                        },
                        onFailure = { err ->
                            isErrorStatus = true
                            statusText = err.message ?: "Score import failed."
                        },
                    )
                }
            }
        }
    } else {
        null
    }

    val midiLauncher = if (!isInspection && hasRegistryOwner) {
        rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("audio/midi")) { uri ->
            val snap = report
            if (uri != null && snap != null) {
                scope.launch {
                    val out = withContext(Dispatchers.IO) {
                        runCatching {
                            context.contentResolver.openOutputStream(uri)?.use { it.write(snap.midiBytes) }
                                ?: error("Unable to open MIDI output.")
                            snap.midiBytes.size
                        }
                    }
                    isErrorStatus = out.isFailure
                    statusText = if (out.isSuccess) {
                        "Exported transposed .mid (${out.getOrThrow()} B)."
                    } else {
                        out.exceptionOrNull()?.message ?: "MIDI export failed."
                    }
                }
            }
        }
    } else {
        null
    }

    val xmlLauncher = if (!isInspection && hasRegistryOwner) {
        rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/vnd.recordare.musicxml+xml")) { uri ->
            val snap = report
            if (uri != null && snap != null) {
                scope.launch {
                    val out = withContext(Dispatchers.IO) {
                        runCatching {
                            context.contentResolver.openOutputStream(uri)?.use {
                                it.write(snap.musicXmlText.toByteArray(Charsets.UTF_8))
                            } ?: error("Unable to open MusicXML output.")
                        }
                    }
                    isErrorStatus = out.isFailure
                    statusText = if (out.isSuccess) {
                        "Exported clean transposed MusicXML (XXE-free)."
                    } else {
                        out.exceptionOrNull()?.message ?: "MusicXML export failed."
                    }
                }
            }
        }
    } else {
        null
    }

    CadenceCard(modifier = modifier) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "OFFLINE SCORE TRANSPOSER & PART SPLITTER",
                    style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.7.sp, fontWeight = FontWeight.Bold),
                    color = CadenceSecondary,
                )
                Text(
                    text = "Score Key-Transposer & Voice Extractor",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = CadenceOnSurface,
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            CadenceTagChip(
                text = if (semitoneShift >= 0) "+${semitoneShift}st" else "${semitoneShift}st",
                accent = CadenceAmberGold,
            )
        }

        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Loads local .mid / .musicxml strictly via bounded XXE-safe decoding, isolates vocal/ensemble parts, shifts pitch, checks tessitura, and re-serializes cleanly.",
            style = MaterialTheme.typography.bodySmall,
            color = CadenceOnSurfaceVariant,
        )

        Spacer(modifier = Modifier.height(10.dp))

        // Import button + demo preset chips
        OutlinedButton(
            onClick = {
                haptics.keyTap()
                importLauncher?.launch(arrayOf("*/*"))
            },
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
        ) {
            Icon(Icons.Default.UploadFile, contentDescription = null, modifier = Modifier.size(15.dp), tint = CadenceAmberGold)
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "Import .mid/.xml",
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = CadenceAmberGold,
                maxLines = 1,
            )
        }

        Spacer(modifier = Modifier.height(6.dp))

        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            TransposerDemoPreset.entries.forEach { preset ->
                val sel = externalBytes == null && selectedPreset == preset
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (sel) CadenceSelectedTint else CadenceSurfaceRecessed)
                        .border(1.dp, if (sel) CadenceSecondary else CadenceCardBorder, RoundedCornerShape(8.dp))
                        .clickable {
                            haptics.keyTap()
                            externalBytes = null
                            selectedPreset = preset
                            statusText = null
                        }
                        .padding(horizontal = 9.dp, vertical = 6.dp),
                ) {
                    Text(
                        text = preset.label,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = if (sel) CadenceSecondary else CadenceOnSurfaceVariant,
                        maxLines = 1,
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Instrument transposition presets + manual +/- stepper
        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            TransposeTargetInstrument.entries.forEach { inst ->
                val sel = semitoneShift == inst.writtenDeltaSt
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (sel) CadenceSelectedTint else CadenceSurfaceRecessed)
                        .border(1.dp, if (sel) CadencePrimary else CadenceCardBorder, RoundedCornerShape(8.dp))
                        .clickable {
                            haptics.keyTap()
                            semitoneShift = inst.writtenDeltaSt
                        }
                        .padding(horizontal = 9.dp, vertical = 6.dp),
                ) {
                    Text(
                        text = inst.label,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = if (sel) CadencePrimary else CadenceOnSurfaceVariant,
                        maxLines = 1,
                    )
                }
            }
            TransposerStepChip(label = "-1 st") {
                haptics.keyTap()
                semitoneShift = (semitoneShift - 1).coerceIn(ScoreTransposerWorkbench.MIN_SHIFT, ScoreTransposerWorkbench.MAX_SHIFT)
            }
            TransposerStepChip(label = "+1 st") {
                haptics.keyTap()
                semitoneShift = (semitoneShift + 1).coerceIn(ScoreTransposerWorkbench.MIN_SHIFT, ScoreTransposerWorkbench.MAX_SHIFT)
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Voice split mode
        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            VoiceSplitMode.entries.forEach { mode ->
                val sel = splitMode == mode
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (sel) CadenceSelectedTint else CadenceSurfaceRecessed)
                        .border(1.dp, if (sel) CadenceEmerald else CadenceCardBorder, RoundedCornerShape(8.dp))
                        .clickable {
                            haptics.keyTap()
                            splitMode = mode
                        }
                        .padding(horizontal = 9.dp, vertical = 6.dp),
                ) {
                    Text(
                        text = mode.label,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = if (sel) CadenceEmerald else CadenceOnSurfaceVariant,
                        maxLines = 1,
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        if (report != null) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(CadenceSurfaceRecessed)
                    .border(1.dp, CadenceCardBorder, RoundedCornerShape(10.dp))
                    .padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "${report.sourceTitle} (${report.splitMode.label})",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = CadenceOnSurface,
                        modifier = Modifier.weight(1f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    CadenceTagChip(
                        text = "${report.lowestNoteName}–${report.highestNoteName}",
                        accent = if (report.withinComfortableTessitura) CadenceEmerald else CadenceAmberGold,
                    )
                }
                Text(
                    text = "Events: ${report.chordLabels.joinToString(" | ")}",
                    style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
                    color = CadencePrimary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = report.tessituraNote,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (report.withinComfortableTessitura) CadenceEmerald else CadenceAmberGold,
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Button(
                onClick = {
                    haptics.keyTap()
                    onPlayProgression(report.transposedChords)
                },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = CadencePrimary, contentColor = CadenceOnPrimary),
            ) {
                Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Audition Transformed", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
            }

            Spacer(modifier = Modifier.height(8.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = {
                        haptics.keyTap()
                        midiLauncher?.launch("transposed_${splitMode.id}.mid")
                    },
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                ) {
                    Icon(Icons.Default.AudioFile, contentDescription = null, modifier = Modifier.size(15.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Transposed .mid", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = CadenceSecondary, maxLines = 1)
                }
                OutlinedButton(
                    onClick = {
                        haptics.keyTap()
                        xmlLauncher?.launch("transposed_${splitMode.id}.musicxml")
                    },
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                ) {
                    Icon(Icons.Default.Description, contentDescription = null, modifier = Modifier.size(15.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Transposed .xml", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = CadenceAmberGold, maxLines = 1)
                }
            }
        } else if (result is ScoreTransposeResult.Failure) {
            Text(text = result.reason, style = MaterialTheme.typography.bodySmall, color = CadenceErrorVivid)
        }

        if (statusText != null) {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = statusText.orEmpty(),
                style = MaterialTheme.typography.labelSmall,
                color = if (isErrorStatus) CadenceErrorVivid else CadenceEmerald,
            )
        }
    }
}

@Composable
private fun TransposerStepChip(
    label: String,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(CadenceSurfaceFloating)
            .border(1.dp, CadenceCardBorder, RoundedCornerShape(8.dp))
            .clickable { onClick() }
            .padding(horizontal = 10.dp, vertical = 6.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = CadenceOnSurface,
            maxLines = 1,
        )
    }
}
