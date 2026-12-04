package au.curatedtech.musictheorymaster.ui.screens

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
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Piano
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import au.curatedtech.musictheorymaster.model.ChordScaleAnalyzer
import au.curatedtech.musictheorymaster.model.MusicTheoryCatalog
import au.curatedtech.musictheorymaster.ui.components.CadenceCard
import au.curatedtech.musictheorymaster.ui.components.CadenceTagChip
import au.curatedtech.musictheorymaster.ui.components.rememberCadenceHaptics
import au.curatedtech.musictheorymaster.ui.theme.CadenceAmberGold
import au.curatedtech.musictheorymaster.ui.theme.CadenceCardBorder
import au.curatedtech.musictheorymaster.ui.theme.CadenceElectricViolet
import au.curatedtech.musictheorymaster.ui.theme.CadenceEmerald
import au.curatedtech.musictheorymaster.ui.theme.CadenceOnPrimary
import au.curatedtech.musictheorymaster.ui.theme.CadenceOnSurface
import au.curatedtech.musictheorymaster.ui.theme.CadenceOnSurfaceVariant
import au.curatedtech.musictheorymaster.ui.theme.CadenceOutline
import au.curatedtech.musictheorymaster.ui.theme.CadencePrimary
import au.curatedtech.musictheorymaster.ui.theme.CadenceSecondary
import au.curatedtech.musictheorymaster.ui.theme.CadenceSurfaceFloating
import au.curatedtech.musictheorymaster.ui.theme.CadenceSurfaceRecessed

