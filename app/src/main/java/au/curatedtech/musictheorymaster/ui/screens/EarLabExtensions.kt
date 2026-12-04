package au.curatedtech.musictheorymaster.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Piano
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Stairs
import androidx.compose.material.icons.filled.VerticalAlignCenter
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
import androidx.compose.material.icons.outlined.TaskAlt
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import au.curatedtech.musictheorymaster.model.CadenceInversionCatalog
import au.curatedtech.musictheorymaster.model.CadenceType
import au.curatedtech.musictheorymaster.model.ChordInversion
import au.curatedtech.musictheorymaster.model.EarLabCatalog
import au.curatedtech.musictheorymaster.model.IntervalDirection
import au.curatedtech.musictheorymaster.model.KeyLabelMode
import au.curatedtech.musictheorymaster.model.MelodicRecallResult
import au.curatedtech.musictheorymaster.model.MusicTheoryCatalog
import au.curatedtech.musictheorymaster.model.MusicalInterval
import au.curatedtech.musictheorymaster.model.ScaleDegreeItem
import au.curatedtech.musictheorymaster.model.SolfegeCatalog
import au.curatedtech.musictheorymaster.model.SolfegeDisplayMode
import au.curatedtech.musictheorymaster.model.StaffNoteCatalog
import au.curatedtech.musictheorymaster.ui.components.CadenceCard
import au.curatedtech.musictheorymaster.ui.components.CadenceTagChip
import au.curatedtech.musictheorymaster.ui.components.MiniVoicingKeybed
import au.curatedtech.musictheorymaster.ui.components.SegmentedStepBar
import au.curatedtech.musictheorymaster.ui.components.TouchPianoKeybed
import au.curatedtech.musictheorymaster.ui.components.rememberCadenceHaptics
import au.curatedtech.musictheorymaster.ui.theme.CadenceAmberGold
import au.curatedtech.musictheorymaster.ui.theme.CadenceCardBorder
import au.curatedtech.musictheorymaster.ui.theme.CadenceCardSurface
import au.curatedtech.musictheorymaster.ui.theme.CadenceElectricViolet
import au.curatedtech.musictheorymaster.ui.theme.CadenceEmerald
import au.curatedtech.musictheorymaster.ui.theme.CadenceErrorVivid
import au.curatedtech.musictheorymaster.ui.theme.CadenceHeroEnd
import au.curatedtech.musictheorymaster.ui.theme.CadenceHeroStart
import au.curatedtech.musictheorymaster.ui.theme.CadenceOnPrimary
import au.curatedtech.musictheorymaster.ui.theme.CadenceOnSurface
import au.curatedtech.musictheorymaster.ui.theme.CadenceOnSurfaceVariant
import au.curatedtech.musictheorymaster.ui.theme.CadenceOutline
import au.curatedtech.musictheorymaster.ui.theme.CadencePrimary
import au.curatedtech.musictheorymaster.ui.theme.CadenceSecondary
import au.curatedtech.musictheorymaster.ui.theme.CadenceSelectedTint
import au.curatedtech.musictheorymaster.ui.theme.CadenceSurfaceContainerHigh
import au.curatedtech.musictheorymaster.ui.theme.CadenceSurfaceFloating
import au.curatedtech.musictheorymaster.ui.theme.CadenceSurfaceRecessed
import java.util.Locale

