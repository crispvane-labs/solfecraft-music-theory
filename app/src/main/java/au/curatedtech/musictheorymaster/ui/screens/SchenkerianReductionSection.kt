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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import au.curatedtech.musictheorymaster.model.ReductionLevel
import au.curatedtech.musictheorymaster.model.SchenkerianReductionEngine
import au.curatedtech.musictheorymaster.model.StructuralEvent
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

@Composable
fun SchenkerianReductionSection(
    onPlayProgression: (List<List<Int>>, Int) -> Unit = { _, _ -> },
    onPlaySuccessChime: () -> Unit = {},
    onPlayErrorTone: () -> Unit = {},
    onRecordXpBonus: (Int) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val haptics = rememberCadenceHaptics()
    var excerptIdx by remember { mutableIntStateOf(0) }
    var level by remember { mutableStateOf(ReductionLevel.Middleground) }

    val excerpt = SchenkerianReductionEngine.excerpts[
        excerptIdx.coerceIn(0, SchenkerianReductionEngine.excerpts.lastIndex),
    ]
    val events = remember(excerpt, level) {
        SchenkerianReductionEngine.eventsFor(excerpt, level)
    }

    var quizIdx by remember { mutableIntStateOf(0) }
    val question = SchenkerianReductionEngine.quizQuestions[
        quizIdx.coerceIn(0, SchenkerianReductionEngine.quizQuestions.lastIndex),
    ]
    var selectedAnswer by remember(quizIdx) { mutableStateOf<Int?>(null) }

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
                        text = "SCHENKERIAN REDUCTION LAB",
                        style = MaterialTheme.typography.labelSmall.copy(
                            letterSpacing = 0.8.sp,
                            fontWeight = FontWeight.Bold,
                        ),
                        color = CadenceSecondary,
                    )
                    Text(
                        text = excerpt.title,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = CadenceOnSurface,
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                CadenceTagChip(text = level.shortLabel, accent = CadenceAmberGold)
            }

            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "${excerpt.composer} • ${excerpt.urlineSummary}",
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
                SchenkerianReductionEngine.excerpts.forEachIndexed { idx, ex ->
                    val selected = idx == excerptIdx
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(if (selected) CadenceSelectedTint else CadenceSurfaceFloating)
                            .border(1.dp, if (selected) CadencePrimary else CadenceCardBorder, CircleShape)
                            .clickable {
                                haptics.keyTap()
                                excerptIdx = idx
                            }
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                    ) {
                        Text(
                            text = ex.shortLabel,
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
                ReductionLevel.entries.forEach { lvl ->
                    val selected = lvl == level
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (selected) CadenceSelectedTint else CadenceSurfaceRecessed)
                            .border(1.dp, if (selected) CadencePrimary else CadenceCardBorder, RoundedCornerShape(8.dp))
                            .clickable {
                                haptics.keyTap()
                                level = lvl
                            }
                            .padding(vertical = 7.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = lvl.shortLabel,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = if (selected) CadencePrimary else CadenceOnSurfaceVariant,
                            maxLines = 1,
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            SchenkerGraphCanvas(events = events)

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Button(
                    onClick = {
                        haptics.confirm()
                        val stepMs = when (level) {
                            ReductionLevel.Foreground -> 340
                            ReductionLevel.Middleground -> 520
                            ReductionLevel.Background -> 760
                        }
                        onPlayProgression(SchenkerianReductionEngine.playbackSequence(excerpt, level), stepMs)
                        onRecordXpBonus(10)
                    },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = CadencePrimary, contentColor = CadenceOnPrimary),
                ) {
                    Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Hear Selected Level", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis)
                }
                OutlinedButton(
                    onClick = {
                        haptics.keyTap()
                        onPlayProgression(SchenkerianReductionEngine.compareAllLevelsSequence(excerpt), 420)
                    },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 10.dp),
                ) {
                    Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = null, modifier = Modifier.size(15.dp), tint = CadenceSecondary)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Compare Ursatz", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = CadenceSecondary, maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis)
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
                Text(
                    text = "STRUCTURAL ANALYSIS DRILL (${quizIdx + 1}/${SchenkerianReductionEngine.quizQuestions.size})",
                    style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.8.sp, fontWeight = FontWeight.Bold),
                    color = CadenceSecondary,
                )
                CadenceTagChip(text = "Ursatz", accent = CadencePrimary)
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = question.prompt,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                color = CadenceOnSurface,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                question.options.forEachIndexed { idx, opt ->
                    val chosen = selectedAnswer == idx
                    val revealed = selectedAnswer != null
                    val correct = idx == question.correctIndex
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(9.dp))
                            .background(if (chosen) CadenceSelectedTint else CadenceSurfaceRecessed)
                            .border(
                                1.dp,
                                when {
                                    revealed && correct -> CadenceEmerald
                                    revealed && chosen -> CadenceErrorVivid
                                    chosen -> CadencePrimary
                                    else -> CadenceCardBorder
                                },
                                RoundedCornerShape(9.dp),
                            )
                            .clickable(enabled = selectedAnswer == null) {
                                selectedAnswer = idx
                                if (idx == question.correctIndex) {
                                    haptics.confirm()
                                    onPlaySuccessChime()
                                    onRecordXpBonus(15)
                                } else {
                                    haptics.reject()
                                    onPlayErrorTone()
                                }
                            }
                            .padding(horizontal = 10.dp, vertical = 9.dp),
                    ) {
                        Text(
                            text = opt,
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                            color = if (revealed && correct) CadenceEmerald else CadenceOnSurface,
                        )
                    }
                }
            }
            if (selectedAnswer != null) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = question.explanation,
                    style = MaterialTheme.typography.bodySmall,
                    color = CadenceOnSurfaceVariant,
                )
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedButton(
                    onClick = {
                        haptics.keyTap()
                        quizIdx = (quizIdx + 1) % SchenkerianReductionEngine.quizQuestions.size
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                ) {
                    Text("Next Structural Question", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = CadenceSecondary)
                }
            }
        }
    }
}

