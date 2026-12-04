package au.curatedtech.musictheorymaster.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import au.curatedtech.musictheorymaster.data.Sm2Rating
import au.curatedtech.musictheorymaster.data.SpacedRepetitionConfusionEngine
import au.curatedtech.musictheorymaster.ui.components.CadenceCard
import au.curatedtech.musictheorymaster.ui.components.CadenceTagChip
import au.curatedtech.musictheorymaster.ui.components.rememberCadenceHaptics
import au.curatedtech.musictheorymaster.ui.theme.CadenceCardBorder
import au.curatedtech.musictheorymaster.ui.theme.CadenceEmerald
import au.curatedtech.musictheorymaster.ui.theme.CadenceOnPrimary
import au.curatedtech.musictheorymaster.ui.theme.CadenceOnSurface
import au.curatedtech.musictheorymaster.ui.theme.CadenceOnSurfaceVariant
import au.curatedtech.musictheorymaster.ui.theme.CadencePrimary
import au.curatedtech.musictheorymaster.ui.theme.CadenceSecondary
import au.curatedtech.musictheorymaster.ui.theme.CadenceSurfaceFloating
import au.curatedtech.musictheorymaster.ui.theme.CadenceSurfaceRecessed

@Composable
fun SpacedRepetitionConfusionCard(
    modifier: Modifier = Modifier,
) {
    val haptics = rememberCadenceHaptics()
    var cards by remember { mutableStateOf(SpacedRepetitionConfusionEngine.starterCards()) }
    var activeCardIdx by remember { mutableIntStateOf(0) }
    var confusions by remember { mutableStateOf(SpacedRepetitionConfusionEngine.starterConfusions()) }

    val card = cards[activeCardIdx.coerceIn(0, cards.lastIndex)]
    val topPair = SpacedRepetitionConfusionEngine.topConfusions(confusions, limit = 1).firstOrNull()
    val remediationSteps = remember(topPair?.expectedLabel, topPair?.chosenLabel) {
        if (topPair != null) {
            SpacedRepetitionConfusionEngine.buildTwelveKeyRemediationPlan(topPair.expectedLabel, topPair.chosenLabel)
        } else {
            emptyList()
        }
    }

    CadenceCard(
        modifier = modifier,
        borderColor = CadenceEmerald.copy(alpha = 0.32f),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "SM-2 SPACED REPETITION & BLIND SPOTS",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = CadenceEmerald,
                )
                Text(
                    text = "Per-Item SM-2 & Confusion Matrix",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = CadenceOnSurface,
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            CadenceTagChip(text = "Next: ${card.intervalDays}d", accent = CadencePrimary)
        }

        Spacer(modifier = Modifier.height(8.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(CadenceSurfaceFloating)
                .border(1.dp, CadenceCardBorder, RoundedCornerShape(10.dp))
                .padding(10.dp),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    text = "${card.label} (${card.domain})",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = CadenceOnSurface,
                )
                Text(
                    text = "Ease: ${card.easeFactor} • Interval: ${card.intervalDays}d • Reps: ${card.repetitions} • Lapses: ${card.lapses}",
                    style = MaterialTheme.typography.bodySmall,
                    color = CadenceSecondary,
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Sm2Rating.entries.forEach { rating ->
                val isPrimary = rating == Sm2Rating.Good
                if (isPrimary) {
                    Button(
                        onClick = {
                            haptics.keyTap()
                            val updated = cards.toMutableList()
                            updated[activeCardIdx] = SpacedRepetitionConfusionEngine.reviewSm2(card, rating, currentDay = 0)
                            cards = updated
                        },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = CadencePrimary, contentColor = CadenceOnPrimary),
                        contentPadding = PaddingValues(horizontal = 4.dp, vertical = 8.dp),
                    ) {
                        Text(rating.label, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                } else {
                    OutlinedButton(
                        onClick = {
                            haptics.keyTap()
                            val updated = cards.toMutableList()
                            updated[activeCardIdx] = SpacedRepetitionConfusionEngine.reviewSm2(card, rating, currentDay = 0)
                            cards = updated
                            if (rating == Sm2Rating.Again && topPair != null) {
                                confusions = SpacedRepetitionConfusionEngine.recordConfusion(confusions, topPair.expectedLabel, topPair.chosenLabel)
                            }
                        },
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(horizontal = 4.dp, vertical = 8.dp),
                    ) {
                        Text(rating.label, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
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
            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    text = "Local Confusion Matrix (Top Blind Spots)",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = CadenceOnSurface,
                )
                SpacedRepetitionConfusionEngine.topConfusions(confusions, limit = 3).forEach { entry ->
                    Text(
                        text = "• ${entry.expectedLabel} ↔ ${entry.chosenLabel}: ${entry.count} misses",
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.5.sp),
                        color = CadenceOnSurfaceVariant,
                    )
                }
                if (remediationSteps.isNotEmpty()) {
                    Text(
                        text = "12-Key Remediation: ${remediationSteps.take(4).joinToString(" • ")} (+8 keys)",
                        style = MaterialTheme.typography.labelSmall,
                        color = CadenceSecondary,
                    )
                }
            }
        }
    }
}
