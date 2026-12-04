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
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import au.curatedtech.musictheorymaster.model.ChromaticChordType
import au.curatedtech.musictheorymaster.model.PlrTransform
import au.curatedtech.musictheorymaster.model.TonnetzChromaticEngine
import au.curatedtech.musictheorymaster.model.TriadState
import au.curatedtech.musictheorymaster.ui.components.CadenceCard
import au.curatedtech.musictheorymaster.ui.components.CadenceTagChip
import au.curatedtech.musictheorymaster.ui.components.rememberCadenceHaptics
import au.curatedtech.musictheorymaster.ui.theme.CadenceAmberGold
import au.curatedtech.musictheorymaster.ui.theme.CadenceCardBorder
import au.curatedtech.musictheorymaster.ui.theme.CadenceEmerald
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
fun TonnetzChromaticSection(
    onPlayProgression: (List<List<Int>>, Int) -> Unit = { _, _ -> },
    onRecordXpBonus: (Int) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val haptics = rememberCadenceHaptics()
    val startState = remember { TriadState(rootPc = 0, isMinor = false) }
    var chainOps by remember { mutableStateOf(listOf(PlrTransform.L)) }
    val chainStates = remember(chainOps) { TonnetzChromaticEngine.applyChain(startState, chainOps) }
    val current = chainStates.last()
    val prev = if (chainStates.size >= 2) chainStates[chainStates.size - 2] else current
    val voiceMoveSt = remember(prev, current) { TonnetzChromaticEngine.parsimoniousVoiceDistance(prev, current) }

    var selectedChrom by remember { mutableStateOf(ChromaticChordType.GermanAug6) }
    var coltraneMode by remember { mutableStateOf(false) }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(CadenceSurfaceRecessed)
                .border(1.dp, CadenceCardBorder, RoundedCornerShape(10.dp))
                .padding(3.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            listOf(false to "Tonnetz PLR", true to "Coltrane Matrix").forEach { (isCol, label) ->
                val sel = coltraneMode == isCol
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (sel) CadenceSelectedTint else CadenceSurfaceRecessed)
                        .border(1.dp, if (sel) CadenceSecondary else CadenceSurfaceRecessed, RoundedCornerShape(8.dp))
                        .clickable {
                            haptics.keyTap()
                            coltraneMode = isCol
                        }
                        .padding(vertical = 8.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = if (sel) CadenceSecondary else CadenceOnSurfaceVariant,
                        maxLines = 1,
                    )
                }
            }
        }

        if (coltraneMode) {
            ColtraneMatrixSection(
                onPlayProgression = onPlayProgression,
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
                        text = "NEO-RIEMANNIAN TONNETZ & +6 LAB",
                        style = MaterialTheme.typography.labelSmall.copy(
                            letterSpacing = 0.8.sp,
                            fontWeight = FontWeight.Bold,
                        ),
                        color = CadenceSecondary,
                    )
                    Text(
                        text = "Parsimonious Voice-Leading Transforms",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = CadenceOnSurface,
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                CadenceTagChip(text = current.chordSymbol(), accent = CadencePrimary)
            }

            Spacer(modifier = Modifier.height(10.dp))

            TonnetzTriangleCanvas(
                current = current,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(146.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(CadenceSurfaceContainerLowest)
                    .border(1.dp, CadenceCardBorder, RoundedCornerShape(12.dp)),
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Chain: ${chainStates.joinToString(" → ") { it.shortSymbol() }} ($voiceMoveSt st last shift)",
                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                color = CadenceEmerald,
            )

            Spacer(modifier = Modifier.height(8.dp))

            // 4 single-row transform buttons: P | L | R | SLIDE
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                PlrTransform.entries.forEach { op ->
                    val nextTriad = TonnetzChromaticEngine.applyTransform(current, op)
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(9.dp))
                            .background(CadenceSurfaceFloating)
                            .border(1.dp, CadencePrimary.copy(alpha = 0.45f), RoundedCornerShape(9.dp))
                            .clickable {
                                haptics.keyTap()
                                val nextOps = if (chainOps.size >= TonnetzChromaticEngine.MAX_CHAIN_STEPS) {
                                    listOf(op)
                                } else {
                                    chainOps + op
                                }
                                chainOps = nextOps
                                onPlayProgression(listOf(nextTriad.voicedMidis()), 560)
                                onRecordXpBonus(2)
                            }
                            .padding(horizontal = 4.dp, vertical = 7.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text(
                            text = op.code,
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = CadencePrimary,
                            maxLines = 1,
                            softWrap = false,
                        )
                        Text(
                            text = "→ ${nextTriad.shortSymbol()}",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            color = CadenceOnSurfaceVariant,
                            maxLines = 1,
                            softWrap = false,
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                TonnetzChromaticEngine.presets.forEach { (title, ops) ->
                    val shortTitle = title.substringBefore(" (")
                    val patternLabel = title.substringAfter("(", "").substringBefore(")")
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .background(CadenceSurfaceRecessed)
                            .border(1.dp, CadenceCardBorder, RoundedCornerShape(8.dp))
                            .clickable {
                                haptics.keyTap()
                                chainOps = ops
                                val seq = TonnetzChromaticEngine.applyChain(startState, ops).map { it.voicedMidis() }
                                onPlayProgression(seq, 520)
                            }
                            .padding(horizontal = 6.dp, vertical = 6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text(
                            text = shortTitle,
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp, fontWeight = FontWeight.Bold),
                            color = CadenceSecondary,
                            maxLines = 1,
                            softWrap = false,
                        )
                        if (patternLabel.isNotEmpty()) {
                            Text(
                                text = patternLabel,
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp),
                                color = CadenceOnSurfaceVariant,
                                maxLines = 1,
                                softWrap = false,
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Button(
                    onClick = {
                        haptics.keyTap()
                        onPlayProgression(chainStates.map { it.voicedMidis() }, 540)
                    },
                    modifier = Modifier.weight(1.3f),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = CadencePrimary, contentColor = CadenceOnPrimary),
                ) {
                    Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Play Chain", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold), maxLines = 1, softWrap = false)
                }
                OutlinedButton(
                    onClick = {
                        haptics.keyTap()
                        chainOps = emptyList()
                    },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp),
                ) {
                    Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(15.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Reset C", style = MaterialTheme.typography.labelMedium, color = CadenceOnSurfaceVariant, maxLines = 1, softWrap = false)
                }
            }
        }

        // Augmented Sixth (+6) & Neapolitan (bII6) Builder
        CadenceCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "CHROMATIC PREDOMINANTS (+6 & ♭II6)",
                        style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.7.sp, fontWeight = FontWeight.Bold),
                        color = CadenceAmberGold,
                    )
                    Text(
                        text = selectedChrom.label,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = CadenceOnSurface,
                    )
                }
                CadenceTagChip(text = selectedChrom.roman, accent = CadenceSecondary)
            }

            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                ChromaticChordType.entries.forEach { chrom ->
                    val active = chrom == selectedChrom
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (active) CadenceSelectedTint else CadenceSurfaceRecessed)
                            .border(1.dp, if (active) CadenceAmberGold else CadenceCardBorder, RoundedCornerShape(8.dp))
                            .clickable {
                                haptics.keyTap()
                                selectedChrom = chrom
                            }
                            .padding(vertical = 7.dp, horizontal = 4.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = chrom.shortLabel,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = if (active) CadenceAmberGold else CadenceOnSurfaceVariant,
                            maxLines = 1,
                            softWrap = false,
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = selectedChrom.description,
                style = MaterialTheme.typography.bodySmall,
                color = CadenceOnSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(10.dp))
            OutlinedButton(
                onClick = {
                    haptics.keyTap()
                    onPlayProgression(TonnetzChromaticEngine.buildChromaticResolution(60, selectedChrom), 680)
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp),
            ) {
                Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp), tint = CadenceAmberGold)
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Hear ${selectedChrom.roman}",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = CadenceAmberGold,
                    maxLines = 1,
                    softWrap = false,
                )
            }
        }
    }
}

