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
import au.curatedtech.musictheorymaster.model.BlogMarkVerifierEngine
import au.curatedtech.musictheorymaster.model.FixedHelpAnchorEngine
import au.curatedtech.musictheorymaster.model.FreeTierRhythmGridDrillEngine
import au.curatedtech.musictheorymaster.model.MajorSeventhBeatRateEngine
import au.curatedtech.musictheorymaster.model.OddSubdivPulseEngine
import au.curatedtech.musictheorymaster.model.PrintableDynamicsDeckEngine
import au.curatedtech.musictheorymaster.model.RoomReverbGuardEngine
import au.curatedtech.musictheorymaster.model.RootlessTypeBVoicingEngine

@Composable
fun OddSubdivPulseCard(
    onPlayPattern: (List<List<Int>>, Int) -> Unit,
) {
    var useSevenFour by remember { mutableStateOf(false) }
    val report = remember { OddSubdivPulseEngine.evaluateDefault() }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Odd-Meter 5/4 (3+2) & 7/4 (4+3) Pulse Lab",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(selected = !useSevenFour, onClick = { useSevenFour = false }, label = { Text("5/4 (${report.fiveFourBeats} beats)") })
                FilterChip(selected = useSevenFour, onClick = { useSevenFour = true }, label = { Text("7/4 (${report.sevenFourBeats} beats)") })
            }
            Text(
                text = "Asymmetric quarter pulses: 5/4 = 3+2 • 7/4 = 4+3 (Zero-Mic).",
                style = MaterialTheme.typography.bodySmall,
            )
            Button(onClick = {
                val pattern = if (useSevenFour) {
                    listOf(listOf(72, 60), listOf(64), listOf(64), listOf(64), listOf(72, 60), listOf(64), listOf(64))
                } else {
                    listOf(listOf(72, 60), listOf(64), listOf(64), listOf(72, 60), listOf(64))
                }
                onPlayPattern(pattern, 160)
            }) {
                Text(if (useSevenFour) "Hear 7/4 Pulse" else "Hear 5/4 Pulse")
            }
            Text(text = "Parity: ${report.parityToken}", style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
fun RoomReverbGuardCard() {
    val report = remember { RoomReverbGuardEngine.evaluateDefault() }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Dry-Room Reverb & DRR Pre-Export Guard",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = "RT60 <= ${report.maxRt60Sec}s • DRR >= ${report.minDrrDb} dB • ${report.targetLufs} LUFS (Kids-safe).",
                style = MaterialTheme.typography.bodySmall,
            )
            Text(text = "Parity: ${report.parityToken}", style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
fun RootlessTypeBVoicingCard(
    onPlayCadence: (List<List<Int>>) -> Unit,
) {
    val report = remember { RootlessTypeBVoicingEngine.evaluateDefault() }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Rootless Type-B (7-9-3-5) Jazz Voicing Lab",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = "Cmaj9 Rootless Type-B: B3-D4-E4-G4 (${report.spanSemitones} semitones, Offline).",
                style = MaterialTheme.typography.bodySmall,
            )
            Button(onClick = { onPlayCadence(listOf(report.voicingMidi)) }) {
                Text("Hear Cmaj9 Rootless B")
            }
            Text(text = "Parity: ${report.parityToken}", style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
fun BlogMarkVerifierCard() {
    val report = remember { BlogMarkVerifierEngine.evaluateDefault() }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Blog Inline <mark> Highlight & APA 7 Verifier",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = "WCAG 2.2 SC 1.4.3 • <mark>: ${report.hasMarkTag} • Single APA 7 Note: ${report.singleApa7Note} • AdSense-safe.",
                style = MaterialTheme.typography.bodySmall,
            )
            Text(text = "Parity: ${report.parityToken}", style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
fun FreeTierRhythmGridDrillCard() {
    val report = remember { FreeTierRhythmGridDrillEngine.evaluateDefault() }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Free-Tier Rhythm-Grid Ear-Training Drill",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = "Schema ${report.schemaId} • Values: ${report.values.joinToString(", ")} • ${report.redactedPiiCount} PII (Free-Only).",
                style = MaterialTheme.typography.bodySmall,
            )
            Text(text = "Parity: ${report.parityToken}", style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
fun PrintableDynamicsDeckCard() {
    val report = remember { PrintableDynamicsDeckEngine.evaluateDefault() }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Printable A4 Dynamics Reference Deck",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = "${report.cardCount} ink-saving A4 dynamics cards • RFC-6962 Leaf: ${report.leafHashHex.take(16)}...",
                style = MaterialTheme.typography.bodySmall,
            )
            Text(text = "Parity: ${report.parityToken}", style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
fun FixedHelpAnchorCard() {
    val report = remember { FixedHelpAnchorEngine.evaluateDefault() }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Consistent Help Location Guard",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = "WCAG 2.2 SC 3.2.6 • Fixed tabs: ${report.fixedTabCount} • Network links: ${report.networkLinks} • Neutral UI.",
                style = MaterialTheme.typography.bodySmall,
            )
            Text(text = "Parity: ${report.parityToken}", style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
fun MajorSeventhBeatRateCard(
    onPlayFrequencies: (List<Double>, Boolean) -> Unit,
) {
    val report = remember { MajorSeventhBeatRateEngine.evaluateDefault() }
    val fC4 = 261.6255653005986

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Just vs. 12-TET Major-Seventh Beat-Rate Lab",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = "12-TET B4: 493.88 Hz (+12c, 26.68 Hz beat) vs. Just 15:8 B4: 490.55 Hz (0.00 Hz pure, Zero-Mic).",
                style = MaterialTheme.typography.bodySmall,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Button(onClick = { onPlayFrequencies(listOf(fC4, report.b4EtHz), false) }) { Text("12-TET M7") }
                Button(onClick = { onPlayFrequencies(listOf(fC4, report.b4JustHz), false) }) { Text("Just 15:8 M7") }
            }
            Text(text = "Parity: ${report.parityToken}", style = MaterialTheme.typography.labelSmall)
        }
    }
}
