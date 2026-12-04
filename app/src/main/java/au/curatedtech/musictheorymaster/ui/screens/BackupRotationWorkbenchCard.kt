package au.curatedtech.musictheorymaster.ui.screens

import androidx.activity.compose.LocalActivityResultRegistryOwner
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CleaningServices
import androidx.compose.material.icons.filled.LockReset
import androidx.compose.material.icons.filled.Save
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
import au.curatedtech.musictheorymaster.data.BackupRotationEngine
import au.curatedtech.musictheorymaster.data.BackupRotationResult
import au.curatedtech.musictheorymaster.data.EncryptedBackupCodec
import au.curatedtech.musictheorymaster.data.ProgressBackupCodec
import au.curatedtech.musictheorymaster.data.RotationSummaryReport
import au.curatedtech.musictheorymaster.data.StrengthGrade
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
import au.curatedtech.musictheorymaster.ui.theme.CadenceSurfaceFloating
import au.curatedtech.musictheorymaster.ui.theme.CadenceSurfaceRecessed
import java.util.Locale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun BackupRotationWorkbenchCard(
    progress: UserProgress,
    onRecordAuditEvent: suspend (String, String) -> Unit = { _, _ -> },
    modifier: Modifier = Modifier,
) {
    val haptics = rememberCadenceHaptics()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val isInspection = LocalInspectionMode.current
    val hasRegistryOwner = LocalActivityResultRegistryOwner.current != null

    var oldPassphrase by remember { mutableStateOf("") }
    var newPassphrase by remember { mutableStateOf("") }
    var showSecrets by remember { mutableStateOf(false) }
    var rotationReport by remember { mutableStateOf<RotationSummaryReport?>(null) }
    var statusMessage by remember { mutableStateOf<String?>(null) }
    var isErrorStatus by remember { mutableStateOf(false) }

    val strength = remember(newPassphrase) {
        BackupRotationEngine.estimatePassphraseStrength(newPassphrase)
    }
    val gradeColor = when (strength.grade) {
        StrengthGrade.Vault -> CadenceEmerald
        StrengthGrade.Strong -> CadenceSecondary
        StrengthGrade.Fair -> CadenceAmberGold
        StrengthGrade.Weak -> CadenceErrorVivid
    }

    val rotateFileLauncher = if (!isInspection && hasRegistryOwner) {
        rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
            if (uri != null) {
                val oldSnap = oldPassphrase
                val newSnap = newPassphrase
                scope.launch {
                    val readRes = withContext(Dispatchers.IO) {
                        runCatching {
                            context.contentResolver.openInputStream(uri)?.use { stream ->
                                ProgressBackupCodec.readBoundedUtf8(stream, EncryptedBackupCodec.MAX_ENCRYPTED_BYTES)
                            } ?: Result.failure(IllegalArgumentException("Unable to open selected .mtmenc file."))
                        }.getOrElse { Result.failure(it) }
                    }
                    readRes.fold(
                        onSuccess = { envelope ->
                            val rot = withContext(Dispatchers.Default) {
                                BackupRotationEngine.rotateEncryptedBackup(envelope, oldSnap, newSnap)
                            }
                            when (rot) {
                                is BackupRotationResult.Success -> {
                                    rotationReport = rot.report
                                    statusMessage = "Rotated ${rot.report.oldEnvelopeDigestHex} → ${rot.report.newEnvelopeDigestHex} cleanly."
                                    isErrorStatus = false
                                    onRecordAuditEvent(
                                        "VAULT",
                                        "Rotated external .mtmenc key (${rot.report.kdfIterations} KDF)",
                                    )
                                }
                                is BackupRotationResult.Failure -> {
                                    statusMessage = rot.reason
                                    isErrorStatus = true
                                }
                            }
                        },
                        onFailure = { err ->
                            statusMessage = err.message ?: "Failed to read encrypted backup."
                            isErrorStatus = true
                        },
                    )
                }
            }
        }
    } else {
        null
    }

    val saveRotatedLauncher = if (!isInspection && hasRegistryOwner) {
        rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/octet-stream")) { uri ->
            val snap = rotationReport ?: return@rememberLauncherForActivityResult
            if (uri != null) {
                scope.launch {
                    val saveOutcome = withContext(Dispatchers.IO) {
                        runCatching {
                            context.contentResolver.openOutputStream(uri)?.use {
                                it.write(snap.rotatedEnvelopeJson.toByteArray(Charsets.UTF_8))
                            } ?: error("Unable to open destination rotated backup file.")
                        }
                    }
                    isErrorStatus = saveOutcome.isFailure
                    statusMessage = if (saveOutcome.isSuccess) {
                        "Saved re-encrypted .mtmenc (${snap.newEnvelopeDigestHex})."
                    } else {
                        saveOutcome.exceptionOrNull()?.message ?: "Save rotated backup failed."
                    }
                }
            }
        }
    } else {
        null
    }

    CadenceCard(
        modifier = modifier.fillMaxWidth(),
        borderColor = CadenceSecondary.copy(alpha = 0.28f),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                Icon(Icons.Default.LockReset, contentDescription = null, tint = CadenceSecondary, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Backup Passphrase Rotation & Entropy Lab",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = CadenceOnSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            CadenceTagChip(text = "RE-KEY · PBKDF2", accent = CadenceSecondary)
        }

        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "Measure passphrase entropy and rotate encrypted .mtmenc secrets cleanly in memory using fresh CSPRNG salts/IVs and 120k PBKDF2 rounds.",
            style = MaterialTheme.typography.bodySmall,
            color = CadenceOnSurfaceVariant,
        )

        Spacer(modifier = Modifier.height(10.dp))
        OutlinedTextField(
            value = oldPassphrase,
            onValueChange = { if (it.length <= BackupRotationEngine.MAX_PASSPHRASE_CHARS) oldPassphrase = it },
            label = { Text("Current .mtmenc Passphrase") },
            singleLine = true,
            visualTransformation = if (showSecrets) VisualTransformation.None else PasswordVisualTransformation(),
            trailingIcon = {
                IconButton(onClick = { showSecrets = !showSecrets }) {
                    Icon(
                        imageVector = if (showSecrets) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                        contentDescription = if (showSecrets) "Hide passphrases" else "Show passphrases",
                    )
                }
            },
            modifier = Modifier.fillMaxWidth(),
        )

        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(
            value = newPassphrase,
            onValueChange = { if (it.length <= BackupRotationEngine.MAX_PASSPHRASE_CHARS) newPassphrase = it },
            label = { Text("New Vault Passphrase (or 12-Word Phrase)") },
            singleLine = true,
            visualTransformation = if (showSecrets) VisualTransformation.None else PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth(),
        )

        Spacer(modifier = Modifier.height(8.dp))
        // Entropy meter bar
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(CadenceSurfaceRecessed)
                .border(1.dp, CadenceCardBorder, RoundedCornerShape(10.dp))
                .padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Entropy: ${String.format(Locale.US, "%.0f", strength.estimatedEntropyBits)} bits (${strength.length} chars)",
                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace),
                    color = CadenceOnSurface,
                )
                CadenceTagChip(text = strength.grade.label, accent = gradeColor)
            }
            val fillFrac = (strength.estimatedEntropyBits / 96.0).toFloat().coerceIn(0.04f, 1f)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .background(CadenceSurfaceFloating),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(fillFrac)
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp))
                        .background(gradeColor),
                )
            }
            if (strength.warnings.isNotEmpty()) {
                Text(
                    text = strength.warnings.first(),
                    style = MaterialTheme.typography.labelSmall,
                    color = CadenceAmberGold,
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))
        Button(
            onClick = {
                haptics.keyTap()
                scope.launch {
                    val res = withContext(Dispatchers.Default) {
                        BackupRotationEngine.runInMemoryRotationSelfTest(progress)
                    }
                    when (res) {
                        is BackupRotationResult.Success -> {
                            rotationReport = res.report
                            statusMessage = "Self-test rotation OK (${res.report.oldEnvelopeDigestHex} → ${res.report.newEnvelopeDigestHex})."
                            isErrorStatus = false
                            onRecordAuditEvent(
                                "VAULT",
                                "Verified in-memory .mtmenc key rotation (${res.report.kdfIterations} KDF)",
                            )
                        }
                        is BackupRotationResult.Failure -> {
                            statusMessage = res.reason
                            isErrorStatus = true
                        }
                    }
                }
            },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = CadencePrimary, contentColor = CadenceOnPrimary),
        ) {
            Icon(Icons.Default.LockReset, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("Run Rotation Self-Test", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
        }

        Spacer(modifier = Modifier.height(8.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(
                onClick = {
                    haptics.keyTap()
                    rotateFileLauncher?.launch(arrayOf("*/*"))
                },
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(horizontal = 6.dp, vertical = 8.dp),
            ) {
                Icon(Icons.Default.UploadFile, contentDescription = null, modifier = Modifier.size(15.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Rotate .mtmenc File", style = MaterialTheme.typography.labelSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            OutlinedButton(
                onClick = {
                    haptics.keyTap()
                    oldPassphrase = ""
                    newPassphrase = ""
                    rotationReport = null
                    statusMessage = "Cleared volatile passphrase buffers."
                    isErrorStatus = false
                },
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(horizontal = 6.dp, vertical = 8.dp),
            ) {
                Icon(Icons.Default.CleaningServices, contentDescription = null, modifier = Modifier.size(15.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Clear Buffers", style = MaterialTheme.typography.labelSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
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

        val rep = rotationReport
        if (rep != null) {
            Spacer(modifier = Modifier.height(8.dp))
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(CadenceSurfaceRecessed)
                    .border(1.dp, CadenceCardBorder, RoundedCornerShape(10.dp))
                    .padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = "Digest ${rep.oldEnvelopeDigestHex} → ${rep.newEnvelopeDigestHex} · ${rep.kdfIterations} KDF · Grade ${rep.newStrengthGrade.label}",
                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold),
                    color = CadenceSecondary,
                )
                Text(
                    text = "Inner SHA-256 Verified: ${rep.recoveredXpTotal} XP · ${rep.recoveredLessonsCount} lessons (old secret rejected).",
                    style = MaterialTheme.typography.bodySmall,
                    color = CadenceOnSurface,
                )
                OutlinedButton(
                    onClick = {
                        haptics.keyTap()
                        saveRotatedLauncher?.launch("music_theory_rotated_${rep.newEnvelopeDigestHex}.mtmenc")
                    },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Icon(Icons.Default.Save, contentDescription = null, modifier = Modifier.size(15.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Save Rotated .mtmenc", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = CadenceEmerald)
                }
            }
        }
    }
}
