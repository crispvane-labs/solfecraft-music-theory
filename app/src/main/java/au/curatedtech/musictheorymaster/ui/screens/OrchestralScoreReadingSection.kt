package au.curatedtech.musictheorymaster.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import au.curatedtech.musictheorymaster.model.OrchestralScoreReadingEngine
import au.curatedtech.musictheorymaster.model.ScoreClefType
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

@Composable
fun OrchestralScoreReadingSection(
    onPlayAudioSequence: (List<List<Int>>, Int) -> Unit = { _, _ -> },
    onPlaySuccessChime: () -> Unit = {},
    onPlayErrorTone: () -> Unit = {},
    onRecordXpBonus: (Int) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val haptics = rememberCadenceHaptics()
    var selectedClef by remember { mutableStateOf(ScoreClefType.AltoC) }
    val sampleNotes = remember {
        listOf(
            "C4" to 60,
            "E4" to 64,
            "G4" to 67,
            "A4" to 69,
            "C5" to 72,
        )
    }
    var writtenMidi by remember { mutableIntStateOf(60) }
    val concertMidi = OrchestralScoreReadingEngine.soundingConcertMidi(writtenMidi, selectedClef)
    val staffStep = OrchestralScoreReadingEngine.diatonicStepsFromBottomLine(writtenMidi, selectedClef)

    val deck = remember { OrchestralScoreReadingEngine.buildQuizDeck(seed = 1, count = 8) }
    var quizIdx by remember { mutableIntStateOf(0) }
    var selectedOpt by remember(quizIdx) { mutableStateOf<Int?>(null) }
    val question = deck[quizIdx.coerceIn(0, deck.lastIndex)]
    var scoreSubTab by remember { mutableIntStateOf(0) }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            listOf("C-Clef & Score", "Harp Pedals").forEachIndexed { idx, label ->
                val sel = scoreSubTab == idx
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (sel) CadenceSelectedTint else CadenceSurfaceFloating)
                        .border(1.dp, if (sel) CadencePrimary else CadenceCardBorder, RoundedCornerShape(10.dp))
                        .clickable {
                            haptics.keyTap()
                            scoreSubTab = idx
                        }
                        .padding(horizontal = 8.dp, vertical = 9.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.5.sp, fontWeight = FontWeight.Bold),
                        color = if (sel) CadencePrimary else CadenceOnSurfaceVariant,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }

        if (scoreSubTab == 1) {
            HarpPedalLabSection(
                onPlayAudioSequence = onPlayAudioSequence,
                onPlaySuccessChime = onPlaySuccessChime,
                onPlayErrorTone = onPlayErrorTone,
                onRecordXpBonus = onRecordXpBonus,
            )
            return@Column
        }

        CadenceCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "ORCHESTRAL SCORE & C-CLEF LAB",
                        style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.7.sp, fontWeight = FontWeight.Bold),
                        color = CadenceSecondary,
                    )
                    Text(
                        text = selectedClef.label,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = CadenceOnSurface,
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                CadenceTagChip(
                    text = if (selectedClef.writtenToConcertSemitones == 0) "At Pitch" else "${selectedClef.writtenToConcertSemitones} st",
                    accent = CadenceAmberGold,
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // 4 + 3 Clef / Instrument Grid
            ScoreClefType.entries.chunked(4).forEachIndexed { rIdx, rowClefs ->
                if (rIdx > 0) Spacer(modifier = Modifier.height(5.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    rowClefs.forEach { clef ->
                        val active = clef == selectedClef
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (active) CadenceSelectedTint else CadenceSurfaceRecessed)
                                .border(1.dp, if (active) CadencePrimary else CadenceCardBorder, RoundedCornerShape(8.dp))
                                .clickable {
                                    haptics.keyTap()
                                    selectedClef = clef
                                }
                                .padding(horizontal = 4.dp, vertical = 7.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = clef.shortLabel,
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp, fontWeight = FontWeight.Bold),
                                color = if (active) CadencePrimary else CadenceOnSurfaceVariant,
                                maxLines = 1,
                                softWrap = false,
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            CClefScoreCanvas(
                clef = selectedClef,
                staffStep = staffStep,
                writtenLabel = OrchestralScoreReadingEngine.pitchLabel(writtenMidi),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(132.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(CadenceSurfaceContainerLowest)
                    .border(1.dp, CadenceCardBorder, RoundedCornerShape(12.dp)),
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Note Picker Row (Written Pitch)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                sampleNotes.forEach { (label, midi) ->
                    val active = writtenMidi == midi
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (active) CadenceSecondary.copy(alpha = 0.2f) else CadenceSurfaceFloating)
                            .border(1.dp, if (active) CadenceSecondary else CadenceCardBorder, RoundedCornerShape(8.dp))
                            .clickable {
                                haptics.keyTap()
                                writtenMidi = midi
                                onPlayAudioSequence(listOf(listOf(OrchestralScoreReadingEngine.soundingConcertMidi(midi, selectedClef))), 650)
                            }
                            .padding(vertical = 6.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(label, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = if (active) CadenceSecondary else CadenceOnSurfaceVariant)
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Written ${OrchestralScoreReadingEngine.pitchLabel(writtenMidi)}  →  Concert Sounding ${OrchestralScoreReadingEngine.pitchLabel(concertMidi)}",
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                color = CadenceEmerald,
            )
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = selectedClef.instrumentRole,
                style = MaterialTheme.typography.bodySmall,
                color = CadenceOnSurfaceVariant,
            )

            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Button(
                    onClick = {
                        haptics.keyTap()
                        onPlayAudioSequence(listOf(listOf(concertMidi)), 760)
                    },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 4.dp, vertical = 10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = CadencePrimary, contentColor = CadenceOnPrimary),
                ) {
                    Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(15.dp))
                    Spacer(modifier = Modifier.width(3.dp))
                    Text("Hear Concert Pitch", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), maxLines = 1, softWrap = false)
                }
                OutlinedButton(
                    onClick = {
                        haptics.keyTap()
                        onPlayAudioSequence(listOf(listOf(writtenMidi)), 760)
                    },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 4.dp, vertical = 10.dp),
                ) {
                    Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = null, modifier = Modifier.size(15.dp), tint = CadenceSecondary)
                    Spacer(modifier = Modifier.width(3.dp))
                    Text("Hear Written Pitch", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = CadenceSecondary, maxLines = 1, softWrap = false)
                }
            }
        }

        // 8-Question Score-Reading Drill Card
        CadenceCard {
            Text(
                text = "SCORE-READING DRILL (${quizIdx + 1}/${deck.size}) • ${question.clef.shortLabel}",
                style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.7.sp, fontWeight = FontWeight.Bold),
                color = CadenceSecondary,
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "In ${question.clef.label}, if a part shows written ${question.writtenLabel}, what CONCERT pitch sounds?",
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                color = CadenceOnSurface,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                question.options.forEachIndexed { idx, opt ->
                    val picked = selectedOpt == idx
                    val revealed = selectedOpt != null
                    val right = idx == question.correctIndex
                    val borderCol = when {
                        revealed && right -> CadenceEmerald
                        revealed && picked && !right -> CadenceErrorVivid
                        else -> CadenceCardBorder
                    }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(9.dp))
                            .background(CadenceSurfaceRecessed)
                            .border(1.dp, borderCol, RoundedCornerShape(9.dp))
                            .clickable(enabled = selectedOpt == null) {
                                selectedOpt = idx
                                onPlayAudioSequence(listOf(listOf(question.concertMidi)), 620)
                                if (right) {
                                    haptics.confirm()
                                    onPlaySuccessChime()
                                    onRecordXpBonus(20)
                                } else {
                                    haptics.reject()
                                    onPlayErrorTone()
                                }
                            }
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(opt, style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = CadenceOnSurface)
                    }
                }
            }
            selectedOpt?.let { picked ->
                Spacer(modifier = Modifier.height(8.dp))
                val ok = picked == question.correctIndex
                Text(
                    text = (if (ok) "Correct (+20 XP): " else "Review: ") + question.explanation,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (ok) CadenceEmerald else CadenceAmberGold,
                )
                Spacer(modifier = Modifier.height(8.dp))
                Button(
                    onClick = {
                        haptics.keyTap()
                        quizIdx = (quizIdx + 1) % deck.size
                        selectedOpt = null
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                ) {
                    Text("Next Score Question", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
                }
            }
        }
    }
}

