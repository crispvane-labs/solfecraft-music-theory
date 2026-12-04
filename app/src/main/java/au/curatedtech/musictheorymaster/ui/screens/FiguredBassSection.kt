package au.curatedtech.musictheorymaster.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.MusicNote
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import au.curatedtech.musictheorymaster.model.FiguredBassCatalog
import au.curatedtech.musictheorymaster.model.FiguredBassMode
import au.curatedtech.musictheorymaster.model.FiguredBassQuestion
import au.curatedtech.musictheorymaster.ui.components.CadenceCard
import au.curatedtech.musictheorymaster.ui.components.CadenceTagChip
import au.curatedtech.musictheorymaster.ui.components.SegmentedStepBar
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
import au.curatedtech.musictheorymaster.ui.theme.JetBrainsMonoFontFamily

@Composable
fun FiguredBassSection(
    onPlayProgression: (List<List<Int>>, Int) -> Unit = { _, _ -> },
    onPlaySuccessChime: () -> Unit = {},
    onPlayErrorTone: () -> Unit = {},
    onRecordXpBonus: (Int) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val haptics = rememberCadenceHaptics()
    var activeMode by remember { mutableStateOf(FiguredBassMode.Realization) }
    val deck = remember(activeMode) { FiguredBassCatalog.questionsFor(activeMode) }
    var questionIdx by remember(activeMode) { mutableIntStateOf(0) }
    var selectedIdx by remember(activeMode, questionIdx) { mutableStateOf<Int?>(null) }
    var verified by remember(activeMode, questionIdx) { mutableStateOf<Boolean?>(null) }
    var awardedIds by remember { mutableStateOf(emptySet<String>()) }
    var score by remember(activeMode) { mutableIntStateOf(0) }

    val q = deck[questionIdx.coerceIn(0, deck.lastIndex)]

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // Mode Switch: Figured Bass | 4-Bar Excerpts
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(CadenceSurfaceRecessed)
                .border(1.dp, CadenceCardBorder, RoundedCornerShape(10.dp))
                .padding(3.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            FiguredBassMode.entries.forEach { mode ->
                val selected = activeMode == mode
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (selected) CadencePrimary.copy(alpha = 0.22f) else Color.Transparent)
                        .border(
                            1.dp,
                            if (selected) CadencePrimary.copy(alpha = 0.55f) else Color.Transparent,
                            RoundedCornerShape(8.dp),
                        )
                        .clickable {
                            haptics.keyTap()
                            activeMode = mode
                        }
                        .padding(vertical = 7.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = mode.label,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        ),
                        color = if (selected) CadencePrimary else CadenceOnSurfaceVariant,
                    )
                }
            }
        }

        CadenceCard(borderColor = CadenceSecondary.copy(alpha = 0.38f)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (activeMode == FiguredBassMode.Realization) {
                            "FIGURED BASS REALIZATION"
                        } else {
                            "CLASSICAL CHORALE & SONATA EXCERPTS"
                        },
                        style = MaterialTheme.typography.labelSmall.copy(
                            letterSpacing = 0.8.sp,
                            fontWeight = FontWeight.Bold,
                        ),
                        color = CadenceSecondary,
                    )
                    Text(
                        text = "Grade ${q.grade} • ${q.keyLabel}",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = CadenceOnSurface,
                    )
                }
                CadenceTagChip(text = "$score/${deck.size} Score", accent = CadenceAmberGold)
            }

            Spacer(modifier = Modifier.height(10.dp))
            SegmentedStepBar(
                totalSteps = deck.size,
                completedCount = if (verified != null) questionIdx + 1 else questionIdx,
                activeIndex = questionIdx.coerceAtMost(deck.lastIndex),
            )

            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = q.prompt,
                style = MaterialTheme.typography.bodyMedium,
                color = CadenceOnSurface,
            )

            Spacer(modifier = Modifier.height(10.dp))
            FiguredBassStaffView(question = q)

            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = q.excerptCaption,
                style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                color = CadenceOnSurfaceVariant,
            )

            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedButton(
                    onClick = {
                        haptics.keyTap()
                        onPlayProgression(listOf(listOf(q.bassMidi)), 620)
                    },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(10.dp),
                ) {
                    Icon(Icons.Filled.MusicNote, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = "Hear Bass",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        maxLines = 1,
                    )
                }
                Button(
                    onClick = {
                        haptics.keyTap()
                        onPlayProgression(q.chordSequence, q.stepDurationMs)
                    },
                    modifier = Modifier.weight(1.35f),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CadencePrimary,
                        contentColor = CadenceOnPrimary,
                    ),
                ) {
                    Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (activeMode == FiguredBassMode.Realization) "Hear Full Chord" else "Hear Excerpt",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        maxLines = 1,
                    )
                }
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            q.choices.forEachIndexed { idx, label ->
                val isSelected = selectedIdx == idx
                val isCorrectChoice = idx == q.correctIndex
                val bgColor = when {
                    verified != null && isCorrectChoice -> CadenceEmerald.copy(alpha = 0.18f)
                    verified == false && isSelected && !isCorrectChoice -> CadenceErrorVivid.copy(alpha = 0.18f)
                    isSelected -> CadenceSelectedTint
                    else -> CadenceSurfaceFloating
                }
                val borderColor = when {
                    verified != null && isCorrectChoice -> CadenceEmerald
                    verified == false && isSelected && !isCorrectChoice -> CadenceErrorVivid
                    isSelected -> CadencePrimary
                    else -> CadenceCardBorder
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(bgColor)
                        .border(1.2.dp, borderColor, RoundedCornerShape(12.dp))
                        .clickable(enabled = verified == null) {
                            haptics.keyTap()
                            selectedIdx = idx
                            val ok = idx == q.correctIndex
                            verified = ok
                            if (ok) {
                                score += 1
                                onPlaySuccessChime()
                                if (q.id !in awardedIds) {
                                    awardedIds = awardedIds + q.id
                                    onRecordXpBonus(10)
                                }
                            } else {
                                onPlayErrorTone()
                            }
                        }
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontWeight = if (isSelected || (verified != null && isCorrectChoice)) FontWeight.Bold else FontWeight.Medium,
                        ),
                        color = CadenceOnSurface,
                    )
                }
            }
        }

        if (verified != null) {
            CadenceCard(
                borderColor = if (verified == true) CadenceEmerald.copy(alpha = 0.5f) else CadenceAmberGold.copy(alpha = 0.5f),
            ) {
                Text(
                    text = if (verified == true) "Correct! +10 XP Harmonic Analysis" else "Check Voice-Leading Resolution",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = if (verified == true) CadenceEmerald else CadenceAmberGold,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = q.explanation,
                    style = MaterialTheme.typography.bodySmall,
                    color = CadenceOnSurfaceVariant,
                )
                Spacer(modifier = Modifier.height(10.dp))
                Button(
                    onClick = {
                        haptics.keyTap()
                        questionIdx = (questionIdx + 1) % deck.size
                        if (questionIdx == 0) score = 0
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CadenceSecondary,
                        contentColor = CadenceOnPrimary,
                    ),
                ) {
                    Text(
                        text = if (questionIdx < deck.lastIndex) "Next Question" else "Restart Deck",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    )
                }
            }
        }
    }
}

