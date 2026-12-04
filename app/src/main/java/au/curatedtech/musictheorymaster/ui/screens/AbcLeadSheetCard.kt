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
import androidx.compose.material.icons.filled.AudioFile
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import au.curatedtech.musictheorymaster.audio.SafeWavExporter
import au.curatedtech.musictheorymaster.audio.SynthVoice
import au.curatedtech.musictheorymaster.midi.AbcNotationEngine
import au.curatedtech.musictheorymaster.midi.AbcParseResult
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
fun AbcLeadSheetCard(
    selectedVoice: SynthVoice = SynthVoice.AcousticGrand,
    concertA4Hz: Int = 440,
    onPlayProgression: (List<List<Int>>) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val haptics = rememberCadenceHaptics()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val isInspection = LocalInspectionMode.current
    val hasRegistryOwner = LocalActivityResultRegistryOwner.current != null

    var activePresetId by remember { mutableStateOf(AbcNotationEngine.presets.first().id) }
    var abcText by remember { mutableStateOf(AbcNotationEngine.presets.first().abcText) }
    var statusMessage by remember { mutableStateOf<String?>(null) }
    var statusError by remember { mutableStateOf(false) }

    val parseResult = remember(abcText) { AbcNotationEngine.parse(abcText) }
    val parsedScore = (parseResult as? AbcParseResult.Success)?.score

    val midiLauncher = if (!isInspection && hasRegistryOwner) {
        rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("audio/midi")) { uri ->
            val snap = parsedScore
            if (uri != null && snap != null) {
                scope.launch {
                    val outcome = withContext(Dispatchers.IO) {
                        runCatching {
                            val bytes = AbcNotationEngine.exportMidi(snap)
                            context.contentResolver.openOutputStream(uri)?.use { it.write(bytes) }
                                ?: error("Unable to open destination MIDI file.")
                            bytes.size
                        }
                    }
                    statusError = outcome.isFailure
                    statusMessage = if (outcome.isSuccess) {
                        "Exported ABC MIDI (${outcome.getOrThrow()} B)."
                    } else {
                        outcome.exceptionOrNull()?.message ?: "ABC MIDI export failed."
                    }
                }
            }
        }
    } else {
        null
    }

    val xmlLauncher = if (!isInspection && hasRegistryOwner) {
        rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/vnd.recordare.musicxml+xml")) { uri ->
            val snap = parsedScore
            if (uri != null && snap != null) {
                scope.launch {
                    val outcome = withContext(Dispatchers.IO) {
                        runCatching {
                            val xml = AbcNotationEngine.exportMusicXml(snap)
                            context.contentResolver.openOutputStream(uri)?.use {
                                it.write(xml.toByteArray(Charsets.UTF_8))
                            } ?: error("Unable to open destination MusicXML file.")
                        }
                    }
                    statusError = outcome.isFailure
                    statusMessage = if (outcome.isSuccess) {
                        "Exported ABC MusicXML (XXE-safe 4.0)."
                    } else {
                        outcome.exceptionOrNull()?.message ?: "ABC MusicXML export failed."
                    }
                }
            }
        }
    } else {
        null
    }

    val wavLauncher = if (!isInspection && hasRegistryOwner) {
        rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("audio/wav")) { uri ->
            val snap = parsedScore
            val snapVoice = selectedVoice
            val snapA4 = concertA4Hz.toDouble()
            if (uri != null && snap != null) {
                scope.launch {
                    val outcome = withContext(Dispatchers.IO) {
                        runCatching {
                            val wav = AbcNotationEngine.exportWav(snap, snapVoice, snapA4).getOrThrow()
                            context.contentResolver.openOutputStream(uri)?.use { it.write(wav) }
                                ?: error("Unable to open destination WAV file.")
                            wav.size
                        }
                    }
                    statusError = outcome.isFailure
                    statusMessage = if (outcome.isSuccess) {
                        "Bounced ABC WAV (${(outcome.getOrThrow() / 1024).coerceAtLeast(1)} KB)."
                    } else {
                        outcome.exceptionOrNull()?.message ?: "ABC WAV export failed."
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
                    text = "OFFLINE ABC NOTATION LEAD-SHEET",
                    style = MaterialTheme.typography.labelSmall.copy(
                        letterSpacing = 0.8.sp,
                        fontWeight = FontWeight.Bold,
                    ),
                    color = CadenceSecondary,
                )
                Text(
                    text = parsedScore?.title ?: "ABC Lead-Sheet Parser",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = CadenceOnSurface,
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            CadenceTagChip(text = "Linear Parser", accent = CadenceEmerald)
        }

        Spacer(modifier = Modifier.height(6.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            AbcNotationEngine.presets.forEach { preset ->
                val selected = preset.id == activePresetId
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(if (selected) CadenceSelectedTint else CadenceSurfaceFloating)
                        .border(1.dp, if (selected) CadencePrimary else CadenceCardBorder, CircleShape)
                        .clickable {
                            haptics.keyTap()
                            activePresetId = preset.id
                            abcText = preset.abcText
                            statusMessage = null
                        }
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                ) {
                    Text(
                        text = preset.shortLabel,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = if (selected) CadencePrimary else CadenceOnSurfaceVariant,
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = abcText,
            onValueChange = { next ->
                if (next.length <= 4096) {
                    abcText = next
                    statusMessage = null
                }
            },
            label = { Text("ABC Tune (T: / M: / K: / \"Chord\" Notes)") },
            minLines = 4,
            maxLines = 6,
            textStyle = MaterialTheme.typography.bodySmall,
            modifier = Modifier.fillMaxWidth(),
        )

        Spacer(modifier = Modifier.height(8.dp))

        when (parseResult) {
            is AbcParseResult.Success -> {
                val s = parseResult.score
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(9.dp))
                        .background(CadenceSurfaceRecessed)
                        .border(1.dp, CadenceEmerald.copy(alpha = 0.45f), RoundedCornerShape(9.dp))
                        .padding(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(
                        text = "Meter ${s.meter} • Key ${s.keySignature} • ${s.defaultBpm} BPM • ${s.melodyMidis.size} notes",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = CadenceEmerald,
                    )
                    if (s.chordSymbols.isNotEmpty()) {
                        Text(
                            text = "Lead Symbols: ${s.chordSymbols.joinToString("  •  ")}",
                            style = MaterialTheme.typography.labelSmall,
                            color = CadenceAmberGold,
                        )
                    }
                }
            }
            is AbcParseResult.Failure -> {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(9.dp))
                        .background(CadenceSurfaceRecessed)
                        .border(1.dp, CadenceErrorVivid, RoundedCornerShape(9.dp))
                        .padding(8.dp),
                ) {
                    Text(
                        text = parseResult.reason,
                        style = MaterialTheme.typography.bodySmall,
                        color = CadenceErrorVivid,
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Button(
            onClick = {
                parsedScore?.let { s ->
                    haptics.confirm()
                    onPlayProgression(s.melodyMidis.take(32).map { listOf(it) })
                }
            },
            enabled = parsedScore != null,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(10.dp),
            contentPadding = PaddingValues(vertical = 10.dp),
            colors = ButtonDefaults.buttonColors(containerColor = CadencePrimary, contentColor = CadenceOnPrimary),
        ) {
            Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("Audition ABC", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
        }

        Spacer(modifier = Modifier.height(6.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            OutlinedButton(
                onClick = {
                    val snap = parsedScore ?: return@OutlinedButton
                    haptics.keyTap()
                    if (midiLauncher != null) {
                        midiLauncher.launch(SafeWavExporter.sanitizeExportFileName(snap.title).replace(".wav", ".mid"))
                    } else {
                        statusError = false
                        statusMessage = "MIDI picker unavailable in test preview."
                    }
                },
                enabled = parsedScore != null,
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(10.dp),
                contentPadding = PaddingValues(horizontal = 4.dp, vertical = 8.dp),
            ) {
                Icon(Icons.Filled.AudioFile, contentDescription = null, modifier = Modifier.size(13.dp), tint = CadenceSecondary)
                Spacer(modifier = Modifier.width(3.dp))
                Text("ABC .mid", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = CadenceSecondary, maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis)
            }
            OutlinedButton(
                onClick = {
                    val snap = parsedScore ?: return@OutlinedButton
                    haptics.keyTap()
                    if (xmlLauncher != null) {
                        xmlLauncher.launch(SafeWavExporter.sanitizeExportFileName(snap.title).replace(".wav", ".musicxml"))
                    } else {
                        statusError = false
                        statusMessage = "MusicXML picker unavailable in test preview."
                    }
                },
                enabled = parsedScore != null,
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(10.dp),
                contentPadding = PaddingValues(horizontal = 4.dp, vertical = 8.dp),
            ) {
                Icon(Icons.Filled.Description, contentDescription = null, modifier = Modifier.size(13.dp), tint = CadenceSecondary)
                Spacer(modifier = Modifier.width(3.dp))
                Text("ABC .xml", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = CadenceSecondary, maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis)
            }
            OutlinedButton(
                onClick = {
                    val snap = parsedScore ?: return@OutlinedButton
                    haptics.keyTap()
                    if (wavLauncher != null) {
                        wavLauncher.launch(SafeWavExporter.sanitizeExportFileName(snap.title))
                    } else {
                        statusError = false
                        statusMessage = "WAV picker unavailable in test preview."
                    }
                },
                enabled = parsedScore != null,
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(10.dp),
                contentPadding = PaddingValues(horizontal = 4.dp, vertical = 8.dp),
            ) {
                Icon(Icons.Filled.AudioFile, contentDescription = null, modifier = Modifier.size(13.dp), tint = CadenceAmberGold)
                Spacer(modifier = Modifier.width(3.dp))
                Text("ABC .wav", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = CadenceAmberGold, maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis)
            }
        }

        statusMessage?.let { msg ->
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = msg,
                style = MaterialTheme.typography.bodySmall,
                color = if (statusError) CadenceErrorVivid else CadenceEmerald,
            )
        }
    }
}