@Composable
fun IntervalEarQuizSection(
    onPlaySequence: (List<List<Int>>, Int) -> Unit,
    onPlaySuccessChime: () -> Unit,
    onSubmitIntervalAnswer: (Boolean, Int, MusicalInterval) -> Unit,
) {
    val haptics = rememberCadenceHaptics()
    var direction by remember { mutableStateOf(IntervalDirection.Ascending) }
    val deck = remember(direction) { EarLabCatalog.intervalQuizDeck(direction) }

    var questionIndex by remember(direction) { mutableIntStateOf(0) }
    var hearts by remember(direction) { mutableIntStateOf(3) }
    var streak by remember(direction) { mutableIntStateOf(0) }
    var heardCount by remember(direction) { mutableIntStateOf(1) }
    var selectedInterval by remember(direction) { mutableStateOf<MusicalInterval?>(null) }
    var answerVerified by remember(direction) { mutableStateOf<Boolean?>(null) }

    val question = deck[questionIndex.coerceIn(0, deck.lastIndex)]
    val isSessionOver = answerVerified != null && (questionIndex >= deck.lastIndex || hearts <= 0)
    val bonusXpPreview = 12 + (streak.coerceAtMost(5) * 2)

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        // Direction toggle
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(CadenceSurfaceRecessed)
                .border(1.dp, CadenceCardBorder, RoundedCornerShape(12.dp))
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            IntervalDirection.entries.forEach { dir ->
                val selected = dir == direction
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (selected) CadenceSecondary.copy(alpha = 0.2f) else Color.Transparent)
                        .border(
                            1.dp,
                            if (selected) CadenceSecondary.copy(alpha = 0.6f) else Color.Transparent,
                            RoundedCornerShape(8.dp),
                        )
                        .clickable {
                            if (direction != dir) {
                                haptics.keyTap()
                                direction = dir
                                val nextDeck = EarLabCatalog.intervalQuizDeck(dir)
                                onPlaySequence(nextDeck.first().playbackSequence, 500)
                            }
                        }
                        .padding(vertical = 8.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = dir.label,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        ),
                        color = if (selected) CadenceSecondary else CadenceOnSurfaceVariant,
                        maxLines = 1,
                    )
                }
            }
        }

        // Header + Hearts
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = String.format(Locale.US, "QUESTION %02d/%02d  •  Level 1 Intervals", questionIndex + 1, deck.size),
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = CadenceSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Row(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(CadenceSurfaceFloating)
                    .border(1.dp, CadenceCardBorder, CircleShape)
                    .padding(horizontal = 10.dp, vertical = 5.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                for (i in 0 until 3) {
                    Icon(
                        imageVector = if (i < hearts) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                        contentDescription = null,
                        tint = if (i < hearts) CadenceErrorVivid else CadenceOutline.copy(alpha = 0.45f),
                        modifier = Modifier.size(14.dp),
                    )
                }
            }
        }

        SegmentedStepBar(
            totalSteps = deck.size,
            completedCount = if (answerVerified != null) questionIndex + 1 else questionIndex,
            activeIndex = questionIndex.coerceAtMost(deck.lastIndex),
        )

        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = "Interval Ear Training",
                style = MaterialTheme.typography.headlineMedium,
                color = CadenceOnSurface,
            )
            Text(
                text = "Listen to two pitches (${direction.label.lowercase()}) and identify the interval distance.",
                style = MaterialTheme.typography.bodyMedium,
                color = CadenceOnSurfaceVariant,
            )
        }

        // Audition Hero Card
        CadenceCard(
            borderColor = CadenceSecondary.copy(alpha = 0.35f),
            backgroundBrush = Brush.linearGradient(
                listOf(CadenceHeroStart, CadenceCardSurface, CadenceHeroEnd),
            ),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                CadenceTagChip(
                    text = "Anchor: ${question.rootLabel}",
                    accent = CadenceAmberGold,
                )
                CadenceTagChip(
                    text = "Heard ${heardCount}×",
                    accent = CadenceSecondary,
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Box(
                modifier = Modifier
                    .size(72.dp)
                    .align(Alignment.CenterHorizontally)
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            listOf(CadenceSecondary.copy(alpha = 0.32f), CadenceSurfaceFloating),
                        ),
                    )
                    .border(1.5.dp, CadenceSecondary.copy(alpha = 0.6f), CircleShape)
                    .semantics { contentDescription = "Audition interval" }
                    .clickable {
                        haptics.tick()
                        heardCount += 1
                        onPlaySequence(question.playbackSequence, 500)
                    },
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Filled.PlayArrow,
                    contentDescription = null,
                    tint = CadenceSecondary,
                    modifier = Modifier.size(32.dp),
                )
            }

            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "Tap to hear ${direction.label.lowercase()} interval from ${question.rootLabel}",
                style = MaterialTheme.typography.bodySmall,
                color = CadenceOnSurfaceVariant,
                modifier = Modifier.align(Alignment.CenterHorizontally),
            )
        }

        // 2x2 Interval Choices
        val rows = question.choices.chunked(2)
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            rows.forEach { rowChoices ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(IntrinsicSize.Max),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    rowChoices.forEach { interval ->
                        val isSelected = selectedInterval == interval
                        val showCorrect = answerVerified != null && interval == question.targetInterval
                        val showWrong = answerVerified == false && isSelected && interval != question.targetInterval
                        val accent = when {
                            showCorrect -> CadenceEmerald
                            showWrong -> CadenceErrorVivid
                            isSelected -> CadencePrimary
                            else -> CadenceCardBorder
                        }
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .clip(RoundedCornerShape(14.dp))
                                .background(
                                    when {
                                        showCorrect -> CadenceEmerald.copy(alpha = 0.16f)
                                        showWrong -> CadenceErrorVivid.copy(alpha = 0.16f)
                                        isSelected -> CadenceSelectedTint
                                        else -> CadenceSurfaceFloating.copy(alpha = 0.72f)
                                    },
                                )
                                .border(
                                    width = if (isSelected || showCorrect || showWrong) 1.5.dp else 1.dp,
                                    color = accent,
                                    shape = RoundedCornerShape(14.dp),
                                )
                                .clickable(enabled = answerVerified == null) {
                                    haptics.keyTap()
                                    selectedInterval = interval
                                }
                                .padding(horizontal = 12.dp, vertical = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(3.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = interval.shortName,
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                                    color = when {
                                        showCorrect -> CadenceEmerald
                                        showWrong -> CadenceErrorVivid
                                        isSelected -> CadencePrimary
                                        else -> CadenceSecondary
                                    },
                                )
                                Text(
                                    text = "${interval.semitones} st",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = CadenceOnSurfaceVariant,
                                )
                            }
                            Text(
                                text = interval.label,
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = CadenceOnSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }
        }

        // Verified feedback & mnemonic card
        answerVerified?.let { correct ->
            val target = question.targetInterval
            val accent = if (correct) CadenceEmerald else CadenceErrorVivid
            CadenceCard(borderColor = accent.copy(alpha = 0.55f)) {
                Text(
                    text = if (correct) {
                        "✓ Correct! ${target.label} (${target.semitones} semitones) • +$bonusXpPreview XP"
                    } else {
                        "Answer: ${target.label} (${target.shortName}, ${target.semitones} semitones)"
                    },
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = accent,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "${target.mnemonic} — ${target.mood}",
                    style = MaterialTheme.typography.bodySmall,
                    color = CadenceOnSurfaceVariant,
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                Icon(
                    imageVector = Icons.Filled.LocalFireDepartment,
                    contentDescription = null,
                    tint = CadenceAmberGold,
                    modifier = Modifier.size(15.dp),
                )
                Text(
                    text = if (streak > 0) "$streak in a row!" else "Build an interval streak!",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = CadenceAmberGold,
                )
            }
            Text(
                text = "+$bonusXpPreview Interval XP",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = CadenceSecondary,
            )
        }

        Button(
            onClick = {
                val chosen = selectedInterval
                if (answerVerified == null) {
                    if (chosen != null) {
                        val isCorrect = chosen == question.targetInterval
                        if (isCorrect) {
                            haptics.confirm()
                            streak += 1
                            onPlaySuccessChime()
                        } else {
                            haptics.reject()
                            streak = 0
                            hearts = (hearts - 1).coerceAtLeast(0)
                            onPlaySequence(question.playbackSequence, 520)
                        }
                        onSubmitIntervalAnswer(isCorrect, bonusXpPreview, question.targetInterval)
                        answerVerified = isCorrect
                    }
                } else if (isSessionOver) {
                    haptics.keyTap()
                    questionIndex = 0
                    hearts = 3
                    streak = 0
                    heardCount = 1
                    selectedInterval = null
                    answerVerified = null
                    onPlaySequence(deck.first().playbackSequence, 500)
                } else {
                    haptics.keyTap()
                    val nextIdx = (questionIndex + 1).coerceAtMost(deck.lastIndex)
                    questionIndex = nextIdx
                    heardCount = 1
                    selectedInterval = null
                    answerVerified = null
                    onPlaySequence(deck[nextIdx].playbackSequence, 500)
                }
            },
            enabled = answerVerified != null || selectedInterval != null,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = CadencePrimary,
                contentColor = CadenceOnPrimary,
                disabledContainerColor = CadenceSurfaceContainerHigh,
                disabledContentColor = CadenceOnSurfaceVariant,
            ),
        ) {
            Icon(
                imageVector = when {
                    isSessionOver -> Icons.Filled.Refresh
                    answerVerified != null -> Icons.AutoMirrored.Filled.ArrowForward
                    else -> Icons.Outlined.TaskAlt
                },
                contentDescription = null,
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = when {
                    isSessionOver -> "Start New Interval Set"
                    answerVerified != null -> "Next Interval"
                    selectedInterval == null -> "Select an Interval Above"
                    else -> "Check Interval"
                },
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                modifier = Modifier.padding(vertical = 4.dp),
            )
        }
    }
}

