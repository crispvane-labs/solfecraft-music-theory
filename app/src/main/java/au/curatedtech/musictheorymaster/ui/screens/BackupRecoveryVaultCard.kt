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
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Security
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
import au.curatedtech.musictheorymaster.data.BackupRecoveryVaultEngine
import au.curatedtech.musictheorymaster.data.DryRunVerificationReport
import au.curatedtech.musictheorymaster.data.DryRunVerifyResult
import au.curatedtech.musictheorymaster.data.EncryptedBackupCodec
import au.curatedtech.musictheorymaster.data.ProgressBackupCodec
import au.curatedtech.musictheorymaster.data.RecoveryPhraseValidation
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
fun BackupRecoveryVaultCard(
    progress: UserProgress,
    onRecordAuditEvent: suspend (String, String) -> Unit = { _, _ -> },
    modifier: Modifier = Modifier,
) {
    val haptics = rememberCadenceHaptics()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val isInspection = LocalInspectionMode.current
    val hasRegistryOwner = LocalActivityResultRegistryOwner.current != null

    var generatedPhrase by remember { mutableStateOf("") }
    var phraseRevealed by remember { mutableStateOf(false) }
    var phraseInput by remember { mutableStateOf("") }
    var passphraseVisible by remember { mutableStateOf(false) }
    var phraseValidation by remember { mutableStateOf<RecoveryPhraseValidation?>(null) }
    var dryRunReport by remember { mutableStateOf<DryRunVerificationReport?>(null) }
    var statusMessage by remember { mutableStateOf<String?>(null) }
    var isErrorStatus by remember { mutableStateOf(false) }

    val verifyFileLauncher = if (!isInspection && hasRegistryOwner) {
        rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
            if (uri != null) {
                val activeSecret = phraseInput.ifBlank { generatedPhrase }
                scope.launch {
                    val readResult = withContext(Dispatchers.IO) {
                        runCatching {
                            context.contentResolver.openInputStream(uri)?.use { stream ->
                                ProgressBackupCodec.readBoundedUtf8(stream, EncryptedBackupCodec.MAX_ENCRYPTED_BYTES)
                            } ?: Result.failure(IllegalArgumentException("Unable to open selected .mtmenc file."))
                        }.getOrElse { Result.failure(it) }
                    }
                    readResult.fold(
                        onSuccess = { envelope ->
                            val verify = withContext(Dispatchers.Default) {
                                BackupRecoveryVaultEngine.verifyEncryptedBackupDryRun(envelope, activeSecret)
                            }
                            when (verify) {
                                is DryRunVerifyResult.Success -> {
                                    dryRunReport = verify.report
                                    statusMessage = verify.report.summaryLine
                                    isErrorStatus = false
                                    onRecordAuditEvent(
                                        "VAULT",
                                        "Dry-run verified external .mtmenc (${verify.report.kdfIterations} KDF)",
                                    )
                                }
                                is DryRunVerifyResult.Failure -> {
                                    statusMessage = verify.reason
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

    CadenceCard(
        modifier = modifier.fillMaxWidth(),
        borderColor = CadenceAmberGold.copy(alpha = 0.28f),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                Icon(
                    imageVector = Icons.Default.Key,
                    contentDescription = null,
                    tint = CadenceAmberGold,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Recovery Phrase & Dry-Run Verifier",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = CadenceOnSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            CadenceTagChip(text = "12-WORD · AES-GCM", accent = CadenceAmberGold)
        }

        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "Generate an 88-bit CSPRNG + 8-bit SHA-256 recovery phrase and dry-run verify encrypted .mtmenc backups completely in memory without altering live studio state.",
            style = MaterialTheme.typography.bodySmall,
            color = CadenceOnSurfaceVariant,
        )

        Spacer(modifier = Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            OutlinedButton(
                onClick = {
                    haptics.keyTap()
                    val phrase = BackupRecoveryVaultEngine.generateRecoveryPhrase()
                    generatedPhrase = phrase
                    phraseRevealed = false
                    phraseValidation = BackupRecoveryVaultEngine.verifyPhrase(phrase)
                    statusMessage = "Generated 12-word recovery phrase (SHA-256 checksum valid)."
                    isErrorStatus = false
                },
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
            ) {
                Icon(Icons.Default.Security, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Generate Phrase",
                    style = MaterialTheme.typography.labelMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Button(
                onClick = {
                    haptics.keyTap()
                    scope.launch {
                        val activePhrase = generatedPhrase.ifBlank { null }
                        val res = withContext(Dispatchers.Default) {
                            BackupRecoveryVaultEngine.runInMemorySelfTest(progress, activePhrase)
                        }
                        when (res) {
                            is DryRunVerifyResult.Success -> {
                                dryRunReport = res.report
                                statusMessage = res.report.summaryLine
                                isErrorStatus = false
                                onRecordAuditEvent(
                                    "VAULT",
                                    "In-memory .mtmenc dry-run verified (${res.report.kdfIterations} KDF)",
                                )
                            }
                            is DryRunVerifyResult.Failure -> {
                                statusMessage = res.reason
                                isErrorStatus = true
                            }
                        }
                    }
                },
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(
                    containerColor = CadencePrimary,
                    contentColor = CadenceOnPrimary,
                ),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
            ) {
                Icon(Icons.Default.LockOpen, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Dry-Run Self-Test",
                    style = MaterialTheme.typography.labelMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }

        if (generatedPhrase.isNotEmpty()) {
            Spacer(modifier = Modifier.height(10.dp))
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(CadenceSurfaceRecessed)
                    .border(1.dp, CadenceCardBorder, RoundedCornerShape(10.dp))
                    .padding(10.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = if (phraseRevealed) "Generated 12-Word Phrase" else "Generated Phrase (Masked)",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = CadenceOnSurfaceVariant,
                    )
                    IconButton(
                        onClick = {
                            haptics.keyTap()
                            phraseRevealed = !phraseRevealed
                        },
                        modifier = Modifier.size(28.dp),
                    ) {
                        Icon(
                            imageVector = if (phraseRevealed) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                            contentDescription = if (phraseRevealed) "Hide recovery phrase" else "Reveal recovery phrase",
                            tint = CadenceSecondary,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = if (phraseRevealed) generatedPhrase else "••••  ••••  ••••  ••••  ••••  ••••",
                    style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
                    color = CadenceOnSurface,
                )
                val fp = phraseValidation?.phraseFingerprintHex.orEmpty()
                if (fp.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Non-secret fingerprint: $fp · Checksum OK",
                        style = MaterialTheme.typography.labelSmall,
                        color = CadenceEmerald,
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))
        OutlinedTextField(
            value = phraseInput,
            onValueChange = { if (it.length <= BackupRecoveryVaultEngine.MAX_PHRASE_INPUT_CHARS) phraseInput = it },
            label = { Text("Enter 12-Word Phrase or .mtmenc Passphrase") },
            singleLine = true,
            visualTransformation = if (passphraseVisible) VisualTransformation.None else PasswordVisualTransformation(),
            trailingIcon = {
                IconButton(onClick = { passphraseVisible = !passphraseVisible }) {
                    Icon(
                        imageVector = if (passphraseVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                        contentDescription = if (passphraseVisible) "Hide secret" else "Show secret",
                    )
                }
            },
            modifier = Modifier.fillMaxWidth(),
        )

        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            OutlinedButton(
                onClick = {
                    haptics.keyTap()
                    val v = BackupRecoveryVaultEngine.verifyPhrase(phraseInput)
                    phraseValidation = v
                    if (v.isValid) {
                        statusMessage = "Checksum valid (${v.wordCount} words · digest ${v.phraseFingerprintHex})."
                        isErrorStatus = false
                    } else {
                        statusMessage = v.errorReason ?: "Invalid recovery phrase."
                        isErrorStatus = true
                    }
                },
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
            ) {
                Text("Verify Checksum", style = MaterialTheme.typography.labelMedium, maxLines = 1)
            }
            OutlinedButton(
                onClick = {
                    haptics.keyTap()
                    verifyFileLauncher?.launch(arrayOf("*/*"))
                },
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
            ) {
                Text("Verify .mtmenc File", style = MaterialTheme.typography.labelMedium, maxLines = 1)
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

        val dry = dryRunReport
        if (dry != null) {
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
                    text = "${dry.envelopeFormat} · PBKDF2-HMAC-SHA256 (${dry.kdfIterations} iters) · Schema v${dry.schemaVersion}",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = CadenceSecondary,
                )
                Text(
                    text = "Snapshot Preview (Zero Live Mutation): ${dry.recoveredXpTotal} XP · ${dry.recoveredLessonsCount} lessons · ${dry.recoveredStreakDays}-day streak · ${dry.recoveredCustomDecksCount} decks",
                    style = MaterialTheme.typography.bodySmall,
                    color = CadenceOnSurface,
                )
                Text(
                    text = if (dry.sha256IntegrityVerified) "Inner SHA-256 Digest Verified" else "SHA-256 Unverified",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (dry.sha256IntegrityVerified) CadenceEmerald else CadenceAmberGold,
                )
            }
        }
    }
}
