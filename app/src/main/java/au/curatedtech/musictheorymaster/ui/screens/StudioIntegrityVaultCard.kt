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
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.VerifiedUser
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
import au.curatedtech.musictheorymaster.data.SanitizationTarget
import au.curatedtech.musictheorymaster.data.SecurityAuditSnapshot
import au.curatedtech.musictheorymaster.data.StudioIntegrityEngine
import au.curatedtech.musictheorymaster.data.StudioPinStatus
import au.curatedtech.musictheorymaster.data.UserProgress
import au.curatedtech.musictheorymaster.ui.components.CadenceCard
import au.curatedtech.musictheorymaster.ui.components.CadenceTagChip
import au.curatedtech.musictheorymaster.ui.components.rememberCadenceHaptics
import au.curatedtech.musictheorymaster.ui.theme.CadenceAmberGold
import au.curatedtech.musictheorymaster.ui.theme.CadenceCardBorder
import au.curatedtech.musictheorymaster.ui.theme.CadenceEmerald
import au.curatedtech.musictheorymaster.ui.theme.CadenceErrorVivid
import au.curatedtech.musictheorymaster.ui.theme.CadenceOnSurface
import au.curatedtech.musictheorymaster.ui.theme.CadenceOnSurfaceVariant
import au.curatedtech.musictheorymaster.ui.theme.CadenceSecondary
import au.curatedtech.musictheorymaster.ui.theme.CadenceSurfaceFloating
import au.curatedtech.musictheorymaster.ui.theme.CadenceSurfaceRecessed
import java.time.LocalDate
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun StudioIntegrityVaultCard(
    progress: UserProgress,
    pinStatus: StudioPinStatus,
    auditSnapshot: SecurityAuditSnapshot,
    sanitizeStatus: String?,
    onRequestSanitize: (SanitizationTarget) -> Unit,
    onRecordAuditEvent: suspend (String, String) -> Unit = { _, _ -> },
    modifier: Modifier = Modifier,
) {
    val haptics = rememberCadenceHaptics()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val isInspection = LocalInspectionMode.current
    val hasRegistryOwner = LocalActivityResultRegistryOwner.current != null

    val report = remember(progress, pinStatus, auditSnapshot) {
        StudioIntegrityEngine.computeReport(progress, pinStatus, auditSnapshot)
    }

    var exportStatus by remember { mutableStateOf<String?>(null) }
    var exportError by remember { mutableStateOf(false) }

    val exportLauncher = if (!isInspection && hasRegistryOwner) {
        rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("text/plain")) { uri ->
            if (uri != null) {
                val snap = report
                scope.launch {
                    val outcome = withContext(Dispatchers.IO) {
                        runCatching {
                            val dateIso = runCatching { LocalDate.now().toString() }.getOrElse { "2026-12-03" }
                            val manifest = StudioIntegrityEngine.exportIntegrityManifest(snap, dateIso)
                            context.contentResolver.openOutputStream(uri)?.use {
                                it.write(manifest.toByteArray(Charsets.UTF_8))
                            } ?: error("Unable to open destination integrity file.")
                        }
                    }
                    exportError = outcome.isFailure
                    if (outcome.isSuccess) {
                        onRecordAuditEvent("VAULT", "Exported offline studio integrity report")
                        exportStatus = "Exported studio integrity manifest (${snap.shortFingerprint})."
                    } else {
                        exportStatus = outcome.exceptionOrNull()?.message ?: "Integrity export failed."
                    }
                }
            }
        }
    } else {
        null
    }

    CadenceCard(
        modifier = modifier,
        borderColor = if (report.auditChainVerified) CadenceEmerald.copy(alpha = 0.3f) else CadenceErrorVivid.copy(alpha = 0.45f),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.weight(1f),
            ) {
                Icon(
                    imageVector = Icons.Filled.VerifiedUser,
                    contentDescription = null,
                    tint = if (report.auditChainVerified) CadenceEmerald else CadenceErrorVivid,
                    modifier = Modifier.size(18.dp),
                )
                Text(
                    text = "Studio Integrity Fingerprint & Sanitization Vault",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = CadenceOnSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            CadenceTagChip(
                text = if (report.pinProtected) "PIN Armed" else "PIN Off",
                accent = if (report.pinProtected) CadenceAmberGold else CadenceSecondary,
            )
        }

        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "Cryptographic SHA-256 local studio fingerprint (zero PII/secrets) and selective sanitization gated by your Studio PIN.",
            style = MaterialTheme.typography.bodySmall,
            color = CadenceOnSurfaceVariant,
        )

        Spacer(modifier = Modifier.height(10.dp))

        // Fingerprint & Chain Status Box
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(CadenceSurfaceRecessed)
                .border(1.dp, CadenceCardBorder, RoundedCornerShape(10.dp))
                .padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "State SHA-256 Digest",
                    style = MaterialTheme.typography.labelSmall,
                    color = CadenceOnSurfaceVariant,
                )
                Text(
                    text = report.shortFingerprint,
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                    ),
                    color = CadenceEmerald,
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                CadenceTagChip(
                    text = if (report.auditChainVerified) {
                        "Audit Chain: VERIFIED (${report.auditEntryCount} events)"
                    } else {
                        "AUDIT TAMPER DETECTED"
                    },
                    accent = if (report.auditChainVerified) CadenceEmerald else CadenceErrorVivid,
                )
                Text(
                    text = "${report.completedLessonCount} lessons",
                    style = MaterialTheme.typography.labelSmall,
                    color = CadenceSecondary,
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(CadenceSurfaceFloating)
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text("Weak Spots: ${report.weakSpotCount}", style = MaterialTheme.typography.labelSmall, color = CadenceOnSurface)
                Text("Exam Scores: ${report.mockExamCount}", style = MaterialTheme.typography.labelSmall, color = CadenceOnSurface)
                Text("Custom Decks: ${report.customDeckCount}", style = MaterialTheme.typography.labelSmall, color = CadenceOnSurface)
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedButton(
            onClick = {
                haptics.keyTap()
                if (exportLauncher != null) {
                    exportLauncher.launch("studio-integrity-manifest.txt")
                } else {
                    exportError = false
                    exportStatus = "Document picker unavailable in test preview."
                }
            },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(10.dp),
            contentPadding = PaddingValues(vertical = 8.dp),
        ) {
            Icon(Icons.Filled.Description, contentDescription = null, modifier = Modifier.size(15.dp), tint = CadenceSecondary)
            Spacer(modifier = Modifier.width(6.dp))
            Text("Export Integrity Report (.txt)", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = CadenceSecondary)
        }

        exportStatus?.let { msg ->
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = msg,
                style = MaterialTheme.typography.bodySmall,
                color = if (exportError) CadenceErrorVivid else CadenceEmerald,
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = if (report.pinProtected) "Selective Sanitization (PIN Required)" else "Selective Sanitization",
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
            color = CadenceOnSurface,
        )
        Spacer(modifier = Modifier.height(6.dp))

        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            SanitizationTarget.entries.forEach { target ->
                OutlinedButton(
                    onClick = {
                        haptics.keyTap()
                        onRequestSanitize(target)
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(9.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                ) {
                    Icon(Icons.Filled.CleaningServices, contentDescription = null, modifier = Modifier.size(14.dp), tint = CadenceAmberGold)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = target.label,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = CadenceAmberGold,
                    )
                }
            }
        }

        sanitizeStatus?.let { msg ->
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = msg,
                style = MaterialTheme.typography.bodySmall,
                color = CadenceEmerald,
            )
        }
    }
}