@Composable
fun MelodicRecallSection(
    keyLabelMode: KeyLabelMode,
    externalNoteId: String? = null,
    externalNoteNonce: Int = 0,
    onPlayNote: (String) -> Unit,
    onPlaySequence: (List<List<Int>>, Int) -> Unit,
    onPlaySuccessChime: () -> Unit,
    onPlayErrorTone: () -> Unit,
    onRecordMelodicResult: (Boolean, Int, String) -> Unit,
) {
    val haptics = rememberCadenceHaptics()
    val phrases = EarLabCatalog.melodicRecallPhrases
    var phraseIndex by remember { mutableIntStateOf(0) }
    val phrase = phrases[phraseIndex.coerceIn(0, phrases.lastIndex)]

    var playedNotes by remember(phrase.id) { mutableStateOf<List<String>>(emptyList()) }
    var recallResult by remember(phrase.id) { mutableStateOf<MelodicRecallResult?>(null) }
    var showHint by remember(phrase.id) { mutableStateOf(false) }

    androidx.compose.runtime.LaunchedEffect(externalNoteNonce) {
        if (externalNoteNonce > 0 && externalNoteId != null && recallResult == null) {
            if (playedNotes.size < phrase.noteIds.size) {
                playedNotes = playedNotes + externalNoteId
            }
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "PHRASE ${phraseIndex + 1} OF ${phrases.size}  •  ${phrase.title}",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = CadenceSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            Spacer(modifier = Modifier.width(8.dp))
            CadenceTagChip(text = phrase.difficulty, accent = CadencePrimary)
        }

        SegmentedStepBar(
            totalSteps = phrases.size,
            completedCount = if (recallResult?.exactMatch == true) phraseIndex + 1 else phraseIndex,
            activeIndex = phraseIndex.coerceAtMost(phrases.lastIndex),
        )

        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = "Melodic Ear Recall",
                style = MaterialTheme.typography.headlineMedium,
                color = CadenceOnSurface,
            )
            Text(
                text = "Listen to the short melody (${phrase.keyLabel}) and play it back on the piano keys.",
                style = MaterialTheme.typography.bodyMedium,
                color = CadenceOnSurfaceVariant,
            )
        }

        CadenceCard(
            borderColor = CadenceElectricViolet.copy(alpha = 0.35f),
            backgroundBrush = Brush.linearGradient(
                listOf(CadenceHeroStart, CadenceCardSurface),
            ),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(CadencePrimary.copy(alpha = 0.18f))
                        .border(1.dp, CadencePrimary.copy(alpha = 0.45f), RoundedCornerShape(10.dp))
                        .clickable {
                            haptics.tick()
                            onPlaySequence(phrase.midiNotes.map { listOf(it) }, 420)
                        }
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                        contentDescription = null,
                        tint = CadencePrimary,
                        modifier = Modifier.size(16.dp),
                    )
                    Text(
                        text = "Hear Melody (${phrase.noteIds.size} notes)",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = CadencePrimary,
                    )
                }

                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(CadenceSurfaceFloating)
                        .border(1.dp, CadenceCardBorder, RoundedCornerShape(10.dp))
                        .clickable {
                            haptics.keyTap()
                            showHint = !showHint
                        }
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Lightbulb,
                        contentDescription = null,
                        tint = CadenceAmberGold,
                        modifier = Modifier.size(15.dp),
                    )
                    Text(
                        text = if (showHint) "Hide Hint" else "Hint",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = CadenceAmberGold,
                    )
                }
            }

            if (showHint) {
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = phrase.hint,
                    style = MaterialTheme.typography.bodySmall,
                    color = CadenceAmberGold,
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Played Note Slots
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                phrase.noteIds.forEachIndexed { idx, expectedId ->
                    val enteredId = playedNotes.getOrNull(idx)
                    val checked = recallResult != null
                    val matched = checked && enteredId == expectedId
                    val slotAccent = when {
                        checked && matched -> CadenceEmerald
                        checked && !matched -> CadenceErrorVivid
                        enteredId != null -> CadenceSecondary
                        idx == playedNotes.size -> CadenceAmberGold
                        else -> CadenceCardBorder
                    }
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(
                                if (enteredId != null) slotAccent.copy(alpha = 0.14f) else CadenceSurfaceRecessed,
                            )
                            .border(1.5.dp, slotAccent, RoundedCornerShape(10.dp))
                            .padding(vertical = 10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text(
                            text = "#${idx + 1}",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            color = CadenceOutline,
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        val display = when {
                            enteredId != null -> MusicTheoryCatalog.displayNoteName(enteredId, preferFlats = phrase.keyLabel.contains("Minor"))
                            checked -> MusicTheoryCatalog.displayNoteName(expectedId, preferFlats = phrase.keyLabel.contains("Minor"))
                            else -> "?"
                        }
                        Text(
                            text = display,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = if (enteredId != null || checked) slotAccent else CadenceOutline,
                        )
                    }
                }
            }
        }

        // Piano Keybed for Playback Entry
        CadenceCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "PLAY BACK ON PIANO (${playedNotes.size}/${phrase.noteIds.size})",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = CadenceOnSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    EarActionPill("Undo") {
                        if (playedNotes.isNotEmpty() && recallResult == null) {
                            haptics.keyTap()
                            playedNotes = playedNotes.dropLast(1)
                        }
                    }
                    EarActionPill("Clear") {
                        if (recallResult == null) {
                            haptics.keyTap()
                            playedNotes = emptyList()
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            TouchPianoKeybed(
                selectedNoteId = playedNotes.lastOrNull(),
                onNoteSelected = { tapped ->
                    haptics.keyTap()
                    onPlayNote(tapped)
                    if (recallResult == null && playedNotes.size < phrase.noteIds.size) {
                        playedNotes = playedNotes + tapped
                    }
                },
                completedNoteIds = if (playedNotes.size > 1) playedNotes.dropLast(1) else emptyList(),
                nextTargetNoteId = null,
                preferFlats = phrase.keyLabel.contains("Minor"),
                minWhiteMidi = 60,
                maxWhiteMidi = 72,
                keyLabelMode = keyLabelMode,
            )
        }

        recallResult?.let { result ->
            val accent = if (result.exactMatch) CadenceEmerald else CadenceAmberGold
            val expectedLabels = phrase.noteIds.joinToString(" – ") {
                StaffNoteCatalog.pitchLabelForNote(it, phrase.keyLabel.contains("Minor"))
            }
            CadenceCard(borderColor = accent.copy(alpha = 0.55f)) {
                Text(
                    text = if (result.exactMatch) {
                        "✓ Perfect Recall! ${result.matchedCount}/${result.totalNotes} notes • +${result.xpAward} XP"
                    } else {
                        "Matched ${result.matchedCount}/${result.totalNotes} • Answer: $expectedLabels"
                    },
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = accent,
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            if (recallResult != null && !recallResult!!.exactMatch) {
                OutlinedButton(
                    onClick = {
                        haptics.keyTap()
                        playedNotes = emptyList()
                        recallResult = null
                        onPlaySequence(phrase.midiNotes.map { listOf(it) }, 420)
                    },
                    shape = RoundedCornerShape(14.dp),
                ) {
                    Text("Retry", modifier = Modifier.padding(vertical = 4.dp))
                }
            }
            Button(
                onClick = {
                    if (recallResult == null) {
                        val evaluated = EarLabCatalog.evaluateMelodicRecall(phrase.noteIds, playedNotes)
                        recallResult = evaluated
                        if (evaluated.exactMatch) {
                            haptics.confirm()
                            onPlaySuccessChime()
                        } else {
                            haptics.reject()
                            onPlayErrorTone()
                        }
                        onRecordMelodicResult(evaluated.exactMatch, evaluated.xpAward, phrase.id)
                    } else {
                        haptics.keyTap()
                        val next = (phraseIndex + 1) % phrases.size
                        phraseIndex = next
                        onPlaySequence(phrases[next].midiNotes.map { listOf(it) }, 420)
                    }
                },
                enabled = recallResult != null || playedNotes.size == phrase.noteIds.size,
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = CadencePrimary,
                    contentColor = CadenceOnPrimary,
                    disabledContainerColor = CadenceSurfaceContainerHigh,
                    disabledContentColor = CadenceOnSurfaceVariant,
                ),
            ) {
                Icon(
                    imageVector = if (recallResult != null) Icons.AutoMirrored.Filled.ArrowForward else Icons.Outlined.TaskAlt,
                    contentDescription = null,
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = when {
                        recallResult != null -> "Next Melody"
                        playedNotes.size < phrase.noteIds.size -> "Tap ${phrase.noteIds.size - playedNotes.size} More Note(s)"
                        else -> "Check Melody"
                    },
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    modifier = Modifier.padding(vertical = 4.dp),
                )
            }
        }
    }
}

