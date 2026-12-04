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
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Usb
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import au.curatedtech.musictheorymaster.model.KeyLabelMode
import au.curatedtech.musictheorymaster.model.MusicTheoryCatalog
import au.curatedtech.musictheorymaster.model.SightReadingEtude
import au.curatedtech.musictheorymaster.model.SightReadingEtudeEngine
import au.curatedtech.musictheorymaster.model.SightReadingGrade
import au.curatedtech.musictheorymaster.model.StaffClefMode
import au.curatedtech.musictheorymaster.model.StaffNoteCatalog
import au.curatedtech.musictheorymaster.ui.components.CadenceCard
import au.curatedtech.musictheorymaster.ui.components.CadenceTagChip
import au.curatedtech.musictheorymaster.ui.components.TouchPianoKeybed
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
fun SightReadingEtudeSection(
    clefMode: StaffClefMode,
    keyLabelMode: KeyLabelMode,
    midiDeviceName: String? = null,
    externalMidiNoteId: String? = null,
    externalMidiNonce: Int = 0,
    onSelectClefMode: (StaffClefMode) -> Unit = {},
    onPlayNote: (String) -> Unit = {},
    onPlayEtude: (List<List<Int>>, Int) -> Unit = { _, _ -> },
    onPlaySuccessChime: () -> Unit = {},
    onPlayErrorTone: () -> Unit = {},
    onRecordXpBonus: (Int) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val haptics = rememberCadenceHaptics()
    var activeClef by remember(clefMode) { mutableStateOf(clefMode) }
    var activeKeyId by remember { mutableStateOf("C") }
    var activeGrade by remember { mutableStateOf(SightReadingGrade.Grade1) }
    var seed by remember { mutableLongStateOf(1L) }

    val etude = remember(activeClef, activeKeyId, activeGrade, seed) {
        SightReadingEtudeEngine.generateEtude(activeClef, activeKeyId, activeGrade, seed)
    }

    var cursorIndex by remember(etude.id) { mutableIntStateOf(0) }
    var hits by remember(etude.id) { mutableIntStateOf(0) }
    var attempts by remember(etude.id) { mutableIntStateOf(0) }
    var streak by remember(etude.id) { mutableIntStateOf(0) }
    var completedCount by remember { mutableIntStateOf(0) }
    var awardedThisEtude by remember(etude.id) { mutableStateOf(false) }
    var selectedNoteId by remember(etude.id) { mutableStateOf<String?>(null) }
    var selectedCorrect by remember(etude.id) { mutableStateOf<Boolean?>(null) }

    fun handleNoteInput(noteId: String) {
        val currentIdx = cursorIndex
        if (currentIdx >= etude.targetMidis.size) return
        val targetMidi = etude.targetMidis[currentIdx]
        val ok = SightReadingEtudeEngine.pitchClassMatches(noteId, targetMidi)
        attempts += 1
        selectedNoteId = noteId
        selectedCorrect = ok
        if (ok) {
            haptics.confirm()
            hits += 1
            streak += 1
            val nextIdx = currentIdx + 1
            cursorIndex = nextIdx
            if (nextIdx >= etude.targetMidis.size && !awardedThisEtude) {
                awardedThisEtude = true
                completedCount += 1
                onPlaySuccessChime()
                onRecordXpBonus(20)
            }
        } else {
            haptics.reject()
            streak = 0
            onPlayErrorTone()
        }
    }

    LaunchedEffect(externalMidiNonce) {
        if (externalMidiNonce > 0 && externalMidiNoteId != null) {
            handleNoteInput(externalMidiNoteId)
        }
    }

    val scrollState = rememberScrollState()
    LaunchedEffect(cursorIndex, etude.id) {
        val approxX = (cursorIndex * 110).coerceAtLeast(0)
        scrollState.animateScrollTo((approxX - 180).coerceAtLeast(0))
    }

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
                        text = "CONTINUOUS SIGHT-READING ETUDE",
                        style = MaterialTheme.typography.labelSmall.copy(
                            letterSpacing = 0.8.sp,
                            fontWeight = FontWeight.Bold,
                        ),
                        color = CadenceSecondary,
                    )
                    Text(
                        text = "${etude.targetMidis.size / 4}-Bar Flowing Phrase • ${etude.keyOption.label}",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = CadenceOnSurface,
                    )
                }
                Spacer(modifier = Modifier.width(6.dp))
                CadenceTagChip(text = "${cursorIndex}/${etude.targetMidis.size}", accent = CadencePrimary)
            }

            if (midiDeviceName != null) {
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(CadenceEmerald.copy(alpha = 0.14f))
                        .border(1.dp, CadenceEmerald.copy(alpha = 0.4f), RoundedCornerShape(8.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(Icons.Filled.Usb, contentDescription = null, tint = CadenceEmerald, modifier = Modifier.size(14.dp))
                    Text(
                        text = "USB MIDI Ready: $midiDeviceName",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = CadenceEmerald,
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Clef Filter Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                StaffClefMode.entries.forEach { mode ->
                    val active = activeClef == mode
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(9.dp))
                            .background(if (active) CadenceSelectedTint else CadenceSurfaceRecessed)
                            .border(
                                width = if (active) 1.5.dp else 1.dp,
                                color = if (active) CadencePrimary else CadenceCardBorder,
                                shape = RoundedCornerShape(9.dp),
                            )
                            .clickable {
                                haptics.keyTap()
                                activeClef = mode
                                onSelectClefMode(mode)
                            }
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                    ) {
                        Text(
                            text = mode.shortLabel,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = if (active) CadencePrimary else CadenceOnSurfaceVariant,
                            maxLines = 1,
                            softWrap = false,
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Key & Grade Selector Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                SightReadingEtudeEngine.keyOptions.forEach { keyOpt ->
                    val active = activeKeyId == keyOpt.id
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(9.dp))
                            .background(if (active) CadenceSecondary.copy(alpha = 0.16f) else CadenceSurfaceFloating)
                            .border(
                                width = if (active) 1.5.dp else 1.dp,
                                color = if (active) CadenceSecondary else CadenceCardBorder,
                                shape = RoundedCornerShape(9.dp),
                            )
                            .clickable {
                                haptics.keyTap()
                                activeKeyId = keyOpt.id
                            }
                            .padding(horizontal = 9.dp, vertical = 5.dp),
                    ) {
                        Text(
                            text = keyOpt.id,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = if (active) CadenceSecondary else CadenceOnSurface,
                            maxLines = 1,
                            softWrap = false,
                        )
                    }
                }
                Spacer(modifier = Modifier.width(4.dp))
                SightReadingGrade.entries.forEach { gradeOpt ->
                    val active = activeGrade == gradeOpt
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(9.dp))
                            .background(if (active) CadenceSelectedTint else CadenceSurfaceRecessed)
                            .border(
                                width = if (active) 1.5.dp else 1.dp,
                                color = if (active) CadenceAmberGold else CadenceCardBorder,
                                shape = RoundedCornerShape(9.dp),
                            )
                            .clickable {
                                haptics.keyTap()
                                activeGrade = gradeOpt
                            }
                            .padding(horizontal = 9.dp, vertical = 5.dp),
                    ) {
                        Text(
                            text = gradeOpt.label,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = if (active) CadenceAmberGold else CadenceOnSurfaceVariant,
                            maxLines = 1,
                            softWrap = false,
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Horizontal Multi-Bar Staff Canvas
            val canvasWidthDp = (92 + etude.targetMidis.size * 38).coerceAtLeast(320).dp
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(scrollState)
                    .clip(RoundedCornerShape(12.dp))
                    .background(CadenceSurfaceContainerLowest)
                    .border(1.dp, CadenceCardBorder, RoundedCornerShape(12.dp))
                    .padding(vertical = 8.dp, horizontal = 8.dp),
            ) {
                EtudeMultiBarStaffCanvas(
                    etude = etude,
                    cursorIndex = cursorIndex,
                    lastWrong = selectedCorrect == false,
                    modifier = Modifier
                        .width(canvasWidthDp)
                        .height(if (etude.clefMode == StaffClefMode.GrandStaff) 196.dp else 140.dp),
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            val accuracy = SightReadingEtudeEngine.accuracyPercent(hits, attempts)
            val feedbackText = when {
                cursorIndex >= etude.targetMidis.size ->
                    "Etude complete ($accuracy% accuracy, $completedCount completed, +20 XP)!"
                selectedCorrect == false ->
                    "Try the highlighted amber note next ($accuracy% accuracy • Streak $streak)"
                else ->
                    "Play the amber playhead note on piano or USB MIDI ($accuracy% accuracy • Streak $streak)"
            }
            Text(
                text = feedbackText,
                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                color = when {
                    cursorIndex >= etude.targetMidis.size -> CadenceEmerald
                    selectedCorrect == false -> CadenceErrorVivid
                    else -> CadenceOnSurfaceVariant
                },
            )

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Button(
                    onClick = {
                        haptics.keyTap()
                        onPlayEtude(etude.targetMidis.map { listOf(it) }, 340)
                    },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CadencePrimary,
                        contentColor = CadenceOnPrimary,
                    ),
                ) {
                    Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Hear Etude",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        maxLines = 1,
                        softWrap = false,
                    )
                }
                OutlinedButton(
                    onClick = {
                        haptics.keyTap()
                        seed += 1L
                    },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp),
                ) {
                    Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "New Etude",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = CadenceSecondary,
                        maxLines = 1,
                        softWrap = false,
                    )
                }
            }
        }

        // Piano Keybed (nextTargetNoteId = null so the target isn't spoiled in sight-reading)
        CadenceCard {
            Text(
                text = "PLAY THE NEXT NOTE (TOUCH OR USB MIDI)",
                style = MaterialTheme.typography.labelSmall.copy(
                    letterSpacing = 0.7.sp,
                    fontWeight = FontWeight.Bold,
                ),
                color = CadenceOnSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(8.dp))
            TouchPianoKeybed(
                selectedNoteId = selectedNoteId,
                onNoteSelected = { noteId ->
                    onPlayNote(noteId)
                    handleNoteInput(noteId)
                },
                completedNoteIds = emptyList(),
                nextTargetNoteId = null,
                selectedCorrect = selectedCorrect,
                preferFlats = etude.keyOption.preferFlats,
                keyLabelMode = keyLabelMode,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
private fun EtudeMultiBarStaffCanvas(
    etude: SightReadingEtude,
    cursorIndex: Int,
    lastWrong: Boolean,
    modifier: Modifier = Modifier,
) {
    val staveColor = CadenceStaveLine
    val completedColor = CadenceEmerald
    val activeColor = if (lastWrong) CadenceErrorVivid else CadenceAmberGold
    val upcomingColor = CadenceOnSurface
    val labelColor = CadenceSecondary
    val textMeasurer: TextMeasurer = rememberTextMeasurer()

    Canvas(modifier = modifier) {
        val leftClefX = 12.dp.toPx()
        val notesStartX = 52.dp.toPx()
        val endX = size.width - 12.dp.toPx()
        val isGrand = etude.clefMode == StaffClefMode.GrandStaff
        val stepGap = (if (isGrand) 4.4.dp else 6.2.dp).toPx()
        val lineGap = stepGap * 2f
        val lineStroke = 1.1.dp.toPx()
        val leftStroke = 1.8.dp.toPx()
        val leftEdgeX = 6.dp.toPx()

        val trebleBottomY = if (isGrand) size.height * 0.41f else size.height * 0.65f
        val bassBottomY = size.height * 0.85f

        fun drawFiveLines(bottomY: Float) {
            for (line in 0..4) {
                val y = bottomY - line * lineGap
                drawLine(
                    color = staveColor,
                    start = Offset(leftEdgeX, y),
                    end = Offset(endX, y),
                    strokeWidth = lineStroke,
                )
            }
        }

        if (isGrand) {
            drawFiveLines(trebleBottomY)
            drawFiveLines(bassBottomY)
            drawLine(
                color = staveColor,
                start = Offset(leftEdgeX, trebleBottomY - 4 * lineGap),
                end = Offset(leftEdgeX, bassBottomY),
                strokeWidth = leftStroke,
            )
        } else {
            drawFiveLines(trebleBottomY)
            drawLine(
                color = staveColor,
                start = Offset(leftEdgeX, trebleBottomY - 4 * lineGap),
                end = Offset(leftEdgeX, trebleBottomY),
                strokeWidth = leftStroke,
            )
        }

        val clefBadge = when (etude.clefMode) {
            StaffClefMode.Treble -> "G"
            StaffClefMode.Bass -> "F"
            StaffClefMode.Alto -> "C3"
            StaffClefMode.Tenor -> "C4"
            StaffClefMode.GrandStaff -> "G/F"
        }
        val clefMeasured = textMeasurer.measure(
            text = clefBadge,
            style = TextStyle(color = labelColor, fontSize = 12.sp, fontWeight = FontWeight.Bold),
        )
        drawText(
            textLayoutResult = clefMeasured,
            topLeft = Offset(leftClefX, (trebleBottomY - 2 * lineGap) - clefMeasured.size.height / 2f),
        )

        val count = etude.targetMidis.size.coerceAtLeast(1)
        val noteSpacing = ((endX - notesStartX) / count.toFloat()).coerceAtLeast(24.dp.toPx())
        val ledgerHalf = 8.dp.toPx()
        val rx = 5.4.dp.toPx()
        val ry = 3.9.dp.toPx()

        etude.targetMidis.forEachIndexed { idx, midi ->
            val x = notesStartX + idx * noteSpacing + noteSpacing * 0.42f
            val noteId = MusicTheoryCatalog.canonicalNoteId(midi)
            val placement = StaffNoteCatalog.placementForNote(
                noteId = noteId,
                preferFlats = etude.keyOption.preferFlats,
                clefMode = etude.clefMode,
            )
            val staveBottom = if (isGrand && placement.assignedClef == StaffClefMode.Bass) {
                bassBottomY
            } else {
                trebleBottomY
            }
            val noteY = staveBottom - placement.diatonicOffset * stepGap

            // Barline every 4 beats
            if (idx > 0 && idx % 4 == 0) {
                val barX = x - noteSpacing * 0.45f
                val topBarY = trebleBottomY - 4 * lineGap
                val bottomBarY = if (isGrand) bassBottomY else trebleBottomY
                drawLine(
                    color = staveColor.copy(alpha = 0.7f),
                    start = Offset(barX, topBarY),
                    end = Offset(barX, bottomBarY),
                    strokeWidth = lineStroke,
                )
            }

            // Active playhead box
            if (idx == cursorIndex) {
                val padY = 4.dp.toPx()
                val boxW = 22.dp.toPx()
                drawRoundRect(
                    color = activeColor.copy(alpha = 0.18f),
                    topLeft = Offset(x - boxW / 2f, padY),
                    size = Size(boxW, size.height - padY * 2f),
                    cornerRadius = CornerRadius(5.dp.toPx(), 5.dp.toPx()),
                )
            }

            // Ledger lines if below bottom line (< 0) or above top line (> 8)
            var ledgerOffset = -2
            while (ledgerOffset >= placement.diatonicOffset) {
                val ly = staveBottom - ledgerOffset * stepGap
                drawLine(staveColor, Offset(x - ledgerHalf, ly), Offset(x + ledgerHalf, ly), strokeWidth = lineStroke)
                ledgerOffset -= 2
            }
            ledgerOffset = 10
            while (ledgerOffset <= placement.diatonicOffset) {
                val ly = staveBottom - ledgerOffset * stepGap
                drawLine(staveColor, Offset(x - ledgerHalf, ly), Offset(x + ledgerHalf, ly), strokeWidth = lineStroke)
                ledgerOffset += 2
            }

            val noteColor = when {
                idx < cursorIndex -> completedColor
                idx == cursorIndex -> activeColor
                else -> upcomingColor
            }
            if (placement.accidental.isNotEmpty()) {
                val accMeasured = textMeasurer.measure(
                    text = placement.accidental,
                    style = TextStyle(color = noteColor, fontSize = 11.sp, fontWeight = FontWeight.Bold),
                )
                drawText(
                    textLayoutResult = accMeasured,
                    topLeft = Offset(x - rx - accMeasured.size.width - 1.dp.toPx(), noteY - accMeasured.size.height / 2f),
                )
            }

            drawOval(
                color = noteColor,
                topLeft = Offset(x - rx, noteY - ry),
                size = Size(rx * 2f, ry * 2f),
            )
            if (idx == cursorIndex) {
                val ringPad = 2.5.dp.toPx()
                drawOval(
                    color = activeColor,
                    topLeft = Offset(x - rx - ringPad, noteY - ry - ringPad),
                    size = Size((rx + ringPad) * 2f, (ry + ringPad) * 2f),
                    style = Stroke(width = 1.4.dp.toPx()),
                )
            }
        }
    }
}
