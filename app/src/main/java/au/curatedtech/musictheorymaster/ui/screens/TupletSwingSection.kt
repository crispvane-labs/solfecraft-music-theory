package au.curatedtech.musictheorymaster.ui.screens

import android.os.SystemClock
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
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.outlined.TouchApp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import au.curatedtech.musictheorymaster.audio.ExpressiveNoteEvent
import au.curatedtech.musictheorymaster.model.SwingRatioPreset
import au.curatedtech.musictheorymaster.model.TupletPreset
import au.curatedtech.musictheorymaster.model.TupletSwingEngine
import au.curatedtech.musictheorymaster.ui.components.CadenceCard
import au.curatedtech.musictheorymaster.ui.components.CadenceTagChip
import au.curatedtech.musictheorymaster.ui.components.rememberCadenceHaptics
import au.curatedtech.musictheorymaster.ui.theme.CadenceAmberGold
import au.curatedtech.musictheorymaster.ui.theme.CadenceCardBorder
import au.curatedtech.musictheorymaster.ui.theme.CadenceEmerald
import au.curatedtech.musictheorymaster.ui.theme.CadenceErrorVivid
import au.curatedtech.musictheorymaster.ui.theme.CadenceOnPrimary
import au.curatedtech.musictheorymaster.ui.theme.CadenceOnSurface
import au.curatedtech.musictheorymaster.ui.theme.CadenceOnSurfaceVariant
import au.curatedtech.musictheorymaster.ui.theme.CadencePrimary
import au.curatedtech.musictheorymaster.ui.theme.CadenceSecondary
import au.curatedtech.musictheorymaster.ui.theme.CadenceSelectedTint
import au.curatedtech.musictheorymaster.ui.theme.CadenceSurfaceContainerLowest
import au.curatedtech.musictheorymaster.ui.theme.CadenceSurfaceFloating
import au.curatedtech.musictheorymaster.ui.theme.CadenceSurfaceRecessed
import kotlin.math.roundToInt
import kotlin.math.roundToLong

