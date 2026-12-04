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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import au.curatedtech.musictheorymaster.model.FretboardVoicingEngine
import au.curatedtech.musictheorymaster.model.SolvedFretboardVoicing
import au.curatedtech.musictheorymaster.model.StringTuningSpec
import au.curatedtech.musictheorymaster.model.VoicingChordQuality
import au.curatedtech.musictheorymaster.model.VoicingStyle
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
fun FretboardVoicingCard(
    onPlayProgression: (List<List<Int>>) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val haptics = rememberCadenceHaptics()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val isInspection = LocalInspectionMode.current
    val hasRegistryOwner = LocalActivityResultRegistryOwner.current != null

    var matrixSubTab by remember { mutableIntStateOf(0) }
    var tuning by remember { mutableStateOf(StringTuningSpec.GuitarStandard) }
    var rootIdx by remember { mutableIntStateOf(0) }
    var quality by remember { mutableStateOf(VoicingChordQuality.Maj7) }
    var style by remember { mutableStateOf(VoicingStyle.CagedTriad) }
    var positionBand by remember { mutableIntStateOf(0) }
    var exportStatus by remember { mutableStateOf<String?>(null) }
    var exportError by remember { mutableStateOf(false) }

    val (_, rootPc) = FretboardVoicingEngine.rootOptions[
        rootIdx.coerceIn(0, FretboardVoicingEngine.rootOptions.lastIndex),
    ]
    val voicing = remember(tuning, rootPc, quality, style, positionBand) {
        FretboardVoicingEngine.solveVoicing(tuning, rootPc, quality, style, positionBand)
    }

    val midiLauncher = if (!isInspection && hasRegistryOwner) {
        rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("audio/midi")) { uri ->
            if (uri != null) {
                val snap = voicing
                scope.launch {
                    val outcome = withContext(Dispatchers.IO) {
                        runCatching {
                            val bytes = FretboardVoicingEngine.exportMidi(snap)
                            context.contentResolver.openOutputStream(uri)?.use { it.write(bytes) }
                                ?: error("Unable to open destination MIDI file.")
                            bytes.size
                        }
                    }
                    exportError = outcome.isFailure
                    exportStatus = if (outcome.isSuccess) {
                        "Exported ${snap.chordSymbol} .mid (${outcome.getOrThrow()} B)."
                    } else {
                        outcome.exceptionOrNull()?.message ?: "MIDI export failed."
                    }
                }
            }
        }
    } else {
        null
    }

    val tabLauncher = if (!isInspection && hasRegistryOwner) {
        rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("text/plain")) { uri ->
            if (uri != null) {
                val snap = voicing
                scope.launch {
                    val outcome = withContext(Dispatchers.IO) {
                        runCatching {
                            val txt = "${snap.chordSymbol} (${snap.tuning.label} • ${snap.style.label})\n\n${snap.asciiTab}\n"
                            context.contentResolver.openOutputStream(uri)?.use {
                                it.write(txt.toByteArray(Charsets.UTF_8))
                            } ?: error("Unable to open destination tab file.")
                        }
                    }
                    exportError = outcome.isFailure
                    exportStatus = if (outcome.isSuccess) {
                        "Exported ASCII tablature (.txt)."
                    } else {
                        outcome.exceptionOrNull()?.message ?: "Tab export failed."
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
                text = "CAGED & Drop-2 Fretboard Voicing Lab",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = CadenceOnSurface,
                modifier = Modifier.weight(1f),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(modifier = Modifier.width(8.dp))
            CadenceTagChip(text = voicing.ergonomicsLabel, accent = CadenceEmerald)
        }

        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = style.description,
            style = MaterialTheme.typography.bodySmall,
            color = CadenceOnSurfaceVariant,
        )

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            listOf("Voicing Solver", "CAGED Matrix").forEachIndexed { idx, label ->
                val selected = matrixSubTab == idx
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(9.dp))
                        .background(if (selected) CadenceSelectedTint else CadenceSurfaceFloating)
                        .border(1.dp, if (selected) CadencePrimary else CadenceCardBorder, RoundedCornerShape(9.dp))
                        .clickable {
                            haptics.keyTap()
                            matrixSubTab = idx
                        }
                        .padding(horizontal = 8.dp, vertical = 8.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.5.sp, fontWeight = FontWeight.Bold),
                        color = if (selected) CadencePrimary else CadenceOnSurfaceVariant,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        if (matrixSubTab == 1) {
            GuitarCagedMatrixSection(
                onPlayProgression = onPlayProgression,
            )
            return@CadenceCard
        }

        // Tuning Chips
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            StringTuningSpec.entries.forEach { t ->
                val sel = t == tuning
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (sel) CadenceSelectedTint else CadenceSurfaceRecessed)
                        .border(1.dp, if (sel) CadencePrimary else CadenceCardBorder, RoundedCornerShape(8.dp))
                        .clickable {
                            haptics.keyTap()
                            tuning = t
                        }
                        .padding(horizontal = 9.dp, vertical = 6.dp),
                ) {
                    Text(
                        text = t.label,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = if (sel) FontWeight.Bold else FontWeight.Medium),
                        color = if (sel) CadencePrimary else CadenceOnSurfaceVariant,
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        // Root & Position Band
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            FretboardVoicingEngine.rootOptions.forEachIndexed { idx, (lbl, _) ->
                val sel = idx == rootIdx
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(7.dp))
                        .background(if (sel) CadenceSecondary.copy(alpha = 0.2f) else CadenceSurfaceRecessed)
                        .border(1.dp, if (sel) CadenceSecondary else CadenceCardBorder, RoundedCornerShape(7.dp))
                        .clickable {
                            haptics.keyTap()
                            rootIdx = idx
                        }
                        .padding(vertical = 6.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(lbl, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = if (sel) CadenceSecondary else CadenceOnSurfaceVariant)
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        // Quality & Style
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            VoicingChordQuality.entries.forEach { q ->
                val sel = q == quality
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (sel) CadenceAmberGold.copy(alpha = 0.2f) else CadenceSurfaceRecessed)
                        .border(1.dp, if (sel) CadenceAmberGold else CadenceCardBorder, RoundedCornerShape(8.dp))
                        .clickable {
                            haptics.keyTap()
                            quality = q
                        }
                        .padding(horizontal = 9.dp, vertical = 5.dp),
                ) {
                    Text(q.label, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = if (sel) CadenceAmberGold else CadenceOnSurfaceVariant)
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            VoicingStyle.entries.forEach { st ->
                val sel = st == style
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (sel) CadenceSelectedTint else CadenceSurfaceRecessed)
                        .border(1.dp, if (sel) CadencePrimary else CadenceCardBorder, RoundedCornerShape(8.dp))
                        .clickable {
                            haptics.keyTap()
                            style = st
                        }
                        .padding(vertical = 6.dp, horizontal = 3.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = st.label,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = if (sel) CadencePrimary else CadenceOnSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Neck Position selector
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            listOf(0 to "Nut (0–4)", 1 to "Mid (4–8)", 2 to "Upper (7–11)").forEach { (bandIdx, lbl) ->
                val sel = bandIdx == positionBand
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(7.dp))
                        .background(if (sel) CadenceEmerald.copy(alpha = 0.16f) else CadenceSurfaceFloating)
                        .border(1.dp, if (sel) CadenceEmerald else CadenceCardBorder, RoundedCornerShape(7.dp))
                        .clickable {
                            haptics.keyTap()
                            positionBand = bandIdx
                        }
                        .padding(vertical = 5.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(lbl, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = if (sel) CadenceEmerald else CadenceOnSurfaceVariant)
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Chord Diagram + ASCII Tab Side by Side
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(CadenceSurfaceRecessed)
                .border(1.dp, CadenceCardBorder, RoundedCornerShape(10.dp))
                .padding(10.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            FretboardChordDiagramCanvas(
                voicing = voicing,
                modifier = Modifier
                    .width(116.dp)
                    .height(106.dp),
            )
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "${voicing.chordSymbol} • Base Fr ${voicing.minDisplayedFret}",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = CadenceAmberGold,
                )
                Text(
                    text = voicing.asciiTab,
                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace),
                    color = CadenceOnSurface,
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Button(
            onClick = {
                haptics.keyTap()
                onPlayProgression(listOf(voicing.soundingMidis))
            },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(10.dp),
            colors = ButtonDefaults.buttonColors(containerColor = CadencePrimary, contentColor = CadenceOnPrimary),
        ) {
            Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("Strum ${voicing.chordSymbol} Voicing", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
        }

        Spacer(modifier = Modifier.height(6.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            OutlinedButton(
                onClick = {
                    haptics.keyTap()
                    if (tabLauncher != null) {
                        tabLauncher.launch("voicing-${voicing.chordSymbol}.txt")
                    } else {
                        exportError = false
                        exportStatus = "Save picker unavailable in test preview."
                    }
                },
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(9.dp),
                contentPadding = PaddingValues(horizontal = 6.dp, vertical = 7.dp),
            ) {
                Icon(Icons.Filled.Description, contentDescription = null, modifier = Modifier.size(14.dp), tint = CadenceSecondary)
                Spacer(modifier = Modifier.width(4.dp))
                Text("Export Tab .txt", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = CadenceSecondary)
            }
            OutlinedButton(
                onClick = {
                    haptics.keyTap()
                    if (midiLauncher != null) {
                        midiLauncher.launch("voicing-${voicing.chordSymbol}.mid")
                    } else {
                        exportError = false
                        exportStatus = "MIDI picker unavailable in test preview."
                    }
                },
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(9.dp),
                contentPadding = PaddingValues(horizontal = 6.dp, vertical = 7.dp),
            ) {
                Icon(Icons.Filled.AudioFile, contentDescription = null, modifier = Modifier.size(14.dp), tint = CadenceAmberGold)
                Spacer(modifier = Modifier.width(4.dp))
                Text("Export Voicing .mid", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = CadenceAmberGold)
            }
        }

        exportStatus?.let { msg ->
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = msg, style = MaterialTheme.typography.bodySmall, color = if (exportError) CadenceErrorVivid else CadenceEmerald)
        }
    }
}

@Composable
private fun FretboardChordDiagramCanvas(
    voicing: SolvedFretboardVoicing,
    modifier: Modifier = Modifier,
) {
    val stringCount = voicing.tuning.openMidisLowToHigh.size.coerceAtLeast(4)
    val lineColor = CadenceOutline.copy(alpha = 0.65f)
    val dotColor = CadencePrimary
    val openColor = CadenceEmerald
    val muteColor = CadenceErrorVivid

    Canvas(modifier = modifier.padding(6.dp)) {
        val leftPad = 8f
        val topPad = 14f
        val gridW = size.width - leftPad * 2f
        val gridH = size.height - topPad - 6f
        val xStep = if (stringCount > 1) gridW / (stringCount - 1) else 0f
        val fretRows = 5
        val yStep = gridH / fretRows.toFloat()

        // Nut or position bar + 5 fret wires
        for (f in 0..fretRows) {
            val y = topPad + f * yStep
            drawLine(
                color = lineColor,
                start = Offset(leftPad, y),
                end = Offset(leftPad + gridW, y),
                strokeWidth = if (f == 0 && voicing.minDisplayedFret == 1) 4.2f else 1.6f,
            )
        }
        // Strings
        for (s in 0 until stringCount) {
            val x = leftPad + s * xStep
            drawLine(lineColor, Offset(x, topPad), Offset(x, topPad + gridH), strokeWidth = 1.8f)

            val fret = voicing.fretsLowToHigh.getOrNull(s)
            when {
                fret == null -> {
                    // X mark above nut
                    drawLine(muteColor, Offset(x - 4f, 2f), Offset(x + 4f, 10f), strokeWidth = 2f)
                    drawLine(muteColor, Offset(x + 4f, 2f), Offset(x - 4f, 10f), strokeWidth = 2f)
                }
                fret == 0 -> {
                    drawCircle(openColor, radius = 4f, center = Offset(x, 6f))
                }
                else -> {
                    val relRow = (fret - voicing.minDisplayedFret + 1).coerceIn(1, fretRows)
                    val dotY = topPad + (relRow - 0.5f) * yStep
                    drawCircle(dotColor, radius = 6.2f, center = Offset(x, dotY))
                }
            }
        }
    }
}
