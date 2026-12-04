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
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import au.curatedtech.musictheorymaster.model.CagedChordFamily
import au.curatedtech.musictheorymaster.model.CagedShapeKind
import au.curatedtech.musictheorymaster.model.Drop2InversionSlot
import au.curatedtech.musictheorymaster.model.Drop2StringSet
import au.curatedtech.musictheorymaster.model.GuitarCagedMatrixEngine
import au.curatedtech.musictheorymaster.model.SolvedMatrixVoicing
import au.curatedtech.musictheorymaster.ui.components.CadenceTagChip
import au.curatedtech.musictheorymaster.ui.components.rememberCadenceHaptics
import au.curatedtech.musictheorymaster.ui.theme.CadenceAmberGold
import au.curatedtech.musictheorymaster.ui.theme.CadenceCardBorder
import au.curatedtech.musictheorymaster.ui.theme.CadenceEmerald
import au.curatedtech.musictheorymaster.ui.theme.CadenceErrorVivid
import au.curatedtech.musictheorymaster.ui.theme.CadenceOnPrimary
import au.curatedtech.musictheorymaster.ui.theme.CadenceOnSurface
import au.curatedtech.musictheorymaster.ui.theme.CadenceOnSurfaceVariant
import au.curatedtech.musictheorymaster.ui.theme.CadenceOutline
import au.curatedtech.musictheorymaster.ui.theme.CadencePrimary
import au.curatedtech.musictheorymaster.ui.theme.CadenceSecondary
import au.curatedtech.musictheorymaster.ui.theme.CadenceSelectedTint
import au.curatedtech.musictheorymaster.ui.theme.CadenceSurfaceFloating
import au.curatedtech.musictheorymaster.ui.theme.CadenceSurfaceRecessed

