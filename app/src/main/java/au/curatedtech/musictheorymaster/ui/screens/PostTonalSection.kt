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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import au.curatedtech.musictheorymaster.model.PostTonalHarmonyEngine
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

private enum class MatrixTransformMode(val label: String) {
    P0("P0"),
    I0("I0"),
    R0("R0"),
    RI0("RI0"),
}

@Composable
fun PostTonalSection(
    onPlayProgression: (List<List<Int>>, Int) -> Unit = { _, _ -> },
    onPlaySuccessChime: () -> Unit = {},
    onPlayErrorTone: () -> Unit = {},
    onRecordXpBonus: (Int) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val haptics = rememberCadenceHaptics()

    // Card 1: Pitch-Class Set State (defaults to Viennese Trichord 0,1,6)
    var selectedPcs by remember { mutableStateOf(setOf(0, 1, 6)) }
    val pcAnalysis = remember(selectedPcs) {
        PostTonalHarmonyEngine.analyzePitchClassSet(selectedPcs)
    }

    // Card 2: Modern Voicings
    var selectedVoicingIdx by remember { mutableIntStateOf(0) }
    val voicing = PostTonalHarmonyEngine.modernVoicings[
        selectedVoicingIdx.coerceIn(0, PostTonalHarmonyEngine.modernVoicings.lastIndex),
    ]

    // Card 3: Twelve-Tone Matrix State
    var selectedRowIdx by remember { mutableIntStateOf(0) }
    var transformMode by remember { mutableStateOf(MatrixTransformMode.P0) }
    val rowPreset = PostTonalHarmonyEngine.rowPresets[
        selectedRowIdx.coerceIn(0, PostTonalHarmonyEngine.rowPresets.lastIndex),
    ]
    val matrix = remember(rowPreset.id) {
        PostTonalHarmonyEngine.buildTwelveToneMatrix(rowPreset.primeRow)
    }
    val activeSeries = remember(matrix, transformMode) {
        when (transformMode) {
            MatrixTransformMode.P0 -> matrix.primeForm(0)
            MatrixTransformMode.I0 -> matrix.inversionForm(0)
            MatrixTransformMode.R0 -> matrix.retrogradeForm(0)
            MatrixTransformMode.RI0 -> matrix.retrogradeInversionForm(0)
        }
    }

    // Card 4: Quiz
    var quizIdx by remember { mutableIntStateOf(0) }
    val question = PostTonalHarmonyEngine.quizQuestions[
        quizIdx.coerceIn(0, PostTonalHarmonyEngine.quizQuestions.lastIndex),
    ]
    var selectedAnswer by remember(quizIdx) { mutableStateOf<Int?>(null) }
    var zRelationsMode by remember { mutableStateOf(false) }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(CadenceSurfaceRecessed)
                .border(1.dp, CadenceCardBorder, RoundedCornerShape(10.dp))
                .padding(3.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            listOf(false to "Set & 12-Tone", true to "Forte & Z-Pairs").forEach { (isZ, label) ->
                val sel = zRelationsMode == isZ
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (sel) CadenceSelectedTint else CadenceSurfaceRecessed)
                        .border(1.dp, if (sel) CadenceEmerald else CadenceSurfaceRecessed, RoundedCornerShape(8.dp))
                        .clickable {
                            haptics.keyTap()
                            zRelationsMode = isZ
                        }
                        .padding(vertical = 8.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = if (sel) CadenceEmerald else CadenceOnSurfaceVariant,
                        maxLines = 1,
                    )
                }
            }
        }

        if (zRelationsMode) {
            ForteSetRelationsSection(
                onPlayProgression = onPlayProgression,
                onPlaySuccessChime = onPlaySuccessChime,
                onPlayErrorTone = onPlayErrorTone,
                onRecordXpBonus = onRecordXpBonus,
            )
            return@Column
        }

        // 1. Pitch-Class Set & Forte Prime Form Analyzer
        CadenceCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "PITCH-CLASS SET & PRIME FORM",
                        style = MaterialTheme.typography.labelSmall.copy(
                            letterSpacing = 0.8.sp,
                            fontWeight = FontWeight.Bold,
                        ),
                        color = CadenceSecondary,
                    )
                    Text(
                        text = pcAnalysis.forteLabel,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = CadenceOnSurface,
                    )
                }
                CadenceTagChip(
                    text = "PF (${pcAnalysis.primeForm.joinToString(",")})",
                    accent = CadencePrimary,
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Two 6-key rows for selecting pitch classes C..B cleanly
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf(0..5, 6..11).forEach { range ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        for (pc in range) {
                            val active = pc in selectedPcs
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (active) CadenceSelectedTint else CadenceSurfaceRecessed)
                                    .border(
                                        1.dp,
                                        if (active) CadencePrimary else CadenceCardBorder,
                                        RoundedCornerShape(8.dp),
                                    )
                                    .clickable {
                                        haptics.keyTap()
                                        selectedPcs = if (active && selectedPcs.size > 1) {
                                            selectedPcs - pc
                                        } else {
                                            selectedPcs + pc
                                        }
                                    }
                                    .padding(vertical = 8.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = PostTonalHarmonyEngine.pitchClassLabel(pc),
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = if (active) CadencePrimary else CadenceOnSurfaceVariant,
                                    maxLines = 1,
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(9.dp))
                    .background(CadenceSurfaceRecessed)
                    .border(1.dp, CadenceCardBorder, RoundedCornerShape(9.dp))
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                Text(
                    text = "Normal Order: [${pcAnalysis.normalOrder.joinToString(", ")}]  •  Prime Form: (${pcAnalysis.primeForm.joinToString(",")})",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = CadenceOnSurface,
                )
                Text(
                    text = "Interval Vector: <${pcAnalysis.intervalClassVector.joinToString(" ")}> (ic1–ic6)",
                    style = MaterialTheme.typography.bodySmall,
                    color = CadenceSecondary,
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Button(
                    onClick = {
                        haptics.keyTap()
                        val chordMidi = pcAnalysis.pitchClasses.map { 60 + it }
                        onPlayProgression(listOf(chordMidi), 780)
                    },
                    modifier = Modifier.weight(1.3f),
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
                        text = "Hear PC-Set",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                OutlinedButton(
                    onClick = {
                        haptics.keyTap()
                        selectedPcs = setOf(0, 1, 6)
                    },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp),
                ) {
                    Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(15.dp), tint = CadenceAmberGold)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Reset (0,1,6)",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = CadenceOnSurface,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }

        // 2. Quartal / Octatonic / Polychord Voicing Explorer
        CadenceCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = voicing.name,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = CadenceOnSurface,
                    modifier = Modifier.weight(1f),
                )
                CadenceTagChip(text = voicing.tag, accent = CadenceAmberGold)
            }
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                PostTonalHarmonyEngine.modernVoicings.forEachIndexed { idx, spec ->
                    val selected = idx == selectedVoicingIdx
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(if (selected) CadenceSelectedTint else CadenceSurfaceFloating)
                            .border(1.dp, if (selected) CadencePrimary else CadenceCardBorder, CircleShape)
                            .clickable {
                                haptics.keyTap()
                                selectedVoicingIdx = idx
                                onPlayProgression(listOf(spec.midiNotes), 760)
                            }
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                    ) {
                        Text(
                            text = spec.tag,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = if (selected) CadencePrimary else CadenceOnSurfaceVariant,
                            maxLines = 1,
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "${voicing.formula}\n${voicing.description}",
                style = MaterialTheme.typography.bodySmall,
                color = CadenceOnSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Button(
                onClick = {
                    haptics.keyTap()
                    val arpeggios = voicing.midiNotes.map { listOf(it) } + listOf(voicing.midiNotes)
                    onPlayProgression(arpeggios, 360)
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = CadenceSecondary,
                    contentColor = CadenceOnPrimary,
                ),
            ) {
                Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Audition Modern Sonority",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    maxLines = 1,
                )
            }
        }

        // 3. Twelve-Tone Serialism Matrix Explorer
        CadenceCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "TWELVE-TONE MATRIX LAB",
                        style = MaterialTheme.typography.labelSmall.copy(
                            letterSpacing = 0.8.sp,
                            fontWeight = FontWeight.Bold,
                        ),
                        color = CadenceSecondary,
                    )
                    Text(
                        text = rowPreset.title,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = CadenceOnSurface,
                    )
                }
                CadenceTagChip(text = transformMode.label, accent = CadenceEmerald)
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = rowPreset.composer,
                style = MaterialTheme.typography.bodySmall,
                color = CadenceOnSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                PostTonalHarmonyEngine.rowPresets.forEachIndexed { idx, preset ->
                    val selected = idx == selectedRowIdx
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(if (selected) CadenceSelectedTint else CadenceSurfaceFloating)
                            .border(1.dp, if (selected) CadencePrimary else CadenceCardBorder, CircleShape)
                            .clickable {
                                haptics.keyTap()
                                selectedRowIdx = idx
                            }
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                    ) {
                        Text(
                            text = preset.title.substringBefore(" •"),
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = if (selected) CadencePrimary else CadenceOnSurfaceVariant,
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                MatrixTransformMode.entries.forEach { mode ->
                    val selected = mode == transformMode
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (selected) CadenceSelectedTint else CadenceSurfaceRecessed)
                            .border(1.dp, if (selected) CadencePrimary else CadenceCardBorder, RoundedCornerShape(8.dp))
                            .clickable {
                                haptics.keyTap()
                                transformMode = mode
                            }
                            .padding(vertical = 7.dp),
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
            Spacer(modifier = Modifier.height(8.dp))
            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                listOf(0..5, 6..11).forEach { range ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        for (idx in range) {
                            val pc = activeSeries[idx]
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(7.dp))
                                    .background(CadenceSurfaceRecessed)
                                    .border(1.dp, CadenceCardBorder, RoundedCornerShape(7.dp))
                                    .padding(vertical = 6.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = "${PostTonalHarmonyEngine.pitchClassLabel(pc)} ($pc)",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.SemiBold,
                                    ),
                                    color = CadenceOnSurface,
                                    maxLines = 1,
                                )
                            }
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Button(
                onClick = {
                    haptics.keyTap()
                    onPlayProgression(activeSeries.map { listOf(60 + it) }, 340)
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = CadencePrimary,
                    contentColor = CadenceOnPrimary,
                ),
            ) {
                Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Play 12-Tone Row (${transformMode.label})",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    maxLines = 1,
                )
            }
        }

        // 4. Post-Tonal Harmony Quiz
        CadenceCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "POST-TONAL DRILL (${quizIdx + 1}/${PostTonalHarmonyEngine.quizQuestions.size})",
                    style = MaterialTheme.typography.labelSmall.copy(
                        letterSpacing = 0.8.sp,
                        fontWeight = FontWeight.Bold,
                    ),
                    color = CadenceAmberGold,
                )
                Text(
                    text = "Hear Sonority",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = CadenceSecondary,
                    modifier = Modifier.clickable {
                        haptics.keyTap()
                        onPlayProgression(question.previewChords, 520)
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
                    text = (if (isCorrect) "Correct (+20 XP): " else "Analysis: ") + question.explanation,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (isCorrect) CadenceEmerald else CadenceAmberGold,
                )
                Spacer(modifier = Modifier.height(8.dp))
                Button(
                    onClick = {
                        haptics.keyTap()
                        quizIdx = (quizIdx + 1) % PostTonalHarmonyEngine.quizQuestions.size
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
                        text = "Next Post-Tonal Question",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    )
                }
            }
        }
    }
}
