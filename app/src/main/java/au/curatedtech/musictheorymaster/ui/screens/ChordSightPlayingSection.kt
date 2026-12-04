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
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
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
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import au.curatedtech.musictheorymaster.model.ChordPlayDifficulty
import au.curatedtech.musictheorymaster.model.ChordPlayEvaluation
import au.curatedtech.musictheorymaster.model.ChordSightPlayingEngine
import au.curatedtech.musictheorymaster.model.KeyLabelMode
import au.curatedtech.musictheorymaster.model.MelodicDictationEngine
import au.curatedtech.musictheorymaster.model.MusicTheoryCatalog
import au.curatedtech.musictheorymaster.model.StaffNoteCatalog
import au.curatedtech.musictheorymaster.ui.components.CadenceCard
import au.curatedtech.musictheorymaster.ui.components.CadenceTagChip
import au.curatedtech.musictheorymaster.ui.components.TouchPianoKeybed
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
fun ChordSightPlayingSection(
    keyLabelMode: KeyLabelMode = KeyLabelMode.All,
    midiDeviceName: String? = null,
    externalMidiNoteId: String? = null,
    externalMidiNonce: Int = 0,
    onPlayNote: (String) -> Unit = {},
    onPlayChordSequence: (List<List<Int>>, Int) -> Unit = { _, _ -> },
    onPlaySuccessChime: () -> Unit = {},
    onPlayErrorTone: () -> Unit = {},
    onRecordXpBonus: (Int) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val haptics = rememberCadenceHaptics()
    var difficulty by remember { mutableStateOf(ChordPlayDifficulty.RootTriads) }
    val prompts = remember(difficulty) { ChordSightPlayingEngine.promptsFor(difficulty) }
    var promptIdx by remember(difficulty) { mutableIntStateOf(0) }
    val prompt = prompts[promptIdx.coerceIn(0, prompts.lastIndex)]

    var capturedMidis by remember(prompt.id, difficulty) { mutableStateOf<List<Int>>(emptyList()) }
    var evaluation by remember(prompt.id, difficulty) { mutableStateOf<ChordPlayEvaluation?>(null) }
    var hits by remember { mutableIntStateOf(0) }
    var attempts by remember { mutableIntStateOf(0) }
    var promptStartMs by remember(prompt.id, difficulty) { mutableLongStateOf(System.currentTimeMillis()) }
    var lastLatencyMs by remember { mutableLongStateOf(0L) }

    fun handleCapturedMidi(midi: Int, fromUsbMidi: Boolean) {
        if (evaluation != null) return
        val next = if (fromUsbMidi) {
            ChordSightPlayingEngine.addCapturedMidi(capturedMidis, midi)
        } else {
            ChordSightPlayingEngine.toggleCapturedMidi(capturedMidis, midi)
        }
        capturedMidis = next
        if (next.size >= prompt.targetMidis.size) {
            val eval = ChordSightPlayingEngine.evaluateCapture(
                prompt = prompt,
                capturedMidis = next,
                requireInversion = difficulty.requireInversion,
            )
            evaluation = eval
            attempts += 1
            lastLatencyMs = ChordSightPlayingEngine.clampedElapsedMs(System.currentTimeMillis() - promptStartMs)
            if (eval.matched) {
                hits += 1
                haptics.confirm()
                onPlaySuccessChime()
                onRecordXpBonus(15)
            } else {
                haptics.reject()
                onPlayErrorTone()
            }
        }
    }

    LaunchedEffect(externalMidiNonce) {
        if (externalMidiNonce > 0 && externalMidiNoteId != null) {
            val midi = MelodicDictationEngine.safeNoteIdToMidi(externalMidiNoteId)
            if (midi != null) {
                handleCapturedMidi(midi, fromUsbMidi = true)
            }
        }
    }

    val capturedNoteIds = remember(capturedMidis) {
        capturedMidis.map { MusicTheoryCatalog.canonicalNoteId(it) }
    }
    val accuracyLabel = if (attempts == 0) {
        "Ready"
    } else {
        "${ChordSightPlayingEngine.rollingAccuracyPercent(hits, attempts)}% ($hits/$attempts)"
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
                        text = "POLYPHONIC CHORD SIGHT-PLAYING",
                        style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.7.sp, fontWeight = FontWeight.Bold),
                        color = CadenceSecondary,
                    )
                    Text(
                        text = "Play All ${prompt.targetMidis.size} Notes via Touch or USB-MIDI",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = CadenceOnSurface,
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                CadenceTagChip(
                    text = midiDeviceName ?: "Touch + USB MIDI",
                    accent = if (midiDeviceName != null) CadenceEmerald else CadencePrimary,
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // 3-Chip Difficulty Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                ChordPlayDifficulty.entries.forEach { diff ->
                    val active = diff == difficulty
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(9.dp))
                            .background(if (active) CadenceSelectedTint else CadenceSurfaceRecessed)
                            .border(1.dp, if (active) CadencePrimary else CadenceCardBorder, RoundedCornerShape(9.dp))
                            .clickable {
                                haptics.keyTap()
                                difficulty = diff
                            }
                            .padding(horizontal = 4.dp, vertical = 7.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = diff.shortLabel,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = if (active) CadencePrimary else CadenceOnSurfaceVariant,
                            maxLines = 1,
                            softWrap = false,
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Target Prompt & Telemetry Panel
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(CadenceSurfaceFloating)
                    .border(1.dp, CadenceCardBorder, RoundedCornerShape(12.dp))
                    .padding(12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Text(
                        text = prompt.symbol,
                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                        color = CadencePrimary,
                    )
                    Text(
                        text = prompt.inversionLabel,
                        style = MaterialTheme.typography.bodySmall,
                        color = CadenceOnSurfaceVariant,
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "Accuracy: $accuracyLabel",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = CadenceEmerald,
                    )
                    if (lastLatencyMs > 0L) {
                        Text(
                            text = "Last: ${(lastLatencyMs / 100) / 10.0}s",
                            style = MaterialTheme.typography.labelSmall,
                            color = CadenceAmberGold,
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = if (capturedMidis.isEmpty()) {
                    "Captured (${capturedMidis.size}/${prompt.targetMidis.size}): Tap ${prompt.targetMidis.size} keys on keyboard below"
                } else {
                    "Captured (${capturedMidis.size}/${prompt.targetMidis.size}): " +
                        capturedNoteIds.joinToString(" – ") { StaffNoteCatalog.pitchLabelForNote(it, false) }
                },
                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                color = CadenceSecondary,
            )

            Spacer(modifier = Modifier.height(8.dp))

            TouchPianoKeybed(
                selectedNoteId = capturedNoteIds.lastOrNull(),
                onNoteSelected = { noteId ->
                    onPlayNote(noteId)
                    val midi = MelodicDictationEngine.safeNoteIdToMidi(noteId)
                    if (midi != null) {
                        handleCapturedMidi(midi, fromUsbMidi = false)
                    }
                },
                completedNoteIds = capturedNoteIds,
                nextTargetNoteId = null,
                selectedCorrect = evaluation?.matched,
                minWhiteMidi = 60,
                maxWhiteMidi = 76,
                keyLabelMode = keyLabelMode,
            )

            evaluation?.let { eval ->
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = eval.feedback,
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                    color = if (eval.matched) CadenceEmerald else CadenceErrorVivid,
                )
            }

            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Button(
                    onClick = {
                        haptics.keyTap()
                        onPlayChordSequence(listOf(prompt.targetMidis), 750)
                    },
                    modifier = Modifier.weight(1.25f),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 4.dp, vertical = 9.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = CadencePrimary, contentColor = CadenceOnPrimary),
                ) {
                    Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(15.dp))
                    Spacer(modifier = Modifier.width(3.dp))
                    Text("Hear Target Chord", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), maxLines = 1, softWrap = false)
                }
                OutlinedButton(
                    onClick = {
                        haptics.keyTap()
                        capturedMidis = emptyList()
                        evaluation = null
                        promptStartMs = System.currentTimeMillis()
                    },
                    modifier = Modifier.weight(0.85f),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 4.dp, vertical = 9.dp),
                ) {
                    Text("Clear Keys", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = CadenceOnSurfaceVariant, maxLines = 1, softWrap = false)
                }
                OutlinedButton(
                    onClick = {
                        haptics.keyTap()
                        promptIdx = (promptIdx + 1) % prompts.size
                    },
                    modifier = Modifier.weight(0.9f),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 4.dp, vertical = 9.dp),
                ) {
                    Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(14.dp), tint = CadenceSecondary)
                    Spacer(modifier = Modifier.width(3.dp))
                    Text("Next Chord", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = CadenceSecondary, maxLines = 1, softWrap = false)
                }
            }
        }
    }
}
