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
import androidx.compose.material.icons.filled.CheckCircle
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import au.curatedtech.musictheorymaster.data.WeakSpotCategory
import au.curatedtech.musictheorymaster.model.ContrapuntalMotionEngine
import au.curatedtech.musictheorymaster.model.ContrapuntalMotionKind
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
import au.curatedtech.musictheorymaster.ui.theme.CadenceSurfaceFloating
import au.curatedtech.musictheorymaster.ui.theme.CadenceSurfaceRecessed

@Composable
fun ContrapuntalMotionEarSection(
    onPlaySequence: (List<List<Int>>, Int) -> Unit = { _, _ -> },
    onPlaySuccessChime: () -> Unit = {},
    onPlayErrorTone: () -> Unit = {},
    onRecordXpBonus: (Int) -> Unit = {},
    onRecordWeakSpotOutcome: (String, String, String, Boolean) -> Unit = { _, _, _, _ -> },
    modifier: Modifier = Modifier,
) {
    val haptics = rememberCadenceHaptics()
    var promptIdx by remember { mutableIntStateOf(0) }
    val prompt = remember(promptIdx) { ContrapuntalMotionEngine.promptAt(promptIdx) }
    var pickedKind by remember(promptIdx) { mutableStateOf<ContrapuntalMotionKind?>(null) }
    var verified by remember(promptIdx) { mutableStateOf<Boolean?>(null) }

    CadenceCard(modifier = modifier.fillMaxWidth(), borderColor = CadenceSecondary.copy(alpha = 0.3f)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "TWO-VOICE CONTRAPUNTAL MOTION EAR TRAINER",
                style = MaterialTheme.typography.labelSmall.copy(
                    color = CadenceSecondary,
                    letterSpacing = 0.8.sp,
                    fontWeight = FontWeight.Bold,
                ),
                modifier = Modifier.weight(1f),
            )
            CadenceTagChip(text = "${promptIdx % 12 + 1}/12", accent = CadenceAmberGold)
        }

        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "Listen to the two simultaneous melodic voices stepping from dyad 1 to dyad 2, then classify their contrapuntal motion.",
            style = MaterialTheme.typography.bodySmall,
            color = CadenceOnSurfaceVariant,
        )

        Spacer(modifier = Modifier.height(10.dp))
        Button(
            onClick = {
                haptics.keyTap()
                onPlaySequence(prompt.chordsMidi, 620)
            },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = CadencePrimary, contentColor = CadenceOnPrimary),
        ) {
            Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("Hear 2-Voice Passage", fontWeight = FontWeight.Bold)
        }

        Spacer(modifier = Modifier.height(6.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(
                onClick = {
                    haptics.keyTap()
                    onPlaySequence(prompt.upperSequence, 560)
                },
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(vertical = 8.dp),
            ) {
                Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(15.dp), tint = CadenceAmberGold)
                Spacer(modifier = Modifier.width(4.dp))
                Text("Upper Voice", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = CadenceAmberGold)
            }
            OutlinedButton(
                onClick = {
                    haptics.keyTap()
                    onPlaySequence(prompt.lowerSequence, 560)
                },
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(vertical = 8.dp),
            ) {
                Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(15.dp), tint = CadenceSecondary)
                Spacer(modifier = Modifier.width(4.dp))
                Text("Lower Voice", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = CadenceSecondary)
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
        ContrapuntalMotionKind.entries.forEach { kind ->
            val isRight = kind == prompt.motionKind
            val isPicked = pickedKind == kind
            val borderCol = when {
                verified != null && isRight -> CadenceEmerald
                verified != null && isPicked && !isRight -> CadenceErrorVivid
                isPicked -> CadencePrimary
                else -> CadenceCardBorder
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(CadenceSurfaceFloating)
                    .border(1.dp, borderCol, RoundedCornerShape(10.dp))
                    .clickable(enabled = verified == null) {
                        haptics.keyTap()
                        pickedKind = kind
                        val ok = isRight
                        verified = ok
                        if (ok) {
                            onPlaySuccessChime()
                            onRecordXpBonus(15)
                        } else {
                            onPlayErrorTone()
                        }
                        onRecordWeakSpotOutcome(
                            "motion_${prompt.id}",
                            WeakSpotCategory.Cadence.id,
                            "${prompt.motionKind.label} (${prompt.intervalProgressionLabel})",
                            ok,
                        )
                    }
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${kind.label}  ${kind.arrowGlyph}",
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                        color = CadenceOnSurface,
                    )
                    Text(
                        text = kind.ruleSummary,
                        style = MaterialTheme.typography.labelSmall,
                        color = CadenceOnSurfaceVariant,
                    )
                }
                if (verified != null && isRight) {
                    Icon(Icons.Filled.CheckCircle, contentDescription = "Correct", tint = CadenceEmerald, modifier = Modifier.size(16.dp))
                }
            }
        }

        if (verified != null) {
            Spacer(modifier = Modifier.height(8.dp))
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(CadenceSurfaceRecessed)
                    .border(1.dp, CadenceCardBorder, RoundedCornerShape(10.dp))
                    .padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                Text(
                    text = "${prompt.upperMotionLabel}  •  ${prompt.lowerMotionLabel}  (${prompt.intervalProgressionLabel})",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = CadenceSecondary,
                )
                Text(
                    text = prompt.explanation,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (verified == true) CadenceEmerald else CadenceAmberGold,
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Button(
                onClick = {
                    haptics.keyTap()
                    promptIdx = (promptIdx + 1) % 12
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = CadencePrimary, contentColor = CadenceOnPrimary),
            ) {
                Text("Next Motion Prompt", fontWeight = FontWeight.Bold)
            }
        }
    }
}
