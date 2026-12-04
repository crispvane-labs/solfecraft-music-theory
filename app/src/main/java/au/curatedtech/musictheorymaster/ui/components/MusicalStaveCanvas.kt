package au.curatedtech.musictheorymaster.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import au.curatedtech.musictheorymaster.model.MusicTheoryCatalog
import au.curatedtech.musictheorymaster.model.StaffClefMode
import au.curatedtech.musictheorymaster.model.StaffNoteCatalog
import au.curatedtech.musictheorymaster.model.StaffNotePlacement
import au.curatedtech.musictheorymaster.model.TheoryLesson
import au.curatedtech.musictheorymaster.ui.theme.CadenceAmberGold
import au.curatedtech.musictheorymaster.ui.theme.CadenceCardBorder
import au.curatedtech.musictheorymaster.ui.theme.CadenceEmerald
import au.curatedtech.musictheorymaster.ui.theme.CadenceErrorVivid
import au.curatedtech.musictheorymaster.ui.theme.CadenceIsLightTheme
import au.curatedtech.musictheorymaster.ui.theme.CadencePrimary
import au.curatedtech.musictheorymaster.ui.theme.CadencePrimaryContainer
import au.curatedtech.musictheorymaster.ui.theme.CadenceSecondary
import au.curatedtech.musictheorymaster.ui.theme.CadenceStaveBadgeFill
import au.curatedtech.musictheorymaster.ui.theme.CadenceStaveLine
import au.curatedtech.musictheorymaster.ui.theme.CadenceSurfaceContainerLowest
import au.curatedtech.musictheorymaster.ui.theme.JetBrainsMonoFontFamily
import au.curatedtech.musictheorymaster.ui.theme.MusicTheoryMasterTheme

private fun intervalCodeForSemitones(semitones: Int): String =
    when (semitones) {
        1 -> "H"
        2 -> "W"
        3 -> "m3"
        4 -> "M3"
        else -> "${semitones}st"
    }

private fun DrawScope.drawLedgerLinesIfNeeded(
    centerX: Float,
    diatonicOffset: Int,
    bottomLineY: Float,
    halfStepY: Float,
    color: Color,
) {
    val halfWidth = 12.dp.toPx()
    var off = -2
    while (off >= diatonicOffset) {
        val y = bottomLineY - off * halfStepY
        drawLine(
            color = color,
            start = Offset(centerX - halfWidth, y),
            end = Offset(centerX + halfWidth, y),
            strokeWidth = 1.4.dp.toPx(),
        )
        off -= 2
    }
    off = 10
    while (off <= diatonicOffset) {
        val y = bottomLineY - off * halfStepY
        drawLine(
            color = color,
            start = Offset(centerX - halfWidth, y),
            end = Offset(centerX + halfWidth, y),
            strokeWidth = 1.4.dp.toPx(),
        )
        off += 2
    }
}

private fun DrawScope.drawFiveStaffLines(
    startX: Float,
    endX: Float,
    topLineY: Float,
    lineGap: Float,
    alpha: Float = 0.36f,
) {
    for (line in 0..4) {
        val y = topLineY + line * lineGap
        drawLine(
            color = CadenceStaveLine.copy(alpha = alpha),
            start = Offset(startX, y),
            end = Offset(endX, y),
            strokeWidth = 1.2.dp.toPx(),
        )
    }
}

/**
 * Custom 5-line stave (Treble, Bass, or Grand Staff) that tracks the active theory lesson step
 * across any key, glowing built notes, dashed interval bracket, and live tapped note preview.
 */