@Composable
fun GuitarCagedMatrixSection(
    onPlayProgression: (List<List<Int>>) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val haptics = rememberCadenceHaptics()
    var useDrop2Mode by remember { mutableStateOf(false) }
    var rootIdx by remember { mutableIntStateOf(0) }
    var family by remember { mutableStateOf(CagedChordFamily.Maj7) }
    var selectedShape by remember { mutableStateOf(CagedShapeKind.CShape) }
    var selectedStringSet by remember { mutableStateOf(Drop2StringSet.Strings4321) }
    var selectedInversion by remember { mutableStateOf(Drop2InversionSlot.RootPos) }

    var quizIdx by remember { mutableIntStateOf(0) }
    var selectedQuizOpt by remember(quizIdx) { mutableStateOf<Int?>(null) }
    var quizVerified by remember(quizIdx) { mutableStateOf<Boolean?>(null) }
    val activeQuiz = GuitarCagedMatrixEngine.quizQuestions[quizIdx % GuitarCagedMatrixEngine.quizQuestions.size]

    val (rootLbl, rootPc) = GuitarCagedMatrixEngine.rootChoices[rootIdx.coerceIn(0, GuitarCagedMatrixEngine.rootChoices.lastIndex)]
    val activeVoicing = remember(useDrop2Mode, rootPc, family, selectedShape, selectedStringSet, selectedInversion) {
        if (useDrop2Mode) {
            GuitarCagedMatrixEngine.solveDrop2Inversion(rootPc, selectedStringSet, selectedInversion, family)
        } else {
            GuitarCagedMatrixEngine.solveCagedShape(rootPc, selectedShape, family)
        }
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        // CAGED vs Drop-2 Matrix switch
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            listOf(false to "CAGED 5 Shapes", true to "Drop-2 String Sets").forEach { (isDrop, label) ->
                val selected = useDrop2Mode == isDrop
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (selected) CadenceSelectedTint else CadenceSurfaceRecessed)
                        .border(1.dp, if (selected) CadenceAmberGold else CadenceCardBorder, RoundedCornerShape(8.dp))
                        .clickable {
                            haptics.keyTap()
                            useDrop2Mode = isDrop
                        }
                        .padding(vertical = 6.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp, fontWeight = FontWeight.Bold),
                        color = if (selected) CadenceAmberGold else CadenceOnSurfaceVariant,
                        maxLines = 1,
                    )
                }
            }
        }

        // Root Picker
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            GuitarCagedMatrixEngine.rootChoices.forEachIndexed { idx, (lbl, _) ->
                val sel = idx == rootIdx
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(7.dp))
                        .background(if (sel) CadenceSelectedTint else CadenceSurfaceRecessed)
                        .border(1.dp, if (sel) CadencePrimary else CadenceCardBorder, RoundedCornerShape(7.dp))
                        .clickable {
                            haptics.keyTap()
                            rootIdx = idx
                        }
                        .padding(vertical = 5.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(lbl, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = if (sel) CadencePrimary else CadenceOnSurface)
                }
            }
        }

        // Quality Picker
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            CagedChordFamily.entries.forEach { fam ->
                val sel = fam == family
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (sel) CadenceSelectedTint else CadenceSurfaceRecessed)
                        .border(1.dp, if (sel) CadenceSecondary else CadenceCardBorder, RoundedCornerShape(8.dp))
                        .clickable {
                            haptics.keyTap()
                            family = fam
                        }
                        .padding(vertical = 6.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(fam.label, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = if (sel) CadenceSecondary else CadenceOnSurfaceVariant, maxLines = 1)
                }
            }
        }

        // CAGED Shapes or Drop-2 String Set + Inversion selector
        if (!useDrop2Mode) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                CagedShapeKind.entries.forEach { shape ->
                    val sel = shape == selectedShape
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (sel) CadenceSelectedTint else CadenceSurfaceFloating)
                            .border(1.dp, if (sel) CadenceEmerald else CadenceCardBorder, RoundedCornerShape(8.dp))
                            .clickable {
                                haptics.keyTap()
                                selectedShape = shape
                            }
                            .padding(vertical = 7.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text("${shape.letter}-Form", style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp, fontWeight = FontWeight.Bold), color = if (sel) CadenceEmerald else CadenceOnSurface, maxLines = 1)
                    }
                }
            }
        } else {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Drop2StringSet.entries.forEach { ss ->
                    val sel = ss == selectedStringSet
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (sel) CadenceSelectedTint else CadenceSurfaceFloating)
                            .border(1.dp, if (sel) CadenceEmerald else CadenceCardBorder, RoundedCornerShape(8.dp))
                            .clickable {
                                haptics.keyTap()
                                selectedStringSet = ss
                            }
                            .padding(vertical = 6.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(ss.shortLabel, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = if (sel) CadenceEmerald else CadenceOnSurface, maxLines = 1)
                    }
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                Drop2InversionSlot.entries.forEach { inv ->
                    val sel = inv == selectedInversion
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (sel) CadenceSelectedTint else CadenceSurfaceRecessed)
                            .border(1.dp, if (sel) CadenceAmberGold else CadenceCardBorder, RoundedCornerShape(8.dp))
                            .clickable {
                                haptics.keyTap()
                                selectedInversion = inv
                            }
                            .padding(vertical = 6.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(inv.shortLabel, style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp, fontWeight = FontWeight.Bold), color = if (sel) CadenceAmberGold else CadenceOnSurfaceVariant, maxLines = 1)
                    }
                }
            }
        }

        // Active Voicing Summary + Diagram + ASCII Tab
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(CadenceSurfaceRecessed)
                .border(1.dp, CadenceCardBorder, RoundedCornerShape(10.dp))
                .padding(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                GuitarMatrixDiagramCanvas(
                    voicing = activeVoicing,
                    modifier = Modifier
                        .width(120.dp)
                        .height(106.dp),
                )
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "${activeVoicing.title}",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = CadenceOnSurface,
                    )
                    Text(
                        text = "${activeVoicing.rootStringLabel} • Span ${activeVoicing.fretSpan}fr • Fr ${activeVoicing.minDisplayedFret}",
                        style = MaterialTheme.typography.labelSmall,
                        color = CadenceAmberGold,
                    )
                    Text(
                        text = "Notes: ${activeVoicing.noteNames.joinToString(" ")}",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = CadenceEmerald,
                    )
                    Text(
                        text = activeVoicing.asciiTab,
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace, fontSize = 10.sp),
                        color = CadenceOnSurfaceVariant,
                    )
                }
            }
        }

        // Play Buttons (unique Tool labels!)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Button(
                onClick = {
                    haptics.confirm()
                    if (activeVoicing.soundingMidis.isNotEmpty()) {
                        onPlayProgression(listOf(activeVoicing.soundingMidis))
                    }
                },
                modifier = Modifier.weight(0.95f),
                shape = RoundedCornerShape(10.dp),
                contentPadding = PaddingValues(horizontal = 6.dp, vertical = 10.dp),
                colors = ButtonDefaults.buttonColors(containerColor = CadencePrimary, contentColor = CadenceOnPrimary),
            ) {
                Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(3.dp))
                Text("Hear Grip ($rootLbl${family.suffix})", style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp, fontWeight = FontWeight.Bold), maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis)
            }
            OutlinedButton(
                onClick = {
                    haptics.keyTap()
                    val run = if (useDrop2Mode) {
                        GuitarCagedMatrixEngine.buildAllDrop2InversionsRun(rootPc, selectedStringSet, family).map { it.soundingMidis }
                    } else {
                        CagedShapeKind.entries.map { GuitarCagedMatrixEngine.solveCagedShape(rootPc, it, family).soundingMidis }
                    }.filter { it.isNotEmpty() }
                    if (run.isNotEmpty()) {
                        onPlayProgression(run)
                    }
                },
                modifier = Modifier.weight(1.15f),
                shape = RoundedCornerShape(10.dp),
                contentPadding = PaddingValues(horizontal = 6.dp, vertical = 10.dp),
            ) {
                Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = null, modifier = Modifier.size(15.dp), tint = CadenceSecondary)
                Spacer(modifier = Modifier.width(3.dp))
                Text("Play 4-Inversion Neck Run", style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp, fontWeight = FontWeight.Bold), color = CadenceSecondary, maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis)
            }
        }

        // Inline CAGED & Drop-2 Matrix Drill
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(CadenceSurfaceFloating)
                .border(1.dp, CadenceCardBorder, RoundedCornerShape(10.dp))
                .padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("CAGED & Drop-2 Matrix Drill", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = CadenceOnSurface)
                CadenceTagChip(text = "Q${(quizIdx % GuitarCagedMatrixEngine.quizQuestions.size) + 1}/${GuitarCagedMatrixEngine.quizQuestions.size}", accent = CadenceAmberGold)
            }
            Text(text = activeQuiz.prompt, style = MaterialTheme.typography.bodySmall, color = CadenceOnSurface)
            activeQuiz.options.forEachIndexed { idx, opt ->
                val isSel = selectedQuizOpt == idx
                val isCorrect = idx == activeQuiz.correctIndex
                val borderCol = when {
                    quizVerified != null && isCorrect -> CadenceEmerald
                    quizVerified != null && isSel && !isCorrect -> CadenceErrorVivid
                    isSel -> CadencePrimary
                    else -> CadenceCardBorder
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (isSel) CadenceSelectedTint else CadenceSurfaceRecessed)
                        .border(1.dp, borderCol, RoundedCornerShape(8.dp))
                        .clickable(enabled = quizVerified == null) {
                            selectedQuizOpt = idx
                            val ok = idx == activeQuiz.correctIndex
                            quizVerified = ok
                            if (ok) haptics.confirm() else haptics.reject()
                        }
                        .padding(horizontal = 10.dp, vertical = 7.dp),
                ) {
                    Text(text = opt, style = MaterialTheme.typography.bodySmall, color = CadenceOnSurface)
                }
            }
            if (quizVerified != null) {
                Text(text = activeQuiz.explanation, style = MaterialTheme.typography.bodySmall, color = if (quizVerified == true) CadenceEmerald else CadenceAmberGold)
                Button(
                    onClick = {
                        haptics.keyTap()
                        quizIdx = (quizIdx + 1) % GuitarCagedMatrixEngine.quizQuestions.size
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = CadenceSecondary, contentColor = CadenceOnPrimary),
                ) {
                    Text("Next Guitar Matrix Question", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
                }
            }
        }
    }
}

