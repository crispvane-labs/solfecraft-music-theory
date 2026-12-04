package au.curatedtech.musictheorymaster.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.filled.EnhancedEncryption
import androidx.compose.material.icons.filled.LockOpen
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
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import au.curatedtech.musictheorymaster.data.ShamirCombineResult
import au.curatedtech.musictheorymaster.data.ShamirShareVaultEngine
import au.curatedtech.musictheorymaster.data.ShamirSplitResult
import au.curatedtech.musictheorymaster.data.ShamirThresholdScheme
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
fun ShamirShareVaultCard(
    onRecordAuditEvent: suspend (String, String) -> Unit = { _, _ -> },
    modifier: Modifier = Modifier,
) {
    val haptics = rememberCadenceHaptics()
    val scope = rememberCoroutineScope()

    var scheme by remember { mutableStateOf(ShamirThresholdScheme.TwoOfThree) }
    var secretInput by remember { mutableStateOf("") }
    var showSecret by remember { mutableStateOf(false) }
    var sharesBox by remember { mutableStateOf("") }
    var activeSchemeBadge by remember { mutableStateOf<String?>(null) }
    var activeSharesCount by remember { mutableStateOf<String?>(null) }
    var activeDigestHex by remember { mutableStateOf<String?>(null) }
    var statusText by remember { mutableStateOf<String?>(null) }
    var isErrorStatus by remember { mutableStateOf(false) }

    CadenceCard(modifier = modifier) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "SHAMIR THRESHOLD RECOVERY VAULT",
                    style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.7.sp, fontWeight = FontWeight.Bold),
                    color = CadenceSecondary,
                )
                Text(
                    text = "GF(256) Offline Key-Share Splitter",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = CadenceOnSurface,
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            CadenceTagChip(
                text = if (activeSchemeBadge != null && !isErrorStatus) activeSchemeBadge.orEmpty() else ShamirShareVaultEngine.FORMAT_VERSION,
                accent = if (activeSchemeBadge != null && !isErrorStatus) CadenceEmerald else CadenceAmberGold,
            )
        }

        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "Splits 8–128 byte vault secrets into 2-of-3 or 3-of-5 GF(256) MTM_SHARE_V1 tokens verified via SHA-256 without storing keys.",
            style = MaterialTheme.typography.bodySmall,
            color = CadenceOnSurfaceVariant,
        )

        Spacer(modifier = Modifier.height(8.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            ShamirThresholdScheme.entries.forEach { item ->
                val sel = scheme == item
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (sel) CadenceSelectedTint else CadenceSurfaceFloating)
                        .border(1.dp, if (sel) CadencePrimary else CadenceCardBorder, RoundedCornerShape(8.dp))
                        .clickable {
                            haptics.keyTap()
                            scheme = item
                        }
                        .padding(vertical = 7.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "${item.label} Threshold",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = if (sel) CadencePrimary else CadenceOnSurfaceVariant,
                        maxLines = 1,
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(
            value = secretInput,
            onValueChange = { next ->
                if (next.length <= ShamirShareVaultEngine.MAX_SECRET_BYTES) secretInput = next
            },
            label = { Text("Vault Passphrase / Recovery Secret (8+ chars)", style = MaterialTheme.typography.labelSmall) },
            placeholder = { Text("Volatile memory only; purged cleanly", style = MaterialTheme.typography.bodySmall) },
            singleLine = true,
            visualTransformation = if (showSecret) VisualTransformation.None else PasswordVisualTransformation(),
            trailingIcon = {
                IconButton(onClick = { showSecret = !showSecret }) {
                    Icon(
                        imageVector = if (showSecret) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                        contentDescription = if (showSecret) "Hide secret" else "Show secret",
                        tint = CadenceOnSurfaceVariant,
                    )
                }
            },
            modifier = Modifier.fillMaxWidth(),
        )

        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(
            value = sharesBox,
            onValueChange = { next ->
                if (next.length <= 4_096) sharesBox = next
            },
            label = { Text("MTM_SHARE_V1 Recovery Shares (1 per line)", style = MaterialTheme.typography.labelSmall) },
            placeholder = { Text("Generated shares appear here, or paste k shares to reconstruct", style = MaterialTheme.typography.bodySmall) },
            maxLines = 4,
            textStyle = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace),
            modifier = Modifier.fillMaxWidth(),
        )

        Spacer(modifier = Modifier.height(10.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                onClick = {
                    haptics.confirm()
                    scope.launch {
                        val splitRes = withContext(Dispatchers.Default) {
                            val ephem = "TempoVault-Shamir-GF256-OK17!"
                            val split = ShamirShareVaultEngine.splitSecret(ephem, scheme)
                            val selfOk = ShamirShareVaultEngine.runInMemorySelfTest()
                            Pair(split, selfOk)
                        }
                        val split = splitRes.first
                        val selfCombine = splitRes.second
                        if (split is ShamirSplitResult.Success && selfCombine is ShamirCombineResult.Success) {
                            sharesBox = split.shares.joinToString("\n") { it.tokenString }
                            activeSchemeBadge = split.scheme.label
                            activeSharesCount = "${selfCombine.sharesUsed}/${split.scheme.totalSharesN}"
                            activeDigestHex = selfCombine.secretSha256PrefixHex
                            isErrorStatus = false
                            statusText = selfCombine.summaryLine
                            onRecordAuditEvent("SHAMIR_SELFTEST", "Verified offline GF(256) Shamir threshold split & combine.")
                        } else {
                            isErrorStatus = true
                            statusText = (selfCombine as? ShamirCombineResult.Failure)?.reason ?: "Self-test failed."
                        }
                    }
                },
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(containerColor = CadencePrimary, contentColor = CadenceOnPrimary),
                contentPadding = PaddingValues(horizontal = 6.dp, vertical = 10.dp),
            ) {
                Icon(Icons.Default.VerifiedUser, contentDescription = null, modifier = Modifier.size(15.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Run Split Self-Test", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            OutlinedButton(
                onClick = {
                    haptics.keyTap()
                    secretInput = ""
                    sharesBox = ""
                    activeSchemeBadge = null
                    activeSharesCount = null
                    activeDigestHex = null
                    isErrorStatus = false
                    statusText = "Purged volatile Shamir key & share buffers."
                },
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp),
            ) {
                Icon(Icons.Default.CleaningServices, contentDescription = null, modifier = Modifier.size(15.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Purge Share Buffers", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(
                onClick = {
                    haptics.keyTap()
                    val snap = secretInput
                    val schSnap = scheme
                    scope.launch {
                        val res = withContext(Dispatchers.Default) {
                            ShamirShareVaultEngine.splitSecret(snap, schSnap)
                        }
                        when (res) {
                            is ShamirSplitResult.Success -> {
                                sharesBox = res.shares.joinToString("\n") { it.tokenString }
                                activeSchemeBadge = res.scheme.label
                                activeSharesCount = "${res.scheme.thresholdK}/${res.scheme.totalSharesN}"
                                activeDigestHex = res.secretSha256PrefixHex
                                isErrorStatus = false
                                statusText = res.summaryLine
                                onRecordAuditEvent("SHAMIR_SPLIT", "Issued ${res.scheme.label} offline GF(256) share set.")
                            }
                            is ShamirSplitResult.Failure -> {
                                isErrorStatus = true
                                statusText = res.reason
                            }
                        }
                    }
                },
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
            ) {
                Icon(Icons.Default.EnhancedEncryption, contentDescription = null, modifier = Modifier.size(15.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Split Secret", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = CadenceSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            OutlinedButton(
                onClick = {
                    haptics.keyTap()
                    val linesSnap = sharesBox.lines()
                    scope.launch {
                        val res = withContext(Dispatchers.Default) {
                            ShamirShareVaultEngine.combineShares(linesSnap)
                        }
                        when (res) {
                            is ShamirCombineResult.Success -> {
                                secretInput = res.recoveredSecret
                                activeSchemeBadge = "${res.sharesUsed}-Share OK"
                                activeSharesCount = "${res.sharesUsed}"
                                activeDigestHex = res.secretSha256PrefixHex
                                isErrorStatus = false
                                statusText = res.summaryLine
                                onRecordAuditEvent("SHAMIR_COMBINE", "Reconstructed secret from ${res.sharesUsed} offline shares.")
                            }
                            is ShamirCombineResult.Failure -> {
                                isErrorStatus = true
                                statusText = res.reason
                            }
                        }
                    }
                },
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
            ) {
                Icon(Icons.Default.LockOpen, contentDescription = null, modifier = Modifier.size(15.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Reconstruct Secret", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = CadenceAmberGold, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }

        if (activeSchemeBadge != null && activeSharesCount != null && activeDigestHex != null) {
            Spacer(modifier = Modifier.height(10.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf(
                    "Scheme" to activeSchemeBadge.orEmpty(),
                    "Shares" to activeSharesCount.orEmpty(),
                    "SHA-256" to activeDigestHex.orEmpty().take(8),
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