@Composable
private fun CClefScoreCanvas(
    clef: ScoreClefType,
    staffStep: Int,
    writtenLabel: String,
    modifier: Modifier = Modifier,
) {
    val measurer = rememberTextMeasurer()
    val lineColor = CadenceStaveLine.copy(alpha = 0.65f)
    val clefColor = CadenceAmberGold
    val noteColor = CadencePrimary

    Canvas(modifier = modifier) {
        val leftX = 24.dp.toPx()
        val rightX = size.width - 24.dp.toPx()
        val lineGap = 13.dp.toPx()
        val topLineY = (size.height - lineGap * 4f) / 2f
        val bottomLineY = topLineY + lineGap * 4f
        val halfStepPx = lineGap / 2f

        for (i in 0 until 5) {
            val y = topLineY + i * lineGap
            drawLine(lineColor, Offset(leftX, y), Offset(rightX, y), strokeWidth = 1.3.dp.toPx())
        }
        drawLine(lineColor, Offset(leftX, topLineY), Offset(leftX, bottomLineY), strokeWidth = 2.dp.toPx())
        drawLine(lineColor, Offset(rightX, topLineY), Offset(rightX, bottomLineY), strokeWidth = 2.dp.toPx())

        val clefX = leftX + 22.dp.toPx()
        val cLineIdx = clef.middleCLineIndex
        if (cLineIdx != null) {
            val cY = bottomLineY - cLineIdx * lineGap
            drawRect(clefColor, topLeft = Offset(clefX - 6.dp.toPx(), topLineY), size = Size(3.dp.toPx(), bottomLineY - topLineY))
            drawRect(clefColor, topLeft = Offset(clefX, topLineY), size = Size(1.5.dp.toPx(), bottomLineY - topLineY))
            drawCircle(clefColor, radius = 4.5.dp.toPx(), center = Offset(clefX + 8.dp.toPx(), cY), style = Stroke(width = 2.dp.toPx()))
            val tag = measurer.measure("C4", style = TextStyle(color = clefColor, fontSize = 9.sp, fontWeight = FontWeight.Bold))
            drawText(tag, topLeft = Offset(clefX - 8.dp.toPx(), bottomLineY + 5.dp.toPx()))
        } else {
            val gTag = measurer.measure("𝄞", style = TextStyle(color = clefColor, fontSize = 24.sp, fontWeight = FontWeight.Bold))
            drawText(gTag, topLeft = Offset(clefX - 4.dp.toPx(), topLineY + 2.dp.toPx()))
        }

        val noteX = size.width * 0.56f
        val noteY = bottomLineY - staffStep * halfStepPx

        // Ledger lines if step < 0 or step > 8
        if (staffStep < 0) {
            var ledgerStep = -2
            while (ledgerStep >= staffStep) {
                val ly = bottomLineY - ledgerStep * halfStepPx
                drawLine(noteColor, Offset(noteX - 14.dp.toPx(), ly), Offset(noteX + 14.dp.toPx(), ly), strokeWidth = 1.6.dp.toPx())
                ledgerStep -= 2
            }
        } else if (staffStep > 8) {
            var ledgerStep = 10
            while (ledgerStep <= staffStep) {
                val ly = bottomLineY - ledgerStep * halfStepPx
                drawLine(noteColor, Offset(noteX - 14.dp.toPx(), ly), Offset(noteX + 14.dp.toPx(), ly), strokeWidth = 1.6.dp.toPx())
                ledgerStep += 2
            }
        }

        drawOval(
            color = noteColor,
            topLeft = Offset(noteX - 7.5.dp.toPx(), noteY - 5.2.dp.toPx()),
            size = Size(15.dp.toPx(), 10.4.dp.toPx()),
            style = Fill,
        )
        drawLine(
            color = noteColor,
            start = Offset(noteX + 7.dp.toPx(), noteY),
            end = Offset(noteX + 7.dp.toPx(), noteY - 30.dp.toPx()),
            strokeWidth = 2.dp.toPx(),
        )
        val lbl = measurer.measure(
            text = writtenLabel,
            style = TextStyle(color = noteColor, fontSize = 11.5.sp, fontWeight = FontWeight.Bold),
        )
        drawText(lbl, topLeft = Offset(noteX + 18.dp.toPx(), noteY - lbl.size.height / 2f))
    }
}