@Composable
fun ChordInversionQuizSection(
    onAuditionChord: (List<Int>, Boolean) -> Unit,
    onPlaySuccessChime: () -> Unit,
    onSubmitInversionAnswer: (Boolean, Int, ChordInversion) -> Unit,
) {
    val haptics = rememberCadenceHaptics()
    val deck = CadenceInversionCatalog.inversionQuizDeck
    var questionIndex by remember { mutableIntStateOf(0) }
    var hearts by remember { mutableIntStateOf(3) }
    var streak by remember { mutableIntStateOf(0) }
    var arpeggiated by remember { mutableStateOf(true) }
    var selectedInversion by remember { mutableStateOf<ChordInversion?>(null) }
    var answerVerified by remember { mutableStateOf<Boolean?>(null) }

    val question = deck[questionIndex.coerceIn(0, deck.lastIndex)]
    val isSessionOver = answerVerified != null && (questionIndex >= deck.lastIndex || hearts <= 0)
    val bonusXpPreview = 15 + (streak.coerceAtMost(5) * 2)

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = String.format(Locale.US, "QUESTION %02d/%02d  •  Voicing Inversions", questionIndex + 1, deck.size),
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = CadenceSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Row(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(CadenceSurfaceFloating)
                    .border(1.dp, CadenceCardBorder, CircleShape)
                    .padding(horizontal = 10.dp, vertical = 5.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                for (i in 0 until 3) {
                    Icon(
                        imageVector = if (i < hearts) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                        contentDescription = null,
                        tint = if (i < hearts) CadenceErrorVivid else CadenceOutline.copy(alpha = 0.45f),
                        modifier = Modifier.size(14.dp),
                    )
                }
            }
        }

        SegmentedStepBar(
            totalSteps = deck.size,
            completedCount = if (answerVerified != null) questionIndex + 1 else questionIndex,
            activeIndex = questionIndex.coerceAtMost(deck.lastIndex),
        )

        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = "Ear Training: Chord Inversions",
                style = MaterialTheme.typography.headlineMedium,
                color = CadenceOnSurface,
            )
            Text(
                text = "Identify whether Root (5/3), 1st (6), or 2nd Inversion (6/4) is in the bass.",
                style = MaterialTheme.typography.bodyMedium,
                color = CadenceOnSurfaceVariant,
            )
        }

        CadenceCard(
            borderColor = CadenceElectricViolet.copy(alpha = 0.30f),
            backgroundBrush = Brush.linearGradient(
                listOf(CadenceHeroStart, CadenceHeroEnd),
            ),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                CadenceTagChip(text = question.chordLabel, accent = CadenceAmberGold)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    EarActionPill(if (arpeggiated) "Arp ✓" else "Arp") {
                        haptics.keyTap()
                        arpeggiated = true
                        onAuditionChord(question.targetMidiNotes, true)
                    }
                    EarActionPill(if (!arpeggiated) "Block ✓" else "Block") {
                        haptics.keyTap()
                        arpeggiated = false
                        onAuditionChord(question.targetMidiNotes, false)
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .align(Alignment.CenterHorizontally)
                    .clip(CircleShape)
                    .background(CadenceElectricViolet.copy(alpha = 0.25f))
                    .border(1.5.dp, CadencePrimary.copy(alpha = 0.6f), CircleShape)
                    .semantics { contentDescription = "Audition chord inversion" }
                    .clickable {
                        haptics.tick()
                        onAuditionChord(question.targetMidiNotes, arpeggiated)
                    },
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Filled.PlayArrow,
                    contentDescription = null,
                    tint = CadencePrimary,
                    modifier = Modifier.size(32.dp),
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "Listen closely to the lowest bass voice",
                style = MaterialTheme.typography.bodySmall,
                color = CadenceOnSurfaceVariant,
                modifier = Modifier.align(Alignment.CenterHorizontally),
            )
        }

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            ChordInversion.entries.forEach { inversion ->
                val isSelected = selectedInversion == inversion
                val showCorrect = answerVerified != null && inversion == question.targetInversion
                val showWrong = answerVerified == false && isSelected && inversion != question.targetInversion
                val accent = when {
                    showCorrect -> CadenceEmerald
                    showWrong -> CadenceErrorVivid
                    isSelected -> CadencePrimary
                    else -> CadenceCardBorder
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(
                            when {
                                showCorrect -> CadenceEmerald.copy(alpha = 0.14f)
                                showWrong -> CadenceErrorVivid.copy(alpha = 0.14f)
                                isSelected -> CadenceSelectedTint
                                else -> CadenceSurfaceFloating.copy(alpha = 0.72f)
                            },
                        )
                        .border(if (isSelected || showCorrect || showWrong) 1.5.dp else 1.dp, accent, RoundedCornerShape(14.dp))
                        .clickable(enabled = answerVerified == null) {
                            haptics.keyTap()
                            selectedInversion = inversion
                        }
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(CadenceSurfaceRecessed)
                            .border(1.dp, accent, RoundedCornerShape(8.dp))
                            .padding(horizontal = 8.dp, vertical = 5.dp),
                    ) {
                        Text(
                            text = inversion.figuredBass,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                            color = if (isSelected || showCorrect) accent else CadenceSecondary,
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${inversion.label} (${inversion.bassRole})",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = CadenceOnSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = inversion.description,
                            style = MaterialTheme.typography.bodySmall,
                            color = CadenceOnSurfaceVariant,
                        )
                    }
                    Icon(
                        imageVector = if (isSelected || showCorrect) Icons.Filled.CheckCircle else Icons.Outlined.RadioButtonUnchecked,
                        contentDescription = null,
                        tint = if (isSelected || showCorrect || showWrong) accent else CadenceOutline,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
        }

        answerVerified?.let { correct ->
            val accent = if (correct) CadenceEmerald else CadenceErrorVivid
            CadenceCard(borderColor = accent.copy(alpha = 0.55f)) {
                Text(
                    text = if (correct) {
                        "✓ ${question.targetInversion.label}! Bass voice is ${question.bassNoteLabel} • +$bonusXpPreview XP"
                    } else {
                        "Answer: ${question.targetInversion.label} (Bass: ${question.bassNoteLabel})"
                    },
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = accent,
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Voicing bottom → top: ${question.voicingNotesLabel}",
                    style = MaterialTheme.typography.bodySmall,
                    color = CadenceOnSurfaceVariant,
                )
                Spacer(modifier = Modifier.height(10.dp))
                MiniVoicingKeybed(
                    highlightedPitchClasses = question.highlightedPitchClasses,
                    thirdAccentNote = question.bassPitchClass,
                    thirdIntervalSymbol = "BASS",
                )
            }
        }

        Button(
            onClick = {
                val chosen = selectedInversion
                if (answerVerified == null) {
                    if (chosen != null) {
                        val isCorrect = chosen == question.targetInversion
                        if (isCorrect) {
                            haptics.confirm()
                            streak += 1
                            onPlaySuccessChime()
                        } else {
                            haptics.reject()
                            streak = 0
                            hearts = (hearts - 1).coerceAtLeast(0)
                            onAuditionChord(question.targetMidiNotes, true)
                        }
                        onSubmitInversionAnswer(isCorrect, bonusXpPreview, question.targetInversion)
                        answerVerified = isCorrect
                    }
                } else if (isSessionOver) {
                    haptics.keyTap()
                    questionIndex = 0
                    hearts = 3
                    streak = 0
                    selectedInversion = null
                    answerVerified = null
                    onAuditionChord(deck.first().targetMidiNotes, arpeggiated)
                } else {
                    haptics.keyTap()
                    val nextIdx = (questionIndex + 1).coerceAtMost(deck.lastIndex)
                    questionIndex = nextIdx
                    selectedInversion = null
                    answerVerified = null
                    onAuditionChord(deck[nextIdx].targetMidiNotes, arpeggiated)
                }
            },
            enabled = answerVerified != null || selectedInversion != null,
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
                    isSessionOver -> "Start New Inversion Drill"
                    answerVerified != null -> "Next Voicing"
                    selectedInversion == null -> "Select Inversion Above"
                    else -> "Check Inversion"
                },
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                modifier = Modifier.padding(vertical = 4.dp),
            )
        }
    }
}