@Composable
private fun TonnetzTriangleCanvas(
    current: TriadState,
    modifier: Modifier = Modifier,
) {
    val measurer = rememberTextMeasurer()
    val strokeCol = CadenceStaveLine.copy(alpha = 0.55f)
    val mainCol = if (current.isMinor) CadenceSecondary else CadencePrimary
    val pTriad = TonnetzChromaticEngine.applyTransform(current, PlrTransform.P)
    val lTriad = TonnetzChromaticEngine.applyTransform(current, PlrTransform.L)
    val rTriad = TonnetzChromaticEngine.applyTransform(current, PlrTransform.R)

    Canvas(modifier = modifier) {
        val cx = size.width * 0.5f
        val cy = size.height * 0.44f
        val rMain = 44.dp.toPx()

        val vRoot = Offset(cx - rMain * 0.96f, cy + rMain * 0.42f)
        val vFifth = Offset(cx + rMain * 0.96f, cy + rMain * 0.42f)
        val vThird = Offset(cx, cy - rMain * 0.78f)

        val pAltThird = Offset(cx, cy + rMain * 1.40f)
        val lAltNode = Offset(cx + rMain * 1.84f, cy - rMain * 0.34f)
        val rAltNode = Offset(cx - rMain * 1.84f, cy - rMain * 0.34f)

        // Draw center active triangle + neighbor triangles
        val centerPath = Path().apply {
            moveTo(vRoot.x, vRoot.y)
            lineTo(vFifth.x, vFifth.y)
            lineTo(vThird.x, vThird.y)
            close()
        }
        drawPath(centerPath, mainCol.copy(alpha = 0.24f), style = Fill)
        drawPath(centerPath, mainCol, style = Stroke(width = 2.dp.toPx()))

        listOf(
            Triple(vRoot, vFifth, pAltThird),
            Triple(vThird, vFifth, lAltNode),
            Triple(vRoot, vThird, rAltNode),
        ).forEach { (a, b, c) ->
            val tri = Path().apply {
                moveTo(a.x, a.y)
                lineTo(b.x, b.y)
                lineTo(c.x, c.y)
                close()
            }
            drawPath(tri, strokeCol, style = Stroke(width = 1.3.dp.toPx()))
        }

        fun labelAt(text: String, pos: Offset, color: androidx.compose.ui.graphics.Color) {
            val measured = measurer.measure(
                text = text,
                style = TextStyle(color = color, fontSize = 11.5.sp, fontWeight = FontWeight.Bold),
            )
            drawText(measured, topLeft = Offset(pos.x - measured.size.width / 2f, pos.y - measured.size.height / 2f))
        }

        val centerLabelPos = Offset(cx, (vRoot.y + vFifth.y + vThird.y) / 3f)
        val pLabelPos = Offset(cx, (vRoot.y + vFifth.y + pAltThird.y) / 3f + 2.dp.toPx())
        val lLabelPos = Offset((vThird.x + vFifth.x + lAltNode.x) / 3f + 4.dp.toPx(), (vThird.y + vFifth.y + lAltNode.y) / 3f)
        val rLabelPos = Offset((vThird.x + vRoot.x + rAltNode.x) / 3f - 4.dp.toPx(), (vThird.y + vRoot.y + rAltNode.y) / 3f)

        labelAt(current.shortSymbol(), centerLabelPos, mainCol)
        labelAt("P: ${pTriad.shortSymbol()}", pLabelPos, CadenceAmberGold)
        labelAt("L: ${lTriad.shortSymbol()}", lLabelPos, CadenceEmerald)
        labelAt("R: ${rTriad.shortSymbol()}", rLabelPos, CadenceSecondary)
    }
}