@Composable
private fun SchenkerGraphCanvas(events: List<StructuralEvent>) {
    val measurer = rememberTextMeasurer()
    val primaryColor = CadencePrimary
    val goldColor = CadenceAmberGold
    val staveColor = CadenceStaveLine
    val textColor = CadenceOnSurface
    val subColor = CadenceSecondary

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(176.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(CadenceSurfaceContainerLowest)
            .border(1.dp, CadenceCardBorder, RoundedCornerShape(10.dp))
            .semantics { contentDescription = "Schenkerian structural graph showing ${events.size} events" }
            .padding(horizontal = 10.dp, vertical = 8.dp),
    ) {
        Canvas(modifier = Modifier.fillMaxWidth().height(160.dp)) {
            val w = size.width
            val trebleTop = 24.dp.toPx()
            val trebleBottom = 64.dp.toPx()
            val bassTop = 94.dp.toPx()
            val bassBottom = 134.dp.toPx()

            for (i in 0..4) {
                val ty = trebleTop + i * 10.dp.toPx()
                drawLine(staveColor.copy(alpha = 0.42f), Offset(8f, ty), Offset(w - 8f, ty), 1.dp.toPx())
                val by = bassTop + i * 10.dp.toPx()
                drawLine(staveColor.copy(alpha = 0.42f), Offset(8f, by), Offset(w - 8f, by), 1.dp.toPx())
            }

            if (events.isEmpty()) return@Canvas
            val urPoints = mutableListOf<Offset>()
            val xs = List(events.size) { idx ->
                val frac = if (events.size == 1) 0.5f else (idx.toFloat() / (events.size - 1).toFloat())
                w * (0.09f + frac * 0.82f)
            }

            events.forEachIndexed { idx, ev ->
                val x = xs[idx]
                val tFrac = ((ev.trebleMidi - 66).toFloat() / 20f).coerceIn(0f, 1f)
                val ty = trebleBottom - tFrac * (trebleBottom - trebleTop)
                val bFrac = ((ev.bassMidi - 38).toFloat() / 18f).coerceIn(0f, 1f)
                val by = bassBottom - bFrac * (bassBottom - bassTop)

                drawCircle(
                    color = if (ev.isUrlinie) goldColor else textColor.copy(alpha = 0.65f),
                    radius = if (ev.isUrlinie) 5.dp.toPx() else 3.4.dp.toPx(),
                    center = Offset(x, ty),
                )
                drawCircle(
                    color = subColor,
                    radius = 4.2.dp.toPx(),
                    center = Offset(x, by),
                )
                if (ev.isUrlinie) {
                    urPoints.add(Offset(x, ty))
                    drawLine(
                        color = goldColor.copy(alpha = 0.7f),
                        start = Offset(x, ty - 5.dp.toPx()),
                        end = Offset(x, 12.dp.toPx()),
                        strokeWidth = 1.6.dp.toPx(),
                    )
                    val caretMeas = measurer.measure(
                        text = ev.caretLabel,
                        style = TextStyle(fontSize = 9.5.sp, fontWeight = FontWeight.Bold, color = goldColor),
                    )
                    drawText(caretMeas, topLeft = Offset(x - caretMeas.size.width / 2f, 0f))
                }
                val romMeas = measurer.measure(
                    text = ev.romanLabel,
                    style = TextStyle(fontSize = 9.sp, fontWeight = FontWeight.SemiBold, color = subColor),
                )
                drawText(romMeas, topLeft = Offset(x - romMeas.size.width / 2f, bassBottom + 4.dp.toPx()))
            }

            // Structural Urlinie beam + underlying prolongation slur arc
            if (urPoints.size >= 2) {
                drawLine(
                    color = goldColor,
                    start = Offset(urPoints.first().x, 12.dp.toPx()),
                    end = Offset(urPoints.last().x, 12.dp.toPx()),
                    strokeWidth = 2.6.dp.toPx(),
                )
                val arcPath = Path().apply {
                    moveTo(urPoints.first().x, urPoints.first().y + 7.dp.toPx())
                    val midX = (urPoints.first().x + urPoints.last().x) * 0.5f
                    quadraticTo(midX, trebleBottom + 12.dp.toPx(), urPoints.last().x, urPoints.last().y + 7.dp.toPx())
                }
                drawPath(
                    path = arcPath,
                    color = primaryColor.copy(alpha = 0.75f),
                    style = Stroke(width = 1.6.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 5f))),
                )
            }
        }
    }
}
