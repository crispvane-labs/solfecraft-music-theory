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
import androidx.compose.material.icons.filled.Devices
import androidx.compose.material.icons.filled.Download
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
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import au.curatedtech.musictheorymaster.platform.AndroidFormFactorClass
import au.curatedtech.musictheorymaster.platform.CrossPlatformTargetCatalog
import au.curatedtech.musictheorymaster.platform.UniversalSnippetVaultCodec
import au.curatedtech.musictheorymaster.ui.components.CadenceCard
import au.curatedtech.musictheorymaster.ui.components.CadenceTagChip
import au.curatedtech.musictheorymaster.ui.components.rememberCadenceHaptics
import au.curatedtech.musictheorymaster.ui.theme.AppThemeMode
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
fun CrossPlatformCompatibilityCard(
    selectedThemeMode: AppThemeMode = AppThemeMode.MidnightDark,
    onSelectThemeMode: (AppThemeMode) -> Unit = {},
    onRecordAuditEvent: suspend (String, String) -> Unit = { _, _ -> },
    modifier: Modifier = Modifier,
) {
    val haptics = rememberCadenceHaptics()
    val context = LocalContext.current
    val density = LocalDensity.current
    val containerWidthDp = (LocalWindowInfo.current.containerSize.width / density.density).toInt()
    val scope = rememberCoroutineScope()
    val isInspection = LocalInspectionMode.current
    val hasRegistryOwner = LocalActivityResultRegistryOwner.current != null

    var selectedFamily by remember { mutableStateOf("All 19") }
    var vaultVerified by remember { mutableStateOf(false) }
    var statusText by remember { mutableStateOf<String?>(null) }
    var isErrorStatus by remember { mutableStateOf(false) }

    var activeSnippets by remember { mutableStateOf(UniversalSnippetVaultCodec.defaultStarterSnippets()) }
    val vaultRootHex = remember(activeSnippets) {
        UniversalSnippetVaultCodec.computeMerkleRootHex(activeSnippets).getOrDefault("")
    }

    val detectedFormFactor = remember(containerWidthDp, selectedThemeMode) {
        val pm = context.packageManager
        val isChromeOs = runCatching { pm.hasSystemFeature("org.chromium.arc") || pm.hasSystemFeature("org.chromium.arc.device_management") }.getOrDefault(false)
        val isXr = runCatching { pm.hasSystemFeature("android.hardware.xr.api.spatial") }.getOrDefault(false)
        val isDesktopMode = runCatching { pm.hasSystemFeature("android.hardware.type.pc") }.getOrDefault(false)
        when {
            selectedThemeMode == AppThemeMode.EInkPaper -> AndroidFormFactorClass.EInkMonochrome
            isXr -> AndroidFormFactorClass.AndroidXrSpatial
            isChromeOs -> AndroidFormFactorClass.ChromeOsOrAluminiumOs
            isDesktopMode -> AndroidFormFactorClass.DesktopOrDeX
            containerWidthDp >= 600 -> AndroidFormFactorClass.FoldableOrTablet
            else -> AndroidFormFactorClass.CompactPhone
        }
    }

    val visibleTargets = remember(selectedFamily) {
        if (selectedFamily == "All 19") {
            CrossPlatformTargetCatalog.targets
        } else {
            CrossPlatformTargetCatalog.targets.filter { it.family == selectedFamily }
        }
    }

    val exportVaultLauncher = if (!isInspection && hasRegistryOwner) {
        rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
            if (uri != null) {
                scope.launch {
                    val encodedRes = UniversalSnippetVaultCodec.encodeVault(activeSnippets)
                    if (encodedRes.isFailure) {
                        isErrorStatus = true
                        statusText = encodedRes.exceptionOrNull()?.message ?: "Vault encode failed."
                        return@launch
                    }
                    val json = encodedRes.getOrThrow()
                    val outcome = withContext(Dispatchers.IO) {
                        runCatching {
                            context.contentResolver.openOutputStream(uri)?.use { out ->
                                out.write(json.toByteArray(Charsets.UTF_8))
                            } ?: error("Unable to open destination Vault .json.")
                            json.length
                        }
                    }
                    isErrorStatus = outcome.isFailure
                    if (outcome.isSuccess) {
                        statusText = "Exported MTM_SNIPPET_VAULT_V1 (${outcome.getOrThrow()} chars) for Web/Apple/Desktop/BSD/HarmonyOS."
                        onRecordAuditEvent("VAULT_EXPORT", "Exported cross-OS Universal Snippet Vault")
                    } else {
                        statusText = outcome.exceptionOrNull()?.message ?: "Vault export failed."
                    }
                }
            }
        }
    } else {
        null
    }

    val importVaultLauncher = if (!isInspection && hasRegistryOwner) {
        rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
            if (uri != null) {
                scope.launch {
                    val outcome = withContext(Dispatchers.IO) {
                        runCatching {
                            val cap = UniversalSnippetVaultCodec.MAX_VAULT_BYTES + 1
                            val rawBytes = context.contentResolver.openInputStream(uri)?.use { input ->
                                val buf = ByteArray(cap)
                                var total = 0
                                while (total < cap) {
                                    val read = input.read(buf, total, cap - total)
                                    if (read <= 0) break
                                    total += read
                                }
                                buf.copyOf(total)
                            } ?: error("Unable to open selected Vault .json.")
                            if (rawBytes.size > UniversalSnippetVaultCodec.MAX_VAULT_BYTES) {
                                error("Imported Vault .json exceeds ${UniversalSnippetVaultCodec.MAX_VAULT_BYTES} bytes limit.")
                            }
                            val rawText = rawBytes.toString(Charsets.UTF_8)
                            UniversalSnippetVaultCodec.decodeAndVerifyVault(rawText).getOrThrow()
                        }
                    }
                    if (outcome.isSuccess) {
                        val verified = outcome.getOrThrow()
                        activeSnippets = verified.snippets
                        vaultVerified = true
                        isErrorStatus = false
                        statusText = "Imported & Merkle-verified ${verified.snippets.size} snippets from cross-OS Vault."
                        onRecordAuditEvent("VAULT_IMPORT", "Imported ${verified.snippets.size} verified cross-OS snippets")
                    } else {
                        isErrorStatus = true
                        statusText = outcome.exceptionOrNull()?.message ?: "Vault import failed verification."
                    }
                }
            }
        }
    } else {
        null
    }

    CadenceCard(
        modifier = modifier,
        borderColor = if (vaultVerified) CadenceEmerald.copy(alpha = 0.45f) else CadencePrimary.copy(alpha = 0.28f),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "CROSS-PLATFORM & MULTI-FORM-FACTOR HUB",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = CadencePrimary,
                )
                Text(
                    text = "Universal Compatibility & Snippet Vault",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = CadenceOnSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            CadenceTagChip(
                text = if (vaultVerified) "Vault Verified" else "19 Targets • Zero GMS",
                accent = CadenceEmerald,
            )
        }

        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "Active profile: ${detectedFormFactor.label} • NavigationRail >= 600dp • Alt+1..4 shortcuts • Zero Google Play Services.",
            style = MaterialTheme.typography.bodySmall,
            color = CadenceOnSurfaceVariant,
        )
        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            CrossPlatformTargetCatalog.families.forEach { family ->
                val sel = family == selectedFamily
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (sel) CadenceSelectedTint else CadenceSurfaceRecessed)
                        .border(1.dp, if (sel) CadencePrimary else CadenceCardBorder, RoundedCornerShape(8.dp))
                        .clickable {
                            haptics.keyTap()
                            selectedFamily = family
                        }
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                ) {
                    Text(
                        text = family,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = if (sel) FontWeight.Bold else FontWeight.Medium),
                        color = if (sel) CadencePrimary else CadenceOnSurface,
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(CadenceSurfaceFloating)
                .border(1.dp, CadenceCardBorder, RoundedCornerShape(10.dp))
                .padding(10.dp),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Devices, contentDescription = null, modifier = Modifier.size(16.dp), tint = CadencePrimary)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Supported Targets (${visibleTargets.size})",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = CadenceOnSurface,
                        )
                    }
                    Text(
                        text = "MTM_SNIPPET_VAULT_V1",
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace, fontSize = 10.sp),
                        color = CadenceSecondary,
                    )
                }

                visibleTargets.take(5).forEach { target ->
                    Text(
                        text = "• ${target.displayName} — ${target.audioBackend} / ${target.packagingFormat}",
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                        color = CadenceOnSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                if (visibleTargets.size > 5) {
                    Text(
                        text = "+ ${visibleTargets.size - 5} more targets (filter by family above)",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp),
                        color = CadenceSecondary,
                    )
                }

                if (vaultRootHex.isNotEmpty()) {
                    Text(
                        text = "Vault Root (${activeSnippets.size}): ${vaultRootHex.take(16)}…${vaultRootHex.takeLast(12)}",
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace, fontSize = 10.5.sp),
                        color = CadencePrimary,
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Button(
                onClick = {
                    haptics.keyTap()
                    val ok = UniversalSnippetVaultCodec.runInMemorySelfTest()
                    vaultVerified = ok
                    isErrorStatus = !ok
                    statusText = if (ok) {
                        "Verified MTM_SNIPPET_VAULT_V1 cross-OS Merkle roundtrip, 1-bit tamper rejection & PII block."
                    } else {
                        "Cross-OS Vault self-test failed."
                    }
                    scope.launch {
                        onRecordAuditEvent("CROSS_OS_VAULT", "Universal Snippet Vault self-test: passed=$ok")
                    }
                },
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(containerColor = CadencePrimary, contentColor = CadenceOnPrimary),
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
            ) {
                Icon(Icons.Filled.VerifiedUser, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Verify Vault", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), maxLines = 1, overflow = TextOverflow.Ellipsis)
            }

            OutlinedButton(
                onClick = {
                    haptics.keyTap()
                    exportVaultLauncher?.launch("universal_snippet_vault.json")
                },
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
            ) {
                Icon(Icons.Filled.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Export Vault .json", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        OutlinedButton(
            onClick = {
                haptics.keyTap()
                importVaultLauncher?.launch(arrayOf("application/json", "text/plain"))
            },
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
        ) {
            Icon(Icons.Filled.UploadFile, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "Import Vault .json",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            )
        }

        Spacer(modifier = Modifier.height(6.dp))

        OutlinedButton(
            onClick = {
                haptics.keyTap()
                val nextMode = if (selectedThemeMode == AppThemeMode.EInkPaper) {
                    AppThemeMode.MidnightDark
                } else {
                    AppThemeMode.EInkPaper
                }
                onSelectThemeMode(nextMode)
                isErrorStatus = false
                statusText = "Switched display profile to ${nextMode.label} (${nextMode.subtitle})."
            },
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
        ) {
            Text(
                text = if (selectedThemeMode == AppThemeMode.EInkPaper) "Restore Midnight Dark" else "Switch E-Ink Mode",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            )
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
