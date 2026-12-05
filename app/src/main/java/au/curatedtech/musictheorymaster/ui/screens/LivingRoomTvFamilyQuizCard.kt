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
import androidx.compose.runtime.mutableIntStateOf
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
import au.curatedtech.musictheorymaster.model.LivingRoomTvFamilyQuizEngine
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
fun LivingRoomTvFamilyQuizCard(
    modifier: Modifier = Modifier,
    onPlayEarSequence: (List<List<Int>>, Int) -> Unit = { _, _ -> },
) {
    val context = LocalContext.current
    val haptics = rememberCadenceHaptics()
    val scope = rememberCoroutineScope()
    val isInspection = LocalInspectionMode.current
    val hasRegistryOwner = LocalActivityResultRegistryOwner.current != null

    val profile = remember { LivingRoomTvFamilyQuizEngine.buildLivingRoomQuiz().getOrThrow() }
    var activeTurn by remember { mutableIntStateOf(0) }
    var statusText by remember {
        mutableStateOf("10-ft Google TV D-Pad (32sp+ / 48dp focus) • ParkedOnly automotive guard • Zero child PII")
    }

    val exportLauncher = if (!isInspection && hasRegistryOwner) {
        rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("image/svg+xml")) { uri ->
            if (uri != null) {
                scope.launch {
                    val msg = withContext(Dispatchers.IO) {
                        runCatching {
                            context.contentResolver.openOutputStream(uri)?.use {
                                it.write(profile.certificateSvg.toByteArray(Charsets.UTF_8))
                            }
                            "Exported Zero-PII Family Certificate (.svg)"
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
            text = "GOOGLE TV 10-FT • ZERO-PII AVATARS",
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = CadenceSecondary,
        )
        Text(
            text = "Living-Room TV Family Quiz",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = CadenceOnSurface,
        )
        Spacer(modifier = Modifier.height(6.dp))
        CadenceTagChip(text = profile.parityToken, accent = CadenceEmerald)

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
            val currentAvatar = profile.wildlifeAvatars[activeTurn % profile.wildlifeAvatars.size]
            Text(
                text = "Active Turn: $currentAvatar Team • Avatars: ${profile.wildlifeAvatars.joinToString(" • ")}",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = CadenceSecondary,
            )
            Text(
                text = "D-Pad Targets: ${profile.dpadTargets} • Title >= ${profile.minTitleSp}sp • Focus >= ${profile.minFocusTargetDp}dp (${profile.automotivePolicy})",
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
                    activeTurn = (activeTurn + 1) % profile.wildlifeAvatars.size
                    val nextAvatar = profile.wildlifeAvatars[activeTurn]
                    statusText = "Cooperative turn passed to $nextAvatar Team (zero names or accounts stored)"
                    onPlayEarSequence(listOf(listOf(60), listOf(64), listOf(67), listOf(72)), 240)
                },
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(containerColor = CadencePrimary, contentColor = CadenceOnPrimary),
                contentPadding = PaddingValues(vertical = 8.dp),
            ) {
                Icon(imageVector = Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Start Koala-Platypus Turn", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold))
            }
            OutlinedButton(
                onClick = {
                    haptics.keyTap()
                    exportLauncher?.launch("family_music_certificate.svg")
                },
                shape = RoundedCornerShape(10.dp),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
            ) {
                Text("Export Badge .svg", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold))
            }
        }
    }
}
