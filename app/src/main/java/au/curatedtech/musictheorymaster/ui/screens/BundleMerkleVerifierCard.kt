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
import androidx.compose.material.icons.filled.AccountTree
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
import androidx.compose.runtime.mutableIntStateOf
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
import au.curatedtech.musictheorymaster.data.BundleLeafItem
import au.curatedtech.musictheorymaster.data.BundleMerkleVerifierEngine
import au.curatedtech.musictheorymaster.data.MerkleBuildResult
import au.curatedtech.musictheorymaster.data.MerkleDemoBundlePreset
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
fun BundleMerkleVerifierCard(
    onRecordAuditEvent: suspend (String, String) -> Unit = { _, _ -> },
    modifier: Modifier = Modifier,
) {
    val haptics = rememberCadenceHaptics()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val isInspection = LocalInspectionMode.current
    val hasRegistryOwner = LocalActivityResultRegistryOwner.current != null

    var selectedPreset by remember { mutableStateOf(MerkleDemoBundlePreset.TheoryExamPack) }
    var customItems by remember { mutableStateOf<List<BundleLeafItem>>(emptyList()) }
    var selectedLeafIdx by remember { mutableIntStateOf(0) }
    var selfTestPassed by remember { mutableStateOf(false) }
    var statusText by remember { mutableStateOf<String?>(null) }
    var isErrorStatus by remember { mutableStateOf(false) }

    val activeItems = remember(selectedPreset, customItems) {
        BundleMerkleVerifierEngine.presetItems(selectedPreset) + customItems
    }
    val buildResult = remember(activeItems) {
        BundleMerkleVerifierEngine.buildManifest(activeItems)
    }
    val manifest = (buildResult as? MerkleBuildResult.Success)?.manifest

    val addFileLauncher = if (!isInspection && hasRegistryOwner) {
        rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
            if (uri != null) {
                scope.launch {
                    val outcome = withContext(Dispatchers.IO) {
                        runCatching {
                            val bytes = context.contentResolver.openInputStream(uri)?.use { stream ->
                                SafeScoreImporter.readBoundedBytes(stream).getOrThrow()
                            } ?: error("Unable to open local bundle item.")
                            bytes
                        }
                    }
                    if (outcome.isSuccess) {
                        val bytes = outcome.getOrThrow()
                        val idx = customItems.size + 1
                        val label = "local_item_${idx}.bin"
                        val candidate = customItems + BundleLeafItem(label, bytes)
                        val totalCount = BundleMerkleVerifierEngine.presetItems(selectedPreset).size + candidate.size
                        if (totalCount > BundleMerkleVerifierEngine.MAX_BUNDLE_ITEMS) {
                            bytes.fill(0)
                            isErrorStatus = true
                            statusText = "Tree capacity reached (max ${BundleMerkleVerifierEngine.MAX_BUNDLE_ITEMS} items)."
                        } else {
                            customItems = candidate
                            isErrorStatus = false
                            statusText = "Added '$label' (${bytes.size} B) and recomputed Merkle root."
                            onRecordAuditEvent("MERKLE_ADD", "Added $label to MTM_MERKLE_V1 manifest")
                        }
                    } else {
                        isErrorStatus = true
                        statusText = outcome.exceptionOrNull()?.message ?: "File read failed."
                    }
                }
            }
        }
    } else {
        null
    }

    val exportJsonLauncher = if (!isInspection && hasRegistryOwner) {
        rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
            if (uri != null && manifest != null) {
                val snapJson = manifest.canonicalJson
                val snapRoot = manifest.rootHashHex.take(12)
                scope.launch {
                    val outcome = withContext(Dispatchers.IO) {
                        runCatching {
                            context.contentResolver.openOutputStream(uri)?.use { out ->
                                out.write(snapJson.toByteArray(Charsets.UTF_8))
                            } ?: error("Unable to write Merkle manifest .json.")
                            snapJson.length
                        }
                    }
                    isErrorStatus = outcome.isFailure
                    if (outcome.isSuccess) {
                        statusText = "Exported MTM_MERKLE_V1 manifest (root ${snapRoot}…, ${outcome.getOrThrow()} chars)."
                        onRecordAuditEvent("MERKLE_EXPORT", "Exported MTM_MERKLE_V1 JSON root $snapRoot")
                    } else {
                        statusText = outcome.exceptionOrNull()?.message ?: "Manifest export failed."
                    }
                }
            }
        }
    } else {
        null
    }

    CadenceCard(
        modifier = modifier,
        borderColor = if (selfTestPassed) CadenceEmerald.copy(alpha = 0.45f) else CadencePrimary.copy(alpha = 0.28f),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "MTM_MERKLE_V1 BUNDLE INTEGRITY TREE",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = CadencePrimary,
                )
                Text(
                    text = "Cryptographic Merkle-Tree Bundle Verifier",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = CadenceOnSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            CadenceTagChip(
                text = if (selfTestPassed) "Merkle Verified" else "SHA-256 Tree",
                accent = if (selfTestPassed) CadenceEmerald else CadenceAmberGold,
            )
        }

        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = selectedPreset.summary,
            style = MaterialTheme.typography.bodySmall,
            color = CadenceOnSurfaceVariant,
        )
        Spacer(modifier = Modifier.height(8.dp))

        // Preset selector row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            MerkleDemoBundlePreset.entries.forEach { preset ->
                val sel = preset == selectedPreset
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (sel) CadenceSelectedTint else CadenceSurfaceRecessed)
                        .border(1.dp, if (sel) CadencePrimary else CadenceCardBorder, RoundedCornerShape(8.dp))
                        .clickable {
                            haptics.keyTap()
                            BundleMerkleVerifierEngine.zeroPayloadBuffers(customItems)
                            customItems = emptyList()
                            selectedPreset = preset
                            selectedLeafIdx = 0
                            statusText = null
                        }
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                ) {
                    Text(
                        text = preset.shortLabel,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = if (sel) FontWeight.Bold else FontWeight.Medium),
                        color = if (sel) CadencePrimary else CadenceOnSurface,
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        if (manifest != null) {
            val safeIdx = selectedLeafIdx.coerceIn(0, manifest.leaves.lastIndex)
            val chosenLeaf = manifest.leaves[safeIdx]

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(CadenceSurfaceFloating)
                    .border(1.dp, CadenceCardBorder, RoundedCornerShape(10.dp))
                    .padding(10.dp),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.AccountTree, contentDescription = null, modifier = Modifier.size(16.dp), tint = CadencePrimary)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Leaves: ${manifest.itemCount} • Height: ${manifest.treeHeight}",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = CadenceOnSurface,
                            )
                        }
                        Text(
                            text = "0x00/0x01 Domain",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            color = CadenceSecondary,
                        )
                    }

                    Text(
                        text = "Root: ${manifest.rootHashHex.take(16)}…${manifest.rootHashHex.takeLast(12)}",
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace, fontSize = 11.sp),
                        color = CadencePrimary,
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        manifest.leaves.forEachIndexed { idx, leaf ->
                            val sel = idx == safeIdx
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(7.dp))
                                    .background(if (sel) CadenceSelectedTint else CadenceSurfaceRecessed)
                                    .border(1.dp, if (sel) CadenceSecondary else CadenceCardBorder, RoundedCornerShape(7.dp))
                                    .clickable {
                                        haptics.keyTap()
                                        selectedLeafIdx = idx
                                    }
                                    .padding(horizontal = 8.dp, vertical = 5.dp),
                            ) {
                                Text(
                                    text = "#${idx + 1} ${leaf.label}",
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp, fontWeight = if (sel) FontWeight.Bold else FontWeight.Normal),
                                    color = if (sel) CadenceSecondary else CadenceOnSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }

                    Text(
                        text = "Leaf #${chosenLeaf.index + 1} (${chosenLeaf.byteSize} B): ${chosenLeaf.leafHashHex.take(16)}… | Proof depth ${chosenLeaf.proof.size}",
                        style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace, fontSize = 10.5.sp),
                        color = CadenceOnSurfaceVariant,
                    )
                }
            }
        } else if (buildResult is MerkleBuildResult.Failure) {
            Text(
                text = buildResult.reason,
                style = MaterialTheme.typography.bodySmall,
                color = CadenceErrorVivid,
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Button(
                onClick = {
                    haptics.keyTap()
                    val outcome = BundleMerkleVerifierEngine.runInMemorySelfTest()
                    selfTestPassed = outcome.passed
                    isErrorStatus = !outcome.passed
                    statusText = outcome.detail
                    scope.launch {
                        onRecordAuditEvent(
                            "MERKLE_SELFTEST",
                            "MTM_MERKLE_V1 self-test: ${outcome.checksPassed}/${outcome.checksTotal} passed",
                        )
                    }
                },
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(containerColor = CadencePrimary, contentColor = CadenceOnPrimary),
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
            ) {
                Icon(Icons.Filled.VerifiedUser, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Run Merkle Self-Test", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), maxLines = 1, overflow = TextOverflow.Ellipsis)
            }

            OutlinedButton(
                onClick = {
                    haptics.keyTap()
                    if (manifest != null) {
                        val idx = selectedLeafIdx.coerceIn(0, manifest.leaves.lastIndex)
                        val entry = manifest.leaves[idx]
                        val leafItem = activeItems[idx]
                        val valid = BundleMerkleVerifierEngine.verifyInclusionProof(
                            label = leafItem.label,
                            payloadBytes = leafItem.payloadBytes,
                            proof = entry.proof,
                            expectedRootHex = manifest.rootHashHex,
                        )
                        isErrorStatus = !valid
                        statusText = if (valid) {
                            "Constant-time O(log N) proof verified for '${entry.label}' (${entry.proof.size} sibling steps)."
                        } else {
                            "Inclusion proof FAILED for '${entry.label}'!"
                        }
                    }
                },
                enabled = manifest != null,
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
            ) {
                Icon(Icons.Filled.Shield, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Verify Leaf Proof", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            OutlinedButton(
                onClick = {
                    haptics.keyTap()
                    BundleMerkleVerifierEngine.zeroPayloadBuffers(customItems)
                    customItems = emptyList()
                    selectedLeafIdx = 0
                    selfTestPassed = false
                    isErrorStatus = false
                    statusText = "Zeroed payload buffers and cleared custom bundle items."
                },
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
            ) {
                Icon(Icons.Filled.CleaningServices, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Clear Merkle Buffers", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), maxLines = 1, overflow = TextOverflow.Ellipsis)
            }

            OutlinedButton(
                onClick = {
                    haptics.keyTap()
                    exportJsonLauncher?.launch("bundle_merkle_manifest.json")
                },
                enabled = manifest != null,
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
            ) {
                Icon(Icons.Filled.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Export Merkle .json", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        OutlinedButton(
            onClick = {
                haptics.keyTap()
                addFileLauncher?.launch(arrayOf("*/*"))
            },
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
        ) {
            Icon(Icons.Filled.UploadFile, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("Add Local File to Tree", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold))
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
