package au.curatedtech.musictheorymaster.ui.screens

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
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Lightbulb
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
import au.curatedtech.musictheorymaster.model.HarmonicDictationEngine
import au.curatedtech.musictheorymaster.model.HarmonicDictationEvaluation
import au.curatedtech.musictheorymaster.model.HarmonicDictationTier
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
fun HarmonicDictationSection(
    onPlaySequence: (List<List<Int>>, Int) -> Unit = { _, _ -> },
    onPlaySuccessChime: () -> Unit = {},
    onPlayErrorTone: () -> Unit = {},
    onRecordDictationResult: (Boolean, Int, String) -> Unit = { _, _, _ -> },
    modifier: Modifier = Modifier,
) {
    val haptics = rememberCadenceHaptics()
    var selectedTier by remember { mutableStateOf(HarmonicDictationTier.Diatonic) }
    val tierItems = remember(selectedTier) {
        HarmonicDictationEngine.items.filter { it.tier == selectedTier }
            .ifEmpty { HarmonicDictationEngine.items }
    }
    var itemIdx by remember(selectedTier) { mutableIntStateOf(0) }
    val item = tierItems[itemIdx.coerceIn(0, tierItems.lastIndex)]

    var enteredRomans by remember(item.id) { mutableStateOf<List<String>>(emptyList()) }
    var showBassHint by remember(item.id) { mutableStateOf(false) }
    var evaluation by remember(item.id) { mutableStateOf<HarmonicDictationEvaluation?>(null) }
    var earSubTab by remember { mutableIntStateOf(0) }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            listOf("4-Chord Dictation", "7th Inversion Ear").forEachIndexed { idx, label ->
                val selected = earSubTab == idx
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (selected) CadenceSelectedTint else CadenceSurfaceFloating)
                        .border(1.dp, if (selected) CadencePrimary else CadenceCardBorder, RoundedCornerShape(10.dp))
                        .clickable {
                            haptics.keyTap()
                            earSubTab = idx
                        }
                        .padding(horizontal = 8.dp, vertical = 9.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.5.sp, fontWeight = FontWeight.Bold),
                        color = if (selected) CadencePrimary else CadenceOnSurfaceVariant,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }

        if (earSubTab == 1) {
            SeventhInversionEarSection(
                onPlaySequence = onPlaySequence,
                onPlaySuccessChime = onPlaySuccessChime,
                onPlayErrorTone = onPlayErrorTone,
                onRecordXpBonus = { xp -> onRecordDictationResult(true, xp, "seventh_inv_ear") },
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
                        text = "4-CHORD HARMONIC DICTATION",
                        style = MaterialTheme.typography.labelSmall.copy(
                            letterSpacing = 0.8.sp,
                            fontWeight = FontWeight.Bold,
                        ),
                        color = CadenceSecondary,
                    )
                    Text(
                        text = "${item.title} • ${item.keyLabel}",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = CadenceOnSurface,
                    )
                }
                CadenceTagChip(text = item.keyLabel, accent = CadenceAmberGold)
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                HarmonicDictationTier.entries.forEach { tier ->
                    val selected = tier == selectedTier
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(if (selected) CadenceSelectedTint else CadenceSurfaceFloating)
                            .border(1.dp, if (selected) CadencePrimary else CadenceCardBorder, CircleShape)
                            .clickable {
                                haptics.keyTap()
                                selectedTier = tier
                            }
                            .padding(horizontal = 11.dp, vertical = 6.dp),
                    ) {
                        Text(
                            text = tier.label,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = if (selected) CadencePrimary else CadenceOnSurfaceVariant,
                            maxLines = 1,
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                tierItems.forEachIndexed { idx, candidate ->
                    val selected = idx == itemIdx
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (selected) CadenceSecondary.copy(alpha = 0.16f) else CadenceSurfaceRecessed)
                            .border(1.dp, if (selected) CadenceSecondary else CadenceCardBorder, RoundedCornerShape(8.dp))
                            .clickable {
                                haptics.keyTap()
                                itemIdx = idx
                                onPlaySequence(HarmonicDictationEngine.buildTonicAndProgressionSequence(candidate), 700)
                            }
                            .padding(vertical = 7.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = "Prog ${idx + 1}",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = if (selected) CadenceSecondary else CadenceOnSurfaceVariant,
                            maxLines = 1,
                        )
                    }
                }
            }
        }

        // Roman Numeral Answer Slots & Bass Hint Strip
        CadenceCard {
            Text(
                text = "Listen & build the 4-chord progression (Slot ${enteredRomans.size.coerceAtMost(3) + 1} of 4)",
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = CadenceOnSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                item.expectedRomans.indices.forEach { slot ->
                    val entered = enteredRomans.getOrNull(slot)
                    val matched = evaluation?.matchesPerSlot?.getOrNull(slot)
                    val borderCol = when (matched) {
                        true -> CadenceEmerald
                        false -> CadenceErrorVivid
                        null -> if (entered != null) CadencePrimary else CadenceCardBorder
                    }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(CadenceSurfaceRecessed)
                            .border(1.dp, borderCol, RoundedCornerShape(10.dp))
                            .padding(vertical = 12.dp, horizontal = 4.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = entered ?: "Bar ${slot + 1}",
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontWeight = if (entered != null) FontWeight.Bold else FontWeight.Medium,
                                ),
                                color = when (matched) {
                                    true -> CadenceEmerald
                                    false -> CadenceErrorVivid
                                    null -> if (entered != null) CadenceOnSurface else CadenceOnSurfaceVariant
                                },
                                maxLines = 1,
                            )
                            if (showBassHint) {
                                Text(
                                    text = "Bass ${item.bassHintNotes[slot]}",
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                    color = CadenceAmberGold,
                                    maxLines = 1,
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Roman Numeral Palette Buttons
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                item.paletteRomans.forEach { roman ->
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(CadenceSurfaceFloating)
                            .border(1.dp, CadenceCardBorder, CircleShape)
                            .clickable(enabled = enteredRomans.size < item.expectedRomans.size) {
                                haptics.keyTap()
                                enteredRomans = enteredRomans + roman
                                evaluation = null
                            }
                            .padding(horizontal = 12.dp, vertical = 7.dp),
                    ) {
                        Text(
                            text = roman,
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = CadencePrimary,
                            maxLines = 1,
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Playback & Bass Hint Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Button(
                    onClick = {
                        haptics.keyTap()
                        onPlaySequence(HarmonicDictationEngine.buildTonicAndProgressionSequence(item), 700)
                    },
                    modifier = Modifier.weight(1.6f),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 4.dp, vertical = 10.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CadencePrimary,
                        contentColor = CadenceOnPrimary,
                    ),
                ) {
                    Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = null, modifier = Modifier.size(15.dp))
                    Spacer(modifier = Modifier.width(3.dp))
                    Text(
                        text = "Play Progression",
                        style = MaterialTheme.typography.labelMedium.copy(fontSize = 11.sp, fontWeight = FontWeight.Bold),
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                OutlinedButton(
                    onClick = {
                        haptics.keyTap()
                        onPlaySequence(HarmonicDictationEngine.buildBassSequence(item), 560)
                    },
                    modifier = Modifier.weight(0.9f),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 4.dp, vertical = 10.dp),
                ) {
                    Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(14.dp), tint = CadenceSecondary)
                    Spacer(modifier = Modifier.width(2.dp))
                    Text(
                        text = "Bass",
                        style = MaterialTheme.typography.labelMedium.copy(fontSize = 11.sp, fontWeight = FontWeight.Bold),
                        color = CadenceSecondary,
                        maxLines = 1,
                        softWrap = false,
                    )
                }
                OutlinedButton(
                    onClick = {
                        haptics.keyTap()
                        showBassHint = !showBassHint
                    },
                    modifier = Modifier.weight(0.85f),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 4.dp, vertical = 10.dp),
                ) {
                    Icon(Icons.Filled.Lightbulb, contentDescription = null, modifier = Modifier.size(14.dp), tint = CadenceAmberGold)
                    Spacer(modifier = Modifier.width(2.dp))
                    Text(
                        text = "Hint",
                        style = MaterialTheme.typography.labelMedium.copy(fontSize = 11.sp, fontWeight = FontWeight.Bold),
                        color = CadenceAmberGold,
                        maxLines = 1,
                        softWrap = false,
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Undo / Clear / Check Chords Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                OutlinedButton(
                    onClick = {
                        haptics.keyTap()
                        if (enteredRomans.isNotEmpty()) {
                            enteredRomans = enteredRomans.dropLast(1)
                            evaluation = null
                        }
                    },
                    enabled = enteredRomans.isNotEmpty(),
                    modifier = Modifier.weight(0.8f),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 10.dp),
                ) {
                    Text("Undo", style = MaterialTheme.typography.labelMedium, maxLines = 1, softWrap = false)
                }
                OutlinedButton(
                    onClick = {
                        haptics.keyTap()
                        enteredRomans = emptyList()
                        evaluation = null
                    },
                    enabled = enteredRomans.isNotEmpty(),
                    modifier = Modifier.weight(0.8f),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 10.dp),
                ) {
                    Text("Clear", style = MaterialTheme.typography.labelMedium, maxLines = 1, softWrap = false)
                }
                Button(
                    onClick = {
                        haptics.keyTap()
                        val eval = HarmonicDictationEngine.evaluate(item.expectedRomans, enteredRomans)
                        evaluation = eval
                        if (eval.exactMatch) {
                            onPlaySuccessChime()
                            onRecordDictationResult(true, 35, item.id)
                        } else {
                            onPlayErrorTone()
                            onRecordDictationResult(false, 0, item.id)
                        }
                    },
                    enabled = enteredRomans.size == item.expectedRomans.size,
                    modifier = Modifier.weight(1.4f),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 10.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CadenceSecondary,
                        contentColor = CadenceOnPrimary,
                    ),
                ) {
                    Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(15.dp))
                    Spacer(modifier = Modifier.width(3.dp))
                    Text(
                        text = "Check Chords",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            evaluation?.let { eval ->
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = if (eval.exactMatch) {
                        "Exact progression match (100% • +35 XP): ${item.expectedRomans.joinToString(" – ")}"
                    } else {
                        "Scored ${eval.scorePercent}%. Listen to the bass motion or toggle Bass Hint."
                    },
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                    color = if (eval.exactMatch) CadenceEmerald else CadenceAmberGold,
                )
            }
        }
    }
}
