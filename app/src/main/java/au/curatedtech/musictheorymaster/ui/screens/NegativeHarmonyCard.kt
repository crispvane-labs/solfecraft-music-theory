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
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import au.curatedtech.musictheorymaster.model.NegativeHarmonyEngine
import au.curatedtech.musictheorymaster.model.NegativeHarmonyPreset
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
import au.curatedtech.musictheorymaster.ui.theme.CadenceSurfaceContainerLowest
import au.curatedtech.musictheorymaster.ui.theme.CadenceSurfaceFloating
import au.curatedtech.musictheorymaster.ui.theme.CadenceSurfaceRecessed
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

@Composable
fun NegativeHarmonyCard(
    onPlayProgression: (List<List<Int>>) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val haptics = rememberCadenceHaptics()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val isInspection = LocalInspectionMode.current
    val hasRegistryOwner = LocalActivityResultRegistryOwner.current != null

    var selectedKeyIdx by remember { mutableIntStateOf(0) }
    var selectedPreset by remember { mutableStateOf(NegativeHarmonyPreset.AuthenticCadence) }
    var exportStatus by remember { mutableStateOf<String?>(null) }
    var exportError by remember { mutableStateOf(false) }

    val (keyLabel, tonicPc) = NegativeHarmonyEngine.keyOptions[selectedKeyIdx.coerceIn(0, NegativeHarmonyEngine.keyOptions.lastIndex)]
    val comparison = remember(tonicPc, selectedPreset) {
        NegativeHarmonyEngine.buildComparison(tonicPc, selectedPreset)
    }
    val origSlots = comparison.first
    val negSlots = comparison.second
    val axisPairs = remember(tonicPc) { NegativeHarmonyEngine.axisPairs(tonicPc) }

    val midiLauncher = if (!isInspection && hasRegistryOwner) {
        rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("audio/midi")) { uri ->
            if (uri != null) {
                val snapTonic = tonicPc
                val snapPreset = selectedPreset
                scope.launch {
                    val outcome = withContext(Dispatchers.IO) {
                        runCatching {
                            val bytes = NegativeHarmonyEngine.exportNegativeMidi(snapTonic, snapPreset)
                            context.contentResolver.openOutputStream(uri)?.use { it.write(bytes) }
                                ?: error("Unable to open destination MIDI file.")
                            bytes.size
                        }
                    }
                    exportError = outcome.isFailure
                    exportStatus = if (outcome.isSuccess) {
                        "Exported Negative Harmony .mid (${outcome.getOrThrow()} B)."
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
                val snapTonic = tonicPc
                val snapPreset = selectedPreset
                scope.launch {
                    val outcome = withContext(Dispatchers.IO) {
                        runCatching {
                            val xml = NegativeHarmonyEngine.exportNegativeMusicXml(snapTonic, snapPreset)
                            context.contentResolver.openOutputStream(uri)?.use {
                                it.write(xml.toByteArray(Charsets.UTF_8))
                            } ?: error("Unable to open destination MusicXML file.")
                        }
                    }
                    exportError = outcome.isFailure
                    exportStatus = if (outcome.isSuccess) {
                        "Exported Negative Harmony MusicXML (XXE-safe 4.0)."
                    } else {
                        outcome.exceptionOrNull()?.message ?: "MusicXML export failed."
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
                    text = "NEGATIVE HARMONY & AXIS MIRROR",
                    style = MaterialTheme.typography.labelSmall.copy(
                        letterSpacing = 0.8.sp,
                        fontWeight = FontWeight.Bold,
                    ),
                    color = CadenceSecondary,
                )
                Text(
                    text = "Key of $keyLabel • ${selectedPreset.label}",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = CadenceOnSurface,
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            CadenceTagChip(text = "Tonic↔Dom", accent = CadenceAmberGold)
        }

        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = selectedPreset.summary,
            style = MaterialTheme.typography.bodySmall,
            color = CadenceOnSurfaceVariant,
        )

        Spacer(modifier = Modifier.height(10.dp))

        // Key selector
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            NegativeHarmonyEngine.keyOptions.forEachIndexed { idx, (lbl, _) ->
                val selected = idx == selectedKeyIdx
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (selected) CadenceSelectedTint else CadenceSurfaceRecessed)
                        .border(1.dp, if (selected) CadencePrimary else CadenceCardBorder, RoundedCornerShape(8.dp))
                        .clickable {
                            haptics.keyTap()
                            selectedKeyIdx = idx
                            exportStatus = null
                        }
                        .padding(vertical = 6.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = lbl,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = if (selected) CadencePrimary else CadenceOnSurface,
                        maxLines = 1,
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Circle-of-Fifths mirror-axis canvas + pair strip
        CircleAxisDiagram(tonicPc = tonicPc)

        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "Axis Mirrors: ${axisPairs.joinToString("  •  ") { "${it.first}↔${it.second}" }}",
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp),
            color = CadenceOnSurfaceVariant,
        )

        Spacer(modifier = Modifier.height(8.dp))

        // Preset selector
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            NegativeHarmonyPreset.entries.forEach { preset ->
                val selected = preset == selectedPreset
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(if (selected) CadenceSelectedTint else CadenceSurfaceFloating)
                        .border(1.dp, if (selected) CadencePrimary else CadenceCardBorder, CircleShape)
                        .clickable {
                            haptics.keyTap()
                            selectedPreset = preset
                            exportStatus = null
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

        // Original vs Negative comparison rows
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(CadenceSurfaceRecessed)
                .border(1.dp, CadenceCardBorder, RoundedCornerShape(10.dp))
                .padding(8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text(
                text = "Original: ${origSlots.joinToString(" → ") { "${it.roman} (${it.symbol})" }}",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                color = CadenceOnSurface,
            )
            Text(
                text = "Negative: ${negSlots.joinToString(" → ") { "${it.roman} (${it.symbol})" }}",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = CadenceAmberGold,
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            OutlinedButton(
                onClick = {
                    haptics.keyTap()
                    onPlayProgression(origSlots.map { it.midis })
                },
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(10.dp),
                contentPadding = PaddingValues(horizontal = 6.dp, vertical = 9.dp),
            ) {
                Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = null, modifier = Modifier.size(16.dp), tint = CadenceSecondary)
                Spacer(modifier = Modifier.width(4.dp))
                Text("Hear Original", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = CadenceSecondary, maxLines = 1, softWrap = false)
            }
            Button(
                onClick = {
                    haptics.confirm()
                    onPlayProgression(negSlots.map { it.midis })
                },
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(10.dp),
                contentPadding = PaddingValues(horizontal = 6.dp, vertical = 9.dp),
                colors = ButtonDefaults.buttonColors(containerColor = CadencePrimary, contentColor = CadenceOnPrimary),
            ) {
                Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Hear Negative", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), maxLines = 1, softWrap = false)
            }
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
                        midiLauncher.launch("negative-${selectedPreset.id}.mid")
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
                Text("Export Neg .mid", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = CadenceSecondary, maxLines = 1, softWrap = false)
            }
            OutlinedButton(
                onClick = {
                    haptics.keyTap()
                    if (xmlLauncher != null) {
                        xmlLauncher.launch("negative-${selectedPreset.id}.musicxml")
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
                Text("Export Neg .xml", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = CadenceSecondary, maxLines = 1, softWrap = false)
            }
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
private fun CircleAxisDiagram(tonicPc: Int) {
    val measurer = rememberTextMeasurer()
    val circlePcs = remember(tonicPc) {
        List(12) { idx -> NegativeHarmonyEngine.normalizePc(tonicPc + idx * 7) }
    }
    val preferFlats = tonicPc in setOf(0, 3, 5, 10)
    val textColor = CadenceOnSurface
    val primaryColor = CadencePrimary
    val goldColor = CadenceAmberGold
    val secondaryColor = CadenceSecondary
    val borderColor = CadenceCardBorder

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(142.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(CadenceSurfaceContainerLowest)
            .border(1.dp, CadenceCardBorder, RoundedCornerShape(10.dp))
            .semantics { contentDescription = "Negative harmony circle-of-fifths mirror axis" }
            .padding(6.dp),
    ) {
        Canvas(modifier = Modifier.fillMaxWidth().height(130.dp)) {
            val cx = size.width * 0.5f
            val cy = size.height * 0.5f
            val radius = min(cx, cy) * 0.74f

            // Mirror axis splits halfway between Tonic (index 0 at -90 deg) and Dominant (index 1 at -60 deg)
            val axisAngleRad = (-75.0) * (PI / 180.0)
            val p1 = Offset(
                cx + (radius * 1.12f) * cos(axisAngleRad).toFloat(),
                cy + (radius * 1.12f) * sin(axisAngleRad).toFloat(),
            )
            val p2 = Offset(
                cx - (radius * 1.12f) * cos(axisAngleRad).toFloat(),
                cy - (radius * 1.12f) * sin(axisAngleRad).toFloat(),
            )
            drawLine(
                color = goldColor,
                start = p1,
                end = p2,
                strokeWidth = 2.dp.toPx(),
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 7f)),
            )

            circlePcs.forEachIndexed { idx, pc ->
                val angle = (-90.0 + idx * 30.0) * (PI / 180.0)
                val nx = cx + radius * cos(angle).toFloat()
                val ny = cy + radius * sin(angle).toFloat()
                val isAxisAnchor = idx == 0 || idx == 1
                drawCircle(
                    color = when (idx) {
                        0 -> primaryColor.copy(alpha = 0.28f)
                        1 -> goldColor.copy(alpha = 0.28f)
                        else -> secondaryColor.copy(alpha = 0.12f)
                    },
                    radius = if (isAxisAnchor) 12.dp.toPx() else 10.dp.toPx(),
                    center = Offset(nx, ny),
                )
                drawCircle(
                    color = if (isAxisAnchor) goldColor else borderColor,
                    radius = if (isAxisAnchor) 12.dp.toPx() else 10.dp.toPx(),
                    center = Offset(nx, ny),
                    style = androidx.compose.ui.graphics.drawscope.Stroke(width = 1.dp.toPx()),
                )
                val label = NegativeHarmonyEngine.pitchName(pc, preferFlats)
                val measured = measurer.measure(
                    text = label,
                    style = TextStyle(fontSize = 9.5.sp, fontWeight = FontWeight.Bold, color = textColor),
                )
                drawText(
                    measured,
                    topLeft = Offset(nx - measured.size.width / 2f, ny - measured.size.height / 2f),
                )
            }
        }
    }
}
