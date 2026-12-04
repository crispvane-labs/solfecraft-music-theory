package au.curatedtech.musictheorymaster.ui.screens

import androidx.compose.foundation.Canvas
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
import androidx.compose.material3.Switch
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import au.curatedtech.musictheorymaster.model.ExtendedInstrumentKind
import au.curatedtech.musictheorymaster.model.MultiInstrumentFretboardEngine
import au.curatedtech.musictheorymaster.ui.components.CadenceCard
import au.curatedtech.musictheorymaster.ui.components.CadenceTagChip
import au.curatedtech.musictheorymaster.ui.components.rememberCadenceHaptics
import au.curatedtech.musictheorymaster.ui.theme.CadenceCanvasBase
import au.curatedtech.musictheorymaster.ui.theme.CadenceCardBorder
import au.curatedtech.musictheorymaster.ui.theme.CadenceOnPrimary
import au.curatedtech.musictheorymaster.ui.theme.CadenceOnSurface
import au.curatedtech.musictheorymaster.ui.theme.CadenceOnSurfaceVariant
import au.curatedtech.musictheorymaster.ui.theme.CadencePrimary
import au.curatedtech.musictheorymaster.ui.theme.CadenceSecondary
import au.curatedtech.musictheorymaster.ui.theme.CadenceSelectedTint
import au.curatedtech.musictheorymaster.ui.theme.CadenceSurfaceFloating
import au.curatedtech.musictheorymaster.ui.theme.CadenceSurfaceRecessed

@Composable
fun MultiInstrumentFretboardCard(
    modifier: Modifier = Modifier,
    onPlayChord: (List<Int>) -> Unit = {},
) {
    val haptics = rememberCadenceHaptics()
    var selectedInstrument by remember { mutableStateOf(ExtendedInstrumentKind.Guitar6) }
    var tuningIdx by remember { mutableIntStateOf(0) }
    var isLeftHanded by remember { mutableStateOf(false) }
    var rootPc by remember { mutableIntStateOf(2) } // D

    val matchingTunings = remember(selectedInstrument) {
        MultiInstrumentFretboardEngine.builtInTunings.filter { it.instrument == selectedInstrument }
    }
    val activeTuning = matchingTunings[tuningIdx.coerceIn(0, matchingTunings.lastIndex)]
    val positions = remember(activeTuning, rootPc, isLeftHanded) {
        MultiInstrumentFretboardEngine.mapPositions(
            tuning = activeTuning,
            rootPitchClass = rootPc,
            intervals = listOf(0, 2, 4, 7, 9),
            capoFret = 0,
            maxFret = 7,
            isLeftHanded = isLeftHanded,
        )
    }

    val canvasPrimary = CadencePrimary
    val canvasSecondary = CadenceSecondary
    val canvasBorder = CadenceCardBorder

    CadenceCard(
        modifier = modifier,
        borderColor = CadenceSecondary.copy(alpha = 0.30f),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "MULTI-INSTRUMENT & ALTERNATE-TUNING PARITY",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = CadenceSecondary,
                )
                Text(
                    text = "3–8 String & Left-Handed Fretboard",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = CadenceOnSurface,
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            CadenceTagChip(
                text = "${MultiInstrumentFretboardEngine.builtInTunings.size} Tunings",
                accent = CadencePrimary,
            )
        }

        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            ExtendedInstrumentKind.entries.forEach { kind ->
                val sel = kind == selectedInstrument
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (sel) CadenceSelectedTint else CadenceSurfaceRecessed)
                        .border(1.dp, if (sel) CadencePrimary else CadenceCardBorder, RoundedCornerShape(8.dp))
                        .clickable {
                            haptics.keyTap()
                            selectedInstrument = kind
                            tuningIdx = 0
                        }
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                ) {
                    Text(
                        text = kind.label,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = if (sel) FontWeight.Bold else FontWeight.Medium),
                        color = if (sel) CadencePrimary else CadenceOnSurface,
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            matchingTunings.forEachIndexed { idx, spec ->
                val sel = idx == tuningIdx.coerceIn(0, matchingTunings.lastIndex)
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (sel) CadenceSelectedTint else CadenceSurfaceFloating)
                        .border(1.dp, if (sel) CadenceSecondary else CadenceCardBorder, RoundedCornerShape(8.dp))
                        .clickable {
                            haptics.keyTap()
                            tuningIdx = idx
                        }
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                ) {
                    Text(
                        text = spec.name,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = if (sel) CadenceSecondary else CadenceOnSurface,
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(CadenceSurfaceRecessed)
                .border(1.dp, CadenceCardBorder, RoundedCornerShape(10.dp))
                .padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Left-Handed Mirror Mode",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = CadenceOnSurface,
                )
                Text(
                    text = "${activeTuning.stringLabels.joinToString("–")} • ${if (isLeftHanded) "Mirrored Nut Right" else "Standard Nut Left"}",
                    style = MaterialTheme.typography.bodySmall,
                    color = CadenceOnSurfaceVariant,
                )
            }
            Switch(
                checked = isLeftHanded,
                onCheckedChange = {
                    haptics.keyTap()
                    isLeftHanded = it
                },
                modifier = Modifier.semantics { contentDescription = "Toggle Left-Handed Mirror Mode" },
            )
        }

        Spacer(modifier = Modifier.height(8.dp))
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(110.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(CadenceCanvasBase)
                .border(1.dp, CadenceCardBorder, RoundedCornerShape(10.dp)),
        ) {
            val strings = activeTuning.openMidiHighToLow.size.coerceAtLeast(4)
            val cols = 8
            val colW = size.width / cols
            val rowH = size.height / (strings + 1)

            // Nut highlight flips side in left-handed mirror mode
            val nutX = if (isLeftHanded) size.width - colW * 0.5f else colW * 0.5f
            drawLine(canvasPrimary, Offset(nutX, rowH * 0.6f), Offset(nutX, size.height - rowH * 0.6f), strokeWidth = 4f)

            for (c in 1 until cols) {
                val x = c * colW
                drawLine(canvasBorder, Offset(x, rowH * 0.7f), Offset(x, size.height - rowH * 0.7f), strokeWidth = 1.5f)
            }
            for (s in 0 until strings) {
                val y = (s + 1) * rowH
                drawLine(canvasBorder, Offset(colW * 0.4f, y), Offset(size.width - colW * 0.4f, y), strokeWidth = 2f)
            }
            positions.forEach { pos ->
                val cx = (pos.displayColumn + 0.5f) * colW
                val cy = (pos.stringIndex + 1) * rowH
                val color = if (pos.isRoot) canvasPrimary else canvasSecondary
                drawCircle(color = color, radius = 6.5f, center = Offset(cx, cy))
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
        Button(
            onClick = {
                haptics.keyTap()
                onPlayChord(activeTuning.openMidiHighToLow.reversed())
            },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = CadencePrimary, contentColor = CadenceOnPrimary),
            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
        ) {
            Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("Audition Fretboard", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold))
        }
    }
}
