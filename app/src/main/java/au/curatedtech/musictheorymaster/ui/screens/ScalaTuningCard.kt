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
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.FileOpen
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
import au.curatedtech.musictheorymaster.model.ScalaParseResult
import au.curatedtech.musictheorymaster.model.ScalaScale
import au.curatedtech.musictheorymaster.model.ScalaTuningEngine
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
import java.util.Locale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun ScalaTuningCard(
    concertA4Hz: Int = 440,
    onPlayFrequencies: (List<Double>, Boolean) -> Unit = { _, _ -> },
    modifier: Modifier = Modifier,
) {
    val haptics = rememberCadenceHaptics()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val isInspection = LocalInspectionMode.current
    val hasRegistryOwner = LocalActivityResultRegistryOwner.current != null

    var presetIdx by remember { mutableIntStateOf(0) }
    var sclEditorText by remember { mutableStateOf(ScalaTuningEngine.presets.first().sclText) }
    var activeScale by remember {
        mutableStateOf(
            (ScalaTuningEngine.parse(ScalaTuningEngine.presets.first().sclText) as ScalaParseResult.Success).scale,
        )
    }
    var statusMessage by remember { mutableStateOf<String?>(null) }
    var statusIsError by remember { mutableStateOf(false) }

    val scaleFreqs = remember(activeScale, concertA4Hz) {
        ScalaTuningEngine.toFrequenciesHz(activeScale, concertA4Hz)
    }

    val openSclLauncher = if (!isInspection && hasRegistryOwner) {
        rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
            if (uri != null) {
                scope.launch {
                    val outcome = withContext(Dispatchers.IO) {
                        runCatching {
                            val raw = context.contentResolver.openInputStream(uri)?.use { stream ->
                                ScalaTuningEngine.readBoundedUtf8(stream).getOrThrow()
                            } ?: error("Unable to open Scala file.")
                            raw to ScalaTuningEngine.parse(raw)
                        }
                    }
                    if (outcome.isSuccess) {
                        val (rawText, parsed) = outcome.getOrThrow()
                        sclEditorText = rawText
                        when (parsed) {
                            is ScalaParseResult.Success -> {
                                activeScale = parsed.scale
                                statusIsError = false
                                statusMessage = "Imported .scl: ${parsed.scale.description} (${parsed.scale.degrees.size} tones)."
                            }
                            is ScalaParseResult.Failure -> {
                                statusIsError = true
                                statusMessage = parsed.reason
                            }
                        }
                    } else {
                        statusIsError = true
                        statusMessage = outcome.exceptionOrNull()?.message ?: "Scala import failed."
                    }
                }
            }
        }
    } else {
        null
    }

    val saveSclLauncher = if (!isInspection && hasRegistryOwner) {
        rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("text/plain")) { uri ->
            if (uri != null) {
                val snap: ScalaScale = activeScale
                scope.launch {
                    val outcome = withContext(Dispatchers.IO) {
                        runCatching {
                            val content = ScalaTuningEngine.exportScl(snap)
                            context.contentResolver.openOutputStream(uri)?.use {
                                it.write(content.toByteArray(Charsets.UTF_8))
                            } ?: error("Unable to open destination .scl file.")
                            content.length
                        }
                    }
                    statusIsError = outcome.isFailure
                    statusMessage = if (outcome.isSuccess) {
                        "Exported canonical Scala .scl (${outcome.getOrThrow()} chars)."
                    } else {
                        outcome.exceptionOrNull()?.message ?: "Scala export failed."
                    }
                }
            }
        }
    } else {
        null
    }

    val saveWavLauncher = if (!isInspection && hasRegistryOwner) {
        rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("audio/wav")) { uri ->
            if (uri != null) {
                val snap = activeScale
                val a4Snap = concertA4Hz
                scope.launch {
                    val outcome = withContext(Dispatchers.IO) {
                        runCatching {
                            val wav = ScalaTuningEngine.exportWav(snap, a4Snap, arpeggiated = true).getOrThrow()
                            context.contentResolver.openOutputStream(uri)?.use { it.write(wav) }
                                ?: error("Unable to open destination WAV file.")
                            wav.size
                        }
                    }
                    statusIsError = outcome.isFailure
                    statusMessage = if (outcome.isSuccess) {
                        "Exported Scala .wav (${outcome.getOrThrow()} B)."
                    } else {
                        outcome.exceptionOrNull()?.message ?: "Scala WAV export failed."
                    }
                }
            }
        }
    } else {
        null
    }

    CadenceCard(
        modifier = modifier,
        borderColor = CadenceAmberGold.copy(alpha = 0.28f),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = "Offline Scala (.scl) Tuning Studio",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = CadenceOnSurface,
                modifier = Modifier.weight(1f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(modifier = Modifier.width(8.dp))
            CadenceTagChip(text = "${activeScale.degrees.size} tones", accent = CadenceEmerald)
        }

        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "Hardened linear Scala (.scl) parser (8 KB cap, ReDoS-safe, BiDi-sanitized). Inspect ratios, cents, and render WAV.",
            style = MaterialTheme.typography.bodySmall,
            color = CadenceOnSurfaceVariant,
        )

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            ScalaTuningEngine.presets.forEachIndexed { idx, preset ->
                val selected = idx == presetIdx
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
                            presetIdx = idx
                            sclEditorText = preset.sclText
                            val res = ScalaTuningEngine.parse(preset.sclText)
                            if (res is ScalaParseResult.Success) {
                                activeScale = res.scale
                                statusIsError = false
                                statusMessage = "Loaded preset: ${res.scale.description}"
                            }
                        }
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                ) {
                    Text(
                        text = preset.label,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        ),
                        color = if (selected) CadencePrimary else CadenceOnSurfaceVariant,
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = sclEditorText,
            onValueChange = { next ->
                if (next.length <= ScalaTuningEngine.MAX_SCL_BYTES) {
                    sclEditorText = next
                }
            },
            label = { Text("Scala .scl Source") },
            textStyle = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
            minLines = 5,
            maxLines = 8,
            modifier = Modifier.fillMaxWidth(),
        )

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            OutlinedButton(
                onClick = {
                    haptics.keyTap()
                    when (val parsed = ScalaTuningEngine.parse(sclEditorText)) {
                        is ScalaParseResult.Success -> {
                            activeScale = parsed.scale
                            statusIsError = false
                            statusMessage = "Parsed OK: ${parsed.scale.description} (${parsed.scale.degrees.size} degrees)."
                        }
                        is ScalaParseResult.Failure -> {
                            statusIsError = true
                            statusMessage = parsed.reason
                        }
                    }
                },
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(10.dp),
                contentPadding = PaddingValues(horizontal = 6.dp, vertical = 8.dp),
            ) {
                Icon(Icons.Filled.CheckCircle, contentDescription = null, modifier = Modifier.size(15.dp), tint = CadenceEmerald)
                Spacer(modifier = Modifier.width(4.dp))
                Text("Parse & Audit", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = CadenceEmerald)
            }

            Button(
                onClick = {
                    haptics.keyTap()
                    onPlayFrequencies(scaleFreqs, true)
                },
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(10.dp),
                contentPadding = PaddingValues(horizontal = 6.dp, vertical = 8.dp),
                colors = ButtonDefaults.buttonColors(containerColor = CadencePrimary, contentColor = CadenceOnPrimary),
            ) {
                Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(15.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Audition Tuning", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold))
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            OutlinedButton(
                onClick = {
                    haptics.keyTap()
                    if (openSclLauncher != null) {
                        openSclLauncher.launch(arrayOf("*/*"))
                    } else {
                        statusIsError = false
                        statusMessage = "Document picker unavailable in test preview."
                    }
                },
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(9.dp),
                contentPadding = PaddingValues(horizontal = 4.dp, vertical = 7.dp),
            ) {
                Icon(Icons.Filled.FileOpen, contentDescription = null, modifier = Modifier.size(14.dp), tint = CadenceSecondary)
                Spacer(modifier = Modifier.width(3.dp))
                Text("Import .scl", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = CadenceSecondary, maxLines = 1)
            }
            OutlinedButton(
                onClick = {
                    haptics.keyTap()
                    if (saveSclLauncher != null) {
                        saveSclLauncher.launch("tuning-scale.scl")
                    } else {
                        statusIsError = false
                        statusMessage = "Save picker unavailable in test preview."
                    }
                },
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(9.dp),
                contentPadding = PaddingValues(horizontal = 4.dp, vertical = 7.dp),
            ) {
                Icon(Icons.Filled.Description, contentDescription = null, modifier = Modifier.size(14.dp), tint = CadenceSecondary)
                Spacer(modifier = Modifier.width(3.dp))
                Text("Export .scl", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = CadenceSecondary, maxLines = 1)
            }
            OutlinedButton(
                onClick = {
                    haptics.keyTap()
                    if (saveWavLauncher != null) {
                        saveWavLauncher.launch("scala-tuning.wav")
                    } else {
                        statusIsError = false
                        statusMessage = "WAV picker unavailable in test preview."
                    }
                },
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(9.dp),
                contentPadding = PaddingValues(horizontal = 4.dp, vertical = 7.dp),
            ) {
                Icon(Icons.Filled.AudioFile, contentDescription = null, modifier = Modifier.size(14.dp), tint = CadenceAmberGold)
                Spacer(modifier = Modifier.width(3.dp))
                Text("Export .wav", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = CadenceAmberGold, maxLines = 1)
            }
        }

        statusMessage?.let { msg ->
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = msg,
                style = MaterialTheme.typography.bodySmall,
                color = if (statusIsError) CadenceErrorVivid else CadenceEmerald,
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Active Degree Breakdown Table (capped to clean display of parsed degrees)
        Text(
            text = "Audited Scale Degrees — ${activeScale.description}",
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
            color = CadenceOnSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Spacer(modifier = Modifier.height(5.dp))
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(CadenceSurfaceFloating)
                .border(1.dp, CadenceCardBorder, RoundedCornerShape(10.dp))
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            val baseC4 = scaleFreqs.firstOrNull() ?: 261.63
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("0 (1/1 Root)", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = CadenceAmberGold)
                Text("0.0¢", style = MaterialTheme.typography.labelSmall, color = CadenceOnSurfaceVariant)
                Text(String.format(Locale.US, "%.2f Hz", baseC4), style = MaterialTheme.typography.labelSmall, color = CadenceSecondary)
            }
            activeScale.degrees.take(10).forEachIndexed { idx, deg ->
                val hz = scaleFreqs.getOrNull(idx + 1) ?: (baseC4 * deg.ratio)
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(
                        text = "${deg.index}. ${deg.rawToken}",
                        style = MaterialTheme.typography.bodySmall,
                        color = CadenceOnSurface,
                        modifier = Modifier.weight(1f),
                    )
                    Text(
                        text = String.format(Locale.US, "%.1f¢", deg.cents),
                        style = MaterialTheme.typography.labelSmall,
                        color = CadenceOnSurfaceVariant,
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = String.format(Locale.US, "%.2f Hz", hz),
                        style = MaterialTheme.typography.labelSmall,
                        color = CadenceSecondary,
                    )
                }
            }
            if (activeScale.degrees.size > 10) {
                Text(
                    text = "+${activeScale.degrees.size - 10} more degrees verified (all ${activeScale.degrees.size} audible & exportable)",
                    style = MaterialTheme.typography.labelSmall,
                    color = CadenceOnSurfaceVariant,
                )
            }
        }
    }
}
