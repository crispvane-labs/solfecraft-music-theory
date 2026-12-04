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
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import au.curatedtech.musictheorymaster.model.SymmetricScaleEarEngine
import au.curatedtech.musictheorymaster.model.SymmetricScaleType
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
import au.curatedtech.musictheorymaster.ui.theme.CadenceSurfaceFloating
import au.curatedtech.musictheorymaster.ui.theme.CadenceSurfaceRecessed
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun SymmetricScaleEarSection(
    onPlayProgression: (List<List<Int>>, Int) -> Unit = { _, _ -> },
    onPlaySuccessChime: () -> Unit = {},
    onPlayErrorTone: () -> Unit = {},
    onRecordXpBonus: (Int) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val haptics = rememberCadenceHaptics()
    var round by remember { mutableIntStateOf(0) }
    var streak by remember { mutableIntStateOf(0) }
    var solvedCount by remember { mutableIntStateOf(0) }
    var selectedGuess by remember(round) { mutableStateOf<SymmetricScaleType?>(null) }
    var earVerified by remember(round) { mutableStateOf<Boolean?>(null) }

    val challenge = remember(round) { SymmetricScaleEarEngine.buildChallenge(round) }

    var exploreType by remember { mutableStateOf(SymmetricScaleType.AlteredDominant) }
    var exploreRootIdx by remember { mutableIntStateOf(0) }
    val (exploreRootLbl, exploreRootPc) = SymmetricScaleEarEngine.rootChoices[exploreRootIdx]

    var quizIdx by remember { mutableIntStateOf(0) }
    var selectedQuizOpt by remember(quizIdx) { mutableStateOf<Int?>(null) }
    var quizVerified by remember(quizIdx) { mutableStateOf<Boolean?>(null) }
    val activeQuiz = SymmetricScaleEarEngine.quizQuestions[quizIdx % SymmetricScaleEarEngine.quizQuestions.size]

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // 1. Blind Ear Trainer Card
        CadenceCard(borderColor = CadencePrimary.copy(alpha = 0.35f)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "SYMMETRIC & ALTERED COLOR EAR TRAINER",
                        style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.7.sp, fontWeight = FontWeight.Bold),
                        color = CadenceSecondary,
                    )
                    Text(
                        text = "Round #${round + 1} • Root ${challenge.rootLabel}",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = CadenceOnSurface,
                    )
                }
                Spacer(modifier = Modifier.width(6.dp))
                CadenceTagChip(text = "Streak $streak | ✓$solvedCount", accent = CadenceEmerald)
            }

            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Listen to the ascending symmetric or altered color scale and chord voicing, then identify the scale.",
                style = MaterialTheme.typography.bodySmall,
                color = CadenceOnSurfaceVariant,
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Button(
                    onClick = {
                        haptics.keyTap()
                        onPlayProgression(challenge.scaleMidis.map { listOf(it) }, 320)
                    },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = CadencePrimary, contentColor = CadenceOnPrimary),
                ) {
                    Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Hear Mystery Scale", style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp, fontWeight = FontWeight.Bold), maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis)
                }
                OutlinedButton(
                    onClick = {
                        haptics.keyTap()
                        onPlayProgression(listOf(challenge.voicingMidis), 800)
                    },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 10.dp),
                ) {
                    Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = null, modifier = Modifier.size(15.dp), tint = CadenceSecondary)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Play Color Chord", style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp, fontWeight = FontWeight.Bold), color = CadenceSecondary, maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis)
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // 6 scale choices arranged in 2 rows of 3
            val types = SymmetricScaleType.entries
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                types.chunked(2).forEach { pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        pair.forEach { optionType ->
                            val isSel = selectedGuess == optionType
                            val isAnswer = optionType == challenge.targetScale
                            val border = when {
                                earVerified != null && isAnswer -> CadenceEmerald
                                earVerified != null && isSel && !isAnswer -> CadenceErrorVivid
                                isSel -> CadencePrimary
                                else -> CadenceCardBorder
                            }
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(9.dp))
                                    .background(if (isSel) CadenceSelectedTint else CadenceSurfaceFloating)
                                    .border(1.dp, border, RoundedCornerShape(9.dp))
                                    .clickable(enabled = earVerified == null) {
                                        selectedGuess = optionType
                                        val ok = optionType == challenge.targetScale
                                        earVerified = ok
                                        if (ok) {
                                            haptics.confirm()
                                            streak += 1
                                            solvedCount += 1
                                            onPlaySuccessChime()
                                            onRecordXpBonus(25)
                                        } else {
                                            haptics.reject()
                                            streak = 0
                                            onPlayErrorTone()
                                        }
                                    }
                                    .padding(horizontal = 6.dp, vertical = 9.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = optionType.shortLabel,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = if (earVerified != null && isAnswer) CadenceEmerald else CadenceOnSurface,
                                    maxLines = 1,
                                    softWrap = false,
                                )
                            }
                        }
                    }
                }
            }

            if (earVerified != null) {
                Spacer(modifier = Modifier.height(8.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(9.dp))
                        .background(CadenceSurfaceRecessed)
                        .border(1.dp, if (earVerified == true) CadenceEmerald else CadenceAmberGold, RoundedCornerShape(9.dp))
                        .padding(9.dp),
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(
                            text = "${challenge.rootLabel} ${challenge.targetScale.label} (${challenge.targetScale.intervalFormula})",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = if (earVerified == true) CadenceEmerald else CadenceAmberGold,
                        )
                        Text(
                            text = "Pitches: ${challenge.noteLabels.joinToString(" – ")} • ${challenge.targetScale.colorSummary}",
                            style = MaterialTheme.typography.bodySmall,
                            color = CadenceOnSurfaceVariant,
                        )
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                Button(
                    onClick = {
                        haptics.keyTap()
                        round += 1
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = CadenceSecondary, contentColor = CadenceOnPrimary),
                ) {
                    Text("Next Symmetric Ear Challenge", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
                }
            }
        }

        // 2. Interactive Pitch-Class Symmetry Clock & Mode Reference
        CadenceCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "$exploreRootLbl ${exploreType.label}",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = CadenceOnSurface,
                )
                CadenceTagChip(
                    text = "${SymmetricScaleEarEngine.distinctTranspositions(exploreType)} Unique Pools",
                    accent = CadenceAmberGold,
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Harmonic Use: ${exploreType.harmonicUse} • Steps: ${exploreType.intervalFormula}",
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
                SymmetricScaleType.entries.forEach { t ->
                    val selected = t == exploreType
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(if (selected) CadenceSelectedTint else CadenceSurfaceFloating)
                            .border(1.dp, if (selected) CadencePrimary else CadenceCardBorder, CircleShape)
                            .clickable {
                                haptics.keyTap()
                                exploreType = t
                            }
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                    ) {
                        Text(
                            text = t.shortLabel,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = if (selected) CadencePrimary else CadenceOnSurfaceVariant,
                            maxLines = 1,
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                SymmetricScaleEarEngine.rootChoices.forEachIndexed { idx, (lbl, _) ->
                    val selected = idx == exploreRootIdx
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(7.dp))
                            .background(if (selected) CadenceSelectedTint else CadenceSurfaceRecessed)
                            .border(1.dp, if (selected) CadenceAmberGold else CadenceCardBorder, RoundedCornerShape(7.dp))
                            .clickable {
                                haptics.keyTap()
                                exploreRootIdx = idx
                            }
                            .padding(vertical = 5.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(lbl, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = if (selected) CadenceAmberGold else CadenceOnSurface)
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                val activePcs = SymmetricScaleEarEngine.pitchClassSet(exploreRootPc, exploreType)
                SymmetricClockCanvas(
                    rootPc = exploreRootPc,
                    pitchClasses = activePcs,
                    modifier = Modifier.size(116.dp),
                )
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = exploreType.colorSummary,
                        style = MaterialTheme.typography.bodySmall,
                        color = CadenceOnSurfaceVariant,
                    )
                    OutlinedButton(
                        onClick = {
                            haptics.keyTap()
                            onPlayProgression(SymmetricScaleEarEngine.buildScaleMidis(exploreRootPc, exploreType).map { listOf(it) }, 300)
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(9.dp),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 7.dp),
                    ) {
                        Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(15.dp), tint = CadenceSecondary)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Audition Reference Scale", style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp, fontWeight = FontWeight.Bold), color = CadenceSecondary, maxLines = 1, softWrap = false)
                    }
                }
            }
        }

        // 3. Quiz Card
        CadenceCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(text = "Symmetric & Altered Theory Drill", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = CadenceOnSurface)
                CadenceTagChip(text = "Q${(quizIdx % SymmetricScaleEarEngine.quizQuestions.size) + 1}/${SymmetricScaleEarEngine.quizQuestions.size}", accent = CadenceAmberGold)
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = activeQuiz.prompt, style = MaterialTheme.typography.bodyMedium, color = CadenceOnSurface)
            Spacer(modifier = Modifier.height(8.dp))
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
                        .padding(vertical = 3.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (isSel) CadenceSelectedTint else CadenceSurfaceFloating)
                        .border(1.dp, borderCol, RoundedCornerShape(10.dp))
                        .clickable(enabled = quizVerified == null) {
                            selectedQuizOpt = idx
                            val ok = idx == activeQuiz.correctIndex
                            quizVerified = ok
                            if (ok) {
                                haptics.confirm()
                                onPlaySuccessChime()
                                onRecordXpBonus(20)
                            } else {
                                haptics.reject()
                                onPlayErrorTone()
                            }
                        }
                        .padding(horizontal = 12.dp, vertical = 9.dp),
                ) {
                    Text(text = opt, style = MaterialTheme.typography.bodySmall, color = CadenceOnSurface)
                }
            }
            if (quizVerified != null) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(text = activeQuiz.explanation, style = MaterialTheme.typography.bodySmall, color = if (quizVerified == true) CadenceEmerald else CadenceAmberGold)
                Spacer(modifier = Modifier.height(8.dp))
                Button(
                    onClick = {
                        haptics.keyTap()
                        quizIdx = (quizIdx + 1) % SymmetricScaleEarEngine.quizQuestions.size
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = CadenceSecondary, contentColor = CadenceOnPrimary),
                ) {
                    Text("Next Symmetric Question", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
                }
            }
        }
    }
}