@Composable
fun CadenceEarQuizSection(
    onPlayCadence: (List<List<Int>>) -> Unit,
    onPlaySuccessChime: () -> Unit,
    onSubmitCadenceAnswer: (Boolean, Int, CadenceType) -> Unit,
    onPlaySequence: (List<List<Int>>, Int) -> Unit = { _, _ -> },
    onPlayErrorTone: () -> Unit = {},
    onSubmitModalBitonalAnswer: (Boolean, Int, String, String) -> Unit = { _, _, _, _ -> },
) {
    val haptics = rememberCadenceHaptics()
    var cadenceSubTab by remember { mutableIntStateOf(0) }
    val deck = CadenceInversionCatalog.cadenceQuizDeck
    var questionIndex by remember { mutableIntStateOf(0) }
    var hearts by remember { mutableIntStateOf(3) }
    var streak by remember { mutableIntStateOf(0) }
    var selectedCadence by remember { mutableStateOf<CadenceType?>(null) }
    var answerVerified by remember { mutableStateOf<Boolean?>(null) }

    val question = deck[questionIndex.coerceIn(0, deck.lastIndex)]
    val isSessionOver = answerVerified != null && (questionIndex >= deck.lastIndex || hearts <= 0)
    val bonusXpPreview = 16 + (streak.coerceAtMost(5) * 2)

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(CadenceSurfaceRecessed)
                .border(1.dp, CadenceCardBorder, RoundedCornerShape(12.dp))
                .padding(4.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf("Classical Cadences", "Modal & Bitonal").forEachIndexed { idx, label ->
                    val selected = cadenceSubTab == idx
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (selected) CadenceSecondary.copy(alpha = 0.2f) else Color.Transparent)
                            .border(
                                1.dp,
                                if (selected) CadenceSecondary.copy(alpha = 0.6f) else Color.Transparent,
                                RoundedCornerShape(8.dp),
                            )
                            .clickable {
                                haptics.keyTap()
                                cadenceSubTab = idx
                            }
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            ),
                            color = if (selected) CadenceSecondary else CadenceOnSurfaceVariant,
                            maxLines = 1,
                            softWrap = false,
                        )
                    }
                }
            }
            val secSelected = cadenceSubTab == 2
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(if (secSelected) CadenceSecondary.copy(alpha = 0.2f) else Color.Transparent)
                    .border(
                        1.dp,
                        if (secSelected) CadenceSecondary.copy(alpha = 0.6f) else Color.Transparent,
                        RoundedCornerShape(8.dp),
                    )
                    .clickable {
                        haptics.keyTap()
                        cadenceSubTab = 2
                    }
                    .padding(vertical = 8.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "Secondary Dom Ear",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = if (secSelected) FontWeight.Bold else FontWeight.Medium,
                    ),
                    color = if (secSelected) CadenceSecondary else CadenceOnSurfaceVariant,
                    maxLines = 1,
                    softWrap = false,
                )
            }
        }

        if (cadenceSubTab == 1) {
            ModalBitonalEarSection(
                onPlaySequence = onPlaySequence,
                onPlaySuccessChime = onPlaySuccessChime,
                onPlayErrorTone = onPlayErrorTone,
                onRecordOutcome = onSubmitModalBitonalAnswer,
            )
        } else if (cadenceSubTab == 2) {
            SecondaryDomEarSection(
                onPlaySequence = onPlaySequence,
                onPlaySuccessChime = onPlaySuccessChime,
                onPlayErrorTone = onPlayErrorTone,
                onRecordOutcome = onSubmitModalBitonalAnswer,
            )
        } else {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = String.format(Locale.US, "CADENCE %02d/%02d  •  %s", questionIndex + 1, deck.size, question.keyLabel),
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = CadenceSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Row(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(CadenceSurfaceFloating)
                    .border(1.dp, CadenceCardBorder, CircleShape)
                    .padding(horizontal = 10.dp, vertical = 5.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                for (i in 0 until 3) {
                    Icon(
                        imageVector = if (i < hearts) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                        contentDescription = null,
                        tint = if (i < hearts) CadenceErrorVivid else CadenceOutline.copy(alpha = 0.45f),
                        modifier = Modifier.size(14.dp),
                    )
                }
            }
        }

        SegmentedStepBar(
            totalSteps = deck.size,
            completedCount = if (answerVerified != null) questionIndex + 1 else questionIndex,
            activeIndex = questionIndex.coerceAtMost(deck.lastIndex),
        )

        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = "Ear Training: Cadence Recognition",
                style = MaterialTheme.typography.headlineMedium,
                color = CadenceOnSurface,
            )
            Text(
                text = "Hear the 3-chord phrase in ${question.keyLabel} and identify how it resolves.",
                style = MaterialTheme.typography.bodyMedium,
                color = CadenceOnSurfaceVariant,
            )
        }

        CadenceCard(
            borderColor = CadenceSecondary.copy(alpha = 0.35f),
            backgroundBrush = Brush.linearGradient(
                listOf(CadenceHeroStart, CadenceCardSurface),
            ),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                CadenceTagChip(text = "Key: ${question.keyLabel}", accent = CadenceAmberGold)
                CadenceTagChip(text = "3-Chord Phrase", accent = CadenceSecondary)
            }
            Spacer(modifier = Modifier.height(16.dp))
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .align(Alignment.CenterHorizontally)
                    .clip(CircleShape)
                    .background(CadenceSecondary.copy(alpha = 0.25f))
                    .border(1.5.dp, CadenceSecondary.copy(alpha = 0.6f), CircleShape)
                    .semantics { contentDescription = "Audition cadence phrase" }
                    .clickable {
                        haptics.tick()
                        onPlayCadence(question.chordSequenceMidi)
                    },
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Filled.PlayArrow,
                    contentDescription = null,
                    tint = CadenceSecondary,
                    modifier = Modifier.size(32.dp),
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "Tap to play cadence progression",
                style = MaterialTheme.typography.bodySmall,
                color = CadenceOnSurfaceVariant,
                modifier = Modifier.align(Alignment.CenterHorizontally),
            )
        }

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            CadenceType.entries.forEach { cadence ->
                val isSelected = selectedCadence == cadence
                val showCorrect = answerVerified != null && cadence == question.targetCadence
                val showWrong = answerVerified == false && isSelected && cadence != question.targetCadence
                val accent = when {
                    showCorrect -> CadenceEmerald
                    showWrong -> CadenceErrorVivid
                    isSelected -> CadencePrimary
                    else -> CadenceCardBorder
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(
                            when {
                                showCorrect -> CadenceEmerald.copy(alpha = 0.14f)
                                showWrong -> CadenceErrorVivid.copy(alpha = 0.14f)
                                isSelected -> CadenceSelectedTint
                                else -> CadenceSurfaceFloating.copy(alpha = 0.72f)
                            },
                        )
                        .border(if (isSelected || showCorrect || showWrong) 1.5.dp else 1.dp, accent, RoundedCornerShape(14.dp))
                        .clickable(enabled = answerVerified == null) {
                            haptics.keyTap()
                            selectedCadence = cadence
                        }
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .clip(CircleShape)
                            .background(if (isSelected || showCorrect) accent else CadenceSurfaceRecessed)
                            .border(1.dp, accent, CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = cadence.letter,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = if (isSelected || showCorrect) CadenceOnPrimary else CadenceOnSurfaceVariant,
                        )
                    }
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "${cadence.label} (${cadence.romanFormula})",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = CadenceOnSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f),
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            CadenceTagChip(text = cadence.feelTag, accent = CadenceAmberGold)
                        }
                        Text(
                            text = cadence.description,
                            style = MaterialTheme.typography.bodySmall,
                            color = CadenceOnSurfaceVariant,
                        )
                    }
                }
            }
        }

        answerVerified?.let { correct ->
            val target = question.targetCadence
            val accent = if (correct) CadenceEmerald else CadenceErrorVivid
            CadenceCard(borderColor = accent.copy(alpha = 0.55f)) {
                Text(
                    text = if (correct) {
                        "✓ ${target.label} (${target.romanFormula}) • +$bonusXpPreview XP"
                    } else {
                        "Answer: ${target.label} (${target.romanFormula})"
                    },
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = accent,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Chords heard: ${question.chordNames.joinToString(" → ")}",
                    style = MaterialTheme.typography.bodySmall,
                    color = CadenceOnSurfaceVariant,
                )
            }
        }

        Button(
            onClick = {
                val chosen = selectedCadence
                if (answerVerified == null) {
                    if (chosen != null) {
                        val isCorrect = chosen == question.targetCadence
                        if (isCorrect) {
                            haptics.confirm()
                            streak += 1
                            onPlaySuccessChime()
                        } else {
                            haptics.reject()
                            streak = 0
                            hearts = (hearts - 1).coerceAtLeast(0)
                            onPlayCadence(question.chordSequenceMidi)
                        }
                        onSubmitCadenceAnswer(isCorrect, bonusXpPreview, question.targetCadence)
                        answerVerified = isCorrect
                    }
                } else if (isSessionOver) {
                    haptics.keyTap()
                    questionIndex = 0
                    hearts = 3
                    streak = 0
                    selectedCadence = null
                    answerVerified = null
                    onPlayCadence(deck.first().chordSequenceMidi)
                } else {
                    haptics.keyTap()
                    val nextIdx = (questionIndex + 1).coerceAtMost(deck.lastIndex)
                    questionIndex = nextIdx
                    selectedCadence = null
                    answerVerified = null
                    onPlayCadence(deck[nextIdx].chordSequenceMidi)
                }
            },
            enabled = answerVerified != null || selectedCadence != null,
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
                    isSessionOver -> "Start New Cadence Drill"
                    answerVerified != null -> "Next Cadence"
                    selectedCadence == null -> "Select Cadence Type Above"
                    else -> "Check Cadence"
                },
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                modifier = Modifier.padding(vertical = 4.dp),
            )
        }
        }
    }
}

