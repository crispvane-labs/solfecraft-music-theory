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
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Timer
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import au.curatedtech.musictheorymaster.data.UserProgress
import au.curatedtech.musictheorymaster.data.WeakSpotCategory
import au.curatedtech.musictheorymaster.model.ExamGrade
import au.curatedtech.musictheorymaster.model.ExamTier
import au.curatedtech.musictheorymaster.model.MockExamGenerator
import au.curatedtech.musictheorymaster.model.MockExamQuestion
import au.curatedtech.musictheorymaster.model.MockExamResult
import au.curatedtech.musictheorymaster.model.MockExamScorer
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
import au.curatedtech.musictheorymaster.ui.theme.CadenceSurfaceContainerHigh
import au.curatedtech.musictheorymaster.ui.theme.CadenceSurfaceFloating
import au.curatedtech.musictheorymaster.ui.theme.CadenceSurfaceRecessed
import kotlinx.coroutines.delay
import java.util.Locale

private enum class MockExamStage {
    Lobby,
    Active,
    Results,
}

@Composable
fun MockExamSection(
    progress: UserProgress,
    onPlayAudioSequence: (List<List<Int>>, Int) -> Unit,
    onPlaySuccessChime: () -> Unit,
    onPlayErrorTone: () -> Unit,
    onRecordWeakSpotOutcome: (String, WeakSpotCategory, String, Boolean) -> Unit,
    onCompleteMockExam: (Int, Int, Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val haptics = rememberCadenceHaptics()
    var selectedGrade by remember { mutableStateOf(ExamGrade.Grade1) }
    var stage by remember { mutableStateOf(MockExamStage.Lobby) }
    var seed by remember { mutableIntStateOf(0) }
    var questions by remember { mutableStateOf<List<MockExamQuestion>>(emptyList()) }
    var currentIndex by remember { mutableIntStateOf(0) }
    var answers by remember { mutableStateOf<Map<Int, Int>>(emptyMap()) }
    var secondsLeft by remember { mutableIntStateOf(ExamGrade.Grade1.timeLimitSec) }
    var latestResult by remember { mutableStateOf<MockExamResult?>(null) }

    fun finishExam() {
        val elapsed = (selectedGrade.timeLimitSec - secondsLeft).coerceIn(0, selectedGrade.timeLimitSec)
        val result = MockExamScorer.gradeExam(
            grade = selectedGrade,
            questions = questions,
            selectedAnswers = answers,
            elapsedSec = elapsed,
        )
        latestResult = result
        stage = MockExamStage.Results
        if (result.tier != ExamTier.NeedsReview) {
            onPlaySuccessChime()
        } else {
            onPlayErrorTone()
        }
        result.missedQuestions.forEach { missed ->
            val q = missed.question
            onRecordWeakSpotOutcome(q.weakSpotKey, q.domain.weakSpotCategory, q.weakSpotLabel, false)
        }
        onCompleteMockExam(selectedGrade.level, result.scorePercent, result.xpEarned)
    }

    LaunchedEffect(stage, selectedGrade, seed) {
        if (stage == MockExamStage.Active) {
            while (secondsLeft > 0 && stage == MockExamStage.Active) {
                delay(1_000L)
                secondsLeft -= 1
            }
            if (secondsLeft <= 0 && stage == MockExamStage.Active) {
                finishExam()
            }
        }
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        when (stage) {
            MockExamStage.Lobby -> {
                CadenceCard(borderColor = CadencePrimary.copy(alpha = 0.35f)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "TIMED MOCK EXAM SIMULATOR",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    letterSpacing = 0.7.sp,
                                    fontWeight = FontWeight.Bold,
                                ),
                                color = CadenceSecondary,
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Grades 1–8 Exam Conditions",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = CadenceOnSurface,
                            )
                        }
                        CadenceTagChip(text = "No Hints", accent = CadenceAmberGold)
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Mixes sight-reading, key signatures, intervals, chords, inversions, cadences, and rhythm under a real countdown timer. Missed questions sync to Weak Spot Review.",
                        style = MaterialTheme.typography.bodySmall,
                        color = CadenceOnSurfaceVariant,
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    ExamGrade.entries.forEach { grade ->
                        val isSelected = selectedGrade == grade
                        val best = progress.bestExamScores[grade.level]
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    if (isSelected) CadencePrimary.copy(alpha = 0.14f) else CadenceSurfaceRecessed,
                                )
                                .border(
                                    width = if (isSelected) 1.5.dp else 1.dp,
                                    color = if (isSelected) CadencePrimary else CadenceCardBorder,
                                    shape = RoundedCornerShape(12.dp),
                                )
                                .clickable {
                                    haptics.keyTap()
                                    selectedGrade = grade
                                }
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Text(
                                        text = grade.label,
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = if (isSelected) CadencePrimary else CadenceOnSurface,
                                    )
                                    Text(
                                        text = "${grade.questionCount} Qs • ${grade.timeLimitSec / 60} min",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = CadenceSecondary,
                                    )
                                }
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = grade.subtitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = CadenceOnSurfaceVariant,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            if (best != null) {
                                Spacer(modifier = Modifier.width(8.dp))
                                CadenceTagChip(
                                    text = "Best $best%",
                                    accent = if (best >= ExamTier.Distinction.minPercent) CadenceEmerald else CadenceAmberGold,
                                )
                            }
                        }
                    }
                }

                Button(
                    onClick = {
                        haptics.keyTap()
                        questions = MockExamGenerator.generateExam(selectedGrade, seed = seed)
                        answers = emptyMap()
                        currentIndex = 0
                        secondsLeft = selectedGrade.timeLimitSec
                        latestResult = null
                        stage = MockExamStage.Active
                        questions.firstOrNull()?.audioSequenceMidi?.let { seq ->
                            onPlayAudioSequence(seq, questions.first().audioStepMs)
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    contentPadding = PaddingValues(vertical = 15.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CadencePrimary,
                        contentColor = CadenceOnPrimary,
                    ),
                ) {
                    Icon(
                        imageVector = Icons.Filled.PlayArrow,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Start ${selectedGrade.label} Timed Exam",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    )
                }
            }

            MockExamStage.Active -> {
                val question = questions.getOrNull(currentIndex)
                if (question == null) {
                    stage = MockExamStage.Lobby
                    return@Column
                }
                val mins = secondsLeft / 60
                val secs = secondsLeft % 60
                val timeLabel = String.format(Locale.US, "%02d:%02d", mins, secs)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "${selectedGrade.label.uppercase()} • Q${currentIndex + 1}/${questions.size}",
                        style = MaterialTheme.typography.labelSmall.copy(
                            letterSpacing = 0.7.sp,
                            fontWeight = FontWeight.Bold,
                        ),
                        color = CadenceSecondary,
                    )
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(
                                if (secondsLeft <= 45) CadenceErrorVivid.copy(alpha = 0.16f) else CadenceSurfaceFloating,
                            )
                            .border(
                                1.dp,
                                if (secondsLeft <= 45) CadenceErrorVivid.copy(alpha = 0.6f) else CadenceCardBorder,
                                RoundedCornerShape(8.dp),
                            )
                            .padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Timer,
                            contentDescription = "Exam timer",
                            tint = if (secondsLeft <= 45) CadenceErrorVivid else CadenceAmberGold,
                            modifier = Modifier.size(14.dp),
                        )
                        Text(
                            text = timeLabel,
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = if (secondsLeft <= 45) CadenceErrorVivid else CadenceOnSurface,
                        )
                    }
                }

                SegmentedStepBar(
                    totalSteps = questions.size,
                    completedCount = answers.size,
                    activeIndex = currentIndex,
                )

                CadenceCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        CadenceTagChip(text = question.domain.label, accent = CadencePrimary)
                        Text(
                            text = "${answers.size}/${questions.size} answered",
                            style = MaterialTheme.typography.labelSmall,
                            color = CadenceOnSurfaceVariant,
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = question.promptTitle,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = CadenceOnSurface,
                    )
                    Text(
                        text = question.promptSubtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = CadenceOnSurfaceVariant,
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    when {
                        question.staffNoteId != null -> {
                            SingleNoteStaveCanvas(
                                targetNoteId = question.staffNoteId,
                                feedbackCorrect = null,
                                clefMode = question.staffClefMode,
                            )
                        }
                        question.keySignatureSpec != null -> {
                            KeySignatureStaveCanvas(
                                spec = question.keySignatureSpec,
                                clefMode = question.staffClefMode,
                                revealed = false,
                                feedbackCorrect = null,
                            )
                        }
                        question.audioSequenceMidi != null -> {
                            Button(
                                onClick = {
                                    haptics.keyTap()
                                    onPlayAudioSequence(question.audioSequenceMidi, question.audioStepMs)
                                },
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = CadenceSurfaceContainerHigh,
                                    contentColor = CadenceSecondary,
                                ),
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Play Exam Prompt Audio",
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                )
                            }
                        }
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    val picked = answers[currentIndex]
                    question.options.forEachIndexed { optIdx, optLabel ->
                        val isSelected = picked == optIdx
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    if (isSelected) CadencePrimary.copy(alpha = 0.22f) else CadenceSurfaceFloating,
                                )
                                .border(
                                    width = if (isSelected) 1.5.dp else 1.dp,
                                    color = if (isSelected) CadencePrimary else CadenceCardBorder,
                                    shape = RoundedCornerShape(12.dp),
                                )
                                .clickable {
                                    haptics.keyTap()
                                    answers = answers + (currentIndex to optIdx)
                                }
                                .padding(horizontal = 14.dp, vertical = 13.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = listOf("A", "B", "C", "D").getOrElse(optIdx) { "?" },
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = if (isSelected) CadencePrimary else CadenceOnSurfaceVariant,
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = optLabel,
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                ),
                                color = CadenceOnSurface,
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    OutlinedButton(
                        onClick = {
                            haptics.keyTap()
                            if (currentIndex > 0) {
                                currentIndex -= 1
                                questions[currentIndex].audioSequenceMidi?.let { seq ->
                                    onPlayAudioSequence(seq, questions[currentIndex].audioStepMs)
                                }
                            } else {
                                stage = MockExamStage.Lobby
                            }
                        },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                    ) {
                        Text(if (currentIndex > 0) "Previous" else "Exit Exam")
                    }

                    Button(
                        onClick = {
                            haptics.keyTap()
                            if (currentIndex < questions.lastIndex) {
                                currentIndex += 1
                                questions[currentIndex].audioSequenceMidi?.let { seq ->
                                    onPlayAudioSequence(seq, questions[currentIndex].audioStepMs)
                                }
                            } else {
                                finishExam()
                            }
                        },
                        modifier = Modifier.weight(1.3f),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (currentIndex < questions.lastIndex) CadenceSecondary else CadenceEmerald,
                            contentColor = CadenceOnPrimary,
                        ),
                    ) {
                        Text(
                            text = if (currentIndex < questions.lastIndex) "Next Question" else "Submit Exam",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        )
                    }
                }
            }

            MockExamStage.Results -> {
                val result = latestResult ?: return@Column
                val tierAccent = when (result.tier) {
                    ExamTier.Distinction -> CadenceEmerald
                    ExamTier.Merit -> CadenceSecondary
                    ExamTier.Pass -> CadenceAmberGold
                    ExamTier.NeedsReview -> CadenceErrorVivid
                }

                CadenceCard(borderColor = tierAccent.copy(alpha = 0.55f)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column {
                            Text(
                                text = "${result.grade.label.uppercase()} RESULTS",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    letterSpacing = 0.7.sp,
                                    fontWeight = FontWeight.Bold,
                                ),
                                color = tierAccent,
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "${result.tier.label} • ${result.scorePercent}%",
                                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold),
                                color = CadenceOnSurface,
                            )
                            Text(
                                text = "${result.correctCount} / ${result.totalCount} correct • +${result.xpEarned} XP",
                                style = MaterialTheme.typography.bodySmall,
                                color = CadenceOnSurfaceVariant,
                            )
                        }
                        CadenceTagChip(text = result.tier.label, accent = tierAccent)
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "DOMAIN BREAKDOWN",
                        style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.7.sp),
                        color = CadenceOnSurfaceVariant,
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        result.domainBreakdown.forEach { summary ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(9.dp))
                                    .background(CadenceSurfaceRecessed)
                                    .padding(horizontal = 10.dp, vertical = 7.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = summary.domain.label,
                                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = CadenceOnSurface,
                                )
                                Text(
                                    text = "${summary.correctCount}/${summary.totalCount} (${summary.percent}%)",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = if (summary.percent >= 75) CadenceEmerald else CadenceAmberGold,
                                )
                            }
                        }
                    }
                }

                if (result.missedQuestions.isNotEmpty()) {
                    CadenceCard {
                        Text(
                            text = "MISSED QUESTIONS REVIEW (${result.missedQuestions.size})",
                            style = MaterialTheme.typography.labelSmall.copy(
                                letterSpacing = 0.7.sp,
                                fontWeight = FontWeight.Bold,
                            ),
                            color = CadenceErrorVivid,
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            result.missedQuestions.forEach { missed ->
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(CadenceSurfaceRecessed)
                                        .border(1.dp, CadenceCardBorder, RoundedCornerShape(10.dp))
                                        .padding(10.dp),
                                    verticalArrangement = Arrangement.spacedBy(3.dp),
                                ) {
                                    Text(
                                        text = missed.question.promptTitle,
                                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                        color = CadenceOnSurface,
                                    )
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.CheckCircle,
                                            contentDescription = null,
                                            tint = CadenceEmerald,
                                            modifier = Modifier.size(14.dp),
                                        )
                                        Text(
                                            text = "Correct: ${missed.question.correctOption}",
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                            color = CadenceEmerald,
                                        )
                                    }
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Close,
                                            contentDescription = null,
                                            tint = CadenceErrorVivid,
                                            modifier = Modifier.size(14.dp),
                                        )
                                        Text(
                                            text = "Yours: ${missed.selectedOption ?: "Unanswered"}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = CadenceErrorVivid,
                                        )
                                    }
                                    Text(
                                        text = missed.question.explanation,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = CadenceOnSurfaceVariant,
                                    )
                                }
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    OutlinedButton(
                        onClick = {
                            haptics.keyTap()
                            stage = MockExamStage.Lobby
                        },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                    ) {
                        Text("Change Grade")
                    }
                    Button(
                        onClick = {
                            haptics.keyTap()
                            seed += 1
                            questions = MockExamGenerator.generateExam(selectedGrade, seed = seed)
                            answers = emptyMap()
                            currentIndex = 0
                            secondsLeft = selectedGrade.timeLimitSec
                            latestResult = null
                            stage = MockExamStage.Active
                            questions.firstOrNull()?.audioSequenceMidi?.let { seq ->
                                onPlayAudioSequence(seq, questions.first().audioStepMs)
                            }
                        },
                        modifier = Modifier.weight(1.3f),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = CadencePrimary,
                            contentColor = CadenceOnPrimary,
                        ),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Refresh,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("New ${selectedGrade.label} Set")
                    }
                }
            }
        }
    }
}
