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
import androidx.compose.material.icons.filled.CleaningServices
import androidx.compose.material.icons.filled.EnhancedEncryption
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material.icons.filled.VerifiedUser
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
import au.curatedtech.musictheorymaster.data.AttestationSignResult
import au.curatedtech.musictheorymaster.data.AttestationVerifyResult
import au.curatedtech.musictheorymaster.data.ScoreAttestationEngine
import au.curatedtech.musictheorymaster.data.ScoreAttestationReceiptReport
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
import au.curatedtech.musictheorymaster.ui.theme.CadenceSurfaceRecessed
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun ScoreAttestationSignerCard(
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
    var receiptTokenInput by remember { mutableStateOf("") }
    var receiptReport by remember { mutableStateOf<ScoreAttestationReceiptReport?>(null) }
    var statusText by remember { mutableStateOf<String?>(null) }
    var isErrorStatus by remember { mutableStateOf(false) }

    val signFileLauncher = if (!isInspection && hasRegistryOwner) {
        rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
            if (uri != null) {
                val passSnap = passphrase
                scope.launch {
                    val outcome = withContext(Dispatchers.IO) {
                        runCatching {
                            context.contentResolver.openInputStream(uri)?.use { stream ->
                                SafeScoreImporter.readBoundedBytes(stream)
                            } ?: Result.failure(IllegalArgumentException("Unable to read selected score or deck file."))
                        }.getOrElse { Result.failure(it) }
                    }
                    outcome.fold(
                        onSuccess = { bytes ->
                            val signRes = withContext(Dispatchers.Default) {
                                ScoreAttestationEngine.issueAttestation(bytes, passSnap)
                            }
                            when (signRes) {
                                is AttestationSignResult.Success -> {
                                    receiptReport = signRes.report
                                    receiptTokenInput = signRes.report.receiptToken
                                    isErrorStatus = false
                                    statusText = signRes.report.summaryLine
                                    onRecordAuditEvent(
                                        "SCORE_ATTEST_SIGN",
                                        "Issued offline ${ScoreAttestationEngine.FORMAT_VERSION} HMAC-SHA256 receipt (${signRes.report.payloadBytes} B).",
                                    )
                                }
                                is AttestationSignResult.Failure -> {
                                    isErrorStatus = true
                                    statusText = signRes.reason
                                }
                            }
                        },
                        onFailure = { err ->
                            isErrorStatus = true
                            statusText = err.message ?: "Unable to read selected file."
                        },
                    )
                }
            }
        }
    } else {
        null
    }

    val verifyFileLauncher = if (!isInspection && hasRegistryOwner) {
        rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
            if (uri != null) {
                val passSnap = passphrase
                val tokenSnap = receiptTokenInput
                scope.launch {
                    val outcome = withContext(Dispatchers.IO) {
                        runCatching {
                            context.contentResolver.openInputStream(uri)?.use { stream ->
                                SafeScoreImporter.readBoundedBytes(stream)
                            } ?: Result.failure(IllegalArgumentException("Unable to read selected score or deck file."))
                        }.getOrElse { Result.failure(it) }
                    }
                    outcome.fold(
                        onSuccess = { bytes ->
                            val verifyRes = withContext(Dispatchers.Default) {
                                ScoreAttestationEngine.verifyAttestation(bytes, tokenSnap, passSnap)
                            }
                            when (verifyRes) {
                                is AttestationVerifyResult.Valid -> {
                                    receiptReport = verifyRes.report
                                    isErrorStatus = false
                                    statusText = verifyRes.report.summaryLine
                                    onRecordAuditEvent(
                                        "SCORE_ATTEST_VERIFY",
                                        "Verified offline ${ScoreAttestationEngine.FORMAT_VERSION} receipt (${verifyRes.report.payloadBytes} B).",
                                    )
                                }
                                is AttestationVerifyResult.Invalid -> {
                                    receiptReport = null
                                    isErrorStatus = true
                                    statusText = verifyRes.reason
                                }
                            }
                        },
                        onFailure = { err ->
                            isErrorStatus = true
                            statusText = err.message ?: "Unable to read selected file."
                        },
                    )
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
                    text = "CRYPTOGRAPHIC SCORE ATTESTATION",
                    style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.7.sp, fontWeight = FontWeight.Bold),
                    color = CadenceSecondary,
                )
                Text(
                    text = "HMAC-SHA256 Score & Deck Signer",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = CadenceOnSurface,
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            CadenceTagChip(
                text = if (receiptReport != null && !isErrorStatus) "Signed" else ScoreAttestationEngine.FORMAT_VERSION,
                accent = if (receiptReport != null && !isErrorStatus) CadenceEmerald else CadenceAmberGold,
            )
        }

        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "Derives per-file HMAC-SHA256 keys (PBKDF2 100k iters) to issue or verify offline detached tamper-proof score/deck receipts (<= 64 KB).",
            style = MaterialTheme.typography.bodySmall,
            color = CadenceOnSurfaceVariant,
        )

        Spacer(modifier = Modifier.height(10.dp))
        OutlinedTextField(
            value = passphrase,
            onValueChange = { next ->
                if (next.length <= ScoreAttestationEngine.MAX_PASSPHRASE_LEN) passphrase = next
            },
            label = { Text("Signing / Verify Passphrase (8+ chars)", style = MaterialTheme.typography.labelSmall) },
            placeholder = { Text("Never stored; wiped after use", style = MaterialTheme.typography.bodySmall) },
            singleLine = true,
            visualTransformation = if (showSecret) VisualTransformation.None else PasswordVisualTransformation(),
            trailingIcon = {
                IconButton(onClick = { showSecret = !showSecret }) {
                    Icon(
                        imageVector = if (showSecret) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                        contentDescription = if (showSecret) "Hide passphrase" else "Show passphrase",
                        tint = CadenceOnSurfaceVariant,
                    )
                }
            },
            modifier = Modifier.fillMaxWidth(),
        )

        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(
            value = receiptTokenInput,
            onValueChange = { next ->
                if (next.length <= ScoreAttestationEngine.MAX_RECEIPT_CHARS) receiptTokenInput = next
            },
            label = { Text("Detached MTM_ATTEST_V1 Receipt Token", style = MaterialTheme.typography.labelSmall) },
            placeholder = { Text("Auto-filled on sign, or paste receipt to verify", style = MaterialTheme.typography.bodySmall) },
            maxLines = 2,
            textStyle = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace),
            modifier = Modifier.fillMaxWidth(),
        )

        Spacer(modifier = Modifier.height(10.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                onClick = {
                    haptics.confirm()
                    scope.launch {
                        val selfRes = withContext(Dispatchers.Default) {
                            ScoreAttestationEngine.runInMemorySelfTest()
                        }
                        when (selfRes) {
                            is AttestationVerifyResult.Valid -> {
                                receiptReport = selfRes.report
                                receiptTokenInput = selfRes.report.receiptToken
                                isErrorStatus = false
                                statusText = selfRes.report.summaryLine
                                onRecordAuditEvent(
                                    "SCORE_ATTEST_SELFTEST",
                                    "In-memory PBKDF2 HMAC-SHA256 attestation self-test passed.",
                                )
                            }
                            is AttestationVerifyResult.Invalid -> {
                                receiptReport = null
                                isErrorStatus = true
                                statusText = selfRes.reason
                            }
                        }
                    }
                },
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(containerColor = CadencePrimary, contentColor = CadenceOnPrimary),
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp),
            ) {
                Icon(Icons.Default.VerifiedUser, contentDescription = null, modifier = Modifier.size(15.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "Run Attest Self-Test",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            OutlinedButton(
                onClick = {
                    haptics.keyTap()
                    passphrase = ""
                    receiptTokenInput = ""
                    receiptReport = null
                    isErrorStatus = false
                    statusText = "Wiped ephemeral attestation buffers."
                },
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp),
            ) {
                Icon(Icons.Default.CleaningServices, contentDescription = null, modifier = Modifier.size(15.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "Wipe Key Buffers",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(
                onClick = {
                    haptics.keyTap()
                    signFileLauncher?.launch(arrayOf("*/*"))
                },
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
            ) {
                Icon(Icons.Default.EnhancedEncryption, contentDescription = null, modifier = Modifier.size(15.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "Sign Score / Deck",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = CadenceSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            OutlinedButton(
                onClick = {
                    haptics.keyTap()
                    verifyFileLauncher?.launch(arrayOf("*/*"))
                },
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
            ) {
                Icon(Icons.Default.UploadFile, contentDescription = null, modifier = Modifier.size(15.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "Verify Receipt",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = CadenceAmberGold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }

        val activeReport = receiptReport
        if (activeReport != null) {
            Spacer(modifier = Modifier.height(10.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf(
                    "Payload" to "${activeReport.payloadBytes} B",
                    "KDF" to "${activeReport.kdfIterations / 1000}k",
                    "HMAC" to activeReport.hmacTagPrefixHex.take(8),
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
                text = "SHA-256: ${activeReport.contentSha256Hex.take(24)}… (${activeReport.formatVersion})",
                style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace),
                color = CadenceEmerald,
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
