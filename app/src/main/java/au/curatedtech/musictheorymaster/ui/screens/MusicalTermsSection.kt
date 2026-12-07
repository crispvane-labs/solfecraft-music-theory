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
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.outlined.Search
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
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import au.curatedtech.musictheorymaster.audio.ExpressiveNoteEvent
import au.curatedtech.musictheorymaster.data.LearnerProfileSanitizer
import au.curatedtech.musictheorymaster.data.WeakSpotCategory
import au.curatedtech.musictheorymaster.model.MusicalTermEntry
import au.curatedtech.musictheorymaster.model.MusicalTermsCatalog
import au.curatedtech.musictheorymaster.model.TermCategory
import au.curatedtech.musictheorymaster.ui.components.CadenceCard
import au.curatedtech.musictheorymaster.ui.components.CadenceTagChip
import au.curatedtech.musictheorymaster.ui.components.SegmentedStepBar
import au.curatedtech.musictheorymaster.ui.components.rememberCadenceHaptics
import au.curatedtech.musictheorymaster.ui.theme.CadenceAmberGold
import au.curatedtech.musictheorymaster.ui.theme.CadenceCardBorder
import au.curatedtech.musictheorymaster.ui.theme.CadenceElectricViolet
import au.curatedtech.musictheorymaster.ui.theme.CadenceEmerald
import au.curatedtech.musictheorymaster.ui.theme.CadenceErrorVivid
import au.curatedtech.musictheorymaster.ui.theme.CadenceOnPrimary
import au.curatedtech.musictheorymaster.ui.theme.CadenceOnSurface
import au.curatedtech.musictheorymaster.ui.theme.CadenceOnSurfaceVariant
import au.curatedtech.musictheorymaster.ui.theme.CadenceOutline
import au.curatedtech.musictheorymaster.ui.theme.CadencePrimary
import au.curatedtech.musictheorymaster.ui.theme.CadenceSecondary
import au.curatedtech.musictheorymaster.ui.theme.CadenceSurfaceFloating
import au.curatedtech.musictheorymaster.ui.theme.CadenceSurfaceRecessed
import au.curatedtech.musictheorymaster.ui.theme.MusicTheoryMasterTheme

private enum class TermsLabSubMode(val label: String) {
    Glossary("Reference (${MusicalTermsCatalog.allTerms.size})"),
    Flashcards("Flashcard Quiz"),
    Ornaments("Ornaments Lab"),
}