@Composable
fun MusicalStaveCanvas(
    selectedNoteId: String?,
    stepIndex: Int = 1,
    lesson: TheoryLesson = MusicTheoryCatalog.lessonById("unit_3_major_scale"),
    clefMode: StaffClefMode = StaffClefMode.Treble,
    modifier: Modifier = Modifier,
) {
    val textMeasurer = rememberTextMeasurer()
    val monoSmall = MaterialTheme.typography.labelSmall.copy(
        fontFamily = JetBrainsMonoFontFamily,
        fontSize = 11.sp,
        fontWeight = FontWeight.Bold,
    )
    val steps = lesson.steps
    val isLessonDone = stepIndex >= steps.size
    val activeStep = steps.getOrNull(stepIndex.coerceIn(0, steps.lastIndex)) ?: steps.first()
    val spellingByNoteId = lesson.formulaNodes.associate { it.noteId to it.displayLabel }
    val isGrand = clefMode == StaffClefMode.GrandStaff
    val canvasHeight = if (isGrand) 268.dp else 184.dp

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(canvasHeight)
            .clip(RoundedCornerShape(12.dp))
            .background(CadenceSurfaceContainerLowest)
            .border(1.dp, CadenceCardBorder, RoundedCornerShape(12.dp))
            .semantics {
                contentDescription = "${clefMode.label} musical stave for ${lesson.title}, target note ${activeStep.targetNoteId}"
            }
            .padding(horizontal = 8.dp, vertical = 6.dp),
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val lineGap = if (isGrand) 9.8.dp.toPx() else 11.dp.toPx()
            val topLineY = if (isGrand) 48.dp.toPx() else 58.dp.toPx()
            val bottomLineY = topLineY + lineGap * 4f
            val halfStepY = lineGap * 0.5f

            val staffStartX = if (isGrand) w * 0.08f else w * 0.04f
            val staffEndX = w * 0.96f

            drawFiveStaffLines(staffStartX, staffEndX, topLineY, lineGap)

            val notePlacementClef = if (clefMode == StaffClefMode.GrandStaff) StaffClefMode.Treble else clefMode
            val clefCenterX = if (isGrand) w * 0.165f else w * 0.135f
            drawStaffClef(
                clefMode = notePlacementClef,
                centerX = clefCenterX,
                topLineY = topLineY,
                lineGap = lineGap,
                color = CadencePrimary,
            )

            val bassTopLineY = topLineY + lineGap * 4f + 56.dp.toPx()
            val bassBottomLineY = bassTopLineY + lineGap * 4f
            if (isGrand) {
                drawFiveStaffLines(staffStartX, staffEndX, bassTopLineY, lineGap)
                drawGrandStaffBrace(
                    barX = staffStartX,
                    topY = topLineY,
                    bottomY = bassBottomLineY,
                    color = CadencePrimary,
                )
                drawBassClef(
                    centerX = clefCenterX,
                    fLineY = bassTopLineY + lineGap * 1f,
                    lineGap = lineGap,
                    color = CadenceSecondary,
                )
            }

            val labelY = if (isGrand) bassTopLineY - 22.dp.toPx() else h - 20.dp.toPx()
            val bracketTopY = 18.dp.toPx()

            if (isLessonDone) {
                val nodes = lesson.formulaNodes
                val span = if (nodes.size > 1) (0.64f / (nodes.size - 1)) else 0f
                val startXFrac = if (isGrand) 0.27f else 0.25f
                nodes.forEachIndexed { idx, node ->
                    val x = w * (startXFrac + idx * span)
                    val placement = StaffNoteCatalog.placementForNote(
                        noteId = node.noteId,
                        preferFlats = lesson.preferFlats,
                        clefMode = notePlacementClef,
                        spellingHint = node.displayLabel,
                    )
                    val y = bottomLineY - placement.diatonicOffset * halfStepY
                    drawLedgerLinesIfNeeded(
                        centerX = x,
                        diatonicOffset = placement.diatonicOffset,
                        bottomLineY = bottomLineY,
                        halfStepY = halfStepY,
                        color = CadenceEmerald.copy(alpha = 0.65f),
                    )
                    drawGlowingNote(
                        center = Offset(x, y),
                        color = if (idx == nodes.lastIndex) CadenceEmerald else CadenceSecondary,
                        label = node.displayLabel,
                        labelColor = if (idx == nodes.lastIndex) CadenceEmerald else CadencePrimary,
                        stemHeight = if (isGrand) 24.dp.toPx() else 27.dp.toPx(),
                        stemDown = placement.diatonicOffset >= 4,
                        textMeasurer = textMeasurer,
                        labelStyle = monoSmall,
                        labelY = labelY,
                        accidental = placement.accidental,
                    )
                }
                if (isGrand) {
                    val tonicBassId = StaffNoteCatalog.shiftNoteIdByOctaves(
                        MusicTheoryCatalog.canonicalNoteId(lesson.tonicMidi),
                        -1,
                    )
                    val bassPlace = StaffNoteCatalog.placementForNote(
                        noteId = tonicBassId,
                        preferFlats = lesson.preferFlats,
                        clefMode = StaffClefMode.Bass,
                    )
                    val bassX = w * 0.27f
                    val bassY = bassBottomLineY - bassPlace.diatonicOffset * halfStepY
                    drawLedgerLinesIfNeeded(
                        centerX = bassX,
                        diatonicOffset = bassPlace.diatonicOffset,
                        bottomLineY = bassBottomLineY,
                        halfStepY = halfStepY,
                        color = CadenceEmerald.copy(alpha = 0.55f),
                    )
                    drawGlowingNote(
                        center = Offset(bassX, bassY),
                        color = CadenceEmerald,
                        label = "LH ${StaffNoteCatalog.pitchLabelForNote(tonicBassId, lesson.preferFlats)}",
                        labelColor = CadenceEmerald,
                        stemHeight = 23.dp.toPx(),
                        stemDown = bassPlace.diatonicOffset >= 4,
                        textMeasurer = textMeasurer,
                        labelStyle = monoSmall,
                        labelY = h - 18.dp.toPx(),
                        accidental = bassPlace.accidental,
                    )
                }
                return@Canvas
            }

            val prevId = if (activeStep.completedNoteIds.size >= 2) {
                activeStep.completedNoteIds[activeStep.completedNoteIds.size - 2]
            } else {
                null
            }
            val fromId = activeStep.fromNoteId
            val targetId = activeStep.targetNoteId

            val xPrev = if (isGrand) w * 0.31f else w * 0.29f
            val xFrom = if (prevId != null) (if (isGrand) w * 0.47f else w * 0.46f) else (if (isGrand) w * 0.36f else w * 0.34f)
            val xTarget = if (prevId != null) (if (isGrand) w * 0.67f else w * 0.66f) else (if (isGrand) w * 0.59f else w * 0.57f)
            val xGhost1 = if (prevId != null) w * 0.82f else w * 0.75f
            val xGhost2 = if (prevId != null) w * 0.91f else w * 0.88f

            if (prevId != null) {
                val prevHint = spellingByNoteId[prevId]
                val prevPlace = StaffNoteCatalog.placementForNote(prevId, lesson.preferFlats, notePlacementClef, prevHint)
                val yPrev = bottomLineY - prevPlace.diatonicOffset * halfStepY
                drawLedgerLinesIfNeeded(
                    centerX = xPrev,
                    diatonicOffset = prevPlace.diatonicOffset,
                    bottomLineY = bottomLineY,
                    halfStepY = halfStepY,
                    color = CadenceStaveLine.copy(alpha = 0.6f),
                )
                drawGlowingNote(
                    center = Offset(xPrev, yPrev),
                    color = CadenceSecondary,
                    label = StaffNoteCatalog.pitchLabelForNote(prevId, lesson.preferFlats, prevHint),
                    labelColor = CadenceSecondary,
                    stemHeight = if (isGrand) 24.dp.toPx() else 28.dp.toPx(),
                    stemDown = prevPlace.diatonicOffset >= 4,
                    textMeasurer = textMeasurer,
                    labelStyle = monoSmall,
                    labelY = labelY,
                    accidental = prevPlace.accidental,
                )
                val prevBadge = intervalCodeForSemitones(
                    MusicTheoryCatalog.semitoneDistanceFrom(prevId, fromId),
                )
                drawIntervalBracket(
                    startX = xPrev + 4.dp.toPx(),
                    endX = xFrom - 6.dp.toPx(),
                    topY = bracketTopY,
                    dropHeight = 7.dp.toPx(),
                    badgeText = prevBadge,
                    accent = CadenceSecondary,
                    textMeasurer = textMeasurer,
                    textStyle = monoSmall,
                )
            }

            val fromHint = spellingByNoteId[fromId]
            val fromPlace = StaffNoteCatalog.placementForNote(fromId, lesson.preferFlats, notePlacementClef, fromHint)
            val yFrom = bottomLineY - fromPlace.diatonicOffset * halfStepY
            drawLedgerLinesIfNeeded(
                centerX = xFrom,
                diatonicOffset = fromPlace.diatonicOffset,
                bottomLineY = bottomLineY,
                halfStepY = halfStepY,
                color = CadenceStaveLine.copy(alpha = 0.6f),
            )
            drawGlowingNote(
                center = Offset(xFrom, yFrom),
                color = if (CadenceIsLightTheme) CadencePrimary else CadencePrimaryContainer,
                label = StaffNoteCatalog.pitchLabelForNote(fromId, lesson.preferFlats, fromHint),
                labelColor = CadencePrimary,
                stemHeight = if (isGrand) 24.dp.toPx() else 28.dp.toPx(),
                stemDown = fromPlace.diatonicOffset >= 4,
                textMeasurer = textMeasurer,
                labelStyle = monoSmall,
                labelY = labelY,
                accidental = fromPlace.accidental,
            )

            if (isGrand) {
                val bassRootId = StaffNoteCatalog.shiftNoteIdByOctaves(fromId, -1)
                val bassRootPlace = StaffNoteCatalog.placementForNote(
                    noteId = bassRootId,
                    preferFlats = lesson.preferFlats,
                    clefMode = StaffClefMode.Bass,
                    spellingHint = fromHint,
                )
                val yBassRoot = bassBottomLineY - bassRootPlace.diatonicOffset * halfStepY
                drawLedgerLinesIfNeeded(
                    centerX = xFrom,
                    diatonicOffset = bassRootPlace.diatonicOffset,
                    bottomLineY = bassBottomLineY,
                    halfStepY = halfStepY,
                    color = CadenceSecondary.copy(alpha = 0.55f),
                )
                drawGlowingNote(
                    center = Offset(xFrom, yBassRoot),
                    color = CadenceSecondary,
                    label = StaffNoteCatalog.pitchLabelForNote(bassRootId, lesson.preferFlats, fromHint),
                    labelColor = CadenceSecondary,
                    stemHeight = 23.dp.toPx(),
                    stemDown = bassRootPlace.diatonicOffset >= 4,
                    textMeasurer = textMeasurer,
                    labelStyle = monoSmall,
                    labelY = h - 18.dp.toPx(),
                    accidental = bassRootPlace.accidental,
                )
            }

            val stepCode = intervalCodeForSemitones(activeStep.semitones)
            if (selectedNoteId == null) {
                val targetHint = spellingByNoteId[targetId]
                val targetPlace = StaffNoteCatalog.placementForNote(targetId, lesson.preferFlats, notePlacementClef, targetHint)
                val yTarget = bottomLineY - targetPlace.diatonicOffset * halfStepY
                drawLedgerLinesIfNeeded(
                    centerX = xTarget,
                    diatonicOffset = targetPlace.diatonicOffset,
                    bottomLineY = bottomLineY,
                    halfStepY = halfStepY,
                    color = CadenceAmberGold.copy(alpha = 0.45f),
                )
                drawTargetNotePlaceholder(
                    center = Offset(xTarget, yTarget),
                    stemHeight = if (isGrand) 24.dp.toPx() else 28.dp.toPx(),
                    stemDown = targetPlace.diatonicOffset >= 4,
                    accent = CadenceAmberGold,
                    textMeasurer = textMeasurer,
                    labelStyle = monoSmall,
                    labelY = labelY,
                )
                drawIntervalBracket(
                    startX = xFrom + 12.dp.toPx(),
                    endX = xTarget + 6.dp.toPx(),
                    topY = bracketTopY,
                    dropHeight = 7.dp.toPx(),
                    badgeText = "$stepCode (?)",
                    accent = CadenceAmberGold,
                    textMeasurer = textMeasurer,
                    textStyle = monoSmall,
                )
            } else {
                val selHint = if (selectedNoteId == targetId) spellingByNoteId[targetId] else spellingByNoteId[selectedNoteId]
                val selPlace = StaffNoteCatalog.placementForNote(selectedNoteId, lesson.preferFlats, notePlacementClef, selHint)
                val targetY = bottomLineY - selPlace.diatonicOffset * halfStepY
                val isCorrect = selectedNoteId == targetId
                val stepsDist = MusicTheoryCatalog.semitoneDistanceFrom(fromId, selectedNoteId)
                val accent = when {
                    isCorrect -> CadenceEmerald
                    stepsDist == 1 || stepsDist == 2 -> CadenceAmberGold
                    else -> CadenceErrorVivid
                }
                drawLedgerLinesIfNeeded(
                    centerX = xTarget,
                    diatonicOffset = selPlace.diatonicOffset,
                    bottomLineY = bottomLineY,
                    halfStepY = halfStepY,
                    color = accent.copy(alpha = 0.7f),
                )
                drawGlowingNote(
                    center = Offset(xTarget, targetY),
                    color = accent,
                    label = StaffNoteCatalog.pitchLabelForNote(selectedNoteId, lesson.preferFlats, selHint),
                    labelColor = accent,
                    stemHeight = if (isGrand) 24.dp.toPx() else 28.dp.toPx(),
                    stemDown = selPlace.diatonicOffset >= 4,
                    textMeasurer = textMeasurer,
                    labelStyle = monoSmall,
                    labelY = labelY,
                    accidental = selPlace.accidental,
                )
                val code = intervalCodeForSemitones(stepsDist)
                val badge = when (stepsDist) {
                    2 -> "W (2)"
                    1 -> "H (1)"
                    else -> code
                }
                drawIntervalBracket(
                    startX = xFrom + 12.dp.toPx(),
                    endX = xTarget + 6.dp.toPx(),
                    topY = bracketTopY,
                    dropHeight = 7.dp.toPx(),
                    badgeText = badge,
                    accent = accent,
                    textMeasurer = textMeasurer,
                    textStyle = monoSmall,
                )
            }

            // Upcoming ghost notes in this lesson after target
            val lessonNoteIds = lesson.formulaNodes.map { it.noteId }
            val targetPos = lessonNoteIds.indexOf(targetId).coerceAtLeast(0)
            lessonNoteIds.getOrNull(targetPos + 1)?.let { g1 ->
                val g1Hint = spellingByNoteId[g1]
                val g1Place = StaffNoteCatalog.placementForNote(g1, lesson.preferFlats, notePlacementClef, g1Hint)
                drawLedgerLinesIfNeeded(
                    centerX = xGhost1,
                    diatonicOffset = g1Place.diatonicOffset,
                    bottomLineY = bottomLineY,
                    halfStepY = halfStepY,
                    color = CadenceStaveLine.copy(alpha = 0.25f),
                )
                drawGhostNote(
                    center = Offset(xGhost1, bottomLineY - g1Place.diatonicOffset * halfStepY),
                    label = g1Hint ?: MusicTheoryCatalog.displayNoteName(g1, lesson.preferFlats),
                    stemHeight = 24.dp.toPx(),
                    stemDown = g1Place.diatonicOffset >= 4,
                    textMeasurer = textMeasurer,
                    labelStyle = monoSmall,
                    labelY = labelY,
                )
            }
            lessonNoteIds.getOrNull(targetPos + 2)?.let { g2 ->
                val g2Hint = spellingByNoteId[g2]
                val g2Place = StaffNoteCatalog.placementForNote(g2, lesson.preferFlats, notePlacementClef, g2Hint)
                drawLedgerLinesIfNeeded(
                    centerX = xGhost2,
                    diatonicOffset = g2Place.diatonicOffset,
                    bottomLineY = bottomLineY,
                    halfStepY = halfStepY,
                    color = CadenceStaveLine.copy(alpha = 0.25f),
                )
                drawGhostNote(
                    center = Offset(xGhost2, bottomLineY - g2Place.diatonicOffset * halfStepY),
                    label = g2Hint ?: MusicTheoryCatalog.displayNoteName(g2, lesson.preferFlats),
                    stemHeight = 24.dp.toPx(),
                    stemDown = g2Place.diatonicOffset >= 4,
                    textMeasurer = textMeasurer,
                    labelStyle = monoSmall,
                    labelY = labelY,
                )
            }
        }
    }
}

