package au.curatedtech.musictheorymaster.ui.screens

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
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import au.curatedtech.musictheorymaster.model.SwitchAccessStepScanEngine
import au.curatedtech.musictheorymaster.model.SwitchScanEvent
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
import kotlin.math.pow

@Composable
fun SwitchAccessStepScanCard(
    modifier: Modifier = Modifier,
    onPlayFrequencies: (List<Double>, Boolean) -> Unit = { _, _ -> },
) {
    val haptics = rememberCadenceHaptics()
    var scanState by remember { mutableStateOf(SwitchAccessStepScanEngine.createState()) }
    var virtualClockMs by remember { mutableLongStateOf(0L) }
    var statusText by remember {
        mutableStateOf("WCAG 2.2 AA 2-Switch step scanner • 1200ms step cadence • 250ms tremor debounce • >=48dp targets")
    }
    val parity = remember(scanState) { SwitchAccessStepScanEngine.parityToken(scanState) }

    CadenceCard(
        modifier = modifier,
        borderColor = CadencePrimary.copy(alpha = 0.28f),
    ) {
        Text(
            text = "WCAG 2.2 AA • MOTOR SWITCH ACCESS",
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = CadenceSecondary,
        )
        Text(
            text = "Switch-Access Step Scanner",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = CadenceOnSurface,
        )
        Spacer(modifier = Modifier.height(6.dp))
        CadenceTagChip(text = parity, accent = CadenceEmerald)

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
            val focusedLabel = scanState.items[scanState.focusedIndex]
            val selectedLabel = scanState.selectedIndex?.let { scanState.items[it] } ?: "None"
            Text(
                text = "Focus: [$focusedLabel] • Selected: $selectedLabel • Debounce: ${scanState.debounceMs}ms",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = CadenceSecondary,
            )
            Text(
                text = "Targets: ${scanState.items.joinToString(" | ")} (min ${scanState.minTargetDp}dp)",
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
                    virtualClockMs += scanState.scanIntervalMs.toLong()
                    scanState = SwitchAccessStepScanEngine.handleEvent(scanState, SwitchScanEvent.NEXT_ITEM, virtualClockMs)
                    val item = scanState.items[scanState.focusedIndex]
                    statusText = "Switch 1 stepped focus to $item (${scanState.debounceMs}ms tremor guard active)"
                    val midi = 60 + scanState.focusedIndex * 2
                    onPlayFrequencies(listOf(440.0 * 2.0.pow((midi - 69) / 12.0)), true)
                },
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(containerColor = CadencePrimary, contentColor = CadenceOnPrimary),
                contentPadding = PaddingValues(vertical = 8.dp),
            ) {
                Icon(imageVector = Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Advance 1200ms Step Scan", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold))
            }
            OutlinedButton(
                onClick = {
                    haptics.keyTap()
                    virtualClockMs += scanState.debounceMs.toLong() + 50L
                    scanState = SwitchAccessStepScanEngine.handleEvent(scanState, SwitchScanEvent.SELECT_ITEM, virtualClockMs)
                    val chosen = scanState.selectedIndex?.let { scanState.items[it] } ?: "None"
                    statusText = "Switch 2 confirmed selection: $chosen"
                },
                shape = RoundedCornerShape(10.dp),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
            ) {
                Text("Select Focused", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold))
            }
        }
    }
}
