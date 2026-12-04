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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import au.curatedtech.musictheorymaster.model.NonChordToneCatalog
import au.curatedtech.musictheorymaster.model.NonChordToneQuestion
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
fun NonChordToneSection(
    onPlayProgression: (List<List<Int>>, Int) -> Unit = { _, _ -> },
    onPlaySuccessChime: () -> Unit = {},
    onPlayErrorTone: () -> Unit = {},
    onRecordXpBonus: (Int) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val haptics = rememberCadenceHaptics()
    val deck = NonChordToneCatalog.questions
    var questionIdx by remember { mutableIntStateOf(0) }
    var selectedIdx by remember(questionIdx) { mutableStateOf<Int?>(null) }
    var verified by remember(questionIdx) { mutableStateOf<Boolean?>(null) }
    var awardedIds by remember { mutableStateOf(emptySet<String>()) }
    var score by remember { mutableIntStateOf(0) }
    var nctSubTab by remember { mutableIntStateOf(0) }

    val q = deck[questionIdx.coerceIn(0, deck.lastIndex)]

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(CadenceSurfaceRecessed)
                .border(1.dp, CadenceCardBorder, RoundedCornerShape(10.dp))
                .padding(3.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            listOf("Non-Chord Tones", "Sequences & Pedals", "Suspensions").forEachIndexed { idx, label ->
                val sel = nctSubTab == idx
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (sel) CadenceSelectedTint else CadenceSurfaceRecessed)
                        .border(1.dp, if (sel) CadenceSecondary else CadenceSurfaceRecessed, RoundedCornerShape(8.dp))
                        .clickable {
                            haptics.keyTap()
                            nctSubTab = idx
                        }
                        .padding(horizontal = 3.dp, vertical = 8.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp, fontWeight = FontWeight.Bold),
                        color = if (sel) CadenceSecondary else CadenceOnSurfaceVariant,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }

        if (nctSubTab == 1) {
            HarmonicSequenceSection(
                onPlayProgression = onPlayProgression,
                onPlaySuccessChime = onPlaySuccessChime,
                onPlayErrorTone = onPlayErrorTone,
                onRecordXpBonus = onRecordXpBonus,
            )
        } else if (nctSubTab == 2) {
            SuspensionChainSection(
                onPlayProgression = onPlayProgression,
                onPlaySuccessChime = onPlaySuccessChime,
                onPlayErrorTone = onPlayErrorTone,
                onRecordXpBonus = onRecordXpBonus,
            )
        } else {
            CadenceCard(borderColor = CadencePrimary.copy(alpha = 0.35f)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "NON-CHORD TONE & EMBELLISHMENT TRAINER",
                        style = MaterialTheme.typography.labelSmall.copy(
                            letterSpacing = 0.8.sp,
                            fontWeight = FontWeight.Bold,
                        ),
                        color = CadencePrimary,
                    )
                    Text(
                        text = "Grade ${q.grade} • ${q.keyLabel} — ${q.title}",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = CadenceOnSurface,
                    )
                }
                CadenceTagChip(text = "$score/${deck.size} Solved", accent = CadenceSecondary)
            }

            Spacer(modifier = Modifier.height(10.dp))
            SegmentedStepBar(
                totalSteps = deck.size,
                completedCount = if (verified != null) questionIdx + 1 else questionIdx,
                activeIndex = questionIdx.coerceAtMost(deck.lastIndex),
            )

            Spacer(modifier = Modifier.height(10.dp))
            NonChordToneScoreCanvas(
                question = q,
                revealSuspensionTag = verified != null,
            )

            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Identify the amber-highlighted ornamentation note inside this harmonic phrase.",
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
                        onPlayProgression(NonChordToneCatalog.buildFullPlaybackEvents(q), 520)
                    },
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CadencePrimary,
                        contentColor = CadenceOnPrimary,
                    ),
                ) {
                    Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = null, modifier = Modifier.size(15.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Hear With Chords",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                        ),
                        maxLines = 1,
                    )
                }
                OutlinedButton(
                    onClick = {
                        haptics.keyTap()
                        onPlayProgression(NonChordToneCatalog.buildIsolatedMelodyEvents(q), 460)
                    },
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp),
                    shape = RoundedCornerShape(10.dp),
                ) {
                    Icon(Icons.Filled.MusicNote, contentDescription = null, modifier = Modifier.size(15.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Isolate Resolution",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                        ),
                        maxLines = 1,
                    )
                }
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            q.choices.forEachIndexed { idx, kind ->
                val isSelected = selectedIdx == idx
                val isCorrectChoice = kind == q.kind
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
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(bgColor)
                        .border(1.2.dp, borderColor, RoundedCornerShape(12.dp))
                        .clickable(enabled = verified == null) {
                            haptics.keyTap()
                            selectedIdx = idx
                            val ok = isCorrectChoice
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
                        .padding(horizontal = 12.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    CadenceTagChip(
                        text = kind.code,
                        accent = if (verified != null && isCorrectChoice) CadenceEmerald else CadenceSecondary,
                    )
                    Text(
                        text = kind.label,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontWeight = if (isSelected || (verified != null && isCorrectChoice)) FontWeight.Bold else FontWeight.Medium,
                        ),
                        color = CadenceOnSurface,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }

        if (verified != null) {
            CadenceCard(
                borderColor = if (verified == true) CadenceEmerald.copy(alpha = 0.5f) else CadenceAmberGold.copy(alpha = 0.5f),
            ) {
                Text(
                    text = "${q.kind.code} • ${q.kind.label}",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = if (verified == true) CadenceEmerald else CadenceAmberGold,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = q.kind.approachResolutionRule,
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = CadenceSecondary,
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
                        text = if (questionIdx < deck.lastIndex) "Next Phrase" else "Restart Deck",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    )
                }
            }
        }
        }
    }
}