@Composable
private fun GuitarMatrixDiagramCanvas(
    voicing: SolvedMatrixVoicing,
    modifier: Modifier = Modifier,
) {
    val lineCol = CadenceOutline.copy(alpha = 0.6f)
    val dotCol = CadencePrimary
    val openCol = CadenceEmerald
    val muteCol = CadenceErrorVivid

    Canvas(modifier = modifier) {
        val stringCount = 6
        val fretRows = 5
        val leftPad = 14f
        val topPad = 14f
        val gridW = size.width - leftPad * 2f
        val gridH = size.height - topPad - 8f
        val xStep = gridW / (stringCount - 1).toFloat()
        val yStep = gridH / fretRows.toFloat()

        for (f in 0..fretRows) {
            val y = topPad + f * yStep
            drawLine(
                color = lineCol,
                start = Offset(leftPad, y),
                end = Offset(leftPad + gridW, y),
                strokeWidth = if (f == 0 && voicing.minDisplayedFret == 1) 4f else 1.5f,
            )
        }
        for (s in 0 until stringCount) {
            val x = leftPad + s * xStep
            drawLine(lineCol, Offset(x, topPad), Offset(x, topPad + gridH), strokeWidth = 1.6f)
            when (val fret = voicing.fretsLowToHigh.getOrNull(s)) {
                null -> {
                    drawLine(muteCol, Offset(x - 4f, 2f), Offset(x + 4f, 10f), strokeWidth = 2f)
                    drawLine(muteCol, Offset(x + 4f, 2f), Offset(x - 4f, 10f), strokeWidth = 2f)
                }
                0 -> drawCircle(openCol, radius = 4f, center = Offset(x, 6f))
                else -> {
                    val relRow = (fret - voicing.minDisplayedFret + 1).coerceIn(1, fretRows)
                    val dotY = topPad + (relRow - 0.5f) * yStep
                    drawCircle(dotCol, radius = 6f, center = Offset(x, dotY))
                }
            }
        }
    }
}