@Composable
private fun FiguredBassStaffView(
    question: FiguredBassQuestion,
    modifier: Modifier = Modifier,
) {
    val bassMidis = remember(question.id) {
        if (question.mode == FiguredBassMode.ClassicalExcerpts && question.chordSequence.size > 1) {
            question.chordSequence.map { chord -> chord.minOrNull() ?: question.bassMidi }
        } else {
            listOf(question.bassMidi)
        }
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(CadenceSurfaceContainerLowest)
            .border(1.dp, CadenceCardBorder, RoundedCornerShape(12.dp))
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .clip(RoundedCornerShape(9.dp))
                .background(CadenceSurfaceRecessed)
                .border(1.dp, CadencePrimary.copy(alpha = 0.45f), RoundedCornerShape(9.dp))
                .padding(horizontal = 10.dp, vertical = 8.dp),
        ) {
            Text(
                text = "BASS ${question.bassNoteName}",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = JetBrainsMonoFontFamily,
                ),
                color = CadenceSecondary,
            )
            Spacer(modifier = Modifier.height(4.dp))
            question.figures.forEach { fig ->
                Text(
                    text = fig,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                    ),
                    color = CadenceAmberGold,
                )
            }
        }

        Box(
            modifier = Modifier
                .weight(1f)
                .height(86.dp),
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val leftPad = 24.dp.toPx()
                val rightPad = 12.dp.toPx()
                val staffSpan = size.height * 0.56f
                val topY = (size.height - staffSpan) * 0.48f
                val stepY = staffSpan / 8f // half-space diatonic step
                val lineColor = CadenceStaveLine
                val clefColor = CadenceSecondary
                val noteColor = CadencePrimary

                // 5 Bass Staff Lines (from top A3 down to bottom G2)
                for (line in 0..4) {
                    val y = topY + line * (stepY * 2f)
                    drawLine(
                        color = lineColor,
                        start = Offset(4.dp.toPx(), y),
                        end = Offset(size.width - rightPad, y),
                        strokeWidth = 1.4.dp.toPx(),
                    )
                }

                // Stylized Bass Clef F-line dots (line index 1 = F3)
                val fLineY = topY + stepY * 2f
                drawCircle(
                    color = clefColor,
                    radius = 4.2.dp.toPx(),
                    center = Offset(11.dp.toPx(), fLineY),
                )
                drawCircle(
                    color = clefColor,
                    radius = 1.8.dp.toPx(),
                    center = Offset(18.dp.toPx(), fLineY - stepY * 0.8f),
                )
                drawCircle(
                    color = clefColor,
                    radius = 1.8.dp.toPx(),
                    center = Offset(18.dp.toPx(), fLineY + stepY * 0.8f),
                )

                val usableW = (size.width - leftPad - rightPad).coerceAtLeast(1f)
                val count = bassMidis.size.coerceAtLeast(1)
                bassMidis.forEachIndexed { idx, midi ->
                    val cx = if (count == 1) {
                        leftPad + usableW * 0.45f
                    } else {
                        leftPad + ((idx + 0.5f) / count) * usableW
                    }
                    // Map MIDI 43 (G2) -> bottom line (topY + 8*stepY), F3 (53) -> 2*stepY
                    val diatonicStepAboveG2 = bassMidiToDiatonicOffsetFromG2(midi)
                    val ny = (topY + (8 - diatonicStepAboveG2) * stepY).coerceIn(topY - stepY, topY + 10 * stepY)

                    // Optional ledger lines above/below
                    if (ny <= topY - stepY * 1.5f) {
                        drawLine(lineColor, Offset(cx - 8.dp.toPx(), topY - stepY * 2f), Offset(cx + 8.dp.toPx(), topY - stepY * 2f), 1.3.dp.toPx())
                    }
                    if (ny >= topY + stepY * 9.5f) {
                        drawLine(lineColor, Offset(cx - 8.dp.toPx(), topY + stepY * 10f), Offset(cx + 8.dp.toPx(), topY + stepY * 10f), 1.3.dp.toPx())
                    }

                    drawOval(
                        color = noteColor,
                        topLeft = Offset(cx - 5.5.dp.toPx(), ny - 3.8.dp.toPx()),
                        size = Size(11.dp.toPx(), 7.6.dp.toPx()),
                    )
                    drawLine(
                        color = noteColor,
                        start = Offset(cx + 4.8.dp.toPx(), ny),
                        end = Offset(cx + 4.8.dp.toPx(), ny - 22.dp.toPx()),
                        strokeWidth = 1.8.dp.toPx(),
                    )
                }
            }
        }
    }
}

private fun bassMidiToDiatonicOffsetFromG2(midi: Int): Int {
    val pitchClassOffsets = intArrayOf(0, 0, 1, 1, 2, 3, 3, 4, 4, 5, 5, 6) // C..B in diatonic steps
    val oct = (midi / 12) - 1
    val stepInOct = pitchClassOffsets[(midi % 12 + 12) % 12]
    val c4Offset = oct * 7 + stepInOct
    val g2Oct = (43 / 12) - 1
    val g2Step = pitchClassOffsets[43 % 12]
    return c4Offset - (g2Oct * 7 + g2Step)
}
