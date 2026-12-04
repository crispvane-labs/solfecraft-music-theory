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
import androidx.compose.foundation.layout.fillMaxSize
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import au.curatedtech.musictheorymaster.model.InstrumentFamily
import au.curatedtech.musictheorymaster.model.OrchestralInstrumentCatalog
import au.curatedtech.musictheorymaster.model.OrchestralInstrumentSpec
import au.curatedtech.musictheorymaster.model.SatbVoiceLeadingEngine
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
fun InstrumentAtlasSection(
    onPlaySequence: (List<List<Int>>, Int) -> Unit = { _, _ -> },
    onPlaySuccessChime: () -> Unit = {},
    onPlayErrorTone: () -> Unit = {},
    onRecordXpBonus: (Int) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val haptics = rememberCadenceHaptics()
    var selectedFamily by remember { mutableStateOf(InstrumentFamily.All) }
    val filtered = remember(selectedFamily) {
        if (selectedFamily == InstrumentFamily.All) {
            OrchestralInstrumentCatalog.instruments
        } else {
            OrchestralInstrumentCatalog.instruments.filter { it.family == selectedFamily }
        }
    }
    var selectedId by remember(selectedFamily) {
        mutableStateOf(filtered.first().id)
    }
    val instrument: OrchestralInstrumentSpec = remember(selectedId, filtered) {
        filtered.firstOrNull { it.id == selectedId } ?: filtered.first()
    }

    var quizIdx by remember { mutableIntStateOf(0) }
    val question = OrchestralInstrumentCatalog.scoreReadingQuestions[
        quizIdx.coerceIn(0, OrchestralInstrumentCatalog.scoreReadingQuestions.lastIndex),
    ]
    var selectedAnswer by remember(quizIdx) { mutableStateOf<Int?>(null) }
    var atlasSubTab by remember { mutableIntStateOf(0) }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                listOf("Orchestra Atlas", "Brass Valves & Slide").forEachIndexed { idx, label ->
                    val selected = atlasSubTab == idx
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (selected) CadenceSelectedTint else CadenceSurfaceFloating)
                            .border(1.dp, if (selected) CadencePrimary else CadenceCardBorder, RoundedCornerShape(10.dp))
                            .clickable {
                                haptics.keyTap()
                                atlasSubTab = idx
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
            val percSel = atlasSubTab == 2
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (percSel) CadenceSelectedTint else CadenceSurfaceFloating)
                    .border(1.dp, if (percSel) CadencePrimary else CadenceCardBorder, RoundedCornerShape(10.dp))
                    .clickable {
                        haptics.keyTap()
                        atlasSubTab = 2
                    }
                    .padding(horizontal = 8.dp, vertical = 9.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "Percussion & Timpani",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.5.sp, fontWeight = FontWeight.Bold),
                    color = if (percSel) CadencePrimary else CadenceOnSurfaceVariant,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }

        if (atlasSubTab == 1) {
            BrassAcousticsSection(
                onPlaySequence = onPlaySequence,
                onPlaySuccessChime = onPlaySuccessChime,
                onPlayErrorTone = onPlayErrorTone,
                onRecordXpBonus = onRecordXpBonus,
            )
            return@Column
        }

        if (atlasSubTab == 2) {
            PercussionTimpaniSection(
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
                        text = "ORCHESTRAL INSTRUMENT ATLAS",
                        style = MaterialTheme.typography.labelSmall.copy(
                            letterSpacing = 0.8.sp,
                            fontWeight = FontWeight.Bold,
                        ),
                        color = CadenceSecondary,
                    )
                    Text(
                        text = instrument.name,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = CadenceOnSurface,
                    )
                }
                CadenceTagChip(
                    text = instrument.clefLabel,
                    accent = CadenceAmberGold,
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Family Filter Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                InstrumentFamily.entries.forEach { family ->
                    val selected = family == selectedFamily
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
                                selectedFamily = family
                            }
                            .padding(horizontal = 11.dp, vertical = 6.dp),
                    ) {
                        Text(
                            text = family.label,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = if (selected) CadencePrimary else CadenceOnSurfaceVariant,
                            maxLines = 1,
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Instrument selector pills
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                filtered.forEach { item ->
                    val selected = item.id == instrument.id
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (selected) CadenceSecondary.copy(alpha = 0.16f) else CadenceSurfaceRecessed)
                            .border(
                                1.dp,
                                if (selected) CadenceSecondary else CadenceCardBorder,
                                RoundedCornerShape(8.dp),
                            )
                            .clickable {
                                haptics.keyTap()
                                selectedId = item.id
                            }
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                    ) {
                        Text(
                            text = item.name,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = if (selected) CadenceSecondary else CadenceOnSurfaceVariant,
                            maxLines = 1,
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            InstrumentRangeAxisCanvas(instrument = instrument)

            Spacer(modifier = Modifier.height(10.dp))

            // Concert vs Written detail rows
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(CadenceSurfaceRecessed)
                    .border(1.dp, CadenceCardBorder, RoundedCornerShape(10.dp))
                    .padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Sounding (Concert): ${SatbVoiceLeadingEngine.noteLabel(instrument.concertLowMidi)} – ${SatbVoiceLeadingEngine.noteLabel(instrument.concertHighMidi)}",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = CadencePrimary,
                    )
                    CadenceTagChip(
                        text = instrument.transpositionLabel,
                        accent = CadenceSecondary,
                    )
                }
                Text(
                    text = "Written Score Range: ${SatbVoiceLeadingEngine.noteLabel(instrument.writtenLowMidi)} – ${SatbVoiceLeadingEngine.noteLabel(instrument.writtenHighMidi)}",
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                    color = CadenceOnSurface,
                )
                Text(
                    text = "Sweet-Spot Tessitura: ${SatbVoiceLeadingEngine.noteLabel(instrument.sweetSpotLowMidi)} – ${SatbVoiceLeadingEngine.noteLabel(instrument.sweetSpotHighMidi)}",
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                    color = CadenceEmerald,
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = instrument.orchestrationTip,
                    style = MaterialTheme.typography.bodySmall,
                    color = CadenceOnSurfaceVariant,
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Button(
                onClick = {
                    haptics.keyTap()
                    val notes = listOf(
                        instrument.concertLowMidi,
                        instrument.sweetSpotLowMidi,
                        instrument.sweetSpotHighMidi,
                        instrument.concertHighMidi,
                    ).map { listOf(it.coerceIn(24, 108)) }
                    onPlaySequence(notes, 480)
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
                    text = "Audition Low → Sweet → High",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }

        // 8Q Orchestral Score-Reading Quiz
        CadenceCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "SCORE-READING DRILL (${quizIdx + 1}/${OrchestralInstrumentCatalog.scoreReadingQuestions.size})",
                    style = MaterialTheme.typography.labelSmall.copy(
                        letterSpacing = 0.8.sp,
                        fontWeight = FontWeight.Bold,
                    ),
                    color = CadenceAmberGold,
                )
                Text(
                    text = "Hear Interval",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = CadenceSecondary,
                    modifier = Modifier.clickable {
                        haptics.keyTap()
                        onPlaySequence(question.auditionMidis.map { listOf(it) }, 520)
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
                    text = (if (isCorrect) "Correct (+20 XP): " else "Orchestration Note: ") + question.explanation,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (isCorrect) CadenceEmerald else CadenceAmberGold,
                )
                Spacer(modifier = Modifier.height(8.dp))
                Button(
                    onClick = {
                        haptics.keyTap()
                        quizIdx = (quizIdx + 1) % OrchestralInstrumentCatalog.scoreReadingQuestions.size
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
                        text = "Next Score Question",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    )
                }
            }
        }
    }
}

