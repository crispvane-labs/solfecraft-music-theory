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
import androidx.compose.foundation.layout.fillMaxSize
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
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import au.curatedtech.musictheorymaster.model.ModifiedStaveNotationEngine
import au.curatedtech.musictheorymaster.ui.components.CadenceCard
import au.curatedtech.musictheorymaster.ui.components.CadenceTagChip
import au.curatedtech.musictheorymaster.ui.components.rememberCadenceHaptics
import au.curatedtech.musictheorymaster.ui.theme.CadenceCardBorder
import au.curatedtech.musictheorymaster.ui.theme.CadenceOnPrimary
import au.curatedtech.musictheorymaster.ui.theme.CadenceOnSurface
import au.curatedtech.musictheorymaster.ui.theme.CadenceOnSurfaceVariant
import au.curatedtech.musictheorymaster.ui.theme.CadencePrimary
import au.curatedtech.musictheorymaster.ui.theme.CadenceSecondary
import au.curatedtech.musictheorymaster.ui.theme.CadenceSelectedTint
import au.curatedtech.musictheorymaster.ui.theme.CadenceStaveLine
import au.curatedtech.musictheorymaster.ui.theme.CadenceSurfaceContainerLowest
import au.curatedtech.musictheorymaster.ui.theme.CadenceSurfaceRecessed

@Composable
fun ModifiedStaveNotationCard(
    modifier: Modifier = Modifier,
    onPlayScaleFormula: (List<Int>) -> Unit = {},
) {
    val haptics = rememberCadenceHaptics()
    var scaleFactor by remember { mutableDoubleStateOf(1.5) }
    var boldStaves by remember { mutableStateOf(true) }

    val layout = remember(scaleFactor, boldStaves) {
        ModifiedStaveNotationEngine.computeReflowLayout(
            measureCount = 8,
            viewportDp = 360,
            scaleFactor = scaleFactor,
            staffThicknessDp = if (boldStaves) 3.2 else 2.0,
        )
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
                    text = "RNIB LOW-VISION VECTOR REFLOW",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = CadenceSecondary,
                )
                Text(
                    text = "Modified Stave Notation (MSN)",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = CadenceOnSurface,
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            CadenceTagChip(text = layout.summaryCode, accent = CadencePrimary)
        }

        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            listOf(1.0 to "Reflow 1.0x", 1.5 to "Reflow 1.5x", 2.0 to "Reflow 2.0x").forEach { (s, lbl) ->
                val sel = scaleFactor == s
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (sel) CadenceSelectedTint else CadenceSurfaceRecessed)
                        .border(1.dp, if (sel) CadencePrimary else CadenceCardBorder, RoundedCornerShape(8.dp))
                        .clickable {
                            haptics.keyTap()
                            scaleFactor = s
                        }
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                ) {
                    Text(
                        text = lbl,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = if (sel) FontWeight.Bold else FontWeight.Medium),
                        color = if (sel) CadencePrimary else CadenceOnSurface,
                    )
                }
            }
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(if (boldStaves) CadenceSelectedTint else CadenceSurfaceRecessed)
                    .border(1.dp, if (boldStaves) CadenceSecondary else CadenceCardBorder, RoundedCornerShape(8.dp))
                    .clickable {
                        haptics.keyTap()
                        boldStaves = !boldStaves
                    }
                    .padding(horizontal = 10.dp, vertical = 6.dp),
            ) {
                Text(
                    text = if (boldStaves) "Bold Lines 3.2dp" else "Thin Lines 2.0dp",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = if (boldStaves) CadenceSecondary else CadenceOnSurfaceVariant,
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
        val strokeColor = CadenceStaveLine
        val noteColor = CadencePrimary
        val stemColor = CadenceSecondary
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(112.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(CadenceSurfaceContainerLowest)
                .border(1.dp, CadenceCardBorder, RoundedCornerShape(10.dp))
                .semantics { contentDescription = "RNIB reflowed stave canvas ${layout.summaryCode}" }
                .padding(horizontal = 12.dp, vertical = 10.dp),
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val gap = (10f * layout.scaleFactor.toFloat()).dp.toPx() * 0.48f
                val topY = 14.dp.toPx()
                val strokePx = layout.staffThicknessDp.toFloat().dp.toPx()
                for (line in 0..4) {
                    val y = topY + line * gap
                    drawLine(strokeColor, Offset(0f, y), Offset(size.width, y), strokePx)
                }
                val visibleBars = layout.barsPerSystem.coerceIn(1, 4)
                val barSpan = size.width / visibleBars
                for (b in 1 until visibleBars) {
                    drawLine(strokeColor, Offset(barSpan * b, topY), Offset(barSpan * b, topY + gap * 4f), strokePx)
                }
                val noteRadiusX = layout.noteheadRadiusDp.toFloat().dp.toPx()
                val noteRadiusY = noteRadiusX * 0.72f
                for (n in 0 until (visibleBars * 2).coerceAtMost(8)) {
                    val cx = 24.dp.toPx() + (size.width - 48.dp.toPx()) * (n / ((visibleBars * 2 - 1).coerceAtLeast(1)).toFloat())
                    val cy = topY + gap * (3.5f - (n % 4) * 0.65f)
                    drawOval(
                        color = noteColor,
                        topLeft = Offset(cx - noteRadiusX, cy - noteRadiusY),
                        size = Size(noteRadiusX * 2f, noteRadiusY * 2f),
                    )
                    drawLine(stemColor, Offset(cx + noteRadiusX * 0.85f, cy), Offset(cx + noteRadiusX * 0.85f, cy - gap * 2.2f), strokePx)
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "Layout: ${layout.summaryCode} • Note Radius: ${"%.1f".format(layout.noteheadRadiusDp)}dp • Spacing: ${"%.2f".format(layout.wideSpacingRatio)}x",
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
            color = CadenceOnSurfaceVariant,
        )

        Spacer(modifier = Modifier.height(8.dp))
        Button(
            onClick = {
                haptics.keyTap()
                onPlayScaleFormula(ModifiedStaveNotationEngine.sampleMelodyMidis)
            },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(10.dp),
            colors = ButtonDefaults.buttonColors(containerColor = CadencePrimary, contentColor = CadenceOnPrimary),
            contentPadding = PaddingValues(vertical = 8.dp),
        ) {
            Icon(imageVector = Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("MSN Audition Melody", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold))
        }
    }
}
