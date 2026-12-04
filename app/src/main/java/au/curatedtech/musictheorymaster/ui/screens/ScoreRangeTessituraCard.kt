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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import au.curatedtech.musictheorymaster.midi.RangeDemoPreset
import au.curatedtech.musictheorymaster.midi.SafeScoreImporter
import au.curatedtech.musictheorymaster.midi.ScoreRangeAuditResult
import au.curatedtech.musictheorymaster.midi.ScoreRangeTessituraAuditor
import au.curatedtech.musictheorymaster.midi.VoiceRangeTarget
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
fun ScoreRangeTessituraCard(
    onPlayProgression: (List<List<Int>>) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val haptics = rememberCadenceHaptics()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val isInspection = LocalInspectionMode.current
    val hasRegistryOwner = LocalActivityResultRegistryOwner.current != null

    var target by remember { mutableStateOf(VoiceRangeTarget.SopranoVoice) }
    var selectedPreset by remember { mutableStateOf(RangeDemoPreset.ChoralSopranoClean) }
    var externalBytes by remember { mutableStateOf<ByteArray?>(null) }
    var statusText by remember { mutableStateOf<String?>(null) }
    var isErrorStatus by remember { mutableStateOf(false) }

    val analysis = remember(target, selectedPreset, externalBytes) {
        val ext = externalBytes
        if (ext != null) ScoreRangeTessituraAuditor.auditBytes(ext, target) else ScoreRangeTessituraAuditor.auditPreset(selectedPreset, target)
    }

    val openLauncher = if (!isInspection && hasRegistryOwner) {
        rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
            if (uri != null) {
                scope.launch {
                    val outcome = withContext(Dispatchers.IO) {
                        runCatching {
                            context.contentResolver.openInputStream(uri)?.use { stream ->
                                SafeScoreImporter.readBoundedBytes(stream).getOrThrow()
                            } ?: error("Unable to read selected score file.")
                        }
                    }
                    if (outcome.isSuccess) {
                        externalBytes = outcome.getOrThrow()
                        isErrorStatus = false
                        statusText = "Imported local score (${externalBytes?.size ?: 0} B) into Range Auditor."
                    } else {
                        isErrorStatus = true
                        statusText = outcome.exceptionOrNull()?.message ?: "Score import refused."
                    }
                }
            }
        }
    } else {
        null
    }

    val saveReportLauncher = if (!isInspection && hasRegistryOwner) {
        rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("text/plain")) { uri ->
            val currentReport = (analysis as? ScoreRangeAuditResult.Success)?.report ?: return@rememberLauncherForActivityResult
            if (uri != null) {
                scope.launch {
                    val outcome = withContext(Dispatchers.IO) {
                        runCatching {
                            context.contentResolver.openOutputStream(uri)?.use {
                                it.write(currentReport.textReport.toByteArray(Charsets.UTF_8))
                            } ?: error("Unable to save tessitura report.")
                        }
                    }
                    isErrorStatus = outcome.isFailure
                    statusText = if (outcome.isSuccess) {
                        "Exported zero-PII tessitura report (.txt)."
                    } else {
                        outcome.exceptionOrNull()?.message ?: "Report export failed."
                    }
                }
            }
        }
    } else {
        null
    }

    val report = (analysis as? ScoreRangeAuditResult.Success)?.report

    CadenceCard(
        modifier = modifier,
        borderColor = CadenceEmerald.copy(alpha = 0.35f),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "SCORE RANGE, TESSITURA & SINGABILITY",
                    style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.7.sp, fontWeight = FontWeight.Bold),
                    color = CadenceSecondary,
                )
                Text(
                    text = "Offline Score Range & Tessitura Auditor",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = CadenceOnSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            CadenceTagChip(
                text = report?.singabilityBadge ?: "Blocked",
                accent = if (report?.outOfOuterCount == 0 && report.leapAlerts.isEmpty()) CadenceEmerald else CadenceAmberGold,
            )
        }

        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = if (externalBytes != null) {
                "Auditing bounded local score (<=64 KB, XXE protection active)."
            } else {
                selectedPreset.summary
            },
            style = MaterialTheme.typography.bodySmall,
            color = CadenceOnSurfaceVariant,
        )

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedButton(
            onClick = {
                haptics.keyTap()
                if (openLauncher != null) {
                    openLauncher.launch(arrayOf("*/*"))
                } else {
                    isErrorStatus = false
                    statusText = "File picker unavailable in test preview."
                }
            },
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 9.dp),
        ) {
            Icon(Icons.Filled.UploadFile, contentDescription = null, modifier = Modifier.size(15.dp), tint = CadenceAmberGold)
            Spacer(modifier = Modifier.width(6.dp))
            Text("Load Range Score", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = CadenceAmberGold, maxLines = 1)
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Target voice/instrument row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            VoiceRangeTarget.entries.forEach { t ->
                val sel = t == target
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (sel) CadenceSelectedTint else CadenceSurfaceRecessed)
                        .border(1.dp, if (sel) CadencePrimary else CadenceCardBorder, RoundedCornerShape(8.dp))
                        .clickable {
                            haptics.keyTap()
                            target = t
                        }
                        .padding(vertical = 6.dp, horizontal = 2.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(t.shortLabel, style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp, fontWeight = FontWeight.Bold), color = if (sel) CadencePrimary else CadenceOnSurfaceVariant, maxLines = 1)
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Demo preset selector
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            RangeDemoPreset.entries.forEach { preset ->
                val sel = externalBytes == null && selectedPreset == preset
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (sel) CadenceSelectedTint else CadenceSurfaceFloating)
                        .border(1.dp, if (sel) CadenceSecondary else CadenceCardBorder, RoundedCornerShape(8.dp))
                        .clickable {
                            haptics.keyTap()
                            externalBytes = null
                            selectedPreset = preset
                            statusText = null
                        }
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                ) {
                    Text(preset.shortLabel, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = if (sel) CadenceSecondary else CadenceOnSurfaceVariant, maxLines = 1)
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        if (report != null) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(9.dp))
                    .background(CadenceSurfaceRecessed)
                    .border(1.dp, CadenceCardBorder, RoundedCornerShape(9.dp))
                    .padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = "Range: ${report.lowestLabel}–${report.highestLabel} (${report.semitoneSpan}st) • Comfort: ${report.comfortTessituraPct}%",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = CadenceEmerald,
                )
                Text(
                    text = "Out of Outer Limits: ${report.outOfOuterCount} notes • Leap Warnings: ${report.leapAlerts.size}",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (report.outOfOuterCount > 0 || report.leapAlerts.isNotEmpty()) CadenceAmberGold else CadenceSecondary,
                )
                report.leapAlerts.take(3).forEach { alert ->
                    Text(
                        text = "• Note #${alert.stepIndex}: ${alert.fromLabel}→${alert.toLabel} (${alert.semitones}st) — ${alert.kindLabel}",
                        style = MaterialTheme.typography.labelSmall,
                        color = CadenceErrorVivid,
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Button(
                    onClick = {
                        haptics.confirm()
                        onPlayProgression(report.auditionExtremesChords)
                    },
                    modifier = Modifier.weight(1.05f),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 5.dp, vertical = 9.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = CadencePrimary, contentColor = CadenceOnPrimary),
                ) {
                    Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(15.dp))
                    Spacer(modifier = Modifier.width(3.dp))
                    Text("Audition Range Extremes", style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp, fontWeight = FontWeight.Bold), maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis)
                }
                OutlinedButton(
                    onClick = {
                        haptics.keyTap()
                        if (saveReportLauncher != null) {
                            saveReportLauncher.launch("tessitura_report.txt")
                        } else {
                            isErrorStatus = false
                            statusText = "Export unavailable in test preview."
                        }
                    },
                    modifier = Modifier.weight(0.95f),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 5.dp, vertical = 9.dp),
                ) {
                    Icon(Icons.Filled.Description, contentDescription = null, modifier = Modifier.size(14.dp), tint = CadenceSecondary)
                    Spacer(modifier = Modifier.width(3.dp))
                    Text("Tessitura Report .txt", style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp, fontWeight = FontWeight.Bold), color = CadenceSecondary, maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis)
                }
            }
        } else if (analysis is ScoreRangeAuditResult.Failure) {
            Text(text = analysis.reason, style = MaterialTheme.typography.bodySmall, color = CadenceErrorVivid)
        }

        statusText?.let { msg ->
            Spacer(modifier = Modifier.height(6.dp))
            Text(text = msg, style = MaterialTheme.typography.bodySmall, color = if (isErrorStatus) CadenceErrorVivid else CadenceEmerald)
        }
    }
}
