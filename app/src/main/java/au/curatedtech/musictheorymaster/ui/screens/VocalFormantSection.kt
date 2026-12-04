package au.curatedtech.musictheorymaster.ui.screens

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Quiz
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import au.curatedtech.musictheorymaster.audio.VocalFormantEngine
import au.curatedtech.musictheorymaster.audio.VocalRegister
import au.curatedtech.musictheorymaster.audio.VocalVowelSpec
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
import au.curatedtech.musictheorymaster.ui.theme.CadenceSurfaceFloating
import au.curatedtech.musictheorymaster.ui.theme.CadenceSurfaceRecessed
import kotlin.math.roundToInt

@Composable
fun VocalFormantSection(
    concertA4Hz: Int = 440,
    onPlayFrequencies: (List<Double>, Boolean) -> Unit = { _, _ -> },
    onPlaySuccessChime: () -> Unit = {},
    onPlayErrorTone: () -> Unit = {},
) {
    val haptics = rememberCadenceHaptics()
    var selectedVowel by remember { mutableStateOf(VocalVowelSpec.EeBright) }
    var selectedRegister by remember { mutableStateOf(VocalRegister.OperaticSquillo) }
    var fundamentalIdx by remember { mutableIntStateOf(2) }
    var showDrill by remember { mutableStateOf(false) }
    var quizIdx by remember { mutableIntStateOf(0) }
    var selectedAnswer by remember { mutableStateOf<Int?>(null) }
    var score by remember { mutableIntStateOf(0) }

    val scaleRatio = concertA4Hz / 440.0
    val (_, rawF0) = VocalFormantEngine.fundamentalChoices[
        fundamentalIdx.coerceIn(0, VocalFormantEngine.fundamentalChoices.lastIndex),
    ]
    val profile = remember(selectedVowel, selectedRegister, rawF0) {
        VocalFormantEngine.analyzeProfile(selectedVowel, selectedRegister, rawF0)
    }
    val questions = remember { VocalFormantEngine.buildQuizQuestions(seed = 21) }
    val currentQuestion = questions[quizIdx.coerceIn(0, questions.lastIndex)]

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = "VOCAL FORMANTS & SINGER'S FORMANT LAB",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = CadenceOnSurface,
            modifier = Modifier.weight(1f),
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
        Spacer(modifier = Modifier.width(8.dp))
        CadenceTagChip(
            text = selectedRegister.shortLabel,
            accent = if (selectedRegister == VocalRegister.OperaticSquillo) CadenceAmberGold else CadenceEmerald,
        )
    }

    Spacer(modifier = Modifier.height(4.dp))
    Text(
        text = selectedRegister.acousticNote,
        style = MaterialTheme.typography.bodySmall,
        color = CadenceOnSurfaceVariant,
    )
    Spacer(modifier = Modifier.height(8.dp))

    // Register selector
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        VocalRegister.entries.forEach { reg ->
            val sel = reg == selectedRegister
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(if (sel) CadenceSelectedTint else CadenceSurfaceRecessed)
                    .border(1.dp, if (sel) CadencePrimary else CadenceCardBorder, RoundedCornerShape(8.dp))
                    .clickable {
                        haptics.keyTap()
                        selectedRegister = reg
                    }
                    .padding(horizontal = 10.dp, vertical = 6.dp),
            ) {
                Text(
                    text = reg.shortLabel,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = if (sel) FontWeight.Bold else FontWeight.Medium),
                    color = if (sel) CadencePrimary else CadenceOnSurface,
                )
            }
        }
    }

    Spacer(modifier = Modifier.height(6.dp))

    // Vowel selector
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        VocalVowelSpec.entries.forEach { v ->
            val sel = v == selectedVowel
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(if (sel) CadenceSelectedTint else CadenceSurfaceRecessed)
                    .border(1.dp, if (sel) CadenceSecondary else CadenceCardBorder, RoundedCornerShape(8.dp))
                    .clickable {
                        haptics.keyTap()
                        selectedVowel = v
                    }
                    .padding(horizontal = 10.dp, vertical = 6.dp),
            ) {
                Text(
                    text = v.label,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = if (sel) FontWeight.Bold else FontWeight.Medium),
                    color = if (sel) CadenceSecondary else CadenceOnSurface,
                )
            }
        }
    }

    Spacer(modifier = Modifier.height(6.dp))

    // Fundamental selector
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        VocalFormantEngine.fundamentalChoices.forEachIndexed { idx, (label, _) ->
            val sel = idx == fundamentalIdx
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(if (sel) CadenceSelectedTint else CadenceSurfaceRecessed)
                    .border(1.dp, if (sel) CadencePrimary else CadenceCardBorder, RoundedCornerShape(8.dp))
                    .clickable {
                        haptics.keyTap()
                        fundamentalIdx = idx
                    }
                    .padding(horizontal = 9.dp, vertical = 5.dp),
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = if (sel) FontWeight.Bold else FontWeight.Normal),
                    color = if (sel) CadencePrimary else CadenceOnSurfaceVariant,
                )
            }
        }
    }

    Spacer(modifier = Modifier.height(10.dp))

    // Formant resonance curve vs 450 Hz orchestral spectrum
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(CadenceSurfaceFloating)
            .border(1.dp, CadenceCardBorder, RoundedCornerShape(10.dp))
            .padding(10.dp),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Vowel Resonance vs Orchestra (~450 Hz)",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = CadenceOnSurface,
                    modifier = Modifier.weight(1f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "130–3600 Hz",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                    color = CadenceOnSurfaceVariant,
                    softWrap = false,
                )
            }

            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(108.dp),
            ) {
                val bins = profile.formantCurve40Bins.size.coerceAtLeast(2)
                val stepX = size.width / (bins - 1).toFloat()
                val bottomY = size.height - 8f
                val topY = 8f
                val chartH = (bottomY - topY).coerceAtLeast(12f)

                // Subtle grid lines
                drawLine(
                    color = CadenceOutline.copy(alpha = 0.28f),
                    start = Offset(0f, bottomY),
                    end = Offset(size.width, bottomY),
                    strokeWidth = 1.5f,
                )
                drawLine(
                    color = CadenceOutline.copy(alpha = 0.18f),
                    start = Offset(0f, topY + chartH * 0.5f),
                    end = Offset(size.width, topY + chartH * 0.5f),
                    strokeWidth = 1f,
                )

                // Orchestra masking curve (~450 Hz dashed gold)
                val orchPath = Path()
                profile.orchestraEnvelope40Bins.forEachIndexed { idx, v ->
                    val x = idx * stepX
                    val y = bottomY - (v.toFloat() * chartH)
                    if (idx == 0) orchPath.moveTo(x, y) else orchPath.lineTo(x, y)
                }
                drawPath(
                    path = orchPath,
                    color = CadenceAmberGold.copy(alpha = 0.72f),
                    style = Stroke(
                        width = 2.4f,
                        cap = StrokeCap.Round,
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 6f), 0f),
                    ),
                )

                // Vocal formant resonance curve (Primary vivid stroke)
                val vocalPath = Path()
                profile.formantCurve40Bins.forEachIndexed { idx, v ->
                    val x = idx * stepX
                    val y = bottomY - (v.toFloat() * chartH)
                    if (idx == 0) vocalPath.moveTo(x, y) else vocalPath.lineTo(x, y)
                }
                drawPath(
                    path = vocalPath,
                    color = CadencePrimary,
                    style = Stroke(width = 3.2f, cap = StrokeCap.Round),
                )

                // Mark F1, F2, F3 & optional 3 kHz Singer's Formant dots
                listOf(
                    VocalFormantEngine.nearestBinIndex(profile.vowel.f1Hz) to CadenceEmerald,
                    VocalFormantEngine.nearestBinIndex(profile.vowel.f2Hz) to CadenceSecondary,
                    VocalFormantEngine.nearestBinIndex(profile.vowel.f3Hz) to CadenceAmberGold,
                ).forEach { (binIdx, dotColor) ->
                    val x = binIdx * stepX
                    val y = bottomY - (profile.formantCurve40Bins[binIdx].toFloat() * chartH)
                    drawCircle(color = dotColor, radius = 5f, center = Offset(x, y))
                }

                profile.singersFormantBinIdx?.let { sfBin ->
                    val sx = sfBin * stepX
                    drawLine(
                        color = CadenceErrorVivid.copy(alpha = 0.55f),
                        start = Offset(sx, topY),
                        end = Offset(sx, bottomY),
                        strokeWidth = 2f,
                    )
                }
            }

            Text(
                text = profile.acousticSummary,
                style = MaterialTheme.typography.labelSmall,
                color = CadencePrimary,
                fontWeight = FontWeight.SemiBold,
            )
            Text(
                text = "${selectedVowel.choralGuidance} Ratio F2/F1: ${String.format(java.util.Locale.US, "%.2fx", profile.vowelBrightnessRatio)}.",
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                color = CadenceOnSurfaceVariant,
            )
        }
    }

    Spacer(modifier = Modifier.height(10.dp))

    // Audition buttons + Drill toggle
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Button(
            onClick = {
                haptics.keyTap()
                val scaled = profile.auditionFrequenciesHz.map { (it * scaleRatio).coerceIn(VocalFormantEngine.MIN_HZ, VocalFormantEngine.MAX_HZ) }
                onPlayFrequencies(scaled, false)
            },
            modifier = Modifier.weight(1f),
            colors = ButtonDefaults.buttonColors(containerColor = CadencePrimary, contentColor = CadenceOnPrimary),
            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
        ) {
            Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = "Hear Formant Stack",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }

        OutlinedButton(
            onClick = {
                haptics.keyTap()
                val scaled = profile.vowelChordHz.map { (it * scaleRatio).coerceIn(VocalFormantEngine.MIN_HZ, VocalFormantEngine.MAX_HZ) }
                onPlayFrequencies(scaled, false)
            },
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
        ) {
            Icon(Icons.Filled.GraphicEq, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = "Hear Vowel Chord",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }

    Spacer(modifier = Modifier.height(8.dp))

    OutlinedButton(
        onClick = {
            haptics.keyTap()
            showDrill = !showDrill
        },
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
    ) {
        Icon(Icons.Filled.Quiz, contentDescription = null, modifier = Modifier.size(16.dp))
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = if (showDrill) {
                "Hide Vocal Formants Drill ($score/${questions.size})"
            } else {
                "Vocal Formants Drill (${currentQuestion.index}/${currentQuestion.total})"
            },
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
        )
    }

    if (showDrill) {
        Spacer(modifier = Modifier.height(8.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(CadenceSurfaceRecessed)
                .border(1.dp, CadenceCardBorder, RoundedCornerShape(10.dp))
                .padding(10.dp),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Vocal Formants Drill (${currentQuestion.index}/${currentQuestion.total})",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = CadenceOnSurface,
                    )
                    CadenceTagChip(
                        text = "Score $score/${currentQuestion.total}",
                        accent = CadenceEmerald,
                    )
                }

                Text(
                    text = currentQuestion.prompt,
                    style = MaterialTheme.typography.bodySmall,
                    color = CadenceOnSurfaceVariant,
                )

                OutlinedButton(
                    onClick = {
                        haptics.keyTap()
                        val targetProf = VocalFormantEngine.analyzeProfile(
                            currentQuestion.targetVowel,
                            currentQuestion.targetRegister,
                            currentQuestion.fundamentalHz,
                        )
                        val scaled = targetProf.auditionFrequenciesHz.map {
                            (it * scaleRatio).coerceIn(VocalFormantEngine.MIN_HZ, VocalFormantEngine.MAX_HZ)
                        }
                        onPlayFrequencies(scaled, false)
                    },
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                ) {
                    Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Audition Target Formant Prompt", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold))
                }

                currentQuestion.options.forEachIndexed { optIdx, opt ->
                    val picked = selectedAnswer == optIdx
                    val isRight = optIdx == currentQuestion.correctIndex
                    val bg = when {
                        selectedAnswer == null -> CadenceSurfaceFloating
                        isRight -> CadenceEmerald.copy(alpha = 0.16f)
                        picked -> CadenceErrorVivid.copy(alpha = 0.16f)
                        else -> CadenceSurfaceFloating
                    }
                    val border = when {
                        selectedAnswer == null -> CadenceCardBorder
                        isRight -> CadenceEmerald
                        picked -> CadenceErrorVivid
                        else -> CadenceCardBorder
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(bg)
                            .border(1.dp, border, RoundedCornerShape(8.dp))
                            .clickable(enabled = selectedAnswer == null) {
                                selectedAnswer = optIdx
                                if (optIdx == currentQuestion.correctIndex) {
                                    score++
                                    onPlaySuccessChime()
                                } else {
                                    onPlayErrorTone()
                                }
                            }
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                    ) {
                        Text(
                            text = "${'A' + optIdx}. ${opt.label}",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = if (picked || (selectedAnswer != null && isRight)) FontWeight.Bold else FontWeight.Medium,
                            ),
                            color = CadenceOnSurface,
                        )
                    }
                }

                if (selectedAnswer != null) {
                    Text(
                        text = currentQuestion.acousticCue,
                        style = MaterialTheme.typography.bodySmall,
                        color = if (selectedAnswer == currentQuestion.correctIndex) CadenceEmerald else CadenceAmberGold,
                    )
                    Button(
                        onClick = {
                            haptics.keyTap()
                            selectedAnswer = null
                            if (quizIdx < questions.lastIndex) {
                                quizIdx++
                            } else {
                                quizIdx = 0
                                score = 0
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = CadenceSecondary, contentColor = CadenceOnPrimary),
                    ) {
                        Text(
                            text = if (quizIdx < questions.lastIndex) "Next Formant Question" else "Restart Drill",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        )
                    }
                }
            }
        }
    }
}