/**
 * Single-note staff used in Speed Note Reader and Weak Spot Review across Treble, Bass, or Grand Staff.
 * Hides note name until feedback is shown so players read the staff directly.
 */
@Composable
fun SingleNoteStaveCanvas(
    targetNoteId: String,
    feedbackCorrect: Boolean?,
    clefMode: StaffClefMode = StaffClefMode.Treble,
    modifier: Modifier = Modifier,
) {
    val textMeasurer = rememberTextMeasurer()
    val monoLabel = MaterialTheme.typography.labelSmall.copy(
        fontFamily = JetBrainsMonoFontFamily,
        fontSize = 12.sp,
        fontWeight = FontWeight.Bold,
    )
    val isGrand = clefMode == StaffClefMode.GrandStaff
    val boxHeight = if (isGrand) 236.dp else 166.dp

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(boxHeight)
            .clip(RoundedCornerShape(12.dp))
            .background(CadenceSurfaceContainerLowest)
            .border(1.dp, CadenceCardBorder, RoundedCornerShape(12.dp))
            .semantics {
                contentDescription = "${clefMode.label} single-note sight-reading stave"
            }
            .padding(horizontal = 8.dp, vertical = 6.dp),
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val placement = StaffNoteCatalog.placementForNote(
                noteId = targetNoteId,
                preferFlats = false,
                clefMode = clefMode,
            )
            val noteColor = when (feedbackCorrect) {
                true -> CadenceEmerald
                false -> CadenceErrorVivid
                null -> CadenceSecondary
            }
            val revealLabel = when (feedbackCorrect) {
                true -> "✓ ${StaffNoteCatalog.pitchLabelForNote(targetNoteId, false)}"
                false -> "Target: ${StaffNoteCatalog.pitchLabelForNote(targetNoteId, false)}"
                null -> "Tap Key"
            }
            val labelColor = when (feedbackCorrect) {
                true -> CadenceEmerald
                false -> CadenceErrorVivid
                null -> CadenceStaveLine.copy(alpha = 0.7f)
            }

            if (isGrand) {
                val lineGap = 10.5.dp.toPx()
                val trebleTopY = 26.dp.toPx()
                val trebleBottomY = trebleTopY + lineGap * 4f
                val bassTopY = 124.dp.toPx()
                val bassBottomY = bassTopY + lineGap * 4f
                val halfStepY = lineGap * 0.5f
                val staffStartX = w * 0.08f
                val staffEndX = w * 0.96f

                drawFiveStaffLines(staffStartX, staffEndX, trebleTopY, lineGap, alpha = 0.42f)
                drawFiveStaffLines(staffStartX, staffEndX, bassTopY, lineGap, alpha = 0.42f)
                drawGrandStaffBrace(
                    barX = staffStartX,
                    topY = trebleTopY,
                    bottomY = bassBottomY,
                    color = CadencePrimary,
                )
                drawTrebleClef(
                    centerX = w * 0.18f,
                    gLineY = trebleTopY + lineGap * 3f,
                    lineGap = lineGap,
                    color = CadencePrimary,
                )
                drawBassClef(
                    centerX = w * 0.18f,
                    fLineY = bassTopY + lineGap * 1f,
                    lineGap = lineGap,
                    color = CadenceSecondary,
                )

                val targetBottomY = if (placement.assignedClef == StaffClefMode.Bass) bassBottomY else trebleBottomY
                val noteX = w * 0.56f
                val noteY = targetBottomY - placement.diatonicOffset * halfStepY
                drawLedgerLinesIfNeeded(
                    centerX = noteX,
                    diatonicOffset = placement.diatonicOffset,
                    bottomLineY = targetBottomY,
                    halfStepY = halfStepY,
                    color = noteColor.copy(alpha = 0.75f),
                )
                drawGlowingNote(
                    center = Offset(noteX, noteY),
                    color = noteColor,
                    label = revealLabel,
                    labelColor = labelColor,
                    stemHeight = 30.dp.toPx(),
                    stemDown = placement.diatonicOffset >= 4,
                    textMeasurer = textMeasurer,
                    labelStyle = monoLabel,
                    labelY = h - 22.dp.toPx(),
                    accidental = placement.accidental,
                )
            } else {
                val lineGap = 13.dp.toPx()
                val topLineY = h * 0.34f
                val bottomLineY = topLineY + lineGap * 4f
                val halfStepY = lineGap * 0.5f
                val staffStartX = w * 0.04f
                val staffEndX = w * 0.96f

                drawFiveStaffLines(staffStartX, staffEndX, topLineY, lineGap, alpha = 0.42f)
                drawStaffClef(
                    clefMode = clefMode,
                    centerX = w * 0.16f,
                    topLineY = topLineY,
                    lineGap = lineGap,
                    color = CadencePrimary,
                )

                val noteX = w * 0.55f
                val noteY = bottomLineY - placement.diatonicOffset * halfStepY
                drawLedgerLinesIfNeeded(
                    centerX = noteX,
                    diatonicOffset = placement.diatonicOffset,
                    bottomLineY = bottomLineY,
                    halfStepY = halfStepY,
                    color = noteColor.copy(alpha = 0.75f),
                )
                drawGlowingNote(
                    center = Offset(noteX, noteY),
                    color = noteColor,
                    label = revealLabel,
                    labelColor = labelColor,
                    stemHeight = 34.dp.toPx(),
                    stemDown = placement.diatonicOffset >= 4,
                    textMeasurer = textMeasurer,
                    labelStyle = monoLabel,
                    labelY = bottomLineY + lineGap + 14.dp.toPx(),
                    accidental = placement.accidental,
                )
            }
        }
    }
}

