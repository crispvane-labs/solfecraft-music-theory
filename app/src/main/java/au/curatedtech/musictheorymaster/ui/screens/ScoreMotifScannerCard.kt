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
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import au.curatedtech.musictheorymaster.midi.MotifDemoPreset
import au.curatedtech.musictheorymaster.midi.SafeScoreImporter
import au.curatedtech.musictheorymaster.midi.ScoreMotifResult
import au.curatedtech.musictheorymaster.midi.ScoreMotifScanner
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
fun ScoreMotifScannerCard(
    onPlayProgression: (List<List<Int>>) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val haptics = rememberCadenceHaptics()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val isInspection = LocalInspectionMode.current
    val hasRegistryOwner = LocalActivityResultRegistryOwner.current != null

    var selectedPreset by remember { mutableStateOf(MotifDemoPreset.InventionSequencePreset) }
    var externalBytes by remember { mutableStateOf<ByteArray?>(null) }
    var statusText by remember { mutableStateOf<String?>(null) }
    var isErrorStatus by remember { mutableStateOf(false) }

    val result = remember(selectedPreset, externalBytes) {
        val raw = externalBytes
        if (raw != null) {
            ScoreMotifScanner.scanBytes(raw)
        } else {
            ScoreMotifScanner.scanPreset(selectedPreset)
        }
    }
    val report = (result as? ScoreMotifResult.Success)?.report

    val scanLauncher = if (!isInspection && hasRegistryOwner) {
        rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
            if (uri != null) {
                scope.launch {
                    val outcome = withContext(Dispatchers.IO) {
                        runCatching {
                            context.contentResolver.openInputStream(uri)?.use { stream ->
                                SafeScoreImporter.readBoundedBytes(stream)
                            } ?: Result.failure(IllegalArgumentException("Unable to read selected score file."))
                        }.getOrElse { Result.failure(it) }
                    }
                    outcome.fold(
                        onSuccess = { bytes ->
                            val scan = withContext(Dispatchers.Default) { ScoreMotifScanner.scanBytes(bytes) }
                            when (scan) {
                                is ScoreMotifResult.Success -> {
                                    externalBytes = bytes
                                    isErrorStatus = false
                                    statusText = "Scanned ${scan.report.sourceTitle}: ${scan.report.findings.size} finding(s)."
                                }
                                is ScoreMotifResult.Failure -> {
                                    isErrorStatus = true
                                    statusText = scan.reason
                                }
                            }
                        },
                        onFailure = { err ->
                            isErrorStatus = true
                            statusText = err.message ?: "Score load failed."
                        },
                    )
                }
            }
        }
    } else {
        null
    }

    val exportReportLauncher = if (!isInspection && hasRegistryOwner) {
        rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("text/plain")) { uri ->
            val snap = report
            if (uri != null && snap != null) {
                scope.launch {
                    val outcome = withContext(Dispatchers.IO) {
                        runCatching {
                            val txt = ScoreMotifScanner.exportSummaryText(snap)
                            context.contentResolver.openOutputStream(uri)?.use { out ->
                                out.write(txt.toByteArray(Charsets.UTF_8))
                            } ?: error("Unable to open text report destination.")
                        }
                    }
                    isErrorStatus = outcome.isFailure
                    statusText = if (outcome.isSuccess) {
                        "Exported motif & Parsons contour report (.txt, zero PII)."
                    } else {
                        outcome.exceptionOrNull()?.message ?: "Export failed."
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
                    text = "OFFLINE SCORE MOTIF SCANNER",
                    style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.7.sp, fontWeight = FontWeight.Bold),
                    color = CadenceSecondary,
                )
                Text(
                    text = "Parsons Contour & Imitation Finder",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = CadenceOnSurface,
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            CadenceTagChip(
                text = if (report != null) "${report.findings.size} Match" else "XXE-Safe",
                accent = CadenceEmerald,
            )
        }

        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "Computes Parsons melodic contour (*U/D/R) and scans local <= 64 KB scores for transposed sequences and pitch-inversion echoes.",
            style = MaterialTheme.typography.bodySmall,
            color = CadenceOnSurfaceVariant,
        )

        Spacer(modifier = Modifier.height(10.dp))
        OutlinedButton(
            onClick = {
                haptics.keyTap()
                scanLauncher?.launch(arrayOf("*/*"))
            },
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 9.dp),
        ) {
            Icon(Icons.Default.UploadFile, contentDescription = null, modifier = Modifier.size(15.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("Scan Local Score", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = CadenceAmberGold, maxLines = 1)
        }

        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            MotifDemoPreset.entries.forEach { preset ->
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
                            statusText = null
                        }
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                ) {
                    Text(
                        text = preset.shortLabel,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = if (sel) CadencePrimary else CadenceOnSurfaceVariant,
                        maxLines = 1,
                    )
                }
            }
        }

        if (report != null) {
            Spacer(modifier = Modifier.height(8.dp))
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(CadenceSurfaceRecessed)
                    .border(1.dp, CadenceCardBorder, RoundedCornerShape(8.dp))
                    .padding(horizontal = 10.dp, vertical = 7.dp),
            ) {
                Text(
                    text = "Parsons: ${report.parsonsCode}",
                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold),
                    color = CadenceSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = report.contourSummary,
                    style = MaterialTheme.typography.labelSmall,
                    color = CadenceOnSurfaceVariant,
                )
            }

            Spacer(modifier = Modifier.height(8.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf(
                    "Notes" to "${report.noteCount}",
                    "Variety" to "${report.melodicVarietyPct}%",
                    "Matches" to "${report.findings.size}",
                ).forEach { (k, v) ->
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .background(CadenceSurfaceRecessed)
                            .border(1.dp, CadenceCardBorder, RoundedCornerShape(8.dp))
                            .padding(horizontal = 8.dp, vertical = 6.dp),
                    ) {
                        Text(text = k, style = MaterialTheme.typography.labelSmall, color = CadenceOnSurfaceVariant, maxLines = 1)
                        Text(text = v, style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = CadenceOnSurface, maxLines = 1)
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            report.findings.take(2).forEach { f ->
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 2.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(CadenceSurfaceFloating)
                        .border(1.dp, CadenceCardBorder, RoundedCornerShape(8.dp))
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                ) {
                    Text(
                        text = "${f.kind} · ${f.patternLabel}",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = CadenceEmerald,
                    )
                    Text(text = f.detail, style = MaterialTheme.typography.bodySmall, color = CadenceOnSurfaceVariant)
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = {
                        haptics.keyTap()
                        onPlayProgression(report.auditionSequence)
                    },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(containerColor = CadencePrimary, contentColor = CadenceOnPrimary),
                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 9.dp),
                ) {
                    Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(15.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Audition Top Motif", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                OutlinedButton(
                    onClick = {
                        haptics.keyTap()
                        exportReportLauncher?.launch("score_motif_parsons_report.txt")
                    },
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 9.dp),
                ) {
                    Icon(Icons.Default.Description, contentDescription = null, modifier = Modifier.size(15.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Motif Report .txt", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = CadenceSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
        }

        if (statusText != null) {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = statusText.orEmpty(),
                style = MaterialTheme.typography.labelSmall,
                color = if (isErrorStatus) CadenceErrorVivid else CadenceEmerald,
            )
        }
    }
}
