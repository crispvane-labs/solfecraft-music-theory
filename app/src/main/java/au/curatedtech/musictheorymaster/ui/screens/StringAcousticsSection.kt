package au.curatedtech.musictheorymaster.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import au.curatedtech.musictheorymaster.model.DoubleStopPlayabilityGrade
import au.curatedtech.musictheorymaster.model.NaturalHarmonicSpec
import au.curatedtech.musictheorymaster.model.OrchestralStringInstrument
import au.curatedtech.musictheorymaster.model.StringAcousticsEngine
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
import au.curatedtech.musictheorymaster.ui.theme.CadenceStaveLine
import au.curatedtech.musictheorymaster.ui.theme.CadenceSurfaceContainerLowest
import au.curatedtech.musictheorymaster.ui.theme.CadenceSurfaceFloating
import au.curatedtech.musictheorymaster.ui.theme.CadenceSurfaceRecessed

private enum class StringLabSubMode(val label: String) {
    NaturalHarmonic("Natural"),
    ArtificialFourth("Artificial +P4"),
    DoubleStops("Double-Stops"),
}

@Composable
fun StringAcousticsSection(
    onPlayAudioSequence: (List<List<Int>>, Int) -> Unit = { _, _ -> },
    onPlaySuccessChime: () -> Unit = {},
    onPlayErrorTone: () -> Unit = {},
    onRecordXpBonus: (Int) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val haptics = rememberCadenceHaptics()
    var instrument by remember { mutableStateOf(OrchestralStringInstrument.Violin) }
    var subMode by remember { mutableStateOf(StringLabSubMode.NaturalHarmonic) }

    var stringIdx by remember { mutableIntStateOf(2) }
    var nodeSpec by remember { mutableStateOf(NaturalHarmonicSpec.ThirdString1_3) }
    var stoppedOffset by remember { mutableIntStateOf(2) }

    var dsLowerStr by remember { mutableIntStateOf(1) }
    var dsLowerOff by remember { mutableIntStateOf(0) }
    var dsUpperStr by remember { mutableIntStateOf(2) }
    var dsUpperOff by remember { mutableIntStateOf(3) }

    val natResult = remember(instrument, stringIdx, nodeSpec) {
        StringAcousticsEngine.computeNaturalHarmonic(instrument, stringIdx, nodeSpec)
    }
    val artResult = remember(instrument, stringIdx, stoppedOffset) {
        StringAcousticsEngine.computeArtificialTouchFourth(instrument, stringIdx, stoppedOffset)
    }
    val dsResult = remember(instrument, dsLowerStr, dsLowerOff, dsUpperStr, dsUpperOff) {
        StringAcousticsEngine.evaluateDoubleStop(instrument, dsLowerStr, dsLowerOff, dsUpperStr, dsUpperOff)
    }

    var quizIdx by remember { mutableIntStateOf(0) }
    var selectedOpt by remember(quizIdx) { mutableStateOf<Int?>(null) }
    var verified by remember(quizIdx) { mutableStateOf<Boolean?>(null) }
    val activeQuiz = StringAcousticsEngine.quizQuestions[quizIdx % StringAcousticsEngine.quizQuestions.size]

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
                        text = "STRING HARMONICS & DOUBLE-STOP LAB",
                        style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.8.sp, fontWeight = FontWeight.Bold),
                        color = CadenceSecondary,
                    )
                    Text(
                        text = "Fingerboard Nodes & Playability Studio",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = CadenceOnSurface,
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                CadenceTagChip(text = instrument.shortLabel, accent = CadenceAmberGold)
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Instrument chips
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                OrchestralStringInstrument.entries.forEach { inst ->
                    val sel = instrument == inst
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (sel) CadenceSelectedTint else CadenceSurfaceRecessed)
                            .border(1.dp, if (sel) CadenceSecondary else CadenceCardBorder, RoundedCornerShape(8.dp))
                            .clickable {
                                haptics.keyTap()
                                instrument = inst
                            }
                            .padding(vertical = 7.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = inst.shortLabel,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = if (sel) CadenceSecondary else CadenceOnSurfaceVariant,
                            maxLines = 1,
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Mode chips
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                StringLabSubMode.entries.forEach { m ->
                    val sel = subMode == m
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (sel) CadenceSelectedTint else CadenceSurfaceRecessed)
                            .border(1.dp, if (sel) CadencePrimary else CadenceCardBorder, RoundedCornerShape(8.dp))
                            .clickable {
                                haptics.keyTap()
                                subMode = m
                            }
                            .padding(vertical = 7.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = m.label,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, fontSize = 11.sp),
                            color = if (sel) CadencePrimary else CadenceOnSurfaceVariant,
                            maxLines = 1,
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Custom Fingerboard Canvas (4 strings, nut + stopped circle + hollow diamond harmonic touch node)
            val wireCol = CadenceStaveLine
            val stopCol = CadencePrimary
            val touchCol = CadenceAmberGold
            val soundCol = CadenceEmerald
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(112.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(CadenceSurfaceContainerLowest)
                    .border(1.dp, CadenceCardBorder, RoundedCornerShape(10.dp)),
            ) {
                val padX = 24.dp.toPx()
                val usableW = size.width - padX * 2f
                val nutX = padX
                val rowGap = size.height / 5f

                // Nut line
                drawLine(
                    color = touchCol.copy(alpha = 0.7f),
                    start = Offset(nutX, rowGap * 0.7f),
                    end = Offset(nutX, rowGap * 4.3f),
                    strokeWidth = 3.dp.toPx(),
                )
                // Position guide markers (3, 5, 7, 12 st)
                listOf(3, 5, 7, 12).forEach { st ->
                    val mx = nutX + (st / 13f) * usableW
                    drawLine(
                        color = wireCol.copy(alpha = 0.25f),
                        start = Offset(mx, rowGap * 0.7f),
                        end = Offset(mx, rowGap * 4.3f),
                        strokeWidth = 1.dp.toPx(),
                    )
                }
                // 4 strings (top = I highest, bottom = IV lowest)
                for (s in 0..3) {
                    val y = rowGap * (4 - s)
                    drawLine(
                        color = wireCol.copy(alpha = 0.75f),
                        start = Offset(nutX, y),
                        end = Offset(size.width - padX, y),
                        strokeWidth = (1.3f + (3 - s) * 0.4f).dp.toPx(),
                    )
                }

                fun xForSemitone(st: Int): Float = nutX + (st.coerceIn(0, 12) / 13f) * usableW
                fun yForString(idx: Int): Float = rowGap * (4 - idx.coerceIn(0, 3))
                fun drawDiamond(cx: Float, cy: Float, r: Float) {
                    val p = Path().apply {
                        moveTo(cx, cy - r)
                        lineTo(cx + r, cy)
                        lineTo(cx, cy + r)
                        lineTo(cx - r, cy)
                        close()
                    }
                    drawPath(path = p, color = touchCol, style = Stroke(width = 2.4.dp.toPx()))
                }

                when (subMode) {
                    StringLabSubMode.NaturalHarmonic -> {
                        val y = yForString(natResult.stringIndex)
                        drawCircle(color = soundCol.copy(alpha = 0.35f), radius = 8.dp.toPx(), center = Offset(nutX, y))
                        drawDiamond(xForSemitone(nodeSpec.nodeOffsetSt), y, 8.dp.toPx())
                    }
                    StringLabSubMode.ArtificialFourth -> {
                        val y = yForString(artResult.stringIndex)
                        drawCircle(color = stopCol, radius = 6.dp.toPx(), center = Offset(xForSemitone(artResult.stoppedOffsetSt), y))
                        drawDiamond(xForSemitone((artResult.stoppedOffsetSt + 5).coerceAtMost(12)), y, 8.dp.toPx())
                    }
                    StringLabSubMode.DoubleStops -> {
                        drawCircle(
                            color = stopCol,
                            radius = 6.5.dp.toPx(),
                            center = Offset(xForSemitone(dsResult.lowerOffsetSt), yForString(dsResult.lowerStringIndex)),
                        )
                        drawCircle(
                            color = soundCol,
                            radius = 6.5.dp.toPx(),
                            center = Offset(xForSemitone(dsResult.upperOffsetSt), yForString(dsResult.upperStringIndex)),
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            when (subMode) {
                StringLabSubMode.NaturalHarmonic -> {
                    Row(modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        instrument.stringLabels.forEachIndexed { idx, sLbl ->
                            val sel = stringIdx == idx
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (sel) CadenceSelectedTint else CadenceSurfaceRecessed)
                                    .border(1.dp, if (sel) CadenceEmerald else CadenceCardBorder, RoundedCornerShape(8.dp))
                                    .clickable {
                                        haptics.keyTap()
                                        stringIdx = idx
                                    }
                                    .padding(horizontal = 9.dp, vertical = 6.dp),
                            ) {
                                Text(text = sLbl, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = if (sel) CadenceEmerald else CadenceOnSurfaceVariant)
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        NaturalHarmonicSpec.entries.forEach { n ->
                            val sel = nodeSpec == n
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (sel) CadenceSelectedTint else CadenceSurfaceRecessed)
                                    .border(1.dp, if (sel) CadenceAmberGold else CadenceCardBorder, RoundedCornerShape(8.dp))
                                    .clickable {
                                        haptics.keyTap()
                                        nodeSpec = n
                                    }
                                    .padding(horizontal = 9.dp, vertical = 6.dp),
                            ) {
                                Text(text = n.fractionLabel, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = if (sel) CadenceAmberGold else CadenceOnSurfaceVariant)
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Open ${natResult.openStringName} · Touch ◇ ${natResult.touchNodeName} → Sounds ${natResult.soundingName} (Partial ${nodeSpec.partialNumber})",
                        style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace, fontWeight = FontWeight.SemiBold),
                        color = CadenceEmerald,
                    )
                    Text(
                        text = nodeSpec.intervalSummary,
                        style = MaterialTheme.typography.labelSmall,
                        color = CadenceOnSurfaceVariant,
                    )
                }

                StringLabSubMode.ArtificialFourth -> {
                    Row(modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        instrument.stringLabels.forEachIndexed { idx, sLbl ->
                            val sel = stringIdx == idx
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (sel) CadenceSelectedTint else CadenceSurfaceRecessed)
                                    .border(1.dp, if (sel) CadenceEmerald else CadenceCardBorder, RoundedCornerShape(8.dp))
                                    .clickable {
                                        haptics.keyTap()
                                        stringIdx = idx
                                    }
                                    .padding(horizontal = 9.dp, vertical = 6.dp),
                            ) {
                                Text(text = sLbl, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = if (sel) CadenceEmerald else CadenceOnSurfaceVariant)
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf(1, 2, 3, 4, 5, 7).forEach { off ->
                            val sel = stoppedOffset == off
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (sel) CadenceSelectedTint else CadenceSurfaceRecessed)
                                    .border(1.dp, if (sel) CadencePrimary else CadenceCardBorder, RoundedCornerShape(8.dp))
                                    .clickable {
                                        haptics.keyTap()
                                        stoppedOffset = off
                                    }
                                    .padding(horizontal = 10.dp, vertical = 6.dp),
                            ) {
                                Text(text = "+${off}st", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = if (sel) CadencePrimary else CadenceOnSurfaceVariant)
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Firm Stop ● ${artResult.stoppedName} · Touch ◇ ${artResult.touchNodeName} (+P4) → Sounds ${artResult.soundingName} (+2 Oct)",
                        style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace, fontWeight = FontWeight.SemiBold),
                        color = CadenceEmerald,
                    )
                }

                StringLabSubMode.DoubleStops -> {
                    Row(modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf(
                            Triple("Adjacent 3rd", listOf(1, 0, 2, 0), false),
                            Triple("6th Stretch", listOf(1, 2, 2, 3), false),
                            Triple("Open 5th", listOf(1, 0, 2, 0), true),
                            Triple("Same String!", listOf(0, 2, 0, 5), false),
                            Triple("Skip String!", listOf(0, 2, 2, 3), false),
                        ).forEach { (lbl, tuple, _) ->
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(CadenceSurfaceFloating)
                                    .border(1.dp, CadenceCardBorder, RoundedCornerShape(8.dp))
                                    .clickable {
                                        haptics.keyTap()
                                        dsLowerStr = tuple[0]
                                        dsLowerOff = tuple[1]
                                        dsUpperStr = tuple[2]
                                        dsUpperOff = tuple[3]
                                    }
                                    .padding(horizontal = 9.dp, vertical = 6.dp),
                            ) {
                                Text(text = lbl, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold), color = CadenceSecondary)
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "${dsResult.lowerNoteName} + ${dsResult.upperNoteName} (${dsResult.soundingIntervalSemitones}st · ${dsResult.positionLabel})",
                            style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold),
                            color = CadenceOnSurface,
                        )
                        val verdictColor = when (dsResult.grade) {
                            DoubleStopPlayabilityGrade.Comfortable -> CadenceEmerald
                            DoubleStopPlayabilityGrade.StretchCaution -> CadenceAmberGold
                            DoubleStopPlayabilityGrade.RolledOnly -> CadenceSecondary
                            DoubleStopPlayabilityGrade.Impossible -> CadenceErrorVivid
                        }
                        CadenceTagChip(text = dsResult.grade.label, accent = verdictColor)
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = dsResult.explanation,
                        style = MaterialTheme.typography.bodySmall,
                        color = CadenceOnSurfaceVariant,
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            Button(
                onClick = {
                    haptics.keyTap()
                    when (subMode) {
                        StringLabSubMode.NaturalHarmonic -> onPlayAudioSequence(
                            listOf(listOf(natResult.openStringMidi), listOf(natResult.soundingMidi)),
                            700,
                        )
                        StringLabSubMode.ArtificialFourth -> onPlayAudioSequence(
                            listOf(listOf(artResult.stoppedMidi), listOf(artResult.soundingMidi)),
                            700,
                        )
                        StringLabSubMode.DoubleStops -> onPlayAudioSequence(
                            listOf(listOf(dsResult.lowerMidi, dsResult.upperMidi).distinct()),
                            900,
                        )
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = CadencePrimary, contentColor = CadenceOnPrimary),
            ) {
                Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (subMode == StringLabSubMode.DoubleStops) "Hear Double-Stop" else "Hear Harmonic",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                )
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
                    text = "String Writing Drill",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = CadenceOnSurface,
                )
                CadenceTagChip(text = "Q${(quizIdx % StringAcousticsEngine.quizQuestions.size) + 1}/${StringAcousticsEngine.quizQuestions.size}", accent = CadenceAmberGold)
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
                    Text("Next String Question", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold))
                }
            }
        }
    }
}
