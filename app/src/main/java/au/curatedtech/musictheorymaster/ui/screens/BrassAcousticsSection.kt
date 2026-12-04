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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import au.curatedtech.musictheorymaster.model.BrassAcousticsEngine
import au.curatedtech.musictheorymaster.model.BrassInstrumentSpec
import au.curatedtech.musictheorymaster.model.BrassMechanism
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

@Composable
fun BrassAcousticsSection(
    onPlaySequence: (List<List<Int>>, Int) -> Unit = { _, _ -> },
    onPlaySuccessChime: () -> Unit = {},
    onPlayErrorTone: () -> Unit = {},
    onRecordXpBonus: (Int) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val haptics = rememberCadenceHaptics()
    var selectedInst by remember { mutableStateOf(BrassInstrumentSpec.TrumpetBb) }
    var tubeOptIdx by remember(selectedInst) { mutableIntStateOf(0) }
    var selectedPartial by remember(selectedInst) {
        mutableIntStateOf(if (selectedInst == BrassInstrumentSpec.HornInF) 4 else 3)
    }

    var quizIdx by remember { mutableIntStateOf(0) }
    var selectedOpt by remember(quizIdx) { mutableStateOf<Int?>(null) }
    var verified by remember(quizIdx) { mutableStateOf<Boolean?>(null) }
    val activeQuiz = BrassAcousticsEngine.quizQuestions[quizIdx % BrassAcousticsEngine.quizQuestions.size]

    val tubeOptions = remember(selectedInst) { BrassAcousticsEngine.optionsForInstrument(selectedInst) }
    val activeTubeOpt = tubeOptions[tubeOptIdx.coerceIn(0, tubeOptions.lastIndex)]
    val activeNode = remember(selectedInst, activeTubeOpt, selectedPartial) {
        BrassAcousticsEngine.buildActiveNode(selectedInst, activeTubeOpt, selectedPartial)
    }
    val series = remember(selectedInst, activeTubeOpt) {
        BrassAcousticsEngine.buildTubeSeries(selectedInst, activeTubeOpt)
    }
    val alternates = remember(selectedInst, activeNode) {
        BrassAcousticsEngine.findAlternateCombinations(selectedInst, activeNode.concertMidi)
    }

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
                        text = "BRASS OVERTONES, VALVES & SLIDE LAB",
                        style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.7.sp, fontWeight = FontWeight.Bold),
                        color = CadenceSecondary,
                    )
                    Text(
                        text = "${selectedInst.label} • Sounding ${activeNode.concertLabel}",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = CadenceOnSurface,
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                val centTag = if (activeNode.totalCentBias >= 0) "+${activeNode.totalCentBias}¢" else "${activeNode.totalCentBias}¢"
                CadenceTagChip(
                    text = centTag,
                    accent = if (kotlin.math.abs(activeNode.totalCentBias) >= 14) CadenceErrorVivid else if (kotlin.math.abs(activeNode.totalCentBias) >= 5) CadenceAmberGold else CadenceEmerald,
                )
            }

            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = selectedInst.summary,
                style = MaterialTheme.typography.bodySmall,
                color = CadenceOnSurfaceVariant,
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Brass Instrument selector
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                BrassInstrumentSpec.entries.forEach { inst ->
                    val selected = inst == selectedInst
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (selected) CadenceSelectedTint else CadenceSurfaceRecessed)
                            .border(1.dp, if (selected) CadencePrimary else CadenceCardBorder, RoundedCornerShape(8.dp))
                            .clickable {
                                haptics.keyTap()
                                selectedInst = inst
                            }
                            .padding(horizontal = 3.dp, vertical = 7.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = inst.shortLabel,
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp, fontWeight = FontWeight.Bold),
                            color = if (selected) CadencePrimary else CadenceOnSurface,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Valves or Slide Position selector
            Text(
                text = if (selectedInst.mechanism == BrassMechanism.Slide) "Trombone Slide Position:" else "Valve Combination:",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                color = CadenceSecondary,
            )
            Spacer(modifier = Modifier.height(5.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                tubeOptions.forEachIndexed { idx, opt ->
                    val selected = idx == tubeOptIdx
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (selected) CadenceSelectedTint else CadenceSurfaceRecessed)
                            .border(1.dp, if (selected) CadenceAmberGold else CadenceCardBorder, RoundedCornerShape(8.dp))
                            .clickable {
                                haptics.keyTap()
                                tubeOptIdx = idx
                            }
                            .padding(vertical = 7.dp, horizontal = 2.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = opt.shortTag,
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold),
                            color = if (selected) CadenceAmberGold else CadenceOnSurfaceVariant,
                            maxLines = 1,
                            softWrap = false,
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Mechanical Diagram Canvas (Valves or Slide)
            BrassMechanismCanvas(
                isSlide = selectedInst.mechanism == BrassMechanism.Slide,
                valveStates = activeTubeOpt.valveStates,
                slidePosIndex = activeTubeOpt.slidePosIndex,
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Harmonic Overtone Partial selector (P2..P8)
            Text(
                text = "Harmonic Partial (Bugle Series — Written ${activeNode.writtenLabel}):",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                color = CadenceSecondary,
            )
            Spacer(modifier = Modifier.height(5.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                series.forEach { node ->
                    val selected = node.partial == selectedPartial
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(if (selected) CadenceSelectedTint else CadenceSurfaceFloating)
                            .border(
                                1.dp,
                                if (selected) CadenceEmerald else CadenceCardBorder,
                                CircleShape,
                            )
                            .clickable {
                                haptics.keyTap()
                                selectedPartial = node.partial
                                onPlaySequence(listOf(listOf(node.concertMidi)), 480)
                            }
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                    ) {
                        Text(
                            text = "P${node.partial}: ${node.writtenLabel} (${node.concertLabel})",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = if (selected) CadenceEmerald else CadenceOnSurfaceVariant,
                            maxLines = 1,
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(CadenceSurfaceRecessed)
                    .border(1.dp, CadenceCardBorder, RoundedCornerShape(10.dp))
                    .padding(10.dp),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = activeNode.tuningNote,
                        style = MaterialTheme.typography.bodySmall,
                        color = CadenceOnSurfaceVariant,
                    )
                    if (alternates.size > 1) {
                        val altSummary = alternates.joinToString(" • ") {
                            "${it.tubeOption.shortTag} (P${it.partial}, ${if (it.totalCentBias >= 0) "+${it.totalCentBias}¢" else "${it.totalCentBias}¢"})"
                        }
                        Text(
                            text = "Alternates for ${activeNode.concertLabel}: $altSummary",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = CadenceAmberGold,
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Button(
                    onClick = {
                        haptics.confirm()
                        onPlaySequence(listOf(listOf(activeNode.concertMidi)), 620)
                        onRecordXpBonus(10)
                    },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = CadencePrimary, contentColor = CadenceOnPrimary),
                ) {
                    Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        "Hear ${activeNode.concertLabel}",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp, fontWeight = FontWeight.Bold),
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                OutlinedButton(
                    onClick = {
                        haptics.keyTap()
                        onPlaySequence(series.map { listOf(it.concertMidi) }, 340)
                    },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 10.dp),
                ) {
                    Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = null, modifier = Modifier.size(15.dp), tint = CadenceSecondary)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        "Play Bugle Series",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp, fontWeight = FontWeight.Bold),
                        color = CadenceSecondary,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis,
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
                Text(text = "Brass Acoustics & Valve Drill", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = CadenceOnSurface)
                CadenceTagChip(text = "Q${(quizIdx % BrassAcousticsEngine.quizQuestions.size) + 1}/${BrassAcousticsEngine.quizQuestions.size}", accent = CadenceAmberGold)
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = activeQuiz.prompt, style = MaterialTheme.typography.bodyMedium, color = CadenceOnSurface)
            Spacer(modifier = Modifier.height(8.dp))
            activeQuiz.options.forEachIndexed { idx, opt ->
                val isSel = selectedOpt == idx
                val isCorrect = idx == activeQuiz.correctIndex
                val borderCol = when {
                    verified != null && isCorrect -> CadenceEmerald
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
                        .clickable(enabled = verified == null) {
                            selectedOpt = idx
                            val ok = idx == activeQuiz.correctIndex
                            verified = ok
                            if (ok) {
                                haptics.confirm()
                                onPlaySuccessChime()
                                onRecordXpBonus(20)
                            } else {
                                haptics.reject()
                                onPlayErrorTone()
                            }
                        }
                        .padding(horizontal = 12.dp, vertical = 9.dp),
                ) {
                    Text(text = opt, style = MaterialTheme.typography.bodySmall, color = CadenceOnSurface)
                }
            }
            if (verified != null) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(text = activeQuiz.explanation, style = MaterialTheme.typography.bodySmall, color = if (verified == true) CadenceEmerald else CadenceAmberGold)
                Spacer(modifier = Modifier.height(8.dp))
                Button(
                    onClick = {
                        haptics.keyTap()
                        quizIdx = (quizIdx + 1) % BrassAcousticsEngine.quizQuestions.size
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = CadenceSecondary, contentColor = CadenceOnPrimary),
                ) {
                    Text("Next Brass Question", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
                }
            }
        }
    }
}

@Composable
private fun BrassMechanismCanvas(
    isSlide: Boolean,
    valveStates: List<Boolean>,
    slidePosIndex: Int,
) {
    val activeCol = CadenceAmberGold
    val idleCol = CadenceOnSurfaceVariant
    val bgCol = CadenceSurfaceContainerLowest

    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(54.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(bgCol)
            .border(1.dp, CadenceCardBorder, RoundedCornerShape(10.dp)),
    ) {
        if (isSlide) {
            val leftM = 18.dp.toPx()
            val rightM = 18.dp.toPx()
            val trackW = (size.width - leftM - rightM).coerceAtLeast(60f)
            val cy = size.height / 2f
            // Outer slide tube track
            drawRoundRect(
                color = idleCol.copy(alpha = 0.28f),
                topLeft = Offset(leftM, cy - 5.dp.toPx()),
                size = Size(trackW, 10.dp.toPx()),
                cornerRadius = CornerRadius(5.dp.toPx(), 5.dp.toPx()),
            )
            // Active extended slide bar based on position 1..7
            val frac = slidePosIndex / 7f
            drawRoundRect(
                color = activeCol.copy(alpha = 0.85f),
                topLeft = Offset(leftM, cy - 6.dp.toPx()),
                size = Size((trackW * frac).coerceAtLeast(18.dp.toPx()), 12.dp.toPx()),
                cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx()),
            )
            // Position tick dots
            (1..7).forEach { pos ->
                val px = leftM + trackW * (pos / 7f) - 4.dp.toPx()
                drawCircle(
                    color = if (pos <= slidePosIndex) CadenceEmerald else idleCol.copy(alpha = 0.45f),
                    radius = if (pos == slidePosIndex) 5.dp.toPx() else 2.5.dp.toPx(),
                    center = Offset(px.coerceAtLeast(leftM), cy),
                )
            }
        } else {
            val spacing = size.width / 4f
            val cy = size.height / 2f
            for (v in 0 until 3) {
                val cx = spacing * (v + 1)
                val pressed = valveStates.getOrNull(v) == true
                drawCircle(
                    color = if (pressed) activeCol else idleCol.copy(alpha = 0.25f),
                    radius = 15.dp.toPx(),
                    center = Offset(cx, cy),
                )
                if (pressed) {
                    drawCircle(
                        color = CadenceEmerald,
                        radius = 5.dp.toPx(),
                        center = Offset(cx, cy),
                    )
                }
            }
        }
    }
}
