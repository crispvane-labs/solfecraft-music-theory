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
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import au.curatedtech.musictheorymaster.audio.SpectralTimbreEngine
import au.curatedtech.musictheorymaster.audio.TimbrePreset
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
import java.util.Locale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun SpectralTimbreCard(
    concertA4Hz: Int = 440,
    onPlayFrequencies: (List<Double>, Boolean) -> Unit = { _, _ -> },
    onPlaySuccessChime: () -> Unit = {},
    onPlayErrorTone: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val haptics = rememberCadenceHaptics()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val isInspection = LocalInspectionMode.current
    val hasRegistryOwner = LocalActivityResultRegistryOwner.current != null

    var timbreSubTab by remember { mutableIntStateOf(0) }
    var selectedPreset by remember { mutableStateOf(TimbrePreset.ClarinetOdd) }
    var customWeights by remember(selectedPreset) { mutableStateOf(selectedPreset.weights) }
    var pitchIdx by remember { mutableIntStateOf(2) }
    var exportStatus by remember { mutableStateOf<String?>(null) }
    var exportError by remember { mutableStateOf(false) }

    val (_, baseHz) = SpectralTimbreEngine.basePitchOptions[
        pitchIdx.coerceIn(0, SpectralTimbreEngine.basePitchOptions.lastIndex),
    ]
    val waveformSamples = remember(customWeights) {
        SpectralTimbreEngine.sampleWaveformCycle(customWeights, sampleCount = 96)
    }
    val centroid = remember(customWeights) {
        SpectralTimbreEngine.brightnessCentroid(customWeights)
    }

    val wavLauncher = if (!isInspection && hasRegistryOwner) {
        rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("audio/wav")) { uri ->
            if (uri != null) {
                val snapW = customWeights
                val snapHz = baseHz
                val snapName = selectedPreset.id
                scope.launch {
                    val outcome = withContext(Dispatchers.IO) {
                        runCatching {
                            val wav = SpectralTimbreEngine.exportWav(snapHz, snapW, durationMs = 1_100).getOrThrow()
                            context.contentResolver.openOutputStream(uri)?.use { it.write(wav) }
                                ?: error("Unable to open destination WAV file.")
                            snapName to wav.size
                        }
                    }
                    exportError = outcome.isFailure
                    exportStatus = if (outcome.isSuccess) {
                        val (nm, sz) = outcome.getOrThrow()
                        "Exported Fourier timbre $nm .wav ($sz B)."
                    } else {
                        outcome.exceptionOrNull()?.message ?: "Timbre WAV export failed."
                    }
                }
            }
        }
    } else {
        null
    }

    CadenceCard(
        modifier = modifier,
        borderColor = CadenceSecondary.copy(alpha = 0.28f),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            listOf("Fourier Timbre", "Vocal Formants").forEachIndexed { idx, label ->
                val sel = timbreSubTab == idx
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (sel) CadenceSelectedTint else CadenceSurfaceRecessed)
                        .border(1.dp, if (sel) CadenceSecondary else CadenceCardBorder, RoundedCornerShape(8.dp))
                        .clickable {
                            haptics.keyTap()
                            timbreSubTab = idx
                        }
                        .padding(vertical = 7.dp, horizontal = 8.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = if (sel) FontWeight.Bold else FontWeight.Medium,
                        ),
                        color = if (sel) CadenceSecondary else CadenceOnSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(10.dp))
        if (timbreSubTab == 1) {
            VocalFormantSection(
                concertA4Hz = concertA4Hz,
                onPlayFrequencies = onPlayFrequencies,
                onPlaySuccessChime = onPlaySuccessChime,
                onPlayErrorTone = onPlayErrorTone,
            )
            return@CadenceCard
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = "Additive Fourier Timbre & Waveform Lab",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = CadenceOnSurface,
                modifier = Modifier.weight(1f),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(modifier = Modifier.width(8.dp))
            CadenceTagChip(
                text = String.format(Locale.US, "Centroid H%.1f", centroid),
                accent = CadenceAmberGold,
            )
        }

        Spacer(modifier = Modifier.height(4.dp))
        Text(text = selectedPreset.acousticNote, style = MaterialTheme.typography.bodySmall, color = CadenceOnSurfaceVariant)
        Spacer(modifier = Modifier.height(8.dp))

        // Preset selector
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            TimbrePreset.entries.forEach { preset ->
                val sel = preset == selectedPreset
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (sel) CadenceSelectedTint else CadenceSurfaceRecessed)
                        .border(1.dp, if (sel) CadencePrimary else CadenceCardBorder, RoundedCornerShape(8.dp))
                        .clickable {
                            haptics.keyTap()
                            selectedPreset = preset
                        }
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                ) {
                    Text(
                        text = preset.label,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = if (sel) FontWeight.Bold else FontWeight.Medium),
                        color = if (sel) CadencePrimary else CadenceOnSurfaceVariant,
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        // Fundamental selector
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            SpectralTimbreEngine.basePitchOptions.forEachIndexed { idx, (lbl, _) ->
                val sel = idx == pitchIdx
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(7.dp))
                        .background(if (sel) CadenceSecondary.copy(alpha = 0.2f) else CadenceSurfaceFloating)
                        .border(1.dp, if (sel) CadenceSecondary else CadenceCardBorder, RoundedCornerShape(7.dp))
                        .clickable {
                            haptics.keyTap()
                            pitchIdx = idx
                        }
                        .padding(horizontal = 9.dp, vertical = 5.dp),
                ) {
                    Text(lbl, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = if (sel) CadenceSecondary else CadenceOnSurfaceVariant)
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Waveform Oscilloscope & Spectrum Bars
        OscilloscopeAndSpectrumCanvas(
            waveform = waveformSamples,
            weights = customWeights,
            modifier = Modifier
                .fillMaxWidth()
                .height(104.dp),
        )

        Spacer(modifier = Modifier.height(8.dp))

        // Interactive H1..H8 Tap-to-Cycle Amplitude Strip
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            customWeights.forEachIndexed { hIdx, amp ->
                val pct = (amp * 100).toInt()
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(7.dp))
                        .background(if (amp > 0.05) CadencePrimary.copy(alpha = 0.16f) else CadenceSurfaceRecessed)
                        .border(1.dp, if (amp > 0.05) CadencePrimary else CadenceCardBorder, RoundedCornerShape(7.dp))
                        .clickable {
                            haptics.keyTap()
                            val next = customWeights.toMutableList()
                            next[hIdx] = when {
                                amp >= 0.9 -> 0.5
                                amp >= 0.45 -> 0.2
                                amp >= 0.1 -> 0.0
                                else -> 1.0
                            }
                            customWeights = SpectralTimbreEngine.sanitizeWeights(next)
                        }
                        .padding(vertical = 5.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text("H${hIdx + 1}", style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold), color = CadenceSecondary)
                    Text("$pct%", style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp), color = CadenceOnSurface)
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Button(
                onClick = {
                    haptics.keyTap()
                    val freqs = SpectralTimbreEngine.partialFrequenciesForAudition(baseHz, customWeights, concertA4Hz)
                    onPlayFrequencies(freqs, false)
                },
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(containerColor = CadencePrimary, contentColor = CadenceOnPrimary),
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 9.dp),
            ) {
                Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(15.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Hear Harmonic Blend", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), maxLines = 1)
            }
            OutlinedButton(
                onClick = {
                    haptics.keyTap()
                    if (wavLauncher != null) {
                        wavLauncher.launch("fourier-${selectedPreset.id}.wav")
                    } else {
                        exportError = false
                        exportStatus = "WAV picker unavailable in test preview."
                    }
                },
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(10.dp),
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 9.dp),
            ) {
                Icon(Icons.Filled.AudioFile, contentDescription = null, modifier = Modifier.size(15.dp), tint = CadenceAmberGold)
                Spacer(modifier = Modifier.width(4.dp))
                Text("Export Synth .wav", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = CadenceAmberGold, maxLines = 1)
            }
        }

        exportStatus?.let { msg ->
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = msg, style = MaterialTheme.typography.bodySmall, color = if (exportError) CadenceErrorVivid else CadenceEmerald)
        }
    }
}

