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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import au.curatedtech.musictheorymaster.midi.SafeScoreImporter
import au.curatedtech.musictheorymaster.midi.ScoreTextureAuditResult
import au.curatedtech.musictheorymaster.midi.ScoreTexturePolyphonyAuditor
import au.curatedtech.musictheorymaster.midi.TextureAuditPreset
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
fun ScoreTexturePolyphonyCard(
    onPlayProgression: (List<List<Int>>) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val haptics = rememberCadenceHaptics()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val isInspection = LocalInspectionMode.current
    val hasRegistryOwner = LocalActivityResultRegistryOwner.current != null

    var selectedPreset by remember { mutableStateOf(TextureAuditPreset.PolyphonicFugue) }
    var externalBytes by remember { mutableStateOf<ByteArray?>(null) }
    var externalTitle by remember { mutableStateOf<String?>(null) }
    var statusText by remember { mutableStateOf<String?>(null) }
    var isErrorStatus by remember { mutableStateOf(false) }

    val analysis = remember(selectedPreset, externalBytes, externalTitle) {
        val ext = externalBytes
        if (ext != null) {
            ScoreTexturePolyphonyAuditor.auditBytes(ext, externalTitle)
        } else {
            ScoreTexturePolyphonyAuditor.auditPreset(selectedPreset)
        }
    }

    val openLauncher = if (!isInspection && hasRegistryOwner) {
        rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
            if (uri != null) {
                scope.launch {
                    val outcome = withContext(Dispatchers.IO) {
                        runCatching {
                            context.contentResolver.openInputStream(uri)?.use { stream ->
                                SafeScoreImporter.readBoundedBytes(stream).getOrThrow()
                            } ?: error("Unable to open selected score.")
                        }
                    }
                    if (outcome.isSuccess) {
                        val loaded = outcome.getOrThrow()
                        when (val res = ScoreTexturePolyphonyAuditor.auditBytes(loaded, "Imported Score")) {
                            is ScoreTextureAuditResult.Success -> {
                                externalBytes = loaded
                                externalTitle = res.report.sourceTitle
                                isErrorStatus = false
                                statusText = "Audited ${res.report.sourceTitle}: ${res.report.textureBadge}, max ${res.report.maxPolyphony} voices."
                            }
                            is ScoreTextureAuditResult.Failure -> {
                                isErrorStatus = true
                                statusText = res.reason
                            }
                        }
                    } else {
                        isErrorStatus = true
                        statusText = outcome.exceptionOrNull()?.message ?: "Score load failed."
                    }
                }
            }
        }
    } else {
        null
    }

    val exportTxtLauncher = if (!isInspection && hasRegistryOwner) {
        rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("text/plain")) { uri ->
            if (uri != null && analysis is ScoreTextureAuditResult.Success) {
                val snapTxt = analysis.report.textReport
                scope.launch {
                    val outcome = withContext(Dispatchers.IO) {
                        runCatching {
                            context.contentResolver.openOutputStream(uri)?.use { out ->
                                out.write(snapTxt.toByteArray(Charsets.UTF_8))
                            } ?: error("Unable to write texture report.")
                            snapTxt.length
                        }
                    }
                    isErrorStatus = outcome.isFailure
                    statusText = if (outcome.isSuccess) {
                        "Exported texture spacing .txt report (${outcome.getOrThrow()} chars)."
                    } else {
                        outcome.exceptionOrNull()?.message ?: "Texture report export failed."
                    }
                }
            }
        }
    } else {
        null
    }

    val report = (analysis as? ScoreTextureAuditResult.Success)?.report

    CadenceCard(
        modifier = modifier,
        borderColor = CadencePrimary.copy(alpha = 0.28f),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "SCORE TEXTURE, POLYPHONY & LIL SPACING",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = CadencePrimary,
                )
                Text(
                    text = "Offline Score Texture & Spacing Auditor",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = CadenceOnSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            if (report != null) {
                CadenceTagChip(
                    text = if (report.lilViolations.isEmpty()) report.textureBadge else "${report.lilViolations.size} LIL Alert",
                    accent = if (report.lilViolations.isEmpty()) CadenceEmerald else CadenceErrorVivid,
                )
            }
        }

        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = if (externalBytes != null) {
                "Inspecting loaded local score inside 64 KB / 32-bar / XXE-guarded bounds."
            } else {
                selectedPreset.summary
            },
            style = MaterialTheme.typography.bodySmall,
            color = CadenceOnSurfaceVariant,
        )
        Spacer(modifier = Modifier.height(8.dp))

        // Preset selector row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            TextureAuditPreset.entries.forEach { preset ->
                val sel = externalBytes == null && preset == selectedPreset
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (sel) CadenceSelectedTint else CadenceSurfaceRecessed)
                        .border(1.dp, if (sel) CadencePrimary else CadenceCardBorder, RoundedCornerShape(8.dp))
                        .clickable {
                            haptics.keyTap()
                            externalBytes = null
                            externalTitle = null
                            selectedPreset = preset
                            statusText = null
                        }
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                ) {
                    Text(
                        text = preset.shortLabel,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = if (sel) FontWeight.Bold else FontWeight.Medium),
                        color = if (sel) CadencePrimary else CadenceOnSurface,
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        if (report != null) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(CadenceSurfaceFloating)
                    .border(1.dp, CadenceCardBorder, RoundedCornerShape(10.dp))
                    .padding(10.dp),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "${report.sourceTitle} • ${report.barCount} bars",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = CadenceOnSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Peak ${report.maxPolyphony}v",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = CadenceAmberGold,
                        )
                    }

                    // Per-bar polyphony & LIL status bar chart
                    val maxBarPoly = report.maxPolyphony.coerceAtLeast(1)
                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(68.dp),
                    ) {
                        val bars = report.bars
                        if (bars.isNotEmpty()) {
                            val slotW = size.width / bars.size.toFloat()
                            val barW = (slotW * 0.62f).coerceAtLeast(8f)
                            val bottomY = size.height - 6f
                            val topY = 6f
                            val maxH = (bottomY - topY).coerceAtLeast(10f)

                            drawLine(
                                color = CadenceOutline.copy(alpha = 0.25f),
                                start = Offset(0f, bottomY),
                                end = Offset(size.width, bottomY),
                                strokeWidth = 1.5f,
                            )

                            bars.forEachIndexed { idx, b ->
                                val ratio = (b.peakPolyphony.toFloat() / maxBarPoly.toFloat()).coerceIn(0.08f, 1f)
                                val h = ratio * maxH
                                val left = idx * slotW + (slotW - barW) * 0.5f
                                val fill = when {
                                    b.lilViolationsInBar > 0 -> CadenceErrorVivid
                                    b.textureLabel == "Polyphonic" -> CadenceSecondary
                                    b.textureLabel == "Homophonic" -> CadencePrimary
                                    else -> CadenceEmerald
                                }
                                drawRoundRect(
                                    color = fill,
                                    topLeft = Offset(left, bottomY - h),
                                    size = Size(barW, h),
                                    cornerRadius = CornerRadius(4f, 4f),
                                )
                            }
                        }
                    }

                    Text(
                        text = "Mean Polyphony: ${String.format(java.util.Locale.US, "%.1f", report.meanPolyphony)} • Homophonic Sync: ${report.homophonicSyncPct}% • Voice Indep.: ${report.voiceIndependencePct}%",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                        color = CadenceOnSurfaceVariant,
                    )

                    if (report.lilViolations.isNotEmpty()) {
                        Text(
                            text = "LIL Alerts (${report.lilViolations.size}): ${report.lilViolations.take(2).joinToString(" | ") { "B${it.barNumber1Based} ${it.detail}" }}",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = CadenceErrorVivid,
                        )
                    } else {
                        Text(
                            text = "Low-Interval Limit Clean: All simultaneous bass intervals sit above muddy LIL cutoffs (2nds >= E3, 3rds >= C3, 4ths >= Bb2).",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                            color = CadenceEmerald,
                        )
                    }
                }
            }
        } else if (analysis is ScoreTextureAuditResult.Failure) {
            Text(
                text = analysis.reason,
                style = MaterialTheme.typography.bodySmall,
                color = CadenceErrorVivid,
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            OutlinedButton(
                onClick = {
                    haptics.keyTap()
                    openLauncher?.launch(arrayOf("audio/midi", "audio/x-midi", "application/vnd.recordare.musicxml+xml", "text/xml", "application/xml", "*/*"))
                },
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
            ) {
                Icon(Icons.Filled.UploadFile, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Load Texture Score", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), maxLines = 1, overflow = TextOverflow.Ellipsis)
            }

            Button(
                onClick = {
                    haptics.keyTap()
                    report?.let { onPlayProgression(it.keyBarAuditionChords) }
                },
                enabled = report != null,
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(containerColor = CadencePrimary, contentColor = CadenceOnPrimary),
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
            ) {
                Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Audition Key Bar", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        OutlinedButton(
            onClick = {
                haptics.keyTap()
                exportTxtLauncher?.launch("texture_spacing_report.txt")
            },
            enabled = report != null,
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
        ) {
            Icon(Icons.Filled.Description, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("Texture Report .txt", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold))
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