@Composable
fun TupletSwingSection(
    onPlayExpressiveDemo: (List<ExpressiveNoteEvent>) -> Unit = {},
    onPlaySuccessChime: () -> Unit = {},
    onPlayErrorTone: () -> Unit = {},
    onRecordXpBonus: (Int) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val haptics = rememberCadenceHaptics()
    var tupletMode by remember { mutableStateOf(false) }
    var bpm by remember { mutableIntStateOf(104) }
    var swingPercent by remember { mutableIntStateOf(67) }
    var tupletPreset by remember { mutableStateOf(TupletPreset.Quintuplet5In4) }

    val gridSteps = remember(tupletMode, bpm, swingPercent, tupletPreset) {
        if (tupletMode) {
            TupletSwingEngine.buildTupletGrid(bpm, tupletPreset)
        } else {
            TupletSwingEngine.buildSwingGrid(bpm, swingPercent, beats = 4)
        }
    }
    val beatMs = (60_000.0 / bpm.toDouble()).roundToLong()
    val cycleDurationMs = remember(tupletMode, beatMs, tupletPreset) {
        if (tupletMode) beatMs * tupletPreset.inBeats else beatMs * 4L
    }

    // Monotonic-clock tap accuracy drill state
    var tapTimestamps by remember(tupletMode, bpm, swingPercent, tupletPreset) { mutableStateOf<List<Long>>(emptyList()) }
    val tapOffsets = remember(tapTimestamps) {
        if (tapTimestamps.isEmpty()) emptyList() else tapTimestamps.map { it - tapTimestamps.first() }
    }
    val tapReport = remember(gridSteps, tapOffsets) {
        TupletSwingEngine.evaluateTaps(gridSteps.map { it.onsetMs }, tapOffsets)
    }

    var quizIdx by remember { mutableIntStateOf(0) }
    var selectedOpt by remember(quizIdx) { mutableStateOf<Int?>(null) }
    var verified by remember(quizIdx) { mutableStateOf<Boolean?>(null) }
    val activeQuiz = TupletSwingEngine.quizQuestions[quizIdx % TupletSwingEngine.quizQuestions.size]
    var rhythmSubTab by remember { mutableIntStateOf(0) }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            listOf("Tuplets & Swing", "Konnakol & Tihai").forEachIndexed { idx, label ->
                val selected = rhythmSubTab == idx
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (selected) CadenceSelectedTint else CadenceSurfaceFloating)
                        .border(1.dp, if (selected) CadencePrimary else CadenceCardBorder, RoundedCornerShape(10.dp))
                        .clickable {
                            haptics.keyTap()
                            rhythmSubTab = idx
                        }
                        .padding(horizontal = 8.dp, vertical = 9.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.5.sp, fontWeight = FontWeight.Bold),
                        color = if (selected) CadencePrimary else CadenceOnSurfaceVariant,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }

        if (rhythmSubTab == 1) {
            KonnakolTalaSection(
                onPlayExpressiveDemo = onPlayExpressiveDemo,
                onPlaySuccessChime = onPlaySuccessChime,
                onPlayErrorTone = onPlayErrorTone,
                onRecordXpBonus = onRecordXpBonus,
            )
            return@Column
        }

        CadenceCard(borderColor = CadenceEmerald.copy(alpha = 0.35f)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "TUPLET & MICRO-TIMING SWING LAB",
                        style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.8.sp, fontWeight = FontWeight.Bold),
                        color = CadenceSecondary,
                    )
                    Text(
                        text = "Odd Subdivisions & Swing Ratio Continuum",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = CadenceOnSurface,
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                CadenceTagChip(
                    text = if (tupletMode) tupletPreset.ratioLabel else "${swingPercent}% Swing",
                    accent = CadenceAmberGold,
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Mode toggle
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(false to "Swing Continuum", true to "Odd Tuplets").forEach { (isTup, label) ->
                    val sel = tupletMode == isTup
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (sel) CadenceSelectedTint else CadenceSurfaceRecessed)
                            .border(1.dp, if (sel) CadencePrimary else CadenceCardBorder, RoundedCornerShape(8.dp))
                            .clickable {
                                haptics.keyTap()
                                tupletMode = isTup
                            }
                            .padding(vertical = 7.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = if (sel) CadencePrimary else CadenceOnSurfaceVariant,
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Tempo stepper
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Tempo: $bpm BPM (${beatMs}ms/beat)",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = CadenceOnSurface,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(-8, -1, 1, 8).forEach { delta ->
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(CadenceSurfaceRecessed)
                                .border(1.dp, CadenceCardBorder, RoundedCornerShape(8.dp))
                                .clickable {
                                    haptics.keyTap()
                                    bpm = (bpm + delta).coerceIn(TupletSwingEngine.MIN_BPM, TupletSwingEngine.MAX_BPM)
                                }
                                .padding(horizontal = 9.dp, vertical = 5.dp),
                        ) {
                            Text(
                                text = if (delta > 0) "+$delta" else "$delta",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = CadenceSecondary,
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            if (!tupletMode) {
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    SwingRatioPreset.entries.forEach { preset ->
                        val sel = swingPercent == preset.percent
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (sel) CadenceSelectedTint else CadenceSurfaceRecessed)
                                .border(1.dp, if (sel) CadenceAmberGold else CadenceCardBorder, RoundedCornerShape(8.dp))
                                .clickable {
                                    haptics.keyTap()
                                    swingPercent = preset.percent
                                }
                                .padding(horizontal = 9.dp, vertical = 6.dp),
                        ) {
                            Text(
                                text = preset.label,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = if (sel) CadenceAmberGold else CadenceOnSurfaceVariant,
                                maxLines = 1,
                            )
                        }
                    }
                }
                Slider(
                    value = swingPercent.toFloat(),
                    onValueChange = { swingPercent = it.roundToInt().coerceIn(50, 75) },
                    valueRange = 50f..75f,
                    colors = SliderDefaults.colors(
                        thumbColor = CadenceAmberGold,
                        activeTrackColor = CadenceAmberGold,
                    ),
                )
                Text(
                    text = TupletSwingEngine.swingRatioSummary(bpm, swingPercent),
                    style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace, fontWeight = FontWeight.SemiBold),
                    color = CadenceEmerald,
                )
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    TupletPreset.entries.forEach { preset ->
                        val sel = tupletPreset == preset
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (sel) CadenceSelectedTint else CadenceSurfaceRecessed)
                                .border(1.dp, if (sel) CadenceEmerald else CadenceCardBorder, RoundedCornerShape(8.dp))
                                .clickable {
                                    haptics.keyTap()
                                    tupletPreset = preset
                                }
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                        ) {
                            Text(
                                text = preset.label,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = if (sel) CadenceEmerald else CadenceOnSurfaceVariant,
                                maxLines = 1,
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "${tupletPreset.description} · Span ${cycleDurationMs}ms (${tupletPreset.notes} steps)",
                    style = MaterialTheme.typography.bodySmall,
                    color = CadenceOnSurfaceVariant,
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Timeline Pulse Ruler Canvas (straight beat reference above + micro-timing onsets below)
            val baseCol = CadenceOnSurfaceVariant
            val accCol = CadenceAmberGold
            val subCol = CadenceSecondary
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(68.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(CadenceSurfaceContainerLowest)
                    .border(1.dp, CadenceCardBorder, RoundedCornerShape(10.dp)),
            ) {
                val padX = 16.dp.toPx()
                val usableW = size.width - padX * 2f
                val topY = 18.dp.toPx()
                val botY = size.height - 20.dp.toPx()

                // Straight beat reference lane
                drawLine(color = baseCol.copy(alpha = 0.35f), start = Offset(padX, topY), end = Offset(size.width - padX, topY), strokeWidth = 2.dp.toPx())
                val refBeats = if (tupletMode) tupletPreset.inBeats else 4
                for (b in 0..refBeats) {
                    val rx = padX + (b.toFloat() / refBeats.toFloat()) * usableW
                    drawLine(
                        color = baseCol.copy(alpha = 0.7f),
                        start = Offset(rx, topY - 7.dp.toPx()),
                        end = Offset(rx, topY + 7.dp.toPx()),
                        strokeWidth = 2.dp.toPx(),
                        cap = StrokeCap.Round,
                    )
                }

                // Micro-timing actual onset markers lane
                drawLine(color = subCol.copy(alpha = 0.35f), start = Offset(padX, botY), end = Offset(size.width - padX, botY), strokeWidth = 2.dp.toPx())
                gridSteps.forEach { st ->
                    val px = padX + st.normalizedPos * usableW
                    drawCircle(
                        color = if (st.isAccent) accCol else subCol,
                        radius = if (st.isAccent) 6.dp.toPx() else 4.5.dp.toPx(),
                        center = Offset(px, botY),
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Onsets (ms): ${gridSteps.joinToString(" · ") { "${it.onsetMs}" }}",
                style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace),
                color = CadenceOnSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )

            Spacer(modifier = Modifier.height(10.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = {
                        haptics.keyTap()
                        onPlayExpressiveDemo(TupletSwingEngine.toExpressiveEvents(gridSteps, cycleDurationMs))
                    },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(containerColor = CadencePrimary, contentColor = CadenceOnPrimary),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp),
                ) {
                    Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Hear Pattern", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), maxLines = 1)
                }
                OutlinedButton(
                    onClick = {
                        haptics.keyTap()
                        tapTimestamps = tapTimestamps + SystemClock.elapsedRealtime()
                    },
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp),
                ) {
                    Icon(Icons.Outlined.TouchApp, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Tap Beat (${tapTimestamps.size}/${gridSteps.size})", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = CadenceAmberGold, maxLines = 1)
                }
            }

            if (tapTimestamps.isNotEmpty()) {
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "${tapReport.accuracyPercent}% · ${tapReport.verdict}",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (tapReport.accuracyPercent >= 75) CadenceEmerald else CadenceAmberGold,
                        modifier = Modifier.weight(1f),
                    )
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = "Reset taps",
                        tint = CadenceOnSurfaceVariant,
                        modifier = Modifier
                            .size(20.dp)
                            .clickable {
                                haptics.keyTap()
                                tapTimestamps = emptyList()
                            },
                    )
                }
            }
        }

        // Quiz Card
        CadenceCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Micro-Timing & Tuplets Drill",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = CadenceOnSurface,
                )
                CadenceTagChip(
                    text = "Q${(quizIdx % TupletSwingEngine.quizQuestions.size) + 1}/${TupletSwingEngine.quizQuestions.size}",
                    accent = CadenceAmberGold,
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = activeQuiz.prompt, style = MaterialTheme.typography.bodyMedium, color = CadenceOnSurface)
            Spacer(modifier = Modifier.height(8.dp))
            activeQuiz.options.forEachIndexed { idx, opt ->
                val isSel = selectedOpt == idx
                val isCorrect = idx == activeQuiz.correctIndex
                val borderCol = when {
                    verified == true && isCorrect -> CadenceEmerald
                    verified != null && isSel && !isCorrect -> CadenceErrorVivid
                    isSel -> CadencePrimary
                    else -> CadenceCardBorder
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 3.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (isSel) CadenceSelectedTint else CadenceSurfaceFloating)
                        .border(1.dp, borderCol, RoundedCornerShape(10.dp))
                        .clickable {
                            haptics.keyTap()
                            selectedOpt = idx
                            val ok = idx == activeQuiz.correctIndex
                            verified = ok
                            if (ok) {
                                onPlaySuccessChime()
                                onRecordXpBonus(20)
                            } else {
                                onPlayErrorTone()
                            }
                        }
                        .padding(horizontal = 12.dp, vertical = 9.dp),
                ) {
                    Text(
                        text = opt,
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                        color = CadenceOnSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            if (verified != null) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = activeQuiz.explanation,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (verified == true) CadenceEmerald else CadenceAmberGold,
                )
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedButton(
                    onClick = {
                        haptics.keyTap()
                        quizIdx += 1
                    },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text("Next Timing Question", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold))
                }
            }
        }
    }
}