@Composable
fun ChordIdentifierCard(
    onPlayChord: (List<Int>) -> Unit,
    onPlayNote: (Int) -> Unit,
    onPlayScaleFormula: (List<Int>) -> Unit,
    externalMidiNoteId: String? = null,
    externalMidiNonce: Int = 0,
    modifier: Modifier = Modifier,
) {
    val haptics = rememberCadenceHaptics()
    var selectedMidis by remember { mutableStateOf(listOf(60, 64, 67)) }
    var preferFlats by remember { mutableStateOf(false) }

    LaunchedEffect(externalMidiNonce) {
        if (externalMidiNonce > 0 && externalMidiNoteId != null) {
            val midi = MusicTheoryCatalog.midiForNoteId(externalMidiNoteId)
                .coerceIn(ChordScaleAnalyzer.MIN_MIDI, ChordScaleAnalyzer.MAX_MIDI)
            selectedMidis = if (midi in selectedMidis) {
                selectedMidis
            } else {
                (selectedMidis + midi).distinct().takeLast(ChordScaleAnalyzer.MAX_NOTES).sorted()
            }
        }
    }

    val analysis = remember(selectedMidis, preferFlats) {
        ChordScaleAnalyzer.analyze(selectedMidis, preferFlats = preferFlats)
    }

    CadenceCard(modifier = modifier) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Icon(
                    imageVector = Icons.Filled.Piano,
                    contentDescription = null,
                    tint = CadenceSecondary,
                    modifier = Modifier.size(16.dp),
                )
                Column {
                    Text(
                        text = "Reverse Chord & Scale Identifier",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = CadenceOnSurface,
                    )
                    Text(
                        text = "Tap 2–6 notes (or USB MIDI) to detect chord & scales",
                        style = MaterialTheme.typography.bodySmall,
                        color = CadenceOnSurfaceVariant,
                    )
                }
            }
            Spacer(modifier = Modifier.width(6.dp))
            CadenceTagChip(
                text = if (preferFlats) "Flats ♭" else "Sharps ♯",
                accent = CadenceAmberGold,
                modifier = Modifier.clickable {
                    haptics.keyTap()
                    preferFlats = !preferFlats
                },
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Detected chord banner
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(CadenceSurfaceRecessed)
                .border(1.dp, CadenceCardBorder, RoundedCornerShape(12.dp))
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            val chord = analysis.primaryChord
            if (chord != null) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = chord.displayName,
                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold),
                        color = CadencePrimary,
                    )
                    CadenceTagChip(text = chord.qualityLabel, accent = CadenceSecondary)
                }
                if (analysis.alternateChords.isNotEmpty()) {
                    Text(
                        text = "Also: ${analysis.alternateChords.joinToString("  •  ") { it.displayName }}",
                        style = MaterialTheme.typography.labelSmall,
                        color = CadenceOnSurfaceVariant,
                    )
                }
            } else {
                Text(
                    text = if (selectedMidis.size == 1) {
                        "Single Note: ${analysis.selectedNoteLabels.first()}"
                    } else {
                        "Tap 2–6 keys below to identify"
                    },
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = CadenceOnSurfaceVariant,
                )
            }
            Text(
                text = if (analysis.selectedNoteLabels.isEmpty()) {
                    "Active notes: none"
                } else {
                    "Notes (${selectedMidis.size}/${ChordScaleAnalyzer.MAX_NOTES}): ${analysis.selectedNoteLabels.joinToString("  ")}"
                },
                style = MaterialTheme.typography.labelSmall,
                color = CadenceOutline,
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Multi-select chromatic selector strip (C4..F5)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            for (midi in 60..77) {
                val active = midi in selectedMidis
                val pc = midi % 12
                val isBlack = pc in setOf(1, 3, 6, 8, 10)
                val label = ChordScaleAnalyzer.noteLabelForMidi(midi, preferFlats)
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(9.dp))
                        .background(
                            when {
                                active -> CadenceElectricViolet.copy(alpha = 0.28f)
                                isBlack -> CadenceSurfaceRecessed
                                else -> CadenceSurfaceFloating
                            },
                        )
                        .border(
                            width = if (active) 1.5.dp else 1.dp,
                            color = if (active) CadencePrimary else CadenceCardBorder,
                            shape = RoundedCornerShape(9.dp),
                        )
                        .semantics { contentDescription = "Analyzer key $label" }
                        .clickable {
                            haptics.keyTap()
                            onPlayNote(midi)
                            selectedMidis = if (active) {
                                selectedMidis.filterNot { it == midi }
                            } else if (selectedMidis.size < ChordScaleAnalyzer.MAX_NOTES) {
                                (selectedMidis + midi).sorted()
                            } else {
                                (selectedMidis.drop(1) + midi).sorted()
                            }
                        }
                        .padding(horizontal = 10.dp, vertical = 9.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 11.sp,
                            fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                        ),
                        color = if (active) CadencePrimary else CadenceOnSurfaceVariant,
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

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
                        selectedMidis = emptyList()
                    }
                    .padding(horizontal = 12.dp, vertical = 9.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Icon(Icons.Filled.Clear, contentDescription = null, modifier = Modifier.size(14.dp), tint = CadenceOnSurfaceVariant)
                    Text("Clear", style = MaterialTheme.typography.labelSmall, color = CadenceOnSurfaceVariant)
                }
            }
            Button(
                onClick = {
                    haptics.keyTap()
                    if (selectedMidis.isNotEmpty()) onPlayChord(selectedMidis)
                },
                enabled = selectedMidis.isNotEmpty(),
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = CadencePrimary,
                    contentColor = CadenceOnPrimary,
                ),
            ) {
                Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Hear Notes", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
            }
        }

        if (analysis.matchingScales.isNotEmpty()) {
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "MATCHING SCALES (TAP TO AUDITION)",
                style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.6.sp),
                color = CadenceOutline,
            )
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                analysis.matchingScales.forEach { scale ->
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(CadenceEmerald.copy(alpha = 0.14f))
                            .border(1.dp, CadenceEmerald.copy(alpha = 0.4f), CircleShape)
                            .clickable {
                                haptics.keyTap()
                                onPlayScaleFormula(scale.intervalsFromRoot)
                            }
                            .padding(horizontal = 10.dp, vertical = 5.dp),
                    ) {
                        Text(
                            text = scale.displayName,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = CadenceEmerald,
                        )
                    }
                }
            }
        }
    }
}
