package au.curatedtech.musictheorymaster.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import au.curatedtech.musictheorymaster.audio.MetronomeTimeSignature
import au.curatedtech.musictheorymaster.model.RhythmEvent
import au.curatedtech.musictheorymaster.model.RhythmEventKind
import au.curatedtech.musictheorymaster.model.RhythmPattern
import au.curatedtech.musictheorymaster.model.TapJudgment
import au.curatedtech.musictheorymaster.ui.theme.CadenceAmberGold
import au.curatedtech.musictheorymaster.ui.theme.CadenceCardBorder
import au.curatedtech.musictheorymaster.ui.theme.CadenceEmerald
import au.curatedtech.musictheorymaster.ui.theme.CadenceErrorVivid
import au.curatedtech.musictheorymaster.ui.theme.CadenceOnSurface
import au.curatedtech.musictheorymaster.ui.theme.CadenceOnSurfaceVariant
import au.curatedtech.musictheorymaster.ui.theme.CadenceOutline
import au.curatedtech.musictheorymaster.ui.theme.CadencePrimary
import au.curatedtech.musictheorymaster.ui.theme.CadenceSecondary
import au.curatedtech.musictheorymaster.ui.theme.CadenceSurfaceFloating
import au.curatedtech.musictheorymaster.ui.theme.CadenceSurfaceRecessed
import kotlin.math.floor

@Composable
fun RhythmNotationCanvas(
    pattern: RhythmPattern,
    playheadBeat: Float?,
    evaluationsByBeat: Map<Double, TapJudgment> = emptyMap(),
    concealNotation: Boolean = false,
    modifier: Modifier = Modifier,
) {
    val measureCount = pattern.measureCount.coerceAtLeast(1)
    val beatsPerBar = pattern.meter.beatsPerMeasure.toDouble().coerceAtLeast(1.0)
    val meterParts = pattern.meter.label.split("/")
    val numerator = meterParts.getOrElse(0) { "4" }
    val denominator = meterParts.getOrElse(1) { "4" }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(CadenceSurfaceRecessed)
            .border(1.dp, CadenceCardBorder, RoundedCornerShape(14.dp))
            .semantics {
                contentDescription = "Rhythm notation staff in ${pattern.meter.label} time for ${pattern.title}"
            }
            .padding(horizontal = 10.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(if (measureCount > 1) 8.dp else 0.dp),
    ) {
        for (barIndex in 0 until measureCount) {
            val barStart = barIndex * beatsPerBar
            val barEnd = (barIndex + 1) * beatsPerBar
            val barEvents = pattern.events.filter {
                it.beatOffset >= barStart - 1e-6 && it.beatOffset < barEnd - 1e-6
            }
            val localPlayheadBeat = playheadBeat?.let { beat ->
                val b = beat.toDouble()
                when {
                    measureCount == 1 -> b.toFloat()
                    b >= barStart && b < barEnd -> (b - barStart).toFloat()
                    barIndex == measureCount - 1 && b >= barEnd -> beatsPerBar.toFloat()
                    else -> null
                }
            }

            if (measureCount > 1) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "BAR ${barIndex + 1}",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 0.8.sp,
                        ),
                        color = if (localPlayheadBeat != null) CadenceSecondary else CadenceOnSurfaceVariant,
                    )
                }
            }

            SingleMeasureRhythmRow(
                meter = pattern.meter,
                numerator = numerator,
                denominator = denominator,
                showTimeSignature = barIndex == 0,
                isLastMeasure = barIndex == measureCount - 1,
                barStartBeat = barStart,
                events = barEvents,
                playheadBeat = localPlayheadBeat,
                evaluationsByBeat = evaluationsByBeat,
                concealNotation = concealNotation,
                showConcealBanner = concealNotation && barIndex == 0,
            )
        }
    }
}

