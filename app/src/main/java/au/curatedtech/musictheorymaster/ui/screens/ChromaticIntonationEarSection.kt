package au.curatedtech.musictheorymaster.ui.screens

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
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.GraphicEq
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
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import au.curatedtech.musictheorymaster.model.ChromaticDegreeSpec
import au.curatedtech.musictheorymaster.model.ChromaticIntonationEngine
import au.curatedtech.musictheorymaster.model.IntonationVerdict
import au.curatedtech.musictheorymaster.ui.components.CadenceCard
import au.curatedtech.musictheorymaster.ui.components.CadenceTagChip
import au.curatedtech.musictheorymaster.ui.components.SegmentedStepBar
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
fun ChromaticIntonationEarSection(
    onPlaySequence: (List<List<Int>>, Int) -> Unit = { _, _ -> },
    onPlayFrequencies: (List<Double>, Boolean) -> Unit = { _, _ -> },
    onPlaySuccessChime: () -> Unit = {},
    onPlayErrorTone: () -> Unit = {},
    onRecordXpBonus: (Int) -> Unit = {},
    onRecordWeakSpotOutcome: (String, String, String, Boolean) -> Unit = { _, _, _, _ -> },
    modifier: Modifier = Modifier,
) {
    val haptics = rememberCadenceHaptics()
    var beatsMode by remember { mutableStateOf(false) }

    var chromIdx by remember { mutableIntStateOf(0) }
    var pickedChrom by remember(chromIdx) { mutableStateOf<ChromaticDegreeSpec?>(null) }
    var chromVerified by remember(chromIdx) { mutableStateOf<Boolean?>(null) }

    var beatIdx by remember { mutableIntStateOf(0) }
    var pickedVerdict by remember(beatIdx) { mutableStateOf<IntonationVerdict?>(null) }
    var beatVerified by remember(beatIdx) { mutableStateOf<Boolean?>(null) }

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
            listOf(false to "Chromatic Solfège", true to "Intonation Beats").forEach { (isBeats, label) ->
                val sel = beatsMode == isBeats
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (sel) CadenceSelectedTint else CadenceSurfaceRecessed)
                        .border(1.dp, if (sel) CadenceSecondary else CadenceSurfaceRecessed, RoundedCornerShape(8.dp))
                        .clickable {
                            haptics.keyTap()
                            beatsMode = isBeats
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

        if (!beatsMode) {
            val deck = ChromaticIntonationEngine.chromaticDeck
            val prompt = deck[chromIdx % deck.size]
            SegmentedStepBar(
                totalSteps = deck.size,
                completedCount = (chromIdx % deck.size) + if (chromVerified != null) 1 else 0,
                activeIndex = chromIdx % deck.size,
            )
            CadenceCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "CHROMATIC SOLFÈGE & INTONATION BEATS",
                            style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.7.sp, fontWeight = FontWeight.Bold),
                            color = CadenceSecondary,
                        )
                        Text(
                            text = "Tendency Tones & Micro-Cents Ear Trainer",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = CadenceOnSurface,
                        )
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    CadenceTagChip(text = prompt.keyLabel, accent = CadenceAmberGold)
                }

                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Hear the I–IV–V–I cadence followed by one chromatic inflection outside the major scale, then identify its solfège tendency.",
                    style = MaterialTheme.typography.bodySmall,
                    color = CadenceOnSurfaceVariant,
                )

                Spacer(modifier = Modifier.height(10.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = {
                            haptics.keyTap()
                            onPlaySequence(prompt.cadenceAndPromptMidi, 560)
                        },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = CadencePrimary, contentColor = CadenceOnPrimary),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp),
                    ) {
                        Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Hear Cadence + Tone", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), maxLines = 1)
                    }
                    OutlinedButton(
                        onClick = {
                            haptics.keyTap()
                            onPlaySequence(prompt.resolutionMidi, 540)
                        },
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp),
                    ) {
                        Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Hear Resolution", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = CadenceSecondary, maxLines = 1)
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                ChromaticDegreeSpec.entries.forEach { spec ->
                    val isSel = pickedChrom == spec
                    val isRight = spec == prompt.targetDegree
                    val borderCol = when {
                        chromVerified != null && isRight -> CadenceEmerald
                        chromVerified != null && isSel && !isRight -> CadenceErrorVivid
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
                            .clickable(enabled = chromVerified == null) {
                                pickedChrom = spec
                                val ok = spec == prompt.targetDegree
                                chromVerified = ok
                                onRecordWeakSpotOutcome("chrom_solfege_${prompt.targetDegree.id}", "interval", prompt.targetDegree.label, ok)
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
                        Text(
                            text = spec.label,
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                            color = CadenceOnSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }

                if (chromVerified != null) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "${prompt.targetDegree.label}: ${prompt.targetDegree.tendencyHint}",
                        style = MaterialTheme.typography.bodySmall,
                        color = if (chromVerified == true) CadenceEmerald else CadenceAmberGold,
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(
                        onClick = {
                            haptics.keyTap()
                            chromIdx = (chromIdx + 1) % deck.size
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = CadenceSecondary, contentColor = CadenceOnPrimary),
                    ) {
                        Text("Next Chromatic Tone", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
                    }
                }
            }
        } else {
            val deck = ChromaticIntonationEngine.intonationDeck
            val prompt = deck[beatIdx % deck.size]
            SegmentedStepBar(
                totalSteps = deck.size,
                completedCount = (beatIdx % deck.size) + if (beatVerified != null) 1 else 0,
                activeIndex = beatIdx % deck.size,
            )
            CadenceCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "ACOUSTIC INTONATION & BEATS",
                            style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.7.sp, fontWeight = FontWeight.Bold),
                            color = CadenceSecondary,
                        )
                        Text(
                            text = "Micro-Cents Detuning & Beat Frequency",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = CadenceOnSurface,
                        )
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    CadenceTagChip(text = prompt.noteLabel, accent = CadenceAmberGold)
                }

                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Reference tone (${prompt.refHz} Hz) sounds simultaneously against the test pitch. Judge whether the second voice is Flat, In-Tune, or Sharp.",
                    style = MaterialTheme.typography.bodySmall,
                    color = CadenceOnSurfaceVariant,
                )

                Spacer(modifier = Modifier.height(10.dp))
                Button(
                    onClick = {
                        haptics.keyTap()
                        onPlayFrequencies(listOf(prompt.refHz, prompt.targetHz), false)
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = CadencePrimary, contentColor = CadenceOnPrimary),
                ) {
                    Icon(Icons.Default.GraphicEq, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Hear Dyad (Beats)", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
                }

                Spacer(modifier = Modifier.height(10.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    IntonationVerdict.entries.forEach { v ->
                        val isSel = pickedVerdict == v
                        val isRight = v == prompt.expectedVerdict
                        val borderCol = when {
                            beatVerified != null && isRight -> CadenceEmerald
                            beatVerified != null && isSel && !isRight -> CadenceErrorVivid
                            isSel -> CadencePrimary
                            else -> CadenceCardBorder
                        }
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (isSel) CadenceSelectedTint else CadenceSurfaceFloating)
                                .border(1.dp, borderCol, RoundedCornerShape(10.dp))
                                .clickable(enabled = beatVerified == null) {
                                    pickedVerdict = v
                                    val ok = v == prompt.expectedVerdict
                                    beatVerified = ok
                                    onRecordWeakSpotOutcome("intonation_${prompt.expectedVerdict.name}", "interval", "Intonation ${prompt.noteLabel}", ok)
                                    if (ok) {
                                        haptics.confirm()
                                        onPlaySuccessChime()
                                        onRecordXpBonus(20)
                                    } else {
                                        haptics.reject()
                                        onPlayErrorTone()
                                    }
                                }
                                .padding(horizontal = 4.dp, vertical = 12.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = v.label,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = CadenceOnSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }

                if (beatVerified != null) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = prompt.explanation,
                        style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
                        color = if (beatVerified == true) CadenceEmerald else CadenceAmberGold,
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(
                        onClick = {
                            haptics.keyTap()
                            beatIdx = (beatIdx + 1) % deck.size
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = CadenceSecondary, contentColor = CadenceOnPrimary),
                    ) {
                        Text("Next Intonation Dyad", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
                    }
                }
            }
        }
    }
}
