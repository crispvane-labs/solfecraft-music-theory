package au.curatedtech.musictheorymaster.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import au.curatedtech.musictheorymaster.audio.HistoricalTemperament
import au.curatedtech.musictheorymaster.audio.TemperamentEngine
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
import au.curatedtech.musictheorymaster.ui.theme.CadenceStaveLine
import au.curatedtech.musictheorymaster.ui.theme.CadenceSurfaceContainerLowest
import au.curatedtech.musictheorymaster.ui.theme.CadenceSurfaceFloating
import au.curatedtech.musictheorymaster.ui.theme.CadenceSurfaceRecessed
import kotlin.math.abs

@Composable
fun TemperamentLabCard(
    concertA4Hz: Int = 440,
    onPlayFrequencies: (List<Double>, Boolean) -> Unit = { _, _ -> },
    onPlaySuccessChime: () -> Unit = {},
    onPlayErrorTone: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val haptics = rememberCadenceHaptics()
    var temperament by remember { mutableStateOf(HistoricalTemperament.JustIntonation5Limit) }
    var minorTriad by remember { mutableStateOf(false) }
    var rootOffset by remember { mutableIntStateOf(0) } // C=0, D=2, E=4, F=5, G=7, A=9
    var quizIdx by remember { mutableIntStateOf(0) }
    var selectedAnswer by remember(quizIdx) { mutableStateOf<Int?>(null) }

    val question = TemperamentEngine.intonationQuiz[
        quizIdx.coerceIn(0, TemperamentEngine.intonationQuiz.lastIndex),
    ]
    val rootMidi = 60 + rootOffset

    CadenceCard(modifier = modifier) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "HISTORICAL TEMPERAMENTS & INTONATION",
                    style = MaterialTheme.typography.labelSmall.copy(
                        letterSpacing = 0.7.sp,
                        fontWeight = FontWeight.Bold,
                    ),
                    color = CadenceSecondary,
                )
                Text(
                    text = temperament.label,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = CadenceOnSurface,
                )
            }
            CadenceTagChip(text = temperament.era, accent = CadenceAmberGold)
        }

        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = temperament.summary,
            style = MaterialTheme.typography.bodySmall,
            color = CadenceOnSurfaceVariant,
        )

        Spacer(modifier = Modifier.height(10.dp))

        // Temperament selector pills (2-row grid, zero horizontal scroll clipping)
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            HistoricalTemperament.entries.chunked(3).forEach { rowEntries ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    rowEntries.forEach { entry ->
                        val selected = entry == temperament
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(CircleShape)
                                .background(if (selected) CadenceSelectedTint else CadenceSurfaceFloating)
                                .border(1.dp, if (selected) CadencePrimary else CadenceCardBorder, CircleShape)
                                .clickable {
                                    haptics.keyTap()
                                    temperament = entry
                                    val freqs = TemperamentEngine.triadFrequenciesHz(
                                        rootMidi = rootMidi,
                                        minor = minorTriad,
                                        temperament = entry,
                                        concertA4Hz = concertA4Hz.toDouble(),
                                    )
                                    onPlayFrequencies(freqs, false)
                                }
                                .padding(horizontal = 8.dp, vertical = 7.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = entry.shortLabel,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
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

        Spacer(modifier = Modifier.height(8.dp))

        // Triad Root + Quality Selector
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            listOf(0 to "C", 2 to "D", 4 to "E", 5 to "F", 7 to "G", 9 to "A").forEach { (off, name) ->
                val selected = rootOffset == off
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (selected) CadenceSecondary.copy(alpha = 0.18f) else CadenceSurfaceRecessed)
                        .border(1.dp, if (selected) CadenceSecondary else CadenceCardBorder, RoundedCornerShape(8.dp))
                        .clickable {
                            haptics.keyTap()
                            rootOffset = off
                        }
                        .padding(vertical = 6.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = name,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = if (selected) CadenceSecondary else CadenceOnSurfaceVariant,
                        maxLines = 1,
                    )
                }
            }
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(CadencePrimary.copy(alpha = 0.16f))
                    .border(1.dp, CadencePrimary.copy(alpha = 0.55f), RoundedCornerShape(8.dp))
                    .clickable {
                        haptics.keyTap()
                        minorTriad = !minorTriad
                    }
                    .padding(horizontal = 10.dp, vertical = 6.dp),
            ) {
                Text(
                    text = if (minorTriad) "Minor" else "Major",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = CadencePrimary,
                    maxLines = 1,
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // 12-Bar Cent Deviation Chart (-30¢..+30¢ relative to 12-TET)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(CadenceSurfaceContainerLowest)
                .border(1.dp, CadenceCardBorder, RoundedCornerShape(10.dp))
                .semantics {
                    contentDescription = "Cent deviation chart for ${temperament.shortLabel} temperament"
                }
                .padding(horizontal = 8.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(68.dp),
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height
                    val zeroY = h * 0.5f
                    drawLine(
                        color = CadenceStaveLine.copy(alpha = 0.5f),
                        start = Offset(0f, zeroY),
                        end = Offset(w, zeroY),
                        strokeWidth = 1.2.dp.toPx(),
                    )
                    val colW = w / 12f
                    val barW = colW * 0.56f
                    temperament.centOffsets.forEachIndexed { idx, cents ->
                        val ratio = (cents / 30.0).toFloat().coerceIn(-1f, 1f)
                        val barH = abs(ratio) * (h * 0.42f)
                        val barTop = if (ratio >= 0f) zeroY - barH else zeroY
                        val barColor = when {
                            abs(cents) < 5.0 -> CadenceEmerald
                            abs(cents) <= 15.0 -> CadencePrimary
                            else -> CadenceAmberGold
                        }
                        if (barH >= 1f) {
                            drawRoundRect(
                                color = barColor,
                                topLeft = Offset(idx * colW + (colW - barW) * 0.5f, barTop),
                                size = Size(barW, barH.coerceAtLeast(3.dp.toPx())),
                                cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx()),
                            )
                        }
                    }
                }
            }
            Row(modifier = Modifier.fillMaxWidth()) {
                TemperamentEngine.noteLabels.forEachIndexed { idx, pcLabel ->
                    val cents = temperament.centOffsets[idx].toInt()
                    Column(
                        modifier = Modifier.weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text(
                            text = pcLabel,
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, fontWeight = FontWeight.Bold),
                            color = CadenceOnSurface,
                            maxLines = 1,
                        )
                        Text(
                            text = "${if (cents > 0) "+" else ""}$cents",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp),
                            color = CadenceOnSurfaceVariant,
                            maxLines = 1,
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // A/B Acoustic Beating Comparison
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            OutlinedButton(
                onClick = {
                    haptics.keyTap()
                    val freqs = TemperamentEngine.triadFrequenciesHz(
                        rootMidi = rootMidi,
                        minor = minorTriad,
                        temperament = HistoricalTemperament.Equal12Tet,
                        concertA4Hz = concertA4Hz.toDouble(),
                    )
                    onPlayFrequencies(freqs, false)
                },
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(10.dp),
                contentPadding = PaddingValues(horizontal = 6.dp, vertical = 10.dp),
            ) {
                Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = null, modifier = Modifier.size(15.dp), tint = CadenceSecondary)
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "Hear 12-TET",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = CadenceSecondary,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Button(
                onClick = {
                    haptics.keyTap()
                    val freqs = TemperamentEngine.triadFrequenciesHz(
                        rootMidi = rootMidi,
                        minor = minorTriad,
                        temperament = temperament,
                        concertA4Hz = concertA4Hz.toDouble(),
                    )
                    onPlayFrequencies(freqs, false)
                },
                modifier = Modifier.weight(1.25f),
                shape = RoundedCornerShape(10.dp),
                contentPadding = PaddingValues(horizontal = 6.dp, vertical = 10.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = CadencePrimary,
                    contentColor = CadenceOnPrimary,
                ),
            ) {
                Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(15.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "Hear ${temperament.shortLabel}",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Compact A/B Intonation Quiz
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(CadenceSurfaceRecessed)
                .border(1.dp, CadenceCardBorder, RoundedCornerShape(10.dp))
                .padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "INTONATION EAR DRILL (${quizIdx + 1}/${TemperamentEngine.intonationQuiz.size})",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = CadenceAmberGold,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Hear A",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = CadenceSecondary,
                        modifier = Modifier.clickable {
                            haptics.keyTap()
                            onPlayFrequencies(question.freqsA, false)
                        },
                    )
                    Text(
                        text = "Hear B",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = CadencePrimary,
                        modifier = Modifier.clickable {
                            haptics.keyTap()
                            onPlayFrequencies(question.freqsB, false)
                        },
                    )
                }
            }
            Text(
                text = question.prompt,
                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                color = CadenceOnSurface,
            )
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                question.options.forEachIndexed { idx, opt ->
                    val picked = selectedAnswer == idx
                    val revealed = selectedAnswer != null
                    val right = idx == question.correctIndex
                    val borderCol = when {
                        !revealed -> CadenceCardBorder
                        right -> CadenceEmerald
                        picked -> CadenceErrorVivid
                        else -> CadenceCardBorder
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(
                                when {
                                    !revealed -> CadenceSurfaceFloating
                                    right -> CadenceEmerald.copy(alpha = 0.14f)
                                    picked -> CadenceErrorVivid.copy(alpha = 0.14f)
                                    else -> CadenceSurfaceFloating
                                },
                            )
                            .border(1.dp, borderCol, RoundedCornerShape(8.dp))
                            .clickable(enabled = !revealed) {
                                haptics.keyTap()
                                selectedAnswer = idx
                                if (idx == question.correctIndex) onPlaySuccessChime() else onPlayErrorTone()
                            }
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                    ) {
                        Text(
                            text = opt,
                            style = MaterialTheme.typography.bodySmall,
                            color = CadenceOnSurface,
                        )
                    }
                }
            }
            if (selectedAnswer != null) {
                Text(
                    text = question.explanation,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (selectedAnswer == question.correctIndex) CadenceEmerald else CadenceAmberGold,
                )
                Button(
                    onClick = {
                        haptics.keyTap()
                        quizIdx = (quizIdx + 1) % TemperamentEngine.intonationQuiz.size
                        selectedAnswer = null
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(9.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CadenceSecondary,
                        contentColor = CadenceOnPrimary,
                    ),
                ) {
                    Text("Next Intonation Question", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold))
                }
            }
        }
    }
}
