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
import au.curatedtech.musictheorymaster.audio.RoughnessAcousticsEngine
import au.curatedtech.musictheorymaster.audio.RoughnessCurvePoint
import au.curatedtech.musictheorymaster.audio.RoughnessTimbreProfile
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
import au.curatedtech.musictheorymaster.ui.theme.CadenceOutline
import au.curatedtech.musictheorymaster.ui.theme.CadencePrimary
import au.curatedtech.musictheorymaster.ui.theme.CadenceSecondary
import au.curatedtech.musictheorymaster.ui.theme.CadenceSelectedTint
import au.curatedtech.musictheorymaster.ui.theme.CadenceSurfaceFloating
import au.curatedtech.musictheorymaster.ui.theme.CadenceSurfaceRecessed

@Composable
fun RoughnessAcousticsSection(
    concertA4Hz: Int = 440,
    onPlayFrequencies: (List<Double>, Boolean) -> Unit = { _, _ -> },
    onPlaySuccessChime: () -> Unit = {},
    onPlayErrorTone: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val haptics = rememberCadenceHaptics()
    var profile by remember { mutableStateOf(RoughnessTimbreProfile.HarmonicStrings) }
    var cents by remember { mutableIntStateOf(700) }

    val baseHz = remember(concertA4Hz) { concertA4Hz * 0.5946035575 } // C4 relative to active A4 calibration
    val curve = remember(profile, baseHz) { RoughnessAcousticsEngine.computeCurve(profile, baseHz) }
    val inspection = remember(cents, profile, baseHz) { RoughnessAcousticsEngine.inspectInterval(cents, profile, baseHz) }

    var quizIdx by remember { mutableIntStateOf(0) }
    var selectedOpt by remember(quizIdx) { mutableStateOf<Int?>(null) }
    val question = RoughnessAcousticsEngine.quizQuestions[quizIdx % RoughnessAcousticsEngine.quizQuestions.size]

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        CadenceCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "PLOMP-LEVELT ACOUSTICS LAB",
                        style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.7.sp, fontWeight = FontWeight.Bold),
                        color = CadenceSecondary,
                    )
                    Text(
                        text = "Sensory Roughness & Consonance Curve",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = CadenceOnSurface,
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                CadenceTagChip(
                    text = "${cents}c (${(inspection.normalizedRoughness * 100).toInt()}%)",
                    accent = if (inspection.normalizedRoughness < 0.36f) CadenceEmerald else CadenceAmberGold,
                )
            }

            Spacer(modifier = Modifier.height(8.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                RoughnessTimbreProfile.entries.forEach { item ->
                    val sel = profile == item
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (sel) CadenceSelectedTint else CadenceSurfaceRecessed)
                            .border(1.dp, if (sel) CadenceSecondary else CadenceCardBorder, RoundedCornerShape(8.dp))
                            .clickable {
                                haptics.keyTap()
                                profile = item
                            }
                            .padding(vertical = 6.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = item.shortLabel,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = if (sel) CadenceSecondary else CadenceOnSurfaceVariant,
                            maxLines = 1,
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            RoughnessCurveCanvas(
                curve = curve,
                selectedCents = cents,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(100.dp),
            )

            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                RoughnessAcousticsEngine.quickJumpIntervals.forEach { (targetCents, lbl) ->
                    val sel = kotlin.math.abs(cents - targetCents) <= 5
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (sel) CadenceSelectedTint else CadenceSurfaceFloating)
                            .border(1.dp, if (sel) CadencePrimary else CadenceCardBorder, RoundedCornerShape(8.dp))
                            .clickable {
                                haptics.keyTap()
                                cents = targetCents
                            }
                            .padding(horizontal = 9.dp, vertical = 6.dp),
                    ) {
                        Text(
                            text = lbl,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = if (sel) CadencePrimary else CadenceOnSurfaceVariant,
                            maxLines = 1,
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${inspection.intervalTag} · ${inspection.stabilityLabel}",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = CadenceOnSurface,
                    )
                    Text(text = profile.note, style = MaterialTheme.typography.bodySmall, color = CadenceOnSurfaceVariant)
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(CadenceSurfaceFloating)
                        .border(1.dp, CadenceCardBorder, RoundedCornerShape(8.dp))
                        .clickable {
                            haptics.keyTap()
                            cents = (cents - 25).coerceIn(RoughnessAcousticsEngine.MIN_CENTS, RoughnessAcousticsEngine.MAX_CENTS)
                        }
                        .padding(horizontal = 9.dp, vertical = 6.dp),
                ) {
                    Text("-25c", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = CadenceOnSurface)
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(CadenceSurfaceFloating)
                        .border(1.dp, CadenceCardBorder, RoundedCornerShape(8.dp))
                        .clickable {
                            haptics.keyTap()
                            cents = (cents + 25).coerceIn(RoughnessAcousticsEngine.MIN_CENTS, RoughnessAcousticsEngine.MAX_CENTS)
                        }
                        .padding(horizontal = 9.dp, vertical = 6.dp),
                ) {
                    Text("+25c", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = CadenceOnSurface)
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = {
                        haptics.keyTap()
                        onPlayFrequencies(inspection.auditionFrequenciesHz, false)
                    },
                    modifier = Modifier.weight(1.32f),
                    colors = ButtonDefaults.buttonColors(containerColor = CadencePrimary, contentColor = CadenceOnPrimary),
                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 10.dp),
                ) {
                    Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = null, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(3.dp))
                    Text("Hear Interval Roughness", style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp, fontWeight = FontWeight.Bold), maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                OutlinedButton(
                    onClick = {
                        haptics.keyTap()
                        val refFifth = RoughnessAcousticsEngine.inspectInterval(702, profile, baseHz)
                        onPlayFrequencies(refFifth.auditionFrequenciesHz, false)
                    },
                    modifier = Modifier.weight(0.95f),
                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 10.dp),
                ) {
                    Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(3.dp))
                    Text("Compare Pure 5th", style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp, fontWeight = FontWeight.Bold), color = CadenceSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
        }

        CadenceCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(text = "Psychoacoustics Drill", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = CadenceOnSurface)
                CadenceTagChip(text = "Q${(quizIdx % RoughnessAcousticsEngine.quizQuestions.size) + 1}/${RoughnessAcousticsEngine.quizQuestions.size}", accent = CadenceAmberGold)
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = question.prompt, style = MaterialTheme.typography.bodyMedium, color = CadenceOnSurface)
            Spacer(modifier = Modifier.height(8.dp))
            question.options.forEachIndexed { idx, opt ->
                val isSel = selectedOpt == idx
                val isCorrect = idx == question.correctIndex
                val borderCol = when {
                    selectedOpt != null && isCorrect -> CadenceEmerald
                    selectedOpt != null && isSel && !isCorrect -> CadenceErrorVivid
                    else -> CadenceCardBorder
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 3.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (isSel) CadenceSelectedTint else CadenceSurfaceFloating)
                        .border(1.dp, borderCol, RoundedCornerShape(8.dp))
                        .clickable(enabled = selectedOpt == null) {
                            selectedOpt = idx
                            if (isCorrect) {
                                haptics.confirm()
                                onPlaySuccessChime()
                            } else {
                                haptics.reject()
                                onPlayErrorTone()
                            }
                        }
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                ) {
                    Text(text = opt, style = MaterialTheme.typography.bodySmall, color = CadenceOnSurface)
                }
            }
            if (selectedOpt != null) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(text = question.explanation, style = MaterialTheme.typography.bodySmall, color = if (selectedOpt == question.correctIndex) CadenceEmerald else CadenceAmberGold)
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedButton(
                    onClick = {
                        haptics.keyTap()
                        quizIdx = (quizIdx + 1) % RoughnessAcousticsEngine.quizQuestions.size
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp),
                ) {
                    Text("Next Roughness Question", style = MaterialTheme.typography.labelMedium, color = CadencePrimary)
                }
            }
        }
    }
}

