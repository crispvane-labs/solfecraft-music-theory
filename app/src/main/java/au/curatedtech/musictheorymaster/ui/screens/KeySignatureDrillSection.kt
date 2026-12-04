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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import au.curatedtech.musictheorymaster.model.KeySigDrillMode
import au.curatedtech.musictheorymaster.model.KeySignatureCatalog
import au.curatedtech.musictheorymaster.model.KeySignatureSpec
import au.curatedtech.musictheorymaster.model.StaffClefMode
import au.curatedtech.musictheorymaster.ui.components.CadenceCard
import au.curatedtech.musictheorymaster.ui.components.CadenceTagChip
import au.curatedtech.musictheorymaster.ui.components.KeySignatureStaveCanvas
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
import au.curatedtech.musictheorymaster.ui.theme.CadenceSurfaceContainerHigh
import au.curatedtech.musictheorymaster.ui.theme.CadenceSurfaceFloating
import au.curatedtech.musictheorymaster.ui.theme.CadenceSurfaceRecessed

@Composable
fun KeySignatureDrillSection(
    initialClefMode: StaffClefMode = StaffClefMode.Treble,
    onAuditionTonic: (List<Int>) -> Unit,
    onPlaySuccessChime: () -> Unit,
    onPlayErrorTone: () -> Unit,
    onRecordKeySigResult: (KeySignatureSpec, Boolean, Int) -> Unit,
) {
    val haptics = rememberCadenceHaptics()
    var mode by remember { mutableStateOf(KeySigDrillMode.Major) }
    var clefMode by remember(initialClefMode) {
        mutableStateOf(
            if (initialClefMode == StaffClefMode.GrandStaff) StaffClefMode.Treble else initialClefMode,
        )
    }
    val deck = remember(mode) { KeySignatureCatalog.buildDrillDeck(mode, questionCount = 10) }

    var questionIdx by remember(mode) { mutableIntStateOf(0) }
    var score by remember(mode) { mutableIntStateOf(0) }
    var selectedChoice by remember(mode) { mutableStateOf<String?>(null) }
    var feedbackCorrect by remember(mode) { mutableStateOf<Boolean?>(null) }

    val question = deck[questionIdx.coerceIn(0, deck.lastIndex)]
    val isFinished = feedbackCorrect != null && questionIdx >= deck.lastIndex

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        // Controls Card
        CadenceCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "KEY SIGNATURE FLASH DRILL",
                    style = MaterialTheme.typography.labelSmall.copy(
                        letterSpacing = 0.7.sp,
                        fontWeight = FontWeight.Bold,
                    ),
                    color = CadenceSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                Spacer(modifier = Modifier.width(8.dp))
                CadenceTagChip(
                    text = "Score $score/${deck.size}",
                    accent = CadenceAmberGold,
                )
            }
            Spacer(modifier = Modifier.height(10.dp))

            // Mode strip (Major | Rel. Minor | Mixed)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(CadenceSurfaceRecessed)
                    .border(1.dp, CadenceCardBorder, RoundedCornerShape(10.dp))
                    .padding(3.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                KeySigDrillMode.entries.forEach { entry ->
                    val selected = mode == entry
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(7.dp))
                            .background(if (selected) CadencePrimary.copy(alpha = 0.22f) else Color.Transparent)
                            .border(
                                1.dp,
                                if (selected) CadencePrimary.copy(alpha = 0.6f) else Color.Transparent,
                                RoundedCornerShape(7.dp),
                            )
                            .clickable {
                                haptics.keyTap()
                                mode = entry
                            }
                            .padding(vertical = 7.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = entry.label,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            ),
                            color = if (selected) CadencePrimary else CadenceOnSurfaceVariant,
                            maxLines = 1,
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Clef strip (Treble | Bass | Alto | Tenor)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(CadenceSurfaceRecessed)
                    .border(1.dp, CadenceCardBorder, RoundedCornerShape(10.dp))
                    .padding(3.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                listOf(
                    StaffClefMode.Treble,
                    StaffClefMode.Bass,
                    StaffClefMode.Alto,
                    StaffClefMode.Tenor,
                ).forEach { clef ->
                    val selected = clefMode == clef
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(7.dp))
                            .background(if (selected) CadenceSecondary.copy(alpha = 0.20f) else Color.Transparent)
                            .border(
                                1.dp,
                                if (selected) CadenceSecondary.copy(alpha = 0.6f) else Color.Transparent,
                                RoundedCornerShape(7.dp),
                            )
                            .clickable {
                                haptics.keyTap()
                                clefMode = clef
                            }
                            .padding(vertical = 6.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = clef.shortLabel,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            ),
                            color = if (selected) CadenceSecondary else CadenceOnSurfaceVariant,
                            maxLines = 1,
                        )
                    }
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "QUESTION ${questionIdx + 1} OF ${deck.size}",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = CadenceSecondary,
                modifier = Modifier.weight(1f),
            )
            CadenceTagChip(
                text = if (question.askRelativeMinor) "Find Relative Minor" else "Find Major Key",
                accent = if (question.askRelativeMinor) CadencePrimary else CadenceSecondary,
            )
        }

        SegmentedStepBar(
            totalSteps = deck.size,
            completedCount = if (feedbackCorrect != null) questionIdx + 1 else questionIdx,
            activeIndex = questionIdx.coerceAtMost(deck.lastIndex),
        )

        KeySignatureStaveCanvas(
            spec = question.spec,
            clefMode = clefMode,
            revealed = feedbackCorrect != null,
            feedbackCorrect = feedbackCorrect,
        )

        // 2x2 Key Answer Grid
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            question.choices.chunked(2).forEach { pair ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(IntrinsicSize.Max),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    pair.forEach { choice ->
                        val isSelected = selectedChoice == choice
                        val isCorrect = feedbackCorrect != null && choice == question.correctChoice
                        val isWrong = feedbackCorrect == false && isSelected && choice != question.correctChoice
                        val accent = when {
                            isCorrect -> CadenceEmerald
                            isWrong -> CadenceErrorVivid
                            isSelected -> CadencePrimary
                            else -> CadenceCardBorder
                        }
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .clip(RoundedCornerShape(14.dp))
                                .background(
                                    when {
                                        isCorrect -> CadenceEmerald.copy(alpha = 0.16f)
                                        isWrong -> CadenceErrorVivid.copy(alpha = 0.16f)
                                        isSelected -> CadenceSelectedTint
                                        else -> CadenceSurfaceFloating.copy(alpha = 0.72f)
                                    },
                                )
                                .border(if (isSelected || isCorrect || isWrong) 1.5.dp else 1.dp, accent, RoundedCornerShape(14.dp))
                                .clickable(enabled = feedbackCorrect == null) {
                                    haptics.keyTap()
                                    selectedChoice = choice
                                }
                                .padding(horizontal = 12.dp, vertical = 14.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = choice,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = when {
                                    isCorrect -> CadenceEmerald
                                    isWrong -> CadenceErrorVivid
                                    isSelected -> CadencePrimary
                                    else -> CadenceOnSurface
                                },
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }
        }

        feedbackCorrect?.let { correct ->
            val accent = if (correct) CadenceEmerald else CadenceErrorVivid
            CadenceCard(borderColor = accent.copy(alpha = 0.55f)) {
                Text(
                    text = if (correct) {
                        "✓ Correct! ${question.spec.majorName} / ${question.spec.minorName} (+12 XP)"
                    } else {
                        "Answer: ${question.correctChoice} (${question.spec.summaryBadge})"
                    },
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = accent,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Relative Pair: ${question.spec.majorName} ↔ ${question.spec.minorName}",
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
                        val root = question.spec.tonicMidi
                        if (correct) {
                            score += 1
                            haptics.confirm()
                            onPlaySuccessChime()
                        } else {
                            haptics.reject()
                            onPlayErrorTone()
                        }
                        onAuditionTonic(listOf(root, root + 4, root + 7))
                        onRecordKeySigResult(question.spec, correct, if (correct) 12 else 0)
                    }
                } else if (isFinished) {
                    haptics.keyTap()
                    questionIdx = 0
                    score = 0
                    selectedChoice = null
                    feedbackCorrect = null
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
                    isFinished -> "Restart Key Signature Drill"
                    feedbackCorrect != null -> "Next Key Signature"
                    selectedChoice == null -> "Select Key Signature Above"
                    else -> "Check Key Signature"
                },
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                modifier = Modifier.padding(vertical = 4.dp),
            )
        }
    }
}
