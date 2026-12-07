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
import androidx.compose.foundation.layout.fillMaxSize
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Warning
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
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import au.curatedtech.musictheorymaster.midi.MusicXmlWriter
import au.curatedtech.musictheorymaster.midi.StandardMidiWriter
import au.curatedtech.musictheorymaster.model.SatbChordVoicing
import au.curatedtech.musictheorymaster.model.SatbVoice
import au.curatedtech.musictheorymaster.model.SatbVoiceLeadingEngine
import au.curatedtech.musictheorymaster.model.VoiceLeadingViolationKind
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
import au.curatedtech.musictheorymaster.ui.theme.CadenceOutline
import au.curatedtech.musictheorymaster.ui.theme.CadencePrimary
import au.curatedtech.musictheorymaster.ui.theme.CadenceSecondary
import au.curatedtech.musictheorymaster.ui.theme.CadenceSelectedTint
import au.curatedtech.musictheorymaster.ui.theme.CadenceStaveLine
import au.curatedtech.musictheorymaster.ui.theme.CadenceSurfaceContainerLowest
import au.curatedtech.musictheorymaster.ui.theme.CadenceSurfaceFloating
import au.curatedtech.musictheorymaster.ui.theme.CadenceSurfaceRecessed
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private enum class SatbTabMode(val label: String) {
    Workbench("Workbench"),
    FixDrill("Spot & Fix Drill"),
    Counterpoint("Counterpoint"),
    FugueLab("Fugue Lab"),
    PartWriting("Part-Writing"),
    CanonLab("Canon & Inv."),
}

