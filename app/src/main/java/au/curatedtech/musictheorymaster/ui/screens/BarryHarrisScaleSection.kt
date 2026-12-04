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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import au.curatedtech.musictheorymaster.model.BarryHarrisBorrowKind
import au.curatedtech.musictheorymaster.model.BarryHarrisScaleEngine
import au.curatedtech.musictheorymaster.model.BarryHarrisScaleMode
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
fun BarryHarrisScaleSection(
    onAuditionChord: (List<Int>, Boolean) -> Unit = { _, _ -> },
    onPlaySequence: (List<List<Int>>, Int) -> Unit = { _, _ -> },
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

    var rootPc by remember { mutableIntStateOf(0) }
    var scaleMode by remember { mutableStateOf(BarryHarrisScaleMode.Major6thDim) }
    var borrowKind by remember { mutableStateOf(BarryHarrisBorrowKind.Dom7FromDimLower1) }

    val scaleSteps = remember(rootPc, scaleMode) {
        BarryHarrisScaleEngine.buildScaleHarmonization(rootPc, scaleMode)
    }
    val borrowed = remember(rootPc, scaleMode, borrowKind) {
        BarryHarrisScaleEngine.buildBorrowedVoicing(rootPc, scaleMode, borrowKind)
    }

    var exportStatus by remember { mutableStateOf<String?>(null) }
    var exportError by remember { mutableStateOf(false) }

    var quizIdx by remember { mutableIntStateOf(0) }
    var selectedOpt by remember(quizIdx) { mutableStateOf<Int?>(null) }
    var verified by remember(quizIdx) { mutableStateOf<Boolean?>(null) }
    val activeQuiz = BarryHarrisScaleEngine.quizQuestions[quizIdx % BarryHarrisScaleEngine.quizQuestions.size]

    val midiLauncher = if (!isInspection && hasRegistryOwner) {
        rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("audio/midi")) { uri ->
            if (uri != null) {
                val rSnap = rootPc
                val mSnap = scaleMode
                scope.launch {
                    val outcome = withContext(Dispatchers.IO) {
                        runCatching {
                            val bytes = BarryHarrisScaleEngine.exportMidi(rSnap, mSnap)
                            context.contentResolver.openOutputStream(uri)?.use { it.write(bytes) }
                                ?: error("Unable to open MIDI output.")
                            bytes.size
                        }
                    }
                    exportError = outcome.isFailure
                    exportStatus = if (outcome.isSuccess) {
                        "Exported ${mSnap.shortChord} scale MIDI (${outcome.getOrDefault(0)} B)."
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
                val rSnap = rootPc
                val mSnap = scaleMode
                scope.launch {
                    val outcome = withContext(Dispatchers.IO) {
                        runCatching {
                            val xml = BarryHarrisScaleEngine.exportMusicXml(rSnap, mSnap)
                            context.contentResolver.openOutputStream(uri)?.use {
                                it.write(xml.toByteArray(Charsets.UTF_8))
                            } ?: error("Unable to open MusicXML output.")
                        }
                    }
                    exportError = outcome.isFailure
                    exportStatus = if (outcome.isSuccess) {
                        "Exported ${mSnap.shortChord} MusicXML (XXE-safe)."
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
                        text = "BARRY HARRIS 6TH-DIMINISHED LAB",
                        style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.7.sp, fontWeight = FontWeight.Bold),
                        color = CadenceSecondary,
                    )
                    Text(
                        text = "8-Note Drop-2 & Borrowing Studio",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = CadenceOnSurface,
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                CadenceTagChip(text = scaleMode.shortChord, accent = CadenceAmberGold)
            }

            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                BarryHarrisScaleEngine.keyOptions.forEach { (kPc, kLabel) ->
                    val sel = rootPc == kPc
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (sel) CadenceSelectedTint else CadenceSurfaceRecessed)
                            .border(1.dp, if (sel) CadenceSecondary else CadenceCardBorder, RoundedCornerShape(8.dp))
                            .clickable {
                                haptics.keyTap()
                                rootPc = kPc
                            }
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                    ) {
                        Text(
                            text = kLabel,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = if (sel) CadenceSecondary else CadenceOnSurfaceVariant,
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                BarryHarrisScaleMode.entries.forEach { mode ->
                    val sel = scaleMode == mode
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (sel) CadenceSelectedTint else CadenceSurfaceFloating)
                            .border(1.dp, if (sel) CadencePrimary else CadenceCardBorder, RoundedCornerShape(8.dp))
                            .clickable {
                                haptics.keyTap()
                                scaleMode = mode
                            }
                            .padding(horizontal = 8.dp, vertical = 7.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = mode.label,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = if (sel) CadencePrimary else CadenceOnSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            Text(text = scaleMode.summary, style = MaterialTheme.typography.bodySmall, color = CadenceOnSurfaceVariant)

            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                scaleSteps.forEach { st ->
                    val accent = if (st.isDiminished) CadenceAmberGold else CadenceEmerald
                    Column(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(CadenceSurfaceRecessed)
                            .border(1.dp, accent.copy(alpha = 0.65f), RoundedCornerShape(8.dp))
                            .clickable {
                                haptics.keyTap()
                                onAuditionChord(st.midis, false)
                            }
                            .padding(horizontal = 9.dp, vertical = 6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text(
                            text = st.melodyNoteName,
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = CadenceOnSurface,
                        )
                        Text(
                            text = st.chordQualityTag,
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold),
                            color = accent,
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                BarryHarrisBorrowKind.entries.forEach { kind ->
                    val sel = borrowKind == kind
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (sel) CadenceSelectedTint else CadenceSurfaceFloating)
                            .border(1.dp, if (sel) CadenceAmberGold else CadenceCardBorder, RoundedCornerShape(8.dp))
                            .clickable {
                                haptics.keyTap()
                                borrowKind = kind
                            }
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                    ) {
                        Text(
                            text = kind.shortLabel,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = if (sel) CadenceAmberGold else CadenceOnSurfaceVariant,
                            maxLines = 1,
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(CadenceSurfaceRecessed)
                    .border(1.dp, CadenceCardBorder, RoundedCornerShape(10.dp))
                    .padding(10.dp),
            ) {
                Text(
                    text = "${borrowed.symbol} (${borrowed.kind.chordFormula})",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = CadenceOnSurface,
                )
                Text(
                    text = "Drop-2: ${borrowed.noteNames.joinToString(" – ")}",
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                    color = CadenceEmerald,
                )
                Text(
                    text = borrowed.movedNoteSummary,
                    style = MaterialTheme.typography.bodySmall,
                    color = CadenceOnSurfaceVariant,
                )
            }

            Spacer(modifier = Modifier.height(10.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = {
                        haptics.keyTap()
                        onPlaySequence(scaleSteps.map { it.midis }, 320)
                    },
                    modifier = Modifier.weight(1.08f),
                    colors = ButtonDefaults.buttonColors(containerColor = CadencePrimary, contentColor = CadenceOnPrimary),
                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 10.dp),
                ) {
                    Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = null, modifier = Modifier.size(15.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Hear 8-Chord Scale", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                OutlinedButton(
                    onClick = {
                        haptics.keyTap()
                        onAuditionChord(borrowed.midis, true)
                    },
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 10.dp),
                ) {
                    Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(15.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Hear Borrowed Chord", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = CadenceSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = {
                        haptics.keyTap()
                        midiLauncher?.launch("barry_harris_6th_dim.mid")
                    },
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                ) {
                    Icon(Icons.Default.AudioFile, contentDescription = null, modifier = Modifier.size(15.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("6th-Dim .mid", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = CadenceSecondary, maxLines = 1)
                }
                OutlinedButton(
                    onClick = {
                        haptics.keyTap()
                        xmlLauncher?.launch("barry_harris_6th_dim.musicxml")
                    },
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                ) {
                    Icon(Icons.Default.Description, contentDescription = null, modifier = Modifier.size(15.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("6th-Dim .xml", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = CadenceAmberGold, maxLines = 1)
                }
            }

            if (exportStatus != null) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = exportStatus.orEmpty(),
                    style = MaterialTheme.typography.labelSmall,
                    color = if (exportError) CadenceErrorVivid else CadenceEmerald,
                )
            }
        }

        CadenceCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(text = "6th-Diminished Drill", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = CadenceOnSurface)
                CadenceTagChip(text = "Q${(quizIdx % BarryHarrisScaleEngine.quizQuestions.size) + 1}/${BarryHarrisScaleEngine.quizQuestions.size}", accent = CadenceAmberGold)
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = activeQuiz.prompt, style = MaterialTheme.typography.bodyMedium, color = CadenceOnSurface)
            Spacer(modifier = Modifier.height(8.dp))
            activeQuiz.options.forEachIndexed { idx, opt ->
                val isSel = selectedOpt == idx
                val isCorrect = idx == activeQuiz.correctIndex
                val borderCol = when {
                    verified != null && isCorrect -> CadenceEmerald
                    verified != null && isSel && !isCorrect -> CadenceErrorVivid
                    isSel -> CadencePrimary
                    else -> CadenceCardBorder
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 3.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (isSel) CadenceSelectedTint else CadenceSurfaceFloating)
                        .border(1.dp, borderCol, RoundedCornerShape(10.dp))
                        .clickable(enabled = verified == null) {
                            selectedOpt = idx
                            val ok = idx == activeQuiz.correctIndex
                            verified = ok
                            if (ok) {
                                haptics.confirm()
                                onPlaySuccessChime()
                                onRecordXpBonus(20)
                            } else {
                                haptics.reject()
                                onPlayErrorTone()
                            }
                        }
                        .padding(horizontal = 12.dp, vertical = 9.dp),
                ) {
                    Text(text = opt, style = MaterialTheme.typography.bodySmall, color = CadenceOnSurface)
                }
            }
            if (verified != null) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(text = activeQuiz.explanation, style = MaterialTheme.typography.bodySmall, color = if (verified == true) CadenceEmerald else CadenceAmberGold)
                Spacer(modifier = Modifier.height(8.dp))
                Button(
                    onClick = {
                        haptics.keyTap()
                        quizIdx = (quizIdx + 1) % BarryHarrisScaleEngine.quizQuestions.size
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = CadenceSecondary, contentColor = CadenceOnPrimary),
                ) {
                    Text("Next 6th-Dim Question", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
                }
            }
        }
    }
}
