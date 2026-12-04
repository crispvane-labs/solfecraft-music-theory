package au.curatedtech.musictheorymaster.ui.screens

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
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.PlayArrow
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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import au.curatedtech.musictheorymaster.data.WeakSpotCategory
import au.curatedtech.musictheorymaster.model.AdvancedEarLabCatalog
import au.curatedtech.musictheorymaster.model.AdvancedEarSubMode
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
import au.curatedtech.musictheorymaster.ui.theme.CadencePrimary
import au.curatedtech.musictheorymaster.ui.theme.CadenceSecondary
import au.curatedtech.musictheorymaster.ui.theme.CadenceSurfaceFloating
import au.curatedtech.musictheorymaster.ui.theme.CadenceSurfaceRecessed
import au.curatedtech.musictheorymaster.ui.theme.MusicTheoryMasterTheme

@Composable
fun AdvancedEarSection(
    onAuditionChord: (List<Int>, Boolean) -> Unit = { _, _ -> },
    onPlaySequence: (List<List<Int>>, Int) -> Unit = { _, _ -> },
    onPlayFrequencies: (List<Double>, Boolean) -> Unit = { _, _ -> },
    onPlaySuccessChime: () -> Unit = {},
    onPlayErrorTone: () -> Unit = {},
    onRecordXpBonus: (Int) -> Unit = {},
    onRecordWeakSpotOutcome: (String, String, String, Boolean) -> Unit = { _, _, _, _ -> },
    modifier: Modifier = Modifier,
) {
    val haptics = rememberCadenceHaptics()
    var subMode by remember { mutableStateOf(AdvancedEarSubMode.ColorChords) }
    var colorIdx by remember { mutableIntStateOf(0) }
    var compoundIdx by remember { mutableIntStateOf(0) }
    var bassIdx by remember { mutableIntStateOf(0) }
    var selectedChoice by remember(subMode, colorIdx, compoundIdx, bassIdx) { mutableStateOf<String?>(null) }
    var verified by remember(subMode, colorIdx, compoundIdx, bassIdx) { mutableStateOf<Boolean?>(null) }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // Sub-mode switcher: Color Chords | 9th-13th Int. / 2-Voice Bass | 2-Voice Motion
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(CadenceSurfaceRecessed)
                .border(1.dp, CadenceCardBorder, RoundedCornerShape(10.dp))
                .padding(3.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            AdvancedEarSubMode.entries.chunked(2).forEach { rowModes ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    rowModes.forEach { mode ->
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
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = mode.label,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = if (selected) CadencePrimary else CadenceOnSurfaceVariant,
                                maxLines = 1,
                            )
                        }
                    }
                }
            }
        }

        when (subMode) {
            AdvancedEarSubMode.ColorChords -> {
                val deck = AdvancedEarLabCatalog.colorChordDeck
                val q = deck[colorIdx % deck.size]
                SegmentedStepBar(
                    totalSteps = deck.size,
                    completedCount = (colorIdx % deck.size) + if (verified != null) 1 else 0,
                    activeIndex = colorIdx % deck.size,
                )
                CadenceCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "Extended & Color Chords",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = CadenceOnSurface,
                        )
                        CadenceTagChip(text = "Root ${q.rootLabel} (${q.chordMidi.size}v)", accent = CadenceSecondary)
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Listen closely for suspended 2nds/4ths, 9ths, half-diminished, or symmetrical chords.",
                        style = MaterialTheme.typography.bodySmall,
                        color = CadenceOnSurfaceVariant,
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = {
                                haptics.keyTap()
                                onAuditionChord(q.chordMidi, false)
                            },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = CadencePrimary, contentColor = CadenceOnPrimary),
                        ) {
                            Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Block Chord", fontWeight = FontWeight.Bold)
                        }
                        OutlinedButton(
                            onClick = {
                                haptics.keyTap()
                                onAuditionChord(q.chordMidi, true)
                            },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp),
                        ) {
                            Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp), tint = CadenceSecondary)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Arpeggiate", color = CadenceSecondary, fontWeight = FontWeight.Bold)
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    q.choices.forEach { option ->
                        val isRight = option == q.targetQuality
                        val isPicked = selectedChoice == option.id
                        AdvancedChoiceRow(
                            label = option.label,
                            sublabel = "${q.rootLabel}${option.symbolSuffix}",
                            isPicked = isPicked,
                            isRight = isRight,
                            verified = verified,
                            onClick = {
                                haptics.keyTap()
                                selectedChoice = option.id
                                val ok = isRight
                                verified = ok
                                if (ok) {
                                    onPlaySuccessChime()
                                    onRecordXpBonus(12)
                                } else {
                                    onPlayErrorTone()
                                }
                                onRecordWeakSpotOutcome(
                                    "color_${q.targetQuality.id}",
                                    WeakSpotCategory.Chord.id,
                                    q.targetQuality.label,
                                    ok,
                                )
                            },
                        )
                    }
                    if (verified != null) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "${q.rootLabel}${q.targetQuality.symbolSuffix} (${q.targetQuality.formula}): ${q.targetQuality.description}",
                            style = MaterialTheme.typography.bodySmall,
                            color = if (verified == true) CadenceEmerald else CadenceAmberGold,
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Button(
                            onClick = {
                                haptics.keyTap()
                                colorIdx = (colorIdx + 1) % deck.size
                            },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = CadencePrimary, contentColor = CadenceOnPrimary),
                        ) {
                            Text("Next Color Chord", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            AdvancedEarSubMode.CompoundIntervals -> {
                val deck = AdvancedEarLabCatalog.compoundIntervalDeck
                val q = deck[compoundIdx % deck.size]
                SegmentedStepBar(
                    totalSteps = deck.size,
                    completedCount = (compoundIdx % deck.size) + if (verified != null) 1 else 0,
                    activeIndex = compoundIdx % deck.size,
                )
                CadenceCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "Compound Intervals (9th–13th)",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = CadenceOnSurface,
                        )
                        CadenceTagChip(text = "> 1 Octave", accent = CadenceAmberGold)
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Hear spans wider than an octave: reduce mentally by 12 semitones to identify color.",
                        style = MaterialTheme.typography.bodySmall,
                        color = CadenceOnSurfaceVariant,
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = {
                                haptics.keyTap()
                                onPlaySequence(q.melodicSequenceMidi, 520)
                            },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = CadencePrimary, contentColor = CadenceOnPrimary),
                        ) {
                            Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Melodic Span", fontWeight = FontWeight.Bold)
                        }
                        OutlinedButton(
                            onClick = {
                                haptics.keyTap()
                                onAuditionChord(q.harmonicChordMidi, false)
                            },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp),
                        ) {
                            Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp), tint = CadenceSecondary)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Harmonic Dyad", color = CadenceSecondary, fontWeight = FontWeight.Bold)
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    q.choices.forEach { spec ->
                        val isRight = spec == q.targetSpec
                        val isPicked = selectedChoice == spec.id
                        AdvancedChoiceRow(
                            label = spec.label,
                            sublabel = "${spec.semitones} semitones",
                            isPicked = isPicked,
                            isRight = isRight,
                            verified = verified,
                            onClick = {
                                haptics.keyTap()
                                selectedChoice = spec.id
                                val ok = isRight
                                verified = ok
                                if (ok) {
                                    onPlaySuccessChime()
                                    onRecordXpBonus(12)
                                } else {
                                    onPlayErrorTone()
                                }
                                onRecordWeakSpotOutcome(
                                    "compound_${q.targetSpec.id}",
                                    WeakSpotCategory.Interval.id,
                                    q.targetSpec.label,
                                    ok,
                                )
                            },
                        )
                    }
                    if (verified != null) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "${q.targetSpec.label} (${q.targetSpec.semitones} st): ${q.targetSpec.simpleEquivalent}.",
                            style = MaterialTheme.typography.bodySmall,
                            color = if (verified == true) CadenceEmerald else CadenceAmberGold,
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Button(
                            onClick = {
                                haptics.keyTap()
                                compoundIdx = (compoundIdx + 1) % deck.size
                            },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = CadencePrimary, contentColor = CadenceOnPrimary),
                        ) {
                            Text("Next Compound Interval", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            AdvancedEarSubMode.TwoVoiceBass -> {
                val deck = AdvancedEarLabCatalog.twoVoiceBassDeck
                val q = deck[bassIdx % deck.size]
                SegmentedStepBar(
                    totalSteps = deck.size,
                    completedCount = (bassIdx % deck.size) + if (verified != null) 1 else 0,
                    activeIndex = bassIdx % deck.size,
                )
                CadenceCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "2-Voice Bass Line Dictation",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = CadenceOnSurface,
                        )
                        CadenceTagChip(text = q.keyLabel, accent = CadenceSecondary)
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Track the lower bass voice beneath the soprano melody. Isolate the bass anytime if stuck.",
                        style = MaterialTheme.typography.bodySmall,
                        color = CadenceOnSurfaceVariant,
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = {
                                haptics.keyTap()
                                onPlaySequence(q.combinedTwoVoiceChords, 520)
                            },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = CadencePrimary, contentColor = CadenceOnPrimary),
                        ) {
                            Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("2-Voice Audio", fontWeight = FontWeight.Bold)
                        }
                        OutlinedButton(
                            onClick = {
                                haptics.keyTap()
                                onPlaySequence(q.isolatedBassSequence, 500)
                            },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp),
                        ) {
                            Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp), tint = CadenceAmberGold)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Isolate Bass", color = CadenceAmberGold, fontWeight = FontWeight.Bold)
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    q.choices.forEach { choiceText ->
                        val isRight = choiceText == q.bassAnswerLabel
                        val isPicked = selectedChoice == choiceText
                        AdvancedChoiceRow(
                            label = choiceText,
                            sublabel = null,
                            isPicked = isPicked,
                            isRight = isRight,
                            verified = verified,
                            onClick = {
                                haptics.keyTap()
                                selectedChoice = choiceText
                                val ok = isRight
                                verified = ok
                                if (ok) {
                                    onPlaySuccessChime()
                                    onRecordXpBonus(14)
                                } else {
                                    onPlayErrorTone()
                                }
                                onRecordWeakSpotOutcome(
                                    "cadence_${q.id}",
                                    WeakSpotCategory.Cadence.id,
                                    q.romanLabel,
                                    ok,
                                )
                            },
                        )
                    }
                    if (verified != null) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = q.explanation,
                            style = MaterialTheme.typography.bodySmall,
                            color = if (verified == true) CadenceEmerald else CadenceAmberGold,
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Button(
                            onClick = {
                                haptics.keyTap()
                                bassIdx = (bassIdx + 1) % deck.size
                            },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = CadencePrimary, contentColor = CadenceOnPrimary),
                        ) {
                            Text("Next Bass Progression", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
            AdvancedEarSubMode.TwoVoiceMotion -> {
                ContrapuntalMotionEarSection(
                    onPlaySequence = onPlaySequence,
                    onPlaySuccessChime = onPlaySuccessChime,
                    onPlayErrorTone = onPlayErrorTone,
                    onRecordXpBonus = onRecordXpBonus,
                    onRecordWeakSpotOutcome = onRecordWeakSpotOutcome,
                )
            }
            AdvancedEarSubMode.ChromaticIntonation -> {
                ChromaticIntonationEarSection(
                    onPlaySequence = onPlaySequence,
                    onPlayFrequencies = onPlayFrequencies,
                    onPlaySuccessChime = onPlaySuccessChime,
                    onPlayErrorTone = onPlayErrorTone,
                    onRecordXpBonus = onRecordXpBonus,
                    onRecordWeakSpotOutcome = onRecordWeakSpotOutcome,
                )
            }
            AdvancedEarSubMode.VoicingDensity -> {
                VoicingDensityEarSection(
                    onAuditionChord = onAuditionChord,
                    onPlaySuccessChime = onPlaySuccessChime,
                    onPlayErrorTone = onPlayErrorTone,
                    onRecordXpBonus = onRecordXpBonus,
                    onRecordWeakSpotOutcome = onRecordWeakSpotOutcome,
                )
            }
            AdvancedEarSubMode.TensionColorEar -> {
                TensionColorEarSection(
                    onAuditionChord = onAuditionChord,
                    onPlaySequence = onPlaySequence,
                    onPlaySuccessChime = onPlaySuccessChime,
                    onPlayErrorTone = onPlayErrorTone,
                    onRecordXpBonus = onRecordXpBonus,
                    onRecordWeakSpotOutcome = onRecordWeakSpotOutcome,
                )
            }
        }
    }
}

@Composable
private fun AdvancedChoiceRow(
    label: String,
    sublabel: String?,
    isPicked: Boolean,
    isRight: Boolean,
    verified: Boolean?,
    onClick: () -> Unit,
) {
    val borderCol = when {
        verified != null && isRight -> CadenceEmerald
        verified != null && isPicked && !isRight -> CadenceErrorVivid
        isPicked -> CadencePrimary
        else -> CadenceCardBorder
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(CadenceSurfaceFloating)
            .border(1.dp, borderCol, RoundedCornerShape(10.dp))
            .clickable(enabled = verified == null, onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                color = CadenceOnSurface,
            )
            if (sublabel != null) {
                Text(
                    text = sublabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = CadenceOnSurfaceVariant,
                )
            }
        }
        if (verified != null && isRight) {
            Icon(Icons.Filled.CheckCircle, contentDescription = "Correct", tint = CadenceEmerald, modifier = Modifier.size(16.dp))
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF0C0F17)
@Composable
fun AdvancedEarSectionPreview() {
    MusicTheoryMasterTheme {
        AdvancedEarSection()
    }
}
