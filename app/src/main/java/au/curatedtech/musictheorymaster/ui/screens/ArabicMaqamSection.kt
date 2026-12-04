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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import au.curatedtech.musictheorymaster.model.ArabicMaqamEngine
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

@Composable
fun ArabicMaqamSection(
    concertA4Hz: Int = 440,
    onPlayFrequencies: (List<Double>, Boolean) -> Unit = { _, _ -> },
    onPlaySuccessChime: () -> Unit = {},
    onPlayErrorTone: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val haptics = rememberCadenceHaptics()
    var maqamIdx by remember { mutableIntStateOf(0) }
    var quarterToneMode by remember { mutableStateOf(true) }

    var quizIdx by remember { mutableIntStateOf(0) }
    var selectedOpt by remember(quizIdx) { mutableStateOf<Int?>(null) }
    val activeQuiz = ArabicMaqamEngine.quizQuestions[quizIdx % ArabicMaqamEngine.quizQuestions.size]

    val spec = ArabicMaqamEngine.catalog[maqamIdx.coerceIn(0, ArabicMaqamEngine.catalog.lastIndex)]
    val freqs = remember(spec, concertA4Hz, quarterToneMode) {
        ArabicMaqamEngine.frequenciesHz(spec, rootMidi = 60, concertA4Hz = concertA4Hz, quarterToneMode = quarterToneMode)
    }
    val sayrFreqs = remember(spec, concertA4Hz, quarterToneMode) {
        ArabicMaqamEngine.sayrContourHz(spec, rootMidi = 60, concertA4Hz = concertA4Hz, quarterToneMode = quarterToneMode)
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "ARABIC MAQAM & 24-EDO AJNAS LAB",
                    style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.7.sp, fontWeight = FontWeight.Bold),
                    color = CadenceSecondary,
                )
                Text(
                    text = "${spec.name} • ${if (quarterToneMode) "24-EDO (-50¢)" else "12-TET Equal"}",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = CadenceOnSurface,
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            CadenceTagChip(
                text = if (spec.quarterToneCount == 0) "12-TET Safe" else "${spec.quarterToneCount} Half-Flats",
                accent = if (spec.quarterToneCount > 0) CadenceAmberGold else CadenceEmerald,
            )
        }

        // Maqam selector row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            ArabicMaqamEngine.catalog.forEachIndexed { idx, entry ->
                val sel = idx == maqamIdx
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (sel) CadenceSelectedTint else CadenceSurfaceFloating)
                        .border(1.dp, if (sel) CadencePrimary else CadenceCardBorder, RoundedCornerShape(8.dp))
                        .clickable {
                            haptics.keyTap()
                            maqamIdx = idx
                        }
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                ) {
                    Text(
                        text = entry.shortLabel,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = if (sel) CadencePrimary else CadenceOnSurfaceVariant,
                        maxLines = 1,
                        softWrap = false,
                    )
                }
            }
        }

        // 24-EDO vs 12-TET A/B toggle
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf(true to "24-EDO True (-50¢)", false to "12-TET Equal Approx.").forEach { (isQt, label) ->
                val sel = quarterToneMode == isQt
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (sel) CadenceSecondary.copy(alpha = 0.2f) else CadenceSurfaceRecessed)
                        .border(1.dp, if (sel) CadenceAmberGold else CadenceCardBorder, RoundedCornerShape(8.dp))
                        .clickable {
                            haptics.keyTap()
                            quarterToneMode = isQt
                        }
                        .padding(vertical = 6.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp, fontWeight = FontWeight.Bold),
                        color = if (sel) CadenceAmberGold else CadenceOnSurfaceVariant,
                        maxLines = 1,
                        softWrap = false,
                    )
                }
            }
        }

        // Ajnas Info Box
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(CadenceSurfaceFloating)
                .border(1.dp, CadenceCardBorder, RoundedCornerShape(10.dp))
                .padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp),
        ) {
            Text(text = "Lower: ${spec.lowerJins}", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = CadenceSecondary)
            Text(text = "Upper: ${spec.upperJins}", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = CadencePrimary)
            Text(text = spec.characterNote, style = MaterialTheme.typography.bodySmall, color = CadenceOnSurfaceVariant)
        }

        // 0–1200¢ Cent Ruler Canvas
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(CadenceSurfaceRecessed)
                .border(1.dp, CadenceCardBorder, RoundedCornerShape(10.dp))
                .padding(10.dp),
        ) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("0–1200¢ Cent Ruler", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = CadenceOnSurface)
                Text("Gold = -50¢ Quarter-Tone", style = MaterialTheme.typography.labelSmall, color = CadenceAmberGold)
            }
            Spacer(modifier = Modifier.height(6.dp))
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(42.dp),
            ) {
                val pad = 10.dp.toPx()
                val usableW = (size.width - pad * 2).coerceAtLeast(10f)
                val centerY = size.height * 0.56f

                drawLine(
                    color = CadenceCardBorder,
                    start = Offset(pad, centerY),
                    end = Offset(size.width - pad, centerY),
                    strokeWidth = 2.dp.toPx(),
                )
                for (st in 0..12) {
                    val x = pad + (st / 12f) * usableW
                    drawLine(
                        color = CadenceOnSurfaceVariant.copy(alpha = 0.35f),
                        start = Offset(x, centerY - 6.dp.toPx()),
                        end = Offset(x, centerY + 6.dp.toPx()),
                        strokeWidth = 1.dp.toPx(),
                    )
                }
                spec.degrees.forEach { deg ->
                    val cents = if (quarterToneMode) deg.cents24Edo else deg.cents12Tet
                    val x = pad + (cents / 1200f) * usableW
                    val col = if (deg.isQuarterTone && quarterToneMode) CadenceAmberGold else CadencePrimary
                    drawCircle(
                        color = col,
                        radius = if (deg.isQuarterTone) 6.5.dp.toPx() else 5.dp.toPx(),
                        center = Offset(x, centerY),
                    )
                }
            }
            Text(
                text = spec.degrees.joinToString(" • ") {
                    val c = if (quarterToneMode) it.cents24Edo else it.cents12Tet
                    "${it.noteHintC}(${c}¢)"
                },
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                color = CadenceEmerald,
            )
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                onClick = {
                    haptics.keyTap()
                    onPlayFrequencies(freqs, false)
                },
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(10.dp),
                contentPadding = PaddingValues(horizontal = 6.dp, vertical = 9.dp),
                colors = ButtonDefaults.buttonColors(containerColor = CadencePrimary, contentColor = CadenceOnPrimary),
            ) {
                Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(15.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Hear Maqam Scale", fontSize = 11.5.sp, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
            }
            OutlinedButton(
                onClick = {
                    haptics.keyTap()
                    onPlayFrequencies(sayrFreqs, false)
                },
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(10.dp),
                contentPadding = PaddingValues(horizontal = 6.dp, vertical = 9.dp),
            ) {
                Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = null, modifier = Modifier.size(15.dp), tint = CadenceSecondary)
                Spacer(modifier = Modifier.width(4.dp))
                Text("Hear Sayr Contour", fontSize = 11.5.sp, color = CadenceSecondary, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        // Drill section inside card
        Text(
            text = "Maqam & Ajnas Drill (${(quizIdx % ArabicMaqamEngine.quizQuestions.size) + 1}/${ArabicMaqamEngine.quizQuestions.size})",
            style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.7.sp, fontWeight = FontWeight.Bold),
            color = CadenceSecondary,
        )
        Text(
            text = activeQuiz.prompt,
            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
            color = CadenceOnSurface,
        )
        Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
            activeQuiz.options.forEachIndexed { idx, opt ->
                val picked = selectedOpt == idx
                val revealed = selectedOpt != null
                val right = idx == activeQuiz.correctIndex
                val borderCol = when {
                    revealed && right -> CadenceEmerald
                    revealed && picked && !right -> CadenceErrorVivid
                    else -> CadenceCardBorder
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(9.dp))
                        .background(CadenceSurfaceRecessed)
                        .border(1.dp, borderCol, RoundedCornerShape(9.dp))
                        .clickable(enabled = selectedOpt == null) {
                            selectedOpt = idx
                            if (right) {
                                haptics.confirm()
                                onPlaySuccessChime()
                            } else {
                                haptics.reject()
                                onPlayErrorTone()
                            }
                        }
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                ) {
                    Text(opt, style = MaterialTheme.typography.bodySmall, color = CadenceOnSurface)
                }
            }
        }
        selectedOpt?.let { picked ->
            val ok = picked == activeQuiz.correctIndex
            Text(
                text = (if (ok) "Correct: " else "Explanation: ") + activeQuiz.explanation,
                style = MaterialTheme.typography.bodySmall,
                color = if (ok) CadenceEmerald else CadenceAmberGold,
            )
            OutlinedButton(
                onClick = {
                    haptics.keyTap()
                    quizIdx = (quizIdx + 1) % ArabicMaqamEngine.quizQuestions.size
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(9.dp),
            ) {
                Text("Next Maqam Question", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = CadenceSecondary)
            }
        }
    }
}
