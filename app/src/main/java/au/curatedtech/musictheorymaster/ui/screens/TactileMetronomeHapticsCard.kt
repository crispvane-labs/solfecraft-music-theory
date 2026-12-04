package au.curatedtech.musictheorymaster.ui.screens

import android.media.audiofx.HapticGenerator
import android.os.Build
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
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import au.curatedtech.musictheorymaster.model.TactileMetronomeHapticsEngine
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
import au.curatedtech.musictheorymaster.ui.theme.CadenceSelectedTint
import au.curatedtech.musictheorymaster.ui.theme.CadenceSurfaceRecessed

@Composable
fun TactileMetronomeHapticsCard(
    modifier: Modifier = Modifier,
) {
    val haptics = rememberCadenceHaptics()
    val hapticGenAvailable = remember {
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
            runCatching { HapticGenerator.isAvailable() }.getOrDefault(false)
    }

    var presetIdx by remember { mutableIntStateOf(0) }
    var silentMode by remember { mutableStateOf(true) }
    val schedule = remember(presetIdx, silentMode) {
        when (presetIdx) {
            1 -> TactileMetronomeHapticsEngine.buildPolyrhythmSchedule(4, 3, 12, silentMode)
            else -> TactileMetronomeHapticsEngine.buildPolyrhythmSchedule(3, 2, 6, silentMode)
        }
    }

    CadenceCard(
        modifier = modifier,
        borderColor = CadencePrimary.copy(alpha = 0.28f),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "PERMISSION-FREE PIXEL TACTILE METRONOME",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = CadenceSecondary,
                )
                Text(
                    text = "Silent Tactile Haptics Lab",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = CadenceOnSurface,
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            CadenceTagChip(text = schedule.parityToken, accent = CadenceEmerald)
        }

        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            listOf("3 against 2", "4 against 3").forEachIndexed { idx, label ->
                val sel = idx == presetIdx
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (sel) CadenceSelectedTint else CadenceSurfaceRecessed)
                        .border(1.dp, if (sel) CadencePrimary else CadenceCardBorder, RoundedCornerShape(8.dp))
                        .clickable {
                            haptics.subdivisionPulse()
                            presetIdx = idx
                        }
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = if (sel) FontWeight.Bold else FontWeight.Medium),
                        color = if (sel) CadencePrimary else CadenceOnSurface,
                    )
                }
            }
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(if (silentMode) CadenceSelectedTint else CadenceSurfaceRecessed)
                    .border(1.dp, if (silentMode) CadencePrimary else CadenceCardBorder, RoundedCornerShape(8.dp))
                    .clickable {
                        haptics.keyTap()
                        silentMode = !silentMode
                    }
                    .padding(horizontal = 10.dp, vertical = 6.dp),
            ) {
                Text(
                    text = if (silentMode) "Silent Click Off" else "Hybrid Click On",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = if (silentMode) CadencePrimary else CadenceOnSurface,
                )
            }
        }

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
                text = "Active Pulse Grid: ${schedule.activeStepIndices.joinToString(", ")} / ${schedule.cycleSteps} steps",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = CadenceSecondary,
            )
            Text(
                text = "HapticGenerator Hardware: ${if (hapticGenAvailable) "Available" else "Standard View Haptics Fallback"} • Pitch Lock: ${TactileMetronomeHapticsEngine.pitchLockCue(2)}",
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.5.sp),
                color = CadenceOnSurface,
            )
            Text(
                text = "Uses HapticFeedbackConstants (zero VIBRATE permission required)",
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                color = CadenceOnSurfaceVariant,
            )
        }

        Spacer(modifier = Modifier.height(10.dp))
        Button(
            onClick = {
                haptics.confirm()
                haptics.subdivisionPulse()
            },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(10.dp),
            colors = ButtonDefaults.buttonColors(containerColor = CadencePrimary, contentColor = CadenceOnPrimary),
            contentPadding = PaddingValues(vertical = 8.dp),
        ) {
            Icon(imageVector = Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("Pulse Tactile 3x2", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold))
        }
    }
}
