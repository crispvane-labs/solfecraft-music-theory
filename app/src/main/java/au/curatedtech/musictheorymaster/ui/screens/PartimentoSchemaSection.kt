package au.curatedtech.musictheorymaster.ui.screens

import androidx.activity.compose.LocalActivityResultRegistryOwner
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Description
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import au.curatedtech.musictheorymaster.model.GalantSchemaType
import au.curatedtech.musictheorymaster.model.PartimentoGradeResult
import au.curatedtech.musictheorymaster.model.PartimentoSchemaEngine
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
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun PartimentoSchemaSection(
    onPlayProgression: (List<List<Int>>, Int) -> Unit = { _, _ -> },
    onPlaySuccessChime: () -> Unit = {},
    onPlayErrorTone: () -> Unit = {},
    onRecordXpBonus: (Int) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val haptics = rememberCadenceHaptics()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val isInspection = LocalInspectionMode.current
    val hasRegistryOwner = LocalActivityResultRegistryOwner.current != null

    var selectedSchema by remember { mutableStateOf(GalantSchemaType.Romanesca) }
    var keyIdx by remember { mutableIntStateOf(0) }
    val instance = remember(selectedSchema, keyIdx) {
        PartimentoSchemaEngine.buildSchema(selectedSchema, keyIdx)
    }
    var customSopranoMidis by remember(selectedSchema, keyIdx) {
        mutableStateOf(instance.steps.map { it.targetSopranoMidi })
    }
    var gradeResult by remember(selectedSchema, keyIdx) { mutableStateOf<PartimentoGradeResult?>(null) }
    var exportStatus by remember { mutableStateOf<String?>(null) }
    var exportError by remember { mutableStateOf(false) }

    var quizIdx by remember { mutableIntStateOf(0) }
    var selectedOption by remember(quizIdx) { mutableStateOf<Int?>(null) }
    var quizVerified by remember(quizIdx) { mutableStateOf<Boolean?>(null) }
    val activeQuiz = PartimentoSchemaEngine.quizQuestions[
        quizIdx % PartimentoSchemaEngine.quizQuestions.size,
    ]
    var partimentoSubTab by remember { mutableIntStateOf(0) }

    val midiLauncher = if (!isInspection && hasRegistryOwner) {
        rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("audio/midi")) { uri ->
            if (uri != null) {
                val instSnap = instance
                val sopSnap = customSopranoMidis
                scope.launch {
                    val outcome = withContext(Dispatchers.IO) {
                        runCatching {
                            val bytes = PartimentoSchemaEngine.exportMidi(instSnap, sopSnap)
                            context.contentResolver.openOutputStream(uri)?.use { it.write(bytes) }
                                ?: error("Unable to open destination MIDI file.")
                            bytes.size
                        }
                    }
                    exportError = outcome.isFailure
                    exportStatus = if (outcome.isSuccess) {
                        "Exported Partimento .mid (${outcome.getOrThrow()} B)."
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
                val instSnap = instance
                val sopSnap = customSopranoMidis
                scope.launch {
                    val outcome = withContext(Dispatchers.IO) {
                        runCatching {
                            val xml = PartimentoSchemaEngine.exportMusicXml(instSnap, sopSnap)
                            context.contentResolver.openOutputStream(uri)?.use {
                                it.write(xml.toByteArray(Charsets.UTF_8))
                            } ?: error("Unable to open destination MusicXML file.")
                        }
                    }
                    exportError = outcome.isFailure
                    exportStatus = if (outcome.isSuccess) {
                        "Exported Galant Partimento MusicXML (XXE-safe)."
                    } else {
                        outcome.exceptionOrNull()?.message ?: "MusicXML export failed."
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
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(CadenceSurfaceRecessed)
                .border(1.dp, CadenceCardBorder, RoundedCornerShape(10.dp))
                .padding(3.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                listOf("Galant Schemata", "Rule of the Octave").forEachIndexed { idx, label ->
                    val sel = partimentoSubTab == idx
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (sel) CadenceSelectedTint else CadenceSurfaceRecessed)
                            .border(1.dp, if (sel) CadenceAmberGold else CadenceSurfaceRecessed, RoundedCornerShape(8.dp))
                            .clickable {
                                haptics.keyTap()
                                partimentoSubTab = idx
                            }
                            .padding(vertical = 8.dp),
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
            val modalSel = partimentoSubTab == 2
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(if (modalSel) CadenceSelectedTint else CadenceSurfaceRecessed)
                    .border(1.dp, if (modalSel) CadenceAmberGold else CadenceSurfaceRecessed, RoundedCornerShape(8.dp))
                    .clickable {
                        haptics.keyTap()
                        partimentoSubTab = 2
                    }
                    .padding(vertical = 8.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "Modal & Ficta",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.5.sp, fontWeight = FontWeight.Bold),
                    color = if (modalSel) CadenceAmberGold else CadenceOnSurfaceVariant,
                    maxLines = 1,
                    softWrap = false,
                )
            }
        }

        if (partimentoSubTab == 1) {
            RuleOfOctaveSection(
                onPlayProgression = onPlayProgression,
                onPlaySuccessChime = onPlaySuccessChime,
                onPlayErrorTone = onPlayErrorTone,
                onRecordXpBonus = onRecordXpBonus,
            )
            return@Column
        }

        if (partimentoSubTab == 2) {
            RenaissanceModalSection(
                onPlayProgression = onPlayProgression,
                onPlaySuccessChime = onPlaySuccessChime,
                onPlayErrorTone = onPlayErrorTone,
                onRecordXpBonus = onRecordXpBonus,
            )
            return@Column
        }

        CadenceCard(borderColor = CadenceAmberGold.copy(alpha = 0.35f)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "PARTIMENTO & GALANT SCHEMA LAB",
                        style = MaterialTheme.typography.labelSmall.copy(
                            letterSpacing = 0.8.sp,
                            fontWeight = FontWeight.Bold,
                        ),
                        color = CadenceSecondary,
                    )
                    Text(
                        text = "${selectedSchema.label} (${instance.keyLabel} Major)",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = CadenceOnSurface,
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                CadenceTagChip(text = selectedSchema.signatureLabel, accent = CadenceAmberGold)
            }

            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = selectedSchema.summary,
                style = MaterialTheme.typography.bodySmall,
                color = CadenceOnSurfaceVariant,
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Schema Chips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                GalantSchemaType.entries.forEach { schemaOption ->
                    val selected = schemaOption == selectedSchema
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
                                selectedSchema = schemaOption
                            }
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                    ) {
                        Text(
                            text = schemaOption.label,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            ),
                            color = if (selected) CadencePrimary else CadenceOnSurfaceVariant,
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Key Chips
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                PartimentoSchemaEngine.keyOptions.forEachIndexed { idx, opt ->
                    val selected = idx == keyIdx
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (selected) CadenceSecondary.copy(alpha = 0.2f) else CadenceSurfaceRecessed)
                            .border(
                                1.dp,
                                if (selected) CadenceSecondary else CadenceCardBorder,
                                RoundedCornerShape(8.dp),
                            )
                            .clickable {
                                haptics.keyTap()
                                keyIdx = idx
                            }
                            .padding(vertical = 6.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = opt.label,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = if (selected) CadenceSecondary else CadenceOnSurfaceVariant,
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Figured Bass & Soprano Voice Realization Grid
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                instance.steps.forEachIndexed { idx, step ->
                    val sopMidi = customSopranoMidis.getOrElse(idx) { step.targetSopranoMidi }
                    val sopLabel = PartimentoSchemaEngine.noteLabel(sopMidi, instance.preferFlats)
                    val flagOk = gradeResult?.stepConsonantFlags?.getOrNull(idx)
                    val borderCol = when (flagOk) {
                        true -> CadenceEmerald
                        false -> CadenceErrorVivid
                        null -> CadenceCardBorder
                    }
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(CadenceSurfaceRecessed)
                            .border(1.dp, borderCol, RoundedCornerShape(10.dp))
                            .padding(6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Text(
                            text = step.targetDegreeLabel,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = CadenceAmberGold,
                        )
                        Text(
                            text = sopLabel,
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = CadenceOnSurface,
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = "-",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = CadenceSecondary,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(5.dp))
                                    .background(CadenceSurfaceFloating)
                                    .clickable {
                                        haptics.keyTap()
                                        val next = customSopranoMidis.toMutableList()
                                        next[idx] = (sopMidi - 1).coerceIn(55, 92)
                                        customSopranoMidis = next
                                        gradeResult = null
                                    }
                                    .padding(horizontal = 7.dp, vertical = 2.dp),
                            )
                            Text(
                                text = "+",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = CadenceSecondary,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(5.dp))
                                    .background(CadenceSurfaceFloating)
                                    .clickable {
                                        haptics.keyTap()
                                        val next = customSopranoMidis.toMutableList()
                                        next[idx] = (sopMidi + 1).coerceIn(55, 92)
                                        customSopranoMidis = next
                                        gradeResult = null
                                    }
                                    .padding(horizontal = 7.dp, vertical = 2.dp),
                            )
                        }
                        Text(
                            text = step.figureLabel,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = CadenceEmerald,
                        )
                        Text(
                            text = step.bassLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = CadenceOnSurfaceVariant,
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedButton(
                    onClick = {
                        haptics.keyTap()
                        customSopranoMidis = instance.steps.map { it.targetSopranoMidi }
                        gradeResult = null
                    },
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                ) {
                    Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(14.dp), tint = CadenceAmberGold)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Auto-Realize", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = CadenceAmberGold)
                }
                OutlinedButton(
                    onClick = {
                        haptics.keyTap()
                        val res = PartimentoSchemaEngine.evaluateRealization(instance, customSopranoMidis)
                        gradeResult = res
                        if (res.scorePercent >= 85) {
                            onPlaySuccessChime()
                            onRecordXpBonus(12)
                        } else {
                            onPlayErrorTone()
                        }
                    },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                ) {
                    Icon(Icons.Filled.CheckCircle, contentDescription = null, modifier = Modifier.size(14.dp), tint = CadenceEmerald)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Grade Realization", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = CadenceEmerald)
                }
            }

            gradeResult?.let { grade ->
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(9.dp))
                        .background(
                            if (grade.scorePercent >= 85) CadenceEmerald.copy(alpha = 0.14f) else CadenceAmberGold.copy(alpha = 0.14f),
                        )
                        .border(
                            1.dp,
                            if (grade.scorePercent >= 85) CadenceEmerald else CadenceAmberGold,
                            RoundedCornerShape(9.dp),
                        )
                        .padding(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    CadenceTagChip(
                        text = "${grade.scorePercent}%",
                        accent = if (grade.scorePercent >= 85) CadenceEmerald else CadenceAmberGold,
                    )
                    Text(
                        text = grade.feedback,
                        style = MaterialTheme.typography.bodySmall,
                        color = CadenceOnSurface,
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Button(
                onClick = {
                    haptics.keyTap()
                    onPlayProgression(PartimentoSchemaEngine.playbackSequence(instance, customSopranoMidis), 560)
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(containerColor = CadencePrimary, contentColor = CadenceOnPrimary),
            ) {
                Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Hear Realization", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
            }

            Spacer(modifier = Modifier.height(6.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedButton(
                    onClick = {
                        haptics.keyTap()
                        if (midiLauncher != null) {
                            midiLauncher.launch("partimento-${selectedSchema.id}.mid")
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
                    Text("Export Schema .mid", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = CadenceSecondary, maxLines = 1, softWrap = false)
                }
                OutlinedButton(
                    onClick = {
                        haptics.keyTap()
                        if (xmlLauncher != null) {
                            xmlLauncher.launch("partimento-${selectedSchema.id}.musicxml")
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
                    Text("Export Schema .xml", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = CadenceSecondary, maxLines = 1, softWrap = false)
                }
            }

            exportStatus?.let { msg ->
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = msg,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (exportError) CadenceErrorVivid else CadenceEmerald,
                )
            }
        }

        // Galant Schema Quiz Card
        CadenceCard(borderColor = CadenceSecondary.copy(alpha = 0.28f)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Galant Schema Identification Drill",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = CadenceOnSurface,
                )
                OutlinedButton(
                    onClick = {
                        haptics.keyTap()
                        val sample = PartimentoSchemaEngine.buildSchema(activeQuiz.schema, 0)
                        onPlayProgression(PartimentoSchemaEngine.playbackSequence(sample), 520)
                    },
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                ) {
                    Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(14.dp), tint = CadenceSecondary)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Hear Schema", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = CadenceSecondary)
                }
            }

            Spacer(modifier = Modifier.height(6.dp))
            Text(text = activeQuiz.prompt, style = MaterialTheme.typography.bodySmall, color = CadenceOnSurface)
            Spacer(modifier = Modifier.height(8.dp))

            activeQuiz.options.forEachIndexed { idx, optLabel ->
                val chosen = selectedOption == idx
                val verified = quizVerified
                val isCorrectChoice = idx == activeQuiz.correctIndex
                val bg = when {
                    verified != null && isCorrectChoice -> CadenceEmerald.copy(alpha = 0.16f)
                    verified == false && chosen -> CadenceErrorVivid.copy(alpha = 0.14f)
                    chosen -> CadenceSelectedTint
                    else -> CadenceSurfaceRecessed
                }
                val bd = when {
                    verified != null && isCorrectChoice -> CadenceEmerald
                    verified == false && chosen -> CadenceErrorVivid
                    chosen -> CadencePrimary
                    else -> CadenceCardBorder
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 3.dp)
                        .clip(RoundedCornerShape(9.dp))
                        .background(bg)
                        .border(1.dp, bd, RoundedCornerShape(9.dp))
                        .clickable {
                            if (quizVerified == null) {
                                haptics.keyTap()
                                selectedOption = idx
                                val ok = idx == activeQuiz.correctIndex
                                quizVerified = ok
                                if (ok) {
                                    onPlaySuccessChime()
                                    onRecordXpBonus(12)
                                } else {
                                    onPlayErrorTone()
                                }
                            }
                        }
                        .padding(horizontal = 12.dp, vertical = 9.dp),
                ) {
                    Text(
                        text = optLabel,
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = if (chosen) FontWeight.Bold else FontWeight.Medium),
                        color = CadenceOnSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            if (quizVerified != null) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = activeQuiz.explanation,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (quizVerified == true) CadenceEmerald else CadenceAmberGold,
                )
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedButton(
                    onClick = {
                        haptics.keyTap()
                        quizIdx += 1
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(9.dp),
                ) {
                    Text("Next Schema Drill", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = CadencePrimary)
                }
            }
        }
    }
}
