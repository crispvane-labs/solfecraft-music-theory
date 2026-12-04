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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import au.curatedtech.musictheorymaster.data.PinVerifyOutcome
import au.curatedtech.musictheorymaster.data.SecurityAuditSnapshot
import au.curatedtech.musictheorymaster.data.StudioPinStatus
import au.curatedtech.musictheorymaster.data.StudioSecurityLockEngine
import au.curatedtech.musictheorymaster.ui.components.CadenceCard
import au.curatedtech.musictheorymaster.ui.components.CadenceTagChip
import au.curatedtech.musictheorymaster.ui.components.rememberCadenceHaptics
import au.curatedtech.musictheorymaster.ui.theme.CadenceAmberGold
import au.curatedtech.musictheorymaster.ui.theme.CadenceCardBorder
import au.curatedtech.musictheorymaster.ui.theme.CadenceCardSurface
import au.curatedtech.musictheorymaster.ui.theme.CadenceEmerald
import au.curatedtech.musictheorymaster.ui.theme.CadenceErrorVivid
import au.curatedtech.musictheorymaster.ui.theme.CadenceOnPrimary
import au.curatedtech.musictheorymaster.ui.theme.CadenceOnSurface
import au.curatedtech.musictheorymaster.ui.theme.CadenceOnSurfaceVariant
import au.curatedtech.musictheorymaster.ui.theme.CadencePrimary
import au.curatedtech.musictheorymaster.ui.theme.CadenceSecondary
import au.curatedtech.musictheorymaster.ui.theme.CadenceSurfaceFloating
import au.curatedtech.musictheorymaster.ui.theme.CadenceSurfaceRecessed
import kotlinx.coroutines.launch

