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
import androidx.compose.material.icons.filled.Description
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import au.curatedtech.musictheorymaster.midi.RhythmAuditPreset
import au.curatedtech.musictheorymaster.midi.SafeScoreImporter
import au.curatedtech.musictheorymaster.midi.ScoreRhythmAuditResult
import au.curatedtech.musictheorymaster.midi.ScoreRhythmSyncopationAuditor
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
fun ScoreRhythmSyncopationCard(
    onPlayProgression: (List<List<Int>>) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val haptics = rememberCadenceHaptics()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val isInspection = LocalInspectionMode.current
    val hasRegistryOwner = LocalActivityResultRegistryOwner.current != null

    var selectedPreset by remember { mutableStateOf(RhythmAuditPreset.RagtimeSyncopation) }
    var externalBytes by remember { mutableStateOf<ByteArray?>(null) }
    var statusText by remember { mutableStateOf<String?>(null) }
    var isErrorStatus by remember { mutableStateOf(false) }

    val analysis = remember(selectedPreset, externalBytes) {
        val ext = externalBytes
        if (ext != null) ScoreRhythmSyncopationAuditor.auditBytes(ext) else ScoreRhythmSyncopationAuditor.auditPreset(selectedPreset)
    }

    val openLauncher = if (!isInspection && hasRegistryOwner) {
        rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
            if (uri != null) {
                scope.launch {
                    val outcome = withContext(Dispatchers.IO) {
                        runCatching {
                            context.contentResolver.openInputStream(uri)?.use { stream ->
                                SafeScoreImporter.readBoundedBytes(stream).getOrThrow()
                            } ?: error("Unable to read score file.")
                        }
                    }
                    if (outcome.isSuccess) {
                        externalBytes = outcome.getOrThrow()
                        isErrorStatus = false
                        statusText = "Loaded local score (${externalBytes?.size ?: 0} B) into Rhythm Auditor."
                    } else {
                        isErrorStatus = true
                        statusText = outcome.exceptionOrNull()?.message ?: "Score import failed."
                    }
                }
            }
        }
    } else {
        null
    }

    val saveReportLauncher = if (!isInspection && hasRegistryOwner) {
        rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("text/plain")) { uri ->
            val okReport = (analysis as? ScoreRhythmAuditResult.Success)?.report ?: return@rememberLauncherForActivityResult
            if (uri != null) {
                scope.launch {
                    val outcome = withContext(Dispatchers.IO) {
                        runCatching {
                            context.contentResolver.openOutputStream(uri)?.use {
                                it.write(okReport.textReport.toByteArray(Charsets.UTF_8))
                            } ?: error("Unable to save rhythm report.")
                            okReport.textReport.length
                        }
                    }
                    isErrorStatus = outcome.isFailure
                    statusText = if (outcome.isSuccess) {
                        "Saved zero-PII rhythm report (${outcome.getOrDefault(0)} chars)."
                    } else {
                        outcome.exceptionOrNull()?.message ?: "Report save failed."
                    }
                }
            }
        }
    } else {
        null
    }

    val badgeText = when (analysis) {
        is ScoreRhythmAuditResult.Success -> analysis.report.grooveBadge
        is ScoreRhythmAuditResult.Failure -> "Refused"
    }
    val badgeAccent = when (analysis) {
        is ScoreRhythmAuditResult.Success -> if (analysis.report.overallSyncopationIndex >= 20) CadenceAmberGold else CadenceEmerald
        is ScoreRhythmAuditResult.Failure -> CadenceErrorVivid
    }

    CadenceCard(
        modifier = modifier,
        borderColor = badgeAccent.copy(alpha = 0.38f),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "SCORE RHYTHM & SYNCOPATION",
                    style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.7.sp, fontWeight = FontWeight.Bold),
                    color = CadenceSecondary,
                )
                Text(
                    text = "Offline Score Rhythm & Syncopation Auditor",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = CadenceOnSurface,
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            CadenceTagChip(text = badgeText, accent = badgeAccent)
        }

        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = selectedPreset.summary,
            style = MaterialTheme.typography.bodySmall,
            color = CadenceOnSurfaceVariant,
        )

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedButton(
            onClick = {
                haptics.keyTap()
                openLauncher?.launch(arrayOf("audio/midi", "application/xml", "text/xml", "*/*"))
            },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(10.dp),
            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 9.dp),
        ) {
            Icon(Icons.Filled.UploadFile, contentDescription = null, modifier = Modifier.size(16.dp), tint = CadenceAmberGold)
            Spacer(modifier = Modifier.width(6.dp))
            Text("Load Rhythm Score", fontSize = 12.sp, color = CadenceAmberGold, fontWeight = FontWeight.Bold)
        }

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            RhythmAuditPreset.entries.forEach { preset ->
                val sel = externalBytes == null && selectedPreset == preset
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (sel) CadenceSelectedTint else CadenceSurfaceFloating)
                        .border(1.dp, if (sel) CadencePrimary else CadenceCardBorder, RoundedCornerShape(8.dp))
                        .clickable {
                            haptics.keyTap()
                            externalBytes = null
                            selectedPreset = preset
                        }
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                ) {
                    Text(
                        text = preset.shortLabel,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = if (sel) CadencePrimary else CadenceOnSurfaceVariant,
                        maxLines = 1,
                        softWrap = false,
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        when (analysis) {
            is ScoreRhythmAuditResult.Success -> {
                val rep = analysis.report
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(CadenceSurfaceRecessed)
                        .border(1.dp, CadenceCardBorder, RoundedCornerShape(10.dp))
                        .padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(
                            text = "Bars: ${rep.barCount} • Onsets: ${rep.totalOnsets}",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = CadenceEmerald,
                        )
                        Text(
                            text = "Peak: Bar #${rep.climaxBarNumber}",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = CadenceAmberGold,
                        )
                    }

                    // Per-Bar Density Histogram Canvas
                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp),
                    ) {
                        val bars = rep.bars.take(16)
                        val count = bars.size.coerceAtLeast(1)
                        val slotW = size.width / count
                        val barW = (slotW * 0.62f).coerceAtLeast(6.dp.toPx())
                        val maxOnset = bars.maxOfOrNull { it.onsetCount }?.coerceAtLeast(1) ?: 1

                        bars.forEachIndexed { idx, b ->
                            val left = idx * slotW + (slotW - barW) * 0.5f
                            val ratio = (b.onsetCount.toFloat() / maxOnset.toFloat()).coerceIn(0.12f, 1.0f)
                            val h = (size.height - 6.dp.toPx()) * ratio
                            val col = when {
                                b.barNumber1Based == rep.climaxBarNumber -> CadenceAmberGold
                                b.syncopationScore >= 15 -> CadenceSecondary
                                else -> CadencePrimary
                            }
                            drawRoundRect(
                                color = col,
                                topLeft = Offset(left, size.height - h - 2.dp.toPx()),
                                size = Size(barW, h),
                                cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx()),
                            )
                        }
                    }

                    val s = rep.subdivisions
                    Text(
                        text = "Subdivisions: 1/2+=${s.wholeOrHalf} • 1/4=${s.quarter} • 1/8=${s.eighth} • 1/16+=${s.sixteenthOrFaster}",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp),
                        color = CadenceOnSurfaceVariant,
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = {
                            haptics.keyTap()
                            onPlayProgression(rep.climaxAuditionChords)
                        },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 6.dp, vertical = 8.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = CadencePrimary, contentColor = CadenceOnPrimary),
                    ) {
                        Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(15.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Audition Climax Bar", fontSize = 11.sp, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
                    }
                    OutlinedButton(
                        onClick = {
                            haptics.keyTap()
                            saveReportLauncher?.launch("rhythm_syncopation_report.txt")
                        },
                        modifier = Modifier.weight(0.9f),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 6.dp, vertical = 8.dp),
                    ) {
                        Icon(Icons.Filled.Description, contentDescription = null, modifier = Modifier.size(15.dp), tint = CadenceSecondary)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Rhythm Report .txt", fontSize = 11.sp, color = CadenceSecondary, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
                    }
                }
            }
            is ScoreRhythmAuditResult.Failure -> {
                Text(
                    text = analysis.reason,
                    style = MaterialTheme.typography.bodySmall,
                    color = CadenceErrorVivid,
                )
            }
        }

        statusText?.let { msg ->
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = msg,
                style = MaterialTheme.typography.labelSmall,
                color = if (isErrorStatus) CadenceErrorVivid else CadenceEmerald,
            )
        }
    }
}
