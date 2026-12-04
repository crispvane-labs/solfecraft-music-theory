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
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.PlayArrow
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import au.curatedtech.musictheorymaster.model.DictationDifficulty
import au.curatedtech.musictheorymaster.model.DictationEvaluation
import au.curatedtech.musictheorymaster.model.KeyLabelMode
import au.curatedtech.musictheorymaster.model.MelodicDictationEngine
import au.curatedtech.musictheorymaster.model.MelodicDictationItem
import au.curatedtech.musictheorymaster.model.MusicTheoryCatalog
import au.curatedtech.musictheorymaster.model.SatbVoiceLeadingEngine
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
fun MelodicDictationSection(
    keyLabelMode: KeyLabelMode = KeyLabelMode.All,
    externalNoteId: String? = null,
    externalNoteNonce: Int = 0,
    onPlayNote: (String) -> Unit = {},
    onPlaySequence: (List<List<Int>>, Int) -> Unit = { _, _ -> },
    onPlaySuccessChime: () -> Unit = {},
    onPlayErrorTone: () -> Unit = {},
    onRecordDictationResult: (Boolean, Int, String) -> Unit = { _, _, _ -> },
    modifier: Modifier = Modifier,
) {
    val haptics = rememberCadenceHaptics()
    var selectedDifficulty by remember { mutableStateOf(DictationDifficulty.Stepwise) }
    val filteredItems = remember(selectedDifficulty) {
        MelodicDictationEngine.items.filter { it.difficulty == selectedDifficulty }
            .ifEmpty { MelodicDictationEngine.items }
    }
    var phraseIdx by remember(selectedDifficulty) { mutableIntStateOf(0) }
    val item: MelodicDictationItem = filteredItems[phraseIdx.coerceIn(0, filteredItems.lastIndex)]

    var enteredNoteIds by remember(item.id) { mutableStateOf<List<String>>(emptyList()) }
    var evaluation by remember(item.id) { mutableStateOf<DictationEvaluation?>(null) }
    var hintSlotIndex by remember(item.id) { mutableStateOf<Int?>(null) }

    val targetIds = remember(item.id) { item.targetNoteIds }

    fun appendNote(noteId: String) {
        if (enteredNoteIds.size < item.targetMidis.size) {
            enteredNoteIds = enteredNoteIds + noteId
            evaluation = null
        }
    }

    LaunchedEffect(externalNoteNonce) {
        if (externalNoteNonce > 0 && externalNoteId != null) {
            appendNote(externalNoteId)
        }
    }

    val hintNoteId = hintSlotIndex?.let { idx -> targetIds.getOrNull(idx) }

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
                        text = "GUIDED MELODIC DICTATION",
                        style = MaterialTheme.typography.labelSmall.copy(
                            letterSpacing = 0.8.sp,
                            fontWeight = FontWeight.Bold,
                        ),
                        color = CadenceSecondary,
                    )
                    Text(
                        text = "${item.title} (${item.keyLabel})",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = CadenceOnSurface,
                    )
                }
                CadenceTagChip(
                    text = "Start: ${SatbVoiceLeadingEngine.noteLabel(item.targetMidis.first())}",
                    accent = CadenceAmberGold,
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Difficulty filter pills
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                DictationDifficulty.entries.forEach { diff ->
                    val selected = diff == selectedDifficulty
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
                                selectedDifficulty = diff
                            }
                            .padding(horizontal = 11.dp, vertical = 6.dp),
                    ) {
                        Text(
                            text = diff.label,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = if (selected) CadencePrimary else CadenceOnSurfaceVariant,
                            maxLines = 1,
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Phrase picker row within selected difficulty
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                filteredItems.forEachIndexed { idx, candidate ->
                    val selected = idx == phraseIdx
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
                                phraseIdx = idx
                                onPlaySequence(MelodicDictationEngine.buildTonicAndMelodySequence(candidate), 460)
                            }
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                    ) {
                        Text(
                            text = "Ex. ${idx + 1}: ${candidate.keyLabel}",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = if (selected) CadenceSecondary else CadenceOnSurfaceVariant,
                            maxLines = 1,
                        )
                    }
                }
            }
        }

        // Interactive 5-Line Treble Staff Entry Canvas
        DictationTrebleStaffCanvas(
            targetMidis = item.targetMidis,
            enteredNoteIds = enteredNoteIds,
            evaluation = evaluation,
            hintSlotIndex = hintSlotIndex,
            preferFlats = item.preferFlats,
        )

        // Note-slot strip & Control buttons
        CadenceCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                for (slot in item.targetMidis.indices) {
                    val enteredId = enteredNoteIds.getOrNull(slot)
                    val matched = evaluation?.matchesPerSlot?.getOrNull(slot)
                    val borderColor = when (matched) {
                        true -> CadenceEmerald
                        false -> CadenceErrorVivid
                        null -> if (enteredId != null) CadencePrimary else CadenceCardBorder
                    }
                    val label = enteredId?.let { id ->
                        MusicTheoryCatalog.displayNoteName(id, preferFlats = item.preferFlats)
                    } ?: if (slot == 0) {
                        MusicTheoryCatalog.displayNoteName(
                            MusicTheoryCatalog.canonicalNoteId(item.targetMidis.first()),
                            preferFlats = item.preferFlats,
                        ) + "*"
                    } else {
                        "${slot + 1}"
                    }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(7.dp))
                            .background(CadenceSurfaceRecessed)
                            .border(1.dp, borderColor, RoundedCornerShape(7.dp))
                            .padding(vertical = 6.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 10.5.sp,
                                fontWeight = if (enteredId != null) FontWeight.Bold else FontWeight.Medium,
                            ),
                            color = when (matched) {
                                true -> CadenceEmerald
                                false -> CadenceErrorVivid
                                null -> if (enteredId != null) CadenceOnSurface else CadenceOnSurfaceVariant
                            },
                            maxLines = 1,
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Row 1: Audio playback & Hint
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Button(
                    onClick = {
                        haptics.keyTap()
                        onPlaySequence(MelodicDictationEngine.buildTonicAndMelodySequence(item), 460)
                    },
                    modifier = Modifier.weight(1.65f),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 4.dp, vertical = 10.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CadencePrimary,
                        contentColor = CadenceOnPrimary,
                    ),
                ) {
                    Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = null, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(3.dp))
                    Text(
                        text = "Play Key + Melody",
                        style = MaterialTheme.typography.labelMedium.copy(fontSize = 11.sp, fontWeight = FontWeight.Bold),
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                OutlinedButton(
                    onClick = {
                        haptics.keyTap()
                        val enteredMidis = enteredNoteIds.mapNotNull { MelodicDictationEngine.safeNoteIdToMidi(it) }
                        if (enteredMidis.isNotEmpty()) {
                            onPlaySequence(enteredMidis.map { listOf(it) }, 420)
                        }
                    },
                    enabled = enteredNoteIds.isNotEmpty(),
                    modifier = Modifier.weight(0.75f),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 4.dp, vertical = 10.dp),
                ) {
                    Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(2.dp))
                    Text(
                        text = "Replay",
                        style = MaterialTheme.typography.labelMedium.copy(fontSize = 11.sp, fontWeight = FontWeight.Bold),
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                OutlinedButton(
                    onClick = {
                        haptics.keyTap()
                        val eval = evaluation
                        val nextSlot = eval?.firstMismatchIndex ?: enteredNoteIds.size.coerceAtMost(targetIds.lastIndex)
                        hintSlotIndex = nextSlot
                        val hintMidi = item.targetMidis.getOrNull(nextSlot)
                        if (hintMidi != null) {
                            onPlaySequence(listOf(listOf(hintMidi)), 460)
                        }
                    },
                    modifier = Modifier.weight(0.65f),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 4.dp, vertical = 10.dp),
                ) {
                    Icon(Icons.Filled.Lightbulb, contentDescription = null, modifier = Modifier.size(14.dp), tint = CadenceAmberGold)
                    Spacer(modifier = Modifier.width(2.dp))
                    Text(
                        text = "Hint",
                        style = MaterialTheme.typography.labelMedium.copy(fontSize = 11.sp, fontWeight = FontWeight.Bold),
                        color = CadenceAmberGold,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Row 2: Undo / Clear / Check
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                OutlinedButton(
                    onClick = {
                        haptics.keyTap()
                        if (enteredNoteIds.isNotEmpty()) {
                            enteredNoteIds = enteredNoteIds.dropLast(1)
                            evaluation = null
                        }
                    },
                    enabled = enteredNoteIds.isNotEmpty(),
                    modifier = Modifier.weight(0.8f),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 10.dp),
                ) {
                    Text("Undo", style = MaterialTheme.typography.labelMedium, maxLines = 1, softWrap = false)
                }
                OutlinedButton(
                    onClick = {
                        haptics.keyTap()
                        enteredNoteIds = emptyList()
                        evaluation = null
                        hintSlotIndex = null
                    },
                    enabled = enteredNoteIds.isNotEmpty(),
                    modifier = Modifier.weight(0.8f),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 10.dp),
                ) {
                    Text("Clear", style = MaterialTheme.typography.labelMedium, maxLines = 1, softWrap = false)
                }
                Button(
                    onClick = {
                        haptics.keyTap()
                        val eval = MelodicDictationEngine.evaluate(item.targetMidis, enteredNoteIds)
                        evaluation = eval
                        if (eval.exactMatch) {
                            onPlaySuccessChime()
                            onRecordDictationResult(true, 30, item.id)
                        } else {
                            onPlayErrorTone()
                            onRecordDictationResult(false, 0, item.id)
                        }
                    },
                    enabled = enteredNoteIds.size == item.targetMidis.size,
                    modifier = Modifier.weight(1.4f),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CadenceSecondary,
                        contentColor = CadenceOnPrimary,
                    ),
                ) {
                    Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(15.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Check Dictation",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            evaluation?.let { eval ->
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = if (eval.exactMatch) {
                        "Perfect dictation (${eval.scorePercent}% • +30 XP)! Every pitch on the staff matches."
                    } else {
                        val firstBad = (eval.firstMismatchIndex ?: 0) + 1
                        "Scored ${eval.scorePercent}%. Check slot #$firstBad or tap Hint / Play Key + Melody."
                    },
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                    color = if (eval.exactMatch) CadenceEmerald else CadenceAmberGold,
                )
            }
        }

        // Interactive Piano Keybed for Staff Entry
        TouchPianoKeybed(
            selectedNoteId = enteredNoteIds.lastOrNull(),
            onNoteSelected = { noteId ->
                haptics.keyTap()
                onPlayNote(noteId)
                appendNote(noteId)
            },
            completedNoteIds = enteredNoteIds,
            nextTargetNoteId = hintNoteId,
            selectedCorrect = evaluation?.exactMatch,
            preferFlats = item.preferFlats,
            minWhiteMidi = 60,
            maxWhiteMidi = 72,
            keyLabelMode = keyLabelMode,
        )
    }
}