@Composable
private fun SingleMeasureRhythmRow(
    meter: MetronomeTimeSignature,
    numerator: String,
    denominator: String,
    showTimeSignature: Boolean,
    isLastMeasure: Boolean,
    barStartBeat: Double,
    events: List<RhythmEvent>,
    playheadBeat: Float?,
    evaluationsByBeat: Map<Double, TapJudgment>,
    concealNotation: Boolean,
    showConcealBanner: Boolean,
) {
    val beatsPerBar = meter.beatsPerMeasure.toDouble().coerceAtLeast(1.0)
    val beamGroups = computeBeamGroups(events, RhythmEventKind.EighthNote, meter, barStartBeat)
    val tripletGroups = computeBeamGroups(events, RhythmEventKind.EighthTriplet, meter, barStartBeat)
    val sixteenthGroups = computeBeamGroups(events, RhythmEventKind.SixteenthNote, meter, barStartBeat)
    val dottedSixteenthPairs = computeDottedEighthPairs(events, meter, barStartBeat)
    val textMeasurer = rememberTextMeasurer()
    val tripletLabelStyle = MaterialTheme.typography.labelSmall.copy(
        fontSize = 10.sp,
        fontWeight = FontWeight.ExtraBold,
    )

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (showTimeSignature) {
            Column(
                modifier = Modifier
                    .width(32.dp)
                    .height(92.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Text(
                    text = numerator,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontSize = if (numerator.length >= 2) 15.sp else 17.sp,
                        lineHeight = 18.sp,
                        fontWeight = FontWeight.ExtraBold,
                    ),
                    color = CadenceSecondary,
                    maxLines = 1,
                )
                Box(
                    modifier = Modifier
                        .width(14.dp)
                        .height(1.5.dp)
                        .background(CadenceCardBorder),
                )
                Text(
                    text = denominator,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontSize = 17.sp,
                        lineHeight = 18.sp,
                        fontWeight = FontWeight.ExtraBold,
                    ),
                    color = CadencePrimary,
                    maxLines = 1,
                )
            }
        } else {
            Box(modifier = Modifier.width(32.dp))
        }

        // Vector Rhythm Staff + Aligned Count Labels
        Column(modifier = Modifier.weight(1f)) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(74.dp),
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val leftPad = 14.dp.toPx()
                    val rightPad = 14.dp.toPx()
                    val usableWidth = (size.width - leftPad - rightPad).coerceAtLeast(1f)
                    val staffY = size.height * 0.68f
                    val stemHeight = 34.dp.toPx()
                    val stemTopY = staffY - stemHeight
                    val headWidth = 12.dp.toPx()
                    val headHeight = 8.4.dp.toPx()
                    val stemOffsetX = 4.6.dp.toPx()

                    fun beatToX(localBeat: Double): Float =
                        leftPad + ((localBeat / beatsPerBar).toFloat() * usableWidth)

                    // Percussion single-line staff & barlines
                    drawLine(
                        color = CadenceOutline.copy(alpha = 0.5f),
                        start = Offset(leftPad - 4.dp.toPx(), staffY),
                        end = Offset(size.width - rightPad + 4.dp.toPx(), staffY),
                        strokeWidth = 1.5.dp.toPx(),
                    )
                    drawLine(
                        color = CadenceCardBorder,
                        start = Offset(leftPad - 4.dp.toPx(), stemTopY + 8.dp.toPx()),
                        end = Offset(leftPad - 4.dp.toPx(), staffY + 12.dp.toPx()),
                        strokeWidth = 1.8.dp.toPx(),
                    )
                    val endBarX = size.width - rightPad + 4.dp.toPx()
                    drawLine(
                        color = CadencePrimary.copy(alpha = 0.6f),
                        start = Offset(endBarX, stemTopY + 8.dp.toPx()),
                        end = Offset(endBarX, staffY + 12.dp.toPx()),
                        strokeWidth = if (isLastMeasure) 2.6.dp.toPx() else 1.8.dp.toPx(),
                    )
                    if (isLastMeasure) {
                        drawLine(
                            color = CadencePrimary.copy(alpha = 0.35f),
                            start = Offset(endBarX - 4.dp.toPx(), stemTopY + 8.dp.toPx()),
                            end = Offset(endBarX - 4.dp.toPx(), staffY + 12.dp.toPx()),
                            strokeWidth = 1.2.dp.toPx(),
                        )
                    }

                    // Subtle internal beat dividers
                    for (beat in 1 until meter.beatsPerMeasure) {
                        val bx = beatToX(beat.toDouble())
                        val isSecondary = beat in meter.secondaryAccentBeats
                        val halfTick = if (isSecondary) 10.dp.toPx() else 6.dp.toPx()
                        drawLine(
                            color = if (isSecondary) {
                                CadencePrimary.copy(alpha = 0.42f)
                            } else {
                                CadenceOutline.copy(alpha = 0.28f)
                            },
                            start = Offset(bx, staffY - halfTick),
                            end = Offset(bx, staffY + halfTick),
                            strokeWidth = 1.2.dp.toPx(),
                        )
                    }

                    if (!concealNotation) {
                        val beamedEventIndices = mutableSetOf<Int>()

                        fun beamColorForGroup(group: List<Int>): Color {
                            val groupColors = group.map { idx ->
                                eventColor(events[idx], evaluationsByBeat[events[idx].beatOffset])
                            }.distinct()
                            return if (groupColors.size == 1) groupColors.first() else CadenceOnSurface
                        }

                        // Primary beams for 8th notes
                        beamGroups.forEach { group ->
                            if (group.size >= 2) {
                                beamedEventIndices.addAll(group)
                                val startX = beatToX(events[group.first()].beatOffset - barStartBeat) + stemOffsetX
                                val endX = beatToX(events[group.last()].beatOffset - barStartBeat) + stemOffsetX
                                drawLine(
                                    color = beamColorForGroup(group),
                                    start = Offset(startX - 0.8.dp.toPx(), stemTopY),
                                    end = Offset(endX + 0.8.dp.toPx(), stemTopY),
                                    strokeWidth = 3.8.dp.toPx(),
                                    cap = StrokeCap.Butt,
                                )
                            }
                        }

                        // Beams & tuplet bracket ("3") for Eighth Triplets
                        tripletGroups.forEach { group ->
                            if (group.size >= 2) {
                                beamedEventIndices.addAll(group)
                                val startX = beatToX(events[group.first()].beatOffset - barStartBeat) + stemOffsetX
                                val endX = beatToX(events[group.last()].beatOffset - barStartBeat) + stemOffsetX
                                val color = beamColorForGroup(group)
                                drawLine(
                                    color = color,
                                    start = Offset(startX - 0.8.dp.toPx(), stemTopY),
                                    end = Offset(endX + 0.8.dp.toPx(), stemTopY),
                                    strokeWidth = 3.5.dp.toPx(),
                                    cap = StrokeCap.Butt,
                                )
                                if (group.size == 3) {
                                    val bracketY = stemTopY - 7.dp.toPx()
                                    val midX = (startX + endX) / 2f
                                    drawLine(color = color.copy(alpha = 0.85f), start = Offset(startX, bracketY + 3.dp.toPx()), end = Offset(startX, bracketY), strokeWidth = 1.2.dp.toPx())
                                    drawLine(color = color.copy(alpha = 0.85f), start = Offset(startX, bracketY), end = Offset(midX - 7.dp.toPx(), bracketY), strokeWidth = 1.2.dp.toPx())
                                    drawLine(color = color.copy(alpha = 0.85f), start = Offset(midX + 7.dp.toPx(), bracketY), end = Offset(endX, bracketY), strokeWidth = 1.2.dp.toPx())
                                    drawLine(color = color.copy(alpha = 0.85f), start = Offset(endX, bracketY), end = Offset(endX, bracketY + 3.dp.toPx()), strokeWidth = 1.2.dp.toPx())
                                    val measured = textMeasurer.measure("3", style = tripletLabelStyle)
                                    drawText(
                                        textLayoutResult = measured,
                                        color = color,
                                        topLeft = Offset(
                                            midX - measured.size.width / 2f,
                                            bracketY - measured.size.height / 2f - 1.dp.toPx(),
                                        ),
                                    )
                                }
                            }
                        }

                        // Double beams for 16th-note groups
                        sixteenthGroups.forEach { group ->
                            if (group.size >= 2) {
                                beamedEventIndices.addAll(group)
                                val startX = beatToX(events[group.first()].beatOffset - barStartBeat) + stemOffsetX
                                val endX = beatToX(events[group.last()].beatOffset - barStartBeat) + stemOffsetX
                                val color = beamColorForGroup(group)
                                drawLine(
                                    color = color,
                                    start = Offset(startX - 0.8.dp.toPx(), stemTopY),
                                    end = Offset(endX + 0.8.dp.toPx(), stemTopY),
                                    strokeWidth = 3.5.dp.toPx(),
                                    cap = StrokeCap.Butt,
                                )
                                drawLine(
                                    color = color,
                                    start = Offset(startX - 0.8.dp.toPx(), stemTopY + 5.5.dp.toPx()),
                                    end = Offset(endX + 0.8.dp.toPx(), stemTopY + 5.5.dp.toPx()),
                                    strokeWidth = 3.2.dp.toPx(),
                                    cap = StrokeCap.Butt,
                                )
                            }
                        }

                        // Dotted-8th + 16th pairs (primary beam + inward 16th stub)
                        dottedSixteenthPairs.forEach { (dottedIdx, sixIdx) ->
                            beamedEventIndices.add(dottedIdx)
                            beamedEventIndices.add(sixIdx)
                            val startX = beatToX(events[dottedIdx].beatOffset - barStartBeat) + stemOffsetX
                            val endX = beatToX(events[sixIdx].beatOffset - barStartBeat) + stemOffsetX
                            val color = beamColorForGroup(listOf(dottedIdx, sixIdx))
                            drawLine(
                                color = color,
                                start = Offset(startX - 0.8.dp.toPx(), stemTopY),
                                end = Offset(endX + 0.8.dp.toPx(), stemTopY),
                                strokeWidth = 3.5.dp.toPx(),
                                cap = StrokeCap.Butt,
                            )
                            val stubLen = ((endX - startX) * 0.36f).coerceIn(6.dp.toPx(), 14.dp.toPx())
                            drawLine(
                                color = color,
                                start = Offset(endX - stubLen, stemTopY + 5.5.dp.toPx()),
                                end = Offset(endX + 0.8.dp.toPx(), stemTopY + 5.5.dp.toPx()),
                                strokeWidth = 3.2.dp.toPx(),
                                cap = StrokeCap.Butt,
                            )
                        }

                        // Draw notes and rests
                        events.forEachIndexed { idx, event ->
                            val cx = beatToX(event.beatOffset - barStartBeat)
                            val color = eventColor(event, evaluationsByBeat[event.beatOffset])

                            when (event.kind) {
                                RhythmEventKind.QuarterRest -> {
                                    val zigPath = Path().apply {
                                        moveTo(cx - 2.dp.toPx(), staffY - 12.dp.toPx())
                                        lineTo(cx + 3.5.dp.toPx(), staffY - 5.dp.toPx())
                                        lineTo(cx - 3.dp.toPx(), staffY + 1.dp.toPx())
                                        lineTo(cx + 3.dp.toPx(), staffY + 7.dp.toPx())
                                        lineTo(cx - 1.5.dp.toPx(), staffY + 11.dp.toPx())
                                    }
                                    drawPath(
                                        path = zigPath,
                                        color = color,
                                        style = Stroke(
                                            width = 2.2.dp.toPx(),
                                            cap = StrokeCap.Round,
                                            join = StrokeJoin.Round,
                                        ),
                                    )
                                }

                                RhythmEventKind.EighthRest -> {
                                    drawCircle(
                                        color = color,
                                        radius = 2.4.dp.toPx(),
                                        center = Offset(cx - 3.dp.toPx(), staffY - 5.dp.toPx()),
                                    )
                                    drawLine(
                                        color = color,
                                        start = Offset(cx + 3.dp.toPx(), staffY - 7.dp.toPx()),
                                        end = Offset(cx - 2.dp.toPx(), staffY + 8.dp.toPx()),
                                        strokeWidth = 2.0.dp.toPx(),
                                        cap = StrokeCap.Round,
                                    )
                                }

                                RhythmEventKind.HalfNote,
                                RhythmEventKind.DottedQuarter,
                                RhythmEventKind.QuarterNote,
                                RhythmEventKind.DottedEighth,
                                RhythmEventKind.EighthNote,
                                RhythmEventKind.EighthTriplet,
                                RhythmEventKind.SixteenthNote, -> {
                                    val isHollow = event.kind == RhythmEventKind.HalfNote
                                    rotate(degrees = -18f, pivot = Offset(cx, staffY)) {
                                        drawOval(
                                            color = color,
                                            topLeft = Offset(cx - headWidth / 2f, staffY - headHeight / 2f),
                                            size = Size(headWidth, headHeight),
                                            style = if (isHollow) Stroke(width = 2.0.dp.toPx()) else Fill,
                                        )
                                    }
                                    val stemX = cx + stemOffsetX
                                    drawLine(
                                        color = color,
                                        start = Offset(stemX, staffY - 1.5.dp.toPx()),
                                        end = Offset(stemX, stemTopY),
                                        strokeWidth = 1.9.dp.toPx(),
                                        cap = StrokeCap.Round,
                                    )
                                    if (event.kind == RhythmEventKind.DottedQuarter || event.kind == RhythmEventKind.DottedEighth) {
                                        drawCircle(
                                            color = color,
                                            radius = 2.2.dp.toPx(),
                                            center = Offset(cx + 9.5.dp.toPx(), staffY - 3.5.dp.toPx()),
                                        )
                                    }
                                    if ((event.kind == RhythmEventKind.EighthNote || event.kind == RhythmEventKind.EighthTriplet || event.kind == RhythmEventKind.DottedEighth || event.kind == RhythmEventKind.SixteenthNote) && idx !in beamedEventIndices) {
                                        val flagPath = Path().apply {
                                            moveTo(stemX, stemTopY)
                                            quadraticTo(
                                                stemX + 8.dp.toPx(),
                                                stemTopY + 5.dp.toPx(),
                                                stemX + 5.dp.toPx(),
                                                stemTopY + 13.dp.toPx(),
                                            )
                                        }
                                        drawPath(
                                            path = flagPath,
                                            color = color,
                                            style = Stroke(width = 2.2.dp.toPx(), cap = StrokeCap.Round),
                                        )
                                        if (event.kind == RhythmEventKind.SixteenthNote) {
                                            val flag2 = Path().apply {
                                                moveTo(stemX, stemTopY + 6.dp.toPx())
                                                quadraticTo(
                                                    stemX + 8.dp.toPx(),
                                                    stemTopY + 11.dp.toPx(),
                                                    stemX + 5.dp.toPx(),
                                                    stemTopY + 19.dp.toPx(),
                                                )
                                            }
                                            drawPath(
                                                path = flag2,
                                                color = color,
                                                style = Stroke(width = 2.2.dp.toPx(), cap = StrokeCap.Round),
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Live animated sweep playhead
                    if (playheadBeat != null) {
                        val clampedBeat = playheadBeat.toDouble().coerceIn(0.0, beatsPerBar)
                        val px = beatToX(clampedBeat)
                        drawLine(
                            color = CadenceSecondary.copy(alpha = 0.25f),
                            start = Offset(px, 4.dp.toPx()),
                            end = Offset(px, size.height - 2.dp.toPx()),
                            strokeWidth = 7.dp.toPx(),
                            cap = StrokeCap.Round,
                        )
                        drawLine(
                            color = CadenceSecondary,
                            start = Offset(px, 4.dp.toPx()),
                            end = Offset(px, size.height - 2.dp.toPx()),
                            strokeWidth = 2.dp.toPx(),
                            cap = StrokeCap.Round,
                        )
                        drawCircle(
                            color = CadenceSecondary,
                            radius = 3.5.dp.toPx(),
                            center = Offset(px, 5.dp.toPx()),
                        )
                    }
                }

                if (showConcealBanner) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .clip(RoundedCornerShape(10.dp))
                            .background(CadenceSurfaceFloating.copy(alpha = 0.88f))
                            .border(1.dp, CadencePrimary.copy(alpha = 0.45f), RoundedCornerShape(10.dp))
                            .padding(horizontal = 12.dp, vertical = 5.dp),
                    ) {
                        Text(
                            text = "Hidden Rhythm • Listen & Tap Back",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = CadencePrimary,
                        )
                    }
                }
            }

            // Aligned Count Labels underneath the staff
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(18.dp),
            ) {
                val leftPad = 14.dp
                val rightPad = 14.dp
                val usableWidth = (maxWidth - leftPad - rightPad).coerceAtLeast(1.dp)
                if (concealNotation) {
                    for (beat in 0 until meter.beatsPerMeasure) {
                        val centerDp = leftPad + usableWidth * (beat.toDouble() / beatsPerBar).toFloat()
                        Text(
                            text = "?",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                            ),
                            color = CadencePrimary.copy(alpha = 0.8f),
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .offset(x = (centerDp - 12.dp).coerceIn(0.dp, (maxWidth - 24.dp).coerceAtLeast(0.dp)))
                                .width(24.dp),
                        )
                    }
                } else {
                    events.forEach { event ->
                        val localBeat = (event.beatOffset - barStartBeat).coerceAtLeast(0.0)
                        val centerDp = leftPad + usableWidth * (localBeat / beatsPerBar).toFloat()
                        val labelColor = when (evaluationsByBeat[event.beatOffset]) {
                            TapJudgment.Perfect -> CadenceEmerald
                            TapJudgment.Good -> CadenceSecondary
                            TapJudgment.Early, TapJudgment.Late -> CadenceAmberGold
                            TapJudgment.Miss -> CadenceErrorVivid
                            null -> if (event.isRest) CadenceOutline else CadenceOnSurfaceVariant
                        }
                        Text(
                            text = event.countLabel,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                            ),
                            color = labelColor,
                            textAlign = TextAlign.Center,
                            maxLines = 1,
                            modifier = Modifier
                                .offset(x = (centerDp - 13.dp).coerceIn(0.dp, (maxWidth - 26.dp).coerceAtLeast(0.dp)))
                                .width(26.dp),
                        )
                    }
                }
            }
        }
    }
}