@Composable
fun SatbHarmonySection(
    onPlayProgression: (List<List<Int>>, Int) -> Unit = { _, _ -> },
    onAuditionChord: (List<Int>, Boolean) -> Unit = { _, _ -> },
    onPlaySuccessChime: () -> Unit = {},
    onPlayErrorTone: () -> Unit = {},
    onRecordXpBonus: (Int) -> Unit = {},
    initialSubTabIndex: Int? = null,
    initialSubTabNonce: Int = 0,
    modifier: Modifier = Modifier,
) {
    val haptics = rememberCadenceHaptics()
    var subMode by remember { mutableStateOf(SatbTabMode.Workbench) }
    androidx.compose.runtime.LaunchedEffect(initialSubTabIndex, initialSubTabNonce) {
        val idx = initialSubTabIndex ?: return@LaunchedEffect
        SatbTabMode.entries.getOrNull(idx)?.let { subMode = it }
    }
    var selectedPresetIdx by remember { mutableIntStateOf(0) }
    val preset = SatbVoiceLeadingEngine.presets[selectedPresetIdx.coerceIn(0, SatbVoiceLeadingEngine.presets.lastIndex)]
    var satbMidiStatus by remember { mutableStateOf<String?>(null) }
    var satbMidiError by remember { mutableStateOf(false) }

    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val isInspection = LocalInspectionMode.current
    val hasRegistryOwner = LocalActivityResultRegistryOwner.current != null
    var editedChords by remember(selectedPresetIdx) { mutableStateOf(preset.chords) }
    var selectedChordIdx by remember(selectedPresetIdx) { mutableIntStateOf(0) }

    // Spot & Fix state
    var drillIdx by remember { mutableIntStateOf(0) }
    val drill = SatbVoiceLeadingEngine.fixDrills[drillIdx.coerceIn(0, SatbVoiceLeadingEngine.fixDrills.lastIndex)]
    var drillChoice by remember(drillIdx) { mutableStateOf<VoiceLeadingViolationKind?>(null) }
    var drillVerified by remember(drillIdx) { mutableStateOf<Boolean?>(null) }

    val activeChords = if (subMode == SatbTabMode.Workbench) editedChords else drill.brokenChords
    val issues = remember(activeChords) { SatbVoiceLeadingEngine.analyzeProgression(activeChords) }
    val flaggedChordIndices = remember(issues) { issues.map { it.chordIndex }.toSet() }

    val satbMidiLauncher = if (!isInspection && hasRegistryOwner) {
        rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("audio/midi")) { uri ->
            if (uri != null) {
                val snapshotChords = editedChords.map { it.midiNotesSorted() }
                val snapshotTitle = "SATB ${preset.title}"
                coroutineScope.launch {
                    val outcome = runCatching {
                        val bytes = StandardMidiWriter.encodeChordsToMidi(
                            chords = snapshotChords,
                            bpm = 84,
                            beatsPerChord = 2,
                            trackName = snapshotTitle,
                        )
                        withContext(Dispatchers.IO) {
                            context.contentResolver.openOutputStream(uri)?.use { stream ->
                                stream.write(bytes)
                            } ?: error("Unable to open destination MIDI file.")
                        }
                    }
                    satbMidiError = outcome.isFailure
                    satbMidiStatus = if (outcome.isSuccess) {
                        "Exported SATB .mid (${snapshotChords.size} chords @ 84 BPM)."
                    } else {
                        outcome.exceptionOrNull()?.message ?: "SATB MIDI export cancelled."
                    }
                }
            }
        }
    } else {
        null
    }

    val satbXmlLauncher = if (!isInspection && hasRegistryOwner) {
        rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/xml")) { uri ->
            if (uri != null) {
                val snapshotChords = editedChords.toList()
                val snapshotTitle = "SATB ${preset.title}"
                coroutineScope.launch {
                    val outcome = runCatching {
                        val xml = MusicXmlWriter.encodeSatbToMusicXml(
                            chords = snapshotChords,
                            title = snapshotTitle,
                            bpm = 84,
                        )
                        withContext(Dispatchers.IO) {
                            context.contentResolver.openOutputStream(uri)?.use { stream ->
                                stream.write(xml.toByteArray(Charsets.UTF_8))
                            } ?: error("Unable to open destination MusicXML file.")
                        }
                    }
                    satbMidiError = outcome.isFailure
                    satbMidiStatus = if (outcome.isSuccess) {
                        "Exported .musicxml (${snapshotChords.size} chords @ 84 BPM)."
                    } else {
                        outcome.exceptionOrNull()?.message ?: "MusicXML export cancelled."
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
        CadenceCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "4-PART SATB VOICE-LEADING",
                        style = MaterialTheme.typography.labelSmall.copy(
                            letterSpacing = 0.8.sp,
                            fontWeight = FontWeight.Bold,
                        ),
                        color = CadenceSecondary,
                    )
                    Text(
                        text = when (subMode) {
                            SatbTabMode.Workbench -> "Grand Staff Rules Checker"
                            SatbTabMode.FixDrill -> "Spot the Voice-Leading Fault"
                            SatbTabMode.Counterpoint -> "Species Counterpoint Studio"
                            SatbTabMode.FugueLab -> "Fugue Exposition & Imitation"
                            SatbTabMode.PartWriting -> "4-Part Harmonization Grader"
                            SatbTabMode.CanonLab -> "Canon & Invertible Counterpoint"
                        },
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = CadenceOnSurface,
                    )
                }
                CadenceTagChip(
                    text = if (subMode == SatbTabMode.FugueLab) {
                        "Baroque Fugue"
                    } else if (subMode == SatbTabMode.PartWriting) {
                        "Graded 4-Part"
                    } else if (subMode == SatbTabMode.Counterpoint) {
                        "1st–5th Species"
                    } else if (subMode == SatbTabMode.CanonLab) {
                        "Imitative"
                    } else if (issues.isEmpty()) {
                        "0 Faults"
                    } else {
                        "${issues.size} Fault(s)"
                    },
                    accent = if (subMode == SatbTabMode.Counterpoint || subMode == SatbTabMode.FugueLab || subMode == SatbTabMode.PartWriting || subMode == SatbTabMode.CanonLab) {
                        CadenceAmberGold
                    } else if (issues.isEmpty()) {
                        CadenceEmerald
                    } else {
                        CadenceErrorVivid
                    },
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(CadenceSurfaceRecessed)
                    .border(1.dp, CadenceCardBorder, RoundedCornerShape(10.dp))
                    .padding(3.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                SatbTabMode.entries.chunked(2).forEach { rowTabs ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        rowTabs.forEach { tab ->
                            val selected = subMode == tab
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (selected) CadenceSelectedTint else Color.Transparent)
                                    .border(
                                        1.dp,
                                        if (selected) CadencePrimary.copy(alpha = 0.6f) else Color.Transparent,
                                        RoundedCornerShape(8.dp),
                                    )
                                    .clickable {
                                        haptics.keyTap()
                                        subMode = tab
                                    }
                                    .padding(horizontal = 4.dp, vertical = 8.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = tab.label,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                    ),
                                    color = if (selected) CadencePrimary else CadenceOnSurfaceVariant,
                                    maxLines = 1,
                                    softWrap = false,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }
                }
            }

            if (subMode == SatbTabMode.Workbench) {
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    SatbVoiceLeadingEngine.presets.forEachIndexed { idx, p ->
                        val selected = idx == selectedPresetIdx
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
                                    selectedPresetIdx = idx
                                }
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                        ) {
                            Text(
                                text = p.title,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = if (selected) CadencePrimary else CadenceOnSurfaceVariant,
                            )
                        }
                    }
                }
            }
        }

        if (subMode != SatbTabMode.Counterpoint && subMode != SatbTabMode.PartWriting && subMode != SatbTabMode.CanonLab) {
            // Grand Staff 4-Voice Engraved Display
            SatbGrandStaffCanvas(
                chords = activeChords,
                selectedChordIndex = if (subMode == SatbTabMode.Workbench) selectedChordIdx else -1,
                flaggedChordIndices = flaggedChordIndices,
            )
        }

        if (subMode == SatbTabMode.Workbench) {
            val safeChordIdx = selectedChordIdx.coerceIn(0, editedChords.lastIndex)
            val activeChord = editedChords[safeChordIdx]

            CadenceCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    editedChords.forEachIndexed { idx, chord ->
                        val selected = idx == safeChordIdx
                        val flagged = idx in flaggedChordIndices
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(9.dp))
                                .background(if (selected) CadenceSelectedTint else CadenceSurfaceRecessed)
                                .border(
                                    1.dp,
                                    when {
                                        flagged -> CadenceErrorVivid
                                        selected -> CadencePrimary
                                        else -> CadenceCardBorder
                                    },
                                    RoundedCornerShape(9.dp),
                                )
                                .clickable {
                                    haptics.keyTap()
                                    selectedChordIdx = idx
                                    onAuditionChord(chord.midiNotesSorted(), false)
                                }
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = "${idx + 1}. ${chord.romanLabel}",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = if (flagged) CadenceErrorVivid else if (selected) CadencePrimary else CadenceOnSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // 4-voice semitone editor
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    SatbVoice.entries.forEach { voice ->
                        val midi = activeChord.midiFor(voice)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(CadenceSurfaceRecessed)
                                .border(1.dp, CadenceCardBorder, RoundedCornerShape(10.dp))
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                CadenceTagChip(
                                    text = voice.shortLabel,
                                    accent = if (voice == SatbVoice.Soprano || voice == SatbVoice.Alto) {
                                        CadencePrimary
                                    } else {
                                        CadenceSecondary
                                    },
                                )
                                Text(
                                    text = "${voice.label}: ${SatbVoiceLeadingEngine.noteLabel(midi)}",
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                    color = CadenceOnSurface,
                                )
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Box(
                                    modifier = Modifier
                                        .size(30.dp)
                                        .clip(CircleShape)
                                        .background(CadenceSurfaceFloating)
                                        .border(1.dp, CadenceCardBorder, CircleShape)
                                        .semantics { contentDescription = "Lower ${voice.label}" }
                                        .clickable {
                                            haptics.keyTap()
                                            val updated = activeChord.withVoiceMidi(voice, midi - 1)
                                            editedChords = editedChords.toMutableList().also { it[safeChordIdx] = updated }
                                            onAuditionChord(updated.midiNotesSorted(), false)
                                        },
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(Icons.Filled.Remove, contentDescription = null, tint = CadenceOnSurface, modifier = Modifier.size(16.dp))
                                }
                                Box(
                                    modifier = Modifier
                                        .size(30.dp)
                                        .clip(CircleShape)
                                        .background(CadenceSurfaceFloating)
                                        .border(1.dp, CadenceCardBorder, CircleShape)
                                        .semantics { contentDescription = "Raise ${voice.label}" }
                                        .clickable {
                                            haptics.keyTap()
                                            val updated = activeChord.withVoiceMidi(voice, midi + 1)
                                            editedChords = editedChords.toMutableList().also { it[safeChordIdx] = updated }
                                            onAuditionChord(updated.midiNotesSorted(), false)
                                        },
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(Icons.Filled.Add, contentDescription = null, tint = CadenceOnSurface, modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Button(
                        onClick = {
                            haptics.keyTap()
                            onPlayProgression(editedChords.map { it.midiNotesSorted() }, 720)
                        },
                        modifier = Modifier.weight(1.3f),
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = CadencePrimary,
                            contentColor = CadenceOnPrimary,
                        ),
                    ) {
                        Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Hear 4-Part", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
                    }
                    OutlinedButton(
                        onClick = {
                            haptics.keyTap()
                            onAuditionChord(activeChord.midiNotesSorted(), true)
                        },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(10.dp),
                    ) {
                        Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Arpeggiate", style = MaterialTheme.typography.labelMedium)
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
                            if (satbMidiLauncher != null) {
                                val safeSlug = StandardMidiWriter.sanitizeTrackName(preset.id)
                                    .lowercase()
                                    .replace(Regex("[^a-z0-9]+"), "-")
                                    .trim('-')
                                    .ifEmpty { "satb-harmony" }
                                satbMidiLauncher.launch("$safeSlug.mid")
                            } else {
                                satbMidiError = false
                                satbMidiStatus = "MIDI file picker unavailable in test preview."
                            }
                        },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 6.dp, vertical = 9.dp),
                    ) {
                        Text(
                            text = "Export SATB .mid",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = CadenceSecondary,
                            maxLines = 1,
                            softWrap = false,
                        )
                    }
                    OutlinedButton(
                        onClick = {
                            haptics.keyTap()
                            if (satbXmlLauncher != null) {
                                val safeSlug = StandardMidiWriter.sanitizeTrackName(preset.id)
                                    .lowercase()
                                    .replace(Regex("[^a-z0-9]+"), "-")
                                    .trim('-')
                                    .ifEmpty { "satb-harmony" }
                                satbXmlLauncher.launch("$safeSlug.musicxml")
                            } else {
                                satbMidiError = false
                                satbMidiStatus = "MusicXML file picker unavailable in test preview."
                            }
                        },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 6.dp, vertical = 9.dp),
                    ) {
                        Text(
                            text = "Export .musicxml",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = CadencePrimary,
                            maxLines = 1,
                            softWrap = false,
                        )
                    }
                }
                satbMidiStatus?.let { status ->
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = status,
                        style = MaterialTheme.typography.bodySmall,
                        color = if (satbMidiError) CadenceErrorVivid else CadenceEmerald,
                    )
                }
            }

            // Audit diagnostics card
            CadenceCard(
                borderColor = if (issues.isEmpty()) CadenceEmerald.copy(alpha = 0.4f) else CadenceErrorVivid.copy(alpha = 0.45f),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        imageVector = if (issues.isEmpty()) Icons.Filled.CheckCircle else Icons.Filled.Warning,
                        contentDescription = null,
                        tint = if (issues.isEmpty()) CadenceEmerald else CadenceErrorVivid,
                        modifier = Modifier.size(18.dp),
                    )
                    Text(
                        text = if (issues.isEmpty()) {
                            "Clean 4-part voice leading across all rules"
                        } else {
                            "${issues.size} Voice-Leading Violation(s) Detected"
                        },
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = if (issues.isEmpty()) CadenceEmerald else CadenceErrorVivid,
                    )
                }
                if (issues.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(6.dp))
                    issues.forEach { issue ->
                        Text(
                            text = "• ${issue.kind.label}: ${issue.detail}",
                            style = MaterialTheme.typography.bodySmall,
                            color = CadenceOnSurfaceVariant,
                        )
                    }
                }
            }
        } else if (subMode == SatbTabMode.FixDrill) {
            // Spot & Fix Drill Mode
            CadenceCard {
                Text(
                    text = drill.title,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = CadenceOnSurface,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = drill.prompt,
                    style = MaterialTheme.typography.bodySmall,
                    color = CadenceOnSurfaceVariant,
                )
                Spacer(modifier = Modifier.height(10.dp))
                Button(
                    onClick = {
                        haptics.keyTap()
                        onPlayProgression(drill.brokenChords.map { it.midiNotesSorted() }, 780)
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
                    Text("Hear SATB Example", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
                }
                Spacer(modifier = Modifier.height(10.dp))

                val options = listOf(
                    VoiceLeadingViolationKind.ParallelFifths,
                    VoiceLeadingViolationKind.ParallelOctaves,
                    VoiceLeadingViolationKind.SpacingExceedsOctave,
                    VoiceLeadingViolationKind.DoubledLeadingTone,
                )
                options.chunked(2).forEach { rowOpts ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        rowOpts.forEach { kind ->
                            val selected = drillChoice == kind
                            val showOk = drillVerified != null && kind == drill.expectedIssueKind
                            val showErr = drillVerified == false && selected && kind != drill.expectedIssueKind
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(
                                        when {
                                            showOk -> CadenceEmerald.copy(alpha = 0.16f)
                                            showErr -> CadenceErrorVivid.copy(alpha = 0.16f)
                                            selected -> CadenceSelectedTint
                                            else -> CadenceSurfaceFloating
                                        },
                                    )
                                    .border(
                                        1.dp,
                                        when {
                                            showOk -> CadenceEmerald
                                            showErr -> CadenceErrorVivid
                                            selected -> CadencePrimary
                                            else -> CadenceCardBorder
                                        },
                                        RoundedCornerShape(10.dp),
                                    )
                                    .clickable(enabled = drillVerified == null) {
                                        haptics.keyTap()
                                        drillChoice = kind
                                    }
                                    .padding(horizontal = 8.dp, vertical = 10.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = kind.label,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = when {
                                        showOk -> CadenceEmerald
                                        showErr -> CadenceErrorVivid
                                        selected -> CadencePrimary
                                        else -> CadenceOnSurface
                                    },
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Button(
                        onClick = {
                            if (drillVerified == null) {
                                val pick = drillChoice ?: return@Button
                                val ok = pick == drill.expectedIssueKind
                                drillVerified = ok
                                if (ok) {
                                    haptics.confirm()
                                    onPlaySuccessChime()
                                    onRecordXpBonus(15)
                                    onPlayProgression(drill.correctedChords.map { it.midiNotesSorted() }, 700)
                                } else {
                                    haptics.reject()
                                    onPlayErrorTone()
                                }
                            } else {
                                drillIdx = (drillIdx + 1) % SatbVoiceLeadingEngine.fixDrills.size
                            }
                        },
                        enabled = drillVerified != null || drillChoice != null,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(vertical = 10.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = CadencePrimary,
                            contentColor = CadenceOnPrimary,
                        ),
                    ) {
                        Text(
                            text = if (drillVerified == null) "Check & Hear Fix" else "Next Drill",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        )
                    }
                }
                if (drillVerified != null) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "${drill.expectedIssueKind.label}: ${drill.hint}",
                        style = MaterialTheme.typography.bodySmall,
                        color = if (drillVerified == true) CadenceEmerald else CadenceAmberGold,
                    )
                }
            }
        } else if (subMode == SatbTabMode.Counterpoint) {
            SpeciesCounterpointSection(
                onPlaySequence = onPlayProgression,
                onAuditionChord = onAuditionChord,
            )
        } else if (subMode == SatbTabMode.FugueLab) {
            FugueCounterpointSection(
                onPlayProgression = onPlayProgression,
                onPlaySuccessChime = onPlaySuccessChime,
                onPlayErrorTone = onPlayErrorTone,
                onRecordXpBonus = onRecordXpBonus,
            )
        } else if (subMode == SatbTabMode.CanonLab) {
            CanonCounterpointSection(
                onPlayProgression = onPlayProgression,
                onPlaySuccessChime = onPlaySuccessChime,
                onPlayErrorTone = onPlayErrorTone,
                onRecordXpBonus = onRecordXpBonus,
            )
        } else {
            SatbPartWritingSection(
                onPlayProgression = onPlayProgression,
                onPlaySuccessChime = onPlaySuccessChime,
                onPlayErrorTone = onPlayErrorTone,
                onRecordXpBonus = onRecordXpBonus,
            )
        }
    }
}

