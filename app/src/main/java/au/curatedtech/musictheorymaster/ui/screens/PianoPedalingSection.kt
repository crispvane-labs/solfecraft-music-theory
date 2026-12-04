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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import au.curatedtech.musictheorymaster.model.PedalHarmonicScenario
import au.curatedtech.musictheorymaster.model.PianoPedalTechnique
import au.curatedtech.musictheorymaster.model.PianoPedalingEngine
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

@Composable
fun PianoPedalingSection(
    onPlayProgression: (List<List<Int>>) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val haptics = rememberCadenceHaptics()
    var technique by remember { mutableStateOf(PianoPedalTechnique.SyncopatedLegato) }
    var scenario by remember { mutableStateOf(PedalHarmonicScenario.DiatonicItoV) }

    var quizIdx by remember { mutableIntStateOf(0) }
    var selectedOpt by remember(quizIdx) { mutableStateOf<Int?>(null) }
    var quizVerified by remember(quizIdx) { mutableStateOf<Boolean?>(null) }
    val activeQuiz = PianoPedalingEngine.quizQuestions[quizIdx % PianoPedalingEngine.quizQuestions.size]

    val audit = remember(technique, scenario) {
        PianoPedalingEngine.analyze(technique, scenario)
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = technique.label,
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                color = CadenceOnSurface,
                modifier = Modifier.weight(1f),
            )
            Spacer(modifier = Modifier.width(6.dp))
            CadenceTagChip(
                text = audit.clarityBadge,
                accent = if (audit.semitoneClashCount == 0) CadenceEmerald else if (audit.semitoneClashCount <= 2) CadenceAmberGold else CadenceErrorVivid,
            )
        }

        // Technique chips
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            PianoPedalTechnique.entries.forEach { item ->
                val sel = item == technique
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(if (sel) CadenceSelectedTint else CadenceSurfaceFloating)
                        .border(1.dp, if (sel) CadencePrimary else CadenceCardBorder, CircleShape)
                        .clickable {
                            haptics.keyTap()
                            technique = item
                        }
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                ) {
                    Text(item.shortLabel, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = if (sel) CadencePrimary else CadenceOnSurfaceVariant, maxLines = 1)
                }
            }
        }

        // Scenario chips
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            PedalHarmonicScenario.entries.forEach { scen ->
                val sel = scen == scenario
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (sel) CadenceSelectedTint else CadenceSurfaceRecessed)
                        .border(1.dp, if (sel) CadenceAmberGold else CadenceCardBorder, RoundedCornerShape(8.dp))
                        .clickable {
                            haptics.keyTap()
                            scenario = scen
                        }
                        .padding(horizontal = 9.dp, vertical = 6.dp),
                ) {
                    Text(scen.shortLabel, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = if (sel) CadenceAmberGold else CadenceOnSurfaceVariant, maxLines = 1)
                }
            }
        }

        // Pedal Depth & Attack Timeline Canvas
        PedalTimelineCanvas(profilePoints = technique.profilePoints)

        // Diagnostic explanation box
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(9.dp))
                .background(CadenceSurfaceRecessed)
                .border(1.dp, CadenceCardBorder, RoundedCornerShape(9.dp))
                .padding(9.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                text = audit.diagnosticSummary,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                color = if (audit.semitoneClashCount == 0) CadenceEmerald else CadenceAmberGold,
            )
            Text(
                text = technique.description,
                style = MaterialTheme.typography.bodySmall,
                color = CadenceOnSurfaceVariant,
            )
        }

        // Play Clean vs Blurred comparison buttons (unique Tools labels!)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Button(
                onClick = {
                    haptics.confirm()
                    onPlayProgression(PianoPedalingEngine.buildCleanDemoChords(scenario))
                },
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(10.dp),
                contentPadding = PaddingValues(horizontal = 6.dp, vertical = 9.dp),
                colors = ButtonDefaults.buttonColors(containerColor = CadencePrimary, contentColor = CadenceOnPrimary),
            ) {
                Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(15.dp))
                Spacer(modifier = Modifier.width(3.dp))
                Text("Hear Clean Pedal", style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp, fontWeight = FontWeight.Bold), maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis)
            }
            OutlinedButton(
                onClick = {
                    haptics.keyTap()
                    onPlayProgression(PianoPedalingEngine.buildBlurredDemoChords(scenario))
                },
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(10.dp),
                contentPadding = PaddingValues(horizontal = 6.dp, vertical = 9.dp),
            ) {
                Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = null, modifier = Modifier.size(14.dp), tint = CadenceAmberGold)
                Spacer(modifier = Modifier.width(3.dp))
                Text("Hear Blurred Clash", style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp, fontWeight = FontWeight.Bold), color = CadenceAmberGold, maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis)
            }
        }

        // Inline Quiz
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(CadenceSurfaceFloating)
                .border(1.dp, CadenceCardBorder, RoundedCornerShape(10.dp))
                .padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("Piano Pedaling Drill", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = CadenceOnSurface)
                CadenceTagChip(text = "Q${(quizIdx % PianoPedalingEngine.quizQuestions.size) + 1}/${PianoPedalingEngine.quizQuestions.size}", accent = CadenceAmberGold)
            }
            Text(text = activeQuiz.prompt, style = MaterialTheme.typography.bodySmall, color = CadenceOnSurface)
            activeQuiz.options.forEachIndexed { idx, opt ->
                val isSel = selectedOpt == idx
                val isCorrect = idx == activeQuiz.correctIndex
                val borderCol = when {
                    quizVerified != null && isCorrect -> CadenceEmerald
                    quizVerified != null && isSel && !isCorrect -> CadenceErrorVivid
                    isSel -> CadencePrimary
                    else -> CadenceCardBorder
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (isSel) CadenceSelectedTint else CadenceSurfaceRecessed)
                        .border(1.dp, borderCol, RoundedCornerShape(8.dp))
                        .clickable(enabled = quizVerified == null) {
                            selectedOpt = idx
                            val ok = idx == activeQuiz.correctIndex
                            quizVerified = ok
                            if (ok) haptics.confirm() else haptics.reject()
                        }
                        .padding(horizontal = 10.dp, vertical = 7.dp),
                ) {
                    Text(text = opt, style = MaterialTheme.typography.bodySmall, color = CadenceOnSurface)
                }
            }
            if (quizVerified != null) {
                Text(text = activeQuiz.explanation, style = MaterialTheme.typography.bodySmall, color = if (quizVerified == true) CadenceEmerald else CadenceAmberGold)
                Button(
                    onClick = {
                        haptics.keyTap()
                        quizIdx = (quizIdx + 1) % PianoPedalingEngine.quizQuestions.size
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = CadenceSecondary, contentColor = CadenceOnPrimary),
                ) {
                    Text("Next Pedaling Question", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
                }
            }
        }
    }
}

