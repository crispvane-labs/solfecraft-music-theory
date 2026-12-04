package au.curatedtech.musictheorymaster.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import au.curatedtech.musictheorymaster.audio.ExpressiveNoteEvent
import au.curatedtech.musictheorymaster.model.MeterBeamingCatalog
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
import au.curatedtech.musictheorymaster.ui.theme.CadenceSurfaceFloating
import au.curatedtech.musictheorymaster.ui.theme.CadenceSurfaceRecessed
import au.curatedtech.musictheorymaster.ui.theme.JetBrainsMonoFontFamily

@Composable
fun MeterBeamingSection(
    onPlayPulseSequence: (List<List<Int>>, Int) -> Unit = { _, _ -> },
    onPlayExpressiveDemo: (List<ExpressiveNoteEvent>) -> Unit = {},
    onPlaySuccessChime: () -> Unit = {},
    onPlayErrorTone: () -> Unit = {},
    onRecordXpBonus: (Int) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val haptics = rememberCadenceHaptics()
    val deck = MeterBeamingCatalog.questions
    var questionIdx by remember { mutableIntStateOf(0) }
    var selectedIdx by remember(questionIdx) { mutableStateOf<Int?>(null) }
    var verified by remember(questionIdx) { mutableStateOf<Boolean?>(null) }
    var score by remember { mutableIntStateOf(0) }
    var showConductingLab by remember { mutableStateOf(false) }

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
            listOf(false to "Meter & Beaming", true to "Conducting & Rubato").forEach { (isCond, label) ->
                val sel = showConductingLab == isCond
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (sel) CadenceSelectedTint else CadenceSurfaceRecessed)
                        .border(1.dp, if (sel) CadenceSecondary else CadenceSurfaceRecessed, RoundedCornerShape(8.dp))
                        .clickable {
                            haptics.keyTap()
                            showConductingLab = isCond
                        }
                        .padding(vertical = 8.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = if (sel) CadenceSecondary else CadenceOnSurfaceVariant,
                        maxLines = 1,
                    )
                }
            }
        }

        if (showConductingLab) {
            ConductingRubatoSection(
                onPlayExpressiveDemo = onPlayExpressiveDemo,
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
                        text = "METER, RESTS & BEAMING LAB",
                        style = MaterialTheme.typography.labelSmall.copy(
                            letterSpacing = 0.8.sp,
                            fontWeight = FontWeight.Bold,
                        ),
                        color = CadenceSecondary,
                    )
                    Text(
                        text = "Grade ${q.grade} • ${q.topic.label}",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = CadenceOnSurface,
                    )
                }
                CadenceTagChip(text = "${score}/${deck.size} Hits", accent = CadenceAmberGold)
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
            Spacer(modifier = Modifier.height(8.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(CadenceSurfaceRecessed)
                    .border(1.dp, CadenceCardBorder, RoundedCornerShape(10.dp))
                    .padding(horizontal = 12.dp, vertical = 10.dp),
            ) {
                Text(
                    text = q.notationSummary,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.Bold,
                    ),
                    color = CadencePrimary,
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Button(
                onClick = {
                    haptics.keyTap()
                    onPlayPulseSequence(q.audioPulseSequence, q.stepDurationMs)
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = CadencePrimary,
                    contentColor = CadenceOnPrimary,
                ),
            ) {
                Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Hear ${q.meter.label} Accent Pulse",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                )
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            q.choices.forEachIndexed { idx, choice ->
                val isSelected = selectedIdx == idx
                val showOk = verified != null && idx == q.correctIndex
                val showErr = verified == false && isSelected && idx != q.correctIndex
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            when {
                                showOk -> CadenceEmerald.copy(alpha = 0.16f)
                                showErr -> CadenceErrorVivid.copy(alpha = 0.16f)
                                isSelected -> CadenceSelectedTint
                                else -> CadenceSurfaceFloating
                            },
                        )
                        .border(
                            width = if (isSelected || showOk || showErr) 1.5.dp else 1.dp,
                            color = when {
                                showOk -> CadenceEmerald
                                showErr -> CadenceErrorVivid
                                isSelected -> CadencePrimary
                                else -> CadenceCardBorder
                            },
                            shape = RoundedCornerShape(12.dp),
                        )
                        .clickable(enabled = verified == null) {
                            haptics.keyTap()
                            selectedIdx = idx
                        }
                        .padding(horizontal = 12.dp, vertical = 12.dp),
                ) {
                    Text(
                        text = choice,
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = when {
                            showOk -> CadenceEmerald
                            showErr -> CadenceErrorVivid
                            isSelected -> CadencePrimary
                            else -> CadenceOnSurface
                        },
                    )
                }
            }
        }

        Button(
            onClick = {
                if (verified == null) {
                    val pick = selectedIdx ?: return@Button
                    val ok = pick == q.correctIndex
                    verified = ok
                    if (ok) {
                        score += 1
                        haptics.confirm()
                        onPlaySuccessChime()
                        onRecordXpBonus(12)
                    } else {
                        haptics.reject()
                        onPlayErrorTone()
                    }
                } else {
                    questionIdx = (questionIdx + 1) % deck.size
                }
            },
            enabled = verified != null || selectedIdx != null,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = if (verified != null) CadenceSecondary else CadencePrimary,
                contentColor = CadenceOnPrimary,
            ),
        ) {
            Text(
                text = if (verified == null) "Check Grouping Rule" else "Next Question",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
            )
        }

        if (verified != null) {
            CadenceCard(
                borderColor = if (verified == true) CadenceEmerald.copy(alpha = 0.4f) else CadenceAmberGold.copy(alpha = 0.45f),
            ) {
                Text(
                    text = q.explanation,
                    style = MaterialTheme.typography.bodySmall,
                    color = CadenceOnSurfaceVariant,
                )
            }
        }
    }
}