@Composable
fun StudioPinAuditCard(
    pinStatus: StudioPinStatus,
    auditSnapshot: SecurityAuditSnapshot,
    onEnableStudioPin: suspend (String) -> Result<Unit>,
    onVerifyStudioPin: suspend (String) -> PinVerifyOutcome,
    onDisableStudioPin: suspend (String) -> PinVerifyOutcome,
    modifier: Modifier = Modifier,
) {
    val haptics = rememberCadenceHaptics()
    val scope = rememberCoroutineScope()

    var dialogMode by remember { mutableStateOf<String?>(null) } // "enable", "verify", "disable"
    var pinEntry by remember { mutableStateOf("") }
    var pinConfirm by remember { mutableStateOf("") }
    var dialogError by remember { mutableStateOf<String?>(null) }
    var statusBanner by remember { mutableStateOf<String?>(null) }
    var bannerIsError by remember { mutableStateOf(false) }

    CadenceCard(modifier = modifier) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Studio PIN Lock & Audit Log",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = CadenceOnSurface,
                )
                Text(
                    text = "Optional 4–6 digit PBKDF2-HMAC-SHA256 studio lock protecting resets & profile deletions, paired with a tamper-evident SHA-256 audit log.",
                    style = MaterialTheme.typography.bodySmall,
                    color = CadenceOnSurfaceVariant,
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            CadenceTagChip(
                text = if (pinStatus.isEnabled) "PIN Active" else "Unlocked",
                accent = if (pinStatus.isEnabled) CadenceAmberGold else CadenceSecondary,
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(CadenceSurfaceFloating)
                .border(
                    1.dp,
                    if (auditSnapshot.chainVerified) CadenceEmerald.copy(alpha = 0.45f) else CadenceErrorVivid,
                    RoundedCornerShape(10.dp),
                )
                .padding(horizontal = 10.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = if (auditSnapshot.chainVerified) "Audit Chain Verified" else "Integrity Warning",
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = if (auditSnapshot.chainVerified) CadenceEmerald else CadenceErrorVivid,
            )
            Text(
                text = "${auditSnapshot.entries.size}/${StudioSecurityLockEngine.MAX_AUDIT_ENTRIES} Events",
                style = MaterialTheme.typography.labelSmall,
                color = CadenceOnSurfaceVariant,
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        if (auditSnapshot.entries.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(CadenceSurfaceRecessed)
                    .border(1.dp, CadenceCardBorder, RoundedCornerShape(10.dp))
                    .padding(10.dp),
            ) {
                Text(
                    text = "No sensitive studio events logged yet.",
                    style = MaterialTheme.typography.bodySmall,
                    color = CadenceOnSurfaceVariant,
                )
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(CadenceSurfaceRecessed)
                    .border(1.dp, CadenceCardBorder, RoundedCornerShape(10.dp))
                    .padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                auditSnapshot.entries.takeLast(4).asReversed().forEach { entry ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = "[${entry.category}] ${entry.summary}",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                            color = CadenceOnSurface,
                            modifier = Modifier.weight(1f),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = entry.entryHashHex.take(8),
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            color = CadenceSecondary,
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        if (!pinStatus.isEnabled) {
            Button(
                onClick = {
                    haptics.keyTap()
                    pinEntry = ""
                    pinConfirm = ""
                    dialogError = null
                    dialogMode = "enable"
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(containerColor = CadencePrimary, contentColor = CadenceOnPrimary),
            ) {
                Text("Enable Studio PIN", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
            }
        } else {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedButton(
                    onClick = {
                        haptics.keyTap()
                        pinEntry = ""
                        pinConfirm = ""
                        dialogError = null
                        dialogMode = "verify"
                    },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 9.dp),
                ) {
                    Text("Verify PIN", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = CadenceSecondary)
                }
                OutlinedButton(
                    onClick = {
                        haptics.keyTap()
                        pinEntry = ""
                        pinConfirm = ""
                        dialogError = null
                        dialogMode = "disable"
                    },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 9.dp),
                ) {
                    Text("Remove PIN", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = CadenceErrorVivid)
                }
            }
        }

        statusBanner?.let { msg ->
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = msg,
                style = MaterialTheme.typography.bodySmall,
                color = if (bannerIsError) CadenceErrorVivid else CadenceEmerald,
            )
        }
    }

    val activeMode = dialogMode
    if (activeMode != null) {
        AlertDialog(
            onDismissRequest = {
                pinEntry = ""
                pinConfirm = ""
                dialogError = null
                dialogMode = null
            },
            containerColor = CadenceCardSurface,
            titleContentColor = CadenceOnSurface,
            textContentColor = CadenceOnSurfaceVariant,
            title = {
                Text(
                    text = when (activeMode) {
                        "enable" -> "Enable Studio PIN (4–6 Digits)"
                        "disable" -> "Remove Studio PIN Lock"
                        else -> "Verify Studio PIN"
                    },
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Never stored in plaintext (PBKDF2-HMAC-SHA256, 120k iterations, random salt).",
                        style = MaterialTheme.typography.bodySmall,
                    )
                    OutlinedTextField(
                        value = pinEntry,
                        onValueChange = { raw ->
                            pinEntry = raw.filter { it.isDigit() }.take(StudioSecurityLockEngine.MAX_PIN_LEN)
                            dialogError = null
                        },
                        label = { Text("4–6 digit PIN") },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        modifier = Modifier.fillMaxWidth(),
                    )
                    if (activeMode == "enable") {
                        OutlinedTextField(
                            value = pinConfirm,
                            onValueChange = { raw ->
                                pinConfirm = raw.filter { it.isDigit() }.take(StudioSecurityLockEngine.MAX_PIN_LEN)
                                dialogError = null
                            },
                            label = { Text("Confirm PIN") },
                            singleLine = true,
                            visualTransformation = PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                    dialogError?.let { err ->
                        Text(err, style = MaterialTheme.typography.bodySmall, color = CadenceErrorVivid)
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        when {
                            !StudioSecurityLockEngine.isValidPinFormat(pinEntry) -> {
                                dialogError = "Enter ${StudioSecurityLockEngine.MIN_PIN_LEN}–${StudioSecurityLockEngine.MAX_PIN_LEN} digits."
                            }
                            activeMode == "enable" && pinEntry != pinConfirm -> {
                                dialogError = "PIN entries do not match."
                            }
                            else -> {
                                val submitted = pinEntry
                                pinEntry = ""
                                pinConfirm = ""
                                scope.launch {
                                    when (activeMode) {
                                        "enable" -> {
                                            val res = onEnableStudioPin(submitted)
                                            bannerIsError = res.isFailure
                                            statusBanner = if (res.isSuccess) {
                                                haptics.confirm()
                                                dialogMode = null
                                                "Studio PIN lock enabled (PBKDF2-HMAC-SHA256)."
                                            } else {
                                                haptics.reject()
                                                res.exceptionOrNull()?.message ?: "Failed to set PIN."
                                            }
                                        }
                                        "verify" -> {
                                            when (val out = onVerifyStudioPin(submitted)) {
                                                is PinVerifyOutcome.Success -> {
                                                    haptics.confirm()
                                                    bannerIsError = false
                                                    statusBanner = "Studio PIN verified."
                                                    dialogMode = null
                                                }
                                                is PinVerifyOutcome.WrongPin -> {
                                                    haptics.reject()
                                                    dialogError = if (out.lockoutSeconds > 0) {
                                                        "Locked for ${out.lockoutSeconds}s after repeated misses."
                                                    } else {
                                                        "Incorrect PIN (${out.remainingBeforeLockout} attempts before lockout)."
                                                    }
                                                }
                                                is PinVerifyOutcome.LockedOut -> {
                                                    haptics.reject()
                                                    dialogError = "Locked out for ${out.secondsRemaining}s."
                                                }
                                                is PinVerifyOutcome.InvalidFormat -> {
                                                    dialogError = out.reason
                                                }
                                            }
                                        }
                                        "disable" -> {
                                            when (val out = onDisableStudioPin(submitted)) {
                                                is PinVerifyOutcome.Success -> {
                                                    haptics.confirm()
                                                    bannerIsError = false
                                                    statusBanner = "Studio PIN lock removed."
                                                    dialogMode = null
                                                }
                                                is PinVerifyOutcome.WrongPin -> {
                                                    haptics.reject()
                                                    dialogError = if (out.lockoutSeconds > 0) {
                                                        "Locked for ${out.lockoutSeconds}s."
                                                    } else {
                                                        "Wrong PIN (${out.remainingBeforeLockout} left)."
                                                    }
                                                }
                                                is PinVerifyOutcome.LockedOut -> {
                                                    haptics.reject()
                                                    dialogError = "Locked out for ${out.secondsRemaining}s."
                                                }
                                                is PinVerifyOutcome.InvalidFormat -> {
                                                    dialogError = out.reason
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    },
                ) {
                    Text(
                        text = when (activeMode) {
                            "enable" -> "Set PIN"
                            "disable" -> "Remove PIN"
                            else -> "Verify"
                        },
                        color = if (activeMode == "disable") CadenceErrorVivid else CadencePrimary,
                        fontWeight = FontWeight.Bold,
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        pinEntry = ""
                        pinConfirm = ""
                        dialogError = null
                        dialogMode = null
                    },
                ) {
                    Text("Cancel", color = CadenceOnSurfaceVariant)
                }
            },
        )
    }
}