@Composable
fun SolfegeEarSection(
    externalNoteId: String? = null,
    externalNoteNonce: Int = 0,
    onPlaySequence: (List<List<Int>>, Int) -> Unit,
    onPlaySuccessChime: () -> Unit,
    onPlayErrorTone: () -> Unit,
    onSubmitSolfegeAnswer: (Boolean, Int, ScaleDegreeItem) -> Unit,
    modifier: Modifier = Modifier,
) {
    val haptics = rememberCadenceHaptics()
    val deck = SolfegeCatalog.quizDeck
    var displayMode by remember { mutableStateOf(SolfegeDisplayMode.MovableDo) }
    var questionIndex by remember { mutableIntStateOf(0) }
    var hearts by remember { mutableIntStateOf(3) }
    var streak by remember { mutableIntStateOf(0) }
    var selectedDegree by remember { mutableStateOf<ScaleDegreeItem?>(null) }
    var answerVerified by remember { mutableStateOf<Boolean?>(null) }

    val question = deck[questionIndex.coerceIn(0, deck.lastIndex)]
    val isSessionOver = answerVerified != null && (questionIndex >= deck.lastIndex || hearts <= 0)
    val bonusXpPreview = 14 + (streak.coerceAtMost(5) * 2)

    fun submitChosenDegree(chosen: ScaleDegreeItem) {
        if (answerVerified != null) return
        val isCorrect = chosen == question.targetDegree
        if (isCorrect) {
            haptics.confirm()
            streak += 1
            onPlaySuccessChime()
        } else {
            haptics.reject()
            streak = 0
            hearts = (hearts - 1).coerceAtLeast(0)
            onPlayErrorTone()
        }
        onSubmitSolfegeAnswer(isCorrect, bonusXpPreview, question.targetDegree)
        answerVerified = isCorrect
    }

    LaunchedEffect(externalNoteNonce) {
        if (externalNoteNonce > 0 && externalNoteId != null && answerVerified == null) {
            val midi = MusicTheoryCatalog.midiForNoteId(externalNoteId)
            val matched = SolfegeCatalog.matchesMidiPitchClass(midi, question)
            if (matched != null) {
                selectedDegree = matched
                submitChosenDegree(matched)
            }
        }
    }

    var showSightSingingCoach by remember { mutableStateOf(false) }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(CadenceSurfaceRecessed)
                .border(1.dp, CadenceCardBorder, RoundedCornerShape(12.dp))
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            listOf(false to "Degree Quiz", true to "Sight-Singing").forEach { (isCoach, label) ->
                val selected = showSightSingingCoach == isCoach
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (selected) CadenceSecondary.copy(alpha = 0.2f) else Color.Transparent)
                        .border(
                            1.dp,
                            if (selected) CadenceSecondary.copy(alpha = 0.6f) else Color.Transparent,
                            RoundedCornerShape(8.dp),
                        )
                        .clickable {
                            haptics.keyTap()
                            showSightSingingCoach = isCoach
                        }
                        .padding(vertical = 8.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        ),
                        color = if (selected) CadenceSecondary else CadenceOnSurfaceVariant,
                    )
                }
            }
        }

        if (showSightSingingCoach) {
            SightSingingCoachSection(
                onPlaySequence = onPlaySequence,
                onPlaySuccessChime = onPlaySuccessChime,
                onPlayErrorTone = onPlayErrorTone,
            )
        } else {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(CadenceSurfaceRecessed)
                    .border(1.dp, CadenceCardBorder, RoundedCornerShape(12.dp))
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                SolfegeDisplayMode.entries.forEach { mode ->
                val selected = displayMode == mode
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (selected) CadencePrimary.copy(alpha = 0.2f) else Color.Transparent)
                        .border(
                            1.dp,
                            if (selected) CadencePrimary.copy(alpha = 0.6f) else Color.Transparent,
                            RoundedCornerShape(8.dp),
                        )
                        .clickable {
                            haptics.keyTap()
                            displayMode = mode
                        }
                        .padding(vertical = 8.dp),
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

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = String.format(Locale.US, "DEGREE %02d/%02d  •  %s", questionIndex + 1, deck.size, question.keyLabel),
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = CadenceSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Row(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(CadenceSurfaceFloating)
                    .border(1.dp, CadenceCardBorder, CircleShape)
                    .padding(horizontal = 10.dp, vertical = 5.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                for (i in 0 until 3) {
                    Icon(
                        imageVector = if (i < hearts) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                        contentDescription = null,
                        tint = if (i < hearts) CadenceErrorVivid else CadenceOutline,
                        modifier = Modifier.size(14.dp),
                    )
                }
            }
        }

        SegmentedStepBar(
            totalSteps = deck.size,
            completedCount = questionIndex + if (answerVerified != null) 1 else 0,
            activeIndex = questionIndex,
        )

        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = "Functional Ear: Scale Degrees",
                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                color = CadenceOnSurface,
            )
            Text(
                text = "Hear the I–IV–V–I cadence in ${question.keyLabel}, then name the target degree (or play it via USB MIDI).",
                style = MaterialTheme.typography.bodySmall,
                color = CadenceOnSurfaceVariant,
            )
        }

        CadenceCard(
            borderColor = CadenceSecondary.copy(alpha = 0.28f),
            backgroundBrush = Brush.verticalGradient(listOf(CadenceHeroStart, CadenceCardSurface)),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                CadenceTagChip(text = "Key: ${question.keyLabel}", accent = CadenceAmberGold)
                CadenceTagChip(text = "I–IV–V–I Context", accent = CadenceSecondary)
            }
            Spacer(modifier = Modifier.height(14.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Button(
                    onClick = {
                        haptics.keyTap()
                        onPlaySequence(question.fullPromptSequenceMidi, 440)
                    },
                    modifier = Modifier.weight(1.3f),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CadencePrimary,
                        contentColor = CadenceOnPrimary,
                    ),
                ) {
                    Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(5.dp))
                    Text("Cadence + Note", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
                }
                OutlinedButton(
                    onClick = {
                        haptics.keyTap()
                        onPlaySequence(listOf(listOf(question.targetMidi)), 620)
                    },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                ) {
                    Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(5.dp))
                    Text("Replay Note", style = MaterialTheme.typography.labelMedium)
                }
            }
        }

        // 7 Scale Degree Grid (4 + 3 clean layout)
        val row1 = ScaleDegreeItem.entries.take(4)
        val row2 = ScaleDegreeItem.entries.drop(4)
        listOf(row1, row2).forEach { degreeRow ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                degreeRow.forEach { item ->
                    val isSelected = selectedDegree == item
                    val showCorrect = answerVerified != null && item == question.targetDegree
                    val showWrong = answerVerified == false && isSelected && item != question.targetDegree
                    val accent = when {
                        showCorrect -> CadenceEmerald
                        showWrong -> CadenceErrorVivid
                        isSelected -> CadencePrimary
                        else -> CadenceCardBorder
                    }
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                when {
                                    showCorrect -> CadenceEmerald.copy(alpha = 0.16f)
                                    showWrong -> CadenceErrorVivid.copy(alpha = 0.16f)
                                    isSelected -> CadenceSelectedTint
                                    else -> CadenceSurfaceFloating
                                },
                            )
                            .border(if (isSelected || showCorrect || showWrong) 1.5.dp else 1.dp, accent, RoundedCornerShape(12.dp))
                            .clickable(enabled = answerVerified == null) {
                                haptics.keyTap()
                                selectedDegree = item
                            }
                            .padding(vertical = 12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text(
                            text = item.labelFor(displayMode),
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                            color = when {
                                showCorrect -> CadenceEmerald
                                showWrong -> CadenceErrorVivid
                                isSelected -> CadencePrimary
                                else -> CadenceOnSurface
                            },
                        )
                        Text(
                            text = if (displayMode == SolfegeDisplayMode.MovableDo) "Deg ${item.degree}" else item.solfege,
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            color = CadenceOnSurfaceVariant,
                        )
                    }
                }
            }
        }

        answerVerified?.let { correct ->
            val target = question.targetDegree
            val accent = if (correct) CadenceEmerald else CadenceErrorVivid
            CadenceCard(borderColor = accent.copy(alpha = 0.55f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (correct) {
                                "✓ ${target.solfege} (Degree ${target.degree}) • +$bonusXpPreview XP"
                            } else {
                                "Target was ${target.solfege} (Degree ${target.degree})"
                            },
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = accent,
                        )
                        Text(
                            text = target.tendencyHint,
                            style = MaterialTheme.typography.bodySmall,
                            color = CadenceOnSurfaceVariant,
                        )
                    }
                    EarActionPill(label = "Resolve") {
                        onPlaySequence(question.resolutionMidi, 440)
                    }
                }
            }
        }

        Button(
            onClick = {
                val chosen = selectedDegree
                if (answerVerified == null) {
                    if (chosen != null) {
                        submitChosenDegree(chosen)
                    }
                } else if (isSessionOver) {
                    haptics.keyTap()
                    questionIndex = 0
                    hearts = 3
                    streak = 0
                    selectedDegree = null
                    answerVerified = null
                    onPlaySequence(deck.first().fullPromptSequenceMidi, 440)
                } else {
                    haptics.keyTap()
                    val nextIdx = (questionIndex + 1).coerceAtMost(deck.lastIndex)
                    questionIndex = nextIdx
                    selectedDegree = null
                    answerVerified = null
                    onPlaySequence(deck[nextIdx].fullPromptSequenceMidi, 440)
                }
            },
            enabled = answerVerified != null || selectedDegree != null,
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
                    isSessionOver -> "Start New Solfège Set"
                    answerVerified != null -> "Next Scale Degree"
                    selectedDegree == null -> "Select Scale Degree Above"
                    else -> "Check Scale Degree"
                },
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                modifier = Modifier.padding(vertical = 4.dp),
            )
        }
        }
    }
}

@Composable
private fun EarActionPill(
    label: String,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(7.dp))
            .background(CadenceSurfaceFloating)
            .border(1.dp, CadenceCardBorder, RoundedCornerShape(7.dp))
            .clickable { onClick() }
            .padding(horizontal = 8.dp, vertical = 4.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = CadenceOnSurface,
        )
    }
}
