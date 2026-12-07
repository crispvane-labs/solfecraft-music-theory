package au.curatedtech.musictheorymaster.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import au.curatedtech.musictheorymaster.model.AllaBrevePulseEngine
import au.curatedtech.musictheorymaster.model.BlogVarVerifierEngine
import au.curatedtech.musictheorymaster.model.FreeTierCadenceTypeDrillEngine
import au.curatedtech.musictheorymaster.model.MajorSecondBeatRateEngine
import au.curatedtech.musictheorymaster.model.PlosivePopGuardEngine
import au.curatedtech.musictheorymaster.model.PrintableTempoDeckEngine
import au.curatedtech.musictheorymaster.model.RootlessBillVoicingEngine
import au.curatedtech.musictheorymaster.model.TargetSpaceGuardEngine

@Composable
fun AllaBrevePulseCard(
    onPlayPattern: (List<List<Int>>, Int) -> Unit,
) {
    var useThreeTwo by remember { mutableStateOf(false) }
    val report = remember { AllaBrevePulseEngine.evaluateDefault() }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Alla Breve (2/2) vs. Triple Half (3/2) Pulse Lab",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(selected = !useThreeTwo, onClick = { useThreeTwo = false }, label = { Text("2/2 (${report.twoTwoQuarters} quarters)") })
                FilterChip(selected = useThreeTwo, onClick = { useThreeTwo = true }, label = { Text("3/2 (${report.threeTwoQuarters} quarters)") })
            }
            Text(
                text = "Half-note pulse: 2/2 = ${report.twoTwoQuarters} quarters • 3/2 = ${report.threeTwoQuarters} quarters (Zero-Mic).",
                style = MaterialTheme.typography.bodySmall,
            )
            Button(onClick = {
                val pattern = if (useThreeTwo) {
                    listOf(listOf(72, 60), listOf(64), listOf(72, 60), listOf(64), listOf(72, 60), listOf(64))
                } else {
                    listOf(listOf(72, 60), listOf(64), listOf(72, 60), listOf(64))
                }
                onPlayPattern(pattern, 160)
            }) {
                Text(if (useThreeTwo) "Hear 3/2 Pulse" else "Hear 2/2 Pulse")
            }
            Text(text = "Parity: ${report.parityToken}", style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
fun PlosivePopGuardCard() {
    val report = remember { PlosivePopGuardEngine.evaluateDefault() }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Voiceover Plosive Pop Pre-Export Guard",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = "Band: ${report.plosiveBandHz} Hz • Ceiling: ${report.maxPopDbfs} dBFS • ${report.targetLufs} LUFS (Kids-safe).",
                style = MaterialTheme.typography.bodySmall,
            )
            Text(text = "Parity: ${report.parityToken}", style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
fun RootlessBillVoicingCard(
    onPlayCadence: (List<List<Int>>) -> Unit,
) {
    val report = remember { RootlessBillVoicingEngine.evaluateDefault() }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Rootless Type-A (3-5-7-9) Jazz Voicing Lab",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = "Cmaj9 Rootless Type-A: E4-G4-B4-D5 (${report.spanSemitones} semitones, Offline).",
                style = MaterialTheme.typography.bodySmall,
            )
            Button(onClick = { onPlayCadence(listOf(report.voicingMidi)) }) {
                Text("Hear Cmaj9 Rootless A")
            }
            Text(text = "Parity: ${report.parityToken}", style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
fun BlogVarVerifierCard() {
    val report = remember { BlogVarVerifierEngine.evaluateDefault() }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Blog Inline <var> Formula & APA 7 Verifier",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = "WCAG 2.2 SC 1.3.1 • <var>: ${report.hasVarTag} • Single APA 7 Note: ${report.singleApa7Note} • AdSense-safe.",
                style = MaterialTheme.typography.bodySmall,
            )
            Text(text = "Parity: ${report.parityToken}", style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
fun FreeTierCadenceTypeDrillCard() {
    val report = remember { FreeTierCadenceTypeDrillEngine.evaluateDefault() }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Free-Tier Cadence-Type Ear-Training Drill",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = "Schema ${report.schemaId} • Cadences: ${report.types.joinToString(", ")} • ${report.redactedPiiCount} PII (Free-Only).",
                style = MaterialTheme.typography.bodySmall,
            )
            Text(text = "Parity: ${report.parityToken}", style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
fun PrintableTempoDeckCard() {
    val report = remember { PrintableTempoDeckEngine.evaluateDefault() }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Printable A4 Tempo-Marking Flashcard Deck",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = "${report.cardCount} ink-saving A4 tempo cards • RFC-6962 Leaf: ${report.leafHashHex.take(16)}...",
                style = MaterialTheme.typography.bodySmall,
            )
            Text(text = "Parity: ${report.parityToken}", style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
fun TargetSpaceGuardCard() {
    val report = remember { TargetSpaceGuardEngine.evaluateDefault() }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Target-Size & Spacing Minimum Guard",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = "WCAG 2.2 SC 2.5.8 • Min target: ${report.minTargetDp}dp • Min gap: ${report.minGapDp}dp • Neutral UI.",
                style = MaterialTheme.typography.bodySmall,
            )
            Text(text = "Parity: ${report.parityToken}", style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
fun MajorSecondBeatRateCard(
    onPlayFrequencies: (List<Double>, Boolean) -> Unit,
) {
    val report = remember { MajorSecondBeatRateEngine.evaluateDefault() }
    val fC4 = 261.6255653005986

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Just vs. 12-TET Major-Second Beat-Rate Lab",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = "12-TET D4: 293.66 Hz (-4c, 5.31 Hz beat) vs. Just 9:8 D4: 294.33 Hz (0.00 Hz pure, Zero-Mic).",
                style = MaterialTheme.typography.bodySmall,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Button(onClick = { onPlayFrequencies(listOf(fC4, report.d4EtHz), false) }) { Text("12-TET M2") }
                Button(onClick = { onPlayFrequencies(listOf(fC4, report.d4JustHz), false) }) { Text("Just 9:8 M2") }
            }
            Text(text = "Parity: ${report.parityToken}", style = MaterialTheme.typography.labelSmall)
        }
    }
}
