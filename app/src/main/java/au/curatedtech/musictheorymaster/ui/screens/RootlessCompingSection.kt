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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.style.TextOverflow
import au.curatedtech.musictheorymaster.model.CompingProgressionPreset
import au.curatedtech.musictheorymaster.model.RootlessCompingEngine
import au.curatedtech.musictheorymaster.model.RootlessVoicingForm
import au.curatedtech.musictheorymaster.ui.components.CadenceCard
import au.curatedtech.musictheorymaster.ui.components.CadenceTagChip
import au.curatedtech.musictheorymaster.ui.components.MiniVoicingKeybed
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
fun RootlessCompingSection(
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

    var selectedPreset by remember { mutableStateOf(CompingProgressionPreset.MajorTwoFiveOne) }
    var selectedRootPc by remember { mutableIntStateOf(0) }
    var startForm by remember { mutableStateOf(RootlessVoicingForm.TypeA) }
    var activeStepIdx by remember(selectedPreset, selectedRootPc, startForm) { mutableIntStateOf(0) }
    var compingSubTab by remember { mutableIntStateOf(0) }

    val sequence = remember(selectedPreset, selectedRootPc, startForm) {
        RootlessCompingEngine.buildCompingSequence(selectedPreset, selectedRootPc, startForm)
    }
    val activeStep = sequence.steps[activeStepIdx.coerceIn(0, sequence.steps.lastIndex)]

    var exportStatus by remember { mutableStateOf<String?>(null) }
    var exportError by remember { mutableStateOf(false) }

    var quizIdx by remember { mutableIntStateOf(0) }
    var selectedOpt by remember(quizIdx) { mutableStateOf<Int?>(null) }
    var verified by remember(quizIdx) { mutableStateOf<Boolean?>(null) }
    val activeQuiz = RootlessCompingEngine.quizQuestions[quizIdx % RootlessCompingEngine.quizQuestions.size]

    val midiLauncher = if (!isInspection && hasRegistryOwner) {
        rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("audio/midi")) { uri ->
            if (uri != null) {
                val seqSnap = sequence
                scope.launch {
                    val res = withContext(Dispatchers.IO) {
                        runCatching {
                            val bytes = RootlessCompingEngine.exportMidi(seqSnap)
                            context.contentResolver.openOutputStream(uri)?.use { it.write(bytes) }
                                ?: error("Unable to write MIDI file.")
                            bytes.size
                        }
                    }
                    exportError = res.isFailure
                    exportStatus = if (res.isSuccess) {
                        "Exported Rootless Comping .mid (${res.getOrThrow()} B)."
                    } else {
                        res.exceptionOrNull()?.message ?: "MIDI export failed."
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
                val seqSnap = sequence
                scope.launch {
                    val res = withContext(Dispatchers.IO) {
                        runCatching {
                            val xml = RootlessCompingEngine.exportMusicXml(seqSnap)
                            context.contentResolver.openOutputStream(uri)?.use {
                                it.write(xml.toByteArray(Charsets.UTF_8))
                            } ?: error("Unable to write MusicXML file.")
                        }
                    }
                    exportError = res.isFailure
                    exportStatus = if (res.isSuccess) {
                        "Exported Rootless Comping MusicXML (XXE-safe)."
                    } else {
                        res.exceptionOrNull()?.message ?: "MusicXML export failed."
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
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            listOf("Rootless Comping", "Gospel / Neo-Soul").forEachIndexed { idx, label ->
                val sel = compingSubTab == idx
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (sel) CadenceSelectedTint else CadenceSurfaceFloating)
                        .border(1.dp, if (sel) CadencePrimary else CadenceCardBorder, RoundedCornerShape(10.dp))
                        .clickable {
                            haptics.keyTap()
                            compingSubTab = idx
                        }
                        .padding(horizontal = 8.dp, vertical = 9.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.5.sp, fontWeight = FontWeight.Bold),
                        color = if (sel) CadencePrimary else CadenceOnSurfaceVariant,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }

        if (compingSubTab == 1) {
            GospelNeoSoulSection(
                onAuditionChord = onAuditionChord,
                onPlaySequence = onPlaySequence,
                onPlaySuccessChime = onPlaySuccessChime,
                onPlayErrorTone = onPlayErrorTone,
                onRecordXpBonus = onRecordXpBonus,
            )
            return@Column
        }

        CadenceCard(borderColor = CadenceAmberGold.copy(alpha = 0.3f)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "ROOTLESS JAZZ COMPING & GUIDE-TONES",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = CadenceAmberGold,
                            letterSpacing = 0.8.sp,
                            fontWeight = FontWeight.Bold,
                        ),
                    )
                    Text(
                        text = "${selectedPreset.label} • Key of ${sequence.keyLabel}",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = CadenceOnSurface,
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                CadenceTagChip(
                    text = "Smooth: ${sequence.totalSemitoneTravel} st",
                    accent = CadenceEmerald,
                )
            }

            Spacer(modifier = Modifier.height(6.dp))
            Text(text = selectedPreset.description, style = MaterialTheme.typography.bodySmall, color = CadenceOnSurfaceVariant)
            Spacer(modifier = Modifier.height(8.dp))

            // Preset picker
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                CompingProgressionPreset.entries.forEach { preset ->
                    val sel = preset == selectedPreset
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (sel) CadenceSelectedTint else CadenceSurfaceFloating)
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
                            color = if (sel) CadencePrimary else CadenceOnSurface,
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))
            // Key selector
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                RootlessCompingEngine.keyOptions().forEach { (kLabel, kPc) ->
                    val sel = selectedRootPc == kPc
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (sel) CadenceSecondary.copy(alpha = 0.2f) else CadenceSurfaceRecessed)
                            .border(1.dp, if (sel) CadenceSecondary else CadenceCardBorder, RoundedCornerShape(8.dp))
                            .clickable {
                                haptics.keyTap()
                                selectedRootPc = kPc
                            }
                            .padding(horizontal = 9.dp, vertical = 5.dp),
                    ) {
                        Text(
                            text = "Key: $kLabel",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = if (sel) CadenceSecondary else CadenceOnSurfaceVariant,
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            // Form A / Form B toggle
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                RootlessVoicingForm.entries.forEach { form ->
                    val sel = startForm == form
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (sel) CadenceSelectedTint else CadenceSurfaceRecessed)
                            .border(1.dp, if (sel) CadenceAmberGold else CadenceCardBorder, RoundedCornerShape(8.dp))
                            .clickable {
                                haptics.keyTap()
                                startForm = form
                            }
                            .padding(vertical = 7.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = form.label,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = if (sel) CadenceAmberGold else CadenceOnSurfaceVariant,
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            // Guide-tone canvas (3rd & 7th lines across steps)
            val laneBg = CadenceSurfaceRecessed
            val thirdTint = CadenceAmberGold
            val seventhTint = CadenceSecondary
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(laneBg)
                    .border(1.dp, CadenceCardBorder, RoundedCornerShape(10.dp))
                    .padding(10.dp),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Guide-Tone Smoothness (3rd ↔ 7th)",
                        style = MaterialTheme.typography.labelSmall,
                        color = CadenceOnSurfaceVariant,
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("Amber = 3rd", style = MaterialTheme.typography.labelSmall, color = thirdTint)
                        Text("Teal = 7th", style = MaterialTheme.typography.labelSmall, color = seventhTint)
                    }

                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(68.dp),
                    ) {
                        val allMidis = sequence.steps.flatMap { listOf(it.thirdMidi, it.seventhMidi) }
                        val minM = (allMidis.minOrNull() ?: 50) - 2
                        val maxM = (allMidis.maxOrNull() ?: 72) + 2
                        val span = (maxM - minM).coerceAtLeast(1)
                        val count = sequence.steps.size.coerceAtLeast(2)

                        fun ptFor(idx: Int, midi: Int): Offset {
                            val x = 16.dp.toPx() + (idx.toFloat() / (count - 1).toFloat()) * (size.width - 32.dp.toPx())
                            val norm = (midi - minM).toFloat() / span.toFloat()
                            val y = size.height - 10.dp.toPx() - norm * (size.height - 20.dp.toPx())
                            return Offset(x, y)
                        }

                        for (i in 0 until count - 1) {
                            drawLine(
                                color = thirdTint,
                                start = ptFor(i, sequence.steps[i].thirdMidi),
                                end = ptFor(i + 1, sequence.steps[i + 1].thirdMidi),
                                strokeWidth = 3.dp.toPx(),
                                cap = StrokeCap.Round,
                            )
                            drawLine(
                                color = seventhTint,
                                start = ptFor(i, sequence.steps[i].seventhMidi),
                                end = ptFor(i + 1, sequence.steps[i + 1].seventhMidi),
                                strokeWidth = 3.dp.toPx(),
                                cap = StrokeCap.Round,
                            )
                        }
                        for (i in 0 until count) {
                            drawCircle(color = thirdTint, radius = 5.dp.toPx(), center = ptFor(i, sequence.steps[i].thirdMidi))
                            drawCircle(color = seventhTint, radius = 5.dp.toPx(), center = ptFor(i, sequence.steps[i].seventhMidi))
                        }
                    }

                    // Step tabs
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        sequence.steps.forEachIndexed { idx, step ->
                            val sel = idx == activeStepIdx
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (sel) CadenceSelectedTint else CadenceSurfaceFloating)
                                    .border(1.dp, if (sel) CadencePrimary else CadenceCardBorder, RoundedCornerShape(8.dp))
                                    .clickable {
                                        haptics.keyTap()
                                        activeStepIdx = idx
                                        onAuditionChord(step.midis, false)
                                    }
                                    .padding(horizontal = 6.dp, vertical = 6.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                            ) {
                                Text(
                                    text = step.chordSymbol,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = if (sel) CadencePrimary else CadenceOnSurface,
                                    maxLines = 1,
                                )
                                Text(
                                    text = if (step.form == RootlessVoicingForm.TypeA) "Type A" else "Type B",
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                    color = CadenceAmberGold,
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "${activeStep.chordSymbol} (${activeStep.romanLabel}) · ${activeStep.noteNames.joinToString("–")} · ${activeStep.guideToneSummary}",
                style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace, fontWeight = FontWeight.SemiBold),
                color = CadenceOnSurface,
            )
            Spacer(modifier = Modifier.height(6.dp))
            MiniVoicingKeybed(
                highlightedPitchClasses = activeStep.keybedHighlightIds,
                thirdAccentNote = activeStep.thirdKeybedId,
                thirdIntervalSymbol = "3rd",
            )

            Spacer(modifier = Modifier.height(10.dp))
            Button(
                onClick = {
                    haptics.keyTap()
                    onPlaySequence(sequence.steps.map { it.midis }, 680)
                },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = CadencePrimary, contentColor = CadenceOnPrimary),
            ) {
                Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Hear Comping Progression", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
            }

            Spacer(modifier = Modifier.height(8.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = {
                        haptics.keyTap()
                        midiLauncher?.launch("rootless_${selectedPreset.id}_${sequence.keyLabel}.mid")
                    },
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                ) {
                    Icon(Icons.Default.AudioFile, contentDescription = null, modifier = Modifier.size(15.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Export Comping .mid", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = CadenceSecondary, maxLines = 1)
                }
                OutlinedButton(
                    onClick = {
                        haptics.keyTap()
                        xmlLauncher?.launch("rootless_${selectedPreset.id}_${sequence.keyLabel}.musicxml")
                    },
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                ) {
                    Icon(Icons.Default.Description, contentDescription = null, modifier = Modifier.size(15.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Export Comping .xml", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = CadenceSecondary, maxLines = 1)
                }
            }

            if (exportStatus != null) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = exportStatus!!,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (exportError) CadenceErrorVivid else CadenceEmerald,
                )
            }
        }

        // Quiz Card
        CadenceCard {
            Text(
                text = "Guide-Tone Comping Drill",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = CadenceOnSurface,
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(text = activeQuiz.prompt, style = MaterialTheme.typography.bodySmall, color = CadenceOnSurface)
            Spacer(modifier = Modifier.height(8.dp))

            activeQuiz.options.forEachIndexed { idx, opt ->
                val isPicked = selectedOpt == idx
                val isRight = idx == activeQuiz.correctIndex
                val borderCol = when {
                    verified == null && isPicked -> CadencePrimary
                    verified != null && isRight -> CadenceEmerald
                    verified != null && isPicked && !isRight -> CadenceErrorVivid
                    else -> CadenceCardBorder
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 3.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(CadenceSurfaceFloating)
                        .border(1.dp, borderCol, RoundedCornerShape(8.dp))
                        .clickable(enabled = verified == null) {
                            haptics.keyTap()
                            selectedOpt = idx
                            val ok = idx == activeQuiz.correctIndex
                            verified = ok
                            if (ok) {
                                onPlaySuccessChime()
                                onRecordXpBonus(20)
                            } else {
                                onPlayErrorTone()
                            }
                        }
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                ) {
                    Text(text = opt, style = MaterialTheme.typography.bodySmall, color = CadenceOnSurface)
                }
            }

            if (verified != null) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = activeQuiz.explanation,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (verified == true) CadenceEmerald else CadenceAmberGold,
                )
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedButton(
                    onClick = {
                        haptics.keyTap()
                        quizIdx += 1
                    },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text("Next Comping Question", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = CadencePrimary)
                }
            }
        }
    }
}