@Composable
private fun NonChordToneScoreCanvas(
    question: NonChordToneQuestion,
    revealSuspensionTag: Boolean,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(CadenceSurfaceContainerLowest)
            .border(1.dp, CadenceCardBorder, RoundedCornerShape(12.dp))
            .padding(horizontal = 12.dp, vertical = 10.dp),
    ) {
        // Chord symbol row aligned above notes
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.SpaceAround,
        ) {
            question.events.forEachIndexed { idx, ev ->
                val isTarget = idx == question.nctNoteIndex
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = ev.chordSymbol,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.Bold,
                        ),
                        color = CadenceSecondary,
                        textAlign = TextAlign.Center,
                    )
                    if (isTarget) {
                        val tag = if (revealSuspensionTag && ev.suspensionTag.isNotBlank()) {
                            "NCT (${ev.suspensionTag})"
                        } else {
                            "NCT ?"
                        }
                        Text(
                            text = tag,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 9.sp,
                                fontWeight = FontWeight.ExtraBold,
                            ),
                            color = CadenceAmberGold,
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(84.dp),
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val leftPad = 16.dp.toPx()
                val rightPad = 16.dp.toPx()
                val staffSpan = size.height * 0.56f
                val topY = (size.height - staffSpan) * 0.52f
                val stepY = staffSpan / 8f
                val lineColor = CadenceStaveLine
                val noteColor = CadenceOnSurface
                val nctColor = CadenceAmberGold

                // Treble 5 lines (top F5 down to bottom E4)
                for (line in 0..4) {
                    val y = topY + line * (stepY * 2f)
                    drawLine(lineColor, Offset(4.dp.toPx(), y), Offset(size.width - 4.dp.toPx(), y), 1.4.dp.toPx())
                }

                val usableW = (size.width - leftPad - rightPad).coerceAtLeast(1f)
                val count = question.events.size.coerceAtLeast(1)
                val points = question.events.mapIndexed { idx, ev ->
                    val cx = leftPad + ((idx + 0.5f) / count) * usableW
                    val offsetFromE4 = trebleMidiToDiatonicOffsetFromE4(ev.melodyMidi)
                    val cy = (topY + (8 - offsetFromE4) * stepY).coerceIn(topY - stepY * 2f, topY + 10 * stepY)
                    cx to cy
                }

                // Subtle contour line connecting melody notes
                for (idx in 0 until points.lastIndex) {
                    drawLine(
                        color = CadencePrimary.copy(alpha = 0.35f),
                        start = Offset(points[idx].first, points[idx].second),
                        end = Offset(points[idx + 1].first, points[idx + 1].second),
                        strokeWidth = 2.dp.toPx(),
                    )
                }

                points.forEachIndexed { idx, (cx, ny) ->
                    val isTarget = idx == question.nctNoteIndex
                    val fillColor = if (isTarget) nctColor else noteColor
                    if (isTarget) {
                        drawCircle(
                            color = nctColor.copy(alpha = 0.25f),
                            radius = 12.dp.toPx(),
                            center = Offset(cx, ny),
                        )
                    }
                    if (ny >= topY + stepY * 9.5f) {
                        drawLine(lineColor, Offset(cx - 8.dp.toPx(), topY + stepY * 10f), Offset(cx + 8.dp.toPx(), topY + stepY * 10f), 1.3.dp.toPx())
                    }
                    drawOval(
                        color = fillColor,
                        topLeft = Offset(cx - 5.5.dp.toPx(), ny - 3.8.dp.toPx()),
                        size = Size(11.dp.toPx(), 7.6.dp.toPx()),
                    )
                    drawLine(
                        color = fillColor,
                        start = Offset(cx - 4.8.dp.toPx(), ny),
                        end = Offset(cx - 4.8.dp.toPx(), ny + 22.dp.toPx()),
                        strokeWidth = 1.7.dp.toPx(),
                    )
                }
            }
        }
    }
}

private fun trebleMidiToDiatonicOffsetFromE4(midi: Int): Int {
    val pitchClassOffsets = intArrayOf(0, 0, 1, 1, 2, 3, 3, 4, 4, 5, 5, 6)
    val oct = (midi / 12) - 1
    val stepInOct = pitchClassOffsets[(midi % 12 + 12) % 12]
    val e4Oct = (64 / 12) - 1
    val e4Step = pitchClassOffsets[64 % 12]
    return (oct * 7 + stepInOct) - (e4Oct * 7 + e4Step)
}
