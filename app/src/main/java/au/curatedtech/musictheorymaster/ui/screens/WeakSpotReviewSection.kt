package au.curatedtech.musictheorymaster.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import au.curatedtech.musictheorymaster.data.UserProgress
import au.curatedtech.musictheorymaster.data.WeakSpotCategory
import au.curatedtech.musictheorymaster.data.WeakSpotTracker
import au.curatedtech.musictheorymaster.ui.components.CadenceCard
import au.curatedtech.musictheorymaster.ui.components.CadenceTagChip
import au.curatedtech.musictheorymaster.ui.components.KeySignatureStaveCanvas
import au.curatedtech.musictheorymaster.ui.components.SegmentedStepBar
import au.curatedtech.musictheorymaster.ui.components.SingleNoteStaveCanvas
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
import au.curatedtech.musictheorymaster.ui.theme.CadenceSurfaceContainerHigh
import au.curatedtech.musictheorymaster.ui.theme.CadenceSurfaceFloating
import au.curatedtech.musictheorymaster.ui.theme.CadenceSurfaceRecessed

@Composable
fun WeakSpotReviewSection(
    progress: UserProgress,
    onPlayAudioSequence: (List<List<Int>>, Int) -> Unit,
    onPlaySuccessChime: () -> Unit,
    onPlayErrorTone: () -> Unit,
    onRecordWeakSpotOutcome: (String, WeakSpotCategory, String, Boolean) -> Unit,
    onRecordXpBonus: (Int) -> Unit,
) {
    val haptics = rememberCadenceHaptics()
    val dueQueue = progress.dueWeakSpots
    var sessionSeed by remember { mutableIntStateOf(0) }
    val deck = remember(sessionSeed) {
        WeakSpotTracker.buildReviewDeck(progress.weakSpotRecords, maxQuestions = 6)
    }

    var questionIdx by remember(sessionSeed) { mutableIntStateOf(0) }
    var correctCount by remember(sessionSeed) { mutableIntStateOf(0) }
    var selectedChoice by remember(sessionSeed) { mutableStateOf<String?>(null) }
    var feedbackCorrect by remember(sessionSeed) { mutableStateOf<Boolean?>(null) }

    val question = deck[questionIdx.coerceIn(0, deck.lastIndex)]
    val isFinished = feedbackCorrect != null && questionIdx >= deck.lastIndex

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        CadenceCard(borderColor = CadenceSecondary.copy(alpha = 0.35f)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(
                        imageVector = Icons.Filled.AutoAwesome,
                        contentDescription = null,
                        tint = CadenceSecondary,
                        modifier = Modifier.size(16.dp),
                    )
                    Text(
                        text = "2-MIN WEAK SPOT REVIEW",
                        style = MaterialTheme.typography.labelSmall.copy(
                            letterSpacing = 0.7.sp,
                            fontWeight = FontWeight.Bold,
                        ),
                        color = CadenceSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                CadenceTagChip(
                    text = if (dueQueue.isNotEmpty()) "${dueQueue.size} Due" else "Mixed Refresher",
                    accent = if (dueQueue.isNotEmpty()) CadenceAmberGold else CadenceEmerald,
                )
            }

            if (dueQueue.isNotEmpty()) {
                Spacer(modifier = Modifier.height(10.dp))
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    dueQueue.take(3).forEach { item ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(9.dp))
                                .background(CadenceSurfaceRecessed)
                                .border(1.dp, CadenceCardBorder, RoundedCornerShape(9.dp))
                                .padding(horizontal = 10.dp, vertical = 7.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "${item.category.label}: ${item.label}",
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                color = CadenceOnSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f),
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "${item.consecutiveCorrect}/2 streak",
                                style = MaterialTheme.typography.labelSmall,
                                color = CadenceAmberGold,
                            )
                        }
                    }
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "ITEM ${questionIdx + 1} OF ${deck.size}  •  ${question.promptTitle}",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = CadenceSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            Spacer(modifier = Modifier.width(8.dp))
            CadenceTagChip(text = question.category.label, accent = CadencePrimary)
        }

        SegmentedStepBar(
            totalSteps = deck.size,
            completedCount = if (feedbackCorrect != null) questionIdx + 1 else questionIdx,
            activeIndex = questionIdx.coerceAtMost(deck.lastIndex),
        )

        CadenceCard {
            Text(
                text = question.promptSubtitle,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = CadenceOnSurface,
            )
            Spacer(modifier = Modifier.height(10.dp))

            question.staffNoteId?.let { noteId ->
                SingleNoteStaveCanvas(
                    targetNoteId = noteId,
                    feedbackCorrect = feedbackCorrect,
                    clefMode = question.staffClef,
                )
            }
            question.keySignatureSpec?.let { spec ->
                KeySignatureStaveCanvas(
                    spec = spec,
                    revealed = feedbackCorrect != null,
                    feedbackCorrect = feedbackCorrect,
                )
            }
            question.audioSequenceMidi?.let { seq ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(CadencePrimary.copy(alpha = 0.16f))
                        .border(1.dp, CadencePrimary.copy(alpha = 0.45f), RoundedCornerShape(12.dp))
                        .clickable {
                            haptics.tick()
                            onPlayAudioSequence(seq, 500)
                        }
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                        contentDescription = null,
                        tint = CadencePrimary,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Play Audio Prompt",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = CadencePrimary,
                    )
                }
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            question.choices.chunked(2).forEach { pair ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(IntrinsicSize.Max),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    pair.forEach { choice ->
                        val isSelected = selectedChoice == choice
                        val isCorrectChoice = feedbackCorrect != null && choice == question.correctChoice
                        val isWrongChoice = feedbackCorrect == false && isSelected && choice != question.correctChoice
                        val accent = when {
                            isCorrectChoice -> CadenceEmerald
                            isWrongChoice -> CadenceErrorVivid
                            isSelected -> CadencePrimary
                            else -> CadenceCardBorder
                        }
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    when {
                                        isCorrectChoice -> CadenceEmerald.copy(alpha = 0.16f)
                                        isWrongChoice -> CadenceErrorVivid.copy(alpha = 0.16f)
                                        isSelected -> CadenceSelectedTint
                                        else -> CadenceSurfaceFloating.copy(alpha = 0.72f)
                                    },
                                )
                                .border(if (isSelected || isCorrectChoice || isWrongChoice) 1.5.dp else 1.dp, accent, RoundedCornerShape(12.dp))
                                .clickable(enabled = feedbackCorrect == null) {
                                    haptics.keyTap()
                                    selectedChoice = choice
                                }
                                .padding(horizontal = 10.dp, vertical = 12.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = choice,
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = when {
                                    isCorrectChoice -> CadenceEmerald
                                    isWrongChoice -> CadenceErrorVivid
                                    isSelected -> CadencePrimary
                                    else -> CadenceOnSurface
                                },
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }
        }

        feedbackCorrect?.let { correct ->
            val accent = if (correct) CadenceEmerald else CadenceAmberGold
            CadenceCard(borderColor = accent.copy(alpha = 0.55f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(
                        imageVector = Icons.Filled.CheckCircle,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(16.dp),
                    )
                    Text(
                        text = if (correct) "Nice! +15 XP • Weak-spot streak +1" else "Keep practicing: ${question.correctChoice}",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = accent,
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = question.explanation,
                    style = MaterialTheme.typography.bodySmall,
                    color = CadenceOnSurfaceVariant,
                )
            }
        }

        Button(
            onClick = {
                val chosen = selectedChoice
                if (feedbackCorrect == null) {
                    if (chosen != null) {
                        val correct = chosen == question.correctChoice
                        feedbackCorrect = correct
                        if (correct) {
                            correctCount += 1
                            haptics.confirm()
                            onPlaySuccessChime()
                            onRecordXpBonus(15)
                        } else {
                            haptics.reject()
                            onPlayErrorTone()
                        }
                        onRecordWeakSpotOutcome(
                            question.itemKey,
                            question.category,
                            question.promptTitle,
                            correct,
                        )
                    }
                } else if (isFinished) {
                    haptics.keyTap()
                    sessionSeed += 1
                } else {
                    haptics.keyTap()
                    questionIdx += 1
                    selectedChoice = null
                    feedbackCorrect = null
                }
            },
            enabled = feedbackCorrect != null || selectedChoice != null,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = CadencePrimary,
                contentColor = CadenceOnPrimary,
                disabledContainerColor = CadenceSurfaceContainerHigh,
                disabledContentColor = CadenceOnSurfaceVariant,
            ),
        ) {
            Text(
                text = when {
                    isFinished -> "Start New Review ($correctCount/${deck.size} Right)"
                    feedbackCorrect != null -> "Next Review Item"
                    selectedChoice == null -> "Select Answer Above"
                    else -> "Check Review Answer"
                },
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                modifier = Modifier.padding(vertical = 4.dp),
            )
        }
    }
}
