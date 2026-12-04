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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import au.curatedtech.musictheorymaster.model.EdoScalePreset
import au.curatedtech.musictheorymaster.model.EdoSystem
import au.curatedtech.musictheorymaster.model.MicrotonalEdoEngine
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
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun MicrotonalEdoCard(
    concertA4Hz: Int = 440,
    onPlayFrequencies: (List<Double>, Boolean) -> Unit = { _, _ -> },
    modifier: Modifier = Modifier,
) {
    val haptics = rememberCadenceHaptics()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val isInspection = LocalInspectionMode.current
    val hasRegistryOwner = LocalActivityResultRegistryOwner.current != null

    var selectedEdo by remember { mutableStateOf(EdoSystem.Edo31) }
    val edoPresets = remember(selectedEdo) { MicrotonalEdoEngine.presetsFor(selectedEdo) }
    var presetIdx by remember(selectedEdo) { mutableIntStateOf(0) }
    val activePreset = edoPresets[presetIdx.coerceIn(0, edoPresets.lastIndex)]

    var exportStatus by remember { mutableStateOf<String?>(null) }
    var exportError by remember { mutableStateOf(false) }

    val scaleFreqs = remember(activePreset, concertA4Hz) {
        MicrotonalEdoEngine.scaleFrequenciesHz(activePreset, concertA4Hz)
    }
    val chordFreqs = remember(activePreset, concertA4Hz) {
        MicrotonalEdoEngine.triadChordFrequenciesHz(activePreset, concertA4Hz)
    }
    val jiRows = remember(selectedEdo) {
        MicrotonalEdoEngine.analyzeEdoApproximations(selectedEdo.divisions)
    }

    val wavLauncher = if (!isInspection && hasRegistryOwner) {
        rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("audio/wav")) { uri ->
            if (uri != null) {
                val freqsSnap = scaleFreqs
                val labelSnap = activePreset.id
                scope.launch {
                    val outcome = withContext(Dispatchers.IO) {
                        runCatching {
                            val wav = MicrotonalEdoEngine.exportWav(freqsSnap, arpeggiated = true).getOrThrow()
                            context.contentResolver.openOutputStream(uri)?.use { it.write(wav) }
                                ?: error("Unable to open destination WAV file.")
                            labelSnap to wav.size
                        }
                    }
                    exportError = outcome.isFailure
                    exportStatus = if (outcome.isSuccess) {
                        val (id, bytes) = outcome.getOrThrow()
                        "Exported $id .wav ($bytes B)."
                    } else {
                        outcome.exceptionOrNull()?.message ?: "Microtonal WAV export failed."
                    }
                }
            }
        }
    } else {
        null
    }

    CadenceCard(
        modifier = modifier,
        borderColor = CadenceSecondary.copy(alpha = 0.3f),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = "Microtonal EDO & Xen-Scale Explorer",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = CadenceOnSurface,
                modifier = Modifier.weight(1f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(modifier = Modifier.width(8.dp))
            CadenceTagChip(text = selectedEdo.stepSizeCentsLabel, accent = CadenceAmberGold)
        }

        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = selectedEdo.temperamentNote,
            style = MaterialTheme.typography.bodySmall,
            color = CadenceOnSurfaceVariant,
        )

        Spacer(modifier = Modifier.height(10.dp))

        // EDO Selector Row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            EdoSystem.entries.forEach { edo ->
                val selected = edo == selectedEdo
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
                            selectedEdo = edo
                        }
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                ) {
                    Text(
                        text = edo.label,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        ),
                        color = if (selected) CadencePrimary else CadenceOnSurfaceVariant,
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Xen-Scale Preset Selector
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            edoPresets.forEachIndexed { idx, preset ->
                val selected = idx == presetIdx.coerceIn(0, edoPresets.lastIndex)
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (selected) CadenceSecondary.copy(alpha = 0.2f) else CadenceSurfaceRecessed)
                        .border(
                            1.dp,
                            if (selected) CadenceSecondary else CadenceCardBorder,
                            RoundedCornerShape(8.dp),
                        )
                        .clickable {
                            haptics.keyTap()
                            presetIdx = idx
                        }
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                ) {
                    Text(
                        text = preset.name,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        ),
                        color = if (selected) CadenceSecondary else CadenceOnSurfaceVariant,
                        maxLines = 1,
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Circular EDO Octave Wheel + Active Scale Summary
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(CadenceSurfaceRecessed)
                .border(1.dp, CadenceCardBorder, RoundedCornerShape(10.dp))
                .padding(10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            EdoOctaveWheelCanvas(
                preset = activePreset,
                modifier = Modifier.size(92.dp),
            )
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = activePreset.name,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = CadenceOnSurface,
                )
                Text(
                    text = activePreset.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = CadenceOnSurfaceVariant,
                )
                Text(
                    text = "Steps: ${activePreset.steps.joinToString(", ")}",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = CadenceSecondary,
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Just Intonation Deviation Table
        Text(
            text = "Just Intonation Fidelity (${selectedEdo.label})",
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
            color = CadenceOnSurface,
        )
        Spacer(modifier = Modifier.height(6.dp))
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(CadenceSurfaceFloating)
                .border(1.dp, CadenceCardBorder, RoundedCornerShape(10.dp))
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            jiRows.forEach { row ->
                val absErr = abs(row.errorCents)
                val errColor = when {
                    absErr <= 2.5 -> CadenceEmerald
                    absErr <= 10.0 -> CadenceAmberGold
                    else -> CadenceErrorVivid
                }
                val signedErr = String.format(Locale.US, "%+.1f¢", row.errorCents)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "${row.intervalName} (${row.justRatioLabel})",
                        style = MaterialTheme.typography.bodySmall,
                        color = CadenceOnSurface,
                        modifier = Modifier.weight(1f),
                    )
                    Text(
                        text = "Step ${row.nearestStep} (${String.format(Locale.US, "%.1f¢", row.edoCents)})",
                        style = MaterialTheme.typography.labelSmall,
                        color = CadenceOnSurfaceVariant,
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = signedErr,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = errColor,
                    )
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
                    onPlayFrequencies(scaleFreqs, true)
                },
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(10.dp),
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 9.dp),
                colors = ButtonDefaults.buttonColors(containerColor = CadencePrimary, contentColor = CadenceOnPrimary),
            ) {
                Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(15.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Hear ${selectedEdo.label} Scale", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            OutlinedButton(
                onClick = {
                    haptics.keyTap()
                    onPlayFrequencies(chordFreqs, false)
                },
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(10.dp),
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 9.dp),
            ) {
                Text("Hear Harmonic Chord", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = CadenceSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        OutlinedButton(
            onClick = {
                haptics.keyTap()
                if (wavLauncher != null) {
                    wavLauncher.launch("edo-${activePreset.id}.wav")
                } else {
                    exportError = false
                    exportStatus = "WAV picker unavailable in test preview."
                }
            },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(10.dp),
            contentPadding = PaddingValues(vertical = 8.dp),
        ) {
            Icon(Icons.Filled.AudioFile, contentDescription = null, modifier = Modifier.size(15.dp), tint = CadenceAmberGold)
            Spacer(modifier = Modifier.width(6.dp))
            Text("Export Microtonal .wav", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = CadenceAmberGold)
        }

        exportStatus?.let { msg ->
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = msg,
                style = MaterialTheme.typography.bodySmall,
                color = if (exportError) CadenceErrorVivid else CadenceEmerald,
            )
        }
    }
}

