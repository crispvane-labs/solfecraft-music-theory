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
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import au.curatedtech.musictheorymaster.model.ForteSetRelationsEngine
import au.curatedtech.musictheorymaster.model.ForteZPairPreset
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
fun ForteSetRelationsSection(
    onPlayProgression: (List<List<Int>>, Int) -> Unit = { _, _ -> },
    onPlaySuccessChime: () -> Unit = {},
    onPlayErrorTone: () -> Unit = {},
    onRecordXpBonus: (Int) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val haptics = rememberCadenceHaptics()
    var preset by remember { mutableStateOf(ForteZPairPreset.AllIntervalTetrachords) }
    val comparison = remember(preset) { ForteSetRelationsEngine.comparePreset(preset) }

    var quizIdx by remember { mutableIntStateOf(0) }
    var selectedOpt by remember(quizIdx) { mutableStateOf<Int?>(null) }
    var verified by remember(quizIdx) { mutableStateOf<Boolean?>(null) }
    val activeQuiz = ForteSetRelationsEngine.quizQuestions[quizIdx % ForteSetRelationsEngine.quizQuestions.size]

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
                        text = "FORTE SET CLASSES & Z-RELATED TWINS",
                        style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.7.sp, fontWeight = FontWeight.Bold),
                        color = CadenceSecondary,
                    )
                    Text(
                        text = "Interval-Class Vectors & Z-Pair Lab",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = CadenceOnSurface,
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                CadenceTagChip(
                    text = if (comparison.isZRelatedPair) "Z-Twins!" else "TnI Equiv",
                    accent = if (comparison.isZRelatedPair) CadenceEmerald else CadenceAmberGold,
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Preset chips
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                ForteZPairPreset.entries.forEach { entry ->
                    val sel = preset == entry
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (sel) CadenceSelectedTint else CadenceSurfaceRecessed)
                            .border(1.dp, if (sel) CadencePrimary else CadenceCardBorder, RoundedCornerShape(8.dp))
                            .clickable {
                                haptics.keyTap()
                                preset = entry
                            }
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                    ) {
                        Text(text = entry.shortLabel, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = if (sel) CadencePrimary else CadenceOnSurfaceVariant, maxLines = 1)
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Side-by-side Set A vs Z-Twin Set B comparison
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(
                    Triple(preset.setAForte, comparison.primeA, comparison.noteNamesA) to CadencePrimary,
                    Triple(preset.setBForte, comparison.primeB, comparison.noteNamesB) to CadenceAmberGold,
                ).forEach { (triple, col) ->
                    val (forte, prime, names) = triple
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(CadenceSurfaceRecessed)
                            .border(1.dp, col.copy(alpha = 0.5f), RoundedCornerShape(10.dp))
                            .padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(3.dp),
                    ) {
                        Text(text = forte, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = col)
                        Text(
                            text = "Prime: [${prime.joinToString(",")}]",
                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace),
                            color = CadenceOnSurface,
                        )
                        Text(
                            text = "Pitches: ${names.joinToString(" ")}",
                            style = MaterialTheme.typography.labelSmall,
                            color = CadenceOnSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Visual 6-bin Interval-Class Vector Histogram (<ic1..ic6>)
            val barColA = CadencePrimary
            val barColB = CadenceAmberGold
            val gridCol = CadenceOnSurfaceVariant
            val vecA = comparison.vectorA
            val vecB = comparison.vectorB
            val maxBin = (vecA + vecB).maxOrNull()?.coerceAtLeast(1) ?: 1

            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(78.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(CadenceSurfaceContainerLowest)
                    .border(1.dp, CadenceCardBorder, RoundedCornerShape(10.dp)),
            ) {
                val padX = 16.dp.toPx()
                val padY = 12.dp.toPx()
                val usableW = size.width - padX * 2f
                val usableH = size.height - padY * 2f
                val bottomY = size.height - padY
                val groupW = usableW / 6f
                val barW = (groupW * 0.28f).coerceAtMost(14.dp.toPx())

                drawLine(color = gridCol.copy(alpha = 0.35f), start = Offset(padX, bottomY), end = Offset(size.width - padX, bottomY), strokeWidth = 1.dp.toPx())
                for (i in 0 until 6) {
                    val cx = padX + (i + 0.5f) * groupW
                    val hA = (vecA[i].toFloat() / maxBin.toFloat()) * usableH
                    val hB = (vecB[i].toFloat() / maxBin.toFloat()) * usableH
                    drawRoundRect(
                        color = barColA,
                        topLeft = Offset(cx - barW - 2.dp.toPx(), bottomY - hA),
                        size = Size(barW, hA.coerceAtLeast(2.dp.toPx())),
                        cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx()),
                    )
                    drawRoundRect(
                        color = barColB,
                        topLeft = Offset(cx + 2.dp.toPx(), bottomY - hB),
                        size = Size(barW, hB.coerceAtLeast(2.dp.toPx())),
                        cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx()),
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "IC Vector: <${vecA.joinToString(",")}>  |  Complement size: ${comparison.complementA.size} notes",
                style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace, fontWeight = FontWeight.SemiBold),
                color = CadenceEmerald,
            )
            Text(text = preset.note, style = MaterialTheme.typography.bodySmall, color = CadenceOnSurfaceVariant)

            Spacer(modifier = Modifier.height(10.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = {
                        haptics.keyTap()
                        val midiA = ForteSetRelationsEngine.toAuditionMidi(preset.setAPcs)
                        val midiB = ForteSetRelationsEngine.toAuditionMidi(preset.setBPcs)
                        onPlayProgression(listOf(midiA, midiB), 820)
                    },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(containerColor = CadencePrimary, contentColor = CadenceOnPrimary),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp),
                ) {
                    Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Compare A → B", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), maxLines = 1)
                }
                OutlinedButton(
                    onClick = {
                        haptics.keyTap()
                        val midiA = ForteSetRelationsEngine.toAuditionMidi(preset.setAPcs)
                        val midiComp = ForteSetRelationsEngine.toAuditionMidi(comparison.complementA)
                        onPlayProgression(listOf(midiA, midiComp), 820)
                    },
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp),
                ) {
                    Text("Hear Complement", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = CadenceSecondary, maxLines = 1)
                }
            }
        }

        // Quiz Card
        CadenceCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(text = "Forte & Z-Relation Drill", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = CadenceOnSurface)
                CadenceTagChip(text = "Q${(quizIdx % ForteSetRelationsEngine.quizQuestions.size) + 1}/${ForteSetRelationsEngine.quizQuestions.size}", accent = CadenceAmberGold)
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = activeQuiz.prompt, style = MaterialTheme.typography.bodyMedium, color = CadenceOnSurface)
            Spacer(modifier = Modifier.height(8.dp))
            activeQuiz.options.forEachIndexed { idx, opt ->
                val isSel = selectedOpt == idx
                val isCorrect = idx == activeQuiz.correctIndex
                val borderCol = when {
                    verified == true && isCorrect -> CadenceEmerald
                    verified != null && isSel && !isCorrect -> CadenceErrorVivid
                    isSel -> CadencePrimary
                    else -> CadenceCardBorder
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 3.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (isSel) CadenceSelectedTint else CadenceSurfaceFloating)
                        .border(1.dp, borderCol, RoundedCornerShape(10.dp))
                        .clickable {
                            haptics.keyTap()
                            selectedOpt = idx
                            val ok = idx == activeQuiz.correctIndex
                            verified = ok
                            if (ok) {
                                onPlaySuccessChime()
                                onRecordXpBonus(20)
                            } else {
                                onPlayErrorTone()
                            }
                        }
                        .padding(horizontal = 12.dp, vertical = 9.dp),
                ) {
                    Text(text = opt, style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold), color = CadenceOnSurface, maxLines = 2, overflow = TextOverflow.Ellipsis)
                }
            }
            if (verified != null) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(text = activeQuiz.explanation, style = MaterialTheme.typography.bodySmall, color = if (verified == true) CadenceEmerald else CadenceAmberGold)
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedButton(
                    onClick = {
                        haptics.keyTap()
                        quizIdx += 1
                    },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text("Next Set-Theory Question", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold))
                }
            }
        }
    }
}