@Composable
private fun SatbGrandStaffCanvas(
    chords: List<SatbChordVoicing>,
    selectedChordIndex: Int,
    flaggedChordIndices: Set<Int>,
) {
    val diatonicPcMap = intArrayOf(0, 0, 1, 1, 2, 3, 3, 4, 5, 5, 6, 6)
    fun diatonicStep(midi: Int): Int {
        val safe = midi.coerceIn(21, 108)
        val oct = (safe / 12) - 1
        return oct * 7 + diatonicPcMap[safe % 12]
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(212.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(CadenceSurfaceContainerLowest)
            .border(1.dp, CadenceCardBorder, RoundedCornerShape(12.dp))
            .semantics {
                contentDescription = "Grand staff showing ${chords.size} SATB four-part chords"
            }
            .padding(horizontal = 10.dp, vertical = 8.dp),
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val lineGap = 8.5.dp.toPx()
            val halfStepY = lineGap * 0.5f
            val trebleTopY = 20.dp.toPx()
            val trebleBottomY = trebleTopY + lineGap * 4f
            val bassTopY = trebleBottomY + 34.dp.toPx()
            val bassBottomY = bassTopY + lineGap * 4f
            val startX = w * 0.05f
            val endX = w * 0.96f

            // Brace & staves
            drawLine(
                color = CadenceStaveLine.copy(alpha = 0.65f),
                start = Offset(startX, trebleTopY),
                end = Offset(startX, bassBottomY),
                strokeWidth = 2.dp.toPx(),
            )
            for (line in 0..4) {
                val ty = trebleTopY + line * lineGap
                val by = bassTopY + line * lineGap
                drawLine(CadenceStaveLine.copy(alpha = 0.4f), Offset(startX, ty), Offset(endX, ty), 1.1.dp.toPx())
                drawLine(CadenceStaveLine.copy(alpha = 0.4f), Offset(startX, by), Offset(endX, by), 1.1.dp.toPx())
            }

            val count = chords.size.coerceAtLeast(1)
            val span = (w * 0.72f) / count.coerceAtLeast(1)
            chords.forEachIndexed { idx, chord ->
                val cx = w * 0.18f + span * idx + span * 0.45f
                val isSelected = idx == selectedChordIndex
                val isFlagged = idx in flaggedChordIndices
                if (isSelected || isFlagged) {
                    drawRect(
                        color = if (isFlagged) CadenceErrorVivid.copy(alpha = 0.14f) else CadencePrimary.copy(alpha = 0.10f),
                        topLeft = Offset(cx - 18.dp.toPx(), trebleTopY - 8.dp.toPx()),
                        size = Size(36.dp.toPx(), bassBottomY - trebleTopY + 16.dp.toPx()),
                    )
                }

                val sopY = trebleBottomY - (diatonicStep(chord.sopranoMidi) - 30) * halfStepY
                val altoY = trebleBottomY - (diatonicStep(chord.altoMidi) - 30) * halfStepY
                val tenorY = bassBottomY - (diatonicStep(chord.tenorMidi) - 18) * halfStepY
                val bassY = bassBottomY - (diatonicStep(chord.bassMidi) - 18) * halfStepY

                val upperColor = if (isFlagged) CadenceErrorVivid else CadencePrimary
                val lowerColor = if (isFlagged) CadenceErrorVivid else CadenceSecondary

                // Soprano (stem up) & Alto (stem down) on Treble
                drawOval(upperColor, Offset(cx - 6.dp.toPx(), sopY - 4.dp.toPx()), Size(12.dp.toPx(), 8.dp.toPx()))
                drawLine(upperColor, Offset(cx + 5.dp.toPx(), sopY), Offset(cx + 5.dp.toPx(), sopY - 20.dp.toPx()), 1.8.dp.toPx())
                drawOval(upperColor, Offset(cx - 6.dp.toPx(), altoY - 4.dp.toPx()), Size(12.dp.toPx(), 8.dp.toPx()))
                drawLine(upperColor, Offset(cx - 5.dp.toPx(), altoY), Offset(cx - 5.dp.toPx(), altoY + 20.dp.toPx()), 1.8.dp.toPx())

                // Tenor (stem up) & Bass (stem down) on Bass
                drawOval(lowerColor, Offset(cx - 6.dp.toPx(), tenorY - 4.dp.toPx()), Size(12.dp.toPx(), 8.dp.toPx()))
                drawLine(lowerColor, Offset(cx + 5.dp.toPx(), tenorY), Offset(cx + 5.dp.toPx(), tenorY - 20.dp.toPx()), 1.8.dp.toPx())
                drawOval(lowerColor, Offset(cx - 6.dp.toPx(), bassY - 4.dp.toPx()), Size(12.dp.toPx(), 8.dp.toPx()))
                drawLine(lowerColor, Offset(cx - 5.dp.toPx(), bassY), Offset(cx - 5.dp.toPx(), bassY + 20.dp.toPx()), 1.8.dp.toPx())
            }
        }
    }
}
