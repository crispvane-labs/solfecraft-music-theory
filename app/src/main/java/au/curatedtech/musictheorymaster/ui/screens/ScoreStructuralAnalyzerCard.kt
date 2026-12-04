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
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.UploadFile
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import au.curatedtech.musictheorymaster.midi.SafeScoreImporter
import au.curatedtech.musictheorymaster.midi.ScoreAnalysisReport
import au.curatedtech.musictheorymaster.midi.ScoreAnalysisResult
import au.curatedtech.musictheorymaster.midi.ScoreAnalyzerPreset
import au.curatedtech.musictheorymaster.midi.ScoreStructuralAnalyzer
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
fun ScoreStructuralAnalyzerCard(
    onPlayProgression: (List<List<Int>>) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val haptics = rememberCadenceHaptics()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val isInspection = LocalInspectionMode.current
    val hasRegistryOwner = LocalActivityResultRegistryOwner.current != null

    var selectedPreset by remember { mutableStateOf(ScoreAnalyzerPreset.BachCMajor) }
    var activeReport by remember {
        mutableStateOf<ScoreAnalysisReport?>(
            (ScoreStructuralAnalyzer.analyzePreset(ScoreAnalyzerPreset.BachCMajor) as? ScoreAnalysisResult.Success)?.report,
        )
    }
    var statusMessage by remember { mutableStateOf<String?>(null) }
    var isErrorStatus by remember { mutableStateOf(false) }

    val importLauncher = if (!isInspection && hasRegistryOwner) {
        rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
            if (uri != null) {
                scope.launch {
                    val outcome = withContext(Dispatchers.IO) {
                        runCatching {
                            context.contentResolver.openInputStream(uri)?.use { stream ->
                                SafeScoreImporter.readBoundedBytes(stream)
                            } ?: Result.failure(IllegalArgumentException("Unable to open selected score file."))
                        }.getOrElse { Result.failure(it) }
                    }
                    outcome.fold(
                        onSuccess = { bytes ->
                            val analysis = withContext(Dispatchers.Default) {
                                ScoreStructuralAnalyzer.analyzeBytes(bytes)
                            }
                            when (analysis) {
                                is ScoreAnalysisResult.Success -> {
                                    activeReport = analysis.report
                                    statusMessage = "Analyzed ${analysis.report.title} (${analysis.report.formatLabel})."
                                    isErrorStatus = false
                                }
                                is ScoreAnalysisResult.Failure -> {
                                    statusMessage = analysis.reason
                                    isErrorStatus = true
                                }
                            }
                        },
                        onFailure = { err ->
                            statusMessage = err.message ?: "Score import failed safety checks."
                            isErrorStatus = true
                        },
                    )
                }
            }
        }
    } else {
        null
    }

    CadenceCard(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                Icon(
                    imageVector = Icons.Default.Analytics,
                    contentDescription = null,
                    tint = CadenceSecondary,
                    modifier = Modifier.size(20.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Score Key & Structure Analyzer",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = CadenceOnSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            CadenceTagChip(text = "OFFLINE · KS KEY", accent = CadenceSecondary)
        }

        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "Run offline Krumhansl-Schmuckler key-profile correlation, Roman-numeral extraction, and cadence detection on MIDI or MusicXML scores (64 KB / XXE guarded).",
            style = MaterialTheme.typography.bodySmall,
            color = CadenceOnSurfaceVariant,
        )

        Spacer(modifier = Modifier.height(10.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            ScoreAnalyzerPreset.entries.forEach { preset ->
                val isSelected = selectedPreset == preset && !isErrorStatus
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (isSelected) CadenceSelectedTint else CadenceSurfaceFloating)
                        .border(
                            1.dp,
                            if (isSelected) CadencePrimary else CadenceCardBorder,
                            RoundedCornerShape(10.dp),
                        )
                        .clickable {
                            haptics.keyTap()
                            selectedPreset = preset
                            when (val res = ScoreStructuralAnalyzer.analyzePreset(preset)) {
                                is ScoreAnalysisResult.Success -> {
                                    activeReport = res.report
                                    statusMessage = "${res.report.formatLabel} preset analyzed offline."
                                    isErrorStatus = false
                                }
                                is ScoreAnalysisResult.Failure -> {
                                    statusMessage = res.reason
                                    isErrorStatus = true
                                }
                            }
                        }
                        .padding(horizontal = 10.dp, vertical = 7.dp),
                ) {
                    Text(
                        text = preset.chipLabel,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        color = if (isSelected) CadencePrimary else CadenceOnSurface,
                        maxLines = 1,
                    )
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
                    importLauncher?.launch(arrayOf("*/*"))
                },
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
            ) {
                Icon(Icons.Default.UploadFile, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Import Score",
                    style = MaterialTheme.typography.labelMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Button(
                onClick = {
                    haptics.keyTap()
                    activeReport?.let { onPlayProgression(it.chordsMidi) }
                },
                enabled = activeReport != null,
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(
                    containerColor = CadencePrimary,
                    contentColor = CadenceOnPrimary,
                ),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
            ) {
                Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Audition Score",
                    style = MaterialTheme.typography.labelMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }

        if (statusMessage != null) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = statusMessage!!,
                style = MaterialTheme.typography.bodySmall,
                color = if (isErrorStatus) CadenceErrorVivid else CadenceEmerald,
            )
        }

        val report = activeReport
        if (report != null) {
            Spacer(modifier = Modifier.height(10.dp))
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(CadenceSurfaceRecessed)
                    .border(1.dp, CadenceCardBorder, RoundedCornerShape(12.dp))
                    .padding(12.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = report.title,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = CadenceOnSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = "${report.formatLabel} · ${report.bpm} BPM · ${report.measures.size} bars · Range ${report.lowestNoteName}–${report.highestNoteName}",
                            style = MaterialTheme.typography.labelSmall,
                            color = CadenceOnSurfaceVariant,
                        )
                    }
                    val primaryKey = report.topKeys.firstOrNull()
                    if (primaryKey != null) {
                        CadenceTagChip(
                            text = "${primaryKey.keyLabel} (r=${ScoreStructuralAnalyzer.formatCorr(primaryKey.correlation)})",
                            accent = CadenceEmerald,
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "Top Krumhansl-Schmuckler Key Candidates",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = CadenceOnSurface,
                )
                Spacer(modifier = Modifier.height(4.dp))
                report.topKeys.forEachIndexed { idx, candidate ->
                    val barColor = if (idx == 0) CadenceEmerald else CadenceSecondary
                    val fraction = ((candidate.correlation + 1.0) / 2.0).toFloat().coerceIn(0.05f, 1f)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = candidate.keyLabel,
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = if (idx == 0) FontWeight.Bold else FontWeight.Normal,
                            color = CadenceOnSurface,
                            modifier = Modifier.width(88.dp),
                            maxLines = 1,
                        )
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(8.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(CadenceSurfaceFloating),
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(fraction)
                                    .height(8.dp)
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(barColor),
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "r=${ScoreStructuralAnalyzer.formatCorr(candidate.correlation)}",
                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace),
                            color = CadenceOnSurfaceVariant,
                            modifier = Modifier.width(52.dp),
                            textAlign = TextAlign.End,
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "Pitch-Class Distribution (${report.uniquePitchClasses}/12 active · avg ${report.avgPolyphony} notes/bar)",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = CadenceOnSurface,
                )
                Spacer(modifier = Modifier.height(6.dp))
                val maxPcCount = (report.pitchClassCounts.maxOrNull() ?: 1).coerceAtLeast(1)
                val barTint = CadencePrimary
                val trackTint = CadenceSurfaceFloating
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp),
                ) {
                    val gap = 4.dp.toPx()
                    val barW = ((size.width - gap * 11f) / 12f).coerceAtLeast(2f)
                    for (pc in 0 until 12) {
                        val x = pc * (barW + gap)
                        drawRoundRect(
                            color = trackTint,
                            topLeft = Offset(x, 0f),
                            size = Size(barW, size.height),
                            cornerRadius = CornerRadius(4f, 4f),
                        )
                        val count = report.pitchClassCounts.getOrElse(pc) { 0 }
                        if (count > 0) {
                            val h = (count.toFloat() / maxPcCount.toFloat()) * size.height
                            drawRoundRect(
                                color = barTint,
                                topLeft = Offset(x, size.height - h),
                                size = Size(barW, h),
                                cornerRadius = CornerRadius(4f, 4f),
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(2.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    ScoreStructuralAnalyzer.PITCH_CLASS_LABELS.forEach { label ->
                        Text(
                            text = label,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Medium,
                            color = CadenceOnSurfaceVariant,
                            modifier = Modifier.weight(1f),
                            textAlign = TextAlign.Center,
                            maxLines = 1,
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "Roman Sequence: ${report.measures.joinToString(" → ") { it.romanNumeral }}",
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.SemiBold,
                    color = CadenceOnSurface,
                )

                if (report.detectedCadences.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        report.detectedCadences.forEach { cad ->
                            CadenceTagChip(text = cad, accent = CadenceAmberGold)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
                val previewMeasures = report.measures.take(6)
                previewMeasures.forEach { bar ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 2.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "Bar ${bar.measureNumber}",
                            style = MaterialTheme.typography.labelSmall,
                            color = CadenceOnSurfaceVariant,
                            modifier = Modifier.width(44.dp),
                        )
                        Text(
                            text = "${bar.romanNumeral} (${bar.chordSymbol})",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Medium,
                            color = CadenceOnSurface,
                            modifier = Modifier.weight(1f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = bar.noteNames.joinToString(" "),
                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace),
                            color = CadenceOnSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = report.integritySummary,
                    style = MaterialTheme.typography.labelSmall,
                    color = CadenceEmerald,
                )
            }
        }
    }
}