@Composable
private fun SymmetricClockCanvas(
    rootPc: Int,
    pitchClasses: Set<Int>,
    modifier: Modifier = Modifier,
) {
    val activeCol = CadencePrimary
    val rootCol = CadenceAmberGold
    val idleCol = CadenceOnSurfaceVariant

    Canvas(modifier = modifier) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val radius = (minOf(size.width, size.height) / 2f) - 10.dp.toPx()

        drawCircle(color = idleCol.copy(alpha = 0.25f), radius = radius, center = Offset(cx, cy), style = Stroke(width = 1.5.dp.toPx()))

        val sortedPts = (0 until 12).map { pc ->
            val angle = -PI / 2.0 + (pc * PI / 6.0)
            Offset(cx + (radius * cos(angle)).toFloat(), cy + (radius * sin(angle)).toFloat())
        }

        val orderedActive = (0 until 12).filter { ((it - rootPc + 12) % 12).let { _ -> it in pitchClasses } }
        if (orderedActive.size >= 2) {
            val poly = Path()
            orderedActive.forEachIndexed { idx, pc ->
                val p = sortedPts[pc]
                if (idx == 0) poly.moveTo(p.x, p.y) else poly.lineTo(p.x, p.y)
            }
            poly.close()
            drawPath(poly, color = activeCol.copy(alpha = 0.65f), style = Stroke(width = 2.dp.toPx()))
        }

        (0 until 12).forEach { pc ->
            val p = sortedPts[pc]
            val isRoot = pc == (rootPc % 12 + 12) % 12
            val isMember = pc in pitchClasses
            drawCircle(
                color = when {
                    isRoot -> rootCol
                    isMember -> activeCol
                    else -> idleCol.copy(alpha = 0.35f)
                },
                radius = if (isRoot) 5.5.dp.toPx() else if (isMember) 4.dp.toPx() else 2.2.dp.toPx(),
                center = p,
            )
        }
    }
}
