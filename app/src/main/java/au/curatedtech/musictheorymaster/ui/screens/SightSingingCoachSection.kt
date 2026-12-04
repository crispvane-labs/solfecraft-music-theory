package au.curatedtech.musictheorymaster.ui.screens

import androidx.activity.compose.LocalActivityResultRegistryOwner
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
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
import androidx.compose.material.icons.filled.AudioFile
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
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
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import au.curatedtech.musictheorymaster.model.PhraseDifficulty
import au.curatedtech.musictheorymaster.model.SightSingingEngine
import au.curatedtech.musictheorymaster.model.SightSingingEvalResult
import au.curatedtech.musictheorymaster.model.SightSingingPhrase
import au.curatedtech.musictheorymaster.model.SolfegePhraseMode
import au.curatedtech.musictheorymaster.ui.components.CadenceCard
import au.curatedtech.musictheorymaster.ui.components.CadenceTagChip
import au.curatedtech.musictheorymaster.ui.components.rememberCadenceHaptics
import au.curatedtech.musictheorymaster.ui.theme.CadenceAmberGold
import au.curatedtech.musictheorymaster.ui.theme.CadenceCardBorder
import au.curatedtech.musictheorymaster.ui.theme.CadenceCardSurface
import au.curatedtech.musictheorymaster.ui.theme.CadenceEmerald
import au.curatedtech.musictheorymaster.ui.theme.CadenceErrorVivid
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
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun SightSingingCoachSection(
    onPlaySequence: (List<List<Int>>, Int) -> Unit,
    onPlaySuccessChime: () -> Unit,
    onPlayErrorTone: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val haptics = rememberCadenceHaptics()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val isInspection = LocalInspectionMode.current
    val hasRegistryOwner = LocalActivityResultRegistryOwner.current != null

    var keyIdx by remember { mutableIntStateOf(0) }
    var phraseMode by remember { mutableStateOf(SolfegePhraseMode.Major) }
    var difficulty by remember { mutableStateOf(PhraseDifficulty.Stepwise) }
    var phraseSeed by remember { mutableIntStateOf(0) }

    val phrase = remember(keyIdx, phraseMode, difficulty, phraseSeed) {
        SightSingingEngine.generatePhrase(keyIdx, phraseMode, difficulty, phraseSeed)
    }

    var guessedDegrees by remember(phrase.id) {
        mutableStateOf<List<Int?>>(List(phrase.steps.size) { null })
    }
    var activeSlot by remember(phrase.id) { mutableIntStateOf(0) }
    var lastEvaluated by remember(phrase.id) { mutableStateOf<SightSingingEvalResult?>(null) }
    var lastTappedSyllable by remember(phrase.id) { mutableStateOf<String?>(null) }
    var exportStatus by remember { mutableStateOf<String?>(null) }
    var exportError by remember { mutableStateOf(false) }

    val midiLauncher = if (!isInspection && hasRegistryOwner) {
        rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("audio/midi")) { uri ->
            if (uri != null) {
                val snap = phrase
                scope.launch {
                    val outcome = withContext(Dispatchers.IO) {
                        runCatching {
                            val bytes = SightSingingEngine.exportMidi(snap)
                            context.contentResolver.openOutputStream(uri)?.use { it.write(bytes) }
                                ?: error("Unable to open destination MIDI file.")
                            bytes.size
                        }
                    }
                    exportError = outcome.isFailure
                    exportStatus = if (outcome.isSuccess) {
                        "Exported Solfege .mid (${outcome.getOrThrow()} B)."
                    } else {
                        outcome.exceptionOrNull()?.message ?: "MIDI export failed."
                    }
                }
            }
        }
    } else {
        null
    }

    val xmlLauncher = if (!isInspection && hasRegistryOwner) {
        rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/vnd.recordare.musicxml+xml")) { uri ->
            if (uri != null) {
                val snap = phrase
                scope.launch {
                    val outcome = withContext(Dispatchers.IO) {
                        runCatching {
                            val xml = SightSingingEngine.exportMusicXml(snap)
                            context.contentResolver.openOutputStream(uri)?.use {
                                it.write(xml.toByteArray(Charsets.UTF_8))
                            } ?: error("Unable to open destination MusicXML file.")
                        }
                    }
                    exportError = outcome.isFailure
                    exportStatus = if (outcome.isSuccess) {
                        "Exported Solfege MusicXML (XXE-safe 4.0)."
                    } else {
                        outcome.exceptionOrNull()?.message ?: "MusicXML export failed."
                    }
                }
            }
        }
    } else {
        null
    }

    val activeStep = phrase.steps.getOrNull(activeSlot.coerceIn(0, phrase.steps.lastIndex))
    val activeGestureSyllable = lastTappedSyllable
        ?: guessedDegrees.getOrNull(activeSlot)?.let { phraseMode.syllables.getOrNull(it) }
        ?: activeStep?.syllable
        ?: "Do"

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = "Movable-Do Sight-Singing Coach",
                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                color = CadenceOnSurface,
            )
            Text(
                text = "Hear the key cadence, map melodic contours on the staff, and transcribe movable-Do syllables with Curwen gestures.",
                style = MaterialTheme.typography.bodySmall,
                color = CadenceOnSurfaceVariant,
            )
        }

        // 1. Key, Mode & Difficulty Configurator
        CadenceCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Key & Mode Studio",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = CadenceOnSurface,
                )
                CadenceTagChip(
                    text = SightSingingEngine.keyOptions[keyIdx].signatureText,
                    accent = CadenceAmberGold,
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                SightSingingEngine.keyOptions.forEachIndexed { idx, spec ->
                    val selected = idx == keyIdx
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (selected) CadenceSelectedTint else CadenceSurfaceRecessed)
                            .border(
                                1.dp,
                                if (selected) CadencePrimary else CadenceCardBorder,
                                RoundedCornerShape(8.dp),
                            )
                            .clickable {
                                haptics.keyTap()
                                keyIdx = idx
                            }
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                    ) {
                        Text(
                            text = "Key ${spec.label}",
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

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                SolfegePhraseMode.entries.forEach { modeOption ->
                    val selected = modeOption == phraseMode
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (selected) CadenceSecondary.copy(alpha = 0.2f) else CadenceSurfaceRecessed)
                            .border(
                                1.dp,
                                if (selected) CadenceSecondary else CadenceCardBorder,
                                RoundedCornerShape(8.dp),
                            )
                            .clickable {
                                haptics.keyTap()
                                phraseMode = modeOption
                            }
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                    ) {
                        Text(
                            text = modeOption.shortLabel,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            ),
                            color = if (selected) CadenceSecondary else CadenceOnSurfaceVariant,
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
                PhraseDifficulty.entries.forEach { diffOption ->
                    val selected = diffOption == difficulty
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (selected) CadenceAmberGold.copy(alpha = 0.18f) else CadenceSurfaceRecessed)
                            .border(
                                1.dp,
                                if (selected) CadenceAmberGold else CadenceCardBorder,
                                RoundedCornerShape(8.dp),
                            )
                            .clickable {
                                haptics.keyTap()
                                difficulty = diffOption
                            }
                            .padding(vertical = 7.dp, horizontal = 4.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = diffOption.label,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            ),
                            color = if (selected) CadenceAmberGold else CadenceOnSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = phraseMode.summary,
                style = MaterialTheme.typography.bodySmall,
                color = CadenceOnSurfaceVariant,
            )
        }

        // 2. Melodic Contour Staff & Phrase Audition Card
        CadenceCard(
            borderColor = CadenceSecondary.copy(alpha = 0.28f),
            backgroundBrush = Brush.verticalGradient(listOf(CadenceHeroStart, CadenceCardSurface)),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = phrase.title,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = CadenceOnSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = "${phrase.keyLabel} ${phrase.mode.label} • ${phrase.steps.size} notes",
                        style = MaterialTheme.typography.labelSmall,
                        color = CadenceSecondary,
                    )
                }
                OutlinedButton(
                    onClick = {
                        haptics.keyTap()
                        phraseSeed += 1
                    },
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                ) {
                    Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(14.dp), tint = CadenceAmberGold)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("New Line", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = CadenceAmberGold)
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Staff Contour Canvas
            SightSingingStaffContourCanvas(
                phrase = phrase,
                activeSlot = activeSlot,
                stepCorrectFlags = lastEvaluated?.stepCorrectFlags,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(124.dp),
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = phrase.pedagogicalTip,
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
                        onPlaySequence(phrase.tonicTriadCadence, 460)
                    },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 8.dp),
                ) {
                    Icon(Icons.Filled.MusicNote, contentDescription = null, modifier = Modifier.size(15.dp), tint = CadenceSecondary)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Hear Key Cadence",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = CadenceSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                Button(
                    onClick = {
                        haptics.keyTap()
                        onPlaySequence(SightSingingEngine.cadencePlusPhraseMidi(phrase), 400)
                    },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 8.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = CadencePrimary, contentColor = CadenceOnPrimary),
                ) {
                    Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(15.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Play Phrase",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }

        // 3. Interactive Syllable Transcription Strip & Curwen Cue
        CadenceCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Solfege Note Slots (Tap to Edit)",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = CadenceOnSurface,
                )
                Text(
                    text = "Hint Note 1",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = CadenceAmberGold,
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(CadenceAmberGold.copy(alpha = 0.14f))
                        .clickable {
                            haptics.keyTap()
                            val firstStep = phrase.steps.firstOrNull()
                            if (firstStep != null) {
                                val updated = guessedDegrees.toMutableList()
                                updated[0] = firstStep.degreeIndex
                                guessedDegrees = updated
                                lastEvaluated = null
                                lastTappedSyllable = firstStep.syllable
                                if (activeSlot == 0 && phrase.steps.size > 1) {
                                    activeSlot = 1
                                }
                                onPlaySequence(listOf(listOf(firstStep.midiNote)), 380)
                            }
                        }
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                phrase.steps.forEachIndexed { idx, step ->
                    val guessIdx = guessedDegrees.getOrNull(idx)
                    val guessLabel = guessIdx?.let { phraseMode.syllables.getOrNull(it) } ?: "?"
                    val isSelected = idx == activeSlot
                    val verifiedFlag = lastEvaluated?.stepCorrectFlags?.getOrNull(idx)
                    val borderCol = when {
                        verifiedFlag == true -> CadenceEmerald
                        verifiedFlag == false -> CadenceErrorVivid
                        isSelected -> CadencePrimary
                        else -> CadenceCardBorder
                    }
                    val fillCol = when {
                        verifiedFlag == true -> CadenceEmerald.copy(alpha = 0.16f)
                        verifiedFlag == false -> CadenceErrorVivid.copy(alpha = 0.14f)
                        isSelected -> CadenceSelectedTint
                        else -> CadenceSurfaceRecessed
                    }
                    Column(
                        modifier = Modifier
                            .width(56.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(fillCol)
                            .border(1.5.dp, borderCol, RoundedCornerShape(10.dp))
                            .clickable {
                                haptics.keyTap()
                                activeSlot = idx
                                onPlaySequence(listOf(listOf(step.midiNote)), 340)
                            }
                            .padding(vertical = 8.dp, horizontal = 4.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text(
                            text = "#${idx + 1}",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            color = CadenceOnSurfaceVariant,
                        )
                        Text(
                            text = guessLabel,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = if (verifiedFlag == true) CadenceEmerald else if (verifiedFlag == false) CadenceErrorVivid else CadenceOnSurface,
                            maxLines = 1,
                        )
                        Text(
                            text = step.noteName,
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            color = CadenceSecondary,
                            maxLines = 1,
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Curwen Hand-Sign Guide Banner
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(CadenceSurfaceFloating)
                    .border(1.dp, CadenceCardBorder, RoundedCornerShape(10.dp))
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(CadencePrimary.copy(alpha = 0.18f))
                        .border(1.dp, CadencePrimary, CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = activeGestureSyllable,
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = CadencePrimary,
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Curwen Hand Sign • $activeGestureSyllable",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = CadenceOnSurface,
                    )
                    Text(
                        text = SightSingingEngine.handSignForSyllable(activeGestureSyllable),
                        style = MaterialTheme.typography.bodySmall,
                        color = CadenceOnSurfaceVariant,
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Movable-Do Keyboard Grid (2 rows of 4 syllables)
            val syllableRows = phraseMode.syllables.mapIndexed { degIdx, syl -> degIdx to syl }.chunked(4)
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                syllableRows.forEach { rowItems ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        rowItems.forEach { (degIdx, syl) ->
                            val isActiveGuess = guessedDegrees.getOrNull(activeSlot) == degIdx
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (isActiveGuess) CadenceSelectedTint else CadenceSurfaceRecessed)
                                    .border(
                                        1.dp,
                                        if (isActiveGuess) CadencePrimary else CadenceCardBorder,
                                        RoundedCornerShape(10.dp),
                                    )
                                    .clickable {
                                        haptics.keyTap()
                                        val updated = guessedDegrees.toMutableList()
                                        val safeIdx = activeSlot.coerceIn(0, updated.lastIndex)
                                        updated[safeIdx] = degIdx
                                        guessedDegrees = updated
                                        lastEvaluated = null
                                        lastTappedSyllable = syl
                                        val tappedMidi = phrase.rootMidi + phraseMode.scaleSemitones[degIdx]
                                        onPlaySequence(listOf(listOf(tappedMidi)), 320)
                                        val nextEmpty = updated.indexOfFirst { it == null }
                                        if (nextEmpty >= 0) {
                                            activeSlot = nextEmpty
                                        } else if (safeIdx < updated.lastIndex) {
                                            activeSlot = safeIdx + 1
                                        }
                                    }
                                    .padding(vertical = 10.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        text = syl,
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = if (isActiveGuess) CadencePrimary else CadenceOnSurface,
                                    )
                                    Text(
                                        text = "${degIdx + 1}",
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                        color = CadenceOnSurfaceVariant,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            val allFilled = guessedDegrees.none { it == null }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedButton(
                    onClick = {
                        haptics.keyTap()
                        guessedDegrees = List(phrase.steps.size) { null }
                        activeSlot = 0
                        lastEvaluated = null
                    },
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                ) {
                    Text(
                        text = "Clear Slots",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = CadenceOnSurfaceVariant,
                    )
                }

                Button(
                    onClick = {
                        haptics.keyTap()
                        val eval = SightSingingEngine.evaluateSyllableGuess(phrase, guessedDegrees)
                        lastEvaluated = eval
                        if (eval.exactMatches == eval.totalSteps) {
                            onPlaySuccessChime()
                        } else {
                            onPlayErrorTone()
                        }
                    },
                    enabled = allFilled,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CadencePrimary,
                        contentColor = CadenceOnPrimary,
                        disabledContainerColor = CadenceSurfaceContainerHigh,
                        disabledContentColor = CadenceOnSurfaceVariant,
                    ),
                ) {
                    Text(
                        text = if (allFilled) "Check Syllables" else "Fill ${guessedDegrees.count { it == null }} More",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    )
                }
            }

            lastEvaluated?.let { eval ->
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(
                            if (eval.exactMatches == eval.totalSteps) {
                                CadenceEmerald.copy(alpha = 0.14f)
                            } else {
                                CadenceAmberGold.copy(alpha = 0.14f)
                            },
                        )
                        .border(
                            1.dp,
                            if (eval.exactMatches == eval.totalSteps) CadenceEmerald else CadenceAmberGold,
                            RoundedCornerShape(10.dp),
                        )
                        .padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    CadenceTagChip(
                        text = "${eval.accuracyPct}%",
                        accent = if (eval.exactMatches == eval.totalSteps) CadenceEmerald else CadenceAmberGold,
                    )
                    Text(
                        text = eval.feedback,
                        style = MaterialTheme.typography.bodySmall,
                        color = CadenceOnSurface,
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedButton(
                    onClick = {
                        haptics.keyTap()
                        if (midiLauncher != null) {
                            midiLauncher.launch("solfege-${phrase.keyLabel}-${phrase.mode.shortLabel.lowercase()}.mid")
                        } else {
                            exportError = false
                            exportStatus = "MIDI picker unavailable in test preview."
                        }
                    },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 8.dp),
                ) {
                    Icon(Icons.Filled.AudioFile, contentDescription = null, modifier = Modifier.size(15.dp), tint = CadenceSecondary)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Export .mid", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = CadenceSecondary)
                }
                OutlinedButton(
                    onClick = {
                        haptics.keyTap()
                        if (xmlLauncher != null) {
                            xmlLauncher.launch("solfege-${phrase.keyLabel}-${phrase.mode.shortLabel.lowercase()}.musicxml")
                        } else {
                            exportError = false
                            exportStatus = "MusicXML picker unavailable in test preview."
                        }
                    },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 8.dp),
                ) {
                    Icon(Icons.Filled.Description, contentDescription = null, modifier = Modifier.size(15.dp), tint = CadenceSecondary)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Export .musicxml", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = CadenceSecondary)
                }
            }

            exportStatus?.let { msg ->
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = msg,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (exportError) CadenceErrorVivid else CadenceEmerald,
                )
            }
        }
    }
}

@Composable
private fun SightSingingStaffContourCanvas(
    phrase: SightSingingPhrase,
    activeSlot: Int,
    stepCorrectFlags: List<Boolean>?,
    modifier: Modifier = Modifier,
) {
    val lineColor = CadenceOutline.copy(alpha = 0.55f)
    val guideColor = CadenceSecondary.copy(alpha = 0.65f)
    val pendingColor = CadenceAmberGold
    val activeColor = CadencePrimary
    val okColor = CadenceEmerald
    val errColor = CadenceErrorVivid

    Canvas(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(CadenceSurfaceRecessed)
            .border(1.dp, CadenceCardBorder, RoundedCornerShape(10.dp))
            .padding(horizontal = 12.dp, vertical = 10.dp),
    ) {
        val w = size.width
        val h = size.height
        val topMargin = h * 0.18f
        val lineGap = (h * 0.62f) / 4f
        val staffBottom = topMargin + 4f * lineGap

        // 5 treble staff lines (bottom = E4, top = F5)
        for (i in 0 until 5) {
            val y = topMargin + i * lineGap
            drawLine(
                color = lineColor,
                start = Offset(0f, y),
                end = Offset(w, y),
                strokeWidth = 1.6f,
            )
        }

        val steps = phrase.steps
        if (steps.isEmpty()) return@Canvas

        val xMargin = 22f
        val xSpan = (w - xMargin * 2f).coerceAtLeast(1f)
        val xStep = if (steps.size > 1) xSpan / (steps.size - 1) else 0f

        // Map degreeIndex 0..7 cleanly across ledger C4..upper C5/D5 contour
        fun degreeY(degreeIndex: Int): Float {
            // Map 0 (bottom Do) near E4/C4 space and 7 (Do') near C5/E5 upper staff
            val fraction = degreeIndex.coerceIn(0, 7) / 7f
            val lowY = staffBottom + lineGap * 0.45f
            val highY = topMargin - lineGap * 0.1f
            return lowY - fraction * (lowY - highY)
        }

        val contourPath = Path()
        steps.forEachIndexed { idx, step ->
            val x = xMargin + idx * xStep
            val y = degreeY(step.degreeIndex)
            if (idx == 0) contourPath.moveTo(x, y) else contourPath.lineTo(x, y)
        }
        drawPath(
            path = contourPath,
            color = guideColor,
            style = Stroke(width = 3f, cap = StrokeCap.Round),
        )

        steps.forEachIndexed { idx, step ->
            val x = xMargin + idx * xStep
            val y = degreeY(step.degreeIndex)
            val flag = stepCorrectFlags?.getOrNull(idx)
            val nodeColor: Color = when {
                flag == true -> okColor
                flag == false -> errColor
                idx == activeSlot -> activeColor
                else -> pendingColor
            }
            if (idx == activeSlot) {
                drawCircle(
                    color = activeColor.copy(alpha = 0.25f),
                    radius = 14f,
                    center = Offset(x, y),
                )
            }
            drawCircle(
                color = nodeColor,
                radius = 7.5f,
                center = Offset(x, y),
            )
            // Stem up for lower degrees, down for upper degrees
            val stemDir = if (step.degreeIndex >= 4) 1f else -1f
            val stemEnd = (y + stemDir * lineGap * 1.45f).coerceIn(4f, h - 4f)
            drawLine(
                color = nodeColor,
                start = Offset(x + if (stemDir < 0) 6.5f else -6.5f, y),
                end = Offset(x + if (stemDir < 0) 6.5f else -6.5f, stemEnd),
                strokeWidth = 2.4f,
            )
        }
    }
}