@Composable
private fun OscilloscopeAndSpectrumCanvas(
    waveform: List<Float>,
    weights: List<Double>,
    modifier: Modifier = Modifier,
) {
    val gridColor = CadenceOutline.copy(alpha = 0.35f)
    val waveColor = CadenceSecondary
    val barColor = CadenceAmberGold

    Canvas(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(CadenceSurfaceRecessed)
            .border(1.dp, CadenceCardBorder, RoundedCornerShape(10.dp))
            .padding(8.dp),
    ) {
        val leftW = size.width * 0.56f
        val gap = 14f
        val rightX = leftW + gap
        val rightW = (size.width - rightX).coerceAtLeast(20f)
        val midY = size.height / 2f

        // Zero-axis oscilloscope guide
        drawLine(gridColor, Offset(0f, midY), Offset(leftW, midY), strokeWidth = 1.2f)
        if (waveform.size > 1) {
            val path = Path()
            val dx = leftW / (waveform.size - 1).toFloat()
            val ampY = (size.height * 0.42f)
            waveform.forEachIndexed { idx, v ->
                val x = idx * dx
                val y = midY - v * ampY
                if (idx == 0) path.moveTo(x, y) else path.lineTo(x, y)
            }
            drawPath(path, waveColor, style = Stroke(width = 3f, cap = StrokeCap.Round))
        }

        // Right-half 8 harmonic spectrum bars
        val nBars = weights.size.coerceAtLeast(1)
        val barSlot = rightW / nBars.toFloat()
        val barW = (barSlot * 0.65f).coerceAtLeast(4f)
        weights.forEachIndexed { idx, w ->
            val cleanW = if (w.isFinite()) w.coerceIn(0.0, 1.0).toFloat() else 0f
            val h = (cleanW * (size.height - 10f)).coerceAtLeast(3f)
            val x = rightX + idx * barSlot + (barSlot - barW) / 2f
            drawRoundRect(
                color = barColor,
                topLeft = Offset(x, size.height - 4f - h),
                size = Size(barW, h),
                cornerRadius = CornerRadius(3f, 3f),
            )
        }
    }
}
