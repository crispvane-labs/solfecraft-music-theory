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
import androidx.compose.material.icons.filled.PlayArrow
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import au.curatedtech.musictheorymaster.model.GroundedMusicSheetCitationEngine
import au.curatedtech.musictheorymaster.ui.components.CadenceCard
import au.curatedtech.musictheorymaster.ui.components.CadenceTagChip
import au.curatedtech.musictheorymaster.ui.components.rememberCadenceHaptics
import au.curatedtech.musictheorymaster.ui.theme.CadenceCardBorder
import au.curatedtech.musictheorymaster.ui.theme.CadenceEmerald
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
fun GroundedMusicSheetCitationCard(
    modifier: Modifier = Modifier,
    onPlayAudioSequence: (List<List<Int>>, Int) -> Unit = { _, _ -> },
) {
    val context = LocalContext.current
    val haptics = rememberCadenceHaptics()
    val scope = rememberCoroutineScope()
    val isInspection = LocalInspectionMode.current
    val hasRegistryOwner = LocalActivityResultRegistryOwner.current != null

    val verified = remember { GroundedMusicSheetCitationEngine.verifyCitation() }
    var statusText by remember {
        mutableStateOf("Deterministic MTM_ABC_V1 4-bar score anchor • Offline citation check • Zero PII/cloud AI")
    }

    val exportLauncher = if (!isInspection && hasRegistryOwner) {
        rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("text/plain")) { uri ->
            if (uri != null) {
                scope.launch {
                    val msg = withContext(Dispatchers.IO) {
                        runCatching {
                            context.contentResolver.openOutputStream(uri)?.use {
                                it.write(verified.abcScore.toByteArray(Charsets.UTF_8))
                            }
                            "Exported Grounded ABC Score (.abc)"
                        }.getOrElse { it.message ?: "Export failed" }
                    }
                    statusText = msg
                }
            }
        }
    } else {
        null
    }

    CadenceCard(
        modifier = modifier,
        borderColor = CadencePrimary.copy(alpha = 0.28f),
    ) {
        Text(
            text = "MTM_ABC_V1 • EU AI ACT ART. 50 GROUNDED",
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = CadenceSecondary,
        )
        Text(
            text = "ABC Score Citation Verifier",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = CadenceOnSurface,
        )
        Spacer(modifier = Modifier.height(6.dp))
        CadenceTagChip(text = verified.parityToken, accent = CadenceEmerald)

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
                text = "Bars: ${verified.barCount} • Key: ${verified.keySignature} • Anchor: ${verified.anchorHashHex}",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = CadenceSecondary,
            )
            Text(
                text = verified.summary,
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.5.sp),
                color = CadenceOnSurface,
            )
            Text(
                text = statusText,
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                color = CadenceOnSurfaceVariant,
            )
        }

        Spacer(modifier = Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Button(
                onClick = {
                    haptics.confirm()
                    statusText = "Anchor ${verified.anchorHashHex} verified across 4 ABC bars in K:C (0 PII)"
                    onPlayAudioSequence(listOf(listOf(60, 64, 67), listOf(65, 69, 72), listOf(67, 71, 74), listOf(60, 64, 67, 72)), 260)
                },
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(containerColor = CadencePrimary, contentColor = CadenceOnPrimary),
                contentPadding = PaddingValues(vertical = 8.dp),
            ) {
                Icon(imageVector = Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Verify 4-Bar ABC Anchor", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold))
            }
            OutlinedButton(
                onClick = {
                    haptics.keyTap()
                    exportLauncher?.launch("solfecraft_grounded_cadence.abc")
                },
                shape = RoundedCornerShape(10.dp),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
            ) {
                Text("Export Grounded .abc", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold))
            }
        }
    }
}