internal fun DrawScope.drawTrebleClef(
    centerX: Float,
    gLineY: Float,
    lineGap: Float,
    color: Color,
) {
    val path = Path().apply {
        moveTo(centerX + lineGap * 0.1f, gLineY + lineGap * 0.25f)
        cubicTo(
            centerX - lineGap * 0.9f,
            gLineY + lineGap * 0.35f,
            centerX - lineGap * 0.85f,
            gLineY - lineGap * 1.1f,
            centerX + lineGap * 0.15f,
            gLineY - lineGap * 1.15f,
        )
        cubicTo(
            centerX + lineGap * 1.1f,
            gLineY - lineGap * 1.15f,
            centerX + lineGap * 1.05f,
            gLineY + lineGap * 0.65f,
            centerX - lineGap * 0.25f,
            gLineY + lineGap * 0.85f,
        )
        cubicTo(
            centerX - lineGap * 1.3f,
            gLineY + lineGap * 0.95f,
            centerX - lineGap * 1.15f,
            gLineY - lineGap * 2.1f,
            centerX + lineGap * 0.35f,
            gLineY - lineGap * 3.4f,
        )
        cubicTo(
            centerX + lineGap * 0.75f,
            gLineY - lineGap * 3.9f,
            centerX + lineGap * 0.1f,
            gLineY - lineGap * 4.5f,
            centerX - lineGap * 0.05f,
            gLineY - lineGap * 3.6f,
        )
        lineTo(centerX + lineGap * 0.05f, gLineY + lineGap * 2.25f)
        cubicTo(
            centerX + lineGap * 0.05f,
            gLineY + lineGap * 2.85f,
            centerX - lineGap * 0.75f,
            gLineY + lineGap * 2.95f,
            centerX - lineGap * 0.85f,
            gLineY + lineGap * 2.3f,
        )
    }
    drawPath(
        path = path,
        color = color.copy(alpha = 0.25f),
        style = Stroke(width = 6.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round),
    )
    drawPath(
        path = path,
        color = color,
        style = Stroke(width = 2.4.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round),
    )
}

