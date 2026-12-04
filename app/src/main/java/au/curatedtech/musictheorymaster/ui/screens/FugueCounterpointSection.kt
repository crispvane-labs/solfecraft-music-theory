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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import au.curatedtech.musictheorymaster.model.FugueCounterpointEngine
import au.curatedtech.musictheorymaster.model.FugueExpositionPreset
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
import au.curatedtech.musictheorymaster.ui.theme.CadenceSurfaceContainerLowest
import au.curatedtech.musictheorymaster.ui.theme.CadenceSurfaceFloating
import au.curatedtech.musictheorymaster.ui.theme.CadenceSurfaceRecessed

@Composable
fun FugueCounterpointSection(
    onPlayProgression: (List<List<Int>>, Int) -> Unit = { _, _ -> },
    onPlaySuccessChime: () -> Unit = {},
    onPlayErrorTone: () -> Unit = {},
    onRecordXpBonus: (Int) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val haptics = rememberCadenceHaptics()
    var presetIdx by remember { mutableIntStateOf(0) }
    val preset = FugueCounterpointEngine.presets[presetIdx.coerceIn(0, FugueCounterpointEngine.presets.lastIndex)]
    var strettoMode by remember { mutableStateOf(false) }
    var invertVoices by remember { mutableStateOf(false) }

    val invertibleCheck = remember(preset) {
        FugueCounterpointEngine.checkInvertibleAtOctave(preset.answerMidis, preset.countersubjectMidis)
    }

    var quizIdx by remember { mutableIntStateOf(0) }
    var selectedOpt by remember(quizIdx) { mutableStateOf<Int?>(null) }
    val question = FugueCounterpointEngine.quizQuestions[quizIdx.coerceIn(0, FugueCounterpointEngine.quizQuestions.lastIndex)]
    var subTab by remember { mutableIntStateOf(0) }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            listOf("Fugue Exposition", "Stretto & Answer").forEachIndexed { idx, label ->
                val selected = subTab == idx
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (selected) CadenceSelectedTint else CadenceSurfaceFloating)
                        .border(1.dp, if (selected) CadencePrimary else CadenceCardBorder, RoundedCornerShape(10.dp))
                        .clickable {
                            haptics.keyTap()
                            subTab = idx
                        }
                        .padding(horizontal = 8.dp, vertical = 9.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.5.sp, fontWeight = FontWeight.Bold),
                        color = if (selected) CadencePrimary else CadenceOnSurfaceVariant,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }

        if (subTab == 1) {
            FugueStrettoSection(
                onPlayProgression = onPlayProgression,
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
                        text = "BAROQUE FUGUE EXPOSITION LAB",
                        style = MaterialTheme.typography.labelSmall.copy(
                            letterSpacing = 0.8.sp,
                            fontWeight = FontWeight.Bold,
                        ),
                        color = CadenceSecondary,
                    )
                    Text(
                        text = preset.title,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = CadenceOnSurface,
                    )
                    Text(
                        text = "${preset.composerRef} • ${preset.keyLabel}",
                        style = MaterialTheme.typography.bodySmall,
                        color = CadenceOnSurfaceVariant,
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                CadenceTagChip(text = preset.answerType.label, accent = CadenceAmberGold)
            }

            Spacer(modifier = Modifier.height(10.dp))

            // 2x2 Preset Grid
            FugueCounterpointEngine.presets.chunked(2).forEachIndexed { rIdx, rowPresets ->
                if (rIdx > 0) Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    rowPresets.forEach { entry ->
                        val active = entry.id == preset.id
                        val entryIndex = FugueCounterpointEngine.presets.indexOf(entry)
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(9.dp))
                                .background(if (active) CadenceSelectedTint else CadenceSurfaceRecessed)
                                .border(1.dp, if (active) CadencePrimary else CadenceCardBorder, RoundedCornerShape(9.dp))
                                .clickable {
                                    haptics.keyTap()
                                    presetIdx = entryIndex
                                }
                                .padding(horizontal = 8.dp, vertical = 7.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = entry.keyLabel,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = if (active) CadencePrimary else CadenceOnSurfaceVariant,
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Imitative Timeline Canvas
            FugueTimelineCanvas(
                preset = preset,
                strettoMode = strettoMode,
                invertVoices = invertVoices,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(112.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(CadenceSurfaceContainerLowest)
                    .border(1.dp, CadenceCardBorder, RoundedCornerShape(10.dp)),
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Toggles: Invert at 8ve & Stretto Overlap
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedButton(
                    onClick = {
                        haptics.keyTap()
                        invertVoices = !invertVoices
                    },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(9.dp),
                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 8.dp),
                ) {
                    Text(
                        text = if (invertVoices) "Invert at 8ve: On" else "Invert at 8ve",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = if (invertVoices) CadenceAmberGold else CadenceOnSurfaceVariant,
                        maxLines = 1,
                        softWrap = false,
                    )
                }
                OutlinedButton(
                    onClick = {
                        haptics.keyTap()
                        strettoMode = !strettoMode
                    },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(9.dp),
                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 8.dp),
                ) {
                    Text(
                        text = if (strettoMode) "Stretto Overlap: On" else "Stretto Overlap",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = if (strettoMode) CadenceEmerald else CadenceSecondary,
                        maxLines = 1,
                        softWrap = false,
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = preset.explanation,
                style = MaterialTheme.typography.bodySmall,
                color = CadenceOnSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = invertibleCheck.summary,
                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                color = if (invertibleCheck.cleanAtOctave) CadenceEmerald else CadenceAmberGold,
            )

            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                OutlinedButton(
                    onClick = {
                        haptics.keyTap()
                        onPlayProgression(preset.subjectMidis.map { listOf(it) }, 340)
                    },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 4.dp, vertical = 10.dp),
                ) {
                    Text("Hear Subject", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = CadenceSecondary, maxLines = 1, softWrap = false)
                }
                OutlinedButton(
                    onClick = {
                        haptics.keyTap()
                        onPlayProgression(preset.answerMidis.map { listOf(it) }, 340)
                    },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 4.dp, vertical = 10.dp),
                ) {
                    Text("Hear Answer", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = CadencePrimary, maxLines = 1, softWrap = false)
                }
                Button(
                    onClick = {
                        haptics.keyTap()
                        val seq = FugueCounterpointEngine.buildExpositionPlayback(
                            preset = preset,
                            strettoMode = strettoMode,
                            invertVoices = invertVoices,
                        )
                        onPlayProgression(seq, 380)
                    },
                    modifier = Modifier.weight(1.25f),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = CadencePrimary, contentColor = CadenceOnPrimary),
                ) {
                    Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(15.dp))
                    Spacer(modifier = Modifier.width(3.dp))
                    Text("Hear Exposition", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), maxLines = 1, softWrap = false)
                }
            }
        }

        // Fugue Quiz Card
        CadenceCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "FUGUE DRILL (${quizIdx + 1}/${FugueCounterpointEngine.quizQuestions.size})",
                    style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.7.sp, fontWeight = FontWeight.Bold),
                    color = CadenceSecondary,
                )
                OutlinedButton(
                    onClick = {
                        haptics.keyTap()
                        onPlayProgression(question.audioChords, 420)
                    },
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                ) {
                    Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = null, modifier = Modifier.size(14.dp), tint = CadenceSecondary)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Hear", style = MaterialTheme.typography.labelSmall, color = CadenceSecondary)
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(question.prompt, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold), color = CadenceOnSurface)
            Spacer(modifier = Modifier.height(8.dp))
            question.options.forEachIndexed { idx, opt ->
                val chosen = selectedOpt == idx
                val revealed = selectedOpt != null
                val isCorrect = idx == question.correctIndex
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 3.dp)
                        .clip(RoundedCornerShape(9.dp))
                        .background(
                            when {
                                revealed && isCorrect -> CadenceEmerald.copy(alpha = 0.14f)
                                revealed && chosen -> CadenceErrorVivid.copy(alpha = 0.14f)
                                else -> CadenceSurfaceFloating
                            },
                        )
                        .border(
                            1.dp,
                            when {
                                revealed && isCorrect -> CadenceEmerald
                                revealed && chosen -> CadenceErrorVivid
                                else -> CadenceCardBorder
                            },
                            RoundedCornerShape(9.dp),
                        )
                        .clickable(enabled = !revealed) {
                            selectedOpt = idx
                            if (isCorrect) {
                                haptics.confirm()
                                onPlaySuccessChime()
                                onRecordXpBonus(15)
                            } else {
                                haptics.reject()
                                onPlayErrorTone()
                            }
                        }
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                ) {
                    Text(opt, style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold), color = CadenceOnSurface)
                }
            }
            if (selectedOpt != null) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(question.explanation, style = MaterialTheme.typography.bodySmall, color = if (selectedOpt == question.correctIndex) CadenceEmerald else CadenceAmberGold)
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedButton(
                    onClick = {
                        haptics.keyTap()
                        quizIdx = (quizIdx + 1) % FugueCounterpointEngine.quizQuestions.size
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(9.dp),
                ) {
                    Text("Next Fugue Question", style = MaterialTheme.typography.labelMedium, color = CadencePrimary)
                }
            }
        }
    }
}

