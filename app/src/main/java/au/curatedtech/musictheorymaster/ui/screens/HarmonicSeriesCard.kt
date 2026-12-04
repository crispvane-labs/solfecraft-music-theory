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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import au.curatedtech.musictheorymaster.audio.HarmonicSeriesEngine
import au.curatedtech.musictheorymaster.audio.PianoSynthesizer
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
import kotlin.math.roundToInt

@Composable
fun HarmonicSeriesCard(
    concertA4Hz: Int = 440,
    onPlayFrequencies: (List<Double>, Boolean) -> Unit = { _, _ -> },
    onPlaySuccessChime: () -> Unit = {},
    onPlayErrorTone: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val haptics = rememberCadenceHaptics()
    var fundIdx by remember { mutableIntStateOf(0) }
    val (fundLabel, fundMidi) = HarmonicSeriesEngine.fundamentalOptions[fundIdx.coerceIn(0, 3)]
    var enabledPartials by remember { mutableStateOf(setOf(1, 2, 3, 4, 5, 6, 7)) }

    val series = remember(fundMidi, concertA4Hz) {
        HarmonicSeriesEngine.computeSeries(fundMidi, concertA4Hz.toDouble())
    }
    var quizIdx by remember { mutableIntStateOf(0) }
    var selectedOpt by remember(quizIdx) { mutableStateOf<Int?>(null) }
    val question = HarmonicSeriesEngine.quizQuestions[quizIdx.coerceIn(0, HarmonicSeriesEngine.quizQuestions.lastIndex)]
    var roughnessMode by remember { mutableStateOf(false) }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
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
            listOf(false to "Harmonic Series", true to "Roughness Curve").forEach { (isRough, label) ->
                val sel = roughnessMode == isRough
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (sel) CadenceSelectedTint else CadenceSurfaceRecessed)
                        .border(1.dp, if (sel) CadenceSecondary else CadenceSurfaceRecessed, RoundedCornerShape(8.dp))
                        .clickable {
                            haptics.keyTap()
                            roughnessMode = isRough
                        }
                        .padding(vertical = 8.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = if (sel) CadenceSecondary else CadenceOnSurfaceVariant,
                        maxLines = 1,
                    )
                }
            }
        }

        if (roughnessMode) {
            RoughnessAcousticsSection(
                concertA4Hz = concertA4Hz,
                onPlayFrequencies = onPlayFrequencies,
                onPlaySuccessChime = onPlaySuccessChime,
                onPlayErrorTone = onPlayErrorTone,
            )
        } else {
            CadenceCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "HARMONIC SERIES & OVERTONES",
                    style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.7.sp, fontWeight = FontWeight.Bold),
                    color = CadenceSecondary,
                )
                Text(
                    text = "Additive Spectral Lab ($fundLabel Fundamental)",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = CadenceOnSurface,
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            CadenceTagChip(text = "${enabledPartials.size}/${PianoSynthesizer.MAX_CHORD_VOICES} Active", accent = CadencePrimary)
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Fundamental + Timbre Preset Strip
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            HarmonicSeriesEngine.fundamentalOptions.forEachIndexed { idx, (label, _) ->
                val active = idx == fundIdx
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (active) CadenceSelectedTint else CadenceSurfaceRecessed)
                        .border(1.dp, if (active) CadencePrimary else CadenceCardBorder, RoundedCornerShape(8.dp))
                        .clickable {
                            haptics.keyTap()
                            fundIdx = idx
                        }
                        .padding(vertical = 6.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(label, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = if (active) CadencePrimary else CadenceOnSurfaceVariant)
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            listOf(
                "Pure Sine" to setOf(1),
                "Odd Clarinet" to setOf(1, 3, 5, 7, 9, 11),
                "Warm Brass" to setOf(1, 2, 3, 4, 5, 6, 7, 8),
            ).forEach { (presetLabel, mask) ->
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(8.dp))
                        .background(CadenceSurfaceFloating)
                        .border(1.dp, CadenceCardBorder, RoundedCornerShape(8.dp))
                        .clickable {
                            haptics.keyTap()
                            enabledPartials = mask
                            val freqs = HarmonicSeriesEngine.activeFrequencies(series, mask)
                            onPlayFrequencies(freqs, false)
                        }
                        .padding(vertical = 6.dp, horizontal = 4.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(presetLabel, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, fontSize = 10.5.sp), color = CadenceSecondary, maxLines = 1, softWrap = false)
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // 4 x 4 Harmonic Partials Toggle Grid (H1..H16)
        series.chunked(4).forEachIndexed { rIdx, rowPartials ->
            if (rIdx > 0) Spacer(modifier = Modifier.height(5.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                rowPartials.forEach { partial ->
                    val on = partial.harmonicNumber in enabledPartials
                    val roundedCents = partial.centOffsetFrom12Tet.roundToInt()
                    val centBadge = if (roundedCents == 0) "0¢" else "${if (roundedCents > 0) "+" else ""}${roundedCents}¢"
                    val accent = when {
                        partial.harmonicNumber == 1 -> CadenceEmerald
                        on -> CadencePrimary
                        else -> CadenceOnSurfaceVariant
                    }
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (on) CadenceSelectedTint else CadenceSurfaceRecessed)
                            .border(1.dp, if (on) accent else CadenceCardBorder, RoundedCornerShape(8.dp))
                            .clickable {
                                haptics.keyTap()
                                val next = if (on) {
                                    (enabledPartials - partial.harmonicNumber).ifEmpty { setOf(1) }
                                } else if (enabledPartials.size >= PianoSynthesizer.MAX_CHORD_VOICES) {
                                    enabledPartials
                                } else {
                                    enabledPartials + partial.harmonicNumber
                                }
                                enabledPartials = next
                            }
                            .padding(vertical = 5.dp, horizontal = 4.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text(
                            text = "H${partial.harmonicNumber} ${partial.noteLabel}",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold),
                            color = if (on) accent else CadenceOnSurfaceVariant,
                            maxLines = 1,
                            softWrap = false,
                        )
                        Text(
                            text = centBadge,
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp),
                            color = if (roundedCents <= -12 || roundedCents >= 12) CadenceAmberGold else CadenceOnSurfaceVariant,
                            maxLines = 1,
                        )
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
                    val freqs = HarmonicSeriesEngine.activeFrequencies(series, enabledPartials)
                    onPlayFrequencies(freqs, false)
                },
                modifier = Modifier.weight(1.25f),
                shape = RoundedCornerShape(10.dp),
                contentPadding = PaddingValues(horizontal = 6.dp, vertical = 10.dp),
                colors = ButtonDefaults.buttonColors(containerColor = CadencePrimary, contentColor = CadenceOnPrimary),
            ) {
                Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Hear Additive Mix", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), maxLines = 1, softWrap = false)
            }
            OutlinedButton(
                onClick = {
                    haptics.keyTap()
                    val sweep = series.take(8).map { it.frequencyHz }
                    onPlayFrequencies(sweep, true)
                },
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(10.dp),
                contentPadding = PaddingValues(horizontal = 6.dp, vertical = 10.dp),
            ) {
                Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = null, modifier = Modifier.size(15.dp), tint = CadenceSecondary)
                Spacer(modifier = Modifier.width(4.dp))
                Text("Sweep H1–H8", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = CadenceSecondary, maxLines = 1, softWrap = false)
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Compact Acoustics Quiz
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(CadenceSurfaceRecessed)
                .border(1.dp, CadenceCardBorder, RoundedCornerShape(10.dp))
                .padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text(
                text = "ACOUSTICS DRILL (${quizIdx + 1}/${HarmonicSeriesEngine.quizQuestions.size})",
                style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.7.sp, fontWeight = FontWeight.Bold),
                color = CadenceSecondary,
            )
            Text(question.prompt, style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold), color = CadenceOnSurface)
            question.options.forEachIndexed { idx, opt ->
                val chosen = selectedOpt == idx
                val revealed = selectedOpt != null
                val ok = idx == question.correctIndex
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(
                            when {
                                revealed && ok -> CadenceEmerald.copy(alpha = 0.14f)
                                revealed && chosen -> CadenceErrorVivid.copy(alpha = 0.14f)
                                else -> CadenceSurfaceFloating
                            },
                        )
                        .border(
                            1.dp,
                            when {
                                revealed && ok -> CadenceEmerald
                                revealed && chosen -> CadenceErrorVivid
                                else -> CadenceCardBorder
                            },
                            RoundedCornerShape(8.dp),
                        )
                        .clickable(enabled = !revealed) {
                            selectedOpt = idx
                            if (ok) {
                                haptics.confirm()
                                onPlaySuccessChime()
                            } else {
                                haptics.reject()
                                onPlayErrorTone()
                            }
                        }
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                ) {
                    Text(opt, style = MaterialTheme.typography.bodySmall, color = CadenceOnSurface)
                }
            }
            if (selectedOpt != null) {
                Text(question.explanation, style = MaterialTheme.typography.bodySmall, color = if (selectedOpt == question.correctIndex) CadenceEmerald else CadenceAmberGold)
                OutlinedButton(
                    onClick = {
                        haptics.keyTap()
                        quizIdx = (quizIdx + 1) % HarmonicSeriesEngine.quizQuestions.size
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp),
                ) {
                    Text("Next Acoustics Question", style = MaterialTheme.typography.labelMedium, color = CadencePrimary)
                }
            }
        }
        }
        }
    }
}