@Composable
private fun DictationTrebleStaffCanvas(
    targetMidis: List<Int>,
    enteredNoteIds: List<String>,
    evaluation: DictationEvaluation?,
    hintSlotIndex: Int?,
    preferFlats: Boolean,
) {
    val diatonicMapSharps = intArrayOf(0, 0, 1, 1, 2, 3, 3, 4, 4, 5, 5, 6)
    val diatonicMapFlats = intArrayOf(0, 1, 1, 2, 2, 3, 4, 4, 5, 5, 6, 6)
    val sharpPcs = setOf(1, 3, 6, 8, 10)

    fun diatonicStep(midi: Int): Int {
        val safe = midi.coerceIn(48, 84)
        val oct = (safe / 12) - 1
        val pc = ((safe % 12) + 12) % 12
        val stepMap = if (preferFlats) diatonicMapFlats else diatonicMapSharps
        return oct * 7 + stepMap[pc]
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(162.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(CadenceSurfaceContainerLowest)
            .border(1.dp, CadenceCardBorder, RoundedCornerShape(12.dp))
            .semantics {
                contentDescription = "Treble dictation staff showing ${enteredNoteIds.size} of ${targetMidis.size} entered notes"
            }
            .padding(horizontal = 12.dp, vertical = 10.dp),
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val lineGap = 11.dp.toPx()
            val halfStepY = lineGap * 0.5f
            val trebleTopY = 38.dp.toPx()
            val trebleBottomY = trebleTopY + lineGap * 4f
            val startX = w * 0.04f
            val endX = w * 0.96f

            for (line in 0..4) {
                val y = trebleTopY + line * lineGap
                drawLine(CadenceStaveLine.copy(alpha = 0.45f), Offset(startX, y), Offset(endX, y), 1.2.dp.toPx())
            }

            val count = targetMidis.size.coerceAtLeast(1)
            val usableW = w * 0.82f
            val slotW = usableW / count
            val leftPad = w * 0.12f

            // Starting anchor cue gently ghosted at slot 0 before first note is entered
            if (enteredNoteIds.isEmpty() && targetMidis.isNotEmpty()) {
                val anchorMidi = targetMidis.first()
                val anchorStep = diatonicStep(anchorMidi)
                val anchorY = trebleBottomY - (anchorStep - 30) * halfStepY
                val anchorX = leftPad + slotW * 0.4f
                if (anchorStep <= 28) {
                    val ledgerY = trebleBottomY + 2 * halfStepY
                    drawLine(CadenceStaveLine.copy(alpha = 0.45f), Offset(anchorX - 9.dp.toPx(), ledgerY), Offset(anchorX + 9.dp.toPx(), ledgerY), 1.2.dp.toPx())
                }
                drawOval(
                    color = CadenceAmberGold.copy(alpha = 0.45f),
                    topLeft = Offset(anchorX - 6.dp.toPx(), anchorY - 4.dp.toPx()),
                    size = Size(12.dp.toPx(), 8.dp.toPx()),
                    style = Stroke(width = 1.8.dp.toPx()),
                )
            }

            for (slot in 0 until count) {
                val cx = leftPad + slotW * slot + slotW * 0.4f
                val enteredId = enteredNoteIds.getOrNull(slot)
                if (enteredId == null) {
                    // Subtle rhythmic beat placeholder dot below staff
                    val isHintSlot = slot == hintSlotIndex
                    drawCircle(
                        color = if (isHintSlot) CadenceAmberGold else CadenceStaveLine.copy(alpha = 0.35f),
                        radius = if (isHintSlot) 4.dp.toPx() else 2.5.dp.toPx(),
                        center = Offset(cx, trebleBottomY + 24.dp.toPx()),
                    )
                    if (isHintSlot) {
                        val hintMidi = targetMidis[slot]
                        val hStep = diatonicStep(hintMidi)
                        val hY = trebleBottomY - (hStep - 30) * halfStepY
                        drawOval(
                            color = CadenceAmberGold,
                            topLeft = Offset(cx - 5.5.dp.toPx(), hY - 3.8.dp.toPx()),
                            size = Size(11.dp.toPx(), 7.6.dp.toPx()),
                            style = Stroke(width = 2.dp.toPx()),
                        )
                    }
                } else {
                    val midi = MelodicDictationEngine.safeNoteIdToMidi(enteredId) ?: 60
                    val step = diatonicStep(midi)
                    val ny = trebleBottomY - (step - 30) * halfStepY
                    val matchState = evaluation?.matchesPerSlot?.getOrNull(slot)
                    val color = when (matchState) {
                        true -> CadenceEmerald
                        false -> CadenceErrorVivid
                        null -> if (slot == hintSlotIndex) CadenceAmberGold else CadencePrimary
                    }

                    if (step <= 28) {
                        val ledgerY = trebleBottomY + 2 * halfStepY
                        drawLine(CadenceStaveLine, Offset(cx - 9.dp.toPx(), ledgerY), Offset(cx + 9.dp.toPx(), ledgerY), 1.3.dp.toPx())
                    }
                    // Draw accidental mark left of notehead if black key
                    if ((((midi % 12) + 12) % 12) in sharpPcs) {
                        drawCircle(
                            color = CadenceAmberGold,
                            radius = 2.4.dp.toPx(),
                            center = Offset(cx - 10.dp.toPx(), ny),
                        )
                    }
                    drawOval(
                        color = color,
                        topLeft = Offset(cx - 5.8.dp.toPx(), ny - 4.dp.toPx()),
                        size = Size(11.6.dp.toPx(), 8.dp.toPx()),
                    )
                    val stemUp = step < 34
                    val stemX = if (stemUp) cx + 5.2.dp.toPx() else cx - 5.2.dp.toPx()
                    val stemEndY = if (stemUp) ny - 22.dp.toPx() else ny + 22.dp.toPx()
                    drawLine(
                        color = color,
                        start = Offset(stemX, ny),
                        end = Offset(stemX, stemEndY),
                        strokeWidth = 1.7.dp.toPx(),
                    )
                }
            }
        }
    }
}
