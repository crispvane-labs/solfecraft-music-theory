package au.curatedtech.musictheorymaster.ui.screens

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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import au.curatedtech.musictheorymaster.model.BitonalPairKind
import au.curatedtech.musictheorymaster.model.ModalBitonalEarEngine
import au.curatedtech.musictheorymaster.model.ModalBitonalTrack
import au.curatedtech.musictheorymaster.model.ModalCadenceKind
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

@Composable
fun ModalBitonalEarSection(
    onPlaySequence: (List<List<Int>>, Int) -> Unit = { _, _ -> },
    onPlaySuccessChime: () -> Unit = {},
    onPlayErrorTone: () -> Unit = {},
    onRecordOutcome: (Boolean, Int, String, String) -> Unit = { _, _, _, _ -> },
    modifier: Modifier = Modifier,
) {
    val haptics = rememberCadenceHaptics()
    var activeTrack by remember { mutableStateOf(ModalBitonalTrack.ModalCadences) }
    var keyIdx by remember { mutableIntStateOf(0) }
    var modalIdx by remember { mutableIntStateOf(0) }
    var bitonalIdx by remember { mutableIntStateOf(0) }
    var quizIdx by remember(activeTrack) { mutableIntStateOf(0) }
    var selectedOption by remember(activeTrack, quizIdx) { mutableStateOf<Int?>(null) }
    var quizVerified by remember(activeTrack, quizIdx) { mutableStateOf<Boolean?>(null) }

    val (keyLabel, rootMidi) = ModalBitonalEarEngine.keyTranspositions[
        keyIdx.coerceIn(0, ModalBitonalEarEngine.keyTranspositions.lastIndex),
    ]
    val activeModal = ModalCadenceKind.entries[modalIdx.coerceIn(0, ModalCadenceKind.entries.lastIndex)]
    val activeBitonal = BitonalPairKind.entries[bitonalIdx.coerceIn(0, BitonalPairKind.entries.lastIndex)]
    val quizPool = if (activeTrack == ModalBitonalTrack.ModalCadences) {
        ModalBitonalEarEngine.modalQuestions
    } else {
        ModalBitonalEarEngine.bitonalQuestions
    }
    val activeQuiz = quizPool[quizIdx % quizPool.size]

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // Track & Key Configurator Card
        CadenceCard(borderColor = CadenceSecondary.copy(alpha = 0.35f)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "MODAL CADENCE & BITONAL EAR TRAINER",
                        style = MaterialTheme.typography.labelSmall.copy(
                            letterSpacing = 0.8.sp,
                            fontWeight = FontWeight.Bold,
                        ),
                        color = CadenceSecondary,
                    )
                    Text(
                        text = if (activeTrack == ModalBitonalTrack.ModalCadences) activeModal.label else activeBitonal.label,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = CadenceOnSurface,
                    )
                }
                CadenceTagChip(
                    text = if (activeTrack == ModalBitonalTrack.ModalCadences) activeModal.romanLabel else activeBitonal.formula,
                    accent = CadenceAmberGold,
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Modal Cadences vs Bitonal Pairs sub-toggle
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(CadenceSurfaceRecessed)
                    .border(1.dp, CadenceCardBorder, RoundedCornerShape(10.dp))
                    .padding(3.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                listOf(
                    ModalBitonalTrack.ModalCadences to "Modal Cadences",
                    ModalBitonalTrack.BitonalPairs to "Bitonal Pairs",
                ).forEach { (trk, lbl) ->
                    val sel = trk == activeTrack
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(7.dp))
                            .background(if (sel) CadencePrimary.copy(alpha = 0.2f) else Color.Transparent)
                            .border(1.dp, if (sel) CadencePrimary.copy(alpha = 0.6f) else Color.Transparent, RoundedCornerShape(7.dp))
                            .clickable {
                                haptics.keyTap()
                                activeTrack = trk
                            }
                            .padding(vertical = 7.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = lbl,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = if (sel) CadencePrimary else CadenceOnSurfaceVariant,
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Key selector row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                ModalBitonalEarEngine.keyTranspositions.forEachIndexed { idx, (kLbl, _) ->
                    val sel = idx == keyIdx
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(7.dp))
                            .background(if (sel) CadenceSecondary.copy(alpha = 0.2f) else CadenceSurfaceRecessed)
                            .border(1.dp, if (sel) CadenceSecondary else CadenceCardBorder, RoundedCornerShape(7.dp))
                            .clickable {
                                haptics.keyTap()
                                keyIdx = idx
                            }
                            .padding(vertical = 6.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = "Key $kLbl",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = if (sel) CadenceSecondary else CadenceOnSurfaceVariant,
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Mode/Polychord selector chips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                if (activeTrack == ModalBitonalTrack.ModalCadences) {
                    ModalCadenceKind.entries.forEachIndexed { idx, kind ->
                        val sel = idx == modalIdx
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(if (sel) CadenceSelectedTint else CadenceSurfaceFloating)
                                .border(1.dp, if (sel) CadencePrimary else CadenceCardBorder, CircleShape)
                                .clickable {
                                    haptics.keyTap()
                                    modalIdx = idx
                                }
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                        ) {
                            Text(
                                text = kind.label,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = if (sel) CadencePrimary else CadenceOnSurfaceVariant,
                            )
                        }
                    }
                } else {
                    BitonalPairKind.entries.forEachIndexed { idx, pair ->
                        val sel = idx == bitonalIdx
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(if (sel) CadenceSelectedTint else CadenceSurfaceFloating)
                                .border(1.dp, if (sel) CadencePrimary else CadenceCardBorder, CircleShape)
                                .clickable {
                                    haptics.keyTap()
                                    bitonalIdx = idx
                                }
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                        ) {
                            Text(
                                text = pair.label,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = if (sel) CadencePrimary else CadenceOnSurfaceVariant,
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = if (activeTrack == ModalBitonalTrack.ModalCadences) activeModal.summary else activeBitonal.summary,
                style = MaterialTheme.typography.bodySmall,
                color = CadenceOnSurfaceVariant,
            )

            Spacer(modifier = Modifier.height(10.dp))

            Button(
                onClick = {
                    haptics.keyTap()
                    val seq = if (activeTrack == ModalBitonalTrack.ModalCadences) {
                        ModalBitonalEarEngine.cadenceMidi(activeModal, rootMidi)
                    } else {
                        ModalBitonalEarEngine.bitonalSplitAndStack(activeBitonal, rootMidi)
                    }
                    onPlaySequence(seq, 560)
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(containerColor = CadencePrimary, contentColor = CadenceOnPrimary),
            ) {
                Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (activeTrack == ModalBitonalTrack.ModalCadences) {
                        "Hear ${activeModal.label} in $keyLabel"
                    } else {
                        "Hear Split + Bitonal Stack"
                    },
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                )
            }
        }

        // Blind Ear Identification Card
        CadenceCard(borderColor = CadenceAmberGold.copy(alpha = 0.28f)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Blind Ear Identification (${quizIdx % quizPool.size + 1}/${quizPool.size})",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = CadenceOnSurface,
                    modifier = Modifier.weight(1f),
                )
                OutlinedButton(
                    onClick = {
                        haptics.keyTap()
                        onPlaySequence(activeQuiz.audioSequenceFactory(rootMidi), 540)
                    },
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 5.dp),
                ) {
                    Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(14.dp), tint = CadenceSecondary)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Hear Mystery Prompt", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = CadenceSecondary)
                }
            }

            Spacer(modifier = Modifier.height(6.dp))
            Text(text = activeQuiz.prompt, style = MaterialTheme.typography.bodySmall, color = CadenceOnSurface)
            Spacer(modifier = Modifier.height(8.dp))

            activeQuiz.options.forEachIndexed { idx, optLabel ->
                val chosen = selectedOption == idx
                val verified = quizVerified
                val isCorrectChoice = idx == activeQuiz.correctIndex
                val bg = when {
                    verified != null && isCorrectChoice -> CadenceEmerald.copy(alpha = 0.16f)
                    verified == false && chosen -> CadenceErrorVivid.copy(alpha = 0.14f)
                    chosen -> CadenceSelectedTint
                    else -> CadenceSurfaceRecessed
                }
                val bd = when {
                    verified != null && isCorrectChoice -> CadenceEmerald
                    verified == false && chosen -> CadenceErrorVivid
                    chosen -> CadencePrimary
                    else -> CadenceCardBorder
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 3.dp)
                        .clip(RoundedCornerShape(9.dp))
                        .background(bg)
                        .border(1.dp, bd, RoundedCornerShape(9.dp))
                        .clickable {
                            if (quizVerified == null) {
                                haptics.keyTap()
                                selectedOption = idx
                                val ok = idx == activeQuiz.correctIndex
                                quizVerified = ok
                                if (ok) {
                                    onPlaySuccessChime()
                                    onRecordOutcome(true, 15, activeQuiz.id, activeQuiz.options[activeQuiz.correctIndex])
                                } else {
                                    onPlayErrorTone()
                                    onRecordOutcome(false, 0, activeQuiz.id, activeQuiz.options[activeQuiz.correctIndex])
                                }
                            }
                        }
                        .padding(horizontal = 12.dp, vertical = 9.dp),
                ) {
                    Text(
                        text = optLabel,
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = if (chosen) FontWeight.Bold else FontWeight.Medium),
                        color = CadenceOnSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            if (quizVerified != null) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = activeQuiz.explanation,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (quizVerified == true) CadenceEmerald else CadenceAmberGold,
                )
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedButton(
                    onClick = {
                        haptics.keyTap()
                        quizIdx += 1
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(9.dp),
                ) {
                    Text("Next Ear Challenge", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = CadencePrimary)
                }
            }
        }
    }
}
