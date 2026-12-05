package au.curatedtech.musictheorymaster.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import au.curatedtech.musictheorymaster.model.SchoolBandTransposerEngine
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

@Composable
fun SchoolBandTransposerCard(
    modifier: Modifier = Modifier,
    onPlayCadence: (List<List<Int>>) -> Unit = {},
) {
    val haptics = rememberCadenceHaptics()
    val concertChoices = remember { listOf(10 to "Concert Bb", 3 to "Concert Eb", 5 to "Concert F", 0 to "Concert C") }
    var selectedPc by remember { mutableIntStateOf(10) }
    val sheet = remember(selectedPc) { SchoolBandTransposerEngine.buildEnsembleSheet(concertPitchClass = selectedPc) }
    var statusText by remember {
        mutableStateOf("Youth concert band part transposer • Bb Clarinet / Eb Alto Sax / F Horn range-checked")
    }

    CadenceCard(
        modifier = modifier,
        borderColor = CadencePrimary.copy(alpha = 0.28f),
    ) {
        Text(
            text = "SCHOOL BAND • WIND & BRASS TRANSPOSER",
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = CadenceSecondary,
        )
        Text(
            text = "School Band Part-Swapper",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = CadenceOnSurface,
        )
        Spacer(modifier = Modifier.height(6.dp))
        CadenceTagChip(text = sheet.parityToken, accent = CadenceEmerald)

        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            concertChoices.forEach { (pc, label) ->
                FilterChip(
                    selected = selectedPc == pc,
                    onClick = {
                        haptics.keyTap()
                        selectedPc = pc
                        statusText = "Swapped concert key to $label across Flute, Bb Clarinet, Eb Alto Sax, and F Horn"
                    },
                    label = { Text(label, style = MaterialTheme.typography.labelSmall) },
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
                text = sheet.parts.joinToString(" • ") { "${it.instrument.shortCode}: ${it.writtenKeyLabel}" },
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = CadenceSecondary,
            )
            Text(
                text = "Student Ranges OK: ${sheet.parts.count { it.inStudentRange }}/${sheet.parts.size} parts (Concert ${sheet.concertKeyLabel})",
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
        Button(
            onClick = {
                haptics.confirm()
                val rootMidi = 58 + ((selectedPc - 10 + 12) % 12)
                statusText = "Auditioned Concert ${sheet.concertKeyLabel} ensemble (Clarinet=${sheet.parts[1].writtenKeyLabel}, Alto=${sheet.parts[2].writtenKeyLabel}, Horn=${sheet.parts[3].writtenKeyLabel})"
                onPlayCadence(listOf(listOf(rootMidi, rootMidi + 4, rootMidi + 7), listOf(rootMidi + 5, rootMidi + 9, rootMidi + 12), listOf(rootMidi + 7, rootMidi + 11, rootMidi + 14), listOf(rootMidi, rootMidi + 4, rootMidi + 7, rootMidi + 12)))
            },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(10.dp),
            colors = ButtonDefaults.buttonColors(containerColor = CadencePrimary, contentColor = CadenceOnPrimary),
            contentPadding = PaddingValues(vertical = 8.dp),
        ) {
            Icon(imageVector = Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("Play Concert ${sheet.concertKeyLabel} Ensemble", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold))
        }
    }
}
