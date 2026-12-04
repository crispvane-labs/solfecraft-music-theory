package au.curatedtech.musictheorymaster.ui.screens

import androidx.activity.compose.LocalActivityResultRegistryOwner
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import au.curatedtech.musictheorymaster.model.CustomDeckImportResult
import au.curatedtech.musictheorymaster.model.CustomDeckTopic
import au.curatedtech.musictheorymaster.model.CustomStudyDeck
import au.curatedtech.musictheorymaster.model.CustomStudyDeckEngine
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
import au.curatedtech.musictheorymaster.ui.theme.CadenceOutline
import au.curatedtech.musictheorymaster.ui.theme.CadencePrimary
import au.curatedtech.musictheorymaster.ui.theme.CadenceSecondary
import au.curatedtech.musictheorymaster.ui.theme.CadenceSelectedTint
import au.curatedtech.musictheorymaster.ui.theme.CadenceSurfaceFloating
import au.curatedtech.musictheorymaster.ui.theme.CadenceSurfaceRecessed
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream

@Composable
fun CustomStudyDecksSection(
    savedDecks: List<CustomStudyDeck> = emptyList(),
    onSaveCustomDeck: (CustomStudyDeck) -> Unit = {},
    onDeleteCustomDeck: (String) -> Unit = {},
    onExportCustomDecksJson: suspend () -> String = { CustomStudyDeckEngine.exportDecksJson(savedDecks) },
    onImportCustomDecksJson: suspend (String) -> CustomDeckImportResult = { CustomStudyDeckEngine.importDecksJson(it) },
    onPlayAudioSequence: (List<List<Int>>, Int) -> Unit = { _, _ -> },
    onPlaySuccessChime: () -> Unit = {},
    onPlayErrorTone: () -> Unit = {},
    onRecordXpBonus: (Int) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val haptics = rememberCadenceHaptics()
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val isInspection = LocalInspectionMode.current
    val hasRegistryOwner = LocalActivityResultRegistryOwner.current != null

    var draftTitle by remember { mutableStateOf("Grade 5 Homework Mix") }
    var draftTopics by remember {
        mutableStateOf(setOf(CustomDeckTopic.KeySignatures, CustomDeckTopic.Intervals))
    }
    var draftGrade by remember { mutableIntStateOf(5) }
    var draftQuestionCount by remember { mutableIntStateOf(5) }
    var transferMessage by remember { mutableStateOf<String?>(null) }
    var transferError by remember { mutableStateOf(false) }

    var activeDeck by remember { mutableStateOf<CustomStudyDeck?>(null) }
    var quizIdx by remember(activeDeck?.id) { mutableIntStateOf(0) }
    var quizSelectedIdx by remember(activeDeck?.id, quizIdx) { mutableStateOf<Int?>(null) }
    var quizVerified by remember(activeDeck?.id, quizIdx) { mutableStateOf<Boolean?>(null) }
    var quizScore by remember(activeDeck?.id) { mutableIntStateOf(0) }
    var awardedDeckIds by remember { mutableStateOf(emptySet<String>()) }

    val exportLauncher = if (!isInspection && hasRegistryOwner) {
        rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
            if (uri == null) return@rememberLauncherForActivityResult
            coroutineScope.launch {
                runCatching {
                    val json = onExportCustomDecksJson()
                    withContext(Dispatchers.IO) {
                        context.contentResolver.openOutputStream(uri)?.use { stream ->
                            stream.write(json.toByteArray(Charsets.UTF_8))
                            stream.flush()
                        } ?: error("Unable to open output destination.")
                    }
                }.onSuccess {
                    transferError = false
                    transferMessage = "Exported ${savedDecks.size} custom deck(s) with SHA-256 verification."
                }.onFailure { err ->
                    transferError = true
                    transferMessage = "Export failed: ${err.message ?: "unknown error"}"
                }
            }
        }
    } else {
        null
    }

    val importLauncher = if (!isInspection && hasRegistryOwner) {
        rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
            if (uri == null) return@rememberLauncherForActivityResult
            coroutineScope.launch {
                val raw = withContext(Dispatchers.IO) {
                    runCatching {
                        context.contentResolver.openInputStream(uri)?.use { input ->
                            val buffer = ByteArray(4096)
                            val out = ByteArrayOutputStream()
                            var total = 0
                            while (true) {
                                val read = input.read(buffer)
                                if (read <= 0) break
                                total += read
                                if (total > CustomStudyDeckEngine.MAX_IMPORT_BYTES) {
                                    return@use null
                                }
                                out.write(buffer, 0, read)
                            }
                            out.toByteArray().toString(Charsets.UTF_8)
                        }
                    }.getOrNull()
                }
                if (raw == null) {
                    transferError = true
                    transferMessage = "Import rejected: unreadable file or exceeds 64 KB limit."
                    return@launch
                }
                when (val result = onImportCustomDecksJson(raw)) {
                    is CustomDeckImportResult.Success -> {
                        transferError = false
                        transferMessage = "Imported ${result.decks.size} verified homework deck(s)."
                    }
                    is CustomDeckImportResult.Failure -> {
                        transferError = true
                        transferMessage = result.reason
                    }
                }
            }
        }
    } else {
        null
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        val runningDeck = activeDeck
        if (runningDeck != null) {
            val questions = remember(runningDeck.id, runningDeck.questionCount, runningDeck.topics, runningDeck.targetGrade) {
                CustomStudyDeckEngine.generateQuestions(runningDeck)
            }
            if (questions.isNotEmpty()) {
                val q = questions[quizIdx.coerceIn(0, questions.lastIndex)]
                CadenceCard(borderColor = CadencePrimary.copy(alpha = 0.45f)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "CUSTOM DECK QUIZ • ${runningDeck.title.uppercase()}",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    letterSpacing = 0.7.sp,
                                    fontWeight = FontWeight.Bold,
                                ),
                                color = CadenceSecondary,
                            )
                            Text(
                                text = q.subtitle,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = CadenceOnSurface,
                            )
                        }
                        CadenceTagChip(text = "$quizScore/${questions.size} Score", accent = CadenceEmerald)
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    SegmentedStepBar(
                        totalSteps = questions.size,
                        completedCount = if (quizVerified != null) quizIdx + 1 else quizIdx,
                        activeIndex = quizIdx.coerceAtMost(questions.lastIndex),
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = q.prompt,
                        style = MaterialTheme.typography.bodyMedium,
                        color = CadenceOnSurface,
                    )
                    if (q.audioSequence.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Button(
                            onClick = {
                                haptics.keyTap()
                                onPlayAudioSequence(q.audioSequence, q.stepDurationMs)
                            },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = CadenceSecondary,
                                contentColor = CadenceOnPrimary,
                            ),
                        ) {
                            Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Audition Question Audio", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        q.choices.forEachIndexed { idx, label ->
                            val isSelected = quizSelectedIdx == idx
                            val isCorrectChoice = idx == q.correctIndex
                            val bgColor = when {
                                quizVerified != null && isCorrectChoice -> CadenceEmerald.copy(alpha = 0.18f)
                                quizVerified == false && isSelected && !isCorrectChoice -> CadenceErrorVivid.copy(alpha = 0.18f)
                                isSelected -> CadenceSelectedTint
                                else -> CadenceSurfaceFloating
                            }
                            val borderColor = when {
                                quizVerified != null && isCorrectChoice -> CadenceEmerald
                                quizVerified == false && isSelected && !isCorrectChoice -> CadenceErrorVivid
                                isSelected -> CadencePrimary
                                else -> CadenceCardBorder
                            }
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(bgColor)
                                    .border(1.2.dp, borderColor, RoundedCornerShape(10.dp))
                                    .clickable(enabled = quizVerified == null) {
                                        haptics.keyTap()
                                        quizSelectedIdx = idx
                                        val ok = isCorrectChoice
                                        quizVerified = ok
                                        if (ok) {
                                            quizScore += 1
                                            onPlaySuccessChime()
                                        } else {
                                            onPlayErrorTone()
                                        }
                                        if (quizIdx == questions.lastIndex && runningDeck.id !in awardedDeckIds) {
                                            awardedDeckIds = awardedDeckIds + runningDeck.id
                                            onRecordXpBonus(15)
                                        }
                                    }
                                    .padding(horizontal = 12.dp, vertical = 11.dp),
                            ) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontWeight = if (isSelected || (quizVerified != null && isCorrectChoice)) FontWeight.Bold else FontWeight.Medium,
                                    ),
                                    color = CadenceOnSurface,
                                )
                            }
                        }
                    }

                    if (quizVerified != null) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = q.explanation,
                            style = MaterialTheme.typography.bodySmall,
                            color = CadenceOnSurfaceVariant,
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            OutlinedButton(
                                onClick = {
                                    haptics.keyTap()
                                    activeDeck = null
                                },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(10.dp),
                            ) {
                                Text("Exit Deck")
                            }
                            Button(
                                onClick = {
                                    haptics.keyTap()
                                    if (quizIdx < questions.lastIndex) {
                                        quizIdx += 1
                                    } else {
                                        activeDeck = null
                                    }
                                },
                                modifier = Modifier.weight(1.3f),
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = CadencePrimary,
                                    contentColor = CadenceOnPrimary,
                                ),
                            ) {
                                Text(
                                    text = if (quizIdx < questions.lastIndex) "Next Question" else "Finish (+15 XP)",
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                )
                            }
                        }
                    }
                }
                return@Column
            }
        }

        // Builder Card
        CadenceCard(borderColor = CadencePrimary.copy(alpha = 0.35f)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "CUSTOM PRACTICE DECK BUILDER",
                        style = MaterialTheme.typography.labelSmall.copy(
                            letterSpacing = 0.8.sp,
                            fontWeight = FontWeight.Bold,
                        ),
                        color = CadencePrimary,
                    )
                    Text(
                        text = "Build Offline Homework & Focus Sets",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = CadenceOnSurface,
                    )
                }
                CadenceTagChip(text = "${savedDecks.size}/${CustomStudyDeckEngine.MAX_SAVED_DECKS}", accent = CadenceSecondary)
            }

            Spacer(modifier = Modifier.height(10.dp))
            OutlinedTextField(
                value = draftTitle,
                onValueChange = { draftTitle = it.take(CustomStudyDeckEngine.MAX_TITLE_LENGTH) },
                label = { Text("Deck Title") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )

            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "Topics (${draftTopics.size} selected):",
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = CadenceOnSurface,
            )
            Spacer(modifier = Modifier.height(6.dp))
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                CustomDeckTopic.entries.chunked(2).forEach { rowTopics ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        rowTopics.forEach { topic ->
                            val selected = topic in draftTopics
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (selected) CadenceSecondary.copy(alpha = 0.2f) else CadenceSurfaceFloating)
                                    .border(
                                        1.dp,
                                        if (selected) CadenceSecondary else CadenceCardBorder,
                                        RoundedCornerShape(8.dp),
                                    )
                                    .clickable {
                                        haptics.keyTap()
                                        draftTopics = if (selected && draftTopics.size > 1) {
                                            draftTopics - topic
                                        } else {
                                            draftTopics + topic
                                        }
                                    }
                                    .padding(horizontal = 8.dp, vertical = 7.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = topic.label,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                    ),
                                    color = if (selected) CadenceSecondary else CadenceOnSurfaceVariant,
                                    maxLines = 1,
                                )
                            }
                        }
                        if (rowTopics.size == 1) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Grade:",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = CadenceOnSurfaceVariant,
                )
                listOf(1, 3, 5, 7, 8).forEach { gradeOpt ->
                    val sel = draftGrade == gradeOpt
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(7.dp))
                            .background(if (sel) CadenceAmberGold.copy(alpha = 0.2f) else CadenceSurfaceFloating)
                            .border(1.dp, if (sel) CadenceAmberGold else CadenceCardBorder, RoundedCornerShape(7.dp))
                            .clickable {
                                haptics.keyTap()
                                draftGrade = gradeOpt
                            }
                            .padding(horizontal = 8.dp, vertical = 5.dp),
                    ) {
                        Text(
                            text = "G$gradeOpt",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = if (sel) CadenceAmberGold else CadenceOnSurfaceVariant,
                        )
                    }
                }
                Spacer(modifier = Modifier.weight(1f))
                listOf(5, 10, 15).forEach { cnt ->
                    val sel = draftQuestionCount == cnt
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(7.dp))
                            .background(if (sel) CadencePrimary.copy(alpha = 0.2f) else CadenceSurfaceFloating)
                            .border(1.dp, if (sel) CadencePrimary else CadenceCardBorder, RoundedCornerShape(7.dp))
                            .clickable {
                                haptics.keyTap()
                                draftQuestionCount = cnt
                            }
                            .padding(horizontal = 8.dp, vertical = 5.dp),
                    ) {
                        Text(
                            text = "${cnt}Q",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = if (sel) CadencePrimary else CadenceOnSurfaceVariant,
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            Button(
                onClick = {
                    haptics.keyTap()
                    val newDeck = CustomStudyDeck(
                        id = "deck_${System.currentTimeMillis()}",
                        title = CustomStudyDeckEngine.sanitizeTitle(draftTitle),
                        topics = draftTopics,
                        targetGrade = draftGrade,
                        questionCount = draftQuestionCount,
                    )
                    onSaveCustomDeck(newDeck)
                    transferError = false
                    transferMessage = "Saved '${newDeck.title}' (${newDeck.questionCount} questions)."
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = CadencePrimary,
                    contentColor = CadenceOnPrimary,
                ),
            ) {
                Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Save Custom Deck", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
            }
        }

        // Saved Homework Decks & SAF Export/Import Card
        CadenceCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Saved Homework & Study Decks",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = CadenceOnSurface,
                )
                CadenceTagChip(text = "SHA-256 Verified", accent = CadenceEmerald)
            }

            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedButton(
                    onClick = {
                        haptics.keyTap()
                        exportLauncher?.launch("music_theory_homework_decks.json")
                    },
                    enabled = savedDecks.isNotEmpty() && exportLauncher != null,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(10.dp),
                ) {
                    Text("Export JSON", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold))
                }
                OutlinedButton(
                    onClick = {
                        haptics.keyTap()
                        importLauncher?.launch(arrayOf("application/json", "text/plain"))
                    },
                    enabled = importLauncher != null,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(10.dp),
                ) {
                    Text("Import JSON", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold))
                }
            }

            transferMessage?.let { msg ->
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = msg,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (transferError) CadenceErrorVivid else CadenceEmerald,
                )
            }

            Spacer(modifier = Modifier.height(10.dp))
            if (savedDecks.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(CadenceSurfaceRecessed)
                        .border(1.dp, CadenceCardBorder, RoundedCornerShape(10.dp))
                        .padding(12.dp),
                ) {
                    Text(
                        text = "No custom decks saved yet. Configure topics above and tap Save Custom Deck, or import a teacher's homework JSON.",
                        style = MaterialTheme.typography.bodySmall,
                        color = CadenceOutline,
                    )
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    savedDecks.forEach { deck ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(11.dp))
                                .background(CadenceSurfaceFloating)
                                .border(1.dp, CadenceCardBorder, RoundedCornerShape(11.dp))
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = deck.title,
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                    color = CadenceOnSurface,
                                )
                                Text(
                                    text = "Grade ${deck.targetGrade} • ${deck.questionCount}Q • ${deck.topics.joinToString(", ") { it.label }}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = CadenceOnSurfaceVariant,
                                )
                            }
                            Button(
                                onClick = {
                                    haptics.keyTap()
                                    quizIdx = 0
                                    quizScore = 0
                                    activeDeck = deck
                                },
                                shape = RoundedCornerShape(9.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = CadenceSecondary,
                                    contentColor = CadenceOnPrimary,
                                ),
                            ) {
                                Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(3.dp))
                                Text("Quiz", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold))
                            }
                            Icon(
                                imageVector = Icons.Filled.Delete,
                                contentDescription = "Delete ${deck.title}",
                                tint = CadenceOutline,
                                modifier = Modifier
                                    .size(22.dp)
                                    .clickable {
                                        haptics.keyTap()
                                        onDeleteCustomDeck(deck.id)
                                    },
                            )
                        }
                    }
                }
            }
        }
    }
}
