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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import au.curatedtech.musictheorymaster.model.DoubleCounterpointAxis
import au.curatedtech.musictheorymaster.model.DoubleCounterpointEngine
import au.curatedtech.musictheorymaster.model.DoubleCounterpointPreset
import au.curatedtech.musictheorymaster.model.DoubleCounterpointReport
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
fun DoubleCounterpointSection(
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

    var axis by remember { mutableStateOf(DoubleCounterpointAxis.Octave8ve) }
    var preset by remember { mutableStateOf(DoubleCounterpointPreset.BachInvention8veClean) }
    val report = remember(preset, axis) { DoubleCounterpointEngine.analyze(preset, axis) }

    var exportStatus by remember { mutableStateOf<String?>(null) }
    var exportError by remember { mutableStateOf(false) }

    var quizIdx by remember { mutableIntStateOf(0) }
    var selectedOpt by remember(quizIdx) { mutableStateOf<Int?>(null) }
    var verified by remember(quizIdx) { mutableStateOf<Boolean?>(null) }
    val activeQuiz = DoubleCounterpointEngine.quizQuestions[quizIdx % DoubleCounterpointEngine.quizQuestions.size]

    val midiLauncher = if (!isInspection && hasRegistryOwner) {
        rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("audio/midi")) { uri ->
            if (uri != null) {
                val snap = report
                scope.launch {
                    val outcome = withContext(Dispatchers.IO) {
                        runCatching {
                            val bytes = DoubleCounterpointEngine.exportMidi(snap)
                            context.contentResolver.openOutputStream(uri)?.use { it.write(bytes) }
                                ?: error("Unable to open MIDI destination.")
                            bytes.size
                        }
                    }
                    exportError = outcome.isFailure
                    exportStatus = if (outcome.isSuccess) {
                        "Exported Invertible Counterpoint MIDI (${outcome.getOrDefault(0)} B)."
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
                val snap = report
                scope.launch {
                    val outcome = withContext(Dispatchers.IO) {
                        runCatching {
                            val xml = DoubleCounterpointEngine.exportMusicXml(snap)
                            context.contentResolver.openOutputStream(uri)?.use {
                                it.write(xml.toByteArray(Charsets.UTF_8))
                            } ?: error("Unable to open MusicXML destination.")
                        }
                    }
                    exportError = outcome.isFailure
                    exportStatus = if (outcome.isSuccess) {
                        "Exported Invertible Counterpoint MusicXML."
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
                        text = "DOUBLE COUNTERPOINT LAB",
                        style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.7.sp, fontWeight = FontWeight.Bold),
                        color = CadenceSecondary,
                    )
                    Text(
                        text = "Invertible 8ve, 10th & 12th Studio",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = CadenceOnSurface,
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                CadenceTagChip(
                    text = if (report.warningCount == 0) "Clean Invert" else "${report.warningCount} Flags",
                    accent = if (report.warningCount == 0) CadenceEmerald else CadenceAmberGold,
                )
            }

            Spacer(modifier = Modifier.height(10.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                DoubleCounterpointAxis.entries.forEach { ax ->
                    val sel = axis == ax
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (sel) CadenceSelectedTint else CadenceSurfaceRecessed)
                            .border(1.dp, if (sel) CadenceSecondary else CadenceCardBorder, RoundedCornerShape(8.dp))
                            .clickable {
                                haptics.keyTap()
                                axis = ax
                            }
                            .padding(vertical = 7.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = ax.shortLabel,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = if (sel) CadenceSecondary else CadenceOnSurfaceVariant,
                            maxLines = 1,
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                DoubleCounterpointPreset.entries.forEach { item ->
                    val sel = preset == item
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (sel) CadenceSelectedTint else CadenceSurfaceFloating)
                            .border(1.dp, if (sel) CadencePrimary else CadenceCardBorder, RoundedCornerShape(8.dp))
                            .clickable {
                                haptics.keyTap()
                                preset = item
                            }
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                    ) {
                        Text(
                            text = item.shortLabel,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = if (sel) CadencePrimary else CadenceOnSurfaceVariant,
                            maxLines = 1,
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            DoubleCounterpointPlotCanvas(report = report, modifier = Modifier.fillMaxWidth().height(92.dp))

            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                report.steps.forEach { st ->
                    val col = if (st.flagsDissonanceOrParallel) CadenceAmberGold else CadenceEmerald
                    Column(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(CadenceSurfaceRecessed)
                            .border(1.dp, col.copy(alpha = 0.65f), RoundedCornerShape(8.dp))
                            .padding(horizontal = 8.dp, vertical = 5.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text(
                            text = "b${st.beatIndex + 1}",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            color = CadenceOnSurfaceVariant,
                        )
                        Text(
                            text = "${st.origIntervalLabel}→${st.invIntervalLabel}",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = col,
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = report.verdictSummary,
                style = MaterialTheme.typography.bodySmall,
                color = if (report.warningCount == 0) CadenceEmerald else CadenceAmberGold,
            )

            Spacer(modifier = Modifier.height(10.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = {
                        haptics.keyTap()
                        onPlayProgression(report.steps.map { listOf(it.origLowerMidi, it.origUpperMidi) }, 420)
                    },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(containerColor = CadencePrimary, contentColor = CadenceOnPrimary),
                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 10.dp),
                ) {
                    Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = null, modifier = Modifier.size(15.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Hear Original Pair", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                OutlinedButton(
                    onClick = {
                        haptics.keyTap()
                        onPlayProgression(report.steps.map { listOf(it.invLowerMidi, it.invUpperMidi).sorted() }, 420)
                    },
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 10.dp),
                ) {
                    Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(15.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Hear Inverted Pair", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = CadenceSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = {
                        haptics.keyTap()
                        midiLauncher?.launch("invertible_counterpoint.mid")
                    },
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                ) {
                    Icon(Icons.Default.AudioFile, contentDescription = null, modifier = Modifier.size(15.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Invertible .mid", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = CadenceSecondary, maxLines = 1)
                }
                OutlinedButton(
                    onClick = {
                        haptics.keyTap()
                        xmlLauncher?.launch("invertible_counterpoint.musicxml")
                    },
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                ) {
                    Icon(Icons.Default.Description, contentDescription = null, modifier = Modifier.size(15.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Invertible .xml", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = CadenceAmberGold, maxLines = 1)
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
                Text(text = "Invertible Counterpoint Drill", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = CadenceOnSurface)
                CadenceTagChip(text = "Q${(quizIdx % DoubleCounterpointEngine.quizQuestions.size) + 1}/${DoubleCounterpointEngine.quizQuestions.size}", accent = CadenceAmberGold)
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
                        quizIdx = (quizIdx + 1) % DoubleCounterpointEngine.quizQuestions.size
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = CadenceSecondary, contentColor = CadenceOnPrimary),
                ) {
                    Text("Next Invertible Question", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
                }
            }
        }
    }
}

@Composable
private fun DoubleCounterpointPlotCanvas(
    report: DoubleCounterpointReport,
    modifier: Modifier = Modifier,
) {
    val gridCol = CadenceOutline.copy(alpha = 0.25f)
    val origUCol = CadencePrimary
    val origLCol = CadenceSecondary
    val invCol = CadenceEmerald
    val flagCol = CadenceAmberGold

    Canvas(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(CadenceSurfaceRecessed)
            .border(1.dp, CadenceCardBorder, RoundedCornerShape(10.dp))
            .padding(8.dp),
    ) {
        val steps = report.steps
        if (steps.isEmpty()) return@Canvas
        val allPitches = steps.flatMap { listOf(it.origUpperMidi, it.origLowerMidi, it.invUpperMidi, it.invLowerMidi) }
        val minM = (allPitches.minOrNull() ?: 48) - 2
        val maxM = (allPitches.maxOrNull() ?: 84) + 2
        val span = (maxM - minM).coerceAtLeast(12).toFloat()

        fun xAt(i: Int): Float = if (steps.size <= 1) size.width / 2f else (i.toFloat() / (steps.size - 1).toFloat()) * (size.width - 16f) + 8f
        fun yAt(m: Int): Float = size.height - 8f - ((m - minM).toFloat() / span) * (size.height - 16f)

        val dash = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f)
        for (i in 0 until steps.lastIndex) {
            drawLine(gridCol, Offset(xAt(i), 0f), Offset(xAt(i), size.height), strokeWidth = 1f)
            drawLine(origUCol, Offset(xAt(i), yAt(steps[i].origUpperMidi)), Offset(xAt(i + 1), yAt(steps[i + 1].origUpperMidi)), strokeWidth = 3f)
            drawLine(origLCol, Offset(xAt(i), yAt(steps[i].origLowerMidi)), Offset(xAt(i + 1), yAt(steps[i + 1].origLowerMidi)), strokeWidth = 3f)
            drawLine(invCol, Offset(xAt(i), yAt(steps[i].invUpperMidi)), Offset(xAt(i + 1), yAt(steps[i + 1].invUpperMidi)), strokeWidth = 3f, pathEffect = dash)
        }
        steps.forEachIndexed { idx, st ->
            if (st.flagsDissonanceOrParallel) {
                drawCircle(flagCol, radius = 5f, center = Offset(xAt(idx), yAt(st.invUpperMidi)))
            }
        }
    }
}