@Composable
private fun RoughnessCurveCanvas(
    curve: List<RoughnessCurvePoint>,
    selectedCents: Int,
    modifier: Modifier = Modifier,
) {
    val lineCol = CadenceEmerald
    val markerCol = CadenceAmberGold
    val refCol = CadenceOutline.copy(alpha = 0.28f)

    Canvas(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(CadenceSurfaceRecessed)
            .border(1.dp, CadenceCardBorder, RoundedCornerShape(10.dp))
            .padding(8.dp),
    ) {
        if (curve.isEmpty()) return@Canvas
        listOf(386, 500, 600, 702).forEach { landmark ->
            val rx = (landmark / 1200f) * size.width
            drawLine(refCol, Offset(rx, 0f), Offset(rx, size.height), strokeWidth = 1f)
        }

        val path = Path()
        curve.forEachIndexed { idx, pt ->
            val x = (pt.cents / 1200f) * size.width
            val y = size.height - 6f - pt.normalizedRoughness * (size.height - 14f)
            if (idx == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        drawPath(path = path, color = lineCol, style = Stroke(width = 3f))

        val nearest = curve.minByOrNull { kotlin.math.abs(it.cents - selectedCents) }
        if (nearest != null) {
            val mx = (selectedCents.coerceIn(0, 1200) / 1200f) * size.width
            val my = size.height - 6f - nearest.normalizedRoughness * (size.height - 14f)
            drawLine(markerCol.copy(alpha = 0.55f), Offset(mx, 0f), Offset(mx, size.height), strokeWidth = 2f)
            drawCircle(markerCol, radius = 5.5f, center = Offset(mx, my))
        }
    }
}