@Composable
private fun EdoOctaveWheelCanvas(
    preset: EdoScalePreset,
    modifier: Modifier = Modifier,
) {
    val ringColor = CadenceOutline.copy(alpha = 0.45f)
    val tickColor = CadenceOnSurfaceVariant.copy(alpha = 0.45f)
    val activeColor = CadencePrimary
    val tonicColor = CadenceAmberGold

    Canvas(modifier = modifier) {
        val radius = (size.minDimension / 2f) - 10f
        val center = Offset(size.width / 2f, size.height / 2f)
        drawCircle(
            color = ringColor,
            radius = radius,
            center = center,
            style = Stroke(width = 2.4f),
        )

        val totalDivs = preset.edo.divisions.coerceAtLeast(1)
        val activeModSteps = preset.steps.map { ((it % totalDivs) + totalDivs) % totalDivs }.toSet()

        for (step in 0 until totalDivs) {
            val angleRad = (-Math.PI / 2.0) + (2.0 * Math.PI * step.toDouble() / totalDivs.toDouble())
            val cosA = cos(angleRad).toFloat()
            val sinA = sin(angleRad).toFloat()
            val outer = Offset(center.x + radius * cosA, center.y + radius * sinA)
            val inner = Offset(center.x + (radius - 6f) * cosA, center.y + (radius - 6f) * sinA)
            drawLine(
                color = tickColor,
                start = inner,
                end = outer,
                strokeWidth = if (step in activeModSteps) 2.6f else 1.1f,
                cap = StrokeCap.Round,
            )
            if (step in activeModSteps) {
                if (step == 0) {
                    drawLine(
                        color = tonicColor.copy(alpha = 0.45f),
                        start = center,
                        end = outer,
                        strokeWidth = 2f,
                    )
                }
                drawCircle(
                    color = if (step == 0) tonicColor else activeColor,
                    radius = if (step == 0) 5.5f else 4.2f,
                    center = outer,
                )
            }
        }
    }
}
