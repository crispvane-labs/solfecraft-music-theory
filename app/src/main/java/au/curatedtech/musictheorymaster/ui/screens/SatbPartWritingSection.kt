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
import androidx.compose.material.icons.filled.AudioFile
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Remove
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
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import au.curatedtech.musictheorymaster.model.SatbChordVoicing
import au.curatedtech.musictheorymaster.model.SatbPartWritingEngine
import au.curatedtech.musictheorymaster.model.SatbVoice
import au.curatedtech.musictheorymaster.model.SatbVoiceLeadingEngine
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
fun SatbPartWritingSection(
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

    var exerciseIdx by remember { mutableIntStateOf(0) }
    val exercise = SatbPartWritingEngine.exercises[
        exerciseIdx.coerceIn(0, SatbPartWritingEngine.exercises.lastIndex),
    ]
    var editedChords by remember(exerciseIdx) { mutableStateOf(exercise.startingChords) }
    var selectedChordIdx by remember(exerciseIdx) { mutableIntStateOf(1.coerceAtMost(exercise.startingChords.lastIndex)) }
    var submittedNote by remember(exerciseIdx) { mutableStateOf<String?>(null) }
    var exportStatus by remember { mutableStateOf<String?>(null) }
    var exportError by remember { mutableStateOf(false) }

    val grade = remember(exercise, editedChords) {
        SatbPartWritingEngine.gradeExercise(exercise, editedChords)
    }
    val safeChordIdx = selectedChordIdx.coerceIn(0, editedChords.lastIndex)
    val activeChord = editedChords[safeChordIdx]
    val flaggedIndices = remember(grade) {
        grade.voiceLeadingIssues.map { it.chordIndex }.toSet()
    }

    val midiLauncher = if (!isInspection && hasRegistryOwner) {
        rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("audio/midi")) { uri ->
            if (uri != null) {
                val snapChords = editedChords
                val snapTitle = exercise.title
                scope.launch {
                    val outcome = withContext(Dispatchers.IO) {
                        runCatching {
                            val bytes = SatbPartWritingEngine.exportMidi(snapTitle, snapChords)
                            context.contentResolver.openOutputStream(uri)?.use { it.write(bytes) }
                                ?: error("Unable to open destination MIDI file.")
                            bytes.size
                        }
                    }
                    exportError = outcome.isFailure
                    exportStatus = if (outcome.isSuccess) {
                        "Exported SATB MIDI (${outcome.getOrThrow()} B)."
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
                val snapChords = editedChords
                val snapTitle = exercise.title
                scope.launch {
                    val outcome = withContext(Dispatchers.IO) {
                        runCatching {
                            val xml = SatbPartWritingEngine.exportMusicXml(snapTitle, snapChords)
                            context.contentResolver.openOutputStream(uri)?.use {
                                it.write(xml.toByteArray(Charsets.UTF_8))
                            } ?: error("Unable to open destination MusicXML file.")
                        }
                    }
                    exportError = outcome.isFailure
                    exportStatus = if (outcome.isSuccess) {
                        "Exported SATB MusicXML (XXE-safe 4.0)."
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
        CadenceCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "INTERACTIVE SATB PART-WRITING",
                        style = MaterialTheme.typography.labelSmall.copy(
                            letterSpacing = 0.8.sp,
                            fontWeight = FontWeight.Bold,
                        ),
                        color = CadenceSecondary,
                    )
                    Text(
                        text = "${exercise.title} (${exercise.keyLabel})",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = CadenceOnSurface,
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                CadenceTagChip(
                    text = "Score: ${grade.scorePercent}/100",
                    accent = when {
                        grade.passed -> CadenceEmerald
                        grade.scorePercent >= 65 -> CadenceAmberGold
                        else -> CadenceErrorVivid
                    },
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                SatbPartWritingEngine.exercises.forEachIndexed { idx, ex ->
                    val selected = idx == exerciseIdx
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(if (selected) CadenceSelectedTint else CadenceSurfaceFloating)
                            .border(1.dp, if (selected) CadencePrimary else CadenceCardBorder, CircleShape)
                            .clickable {
                                haptics.keyTap()
                                exerciseIdx = idx
                                exportStatus = null
                            }
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                    ) {
                        Text(
                            text = ex.shortLabel,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = if (selected) CadencePrimary else CadenceOnSurfaceVariant,
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            PartWritingGrandStaffPreview(
                chords = editedChords,
                selectedIndex = safeChordIdx,
                flaggedIndices = flaggedIndices,
            )

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                editedChords.forEachIndexed { idx, chord ->
                    val selected = idx == safeChordIdx
                    val flagged = idx in flaggedIndices
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (selected) CadenceSelectedTint else CadenceSurfaceRecessed)
                            .border(
                                1.dp,
                                when {
                                    flagged -> CadenceErrorVivid
                                    selected -> CadencePrimary
                                    else -> CadenceCardBorder
                                },
                                RoundedCornerShape(8.dp),
                            )
                            .clickable {
                                haptics.keyTap()
                                selectedChordIdx = idx
                            }
                            .padding(vertical = 7.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = chord.romanLabel,
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = if (flagged) CadenceErrorVivid else if (selected) CadencePrimary else CadenceOnSurface,
                            maxLines = 1,
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Editable S, A, T voice steppers + locked Bass reference
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf(SatbVoice.Soprano, SatbVoice.Alto, SatbVoice.Tenor).forEach { voice ->
                    val midi = activeChord.midiFor(voice)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(9.dp))
                            .background(CadenceSurfaceRecessed)
                            .border(1.dp, CadenceCardBorder, RoundedCornerShape(9.dp))
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${voice.label}: ${SatbVoiceLeadingEngine.noteLabel(midi)}",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = CadenceOnSurface,
                            )
                            Text(
                                text = "Range ${SatbVoiceLeadingEngine.noteLabel(voice.minMidi)}–${SatbVoiceLeadingEngine.noteLabel(voice.maxMidi)}",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                color = CadenceOnSurfaceVariant,
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(CadenceSurfaceFloating)
                                    .border(1.dp, CadenceCardBorder, RoundedCornerShape(8.dp))
                                    .clickable {
                                        haptics.keyTap()
                                        editedChords = SatbPartWritingEngine.nudgeVoice(editedChords, safeChordIdx, voice, -1)
                                        submittedNote = null
                                    },
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(Icons.Filled.Remove, contentDescription = "Lower ${voice.label}", modifier = Modifier.size(16.dp), tint = CadenceOnSurface)
                            }
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(CadenceSurfaceFloating)
                                    .border(1.dp, CadenceCardBorder, RoundedCornerShape(8.dp))
                                    .clickable {
                                        haptics.keyTap()
                                        editedChords = SatbPartWritingEngine.nudgeVoice(editedChords, safeChordIdx, voice, +1)
                                        submittedNote = null
                                    },
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(Icons.Filled.Add, contentDescription = "Raise ${voice.label}", modifier = Modifier.size(16.dp), tint = CadenceOnSurface)
                            }
                        }
                    }
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(9.dp))
                        .background(CadenceSurfaceFloating)
                        .border(1.dp, CadenceCardBorder, RoundedCornerShape(9.dp))
                        .padding(horizontal = 10.dp, vertical = 7.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Bass (Given Line): ${SatbVoiceLeadingEngine.noteLabel(activeChord.bassMidi)}",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = CadenceSecondary,
                    )
                    Text(
                        text = "Locked",
                        style = MaterialTheme.typography.labelSmall,
                        color = CadenceOnSurfaceVariant,
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            val combinedDiagnostics = grade.chordToneNotes + grade.voiceLeadingIssues.map { it.detail }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(CadenceSurfaceRecessed)
                    .border(
                        1.dp,
                        if (combinedDiagnostics.isEmpty()) CadenceEmerald.copy(alpha = 0.45f) else CadenceErrorVivid.copy(alpha = 0.45f),
                        RoundedCornerShape(10.dp),
                    )
                    .padding(10.dp),
            ) {
                if (combinedDiagnostics.isEmpty()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp), tint = CadenceEmerald)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Clean voice-leading and full chord-tone realization!",
                            style = MaterialTheme.typography.bodySmall,
                            color = CadenceEmerald,
                        )
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        combinedDiagnostics.take(3).forEach { msg ->
                            Text(
                                text = "• $msg",
                                style = MaterialTheme.typography.bodySmall,
                                color = CadenceErrorVivid,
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
                Button(
                    onClick = {
                        haptics.confirm()
                        onPlayProgression(editedChords.map { it.midiNotesSorted() }, 680)
                    },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = CadencePrimary, contentColor = CadenceOnPrimary),
                ) {
                    Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Hear 4-Part Score", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis)
                }
                OutlinedButton(
                    onClick = {
                        if (grade.passed) {
                            haptics.confirm()
                            onPlaySuccessChime()
                            onRecordXpBonus(20)
                            submittedNote = "Graded ${grade.scorePercent}/100 — clean 4-part submission (+20 XP)!"
                        } else {
                            haptics.reject()
                            onPlayErrorTone()
                            submittedNote = "Graded ${grade.scorePercent}/100 — resolve highlighted faults above."
                        }
                    },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 10.dp),
                ) {
                    Text("Grade & Submit", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = CadenceSecondary, maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis)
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
                        editedChords = exercise.referenceChords
                        submittedNote = "Loaded model solution for study."
                    },
                    modifier = Modifier.weight(1.1f),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 4.dp, vertical = 8.dp),
                ) {
                    Text("Apply Reference", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = CadenceAmberGold, maxLines = 1, softWrap = false)
                }
                OutlinedButton(
                    onClick = {
                        haptics.keyTap()
                        if (midiLauncher != null) {
                            midiLauncher.launch("${exercise.id}.mid")
                        } else {
                            exportError = false
                            exportStatus = "MIDI picker unavailable in test preview."
                        }
                    },
                    modifier = Modifier.weight(0.95f),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 4.dp, vertical = 8.dp),
                ) {
                    Icon(Icons.Filled.AudioFile, contentDescription = null, modifier = Modifier.size(14.dp), tint = CadenceSecondary)
                    Spacer(modifier = Modifier.width(3.dp))
                    Text("Export Part .mid", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = CadenceSecondary, maxLines = 1, softWrap = false)
                }
                OutlinedButton(
                    onClick = {
                        haptics.keyTap()
                        if (xmlLauncher != null) {
                            xmlLauncher.launch("${exercise.id}.musicxml")
                        } else {
                            exportError = false
                            exportStatus = "MusicXML picker unavailable in test preview."
                        }
                    },
                    modifier = Modifier.weight(0.95f),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 4.dp, vertical = 8.dp),
                ) {
                    Icon(Icons.Filled.Description, contentDescription = null, modifier = Modifier.size(14.dp), tint = CadenceSecondary)
                    Spacer(modifier = Modifier.width(3.dp))
                    Text("Export Part .xml", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = CadenceSecondary, maxLines = 1, softWrap = false)
                }
            }

            submittedNote?.let { note ->
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = note,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (grade.passed) CadenceEmerald else CadenceAmberGold,
                )
            }
            exportStatus?.let { msg ->
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = msg,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (exportError) CadenceErrorVivid else CadenceEmerald,
                )
            }
        }
    }
}

