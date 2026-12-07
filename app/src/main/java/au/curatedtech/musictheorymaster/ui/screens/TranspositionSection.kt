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
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import au.curatedtech.musictheorymaster.data.WeakSpotCategory
import au.curatedtech.musictheorymaster.model.ChordScaleAnalyzer
import au.curatedtech.musictheorymaster.model.StaffClefMode
import au.curatedtech.musictheorymaster.model.TransposingInstrument
import au.curatedtech.musictheorymaster.model.TranspositionDirection
import au.curatedtech.musictheorymaster.model.TranspositionEngine
import au.curatedtech.musictheorymaster.ui.components.CadenceCard
import au.curatedtech.musictheorymaster.ui.components.CadenceTagChip
import au.curatedtech.musictheorymaster.ui.components.KeySignatureStaveCanvas
import au.curatedtech.musictheorymaster.ui.components.SegmentedStepBar
import au.curatedtech.musictheorymaster.ui.components.SingleNoteStaveCanvas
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

private enum class TransposerTab(val label: String) {
    Converter("Transposer"),
    Quiz("Exam Drill (8Q)"),
    Atlas("Instrument Atlas"),
    ScoreReading("C-Clef Score"),
    Orchestration("Orchestration"),
    StringLab("String Lab"),
}

@Composable
fun TranspositionSection(
    modifier: Modifier = Modifier,
    onPlayAudioSequence: (List<List<Int>>, Int) -> Unit = { _, _ -> },
    onPlaySuccessChime: () -> Unit = {},
    onPlayErrorTone: () -> Unit = {},
    onRecordXpBonus: (Int) -> Unit = {},
    onRecordWeakSpotOutcome: (String, WeakSpotCategory, String, Boolean) -> Unit = { _, _, _, _ -> },
    initialSubTabIndex: Int? = null,
    initialSubTabNonce: Int = 0,
) {
    val haptics = rememberCadenceHaptics()
    var activeTab by remember { mutableStateOf(TransposerTab.Converter) }
    androidx.compose.runtime.LaunchedEffect(initialSubTabIndex, initialSubTabNonce) {
        val idx = initialSubTabIndex ?: return@LaunchedEffect
        TransposerTab.entries.getOrNull(idx)?.let { activeTab = it }
    }
    var instrument by remember { mutableStateOf(TransposingInstrument.BbInstrument) }
    var direction by remember { mutableStateOf(TranspositionDirection.ConcertToWritten) }
    var keySpecId by remember { mutableStateOf("0") }
    var sourceMidi by remember { mutableIntStateOf(60) }
    var customShift by remember { mutableIntStateOf(2) }

    var drillSeed by remember { mutableIntStateOf(0) }
    val drillDeck = remember(drillSeed) {
        TranspositionEngine.buildTranspositionDrillDeck(count = 8, seed = drillSeed)
    }
    var questionIdx by remember(drillSeed) { mutableIntStateOf(0) }
    var selectedChoice by remember(drillSeed, questionIdx) { mutableStateOf<String?>(null) }
    var verified by remember(drillSeed, questionIdx) { mutableStateOf<Boolean?>(null) }
    var quizScore by remember(drillSeed) { mutableIntStateOf(0) }
    var quizDone by remember(drillSeed) { mutableStateOf(false) }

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
                        text = "CONCERT ↔ INSTRUMENT TRANSPOSER",
                        style = MaterialTheme.typography.labelSmall.copy(
                            letterSpacing = 0.8.sp,
                            fontWeight = FontWeight.Bold,
                        ),
                        color = CadenceSecondary,
                    )
                    Text(
                        text = "Key Signatures & Written Pitches",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = CadenceOnSurface,
                    )
                }
                CadenceTagChip(text = instrument.shortLabel, accent = CadenceAmberGold)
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
                TransposerTab.entries.chunked(2).forEach { rowTabs ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        rowTabs.forEach { tab ->
                            val selected = activeTab == tab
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
                                        activeTab = tab
                                    }
                                    .padding(horizontal = 4.dp, vertical = 8.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = tab.label,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.Bold,
                                    ),
                                    color = if (selected) CadencePrimary else CadenceOnSurfaceVariant,
                                    maxLines = 1,
                                    softWrap = false,
                                )
                            }
                        }
                    }
                }
            }
        }

        if (activeTab == TransposerTab.StringLab) {
            StringAcousticsSection(
                onPlayAudioSequence = onPlayAudioSequence,
                onPlaySuccessChime = onPlaySuccessChime,
                onPlayErrorTone = onPlayErrorTone,
                onRecordXpBonus = onRecordXpBonus,
            )
        } else if (activeTab == TransposerTab.Orchestration) {
            OrchestrationVoicingSection(
                onPlayAudioSequence = onPlayAudioSequence,
                onPlaySuccessChime = onPlaySuccessChime,
                onPlayErrorTone = onPlayErrorTone,
                onRecordXpBonus = onRecordXpBonus,
            )
        } else if (activeTab == TransposerTab.ScoreReading) {
            OrchestralScoreReadingSection(
                onPlayAudioSequence = onPlayAudioSequence,
                onPlaySuccessChime = onPlaySuccessChime,
                onPlayErrorTone = onPlayErrorTone,
                onRecordXpBonus = onRecordXpBonus,
            )
        } else if (activeTab == TransposerTab.Atlas) {
            InstrumentAtlasSection(
                onPlaySequence = onPlayAudioSequence,
                onPlaySuccessChime = onPlaySuccessChime,
                onPlayErrorTone = onPlayErrorTone,
                onRecordXpBonus = onRecordXpBonus,
            )
        } else if (activeTab == TransposerTab.Converter) {
            val result = TranspositionEngine.transposeNote(
                sourceMidi = sourceMidi,
                instrument = instrument,
                direction = direction,
                sourceKeySpecId = keySpecId,
                customSemitoneDelta = customShift,
            )

            CadenceCard {
                Text(
                    text = "INSTRUMENT & DIRECTION",
                    style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.6.sp),
                    color = CadenceOnSurfaceVariant,
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    TransposingInstrument.entries.forEach { inst ->
                        val selected = instrument == inst
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(if (selected) CadenceElectricViolet.copy(alpha = 0.22f) else CadenceSurfaceFloating)
                                .border(1.dp, if (selected) CadencePrimary else CadenceCardBorder, CircleShape)
                                .clickable {
                                    haptics.keyTap()
                                    instrument = inst
                                }
                                .padding(horizontal = 11.dp, vertical = 6.dp),
                        ) {
                            Text(
                                text = inst.label,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = if (selected) CadencePrimary else CadenceOnSurfaceVariant,
                                maxLines = 1,
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    TranspositionDirection.entries.forEach { dir ->
                        val selected = direction == dir
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(9.dp))
                                .background(if (selected) CadenceSecondary.copy(alpha = 0.2f) else CadenceSurfaceFloating)
                                .border(1.dp, if (selected) CadenceSecondary else CadenceCardBorder, RoundedCornerShape(9.dp))
                                .clickable {
                                    haptics.keyTap()
                                    direction = dir
                                }
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = dir.label,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = if (selected) CadenceSecondary else CadenceOnSurfaceVariant,
                            )
                        }
                    }
                }

                if (instrument.useCustomOffset) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "Custom Shift: ${if (customShift >= 0) "+" else ""}$customShift semitones",
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                            color = CadenceAmberGold,
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(CadenceSurfaceFloating)
                                    .border(1.dp, CadenceCardBorder, RoundedCornerShape(8.dp))
                                    .clickable { customShift = (customShift - 1).coerceIn(-12, 12) }
                                    .padding(horizontal = 12.dp, vertical = 5.dp),
                            ) {
                                Text("−1", color = CadenceOnSurface, style = MaterialTheme.typography.labelSmall)
                            }
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(CadenceSurfaceFloating)
                                    .border(1.dp, CadenceCardBorder, RoundedCornerShape(8.dp))
                                    .clickable { customShift = (customShift + 1).coerceIn(-12, 12) }
                                    .padding(horizontal = 12.dp, vertical = 5.dp),
                            ) {
                                Text("+1", color = CadenceOnSurface, style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "SOURCE KEY & NOTE",
                    style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.6.sp),
                    color = CadenceOnSurfaceVariant,
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    listOf("0" to "C Maj", "1s" to "G Maj", "2s" to "D Maj", "1f" to "F Maj", "2f" to "B♭ Maj", "3f" to "E♭ Maj").forEach { (id, lbl) ->
                        val selected = keySpecId == id
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (selected) CadenceAmberGold.copy(alpha = 0.2f) else CadenceSurfaceRecessed)
                                .border(1.dp, if (selected) CadenceAmberGold else CadenceCardBorder, RoundedCornerShape(8.dp))
                                .clickable {
                                    haptics.keyTap()
                                    keySpecId = id
                                }
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                        ) {
                            Text(
                                text = lbl,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = if (selected) CadenceAmberGold else CadenceOnSurfaceVariant,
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
                    (60..72).forEach { midi ->
                        val selected = sourceMidi == midi
                        val lbl = ChordScaleAnalyzer.noteLabelForMidi(midi, result.sourceKeySpec.accidentalKind.name == "Flat")
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (selected) CadenceSecondary.copy(alpha = 0.22f) else CadenceSurfaceFloating)
                                .border(1.dp, if (selected) CadenceSecondary else CadenceCardBorder, RoundedCornerShape(8.dp))
                                .clickable {
                                    haptics.keyTap()
                                    sourceMidi = midi
                                    onPlayAudioSequence(listOf(listOf(midi)), 420)
                                }
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                        ) {
                            Text(
                                text = lbl,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = if (selected) CadenceSecondary else CadenceOnSurfaceVariant,
                            )
                        }
                    }
                }
            }

            // Result card with staff & key signature comparison
            CadenceCard(borderColor = CadenceSecondary.copy(alpha = 0.45f)) {
                Text(
                    text = "${result.sourceLabel} (${result.sourceKeySpec.majorName})  →  ${result.targetLabel} (${result.targetKeySpec.majorName})",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                    color = CadenceEmerald,
                )
                Text(
                    text = "${result.intervalRule} • ${instrument.ruleSummary}",
                    style = MaterialTheme.typography.bodySmall,
                    color = CadenceOnSurfaceVariant,
                )
                Spacer(modifier = Modifier.height(10.dp))
                SingleNoteStaveCanvas(
                    targetNoteId = result.targetCanonicalNoteId,
                    feedbackCorrect = true,
                    clefMode = StaffClefMode.Treble,
                )
                Spacer(modifier = Modifier.height(10.dp))
                KeySignatureStaveCanvas(
                    spec = result.targetKeySpec,
                    clefMode = StaffClefMode.Treble,
                    revealed = true,
                    feedbackCorrect = true,
                )
                Spacer(modifier = Modifier.height(10.dp))
                Button(
                    onClick = {
                        haptics.keyTap()
                        onPlayAudioSequence(
                            listOf(listOf(result.sourceMidi), listOf(result.targetMidi)),
                            520,
                        )
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CadencePrimary,
                        contentColor = CadenceOnPrimary,
                    ),
                ) {
                    Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Hear Source → Transposed", fontWeight = FontWeight.Bold)
                }
            }
        } else if (quizDone) {
            val pct = ((quizScore * 100) / drillDeck.size.coerceAtLeast(1)).coerceIn(0, 100)
            CadenceCard(borderColor = CadenceEmerald.copy(alpha = 0.55f)) {
                Text(
                    text = "TRANSPOSITION DRILL COMPLETE",
                    style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.8.sp, fontWeight = FontWeight.Bold),
                    color = CadenceEmerald,
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "$quizScore / ${drillDeck.size} Correct ($pct%)",
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                    color = CadenceOnSurface,
                )
                Spacer(modifier = Modifier.height(10.dp))
                Button(
                    onClick = {
                        haptics.keyTap()
                        drillSeed += 1
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CadencePrimary,
                        contentColor = CadenceOnPrimary,
                    ),
                ) {
                    Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("New Transposition Set", fontWeight = FontWeight.Bold)
                }
            }
        } else {
            val q = drillDeck[questionIdx.coerceIn(0, drillDeck.lastIndex)]
            SegmentedStepBar(
                totalSteps = drillDeck.size,
                completedCount = questionIdx + if (verified != null) 1 else 0,
                activeIndex = questionIdx,
            )
            CadenceCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    CadenceTagChip(text = "${q.instrument.label} • ${q.direction.label}", accent = CadenceSecondary)
                    Text(
                        text = "Q${questionIdx + 1}/${drillDeck.size}",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = CadenceOnSurfaceVariant,
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = if (q.direction == TranspositionDirection.ConcertToWritten) {
                        "Concert pitch ${q.sourceLabel} is shown below. What written pitch does ${q.instrument.label} read?"
                    } else {
                        "${q.instrument.label} reads written pitch ${q.sourceLabel}. What concert pitch sounds?"
                    },
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = CadenceOnSurface,
                )
                Spacer(modifier = Modifier.height(10.dp))
                SingleNoteStaveCanvas(
                    targetNoteId = q.sourceNoteId,
                    feedbackCorrect = verified,
                    clefMode = StaffClefMode.Treble,
                )
                Spacer(modifier = Modifier.height(10.dp))
                q.choices.forEach { choice ->
                    val isSelected = selectedChoice == choice
                    val isRight = choice == q.correctChoice
                    val borderCol = when {
                        verified != null && isRight -> CadenceEmerald
                        verified != null && isSelected && !isRight -> CadenceErrorVivid
                        isSelected -> CadencePrimary
                        else -> CadenceCardBorder
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(CadenceSurfaceFloating)
                            .border(1.dp, borderCol, RoundedCornerShape(10.dp))
                            .clickable(enabled = verified == null) {
                                haptics.keyTap()
                                selectedChoice = choice
                                val ok = isRight
                                verified = ok
                                if (ok) {
                                    quizScore += 1
                                    onPlaySuccessChime()
                                    onRecordXpBonus(8)
                                } else {
                                    onPlayErrorTone()
                                }
                                onRecordWeakSpotOutcome(
                                    "transpose_${q.instrument.id}_${q.sourceNoteId}",
                                    WeakSpotCategory.Note,
                                    "${q.instrument.shortLabel} ${q.sourceLabel}",
                                    ok,
                                )
                            }
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = choice,
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                            color = CadenceOnSurface,
                            modifier = Modifier.weight(1f),
                        )
                        if (verified != null && isRight) {
                            Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = CadenceEmerald, modifier = Modifier.size(16.dp))
                        }
                    }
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
                            if (questionIdx < drillDeck.lastIndex) {
                                questionIdx += 1
                            } else {
                                quizDone = true
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = CadencePrimary,
                            contentColor = CadenceOnPrimary,
                        ),
                    ) {
                        Text(
                            text = if (questionIdx < drillDeck.lastIndex) "Next Question" else "Finish Drill",
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF0C0F17)
@Composable
fun TranspositionSectionPreview() {
    MusicTheoryMasterTheme {
        TranspositionSection()
    }
}
