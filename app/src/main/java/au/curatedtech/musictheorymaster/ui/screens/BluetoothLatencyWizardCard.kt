package au.curatedtech.musictheorymaster.ui.screens

import android.media.AudioDeviceInfo
import android.media.AudioManager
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import au.curatedtech.musictheorymaster.model.AudioOutputRouteType
import au.curatedtech.musictheorymaster.model.BluetoothAudioLatencyEngine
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
fun BluetoothLatencyWizardCard(
    modifier: Modifier = Modifier,
    onPlayEarSequence: (List<List<Int>>, Int) -> Unit = { _, _ -> },
) {
    val context = LocalContext.current
    val haptics = rememberCadenceHaptics()
    val detectedRoute = remember(context) {
        runCatching {
            val mgr = context.getSystemService(AudioManager::class.java)
            val outs = mgr?.getDevices(AudioManager.GET_DEVICES_OUTPUTS).orEmpty()
            when {
                outs.any { it.type == AudioDeviceInfo.TYPE_BLUETOOTH_A2DP } -> AudioOutputRouteType.BLUETOOTH_A2DP
                outs.any { it.type == AudioDeviceInfo.TYPE_USB_DEVICE || it.type == AudioDeviceInfo.TYPE_USB_HEADSET } -> AudioOutputRouteType.USB_AUDIO
                outs.any { it.type == AudioDeviceInfo.TYPE_WIRED_HEADSET || it.type == AudioDeviceInfo.TYPE_WIRED_HEADPHONES } -> AudioOutputRouteType.WIRED_HEADSET
                else -> AudioOutputRouteType.BUILT_IN_SPEAKER
            }
        }.getOrDefault(AudioOutputRouteType.BUILT_IN_SPEAKER)
    }

    var selectedRoute by remember { mutableStateOf(AudioOutputRouteType.BLUETOOTH_A2DP) }
    var tapCount by remember { mutableIntStateOf(5) }
    val sampleTaps = remember(selectedRoute, tapCount) {
        when (selectedRoute) {
            AudioOutputRouteType.BLUETOOTH_A2DP -> listOf(142, 148, 145, 195, 110)
            AudioOutputRouteType.BLUETOOTH_LE_AUDIO -> listOf(52, 58, 55, 80, 35)
            AudioOutputRouteType.USB_AUDIO -> listOf(11, 13, 12, 22, 6)
            AudioOutputRouteType.WIRED_HEADSET -> listOf(7, 9, 8, 15, 4)
            AudioOutputRouteType.BUILT_IN_SPEAKER -> listOf(17, 19, 18, 28, 10)
        }
    }
    val calibration = remember(selectedRoute, sampleTaps) {
        BluetoothAudioLatencyEngine.calibrateRoute(selectedRoute, sampleTaps)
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
                    text = "READ-ONLY AUDIO ROUTE & OFFSET WIZARD",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = CadenceSecondary,
                )
                Text(
                    text = "Bluetooth Latency & Route Wizard",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = CadenceOnSurface,
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            CadenceTagChip(text = calibration.parityToken, accent = CadenceEmerald)
        }

        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            listOf(
                AudioOutputRouteType.BLUETOOTH_A2DP to "BT A2DP",
                AudioOutputRouteType.BLUETOOTH_LE_AUDIO to "BT LE",
                AudioOutputRouteType.USB_AUDIO to "USB-C DAC",
                AudioOutputRouteType.WIRED_HEADSET to "Wired Aux",
                AudioOutputRouteType.BUILT_IN_SPEAKER to "Speaker",
            ).forEach { (route, label) ->
                val sel = route == selectedRoute
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (sel) CadenceSelectedTint else CadenceSurfaceRecessed)
                        .border(1.dp, if (sel) CadencePrimary else CadenceCardBorder, RoundedCornerShape(8.dp))
                        .clickable {
                            haptics.keyTap()
                            selectedRoute = route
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
                text = calibration.statusBanner,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = CadenceSecondary,
            )
            Text(
                text = "Detected Device Route: ${detectedRoute.displayName} (Zero BT permissions)",
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.5.sp),
                color = CadenceOnSurface,
            )
            Text(
                text = "Trimmed ${calibration.trimmedSampleCount} core taps • Compensated 500ms -> ${BluetoothAudioLatencyEngine.compensateTapOnsetMs(500L, calibration.calibratedOffsetMs)}ms",
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                color = CadenceOnSurfaceVariant,
            )
        }

        Spacer(modifier = Modifier.height(10.dp))
        Button(
            onClick = {
                haptics.confirm()
                tapCount += 1
                onPlayEarSequence(listOf(listOf(72), listOf(67), listOf(67), listOf(67)), 320)
            },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(10.dp),
            colors = ButtonDefaults.buttonColors(containerColor = CadencePrimary, contentColor = CadenceOnPrimary),
            contentPadding = PaddingValues(vertical = 8.dp),
        ) {
            Icon(imageVector = Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("Run Tap Calibration", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold))
        }
    }
}
