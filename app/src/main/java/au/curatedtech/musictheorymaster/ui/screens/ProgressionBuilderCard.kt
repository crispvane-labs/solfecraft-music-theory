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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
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
import au.curatedtech.musictheorymaster.data.LearnerProfileSanitizer
import au.curatedtech.musictheorymaster.midi.MusicXmlWriter
import au.curatedtech.musictheorymaster.midi.StandardMidiWriter
import au.curatedtech.musictheorymaster.model.ChordInversion
import au.curatedtech.musictheorymaster.model.CustomProgressionPreset
import au.curatedtech.musictheorymaster.model.ProgressionBuilderEngine
import au.curatedtech.musictheorymaster.model.ProgressionSlot
import au.curatedtech.musictheorymaster.model.RomanChordCategory
import au.curatedtech.musictheorymaster.model.RomanChordToken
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
import au.curatedtech.musictheorymaster.ui.theme.CadenceSurfaceFloating
import au.curatedtech.musictheorymaster.ui.theme.CadenceSurfaceRecessed
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun ProgressionBuilderCard(
    keyName: String,
    keyTonicMidi: Int,
    preferFlats: Boolean,
    metronomeBpm: Int,
    savedPresets: List<CustomProgressionPreset>,
    onAuditionChord: (List<Int>, Boolean) -> Unit,
    onSavePreset: (String, List<ProgressionSlot>) -> Unit,
    onDeletePreset: (String) -> Unit,
    modifier: Modifier = Modifier,
    stopSignal: Int = 0,
) {
    val haptics = rememberCadenceHaptics()
    var slots by remember { mutableStateOf(ProgressionBuilderEngine.defaultSlots) }
    var selectedSlotIdx by remember { mutableIntStateOf(0) }
    var selectedCategory by remember { mutableStateOf(RomanChordCategory.Diatonic) }
    var isPlaying by remember { mutableStateOf(false) }
    var loopEnabled by remember { mutableStateOf(true) }
    var activeBeatSlot by remember { mutableIntStateOf(-1) }
    var showSaveDialog by remember { mutableStateOf(false) }
    var draftPresetName by remember { mutableStateOf("") }
    var midiStatus by remember { mutableStateOf<String?>(null) }
    var midiError by remember { mutableStateOf(false) }

    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val isInspection = LocalInspectionMode.current
    val hasRegistryOwner = LocalActivityResultRegistryOwner.current != null

    val midiExportLauncher = if (!isInspection && hasRegistryOwner) {
        rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("audio/midi")) { uri ->
            if (uri != null) {
                val snapshotChords = slots.map { ProgressionBuilderEngine.resolveSlotMidi(keyTonicMidi, it) }
                val snapshotBpm = metronomeBpm
                val snapshotTitle = "$keyName Progression"
                coroutineScope.launch {
                    val outcome = runCatching {
                        val bytes = StandardMidiWriter.encodeChordsToMidi(
                            chords = snapshotChords,
                            bpm = snapshotBpm,
                            beatsPerChord = 2,
                            trackName = snapshotTitle,
                        )
                        withContext(Dispatchers.IO) {
                            context.contentResolver.openOutputStream(uri)?.use { stream ->
                                stream.write(bytes)
                            } ?: error("Unable to open destination MIDI file.")
                        }
                    }
                    midiError = outcome.isFailure
                    midiStatus = if (outcome.isSuccess) {
                        "Exported .mid (${snapshotChords.size} bars @ $snapshotBpm BPM)."
                    } else {
                        outcome.exceptionOrNull()?.message ?: "MIDI export cancelled."
                    }
                }
            }
        }
    } else {
        null
    }

    val xmlExportLauncher = if (!isInspection && hasRegistryOwner) {
        rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/xml")) { uri ->
            if (uri != null) {
                val snapshotChords = slots.map { ProgressionBuilderEngine.resolveSlotMidi(keyTonicMidi, it) }
                val snapshotBpm = metronomeBpm
                val snapshotKeyName = keyName
                val snapshotPreferFlats = preferFlats
                coroutineScope.launch {
                    val outcome = runCatching {
                        val xml = MusicXmlWriter.encodeProgressionToMusicXml(
                            chords = snapshotChords,
                            title = "$snapshotKeyName Progression",
                            bpm = snapshotBpm,
                            keyFifths = MusicXmlWriter.fifthsForKeyName(snapshotKeyName),
                            preferFlats = snapshotPreferFlats,
                        )
                        withContext(Dispatchers.IO) {
                            context.contentResolver.openOutputStream(uri)?.use { stream ->
                                stream.write(xml.toByteArray(Charsets.UTF_8))
                            } ?: error("Unable to open destination MusicXML file.")
                        }
                    }
                    midiError = outcome.isFailure
                    midiStatus = if (outcome.isSuccess) {
                        "Exported .musicxml (${snapshotChords.size} bars @ $snapshotBpm BPM)."
                    } else {
                        outcome.exceptionOrNull()?.message ?: "MusicXML export cancelled."
                    }
                }
            }
        }
    } else {
        null
    }

    LaunchedEffect(stopSignal) {
        if (stopSignal > 0) {
            isPlaying = false
            activeBeatSlot = -1
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            isPlaying = false
            activeBeatSlot = -1
        }
    }

    LaunchedEffect(isPlaying, keyTonicMidi, metronomeBpm, slots) {
        if (!isPlaying || slots.isEmpty()) {
            activeBeatSlot = -1
            return@LaunchedEffect
        }
        val stepMs = ((60_000L * 2L) / metronomeBpm.coerceIn(40, 208)).coerceIn(450L, 2_200L)
        var cursor = 0
        while (isActive && isPlaying) {
            val safeIdx = cursor % slots.size
            activeBeatSlot = safeIdx
            val midiNotes = ProgressionBuilderEngine.resolveSlotMidi(keyTonicMidi, slots[safeIdx])
            onAuditionChord(midiNotes, false)
            delay(stepMs)
            cursor += 1
            if (cursor >= slots.size && !loopEnabled) {
                isPlaying = false
                activeBeatSlot = -1
                break
            }
        }
    }

    if (showSaveDialog) {
        AlertDialog(
            onDismissRequest = { showSaveDialog = false },
            containerColor = CadenceSurfaceFloating,
            title = {
                Text(
                    text = "Save Roman Progression",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = CadenceOnSurface,
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Stores locally on this device (max ${ProgressionBuilderEngine.MAX_SAVED_PRESETS} presets).",
                        style = MaterialTheme.typography.bodySmall,
                        color = CadenceOnSurfaceVariant,
                    )
                    OutlinedTextField(
                        value = draftPresetName,
                        onValueChange = { draftPresetName = it.take(LearnerProfileSanitizer.MAX_LEARNER_NAME_LENGTH) },
                        singleLine = true,
                        label = { Text("Preset Name") },
                        placeholder = { Text("e.g. Autumn V/V Cadence") },
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val clean = LearnerProfileSanitizer.sanitizeLearnerName(draftPresetName)
                            .ifEmpty { "Custom ${savedPresets.size + 1}" }
                        onSavePreset(clean, slots)
                        draftPresetName = ""
                        showSaveDialog = false
                    },
                ) {
                    Text("Save", color = CadencePrimary, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showSaveDialog = false }) {
                    Text("Cancel", color = CadenceOnSurfaceVariant)
                }
            },
        )
    }

    CadenceCard(
        modifier = modifier,
        borderColor = if (isPlaying) CadenceSecondary.copy(alpha = 0.5f) else CadenceCardBorder,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Roman Numeral Progression Lab",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = CadenceOnSurface,
                )
                Text(
                    text = "Compose 1–8 bars with 7ths, inversions, V/V & borrowed chords",
                    style = MaterialTheme.typography.bodySmall,
                    color = CadenceOnSurfaceVariant,
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                CadenceTagChip(text = "${slots.size} Bars • $keyName", accent = CadencePrimary)
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(CadenceSecondary.copy(alpha = 0.14f))
                        .border(1.dp, CadenceSecondary.copy(alpha = 0.45f), RoundedCornerShape(8.dp))
                        .clickable {
                            haptics.keyTap()
                            if (xmlExportLauncher != null) {
                                val safeSlug = StandardMidiWriter.sanitizeTrackName(keyName)
                                    .lowercase()
                                    .replace(Regex("[^a-z0-9]+"), "-")
                                    .trim('-')
                                    .ifEmpty { "cadence" }
                                xmlExportLauncher.launch("$safeSlug-progression.musicxml")
                            } else {
                                midiError = false
                                midiStatus = "MusicXML file picker unavailable in test preview."
                            }
                        }
                        .padding(horizontal = 8.dp, vertical = 3.dp),
                ) {
                    Text(
                        text = ".musicxml",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                        ),
                        color = CadenceSecondary,
                        maxLines = 1,
                        softWrap = false,
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Bar Slots Strip (up to 8 bars)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            slots.forEachIndexed { idx, slot ->
                val token = RomanChordToken.byId(slot.tokenId)
                val symbol = ProgressionBuilderEngine.resolveChordSymbol(keyTonicMidi, preferFlats, slot)
                val selected = selectedSlotIdx == idx
                val playingHere = activeBeatSlot == idx
                Column(
                    modifier = Modifier
                        .width(74.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(
                            when {
                                playingHere -> CadenceEmerald.copy(alpha = 0.2f)
                                selected -> CadenceAmberGold.copy(alpha = 0.14f)
                                else -> CadenceSurfaceRecessed
                            },
                        )
                        .border(
                            width = if (playingHere || selected) 1.5.dp else 1.dp,
                            color = when {
                                playingHere -> CadenceEmerald
                                selected -> CadenceAmberGold
                                else -> CadenceCardBorder
                            },
                            shape = RoundedCornerShape(10.dp),
                        )
                        .clickable {
                            haptics.keyTap()
                            selectedSlotIdx = idx
                            onAuditionChord(ProgressionBuilderEngine.resolveSlotMidi(keyTonicMidi, slot), false)
                        }
                        .padding(horizontal = 6.dp, vertical = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        text = token.roman,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = CadenceSecondary,
                        maxLines = 1,
                    )
                    Text(
                        text = symbol,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                        color = CadenceOnSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = slot.inversion.shortLabel,
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                        color = CadenceOnSurfaceVariant,
                        maxLines = 1,
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Bar count + Slot Inversion controls
        val safeSelectedIdx = selectedSlotIdx.coerceIn(0, slots.lastIndex)
        val activeSlot = slots[safeSelectedIdx]
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(9.dp))
                    .background(CadenceSurfaceFloating)
                    .border(1.dp, CadenceCardBorder, RoundedCornerShape(9.dp))
                    .clickable(enabled = slots.size > ProgressionBuilderEngine.MIN_SLOTS) {
                        haptics.keyTap()
                        if (slots.size > ProgressionBuilderEngine.MIN_SLOTS) {
                            slots = slots.dropLast(1)
                            selectedSlotIdx = selectedSlotIdx.coerceIn(0, slots.lastIndex)
                        }
                    }
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Icon(Icons.Filled.Remove, contentDescription = null, modifier = Modifier.size(14.dp), tint = CadenceOnSurface)
                Text("Bar", style = MaterialTheme.typography.labelSmall, color = CadenceOnSurface)
            }

            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(9.dp))
                    .background(CadenceSurfaceFloating)
                    .border(1.dp, CadenceCardBorder, RoundedCornerShape(9.dp))
                    .clickable(enabled = slots.size < ProgressionBuilderEngine.MAX_SLOTS) {
                        haptics.keyTap()
                        if (slots.size < ProgressionBuilderEngine.MAX_SLOTS) {
                            slots = slots + ProgressionSlot(RomanChordToken.V7.id, ChordInversion.RootPosition)
                            selectedSlotIdx = slots.lastIndex
                        }
                    }
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(14.dp), tint = CadenceSecondary)
                Text("Bar", style = MaterialTheme.typography.labelSmall, color = CadenceSecondary)
            }

            Spacer(modifier = Modifier.weight(1f))

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(9.dp))
                    .background(CadenceSecondary.copy(alpha = 0.14f))
                    .border(1.dp, CadenceSecondary.copy(alpha = 0.45f), RoundedCornerShape(9.dp))
                    .clickable {
                        haptics.keyTap()
                        if (midiExportLauncher != null) {
                            val safeSlug = StandardMidiWriter.sanitizeTrackName(keyName)
                                .lowercase()
                                .replace(Regex("[^a-z0-9]+"), "-")
                                .trim('-')
                                .ifEmpty { "cadence" }
                            midiExportLauncher.launch("$safeSlug-progression.mid")
                        } else {
                            midiError = false
                            midiStatus = "MIDI file picker unavailable in test preview."
                        }
                    }
                    .padding(horizontal = 8.dp, vertical = 6.dp),
            ) {
                Text(
                    text = "Export .mid",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = CadenceSecondary,
                    maxLines = 1,
                    softWrap = false,
                )
            }

            Spacer(modifier = Modifier.width(6.dp))

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(9.dp))
                    .background(CadencePrimary.copy(alpha = 0.16f))
                    .border(1.dp, CadencePrimary.copy(alpha = 0.5f), RoundedCornerShape(9.dp))
                    .clickable {
                        haptics.keyTap()
                        val invEntries = ChordInversion.entries
                        val nextInv = invEntries[(invEntries.indexOf(activeSlot.inversion) + 1) % invEntries.size]
                        val updated = activeSlot.copy(inversion = nextInv)
                        slots = slots.toMutableList().apply { set(safeSelectedIdx, updated) }
                        onAuditionChord(ProgressionBuilderEngine.resolveSlotMidi(keyTonicMidi, updated), false)
                    }
                    .padding(horizontal = 10.dp, vertical = 6.dp),
            ) {
                Text(
                    text = "Inv: ${activeSlot.inversion.shortLabel}",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = CadencePrimary,
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Harmonic Category Tabs
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(CadenceSurfaceRecessed)
                .border(1.dp, CadenceCardBorder, RoundedCornerShape(10.dp))
                .padding(3.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            RomanChordCategory.entries.forEach { category ->
                val activeCat = selectedCategory == category
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(7.dp))
                        .background(if (activeCat) CadenceSecondary.copy(alpha = 0.2f) else CadenceSurfaceRecessed)
                        .clickable {
                            haptics.keyTap()
                            selectedCategory = category
                        }
                        .padding(vertical = 6.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = category.label,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = if (activeCat) FontWeight.Bold else FontWeight.Medium,
                        ),
                        color = if (activeCat) CadenceSecondary else CadenceOnSurfaceVariant,
                        maxLines = 1,
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Chord Token Picker Row for Active Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            RomanChordToken.tokensForCategory(selectedCategory).forEach { token ->
                val isTokenSelected = activeSlot.tokenId == token.id
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(if (isTokenSelected) CadencePrimary.copy(alpha = 0.22f) else CadenceSurfaceFloating)
                        .border(
                            1.dp,
                            if (isTokenSelected) CadencePrimary else CadenceCardBorder,
                            CircleShape,
                        )
                        .clickable {
                            haptics.keyTap()
                            val updated = activeSlot.copy(tokenId = token.id)
                            slots = slots.toMutableList().apply { set(safeSelectedIdx, updated) }
                            onAuditionChord(ProgressionBuilderEngine.resolveSlotMidi(keyTonicMidi, updated), false)
                        }
                        .padding(horizontal = 12.dp, vertical = 7.dp),
                ) {
                    Text(
                        text = token.roman,
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = if (isTokenSelected) CadencePrimary else CadenceOnSurface,
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Play / Loop / Save Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(CadenceSurfaceFloating)
                    .border(1.dp, CadenceCardBorder, RoundedCornerShape(10.dp))
                    .clickable {
                        haptics.keyTap()
                        loopEnabled = !loopEnabled
                    }
                    .padding(horizontal = 10.dp, vertical = 9.dp),
            ) {
                Text(
                    text = if (loopEnabled) "Loop: On" else "Loop: 1×",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = CadenceOnSurface,
                )
            }

            Button(
                onClick = {
                    haptics.keyTap()
                    isPlaying = !isPlaying
                },
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isPlaying) CadenceSecondary else CadencePrimary,
                    contentColor = CadenceOnPrimary,
                ),
            ) {
                Icon(
                    imageVector = if (isPlaying) Icons.Filled.Stop else Icons.Filled.PlayArrow,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = if (isPlaying) "Stop" else "Play Sequence",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                )
            }

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(CadenceSurfaceFloating)
                    .border(1.dp, CadenceAmberGold.copy(alpha = 0.5f), RoundedCornerShape(10.dp))
                    .clickable {
                        haptics.keyTap()
                        showSaveDialog = true
                    }
                    .padding(horizontal = 10.dp, vertical = 9.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Save,
                        contentDescription = "Save Progression",
                        tint = CadenceAmberGold,
                        modifier = Modifier.size(15.dp),
                    )
                    Text(
                        text = "Save",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = CadenceAmberGold,
                    )
                }
            }
        }

        midiStatus?.let { status ->
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = status,
                style = MaterialTheme.typography.bodySmall,
                color = if (midiError) CadenceErrorVivid else CadenceEmerald,
            )
        }

        if (savedPresets.isNotEmpty()) {
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "SAVED CUSTOM PROGRESSIONS (${savedPresets.size}/${ProgressionBuilderEngine.MAX_SAVED_PRESETS})",
                style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.7.sp),
                color = CadenceOnSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(6.dp))
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                savedPresets.forEach { preset ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(CadenceSurfaceRecessed)
                            .border(1.dp, CadenceCardBorder, RoundedCornerShape(10.dp))
                            .clickable {
                                haptics.keyTap()
                                isPlaying = false
                                slots = preset.slots
                                selectedSlotIdx = 0
                                onAuditionChord(ProgressionBuilderEngine.resolveSlotMidi(keyTonicMidi, preset.slots.first()), false)
                            }
                            .padding(start = 10.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = preset.name,
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                                color = CadenceOnSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = preset.slots.joinToString(" – ") { RomanChordToken.byId(it.tokenId).roman },
                                style = MaterialTheme.typography.labelSmall,
                                color = CadenceSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        IconButton(
                            onClick = {
                                haptics.keyTap()
                                onDeletePreset(preset.id)
                            },
                            modifier = Modifier.size(32.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.DeleteOutline,
                                contentDescription = "Delete preset ${preset.name}",
                                tint = CadenceErrorVivid,
                                modifier = Modifier.size(16.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}
