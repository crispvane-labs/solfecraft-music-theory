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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import au.curatedtech.musictheorymaster.model.SatbCounterpointGraderEngine
import au.curatedtech.musictheorymaster.model.SatbRuleConfig
import au.curatedtech.musictheorymaster.model.SatbVoicePart
import au.curatedtech.musictheorymaster.ui.components.CadenceCard
import au.curatedtech.musictheorymaster.ui.components.CadenceTagChip
import au.curatedtech.musictheorymaster.ui.components.rememberCadenceHaptics
import au.curatedtech.musictheorymaster.ui.theme.CadenceCardBorder
import au.curatedtech.musictheorymaster.ui.theme.CadenceEmerald
import au.curatedtech.musictheorymaster.ui.theme.CadenceErrorVivid
import au.curatedtech.musictheorymaster.ui.theme.CadenceOnPrimary
import au.curatedtech.musictheorymaster.ui.theme.CadenceOnSurface
import au.curatedtech.musictheorymaster.ui.theme.CadenceOnSurfaceVariant
import au.curatedtech.musictheorymaster.ui.theme.CadencePrimary
import au.curatedtech.musictheorymaster.ui.theme.CadenceSecondary
import au.curatedtech.musictheorymaster.ui.theme.CadenceSelectedTint
import au.curatedtech.musictheorymaster.ui.theme.CadenceSurfaceRecessed

@Composable
fun SatbCounterpointGraderCard(
    modifier: Modifier = Modifier,
    onPlayCadence: (List<List<Int>>) -> Unit = {},
) {
    val haptics = rememberCadenceHaptics()
    var useCleanExample by remember { mutableStateOf(false) }
    var strictParallels by remember { mutableStateOf(true) }
    var relaxedOpening by remember { mutableStateOf(false) }

    val activeChords = remember(useCleanExample) {
        if (useCleanExample) SatbCounterpointGraderEngine.cleanContrastingChorale
        else SatbCounterpointGraderEngine.faultyParallelChorale
    }
    val config = remember(strictParallels, relaxedOpening) {
        SatbRuleConfig(
            checkParallelFifths = strictParallels,
            checkParallelOctaves = strictParallels,
            allowRelaxedOpeningThirdsSixths = relaxedOpening,
        )
    }
    val report = remember(activeChords, config) {
        SatbCounterpointGraderEngine.gradeProgression(activeChords, config)
    }

    CadenceCard(
        modifier = modifier,
        borderColor = (if (report.isClean) CadenceEmerald else CadenceErrorVivid).copy(alpha = 0.30f),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "VOICE-LEADING RULE ENGINE",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = CadenceSecondary,
                )
                Text(
                    text = "SATB & Species Auto-Grader",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = CadenceOnSurface,
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            CadenceTagChip(
                text = "Flags: ${report.summaryCode}",
                accent = if (report.isClean) CadenceEmerald else CadenceErrorVivid,
            )
        }

        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            listOf(
                Triple("Faulty Chorale", !useCleanExample) { useCleanExample = false },
                Triple("Clean Contrasting", useCleanExample) { useCleanExample = true },
                Triple("Strict P5/P8", strictParallels) { strictParallels = !strictParallels },
                Triple("Relaxed 3rds/6ths", relaxedOpening) { relaxedOpening = !relaxedOpening },
            ).forEach { (label, active, onTap) ->
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (active) CadenceSelectedTint else CadenceSurfaceRecessed)
                        .border(1.dp, if (active) CadencePrimary else CadenceCardBorder, RoundedCornerShape(8.dp))
                        .clickable {
                            haptics.keyTap()
                            onTap()
                        }
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = if (active) FontWeight.Bold else FontWeight.Medium),
                        color = if (active) CadencePrimary else CadenceOnSurfaceVariant,
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(CadenceSurfaceRecessed)
                .border(1.dp, CadenceCardBorder, RoundedCornerShape(10.dp))
                .padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                text = "Audit Result: ${report.summaryCode} (${report.issues.size} flags)",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = if (report.isClean) CadenceEmerald else CadenceErrorVivid,
            )
            if (report.issues.isEmpty()) {
                Text(
                    text = "All active SATB & counterpoint checks passed with contrary outer-voice motion.",
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.5.sp),
                    color = CadenceOnSurfaceVariant,
                )
            } else {
                report.issues.take(3).forEach { issue ->
                    Text(
                        text = "• [${issue.code}] ${issue.description}",
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                        color = CadenceOnSurface,
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            OutlinedButton(
                onClick = {
                    haptics.keyTap()
                    val solo = SatbCounterpointGraderEngine.extractSoloVoice(activeChords, SatbVoicePart.Soprano)
                    onPlayCadence(solo.map { listOf(it) })
                },
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(10.dp),
                contentPadding = PaddingValues(vertical = 7.dp),
            ) {
                Text("Solo Soprano", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold))
            }
            OutlinedButton(
                onClick = {
                    haptics.keyTap()
                    val solo = SatbCounterpointGraderEngine.extractSoloVoice(activeChords, SatbVoicePart.Bass)
                    onPlayCadence(solo.map { listOf(it) })
                },
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(10.dp),
                contentPadding = PaddingValues(vertical = 7.dp),
            ) {
                Text("Solo Bass", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold))
            }
            Button(
                onClick = {
                    haptics.keyTap()
                    onPlayCadence(activeChords.map { listOf(it.bass, it.tenor, it.alto, it.soprano) })
                },
                modifier = Modifier.weight(1.1f),
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(containerColor = CadencePrimary, contentColor = CadenceOnPrimary),
                contentPadding = PaddingValues(vertical = 7.dp),
            ) {
                Icon(imageVector = Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(14.dp))
                Spacer(modifier = Modifier.width(3.dp))
                Text("Audition SATB", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold))
            }
        }
    }
}
