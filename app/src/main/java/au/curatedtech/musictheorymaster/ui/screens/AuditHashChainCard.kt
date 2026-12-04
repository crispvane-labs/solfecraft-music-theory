package au.curatedtech.musictheorymaster.ui.screens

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
import androidx.compose.material.icons.automirrored.filled.FactCheck
import androidx.compose.material.icons.filled.AddCircleOutline
import androidx.compose.material.icons.filled.CleaningServices
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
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
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import au.curatedtech.musictheorymaster.data.AuditChainAppendResult
import au.curatedtech.musictheorymaster.data.AuditChainVerifyResult
import au.curatedtech.musictheorymaster.data.AuditHashChainEngine
import au.curatedtech.musictheorymaster.ui.components.CadenceCard
import au.curatedtech.musictheorymaster.ui.components.CadenceTagChip
import au.curatedtech.musictheorymaster.ui.components.rememberCadenceHaptics
import au.curatedtech.musictheorymaster.ui.theme.CadenceAmberGold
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
fun AuditHashChainCard(
    onRecordAuditEvent: suspend (String, String) -> Unit = { _, _ -> },
    modifier: Modifier = Modifier,
) {
    val haptics = rememberCadenceHaptics()
    val scope = rememberCoroutineScope()

    var eventTag by remember { mutableStateOf("DRILL_SESSION") }
    var eventNote by remember { mutableStateOf("Completed ear drill and counterpoint review cleanly") }
    var ledgerBox by remember { mutableStateOf("") }
    var statusChipText by remember { mutableStateOf("SHA-256 Chain") }
    var chainOk by remember { mutableStateOf(false) }
    var tamperFlag by remember { mutableStateOf(false) }
    var statusText by remember { mutableStateOf<String?>(null) }
    var isErrorStatus by remember { mutableStateOf(false) }

    val piiFindings = remember(eventTag, eventNote) {
        AuditHashChainEngine.scanForPii(eventTag, eventNote)
    }

    CadenceCard(
        modifier = modifier,
        borderColor = when {
            piiFindings.isNotEmpty() || tamperFlag -> CadenceErrorVivid.copy(alpha = 0.55f)
            chainOk -> CadenceEmerald.copy(alpha = 0.45f)
            else -> CadenceSecondary.copy(alpha = 0.35f)
        },
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "MTM_LOGCHAIN_V1 TAMPER-EVIDENT LEDGER",
                    style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.7.sp, fontWeight = FontWeight.Bold),
                    color = CadenceSecondary,
                )
                Text(
                    text = "Cryptographic Audit-Log Hash Chain",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = CadenceOnSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            CadenceTagChip(
                text = if (piiFindings.isNotEmpty()) "PII Blocked" else statusChipText,
                accent = if (piiFindings.isNotEmpty() || tamperFlag) CadenceErrorVivid else if (chainOk) CadenceEmerald else CadenceAmberGold,
            )
        }

        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "Chains practice & security events with SHA-256 prev-hash linking, constant-time audit checks, and strict pre-append PII refusal.",
            style = MaterialTheme.typography.bodySmall,
            color = CadenceOnSurfaceVariant,
        )

        Spacer(modifier = Modifier.height(8.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .background(CadenceSurfaceRecessed)
                .border(
                    1.dp,
                    if (piiFindings.isEmpty()) CadenceEmerald.copy(alpha = 0.5f) else CadenceErrorVivid,
                    RoundedCornerShape(8.dp),
                )
                .padding(horizontal = 10.dp, vertical = 6.dp),
        ) {
            Text(
                text = if (piiFindings.isEmpty()) {
                    "PII Gate Clean • Safe for hash-chain append"
                } else {
                    "PII Gate Alert: ${piiFindings.first().field} — ${piiFindings.first().reason}"
                },
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                color = if (piiFindings.isEmpty()) CadenceEmerald else CadenceErrorVivid,
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = eventTag,
            onValueChange = { if (it.length <= 32) eventTag = it },
            label = { Text("Event Tag (A-Z, 0-9, _)", style = MaterialTheme.typography.labelSmall) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )

        Spacer(modifier = Modifier.height(6.dp))

        OutlinedTextField(
            value = eventNote,
            onValueChange = { if (it.length <= 240) eventNote = it },
            label = { Text("Zero-PII Audit Note", style = MaterialTheme.typography.labelSmall) },
            maxLines = 2,
            modifier = Modifier.fillMaxWidth(),
        )

        Spacer(modifier = Modifier.height(6.dp))

        OutlinedTextField(
            value = ledgerBox,
            onValueChange = { if (it.length <= 8_192) ledgerBox = it },
            label = { Text("MTM_LOGCHAIN_V1 Ledger Rows", style = MaterialTheme.typography.labelSmall) },
            maxLines = 4,
            textStyle = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace),
            modifier = Modifier.fillMaxWidth(),
        )

        Spacer(modifier = Modifier.height(10.dp))

        // Row 1: Self-Test + Clear
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                onClick = {
                    haptics.confirm()
                    scope.launch {
                        val selfRes = withContext(Dispatchers.Default) {
                            AuditHashChainEngine.runInMemorySelfTest()
                        }
                        if (selfRes.passed) {
                            ledgerBox = selfRes.ledgerText
                            statusChipText = "Chain Verified"
                            chainOk = true
                            tamperFlag = false
                            isErrorStatus = false
                            statusText = selfRes.summaryLine
                            onRecordAuditEvent("LOGCHAIN_SELFTEST", "Verified 3-entry MTM_LOGCHAIN_V1 SHA-256 tamper & splice resistance.")
                        } else {
                            chainOk = false
                            tamperFlag = true
                            isErrorStatus = true
                            statusText = selfRes.summaryLine
                        }
                    }
                },
                modifier = Modifier.weight(1.06f),
                colors = ButtonDefaults.buttonColors(containerColor = CadencePrimary, contentColor = CadenceOnPrimary),
                contentPadding = PaddingValues(horizontal = 6.dp, vertical = 10.dp),
            ) {
                Icon(Icons.Filled.VerifiedUser, contentDescription = null, modifier = Modifier.size(15.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    "Run Chain Self-Test",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp, fontWeight = FontWeight.Bold),
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            OutlinedButton(
                onClick = {
                    haptics.keyTap()
                    ledgerBox = ""
                    statusChipText = "SHA-256 Chain"
                    chainOk = false
                    tamperFlag = false
                    isErrorStatus = false
                    statusText = "Cleared temporary hash-chain ledger buffer."
                },
                modifier = Modifier.weight(0.94f),
                contentPadding = PaddingValues(horizontal = 6.dp, vertical = 10.dp),
            ) {
                Icon(Icons.Filled.CleaningServices, contentDescription = null, modifier = Modifier.size(15.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    "Clear Chain Buffers",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp, fontWeight = FontWeight.Bold),
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Row 2: Append Entry + Verify Hash Chain
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(
                onClick = {
                    haptics.keyTap()
                    val existing = ledgerBox
                    val tagSnap = eventTag
                    val noteSnap = eventNote
                    scope.launch {
                        val res = withContext(Dispatchers.Default) {
                            AuditHashChainEngine.appendEntry(existing, tagSnap, noteSnap)
                        }
                        when (res) {
                            is AuditChainAppendResult.Success -> {
                                ledgerBox = res.ledgerText
                                statusChipText = "Chain Verified"
                                chainOk = true
                                tamperFlag = false
                                isErrorStatus = false
                                statusText = res.summaryLine
                                onRecordAuditEvent("LOGCHAIN_APPEND", "Appended entry #${res.entryCount} (${res.headHashPrefixHex}).")
                            }
                            is AuditChainAppendResult.Failure -> {
                                chainOk = false
                                tamperFlag = true
                                isErrorStatus = true
                                statusText = res.reason
                            }
                        }
                    }
                },
                modifier = Modifier.weight(1.06f),
                contentPadding = PaddingValues(horizontal = 5.dp, vertical = 10.dp),
            ) {
                Icon(Icons.Filled.AddCircleOutline, contentDescription = null, modifier = Modifier.size(15.dp), tint = CadenceAmberGold)
                Spacer(modifier = Modifier.width(3.dp))
                Text(
                    "Append Verified Entry",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp, fontWeight = FontWeight.Bold),
                    color = CadenceAmberGold,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            OutlinedButton(
                onClick = {
                    haptics.keyTap()
                    val snap = ledgerBox
                    scope.launch {
                        val res = withContext(Dispatchers.Default) {
                            AuditHashChainEngine.verifyLedger(snap)
                        }
                        when (res) {
                            is AuditChainVerifyResult.Valid -> {
                                statusChipText = "Chain Verified"
                                chainOk = true
                                tamperFlag = false
                                isErrorStatus = false
                                statusText = res.summaryLine
                                onRecordAuditEvent("LOGCHAIN_VERIFY", "Verified ${res.entryCount} hash-chain entries.")
                            }
                            is AuditChainVerifyResult.Invalid -> {
                                statusChipText = "Tamper Alert"
                                chainOk = false
                                tamperFlag = true
                                isErrorStatus = true
                                statusText = res.reason
                            }
                        }
                    }
                },
                modifier = Modifier.weight(0.94f),
                contentPadding = PaddingValues(horizontal = 5.dp, vertical = 10.dp),
            ) {
                Icon(Icons.AutoMirrored.Filled.FactCheck, contentDescription = null, modifier = Modifier.size(15.dp), tint = CadenceSecondary)
                Spacer(modifier = Modifier.width(3.dp))
                Text(
                    "Verify Hash Chain",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp, fontWeight = FontWeight.Bold),
                    color = CadenceSecondary,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }

        statusText?.let { msg ->
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = msg,
                style = MaterialTheme.typography.bodySmall,
                color = if (isErrorStatus) CadenceErrorVivid else CadenceEmerald,
            )
        }
    }
}