@Composable
private fun FugueTimelineCanvas(
    preset: FugueExpositionPreset,
    strettoMode: Boolean,
    invertVoices: Boolean,
    modifier: Modifier = Modifier,
) {
    val measurer = rememberTextMeasurer()
    val subjCol = CadencePrimary
    val ansCol = if (strettoMode) CadenceEmerald else CadenceSecondary
    val csCol = CadenceAmberGold
    val labelCol = CadenceOnSurfaceVariant

    Canvas(modifier = modifier) {
        val subjLen = preset.subjectMidis.size.coerceAtLeast(1)
        val overlap = preset.strettoOverlapBeats.coerceIn(1, subjLen - 1)
        val ansStart = if (strettoMode) overlap else subjLen
        val totalBeats = (ansStart + subjLen).toFloat().coerceAtLeast(8f)
        val leftMargin = 56.dp.toPx()
        val rightEdge = size.width - 10.dp.toPx()
        val usableW = (rightEdge - leftMargin).coerceAtLeast(60f)

        val rowH = 22.dp.toPx()
        val topY = 12.dp.toPx()
        val rowGap = 30.dp.toPx()

        val upperVoiceLabel = if (invertVoices) "CS (8ve↑)" else "Answer"
        val lowerVoiceLabel = if (invertVoices) "Answer↓" else "Countersubj"
        val topLabel = measurer.measure("Subject", TextStyle(color = labelCol, fontSize = 11.sp, fontWeight = FontWeight.Bold))
        val midLabel = measurer.measure(upperVoiceLabel, TextStyle(color = labelCol, fontSize = 11.sp, fontWeight = FontWeight.Bold))
        val botLabel = measurer.measure(lowerVoiceLabel, TextStyle(color = labelCol, fontSize = 11.sp, fontWeight = FontWeight.Bold))

        drawText(topLabel, topLeft = Offset(8.dp.toPx(), topY + 3.dp.toPx()))
        drawText(midLabel, topLeft = Offset(8.dp.toPx(), topY + rowGap + 3.dp.toPx()))
        drawText(botLabel, topLeft = Offset(8.dp.toPx(), topY + rowGap * 2f + 3.dp.toPx()))

        // Subject bar (beat 0..subjLen)
        val barCorner = CornerRadius(6.dp.toPx(), 6.dp.toPx())
        val subjW = usableW * (subjLen / totalBeats)
        drawRoundRect(
            color = subjCol.copy(alpha = 0.78f),
            topLeft = Offset(leftMargin, topY),
            size = Size(subjW, rowH),
            cornerRadius = barCorner,
        )

        // Answer + Countersubject bars (beat ansStart..ansStart + subjLen)
        val ansX = leftMargin + usableW * (ansStart / totalBeats)
        val midBarCol = if (invertVoices) csCol else ansCol
        val botBarCol = if (invertVoices) ansCol else csCol
        drawRoundRect(
            color = midBarCol.copy(alpha = 0.78f),
            topLeft = Offset(ansX, topY + rowGap),
            size = Size(subjW, rowH),
            cornerRadius = barCorner,
        )
        drawRoundRect(
            color = botBarCol.copy(alpha = 0.72f),
            topLeft = Offset(ansX, topY + rowGap * 2f),
            size = Size(subjW, rowH),
            cornerRadius = barCorner,
        )
    }
}