internal fun DrawScope.drawBassClef(
    centerX: Float,
    fLineY: Float,
    lineGap: Float,
    color: Color,
) {
    val bulbCenter = Offset(centerX - lineGap * 0.45f, fLineY)
    drawCircle(
        color = color.copy(alpha = 0.25f),
        radius = lineGap * 0.42f,
        center = bulbCenter,
    )
    drawCircle(
        color = color,
        radius = lineGap * 0.27f,
        center = bulbCenter,
    )

    val path = Path().apply {
        moveTo(bulbCenter.x, bulbCenter.y)
        cubicTo(
            centerX - lineGap * 0.55f,
            fLineY - lineGap * 1.1f,
            centerX + lineGap * 0.68f,
            fLineY - lineGap * 1.25f,
            centerX + lineGap * 0.62f,
            fLineY + lineGap * 0.05f,
        )
        cubicTo(
            centerX + lineGap * 0.56f,
            fLineY + lineGap * 1.35f,
            centerX - lineGap * 0.15f,
            fLineY + lineGap * 2.1f,
            centerX - lineGap * 0.72f,
            fLineY + lineGap * 2.55f,
        )
    }
    drawPath(
        path = path,
        color = color.copy(alpha = 0.25f),
        style = Stroke(width = 5.5.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round),
    )
    drawPath(
        path = path,
        color = color,
        style = Stroke(width = 2.4.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round),
    )

    val dotX = centerX + lineGap * 1.0f
    val dotRadius = (lineGap * 0.16f).coerceAtLeast(1.8.dp.toPx())
    drawCircle(color = color, radius = dotRadius, center = Offset(dotX, fLineY - lineGap * 0.46f))
    drawCircle(color = color, radius = dotRadius, center = Offset(dotX, fLineY + lineGap * 0.46f))
}

