package au.curatedtech.musictheorymaster.ui.screens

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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import au.curatedtech.musictheorymaster.model.FakebookCompingStyle
import au.curatedtech.musictheorymaster.model.FunctionFakebookEngine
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
import au.curatedtech.musictheorymaster.ui.theme.CadenceSurfaceFloating
import au.curatedtech.musictheorymaster.ui.theme.CadenceSurfaceRecessed

@Composable
fun FunctionFakebookCard(
    modifier: Modifier = Modifier,
    onPlayCadence: (List<List<Int>>) -> Unit = {},
) {
    val haptics = rememberCadenceHaptics()
    val charts = remember { FunctionFakebookEngine.charts }
    var chartIdx by remember { mutableIntStateOf(0) }
    var keyPc by remember { mutableIntStateOf(charts.first().defaultKeyPc) }
    var compStyle by remember { mutableStateOf(FakebookCompingStyle.SwingJazz) }

    val activeChart = charts[chartIdx.coerceIn(0, charts.lastIndex)]
    val brackets = remember(activeChart) { FunctionFakebookEngine.detectTwoFiveBrackets(activeChart.bars) }
    val keyButtons = listOf(0 to "FB Key C", 5 to "FB Key F", 7 to "FB Key G", 10 to "FB Key B♭")

    CadenceCard(
        modifier = modifier,
        borderColor = CadenceSecondary.copy(alpha = 0.28f),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "FUNCTION-AWARE CHART & RHYTHM PLAYER",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = CadenceSecondary,
                )
                Text(
                    text = "Function-Aware Fakebook",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = CadenceOnSurface,
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            CadenceTagChip(text = "${brackets.size} ii–V Brackets", accent = CadencePrimary)
        }

        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            charts.forEachIndexed { idx, c ->
                val sel = idx == chartIdx
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (sel) CadenceSelectedTint else CadenceSurfaceRecessed)
                        .border(1.dp, if (sel) CadencePrimary else CadenceCardBorder, RoundedCornerShape(8.dp))
                        .clickable {
                            haptics.keyTap()
                            chartIdx = idx
                            keyPc = c.defaultKeyPc
                        }
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                ) {
                    Text(
                        text = c.title,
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
            keyButtons.forEach { (pc, label) ->
                val sel = pc == keyPc
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (sel) CadenceSelectedTint else CadenceSurfaceFloating)
                        .border(1.dp, if (sel) CadenceSecondary else CadenceCardBorder, RoundedCornerShape(8.dp))
                        .clickable {
                            haptics.keyTap()
                            keyPc = pc
                        }
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                ) {
                    Text(
                        text = label,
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
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            activeChart.bars.take(4).forEach { bar ->
                val symbol = FunctionFakebookEngine.transposeBarSymbol(bar, keyPc, preferFlats = keyPc in setOf(5, 10))
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(CadenceSurfaceFloating)
                        .border(1.dp, CadenceCardBorder, RoundedCornerShape(8.dp))
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = symbol,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = CadencePrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = bar.romanLabel,
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                            color = CadenceOnSurfaceVariant,
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            FakebookCompingStyle.entries.forEach { style ->
                val sel = style == compStyle
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (sel) CadenceSelectedTint else CadenceSurfaceRecessed)
                        .border(1.dp, if (sel) CadencePrimary else CadenceCardBorder, RoundedCornerShape(8.dp))
                        .clickable {
                            haptics.keyTap()
                            compStyle = style
                        }
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = style.label,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, fontSize = 11.sp),
                        color = if (sel) CadencePrimary else CadenceOnSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }

        if (brackets.isNotEmpty()) {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Overlay: Bars ${brackets.first().startBar}–${brackets.first().endBar} (${brackets.first().label})",
                style = MaterialTheme.typography.labelSmall,
                color = CadenceSecondary,
            )
        }

        Spacer(modifier = Modifier.height(8.dp))
        Button(
            onClick = {
                haptics.keyTap()
                onPlayCadence(FunctionFakebookEngine.buildCompingMidiSequence(activeChart, keyPc, compStyle))
            },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = CadencePrimary, contentColor = CadenceOnPrimary),
            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
        ) {
            Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("Audition Fakebook", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold))
        }
    }
}