@Composable
private fun PedalTimelineCanvas(
    profilePoints: List<Float>,
) {
    val lineCol = CadenceSecondary
    val attackCol = CadenceAmberGold
    val floorCol = CadenceOnSurfaceVariant

    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(64.dp)
            .clip(RoundedCornerShape(9.dp))
            .background(CadenceSurfaceContainerLowest)
            .border(1.dp, CadenceCardBorder, RoundedCornerShape(9.dp)),
    ) {
        val leftM = 14.dp.toPx()
        val rightM = 14.dp.toPx()
        val topM = 10.dp.toPx()
        val botM = size.height - 10.dp.toPx()
        val usableW = (size.width - leftM - rightM).coerceAtLeast(40f)
        val usableH = (botM - topM).coerceAtLeast(16f)

        // Attack vertical guide markers (steps 0, 3, 6, 9)
        listOf(0, 3, 6, 9).forEach { attackIdx ->
            val ax = leftM + usableW * (attackIdx.toFloat() / (profilePoints.size - 1).coerceAtLeast(1))
            drawLine(
                color = attackCol.copy(alpha = 0.45f),
                start = Offset(ax, topM),
                end = Offset(ax, botM),
                strokeWidth = 1.5.dp.toPx(),
            )
            drawCircle(color = attackCol, radius = 3.5.dp.toPx(), center = Offset(ax, topM + 2.dp.toPx()))
        }

        // Floor baseline
        drawLine(color = floorCol.copy(alpha = 0.25f), start = Offset(leftM, topM), end = Offset(leftM + usableW, topM), strokeWidth = 1.dp.toPx())

        if (profilePoints.size >= 2) {
            val path = Path()
            profilePoints.forEachIndexed { idx, depth ->
                val x = leftM + usableW * (idx.toFloat() / (profilePoints.size - 1).coerceAtLeast(1))
                val y = topM + usableH * depth.coerceIn(0f, 1f)
                if (idx == 0) path.moveTo(x, y) else path.lineTo(x, y)
            }
            drawPath(path, color = lineCol, style = Stroke(width = 2.4.dp.toPx()))
        }
    }
}
