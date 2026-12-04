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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Warning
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
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import au.curatedtech.musictheorymaster.midi.StandardMidiWriter
import au.curatedtech.musictheorymaster.model.CounterpointIssue
import au.curatedtech.musictheorymaster.model.CounterpointSpecies
import au.curatedtech.musictheorymaster.model.SatbVoiceLeadingEngine
import au.curatedtech.musictheorymaster.model.SpeciesCounterpointEngine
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
import au.curatedtech.musictheorymaster.ui.theme.CadenceStaveLine
import au.curatedtech.musictheorymaster.ui.theme.CadenceSurfaceContainerLowest
import au.curatedtech.musictheorymaster.ui.theme.CadenceSurfaceFloating
import au.curatedtech.musictheorymaster.ui.theme.CadenceSurfaceRecessed
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun SpeciesCounterpointSection(
    onPlaySequence: (List<List<Int>>, Int) -> Unit = { _, _ -> },
    onAuditionChord: (List<Int>, Boolean) -> Unit = { _, _ -> },
    modifier: Modifier = Modifier,
) {
    val haptics = rememberCadenceHaptics()
    var selectedSpecies by remember { mutableStateOf(CounterpointSpecies.First) }
    val preset = remember(selectedSpecies) {
        SpeciesCounterpointEngine.presets.firstOrNull { it.species == selectedSpecies }
            ?: SpeciesCounterpointEngine.presets.first()
    }
    var editedCounterpoint by remember(preset.id) { mutableStateOf(preset.cleanCounterpoint) }
    var selectedMeasureIdx by remember(preset.id) { mutableIntStateOf(0) }
    var selectedBeatIdx by remember(preset.id) { mutableIntStateOf(0) }
    var cpMidiStatus by remember(preset.id) { mutableStateOf<String?>(null) }
    var cpMidiError by remember(preset.id) { mutableStateOf(false) }

    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val isInspection = LocalInspectionMode.current
    val hasRegistryOwner = LocalActivityResultRegistryOwner.current != null

    val cpMidiLauncher = if (!isInspection && hasRegistryOwner) {
        rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("audio/midi")) { uri ->
            if (uri != null) {
                val snapshotChords = SpeciesCounterpointEngine.buildPlaybackChords(
                    preset.species,
                    preset.cantusMidis,
                    editedCounterpoint,
                )
                val snapshotTitle = preset.title
                val exportBpm = (60_000 / preset.species.stepMs).coerceIn(60, 160)
                coroutineScope.launch {
                    val outcome = runCatching {
                        val bytes = StandardMidiWriter.encodeChordsToMidi(
                            chords = snapshotChords,
                            bpm = exportBpm,
                            beatsPerChord = 1,
                            trackName = snapshotTitle,
                        )
                        withContext(Dispatchers.IO) {
                            context.contentResolver.openOutputStream(uri)?.use { stream ->
                                stream.write(bytes)
                            } ?: error("Unable to open destination MIDI file.")
                        }
                    }
                    cpMidiError = outcome.isFailure
                    cpMidiStatus = if (outcome.isSuccess) {
                        "Exported counterpoint .mid (${snapshotChords.size} events @ $exportBpm BPM)."
                    } else {
                        outcome.exceptionOrNull()?.message ?: "MIDI export cancelled."
                    }
                }
            }
        }
    } else {
        null
    }

    val npm = preset.species.notesPerMeasure
    val safeMeasure = selectedMeasureIdx.coerceIn(0, preset.cantusMidis.lastIndex)
    val safeBeat = selectedBeatIdx.coerceIn(0, npm - 1)
    val flatIdx = (safeMeasure * npm + safeBeat).coerceIn(0, editedCounterpoint.lastIndex)
    val issues = remember(preset.id, editedCounterpoint) {
        SpeciesCounterpointEngine.analyze(preset.species, preset.cantusMidis, editedCounterpoint)
    }
    val flaggedFlatIndices = remember(issues, npm) {
        issues.map { it.measureIndex * npm + it.beatIndex }.toSet()
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        CadenceCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "FUX 2-VOICE COUNTERPOINT",
                        style = MaterialTheme.typography.labelSmall.copy(
                            letterSpacing = 0.8.sp,
                            fontWeight = FontWeight.Bold,
                        ),
                        color = CadenceSecondary,
                    )
                    Text(
                        text = preset.title,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = CadenceOnSurface,
                    )
                }
                CadenceTagChip(
                    text = if (issues.isEmpty()) "0 Faults" else "${issues.size} Fault(s)",
                    accent = if (issues.isEmpty()) CadenceEmerald else CadenceErrorVivid,
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                CounterpointSpecies.entries.forEach { sp ->
                    val selected = sp == selectedSpecies
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(if (selected) CadenceSelectedTint else CadenceSurfaceFloating)
                            .border(
                                1.dp,
                                if (selected) CadencePrimary else CadenceCardBorder,
                                CircleShape,
                            )
                            .clickable {
                                haptics.keyTap()
                                selectedSpecies = sp
                            }
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                    ) {
                        Text(
                            text = sp.label,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = if (selected) CadencePrimary else CadenceOnSurfaceVariant,
                            maxLines = 1,
                        )
                    }
                }
            }
        }

        // 2-Voice Treble Engraving Canvas
        CounterpointStaffCanvas(
            cantusMidis = preset.cantusMidis,
            counterpointMidis = editedCounterpoint,
            notesPerMeasure = npm,
            selectedFlatIndex = flatIdx,
            flaggedFlatIndices = flaggedFlatIndices,
            showSyncopatedTies = preset.species == CounterpointSpecies.Fourth || preset.species == CounterpointSpecies.Fifth,
        )

        CadenceCard {
            Text(
                text = "Measure & Beat Editor (${preset.keyLabel})",
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = CadenceOnSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                preset.cantusMidis.forEachIndexed { mIdx, cfMidi ->
                    val isSelected = mIdx == safeMeasure
                    val measureFlagged = (0 until npm).any { (mIdx * npm + it) in flaggedFlatIndices }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(9.dp))
                            .background(if (isSelected) CadenceSelectedTint else CadenceSurfaceRecessed)
                            .border(
                                1.dp,
                                when {
                                    measureFlagged -> CadenceErrorVivid
                                    isSelected -> CadencePrimary
                                    else -> CadenceCardBorder
                                },
                                RoundedCornerShape(9.dp),
                            )
                            .clickable {
                                haptics.keyTap()
                                selectedMeasureIdx = mIdx
                                selectedBeatIdx = 0
                                val cp = editedCounterpoint[(mIdx * npm).coerceIn(0, editedCounterpoint.lastIndex)]
                                onAuditionChord(listOf(cfMidi, cp).sorted(), false)
                            }
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = "Bar ${mIdx + 1}",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = if (measureFlagged) CadenceErrorVivid else if (isSelected) CadencePrimary else CadenceOnSurface,
                            maxLines = 1,
                        )
                    }
                }
            }

            if (npm > 1) {
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    for (bIdx in 0 until npm) {
                        val bFlat = safeMeasure * npm + bIdx
                        val isBeatSelected = bIdx == safeBeat
                        val isFlagged = bFlat in flaggedFlatIndices
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (isBeatSelected) CadenceSelectedTint else CadenceSurfaceRecessed)
                                .border(
                                    1.dp,
                                    when {
                                        isFlagged -> CadenceErrorVivid
                                        isBeatSelected -> CadencePrimary
                                        else -> CadenceCardBorder
                                    },
                                    RoundedCornerShape(8.dp),
                                )
                                .clickable {
                                    haptics.keyTap()
                                    selectedBeatIdx = bIdx
                                    val cp = editedCounterpoint[bFlat.coerceIn(0, editedCounterpoint.lastIndex)]
                                    onAuditionChord(listOf(preset.cantusMidis[safeMeasure], cp).sorted(), false)
                                }
                                .padding(vertical = 6.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = "Beat ${bIdx + 1}",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = if (isFlagged) CadenceErrorVivid else if (isBeatSelected) CadencePrimary else CadenceOnSurfaceVariant,
                                maxLines = 1,
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            val cfMidi = preset.cantusMidis[safeMeasure]
            val cpMidi = editedCounterpoint[flatIdx]
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(CadenceSurfaceRecessed)
                    .border(1.dp, CadenceCardBorder, RoundedCornerShape(10.dp))
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "Counterpoint: ${SatbVoiceLeadingEngine.noteLabel(cpMidi)}",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = CadencePrimary,
                    )
                    Text(
                        text = "Cantus (Fixed): ${SatbVoiceLeadingEngine.noteLabel(cfMidi)} • ${cpMidi - cfMidi} st",
                        style = MaterialTheme.typography.bodySmall,
                        color = CadenceSecondary,
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(CadenceSurfaceFloating)
                            .border(1.dp, CadenceCardBorder, CircleShape)
                            .semantics { contentDescription = "Lower Counterpoint Pitch" }
                            .clickable {
                                haptics.keyTap()
                                val next = (cpMidi - 1).coerceIn(48, 84)
                                editedCounterpoint = editedCounterpoint.toMutableList().also { it[flatIdx] = next }
                                onAuditionChord(listOf(cfMidi, next).sorted(), false)
                            },
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(Icons.Filled.Remove, contentDescription = null, tint = CadenceOnSurface, modifier = Modifier.size(16.dp))
                    }
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(CadenceSurfaceFloating)
                            .border(1.dp, CadenceCardBorder, CircleShape)
                            .semantics { contentDescription = "Raise Counterpoint Pitch" }
                            .clickable {
                                haptics.keyTap()
                                val next = (cpMidi + 1).coerceIn(48, 84)
                                editedCounterpoint = editedCounterpoint.toMutableList().also { it[flatIdx] = next }
                                onAuditionChord(listOf(cfMidi, next).sorted(), false)
                            },
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(Icons.Filled.Add, contentDescription = null, tint = CadenceOnSurface, modifier = Modifier.size(16.dp))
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
                        val chords = SpeciesCounterpointEngine.buildPlaybackChords(
                            preset.species,
                            preset.cantusMidis,
                            editedCounterpoint,
                        )
                        onPlaySequence(chords, preset.species.stepMs)
                    },
                    modifier = Modifier.weight(1.35f),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CadencePrimary,
                        contentColor = CadenceOnPrimary,
                    ),
                ) {
                    Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Hear 2-Voice",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                OutlinedButton(
                    onClick = {
                        haptics.keyTap()
                        editedCounterpoint = preset.cleanCounterpoint
                    },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp),
                ) {
                    Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(16.dp), tint = CadenceAmberGold)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Reset Clean",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = CadenceOnSurface,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedButton(
                onClick = {
                    haptics.keyTap()
                    if (cpMidiLauncher != null) {
                        val safeSlug = StandardMidiWriter.sanitizeTrackName(preset.id)
                            .lowercase()
                            .replace(Regex("[^a-z0-9]+"), "-")
                            .trim('-')
                            .ifEmpty { "counterpoint" }
                        cpMidiLauncher.launch("$safeSlug.mid")
                    } else {
                        cpMidiError = false
                        cpMidiStatus = "MIDI file picker unavailable in test preview."
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 9.dp),
            ) {
                Text(
                    text = "Export .mid",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = CadenceSecondary,
                    maxLines = 1,
                    softWrap = false,
                )
            }

            cpMidiStatus?.let { status ->
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = status,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (cpMidiError) CadenceErrorVivid else CadenceEmerald,
                )
            }
        }

        CounterpointAuditCard(speciesLabel = preset.species.label, issues = issues)
    }
}