@Composable
private fun PartWritingGrandStaffPreview(
    chords: List<SatbChordVoicing>,
    selectedIndex: Int,
    flaggedIndices: Set<Int>,
) {
    val diatonicPcMap = intArrayOf(0, 0, 1, 1, 2, 3, 3, 4, 5, 5, 6, 6)
    fun diatonicStep(midi: Int): Int {
        val safe = midi.coerceIn(21, 108)
        return ((safe / 12) - 1) * 7 + diatonicPcMap[safe % 12]
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(172.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(CadenceSurfaceContainerLowest)
            .border(1.dp, CadenceCardBorder, RoundedCornerShape(12.dp))
            .semantics { contentDescription = "Live 4-part grand staff for part-writing" }
            .padding(horizontal = 10.dp, vertical = 8.dp),
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val lineGap = 7.dp.toPx()
            val halfStep = lineGap * 0.5f
            val trebleTopY = 16.dp.toPx()
            val trebleBottomY = trebleTopY + lineGap * 4f
            val bassTopY = trebleBottomY + 26.dp.toPx()
            val bassBottomY = bassTopY + lineGap * 4f
            val startX = w * 0.05f
            val endX = w * 0.96f

            drawLine(
                color = CadenceStaveLine.copy(alpha = 0.65f),
                start = Offset(startX, trebleTopY),
                end = Offset(startX, bassBottomY),
                strokeWidth = 2.dp.toPx(),
            )
            for (line in 0..4) {
                val ty = trebleTopY + line * lineGap
                drawLine(CadenceStaveLine.copy(alpha = 0.45f), Offset(startX, ty), Offset(endX, ty), 1.1.dp.toPx())
                val by = bassTopY + line * lineGap
                drawLine(CadenceStaveLine.copy(alpha = 0.45f), Offset(startX, by), Offset(endX, by), 1.1.dp.toPx())
            }

            val count = chords.size.coerceAtLeast(1)
            val usableW = (endX - startX) * 0.86f
            chords.forEachIndexed { idx, chord ->
                val cx = startX + w * 0.08f + ((idx + 0.5f) / count) * usableW
                val selected = idx == selectedIndex
                val flagged = idx in flaggedIndices
                val headColor = when {
                    flagged -> CadenceErrorVivid
                    selected -> CadencePrimary
                    else -> CadenceOnSurface
                }

                // Treble: Soprano & Alto (E4 = step 30)
                listOf(chord.sopranoMidi, chord.altoMidi).forEach { m ->
                    val y = trebleBottomY - (diatonicStep(m) - 30) * halfStep
                    drawCircle(color = headColor, radius = 4.2.dp.toPx(), center = Offset(cx, y))
                }
                // Bass: Tenor & Bass (G2 = step 18)
                listOf(chord.tenorMidi, chord.bassMidi).forEach { m ->
                    val y = bassBottomY - (diatonicStep(m) - 18) * halfStep
                    drawCircle(color = headColor, radius = 4.2.dp.toPx(), center = Offset(cx, y))
                }
            }
        }
    }
}
