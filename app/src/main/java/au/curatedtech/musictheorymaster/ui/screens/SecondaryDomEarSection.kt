package au.curatedtech.musictheorymaster.ui.screens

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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import au.curatedtech.musictheorymaster.model.SecondaryDomEarEngine
import au.curatedtech.musictheorymaster.model.SecondaryTonicizationType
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
import au.curatedtech.musictheorymaster.ui.theme.CadenceSurfaceFloating
import au.curatedtech.musictheorymaster.ui.theme.CadenceSurfaceRecessed

@Composable
fun SecondaryDomEarSection(
    onPlaySequence: (List<List<Int>>, Int) -> Unit = { _, _ -> },
    onPlaySuccessChime: () -> Unit = {},
    onPlayErrorTone: () -> Unit = {},
    onRecordOutcome: (Boolean, Int, String, String) -> Unit = { _, _, _, _ -> },
    modifier: Modifier = Modifier,
) {
    val haptics = rememberCadenceHaptics()
    var round by remember { mutableIntStateOf(0) }
    var streak by remember { mutableIntStateOf(0) }
    var correctCount by remember { mutableIntStateOf(0) }
    var selectedOpt by remember(round) { mutableStateOf<SecondaryTonicizationType?>(null) }
    var verified by remember(round) { mutableStateOf<Boolean?>(null) }

    var quizIdx by remember { mutableIntStateOf(0) }
    var selectedQuizOpt by remember(quizIdx) { mutableStateOf<Int?>(null) }
    var quizVerified by remember(quizIdx) { mutableStateOf<Boolean?>(null) }
    val activeQuiz = SecondaryDomEarEngine.quizQuestions[quizIdx % SecondaryDomEarEngine.quizQuestions.size]

    val challenge = remember(round) { SecondaryDomEarEngine.buildChallenge(round) }

    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        CadenceCard(borderColor = CadenceSecondary.copy(alpha = 0.35f)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "SECONDARY DOMINANT & TONICIZATION EAR",
                        style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.8.sp, fontWeight = FontWeight.Bold),
                        color = CadenceSecondary,
                    )
                    Text(
                        text = "Round #${round + 1} • ${challenge.keyLabel}",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = CadenceOnSurface,
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                CadenceTagChip(text = "Streak $streak | ✓$correctCount", accent = CadenceEmerald)
            }

            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Identify the chromatic applied dominant inside I → [Mystery] → Target → I by hearing which degree gets tonicized.",
                style = MaterialTheme.typography.bodySmall,
                color = CadenceOnSurfaceVariant,
            )

            Spacer(modifier = Modifier.height(10.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = {
                        haptics.keyTap()
                        onPlaySequence(challenge.fullProgressionMidis, 78)
                    },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 8.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = CadencePrimary, contentColor = CadenceOnPrimary),
                ) {
                    Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Hear Tonicization", fontSize = 11.5.sp, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
                }
                OutlinedButton(
                    onClick = {
                        haptics.keyTap()
                        onPlaySequence(challenge.targetResolutionCueMidis, 72)
                    },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 8.dp),
                ) {
                    Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = null, modifier = Modifier.size(15.dp), tint = CadenceSecondary)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Cue Resolution Target", fontSize = 11.5.sp, color = CadenceSecondary, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // 3x2 Choice Grid
            challenge.allChoices.chunked(2).forEach { rowItems ->
                Row(modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    rowItems.forEach { opt ->
                        val isTarget = opt == challenge.target
                        val isPicked = selectedOpt == opt
                        val borderCol = when {
                            verified != null && isTarget -> CadenceEmerald
                            verified != null && isPicked && !isTarget -> CadenceErrorVivid
                            isPicked -> CadencePrimary
                            else -> CadenceCardBorder
                        }
                        val bgCol = when {
                            verified != null && isTarget -> CadenceEmerald.copy(alpha = 0.14f)
                            verified != null && isPicked && !isTarget -> CadenceErrorVivid.copy(alpha = 0.12f)
                            isPicked -> CadenceSelectedTint
                            else -> CadenceSurfaceRecessed
                        }
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .background(bgCol)
                                .border(1.dp, borderCol, RoundedCornerShape(10.dp))
                                .clickable(enabled = verified == null) {
                                    haptics.keyTap()
                                    selectedOpt = opt
                                    val ok = isTarget
                                    verified = ok
                                    if (ok) {
                                        streak += 1
                                        correctCount += 1
                                        onPlaySuccessChime()
                                    } else {
                                        streak = 0
                                        onPlayErrorTone()
                                    }
                                    onRecordOutcome(
                                        ok,
                                        18,
                                        "sec_dom_${challenge.target.id}",
                                        challenge.target.romanLabel,
                                    )
                                }
                                .padding(horizontal = 8.dp, vertical = 9.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Text(opt.shortLabel, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = CadenceOnSurface, maxLines = 1)
                            Text(opt.targetQualityLabel, style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp), color = CadenceSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
            }

            if (verified != null) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "${challenge.target.romanLabel} (${challenge.target.chromaticCueTag}): ${challenge.target.explanation}",
                    style = MaterialTheme.typography.bodySmall,
                    color = if (verified == true) CadenceEmerald else CadenceAmberGold,
                )
                Spacer(modifier = Modifier.height(8.dp))
                Button(
                    onClick = {
                        haptics.keyTap()
                        round += 1
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = CadencePrimary, contentColor = CadenceOnPrimary),
                ) {
                    Text("Next Tonicization", fontWeight = FontWeight.Bold)
                }
            }
        }

        // Drill Card
        CadenceCard {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Secondary Dominant Drill", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = CadenceOnSurface)
                CadenceTagChip(text = "Q${(quizIdx % SecondaryDomEarEngine.quizQuestions.size) + 1}/${SecondaryDomEarEngine.quizQuestions.size}", accent = CadenceAmberGold)
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(activeQuiz.prompt, style = MaterialTheme.typography.bodyMedium, color = CadenceOnSurface)
            Spacer(modifier = Modifier.height(8.dp))
            activeQuiz.options.forEachIndexed { optIdx, optText ->
                val isSelected = selectedQuizOpt == optIdx
                val isCorrectOpt = optIdx == activeQuiz.correctIndex
                val borderCol = when {
                    quizVerified != null && isCorrectOpt -> CadenceEmerald
                    quizVerified != null && isSelected && !isCorrectOpt -> CadenceErrorVivid
                    isSelected -> CadencePrimary
                    else -> CadenceCardBorder
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 3.dp)
                        .clip(RoundedCornerShape(9.dp))
                        .background(CadenceSurfaceFloating)
                        .border(1.dp, borderCol, RoundedCornerShape(9.dp))
                        .clickable(enabled = quizVerified == null) {
                            haptics.keyTap()
                            selectedQuizOpt = optIdx
                            val ok = isCorrectOpt
                            quizVerified = ok
                            if (ok) {
                                onPlaySuccessChime()
                                onRecordOutcome(true, 15, "sec_dom_quiz_${quizIdx}", activeQuiz.id)
                            } else {
                                onPlayErrorTone()
                            }
                        }
                        .padding(horizontal = 12.dp, vertical = 9.dp),
                ) {
                    Text(optText, style = MaterialTheme.typography.bodySmall, color = CadenceOnSurface)
                }
            }
            if (quizVerified != null) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(activeQuiz.explanation, style = MaterialTheme.typography.bodySmall, color = if (quizVerified == true) CadenceEmerald else CadenceAmberGold)
                Spacer(modifier = Modifier.height(8.dp))
                Button(
                    onClick = {
                        haptics.keyTap()
                        quizIdx = (quizIdx + 1) % SecondaryDomEarEngine.quizQuestions.size
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = CadencePrimary, contentColor = CadenceOnPrimary),
                ) {
                    Text("Next Dominant Question", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
