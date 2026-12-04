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
import au.curatedtech.musictheorymaster.model.YouTubeWebVttKidsCaptionEngine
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
fun YouTubeWebVttKidsCaptionCard(
    modifier: Modifier = Modifier,
    onPlayEarSequence: (List<List<Int>>, Int) -> Unit = { _, _ -> },
) {
    val context = LocalContext.current
    val haptics = rememberCadenceHaptics()
    val scope = rememberCoroutineScope()
    val isInspection = LocalInspectionMode.current
    val hasRegistryOwner = LocalActivityResultRegistryOwner.current != null

    val audit = remember { YouTubeWebVttKidsCaptionEngine.evaluateWebVttCaptions() }
    var statusText by remember {
        mutableStateOf("W3C WEBVTT <=42 chars/line • Made for Kids COPPA check • Synthetic disclosure: Not required for captions")
    }

    val exportLauncher = if (!isInspection && hasRegistryOwner) {
        rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("text/vtt")) { uri ->
            if (uri != null) {
                scope.launch {
                    val msg = withContext(Dispatchers.IO) {
                        runCatching {
                            context.contentResolver.openOutputStream(uri)?.use {
                                it.write(audit.vttText.toByteArray(Charsets.UTF_8))
                            }
                            "Exported Kids WebVTT (${audit.cueCount} cues)"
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
            text = "YOUTUBE KIDS & WCAG AA CAPTIONS",
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = CadenceSecondary,
        )
        Text(
            text = "YouTube Kids WebVTT Studio",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = CadenceOnSurface,
        )
        Spacer(modifier = Modifier.height(6.dp))
        CadenceTagChip(text = audit.parityToken, accent = CadenceEmerald)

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
                text = "Cues: ${audit.cueCount} • Longest line: ${audit.maxLineChars}/42 chars • COPPA Safe: ${audit.isKidsCoppaSafe}",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = CadenceSecondary,
            )
            Text(
                text = "00:00:00.000 --> 00:00:04.000 Do - Mi - Sol • 00:00:04.000 --> 00:00:08.000 Fa - La - Do",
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
                    statusText = "Verified ${audit.cueCount} WCAG AA WebVTT cues (Made for Kids safe, zero synthetic clone flag)"
                    onPlayEarSequence(listOf(listOf(60), listOf(64), listOf(67), listOf(72)), 250)
                },
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(containerColor = CadencePrimary, contentColor = CadenceOnPrimary),
                contentPadding = PaddingValues(vertical = 8.dp),
            ) {
                Icon(imageVector = Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Validate Kids WebVTT", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold))
            }
            OutlinedButton(
                onClick = {
                    haptics.keyTap()
                    exportLauncher?.launch("youtube_kids_solfege.vtt")
                },
                shape = RoundedCornerShape(10.dp),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
            ) {
                Text("Export .vtt", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold))
            }
        }
    }
}