@Composable
private fun InstrumentRangeAxisCanvas(
    instrument: OrchestralInstrumentSpec,
) {
    val axisMinMidi = 24f // C1
    val axisMaxMidi = 108f // C8
    val axisSpan = axisMaxMidi - axisMinMidi

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(11.dp))
            .background(CadenceSurfaceContainerLowest)
            .border(1.dp, CadenceCardBorder, RoundedCornerShape(11.dp))
            .semantics {
                contentDescription = "Instrument concert range chart for ${instrument.name}"
            }
            .padding(horizontal = 10.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            listOf("C1", "C2", "C3", "C4", "C5", "C6", "C7", "C8").forEach { oct ->
                Text(
                    text = oct,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 10.sp,
                        fontWeight = if (oct == "C4") FontWeight.Bold else FontWeight.Medium,
                    ),
                    color = if (oct == "C4") CadenceAmberGold else CadenceOnSurfaceVariant,
                )
            }
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(42.dp),
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                fun xFor(midi: Int): Float = (((midi - axisMinMidi) / axisSpan).coerceIn(0f, 1f)) * w

                // Full piano span track
                drawRoundRect(
                    color = CadenceStaveLine.copy(alpha = 0.2f),
                    topLeft = Offset(0f, h * 0.22f),
                    size = Size(w, h * 0.56f),
                    cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx()),
                )

                // C-octave grid markers
                for (octMidi in 24..108 step 12) {
                    val tx = xFor(octMidi)
                    val isMiddleC = octMidi == 60
                    drawLine(
                        color = if (isMiddleC) CadenceAmberGold.copy(alpha = 0.85f) else CadenceStaveLine.copy(alpha = 0.35f),
                        start = Offset(tx, 0f),
                        end = Offset(tx, h),
                        strokeWidth = if (isMiddleC) 1.8.dp.toPx() else 1.dp.toPx(),
                    )
                }

                // Full playable concert range
                val lowX = xFor(instrument.concertLowMidi)
                val highX = xFor(instrument.concertHighMidi)
                drawRoundRect(
                    color = CadencePrimary.copy(alpha = 0.38f),
                    topLeft = Offset(lowX, h * 0.24f),
                    size = Size((highX - lowX).coerceAtLeast(6.dp.toPx()), h * 0.52f),
                    cornerRadius = CornerRadius(5.dp.toPx(), 5.dp.toPx()),
                )

                // Sweet-spot glowing tessitura
                val swLowX = xFor(instrument.sweetSpotLowMidi)
                val swHighX = xFor(instrument.sweetSpotHighMidi)
                drawRoundRect(
                    color = CadenceEmerald,
                    topLeft = Offset(swLowX, h * 0.30f),
                    size = Size((swHighX - swLowX).coerceAtLeast(6.dp.toPx()), h * 0.40f),
                    cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx()),
                )
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text("■ Full Range", style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp), color = CadencePrimary)
            Text("■ Sweet Spot", style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp), color = CadenceEmerald)
            Text("| Middle C4", style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp), color = CadenceAmberGold)
        }
    }
}
