package au.curatedtech.musictheorymaster.ui.screens

import androidx.activity.compose.LocalActivityResultRegistryOwner
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.ui.unit.dp
import au.curatedtech.musictheorymaster.audio.HarmonicSeriesEngine
import au.curatedtech.musictheorymaster.audio.HistoricalTemperament
import au.curatedtech.musictheorymaster.audio.SafeWavExporter
import au.curatedtech.musictheorymaster.audio.SynthVoice
import au.curatedtech.musictheorymaster.audio.TemperamentEngine
import au.curatedtech.musictheorymaster.audio.WavBouncePreset
import au.curatedtech.musictheorymaster.ui.components.CadenceCard
import au.curatedtech.musictheorymaster.ui.components.CadenceTagChip
import au.curatedtech.musictheorymaster.ui.components.rememberCadenceHaptics
import au.curatedtech.musictheorymaster.ui.theme.CadenceCardBorder
import au.curatedtech.musictheorymaster.ui.theme.CadenceEmerald
import au.curatedtech.musictheorymaster.ui.theme.CadenceErrorVivid
import au.curatedtech.musictheorymaster.ui.theme.CadenceOnPrimary
import au.curatedtech.musictheorymaster.ui.theme.CadenceOnSurface
import au.curatedtech.musictheorymaster.ui.theme.CadenceOnSurfaceVariant
import au.curatedtech.musictheorymaster.ui.theme.CadencePrimary
import au.curatedtech.musictheorymaster.ui.theme.CadenceSecondary
import au.curatedtech.musictheorymaster.ui.theme.CadenceSelectedTint
import au.curatedtech.musictheorymaster.ui.theme.CadenceSurfaceRecessed
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun WavBounceExportCard(
    selectedVoice: SynthVoice = SynthVoice.AcousticGrand,
    concertA4Hz: Int = 440,
    onPlayProgression: (List<List<Int>>) -> Unit = {},
    onPlayFrequencies: (List<Double>, Boolean) -> Unit = { _, _ -> },
    modifier: Modifier = Modifier,
) {
    val haptics = rememberCadenceHaptics()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val isInspection = LocalInspectionMode.current
    val hasRegistryOwner = LocalActivityResultRegistryOwner.current != null

    var selectedPreset by remember { mutableStateOf(WavBouncePreset.CadenceProgression) }
    var statusMessage by remember { mutableStateOf<String?>(null) }
    var isError by remember { mutableStateOf(false) }

    val saveLauncher = if (!isInspection && hasRegistryOwner) {
        rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("audio/wav")) { uri ->
            if (uri != null) {
                val snapPreset = selectedPreset
                val snapVoice = selectedVoice
                val snapA4 = concertA4Hz.toDouble()
                scope.launch {
                    val outcome = withContext(Dispatchers.IO) {
                        runCatching {
                            val wavBytes = SafeWavExporter.renderPresetToWav(
                                preset = snapPreset,
                                voice = snapVoice,
                                concertA4Hz = snapA4,
                            ).getOrThrow()
                            context.contentResolver.openOutputStream(uri)?.use { stream ->
                                stream.write(wavBytes)
                            } ?: error("Unable to open destination WAV file.")
                            wavBytes.size
                        }
                    }
                    isError = outcome.isFailure
                    statusMessage = if (outcome.isSuccess) {
                        val kb = (outcome.getOrThrow() / 1024).coerceAtLeast(1)
                        "Bounced ${snapPreset.shortLabel} (${kb} KB, 44.1 kHz 16-bit PCM)."
                    } else {
                        outcome.exceptionOrNull()?.message ?: "WAV export failed."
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
                    text = "Offline 16-Bit .WAV Bounce",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = CadenceOnSurface,
                )
                Text(
                    text = "${selectedPreset.title} — ${selectedPreset.description}",
                    style = MaterialTheme.typography.bodySmall,
                    color = CadenceOnSurfaceVariant,
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            CadenceTagChip(text = "44.1 kHz PCM", accent = CadenceSecondary)
        }

        Spacer(modifier = Modifier.height(10.dp))

        // 2 x 2 Preset Selector Grid
        WavBouncePreset.entries.chunked(2).forEachIndexed { rIdx, rowPresets ->
            if (rIdx > 0) Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                rowPresets.forEach { preset ->
                    val active = preset == selectedPreset
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(9.dp))
                            .background(if (active) CadenceSelectedTint else CadenceSurfaceRecessed)
                            .border(1.dp, if (active) CadencePrimary else CadenceCardBorder, RoundedCornerShape(9.dp))
                            .clickable {
                                haptics.keyTap()
                                selectedPreset = preset
                            }
                            .padding(horizontal = 6.dp, vertical = 8.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = preset.shortLabel,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = if (active) CadencePrimary else CadenceOnSurfaceVariant,
                            maxLines = 1,
                            softWrap = false,
                        )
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
                    when (selectedPreset) {
                        WavBouncePreset.CadenceProgression,
                        WavBouncePreset.SatbChorale -> onPlayProgression(SafeWavExporter.previewChords(selectedPreset))
                        WavBouncePreset.JustVsTwelveTet -> {
                            val freqs = TemperamentEngine.triadFrequenciesHz(
                                rootMidi = 60,
                                minor = false,
                                temperament = HistoricalTemperament.JustIntonation5Limit,
                                concertA4Hz = concertA4Hz.toDouble(),
                            )
                            onPlayFrequencies(freqs, false)
                        }
                        WavBouncePreset.HarmonicOvertones -> {
                            val sweep = HarmonicSeriesEngine.computeSeries(36, concertA4Hz.toDouble(), count = 8).map { it.frequencyHz }
                            onPlayFrequencies(sweep, true)
                        }
                    }
                },
                modifier = Modifier.weight(0.95f),
                shape = RoundedCornerShape(10.dp),
                contentPadding = PaddingValues(horizontal = 6.dp, vertical = 10.dp),
            ) {
                Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp), tint = CadenceSecondary)
                Spacer(modifier = Modifier.width(4.dp))
                Text("Preview Clip", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = CadenceSecondary, maxLines = 1, softWrap = false)
            }
            Button(
                onClick = {
                    haptics.keyTap()
                    val fileName = SafeWavExporter.sanitizeExportFileName("mtm-${selectedPreset.id}")
                    if (saveLauncher != null) {
                        saveLauncher.launch(fileName)
                    } else {
                        isError = false
                        statusMessage = "WAV file picker unavailable in test preview."
                    }
                },
                modifier = Modifier.weight(1.15f),
                shape = RoundedCornerShape(10.dp),
                contentPadding = PaddingValues(horizontal = 6.dp, vertical = 10.dp),
                colors = ButtonDefaults.buttonColors(containerColor = CadencePrimary, contentColor = CadenceOnPrimary),
            ) {
                Icon(Icons.Filled.AudioFile, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Export .wav Clip", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), maxLines = 1, softWrap = false)
            }
        }

        statusMessage?.let { msg ->
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = msg,
                style = MaterialTheme.typography.bodySmall,
                color = if (isError) CadenceErrorVivid else CadenceEmerald,
            )
        }
    }
}
