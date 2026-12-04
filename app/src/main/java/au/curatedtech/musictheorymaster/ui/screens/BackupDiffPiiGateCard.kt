package au.curatedtech.musictheorymaster.ui.screens

import androidx.activity.compose.LocalActivityResultRegistryOwner
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.CompareArrows
import androidx.compose.material.icons.filled.CleaningServices
import androidx.compose.material.icons.filled.EnhancedEncryption
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import au.curatedtech.musictheorymaster.data.BackupDiffPiiGateEngine
import au.curatedtech.musictheorymaster.data.BackupDiffReport
import au.curatedtech.musictheorymaster.data.BackupDiffResult
import au.curatedtech.musictheorymaster.data.EncryptedBackupCodec
import au.curatedtech.musictheorymaster.data.ProgressBackupCodec
import au.curatedtech.musictheorymaster.data.ResealResult
import au.curatedtech.musictheorymaster.data.UserProgress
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
import au.curatedtech.musictheorymaster.ui.theme.CadenceSurfaceRecessed
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun BackupDiffPiiGateCard(
    progress: UserProgress,
    onRecordAuditEvent: suspend (String, String) -> Unit = { _, _ -> },
    modifier: Modifier = Modifier,
) {
    val haptics = rememberCadenceHaptics()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val isInspection = LocalInspectionMode.current
    val hasRegistryOwner = LocalActivityResultRegistryOwner.current != null

    var passphrase by remember { mutableStateOf("") }
    var showSecret by remember { mutableStateOf(false) }
    var diffReport by remember { mutableStateOf<BackupDiffReport?>(null) }
    var statusText by remember { mutableStateOf<String?>(null) }
    var isErrorStatus by remember { mutableStateOf(false) }

    val livePiiFindings = remember(progress) {
        BackupDiffPiiGateEngine.scanForPii(progress)
    }

    val compareFileLauncher = if (!isInspection && hasRegistryOwner) {
        rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
            if (uri != null) {
                val passSnap = passphrase
                scope.launch {
                    val outcome = withContext(Dispatchers.IO) {
                        runCatching {
                            context.contentResolver.openInputStream(uri)?.use { stream ->
                                ProgressBackupCodec.readBoundedUtf8(stream, EncryptedBackupCodec.MAX_ENCRYPTED_BYTES)
                            } ?: Result.failure(IllegalArgumentException("Unable to read selected .mtmenc archive."))
                        }.getOrElse { Result.failure(it) }
                    }
                    outcome.fold(
                        onSuccess = { envelope ->
                            val diff = withContext(Dispatchers.Default) {
                                BackupDiffPiiGateEngine.diffArchiveAgainstLive(envelope, passSnap, progress)
                            }
                            when (diff) {
                                is BackupDiffResult.Success -> {
                                    diffReport = diff.report
                                    isErrorStatus = false
                                    statusText = diff.report.summaryLine
                                    onRecordAuditEvent("BACKUP_DIFF", "Offline .mtmenc diff completed (parity=${diff.report.parityMatch}).")
                                }
                                is BackupDiffResult.Failure -> {
                                    diffReport = null
                                    isErrorStatus = true
                                    statusText = diff.reason
                                }
                            }
                        },
                        onFailure = { err ->
                            isErrorStatus = true
                            statusText = err.message ?: "Unable to read encrypted backup."
                        },
                    )
                }
            }
        }
    } else {
        null
    }

    val resealExportLauncher = if (!isInspection && hasRegistryOwner) {
        rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
            if (uri != null) {
                val passSnap = passphrase
                scope.launch {
                    val reseal = withContext(Dispatchers.Default) {
                        BackupDiffPiiGateEngine.resealSanitizedArchive(progress, passSnap)
                    }
                    when (reseal) {
                        is ResealResult.Success -> {
                            val writeRes = withContext(Dispatchers.IO) {
                                runCatching {
                                    context.contentResolver.openOutputStream(uri)?.use { out ->
                                        out.write(reseal.envelopeJson.toByteArray(Charsets.UTF_8))
                                    } ?: error("Unable to open output stream.")
                                }
                            }
                            isErrorStatus = writeRes.isFailure
                            if (writeRes.isSuccess) {
                                statusText = "Exported PII-clean .mtmenc archive (stripped ${reseal.removedFindingCount} flag(s), digest ${reseal.digestHex.take(12)})."
                                onRecordAuditEvent("BACKUP_RESEAL", "Clean PII-gated .mtmenc archive exported.")
                            } else {
                                statusText = writeRes.exceptionOrNull()?.message ?: "Export write failed."
                            }
                        }
                        is ResealResult.Failure -> {
                            isErrorStatus = true
                            statusText = reseal.reason
                        }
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
                    text = "ZERO-KNOWLEDGE BACKUP DIFF & PII GATE",
                    style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.7.sp, fontWeight = FontWeight.Bold),
                    color = CadenceSecondary,
                )
                Text(
                    text = "Encrypted Backup Diff & PII Gate",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = CadenceOnSurface,
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            CadenceTagChip(
                text = if (livePiiFindings.isEmpty()) "PII Clean" else "${livePiiFindings.size} PII Flag(s)",
                accent = if (livePiiFindings.isEmpty()) CadenceEmerald else CadenceAmberGold,
            )
        }

        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "Compares a local .mtmenc archive against live state in volatile memory without storing passphrases, verifies SHA-256 parity, and strips stray PII before export.",
            style = MaterialTheme.typography.bodySmall,
            color = CadenceOnSurfaceVariant,
        )

        Spacer(modifier = Modifier.height(10.dp))

        OutlinedTextField(
            value = passphrase,
            onValueChange = { raw ->
                passphrase = raw.take(BackupDiffPiiGateEngine.MAX_PASSPHRASE_CHARS)
            },
            label = { Text("Archive Passphrase / Recovery Phrase") },
            singleLine = true,
            visualTransformation = if (showSecret) VisualTransformation.None else PasswordVisualTransformation(),
            trailingIcon = {
                IconButton(onClick = { showSecret = !showSecret }) {
                    Icon(
                        imageVector = if (showSecret) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                        contentDescription = "Toggle passphrase visibility",
                    )
                }
            },
            modifier = Modifier.fillMaxWidth(),
        )

        Spacer(modifier = Modifier.height(8.dp))

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                onClick = {
                    haptics.keyTap()
                    when (val selfRes = BackupDiffPiiGateEngine.runInMemoryDiffSelfTest(progress)) {
                        is BackupDiffResult.Success -> {
                            diffReport = selfRes.report
                            isErrorStatus = false
                            statusText = "Self-Test: ${selfRes.report.summaryLine}"
                        }
                        is BackupDiffResult.Failure -> {
                            diffReport = null
                            isErrorStatus = true
                            statusText = selfRes.reason
                        }
                    }
                },
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(containerColor = CadencePrimary, contentColor = CadenceOnPrimary),
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp),
            ) {
                Icon(Icons.AutoMirrored.Filled.CompareArrows, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Run Diff Self-Test", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), maxLines = 1)
            }
            OutlinedButton(
                onClick = {
                    haptics.keyTap()
                    passphrase = ""
                    diffReport = null
                    isErrorStatus = false
                    statusText = "Cleared ephemeral diff buffers."
                },
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
            ) {
                Icon(Icons.Default.CleaningServices, contentDescription = null, modifier = Modifier.size(15.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Clear Buffers", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), maxLines = 1)
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(
                onClick = {
                    haptics.keyTap()
                    compareFileLauncher?.launch(arrayOf("*/*"))
                },
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
            ) {
                Icon(Icons.Default.UploadFile, contentDescription = null, modifier = Modifier.size(15.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Compare .mtmenc", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = CadenceSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            OutlinedButton(
                onClick = {
                    haptics.keyTap()
                    resealExportLauncher?.launch("music_theory_master_clean.mtmenc")
                },
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
            ) {
                Icon(Icons.Default.EnhancedEncryption, contentDescription = null, modifier = Modifier.size(15.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Export Clean Re-Seal", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = CadenceAmberGold, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }

        val activeReport = diffReport
        if (activeReport != null) {
            Spacer(modifier = Modifier.height(10.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf(
                    "XP Delta" to if (activeReport.xpDelta >= 0) "+${activeReport.xpDelta}" else "${activeReport.xpDelta}",
                    "Lessons" to "+${activeReport.addedLessons.size}/-${activeReport.removedLessons.size}",
                    "PII Flags" to "${activeReport.piiFindings.size}",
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
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "SHA-256 Parity: ${activeReport.archiveFingerprintHex.take(10)} vs ${activeReport.targetFingerprintHex.take(10)} (KDF ${activeReport.kdfIterations} iters)",
                style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace),
                color = if (activeReport.parityMatch) CadenceEmerald else CadenceSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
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
