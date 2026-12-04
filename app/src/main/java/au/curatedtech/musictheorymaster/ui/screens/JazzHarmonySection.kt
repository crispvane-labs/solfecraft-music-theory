package au.curatedtech.musictheorymaster.ui.screens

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
import androidx.compose.material.icons.automirrored.filled.VolumeUp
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import au.curatedtech.musictheorymaster.model.JazzHarmonyEngine
import au.curatedtech.musictheorymaster.model.JazzKeyCenter
import au.curatedtech.musictheorymaster.model.JazzProgressionStyle
import au.curatedtech.musictheorymaster.model.JazzVoicingDensity
import au.curatedtech.musictheorymaster.model.SatbVoiceLeadingEngine
import au.curatedtech.musictheorymaster.ui.components.CadenceCard
import au.curatedtech.musictheorymaster.ui.components.CadenceTagChip
import au.curatedtech.musictheorymaster.ui.components.MiniVoicingKeybed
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
fun JazzHarmonySection(
    onAuditionChord: (List<Int>, Boolean) -> Unit = { _, _ -> },
    onPlaySequence: (List<List<Int>>, Int) -> Unit = { _, _ -> },
    onPlaySuccessChime: () -> Unit = {},
    onPlayErrorTone: () -> Unit = {},
    onRecordXpBonus: (Int) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val haptics = rememberCadenceHaptics()
    var selectedKey by remember { mutableStateOf(JazzKeyCenter.C) }
    var selectedStyle by remember { mutableStateOf(JazzProgressionStyle.StandardTwoFiveOne) }
    var selectedDensity by remember { mutableStateOf(JazzVoicingDensity.Shell37) }
    var selectedStepIdx by remember(selectedKey, selectedStyle) { mutableIntStateOf(0) }

    val steps = remember(selectedKey, selectedStyle) {
        JazzHarmonyEngine.buildProgression(selectedKey, selectedStyle)
    }
    val activeStep = steps[selectedStepIdx.coerceIn(0, steps.lastIndex)]
    val activeMidis = remember(activeStep, selectedDensity) {
        activeStep.midisFor(selectedDensity)
    }

    var quizIdx by remember { mutableIntStateOf(0) }
    val question = JazzHarmonyEngine.quizQuestions[quizIdx.coerceIn(0, JazzHarmonyEngine.quizQuestions.lastIndex)]
    var selectedAnswer by remember(quizIdx) { mutableStateOf<Int?>(null) }
    var jazzSubMode by remember { mutableIntStateOf(0) }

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
            val modeRows = listOf(
                listOf(0 to "Voicings & Subs", 1 to "Chord-Scale Lab"),
                listOf(2 to "Walking Bass", 3 to "Polychords"),
                listOf(4 to "Rootless Comping", 5 to "Drop-2 / Block"),
            )
            modeRows.forEach { rowItems ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    rowItems.forEach { (idx, label) ->
                        val selected = jazzSubMode == idx
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (selected) CadenceSelectedTint else CadenceSurfaceRecessed)
                                .border(
                                    1.dp,
                                    if (selected) CadencePrimary.copy(alpha = 0.55f) else CadenceSurfaceRecessed,
                                    RoundedCornerShape(8.dp),
                                )
                                .clickable {
                                    haptics.keyTap()
                                    jazzSubMode = idx
                                }
                                .padding(horizontal = 4.dp, vertical = 8.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = label,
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

        if (jazzSubMode == 1) {
            JazzChordScaleSection(
                onPlaySequence = onPlaySequence,
                onAuditionChord = onAuditionChord,
                onRecordXpBonus = onRecordXpBonus,
            )
            return@Column
        }

        if (jazzSubMode == 2) {
            WalkingBassSection(
                onPlaySequence = onPlaySequence,
                onPlaySuccessChime = onPlaySuccessChime,
                onPlayErrorTone = onPlayErrorTone,
                onRecordXpBonus = onRecordXpBonus,
            )
            return@Column
        }

        if (jazzSubMode == 3) {
            PolychordVoicingSection(
                onAuditionChord = onAuditionChord,
                onPlaySequence = onPlaySequence,
                onPlaySuccessChime = onPlaySuccessChime,
                onPlayErrorTone = onPlayErrorTone,
                onRecordXpBonus = onRecordXpBonus,
            )
            return@Column
        }

        if (jazzSubMode == 4) {
            RootlessCompingSection(
                onAuditionChord = onAuditionChord,
                onPlaySequence = onPlaySequence,
                onPlaySuccessChime = onPlaySuccessChime,
                onPlayErrorTone = onPlayErrorTone,
                onRecordXpBonus = onRecordXpBonus,
            )
            return@Column
        }

        if (jazzSubMode == 5) {
            DropVoicingSection(
                onAuditionChord = onAuditionChord,
                onPlaySequence = onPlaySequence,
                onPlaySuccessChime = onPlaySuccessChime,
                onPlayErrorTone = onPlayErrorTone,
                onRecordXpBonus = onRecordXpBonus,
            )
            return@Column
        }

        CadenceCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "JAZZ HARMONY & REHARMONIZATION",
                        style = MaterialTheme.typography.labelSmall.copy(
                            letterSpacing = 0.8.sp,
                            fontWeight = FontWeight.Bold,
                        ),
                        color = CadenceSecondary,
                    )
                    Text(
                        text = "${selectedKey.label} • ${selectedStyle.label}",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = CadenceOnSurface,
                    )
                }
                CadenceTagChip(
                    text = "3–7 Shells",
                    accent = CadenceAmberGold,
                )
            }

            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = selectedStyle.summary,
                style = MaterialTheme.typography.bodySmall,
                color = CadenceOnSurfaceVariant,
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Key Center selector
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                JazzKeyCenter.entries.forEach { key ->
                    val selected = key == selectedKey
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
                                selectedKey = key
                                val preview = JazzHarmonyEngine.buildProgression(key, selectedStyle).first()
                                onAuditionChord(preview.midisFor(selectedDensity), true)
                            }
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                    ) {
                        Text(
                            text = key.shortName,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = if (selected) CadencePrimary else CadenceOnSurfaceVariant,
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Turnaround / Reharmonization style selector
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                JazzProgressionStyle.entries.forEach { style ->
                    val selected = style == selectedStyle
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(9.dp))
                            .background(if (selected) CadenceSecondary.copy(alpha = 0.16f) else CadenceSurfaceRecessed)
                            .border(
                                1.dp,
                                if (selected) CadenceSecondary else CadenceCardBorder,
                                RoundedCornerShape(9.dp),
                            )
                            .clickable {
                                haptics.keyTap()
                                selectedStyle = style
                                val preview = JazzHarmonyEngine.buildProgression(selectedKey, style)
                                onPlaySequence(preview.map { it.midisFor(selectedDensity) }, 720)
                            }
                            .padding(horizontal = 10.dp, vertical = 7.dp),
                    ) {
                        Text(
                            text = style.label,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = if (selected) CadenceSecondary else CadenceOnSurfaceVariant,
                            maxLines = 1,
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Voicing density selector
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(CadenceSurfaceRecessed)
                    .border(1.dp, CadenceCardBorder, RoundedCornerShape(10.dp))
                    .padding(3.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                JazzVoicingDensity.entries.forEach { density ->
                    val selected = density == selectedDensity
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (selected) CadenceSelectedTint else CadenceSurfaceRecessed)
                            .border(
                                1.dp,
                                if (selected) CadencePrimary.copy(alpha = 0.6f) else CadenceSurfaceRecessed,
                                RoundedCornerShape(8.dp),
                            )
                            .clickable {
                                haptics.keyTap()
                                selectedDensity = density
                                onAuditionChord(activeStep.midisFor(density), true)
                            }
                            .padding(horizontal = 4.dp, vertical = 7.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = density.label,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 10.5.sp,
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

        // Turnaround Step Workbench & Guide-Tone Keybed
        CadenceCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                steps.forEachIndexed { idx, step ->
                    val selected = idx == selectedStepIdx
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (selected) CadenceSelectedTint else CadenceSurfaceRecessed)
                            .border(
                                width = if (selected) 1.5.dp else 1.dp,
                                color = if (selected) CadencePrimary else CadenceCardBorder,
                                shape = RoundedCornerShape(10.dp),
                            )
                            .clickable {
                                haptics.keyTap()
                                selectedStepIdx = idx
                                onAuditionChord(step.midisFor(selectedDensity), true)
                            }
                            .padding(horizontal = 8.dp, vertical = 10.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = step.roman,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = CadenceSecondary,
                            )
                            Text(
                                text = step.symbol,
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = if (selected) CadencePrimary else CadenceOnSurface,
                                maxLines = 1,
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(CadenceSurfaceRecessed)
                    .border(1.dp, CadenceCardBorder, RoundedCornerShape(10.dp))
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "Guide Tones: 3rd ${SatbVoiceLeadingEngine.noteLabel(activeStep.guideThirdMidi)} • 7th ${SatbVoiceLeadingEngine.noteLabel(activeStep.guideSeventhMidi)}",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = CadenceOnSurface,
                    )
                    Text(
                        text = "Voicing: ${activeMidis.joinToString("–") { SatbVoiceLeadingEngine.noteLabel(it) }}",
                        style = MaterialTheme.typography.bodySmall,
                        color = CadenceOnSurfaceVariant,
                    )
                }
                CadenceTagChip(
                    text = activeStep.chordScaleName,
                    accent = CadenceEmerald,
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            MiniVoicingKeybed(
                highlightedPitchClasses = JazzHarmonyEngine.miniKeybedPitchClasses(activeMidis),
                thirdAccentNote = JazzHarmonyEngine.miniKeybedId(activeStep.guideThirdMidi),
                thirdIntervalSymbol = "3rd",
            )

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Button(
                    onClick = {
                        haptics.keyTap()
                        onPlaySequence(steps.map { it.midisFor(selectedDensity) }, 760)
                    },
                    modifier = Modifier.weight(1.25f),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CadencePrimary,
                        contentColor = CadenceOnPrimary,
                    ),
                ) {
                    Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Play Turnaround",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                OutlinedButton(
                    onClick = {
                        haptics.keyTap()
                        onPlaySequence(
                            steps.map { listOf(it.guideThirdMidi, it.guideSeventhMidi).sorted() },
                            760,
                        )
                    },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp),
                ) {
                    Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = null, modifier = Modifier.size(16.dp), tint = CadenceSecondary)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Guide Tones",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = CadenceSecondary,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }

        // 8Q Jazz Harmony Quiz
        CadenceCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "JAZZ HARMONY DRILL (${quizIdx + 1}/${JazzHarmonyEngine.quizQuestions.size})",
                    style = MaterialTheme.typography.labelSmall.copy(
                        letterSpacing = 0.8.sp,
                        fontWeight = FontWeight.Bold,
                    ),
                    color = CadenceAmberGold,
                )
                Text(
                    text = "Hear Example",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = CadenceSecondary,
                    modifier = Modifier.clickable {
                        haptics.keyTap()
                        onPlaySequence(question.previewChords, 660)
                    },
                )
            }

            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = question.prompt,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                color = CadenceOnSurface,
            )

            Spacer(modifier = Modifier.height(10.dp))
            Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                question.options.forEachIndexed { idx, option ->
                    val picked = selectedAnswer == idx
                    val revealed = selectedAnswer != null
                    val isRight = idx == question.correctIndex
                    val borderColor = when {
                        !revealed -> CadenceCardBorder
                        isRight -> CadenceEmerald
                        picked -> CadenceErrorVivid
                        else -> CadenceCardBorder
                    }
                    val bgColor = when {
                        !revealed -> CadenceSurfaceRecessed
                        isRight -> CadenceEmerald.copy(alpha = 0.14f)
                        picked -> CadenceErrorVivid.copy(alpha = 0.14f)
                        else -> CadenceSurfaceRecessed
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(bgColor)
                            .border(1.dp, borderColor, RoundedCornerShape(10.dp))
                            .clickable(enabled = !revealed) {
                                haptics.keyTap()
                                selectedAnswer = idx
                                if (idx == question.correctIndex) {
                                    onPlaySuccessChime()
                                    onRecordXpBonus(20)
                                } else {
                                    onPlayErrorTone()
                                }
                            }
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                    ) {
                        Text(
                            text = option,
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontWeight = if (picked || (revealed && isRight)) FontWeight.Bold else FontWeight.Medium,
                            ),
                            color = CadenceOnSurface,
                        )
                    }
                }
            }

            if (selectedAnswer != null) {
                Spacer(modifier = Modifier.height(10.dp))
                val isCorrect = selectedAnswer == question.correctIndex
                Text(
                    text = (if (isCorrect) "Correct (+20 XP): " else "Explanation: ") + question.explanation,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (isCorrect) CadenceEmerald else CadenceAmberGold,
                )
                Spacer(modifier = Modifier.height(8.dp))
                Button(
                    onClick = {
                        haptics.keyTap()
                        quizIdx = (quizIdx + 1) % JazzHarmonyEngine.quizQuestions.size
                        selectedAnswer = null
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CadenceSecondary,
                        contentColor = CadenceOnPrimary,
                    ),
                ) {
                    Text(
                        text = "Next Jazz Question",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    )
                }
            }
        }
    }
}