internal fun DrawScope.drawStaffClef(
    clefMode: StaffClefMode,
    centerX: Float,
    topLineY: Float,
    lineGap: Float,
    color: Color,
) {
    when (clefMode) {
        StaffClefMode.Bass -> drawBassClef(
            centerX = centerX,
            fLineY = topLineY + lineGap * 1f,
            lineGap = lineGap,
            color = color,
        )
        StaffClefMode.Alto -> drawCClef(
            centerX = centerX,
            cLineY = topLineY + lineGap * 2f,
            lineGap = lineGap,
            color = color,
        )
        StaffClefMode.Tenor -> drawCClef(
            centerX = centerX,
            cLineY = topLineY + lineGap * 1f,
            lineGap = lineGap,
            color = color,
        )
        StaffClefMode.Treble, StaffClefMode.GrandStaff -> drawTrebleClef(
            centerX = centerX,
            gLineY = topLineY + lineGap * 3f,
            lineGap = lineGap,
            color = color,
        )
    }
}

internal fun DrawScope.drawCClef(
    centerX: Float,
    cLineY: Float,
    lineGap: Float,
    color: Color,
) {
    val thickBarX = centerX - lineGap * 0.65f
    val thinBarX = centerX - lineGap * 0.25f
    val topY = cLineY - lineGap * 2f
    val bottomY = cLineY + lineGap * 2f
    drawLine(
        color = color,
        start = Offset(thickBarX, topY),
        end = Offset(thickBarX, bottomY),
        strokeWidth = 3.2.dp.toPx(),
        cap = StrokeCap.Butt,
    )
    drawLine(
        color = color,
        start = Offset(thinBarX, topY),
        end = Offset(thinBarX, bottomY),
        strokeWidth = 1.4.dp.toPx(),
        cap = StrokeCap.Butt,
    )
    val arches = Path().apply {
        moveTo(thinBarX + lineGap * 0.1f, topY + lineGap * 0.15f)
        cubicTo(
            centerX + lineGap * 0.95f,
            topY - lineGap * 0.15f,
            centerX + lineGap * 0.95f,
            cLineY - lineGap * 0.15f,
            thinBarX + lineGap * 0.15f,
            cLineY,
        )
        cubicTo(
            centerX + lineGap * 0.95f,
            cLineY + lineGap * 0.15f,
            centerX + lineGap * 0.95f,
            bottomY + lineGap * 0.15f,
            thinBarX + lineGap * 0.1f,
            bottomY - lineGap * 0.15f,
        )
    }
    drawPath(
        path = arches,
        color = color.copy(alpha = 0.24f),
        style = Stroke(width = 5.4.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round),
    )
    drawPath(
        path = arches,
        color = color,
        style = Stroke(width = 2.3.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round),
    )
}

