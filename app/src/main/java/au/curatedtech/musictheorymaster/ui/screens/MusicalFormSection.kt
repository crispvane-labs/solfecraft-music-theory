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
import androidx.compose.material.icons.filled.PlayArrow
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
import au.curatedtech.musictheorymaster.model.MusicalFormAccent
import au.curatedtech.musictheorymaster.model.MusicalFormCatalog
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
fun MusicalFormSection(
    onPlayProgression: (List<List<Int>>, Int) -> Unit = { _, _ -> },
    onPlaySuccessChime: () -> Unit = {},
    onPlayErrorTone: () -> Unit = {},
    onRecordXpBonus: (Int) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val haptics = rememberCadenceHaptics()
    var selectedFormIdx by remember { mutableIntStateOf(0) }
    val spec = MusicalFormCatalog.forms[selectedFormIdx.coerceIn(0, MusicalFormCatalog.forms.lastIndex)]
    var activeSectionIdx by remember(spec.id) { mutableIntStateOf(0) }

    var quizIdx by remember { mutableIntStateOf(0) }
    val question = MusicalFormCatalog.quizQuestions[quizIdx.coerceIn(0, MusicalFormCatalog.quizQuestions.lastIndex)]
    var selectedAnswer by remember(quizIdx) { mutableStateOf<Int?>(null) }
    var formSubTab by remember { mutableIntStateOf(0) }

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
            listOf("Form & Phrase", "Motif Lab", "Ground Bass").forEachIndexed { tabIdx, label ->
                val sel = formSubTab == tabIdx
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (sel) CadenceSelectedTint else CadenceSurfaceRecessed)
                        .border(1.dp, if (sel) CadenceAmberGold else CadenceSurfaceRecessed, RoundedCornerShape(8.dp))
                        .clickable {
                            haptics.keyTap()
                            formSubTab = tabIdx
                        }
                        .padding(horizontal = 4.dp, vertical = 8.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.5.sp, fontWeight = FontWeight.Bold),
                        color = if (sel) CadenceAmberGold else CadenceOnSurfaceVariant,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }

        if (formSubTab == 1) {
            MotifTransformationSection(
                onPlayProgression = onPlayProgression,
                onPlaySuccessChime = onPlaySuccessChime,
                onPlayErrorTone = onPlayErrorTone,
                onRecordXpBonus = onRecordXpBonus,
            )
            return@Column
        }

        if (formSubTab == 2) {
            GroundBassSection(
                onPlayProgression = onPlayProgression,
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
                        text = "MUSICAL FORM & PHRASE ARCHITECTURE",
                        style = MaterialTheme.typography.labelSmall.copy(
                            letterSpacing = 0.8.sp,
                            fontWeight = FontWeight.Bold,
                        ),
                        color = CadenceSecondary,
                    )
                    Text(
                        text = spec.title,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = CadenceOnSurface,
                    )
                }
                CadenceTagChip(
                    text = "${spec.totalBars} Bars",
                    accent = CadenceAmberGold,
                )
            }

            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "${spec.era} — ${spec.summary}",
                style = MaterialTheme.typography.bodySmall,
                color = CadenceOnSurfaceVariant,
            )

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                MusicalFormCatalog.forms.forEachIndexed { idx, item ->
                    val selected = idx == selectedFormIdx
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(if (selected) CadenceSelectedTint else CadenceSurfaceFloating)
                            .border(
                                1.dp,
                                if (selected) CadencePrimary else CadenceCardBorder,
                                CircleShape,
                            )
                            .clickable {
                                haptics.keyTap()
                                selectedFormIdx = idx
                            }
                            .padding(horizontal = 11.dp, vertical = 6.dp),
                    ) {
                        Text(
                            text = item.title.substringBefore(" ("),
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = if (selected) CadencePrimary else CadenceOnSurfaceVariant,
                            maxLines = 1,
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Proportional Form Timeline Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(CadenceSurfaceRecessed)
                    .border(1.dp, CadenceCardBorder, RoundedCornerShape(10.dp))
                    .padding(6.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                spec.sections.forEachIndexed { idx, block ->
                    val accent = accentColorFor(block.accent)
                    val selected = idx == activeSectionIdx
                    Box(
                        modifier = Modifier
                            .weight(block.measureSpan.toFloat())
                            .clip(RoundedCornerShape(8.dp))
                            .background(accent.copy(alpha = if (selected) 0.28f else 0.14f))
                            .border(
                                width = if (selected) 1.5.dp else 1.dp,
                                color = accent.copy(alpha = if (selected) 0.85f else 0.38f),
                                shape = RoundedCornerShape(8.dp),
                            )
                            .clickable {
                                haptics.keyTap()
                                activeSectionIdx = idx
                                onPlayProgression(listOf(block.chordMidi), 700)
                            }
                            .padding(horizontal = 4.dp, vertical = 10.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = block.label,
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = accent,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = block.keyArea,
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                color = CadenceOnSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                spec.sections.forEachIndexed { idx, block ->
                    val accent = accentColorFor(block.accent)
                    val selected = idx == activeSectionIdx
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (selected) CadenceSelectedTint else CadenceSurfaceRecessed)
                            .border(
                                1.dp,
                                if (selected) accent.copy(alpha = 0.6f) else CadenceCardBorder,
                                RoundedCornerShape(8.dp),
                            )
                            .clickable {
                                haptics.keyTap()
                                activeSectionIdx = idx
                                onPlayProgression(listOf(block.chordMidi), 700)
                            }
                            .padding(horizontal = 10.dp, vertical = 7.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "${block.label} (${block.measureSpan} bars) — ${block.keyArea}",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = if (selected) accent else CadenceOnSurface,
                            modifier = Modifier.weight(1f),
                        )
                        CadenceTagChip(text = block.cadence, accent = accent)
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Button(
                onClick = {
                    haptics.keyTap()
                    onPlayProgression(spec.blueprintChords, 620)
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = CadencePrimary,
                    contentColor = CadenceOnPrimary,
                ),
            ) {
                Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Hear Phrase Blueprint",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    maxLines = 1,
                )
            }
        }

        // 10Q Structure & Analysis Drill
        CadenceCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "FORM & PHRASE QUIZ (${quizIdx + 1}/${MusicalFormCatalog.quizQuestions.size})",
                    style = MaterialTheme.typography.labelSmall.copy(
                        letterSpacing = 0.8.sp,
                        fontWeight = FontWeight.Bold,
                    ),
                    color = CadenceAmberGold,
                )
                Text(
                    text = "Tap to hear cadence clue",
                    style = MaterialTheme.typography.labelSmall,
                    color = CadenceSecondary,
                    modifier = Modifier.clickable {
                        haptics.keyTap()
                        onPlayProgression(question.previewChords, 620)
                    },
                )
            }

            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = question.prompt,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                color = CadenceOnSurface,
            )

            Spacer(modifier = Modifier.height(10.dp))
            Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                question.options.forEachIndexed { idx, option ->
                    val picked = selectedAnswer == idx
                    val revealed = selectedAnswer != null
                    val isRight = idx == question.correctIndex
                    val borderColor = when {
                        !revealed -> CadenceCardBorder
                        isRight -> CadenceEmerald
                        picked -> CadenceErrorVivid
                        else -> CadenceCardBorder
                    }
                    val bgColor = when {
                        !revealed -> CadenceSurfaceRecessed
                        isRight -> CadenceEmerald.copy(alpha = 0.14f)
                        picked -> CadenceErrorVivid.copy(alpha = 0.14f)
                        else -> CadenceSurfaceRecessed
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(bgColor)
                            .border(1.dp, borderColor, RoundedCornerShape(10.dp))
                            .clickable(enabled = !revealed) {
                                haptics.keyTap()
                                selectedAnswer = idx
                                if (idx == question.correctIndex) {
                                    onPlaySuccessChime()
                                    onRecordXpBonus(20)
                                } else {
                                    onPlayErrorTone()
                                }
                            }
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                    ) {
                        Text(
                            text = option,
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontWeight = if (picked || (revealed && isRight)) FontWeight.Bold else FontWeight.Medium,
                            ),
                            color = CadenceOnSurface,
                        )
                    }
                }
            }

            if (selectedAnswer != null) {
                Spacer(modifier = Modifier.height(10.dp))
                val isCorrect = selectedAnswer == question.correctIndex
                Text(
                    text = (if (isCorrect) "Correct (+20 XP): " else "Review: ") + question.explanation,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (isCorrect) CadenceEmerald else CadenceAmberGold,
                )
                Spacer(modifier = Modifier.height(8.dp))
                Button(
                    onClick = {
                        haptics.keyTap()
                        quizIdx = (quizIdx + 1) % MusicalFormCatalog.quizQuestions.size
                        selectedAnswer = null
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CadenceSecondary,
                        contentColor = CadenceOnPrimary,
                    ),
                ) {
                    Text(
                        text = "Next Form Question",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    )
                }
            }
        }
    }
}

@Composable
private fun accentColorFor(accent: MusicalFormAccent): Color = when (accent) {
    MusicalFormAccent.Primary -> CadencePrimary
    MusicalFormAccent.Secondary -> CadenceSecondary
    MusicalFormAccent.Gold -> CadenceAmberGold
    MusicalFormAccent.Emerald -> CadenceEmerald
}
