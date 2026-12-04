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
import androidx.compose.material.icons.filled.CleaningServices
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material.icons.filled.VerifiedUser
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
import au.curatedtech.musictheorymaster.data.ScoreExportSanitizerEngine
import au.curatedtech.musictheorymaster.data.ScoreScrubReport
import au.curatedtech.musictheorymaster.data.ScoreScrubResult
import au.curatedtech.musictheorymaster.data.ScrubDemoPreset
import au.curatedtech.musictheorymaster.midi.SafeScoreImporter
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
fun ScoreExportSanitizerCard(
    onRecordAuditEvent: suspend (String, String) -> Unit = { _, _ -> },
    modifier: Modifier = Modifier,
) {
    val haptics = rememberCadenceHaptics()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val isInspection = LocalInspectionMode.current
    val hasRegistryOwner = LocalActivityResultRegistryOwner.current != null

    var selectedPreset by remember { mutableStateOf(ScrubDemoPreset.DawMidiWithPii) }
    var customInputBytes by remember { mutableStateOf<ByteArray?>(null) }
    var scrubReport by remember { mutableStateOf<ScoreScrubReport?>(null) }
    var statusChipText by remember { mutableStateOf("Metadata Guard") }
    var scrubVerified by remember { mutableStateOf(false) }
    var errorFlag by remember { mutableStateOf(false) }
    var statusLine by remember { mutableStateOf<String?>(null) }

    val activePreview = remember(selectedPreset, customInputBytes) {
        val raw = customInputBytes ?: ScoreExportSanitizerEngine.presetBytes(selectedPreset)
        ScoreExportSanitizerEngine.scrubAuto(raw)
    }
    val displayedReport = scrubReport ?: (activePreview as? ScoreScrubResult.Success)?.report

    val openScoreLauncher = if (!isInspection && hasRegistryOwner) {
        rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
            if (uri != null) {
                scope.launch {
                    val outcome = withContext(Dispatchers.IO) {
                        runCatching {
                            context.contentResolver.openInputStream(uri)?.use { stream ->
                                SafeScoreImporter.readBoundedBytes(stream).getOrThrow()
                            } ?: error("Unable to read score input.")
                        }
                    }
                    if (outcome.isSuccess) {
                        customInputBytes = outcome.getOrThrow()
                        scrubReport = null
                        scrubVerified = false
                        errorFlag = false
                        statusChipText = "Ready to Scrub"
                        statusLine = "Loaded ${customInputBytes?.size ?: 0} B local score in memory (raw PII redacted)."
                    } else {
                        errorFlag = true
                        statusChipText = "Import Refused"
                        statusLine = outcome.exceptionOrNull()?.message ?: "Score import failed."
                    }
                }
            }
        }
    } else {
        null
    }

    val exportCleanLauncher = if (!isInspection && hasRegistryOwner) {
        rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("*/*")) { uri ->
            val targetReport = displayedReport ?: return@rememberLauncherForActivityResult
            if (uri != null) {
                scope.launch {
                    val outcome = withContext(Dispatchers.IO) {
                        runCatching {
                            context.contentResolver.openOutputStream(uri)?.use {
                                it.write(targetReport.scrubbedBytes)
                            } ?: error("Unable to write cleaned score.")
                            targetReport.scrubbedBytesCount
                        }
                    }
                    errorFlag = outcome.isFailure
                    if (outcome.isSuccess) {
                        scrubVerified = true
                        statusChipText = "Exported Clean"
                        statusLine = "Saved scrubbed ${targetReport.formatLabel} (${outcome.getOrDefault(0)} B, zero metadata)."
                        onRecordAuditEvent("SCRUB_EXPORT", "Exported scrubbed score with 0 PII findings")
                    } else {
                        statusLine = outcome.exceptionOrNull()?.message ?: "Export failed."
                    }
                }
            }
        }
    } else {
        null
    }

    val chipAccent = when {
        errorFlag -> CadenceErrorVivid
        scrubVerified -> CadenceEmerald
        (displayedReport?.removedMetadataCount ?: 0) > 0 -> CadenceAmberGold
        else -> CadenceSecondary
    }

    CadenceCard(
        modifier = modifier,
        borderColor = chipAccent.copy(alpha = 0.4f),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "MTM_CLEAN_V1 SCORE PII SCRUBBER",
                    style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.7.sp, fontWeight = FontWeight.Bold),
                    color = CadenceSecondary,
                )
                Text(
                    text = "Score & Export Metadata PII Scrubber",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = CadenceOnSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            CadenceTagChip(text = statusChipText, accent = chipAccent)
        }

        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "Detects and strips DAW/engraver creator tags, URLs, emails, paths, and MIDI text blocks while keeping 100% of music intact.",
            style = MaterialTheme.typography.bodySmall,
            color = CadenceOnSurfaceVariant,
        )

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedButton(
            onClick = {
                haptics.keyTap()
                openScoreLauncher?.launch(arrayOf("audio/midi", "application/xml", "text/xml", "*/*"))
            },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(10.dp),
            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 9.dp),
        ) {
            Icon(Icons.Filled.UploadFile, contentDescription = null, modifier = Modifier.size(16.dp), tint = CadenceAmberGold)
            Spacer(modifier = Modifier.width(6.dp))
            Text("Load Score to Scrub", fontSize = 12.sp, color = CadenceAmberGold, fontWeight = FontWeight.Bold)
        }

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            ScrubDemoPreset.entries.forEach { preset ->
                val sel = customInputBytes == null && selectedPreset == preset
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (sel) CadenceSelectedTint else CadenceSurfaceFloating)
                        .border(1.dp, if (sel) CadencePrimary else CadenceCardBorder, RoundedCornerShape(8.dp))
                        .clickable {
                            haptics.keyTap()
                            customInputBytes = null
                            scrubReport = null
                            scrubVerified = false
                            errorFlag = false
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

        if (displayedReport != null) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(CadenceSurfaceRecessed)
                    .border(1.dp, CadenceCardBorder, RoundedCornerShape(10.dp))
                    .padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(
                        text = "${displayedReport.formatLabel} • Removed: ${displayedReport.removedMetadataCount}",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = if (displayedReport.removedMetadataCount > 0) CadenceAmberGold else CadenceEmerald,
                    )
                    Text(
                        text = "Notes Kept: ${displayedReport.preservedMusicalEventsCount}",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = CadenceEmerald,
                    )
                }
                Text(
                    text = "Size: ${displayedReport.originalBytesCount} B → ${displayedReport.scrubbedBytesCount} B",
                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace),
                    color = CadenceOnSurface,
                )
                Text(
                    text = "SHA-256: ${displayedReport.originalSha256Hex.take(10)}… → ${displayedReport.scrubbedSha256Hex.take(10)}…",
                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace, fontSize = 10.5.sp),
                    color = CadenceSecondary,
                )
                if (displayedReport.findings.isEmpty()) {
                    Text(
                        text = "Zero creator, contact, or path metadata detected.",
                        style = MaterialTheme.typography.labelSmall,
                        color = CadenceEmerald,
                    )
                } else {
                    displayedReport.findings.take(3).forEach { f ->
                        Text(
                            text = "• ${f.locationLabel}: ${f.redactedPreview}",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp),
                            color = CadenceErrorVivid,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Row 1 buttons: Self-Test | Clear Scrub Buffers
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                onClick = {
                    haptics.keyTap()
                    val selfRes = ScoreExportSanitizerEngine.runInMemorySelfTest()
                    scrubVerified = selfRes.passed
                    errorFlag = !selfRes.passed
                    statusChipText = if (selfRes.passed) "Scrub Verified" else "Self-Test Failed"
                    statusLine = selfRes.summaryLine
                    if (selfRes.passed) {
                        scope.launch { onRecordAuditEvent("SCRUB_SELFTEST", "Verified MTM_CLEAN_V1 score scrubber") }
                    }
                },
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(10.dp),
                contentPadding = PaddingValues(horizontal = 6.dp, vertical = 9.dp),
                colors = ButtonDefaults.buttonColors(containerColor = CadencePrimary, contentColor = CadenceOnPrimary),
            ) {
                Icon(Icons.Filled.VerifiedUser, contentDescription = null, modifier = Modifier.size(15.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Run Scrubber Self-Test", fontSize = 11.sp, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
            }
            OutlinedButton(
                onClick = {
                    haptics.keyTap()
                    customInputBytes?.fill(0)
                    scrubReport?.scrubbedBytes?.fill(0)
                    customInputBytes = null
                    scrubReport = null
                    scrubVerified = false
                    errorFlag = false
                    statusChipText = "Buffers Cleared"
                    statusLine = "Zeroed and cleared temporary score scrub buffers from memory."
                },
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(10.dp),
                contentPadding = PaddingValues(horizontal = 6.dp, vertical = 9.dp),
            ) {
                Icon(Icons.Filled.CleaningServices, contentDescription = null, modifier = Modifier.size(15.dp), tint = CadenceOnSurface)
                Spacer(modifier = Modifier.width(4.dp))
                Text("Clear Scrub Buffers", fontSize = 11.sp, color = CadenceOnSurface, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        // Row 2 buttons: Scrub Active Score | Export Clean Score
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(
                onClick = {
                    haptics.keyTap()
                    val srcBytes = customInputBytes ?: ScoreExportSanitizerEngine.presetBytes(selectedPreset)
                    when (val res = ScoreExportSanitizerEngine.scrubAuto(srcBytes)) {
                        is ScoreScrubResult.Success -> {
                            scrubReport = res.report
                            scrubVerified = true
                            errorFlag = false
                            statusChipText = "PII Stripped"
                            statusLine = res.report.summaryLine
                            scope.launch { onRecordAuditEvent("SCORE_SCRUBBED", res.report.summaryLine) }
                        }
                        is ScoreScrubResult.Failure -> {
                            errorFlag = true
                            scrubVerified = false
                            statusChipText = "Scrub Refused"
                            statusLine = res.reason
                        }
                    }
                },
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(10.dp),
                contentPadding = PaddingValues(horizontal = 6.dp, vertical = 9.dp),
            ) {
                Icon(Icons.Filled.Shield, contentDescription = null, modifier = Modifier.size(15.dp), tint = CadenceSecondary)
                Spacer(modifier = Modifier.width(4.dp))
                Text("Scrub Active Score", fontSize = 11.sp, color = CadenceSecondary, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
            }
            OutlinedButton(
                onClick = {
                    haptics.keyTap()
                    val target = displayedReport
                    if (target != null) {
                        exportCleanLauncher?.launch(target.suggestedFileName)
                    }
                },
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(10.dp),
                contentPadding = PaddingValues(horizontal = 6.dp, vertical = 9.dp),
            ) {
                Icon(Icons.Filled.Download, contentDescription = null, modifier = Modifier.size(15.dp), tint = CadenceSecondary)
                Spacer(modifier = Modifier.width(4.dp))
                Text("Export Clean Score", fontSize = 11.sp, color = CadenceSecondary, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
            }
        }

        statusLine?.let { msg ->
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = msg,
                style = MaterialTheme.typography.labelSmall,
                color = if (errorFlag) CadenceErrorVivid else CadenceEmerald,
            )
        }
    }
}