private fun eventColor(
    event: RhythmEvent,
    judgment: TapJudgment?,
): Color = when (judgment) {
    TapJudgment.Perfect -> CadenceEmerald
    TapJudgment.Good -> CadenceSecondary
    TapJudgment.Early, TapJudgment.Late -> CadenceAmberGold
    TapJudgment.Miss -> CadenceErrorVivid
    null -> if (event.isRest) CadenceOutline else CadenceOnSurface
}

private fun beamBucketFor(
    localOffset: Double,
    meter: MetronomeTimeSignature,
): Int {
    val safeOffset = localOffset + 1e-6
    return when (meter) {
        MetronomeTimeSignature.SixEight,
        MetronomeTimeSignature.NineEight,
        MetronomeTimeSignature.TwelveEight -> floor(safeOffset / 3.0).toInt()
        MetronomeTimeSignature.SevenEight -> when {
            safeOffset < 2.0 -> 0
            safeOffset < 4.0 -> 1
            else -> 2
        }
        else -> floor(safeOffset).toInt()
    }
}

private fun computeBeamGroups(
    events: List<RhythmEvent>,
    targetKind: RhythmEventKind,
    meter: MetronomeTimeSignature,
    barStartBeat: Double = 0.0,
): List<List<Int>> {
    val groups = mutableListOf<MutableList<Int>>()
    events.forEachIndexed { idx, event ->
        if (event.kind != targetKind) {
            if (groups.lastOrNull()?.isNotEmpty() == true) {
                groups.add(mutableListOf())
            }
            return@forEachIndexed
        }
        val localOffset = (event.beatOffset - barStartBeat).coerceAtLeast(0.0)
        val bucket = beamBucketFor(localOffset, meter)
        val currentGroup = groups.lastOrNull()
        val prevIdx = currentGroup?.lastOrNull()
        val prevBucket = if (prevIdx != null) {
            val prevOffset = (events[prevIdx].beatOffset - barStartBeat).coerceAtLeast(0.0)
            beamBucketFor(prevOffset, meter)
        } else {
            null
        }
        if (currentGroup == null || currentGroup.isEmpty() || prevBucket != bucket) {
            groups.add(mutableListOf(idx))
        } else {
            currentGroup.add(idx)
        }
    }
    return groups.filter { it.size >= 2 }
}

private fun computeDottedEighthPairs(
    events: List<RhythmEvent>,
    meter: MetronomeTimeSignature,
    barStartBeat: Double = 0.0,
): List<Pair<Int, Int>> {
    if (meter.isEighthSubdivisionMeter) return emptyList()
    val pairs = mutableListOf<Pair<Int, Int>>()
    for (idx in 0 until events.lastIndex) {
        val first = events[idx]
        val second = events[idx + 1]
        if (first.kind == RhythmEventKind.DottedEighth && second.kind == RhythmEventKind.SixteenthNote) {
            val beatA = floor((first.beatOffset - barStartBeat).coerceAtLeast(0.0) + 1e-6).toInt()
            val beatB = floor((second.beatOffset - barStartBeat).coerceAtLeast(0.0) + 1e-6).toInt()
            if (beatA == beatB) {
                pairs.add(idx to (idx + 1))
            }
        }
    }
    return pairs
}