internal fun DrawScope.drawGrandStaffBrace(
    barX: Float,
    topY: Float,
    bottomY: Float,
    color: Color,
) {
    drawLine(
        color = CadenceStaveLine.copy(alpha = 0.55f),
        start = Offset(barX, topY),
        end = Offset(barX, bottomY),
        strokeWidth = 1.6.dp.toPx(),
    )
    val midY = (topY + bottomY) * 0.5f
    val span = bottomY - topY
    val tipX = barX - 11.dp.toPx()
    val curveStartX = barX - 3.dp.toPx()
    val brace = Path().apply {
        moveTo(curveStartX, topY)
        cubicTo(
            barX - 13.dp.toPx(),
            topY + span * 0.16f,
            barX - 2.dp.toPx(),
            midY - span * 0.14f,
            tipX,
            midY,
        )
        cubicTo(
            barX - 2.dp.toPx(),
            midY + span * 0.14f,
            barX - 13.dp.toPx(),
            bottomY - span * 0.16f,
            curveStartX,
            bottomY,
        )
    }
    drawPath(
        path = brace,
        color = color.copy(alpha = 0.85f),
        style = Stroke(width = 2.1.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round),
    )
}

private fun DrawScope.drawGlowingNote(
    center: Offset,
    color: Color,
    label: String,
    labelColor: Color,
    stemHeight: Float,
    textMeasurer: TextMeasurer,
    labelStyle: TextStyle,
    labelY: Float,
    accidental: String = "",
    stemDown: Boolean = false,
) {
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(color.copy(alpha = 0.45f), Color.Transparent),
            center = center,
            radius = 20.dp.toPx(),
        ),
        radius = 20.dp.toPx(),
        center = center,
    )
    if (accidental.isNotEmpty()) {
        val accLayout = textMeasurer.measure(
            accidental,
            style = labelStyle.copy(fontSize = 13.sp, fontWeight = FontWeight.ExtraBold),
        )
        drawText(
            textLayoutResult = accLayout,
            color = color,
            topLeft = Offset(
                center.x - 10.dp.toPx() - accLayout.size.width,
                center.y - accLayout.size.height / 2f,
            ),
        )
    }
    drawOval(
        color = color,
        topLeft = Offset(center.x - 8.dp.toPx(), center.y - 5.5.dp.toPx()),
        size = Size(16.dp.toPx(), 11.dp.toPx()),
    )
    val stemX = if (stemDown) center.x - 6.5.dp.toPx() else center.x + 6.5.dp.toPx()
    val stemEndY = if (stemDown) center.y + stemHeight else center.y - stemHeight
    drawLine(
        color = color,
        start = Offset(stemX, center.y),
        end = Offset(stemX, stemEndY),
        strokeWidth = 2.2.dp.toPx(),
        cap = StrokeCap.Round,
    )
    val layout = textMeasurer.measure(label, style = labelStyle)
    drawText(
        textLayoutResult = layout,
        color = labelColor,
        topLeft = Offset(center.x - layout.size.width / 2f, labelY),
    )
}