@Composable
fun MusicalTermsSection(
    modifier: Modifier = Modifier,
    onPlayExpressiveDemo: (List<ExpressiveNoteEvent>) -> Unit = {},
    onPlaySuccessChime: () -> Unit = {},
    onPlayErrorTone: () -> Unit = {},
    onRecordXpBonus: (Int) -> Unit = {},
    onRecordWeakSpotOutcome: (String, WeakSpotCategory, String, Boolean) -> Unit = { _, _, _, _ -> },
    initialSubModeIndex: Int? = null,
    initialSearchQuery: String? = null,
    initialJumpNonce: Int = 0,
) {
    val haptics = rememberCadenceHaptics()
    var subMode by remember { mutableStateOf(TermsLabSubMode.Glossary) }
    var maxGrade by remember { mutableIntStateOf(5) }
    var selectedCategory by remember { mutableStateOf<TermCategory?>(null) }
    var searchQuery by remember { mutableStateOf("") }
    androidx.compose.runtime.LaunchedEffect(initialSubModeIndex, initialSearchQuery, initialJumpNonce) {
        initialSubModeIndex?.let { idx -> TermsLabSubMode.entries.getOrNull(idx)?.let { subMode = it } }
        if (initialSearchQuery != null) {
            subMode = TermsLabSubMode.Glossary
            selectedCategory = null
            maxGrade = 5
            searchQuery = initialSearchQuery
        }
    }

    var quizSeed by remember { mutableIntStateOf(0) }
    val deck = remember(maxGrade, quizSeed) {
        MusicalTermsCatalog.buildFlashcardDeck(maxGrade = maxGrade, count = 10, seed = quizSeed)
    }
    var questionIdx by remember(maxGrade, quizSeed) { mutableIntStateOf(0) }
    var selectedChoiceIdx by remember(maxGrade, quizSeed, questionIdx) { mutableStateOf<Int?>(null) }
    var verifiedCorrect by remember(maxGrade, quizSeed, questionIdx) { mutableStateOf<Boolean?>(null) }
    var quizScore by remember(maxGrade, quizSeed) { mutableIntStateOf(0) }
    var quizCompleted by remember(maxGrade, quizSeed) { mutableStateOf(false) }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        CadenceCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "TERMS, TEMPO & ORNAMENTS",
                        style = MaterialTheme.typography.labelSmall.copy(
                            letterSpacing = 0.8.sp,
                            fontWeight = FontWeight.Bold,
                        ),
                        color = CadenceSecondary,
                    )
                    Text(
                        text = "Grades 1–5 Performance Directions",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = CadenceOnSurface,
                    )
                }
                CadenceTagChip(text = "${MusicalTermsCatalog.allTerms.size} Terms", accent = CadenceAmberGold)
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Sub-mode toggle: Reference | Flashcard Quiz
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(CadenceSurfaceRecessed)
                    .border(1.dp, CadenceCardBorder, RoundedCornerShape(10.dp))
                    .padding(3.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                TermsLabSubMode.entries.forEach { mode ->
                    val selected = subMode == mode
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (selected) CadenceElectricViolet.copy(alpha = 0.22f) else CadenceSurfaceRecessed)
                            .border(
                                1.dp,
                                if (selected) CadencePrimary.copy(alpha = 0.55f) else CadenceCardBorder,
                                RoundedCornerShape(8.dp),
                            )
                            .clickable {
                                haptics.keyTap()
                                subMode = mode
                            }
                            .padding(horizontal = 3.dp, vertical = 8.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = mode.label,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                            ),
                            color = if (selected) CadencePrimary else CadenceOnSurfaceVariant,
                            maxLines = 1,
                            softWrap = false,
                        )
                    }
                }
            }

            if (subMode != TermsLabSubMode.Ornaments) {
                Spacer(modifier = Modifier.height(10.dp))

                // Grade Cap filter chips (Grade 1..5)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    (1..5).forEach { g ->
                        val selected = maxGrade == g
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (selected) CadenceSecondary.copy(alpha = 0.2f) else CadenceSurfaceFloating)
                                .border(1.dp, if (selected) CadenceSecondary else CadenceCardBorder, RoundedCornerShape(8.dp))
                                .clickable {
                                    haptics.keyTap()
                                    maxGrade = g
                                }
                                .padding(vertical = 6.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = "Gr $g",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = if (selected) CadenceSecondary else CadenceOnSurfaceVariant,
                                maxLines = 1,
                            )
                        }
                    }
                }
            }
        }

        if (subMode == TermsLabSubMode.Ornaments) {
            OrnamentationLabSection(
                onPlayExpressiveDemo = onPlayExpressiveDemo,
                onPlaySuccessChime = onPlaySuccessChime,
                onPlayErrorTone = onPlayErrorTone,
                onRecordXpBonus = onRecordXpBonus,
            )
        } else if (subMode == TermsLabSubMode.Glossary) {
            // Search & Category filter bar
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(42.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(CadenceSurfaceFloating)
                        .border(1.dp, CadenceCardBorder, RoundedCornerShape(12.dp))
                        .padding(horizontal = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Search,
                        contentDescription = "Search musical terms",
                        tint = CadenceOutline,
                        modifier = Modifier.size(18.dp),
                    )
                    Box(modifier = Modifier.weight(1f)) {
                        if (searchQuery.isEmpty()) {
                            Text(
                                text = "Search Allegro, sfz, trill, staccato...",
                                style = MaterialTheme.typography.bodySmall,
                                color = CadenceOutline,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        BasicTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = LearnerProfileSanitizer.sanitizeSearchQuery(it) },
                            singleLine = true,
                            textStyle = MaterialTheme.typography.bodySmall.copy(color = CadenceOnSurface),
                            cursorBrush = SolidColor(CadenceSecondary),
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    CategoryChip(
                        label = "All",
                        selected = selectedCategory == null,
                        onClick = {
                            haptics.keyTap()
                            selectedCategory = null
                        },
                    )
                    TermCategory.entries.forEach { cat ->
                        CategoryChip(
                            label = cat.label,
                            selected = selectedCategory == cat,
                            onClick = {
                                haptics.keyTap()
                                selectedCategory = cat
                            },
                        )
                    }
                }
            }

            val filtered = remember(searchQuery, selectedCategory, maxGrade) {
                MusicalTermsCatalog.search(searchQuery, selectedCategory, maxGrade)
            }
            if (filtered.isEmpty()) {
                CadenceCard {
                    Text(
                        text = "No matching terms at Grade 1–$maxGrade.",
                        style = MaterialTheme.typography.bodySmall,
                        color = CadenceOnSurfaceVariant,
                    )
                }
            } else {
                filtered.forEach { entry ->
                    MusicalTermCard(
                        entry = entry,
                        onPlayDemo = {
                            haptics.keyTap()
                            onPlayExpressiveDemo(entry.demoEvents)
                        },
                    )
                }
            }
        } else if (quizCompleted) {
            val pct = ((quizScore * 100) / deck.size.coerceAtLeast(1)).coerceIn(0, 100)
            CadenceCard(borderColor = CadenceEmerald.copy(alpha = 0.55f)) {
                Text(
                    text = "TERMS FLASHCARD COMPLETE",
                    style = MaterialTheme.typography.labelSmall.copy(
                        letterSpacing = 0.8.sp,
                        fontWeight = FontWeight.Bold,
                    ),
                    color = CadenceEmerald,
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "$quizScore / ${deck.size} Correct ($pct%)",
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                    color = CadenceOnSurface,
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Missed terms are automatically added to your Weak Spot Review queue.",
                    style = MaterialTheme.typography.bodySmall,
                    color = CadenceOnSurfaceVariant,
                )
                Spacer(modifier = Modifier.height(12.dp))
                Button(
                    onClick = {
                        haptics.keyTap()
                        quizSeed += 1
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CadencePrimary,
                        contentColor = CadenceOnPrimary,
                    ),
                ) {
                    Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("New Flashcard Deck", fontWeight = FontWeight.Bold)
                }
            }
        } else {
            val currentQ = deck.getOrNull(questionIdx) ?: deck.first()
            SegmentedStepBar(
                totalSteps = deck.size,
                completedCount = questionIdx + if (verifiedCorrect != null) 1 else 0,
                activeIndex = questionIdx,
            )

            CadenceCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    CadenceTagChip(
                        text = "${currentQ.termEntry.category.label} • Grade ${currentQ.termEntry.grade}",
                        accent = CadenceSecondary,
                    )
                    Text(
                        text = "Q${questionIdx + 1}/${deck.size} • Score $quizScore",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = CadenceOnSurfaceVariant,
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = currentQ.termEntry.term,
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold),
                    color = CadenceOnSurface,
                )
                Text(
                    text = "Select the accurate performance meaning:",
                    style = MaterialTheme.typography.bodySmall,
                    color = CadenceOnSurfaceVariant,
                )

                if (currentQ.termEntry.hasAudioDemo) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(CadenceSecondary.copy(alpha = 0.16f))
                            .border(1.dp, CadenceSecondary.copy(alpha = 0.5f), RoundedCornerShape(10.dp))
                            .clickable {
                                haptics.keyTap()
                                onPlayExpressiveDemo(currentQ.termEntry.demoEvents)
                            }
                            .padding(horizontal = 12.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                            contentDescription = "Hear expressive demo",
                            tint = CadenceSecondary,
                            modifier = Modifier.size(16.dp),
                        )
                        Text(
                            text = "Hear Expressive Demo",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = CadenceSecondary,
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                currentQ.choices.forEachIndexed { cIdx, choiceText ->
                    val isSelected = selectedChoiceIdx == cIdx
                    val isRightChoice = choiceText == currentQ.correctChoice
                    val borderCol = when {
                        verifiedCorrect != null && isRightChoice -> CadenceEmerald
                        verifiedCorrect != null && isSelected && !isRightChoice -> CadenceErrorVivid
                        isSelected -> CadencePrimary
                        else -> CadenceCardBorder
                    }
                    val bgCol = when {
                        verifiedCorrect != null && isRightChoice -> CadenceEmerald.copy(alpha = 0.15f)
                        verifiedCorrect != null && isSelected && !isRightChoice -> CadenceErrorVivid.copy(alpha = 0.15f)
                        isSelected -> CadenceElectricViolet.copy(alpha = 0.22f)
                        else -> CadenceSurfaceFloating
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                            .clip(RoundedCornerShape(11.dp))
                            .background(bgCol)
                            .border(1.dp, borderCol, RoundedCornerShape(11.dp))
                            .clickable(enabled = verifiedCorrect == null) {
                                haptics.keyTap()
                                selectedChoiceIdx = cIdx
                                val ok = isRightChoice
                                verifiedCorrect = ok
                                if (ok) {
                                    quizScore += 1
                                    onPlaySuccessChime()
                                    onRecordXpBonus(6)
                                } else {
                                    onPlayErrorTone()
                                }
                                onRecordWeakSpotOutcome(
                                    "term_${currentQ.termEntry.id}",
                                    WeakSpotCategory.Terms,
                                    currentQ.termEntry.term,
                                    ok,
                                )
                            }
                            .padding(horizontal = 12.dp, vertical = 11.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = choiceText,
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                            color = CadenceOnSurface,
                            modifier = Modifier.weight(1f),
                        )
                        if (verifiedCorrect != null && isRightChoice) {
                            Icon(
                                imageVector = Icons.Filled.CheckCircle,
                                contentDescription = "Correct",
                                tint = CadenceEmerald,
                                modifier = Modifier.size(16.dp),
                            )
                        }
                    }
                }

                if (verifiedCorrect != null) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = currentQ.termEntry.examNote,
                        style = MaterialTheme.typography.bodySmall,
                        color = if (verifiedCorrect == true) CadenceEmerald else CadenceAmberGold,
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Button(
                        onClick = {
                            haptics.keyTap()
                            if (questionIdx < deck.lastIndex) {
                                questionIdx += 1
                            } else {
                                quizCompleted = true
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = CadencePrimary,
                            contentColor = CadenceOnPrimary,
                        ),
                    ) {
                        Text(
                            text = if (questionIdx < deck.lastIndex) "Next Term" else "Finish Deck",
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CategoryChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .clip(CircleShape)
            .background(if (selected) CadenceElectricViolet.copy(alpha = 0.22f) else CadenceSurfaceFloating)
            .border(1.dp, if (selected) CadencePrimary else CadenceCardBorder, CircleShape)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 6.dp),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = if (selected) CadencePrimary else CadenceOnSurfaceVariant,
            maxLines = 1,
        )
    }
}

@Composable
private fun MusicalTermCard(
    entry: MusicalTermEntry,
    onPlayDemo: () -> Unit,
) {
    CadenceCard(contentPadding = PaddingValues(13.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = entry.term,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = CadenceOnSurface,
                    )
                    if (entry.symbolHint.isNotEmpty()) {
                        CadenceTagChip(text = entry.symbolHint, accent = CadenceAmberGold)
                    }
                }
                Text(
                    text = "${entry.category.label} • ${entry.language} • Grade ${entry.grade}",
                    style = MaterialTheme.typography.labelSmall,
                    color = CadenceOutline,
                )
            }
            if (entry.hasAudioDemo) {
                Spacer(modifier = Modifier.width(8.dp))
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(9.dp))
                        .background(CadenceSecondary.copy(alpha = 0.16f))
                        .border(1.dp, CadenceSecondary.copy(alpha = 0.45f), RoundedCornerShape(9.dp))
                        .clickable(onClick = onPlayDemo)
                        .padding(horizontal = 9.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                        contentDescription = "Hear ${entry.term}",
                        tint = CadenceSecondary,
                        modifier = Modifier.size(14.dp),
                    )
                    Text(
                        text = "Demo",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = CadenceSecondary,
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = entry.shortMeaning,
            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
            color = CadenceOnSurface,
        )
        Text(
            text = entry.examNote,
            style = MaterialTheme.typography.labelSmall,
            color = CadenceOnSurfaceVariant,
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF0C0F17)
@Composable
fun MusicalTermsSectionPreview() {
    MusicTheoryMasterTheme {
        MusicalTermsSection()
    }
}