@Composable
private fun CounterpointAuditCard(
    speciesLabel: String,
    issues: List<CounterpointIssue>,
) {
    CadenceCard(
        borderColor = if (issues.isEmpty()) CadenceEmerald.copy(alpha = 0.45f) else CadenceErrorVivid.copy(alpha = 0.45f),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Icon(
                imageVector = if (issues.isEmpty()) Icons.Filled.CheckCircle else Icons.Filled.Warning,
                contentDescription = null,
                tint = if (issues.isEmpty()) CadenceEmerald else CadenceErrorVivid,
                modifier = Modifier.size(18.dp),
            )
            Text(
                text = if (issues.isEmpty()) {
                    "Clean $speciesLabel voice leading"
                } else {
                    "${issues.size} Counterpoint Violation(s)"
                },
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                color = if (issues.isEmpty()) CadenceEmerald else CadenceErrorVivid,
            )
        }
        if (issues.isNotEmpty()) {
            Spacer(modifier = Modifier.height(6.dp))
            issues.forEach { issue ->
                Text(
                    text = "• ${issue.kind.label}: ${issue.detail}",
                    style = MaterialTheme.typography.bodySmall,
                    color = CadenceOnSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun CounterpointStaffCanvas(
    cantusMidis: List<Int>,
    counterpointMidis: List<Int>,
    notesPerMeasure: Int,
    selectedFlatIndex: Int,
    flaggedFlatIndices: Set<Int>,
    showSyncopatedTies: Boolean = false,
) {
    val diatonicPcMap = intArrayOf(0, 0, 1, 1, 2, 3, 3, 4, 5, 5, 6, 6)
    fun diatonicStep(midi: Int): Int {
        val safe = midi.coerceIn(36, 96)
        val oct = (safe / 12) - 1
        return oct * 7 + diatonicPcMap[safe % 12]
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(176.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(CadenceSurfaceContainerLowest)
            .border(1.dp, CadenceCardBorder, RoundedCornerShape(12.dp))
            .semantics {
                contentDescription = "Two-voice species counterpoint staff showing ${cantusMidis.size} bars"
            }
            .padding(horizontal = 10.dp, vertical = 10.dp),
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val lineGap = 10.5.dp.toPx()
            val halfStepY = lineGap * 0.5f
            val trebleTopY = 58.dp.toPx()
            val trebleBottomY = trebleTopY + lineGap * 4f
            val startX = w * 0.04f
            val endX = w * 0.96f

            for (line in 0..4) {
                val y = trebleTopY + line * lineGap
                drawLine(CadenceStaveLine.copy(alpha = 0.45f), Offset(startX, y), Offset(endX, y), 1.15.dp.toPx())
            }

            val measureCount = cantusMidis.size.coerceAtLeast(1)
            val usableW = w * 0.86f
            val measureW = usableW / measureCount
            val leftPad = w * 0.09f

            cantusMidis.forEachIndexed { mIdx, cfMidi ->
                val mx = leftPad + mIdx * measureW
                if (mIdx > 0) {
                    drawLine(
                        color = CadenceStaveLine.copy(alpha = 0.3f),
                        start = Offset(mx, trebleTopY),
                        end = Offset(mx, trebleBottomY),
                        strokeWidth = 1.dp.toPx(),
                    )
                }

                // Draw fixed Cantus Firmus open notehead centered in measure, stem down
                val cfStep = diatonicStep(cfMidi)
                val cfY = trebleBottomY - (cfStep - 30) * halfStepY
                val cfX = mx + measureW * 0.24f
                if (cfStep <= 28) {
                    val ledgerY = trebleBottomY + 2 * halfStepY
                    drawLine(CadenceStaveLine, Offset(cfX - 9.dp.toPx(), ledgerY), Offset(cfX + 9.dp.toPx(), ledgerY), 1.3.dp.toPx())
                }
                drawOval(
                    color = CadenceSecondary,
                    topLeft = Offset(cfX - 6.dp.toPx(), cfY - 4.dp.toPx()),
                    size = Size(12.dp.toPx(), 8.dp.toPx()),
                    style = Stroke(width = 2.dp.toPx()),
                )

                // Draw upper Counterpoint events in this measure
                val subSpan = (measureW * 0.86f) / notesPerMeasure.coerceAtLeast(1)
                for (bIdx in 0 until notesPerMeasure) {
                    val flat = mIdx * notesPerMeasure + bIdx
                    val cpMidi = counterpointMidis.getOrNull(flat) ?: continue
                    val cx = mx + measureW * 0.16f + subSpan * bIdx + subSpan * 0.38f
                    val cpStep = diatonicStep(cpMidi)
                    val cpY = trebleBottomY - (cpStep - 30) * halfStepY
                    val isSelected = flat == selectedFlatIndex
                    val isFlagged = flat in flaggedFlatIndices

                    if (isSelected || isFlagged) {
                        drawRect(
                            color = if (isFlagged) CadenceErrorVivid.copy(alpha = 0.16f) else CadencePrimary.copy(alpha = 0.12f),
                            topLeft = Offset(cx - 10.dp.toPx(), trebleTopY - 34.dp.toPx()),
                            size = Size(20.dp.toPx(), trebleBottomY - trebleTopY + 52.dp.toPx()),
                        )
                    }

                    val noteColor = if (isFlagged) CadenceErrorVivid else CadencePrimary
                    if (cpStep >= 40) {
                        val hiLedgerY = trebleTopY - 2 * halfStepY
                        drawLine(CadenceStaveLine, Offset(cx - 8.dp.toPx(), hiLedgerY), Offset(cx + 8.dp.toPx(), hiLedgerY), 1.2.dp.toPx())
                    }
                    if (notesPerMeasure <= 2) {
                        drawOval(
                            color = noteColor,
                            topLeft = Offset(cx - 5.5.dp.toPx(), cpY - 3.8.dp.toPx()),
                            size = Size(11.dp.toPx(), 7.6.dp.toPx()),
                            style = Stroke(width = 2.dp.toPx()),
                        )
                    } else {
                        drawOval(
                            color = noteColor,
                            topLeft = Offset(cx - 5.dp.toPx(), cpY - 3.5.dp.toPx()),
                            size = Size(10.dp.toPx(), 7.dp.toPx()),
                        )
                    }
                    drawLine(
                        color = noteColor,
                        start = Offset(cx + 4.8.dp.toPx(), cpY),
                        end = Offset(cx + 4.8.dp.toPx(), cpY - 20.dp.toPx()),
                        strokeWidth = 1.6.dp.toPx(),
                    )
                    if (showSyncopatedTies && bIdx == 0 && mIdx > 0 && counterpointMidis.getOrNull(flat - 1) == cpMidi) {
                        val prevMx = leftPad + (mIdx - 1) * measureW
                        val prevCx = prevMx + measureW * 0.16f + subSpan * (notesPerMeasure - 1) + subSpan * 0.38f
                        drawArc(
                            color = CadenceAmberGold,
                            startAngle = 15f,
                            sweepAngle = 150f,
                            useCenter = false,
                            topLeft = Offset(prevCx, cpY + 2.dp.toPx()),
                            size = Size((cx - prevCx).coerceAtLeast(8.dp.toPx()), 11.dp.toPx()),
                            style = Stroke(width = 1.6.dp.toPx()),
                        )
                    }
                }
            }
        }
    }
}