private fun DrawScope.drawTargetNotePlaceholder(
    center: Offset,
    stemHeight: Float,
    accent: Color,
    textMeasurer: TextMeasurer,
    labelStyle: TextStyle,
    labelY: Float,
    stemDown: Boolean = false,
) {
    val dash = PathEffect.dashPathEffect(floatArrayOf(6f, 5f), 0f)
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(accent.copy(alpha = 0.22f), Color.Transparent),
            center = center,
            radius = 18.dp.toPx(),
        ),
        radius = 18.dp.toPx(),
        center = center,
    )
    drawOval(
        color = accent,
        topLeft = Offset(center.x - 8.dp.toPx(), center.y - 5.5.dp.toPx()),
        size = Size(16.dp.toPx(), 11.dp.toPx()),
        style = Stroke(width = 1.6.dp.toPx(), pathEffect = dash),
    )
    val stemX = if (stemDown) center.x - 7.dp.toPx() else center.x + 7.dp.toPx()
    val stemEndY = if (stemDown) center.y + stemHeight else center.y - stemHeight
    drawLine(
        color = accent.copy(alpha = 0.85f),
        start = Offset(stemX, center.y),
        end = Offset(stemX, stemEndY),
        strokeWidth = 1.5.dp.toPx(),
        pathEffect = dash,
    )
    val qLayout = textMeasurer.measure("?", style = labelStyle)
    drawText(
        textLayoutResult = qLayout,
        color = accent,
        topLeft = Offset(center.x - qLayout.size.width / 2f, center.y - qLayout.size.height / 2f),
    )
    val targetLayout = textMeasurer.measure("Target", style = labelStyle)
    drawText(
        textLayoutResult = targetLayout,
        color = accent,
        topLeft = Offset(center.x - targetLayout.size.width / 2f, labelY),
    )
}

private fun DrawScope.drawGhostNote(
    center: Offset,
    label: String,
    stemHeight: Float,
    textMeasurer: TextMeasurer,
    labelStyle: TextStyle,
    labelY: Float,
    stemDown: Boolean = false,
) {
    val ghostColor = CadenceStaveLine.copy(alpha = 0.28f)
    drawOval(
        color = ghostColor,
        topLeft = Offset(center.x - 6.5.dp.toPx(), center.y - 4.5.dp.toPx()),
        size = Size(13.dp.toPx(), 9.dp.toPx()),
    )
    val stemX = if (stemDown) center.x - 5.5.dp.toPx() else center.x + 5.5.dp.toPx()
    val stemEndY = if (stemDown) center.y + stemHeight else center.y - stemHeight
    drawLine(
        color = ghostColor,
        start = Offset(stemX, center.y),
        end = Offset(stemX, stemEndY),
        strokeWidth = 1.6.dp.toPx(),
    )
    val layout = textMeasurer.measure(label, style = labelStyle)
    drawText(
        textLayoutResult = layout,
        color = CadenceStaveLine.copy(alpha = 0.55f),
        topLeft = Offset(center.x - layout.size.width / 2f, labelY),
    )
}

private fun DrawScope.drawIntervalBracket(
    startX: Float,
    endX: Float,
    topY: Float,
    dropHeight: Float,
    badgeText: String,
    accent: Color,
    textMeasurer: TextMeasurer,
    textStyle: TextStyle,
) {
    val dash = PathEffect.dashPathEffect(floatArrayOf(6f, 5f), 0f)
    val bracketPath = Path().apply {
        moveTo(startX, topY + dropHeight)
        lineTo(startX, topY)
        lineTo(endX, topY)
        lineTo(endX, topY + dropHeight)
    }
    drawPath(
        path = bracketPath,
        color = accent.copy(alpha = 0.75f),
        style = Stroke(width = 1.4.dp.toPx(), pathEffect = dash),
    )
    val textLayout = textMeasurer.measure(badgeText, style = textStyle)
    val pillW = textLayout.size.width + 14.dp.toPx()
    val pillH = textLayout.size.height + 6.dp.toPx()
    val midX = (startX + endX) / 2f
    val pillTopLeft = Offset(midX - pillW / 2f, topY - pillH / 2f)
    drawRoundRect(
        color = CadenceStaveBadgeFill,
        topLeft = pillTopLeft,
        size = Size(pillW, pillH),
        cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx()),
    )
    drawRoundRect(
        color = accent.copy(alpha = 0.65f),
        topLeft = pillTopLeft,
        size = Size(pillW, pillH),
        cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx()),
        style = Stroke(width = 1.dp.toPx()),
    )
    drawText(
        textLayoutResult = textLayout,
        color = accent,
        topLeft = Offset(midX - textLayout.size.width / 2f, topY - textLayout.size.height / 2f),
    )
}

@Preview(showBackground = true, backgroundColor = 0xFF161B26)
@Composable
fun MusicalStaveCanvasPreview() {
    MusicTheoryMasterTheme {
        MusicalStaveCanvas(selectedNoteId = null)
    }
}
