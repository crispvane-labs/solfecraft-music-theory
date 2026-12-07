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
import au.curatedtech.musictheorymaster.model.BlogSampVerifierEngine
import au.curatedtech.musictheorymaster.model.CompoundDotEngine
import au.curatedtech.musictheorymaster.model.DragFreeVerifyEngine
import au.curatedtech.musictheorymaster.model.DropThreeVoicingEngine
import au.curatedtech.musictheorymaster.model.FreeTierSeventhDrillEngine
import au.curatedtech.musictheorymaster.model.LowCutRumbleGuardEngine
import au.curatedtech.musictheorymaster.model.MinorSixthBeatRateEngine
import au.curatedtech.musictheorymaster.model.PrintableIntervalDeckEngine

@Composable
fun CompoundDotCard(
    onPlayPattern: (List<List<Int>>, Int) -> Unit,
) {
    var useTwelveEight by remember { mutableStateOf(true) }
    val report = remember { CompoundDotEngine.evaluateDefault() }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Compound 12/8 vs. Simple 4/4 Pulse Lab",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(selected = useTwelveEight, onClick = { useTwelveEight = true }, label = { Text("12/8 (${report.twelveEightPulses} eighths)") })
                FilterChip(selected = !useTwelveEight, onClick = { useTwelveEight = false }, label = { Text("4/4 (${report.fourFourPulses} eighths)") })
            }
            Text(
                text = "12/8 = 4x3 (${report.twelveEightPulses}) vs 4/4 = 4x2 (${report.fourFourPulses}) (Zero-Mic).",
                style = MaterialTheme.typography.bodySmall,
            )
            Button(onClick = {
                val pattern = if (useTwelveEight) {
                    listOf(listOf(72, 60), listOf(64), listOf(64), listOf(72, 60), listOf(64), listOf(64))
                } else {
                    listOf(listOf(72, 60), listOf(64), listOf(72, 60), listOf(64))
                }
                onPlayPattern(pattern, 180)
            }) {
                Text(if (useTwelveEight) "Hear 12/8 Pulse" else "Hear 4/4 Pulse")
            }
            Text(text = "Parity: ${report.parityToken}", style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
fun LowCutRumbleGuardCard() {
    val report = remember { LowCutRumbleGuardEngine.evaluateDefault() }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Voiceover Sub-Bass Rumble HPF Guard",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = "HPF: ${report.hpfCutoffHz} Hz • Sub-60Hz: ${report.sub60MaxDbfs} dBFS • ${report.targetLufs} LUFS (Kids-safe).",
                style = MaterialTheme.typography.bodySmall,
            )
            Text(text = "Parity: ${report.parityToken}", style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
fun DropThreeVoicingCard(
    onPlayCadence: (List<List<Int>>) -> Unit,
) {
    val report = remember { DropThreeVoicingEngine.evaluateDefault() }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Drop-3 Seventh-Chord Voicing Lab",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = "Cmaj7 Close ${report.closeMidi.joinToString("-")} -> Drop-3 E3-C4-G4-B4 (${report.spanSemitones} semitones, Offline).",
                style = MaterialTheme.typography.bodySmall,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = { onPlayCadence(listOf(report.closeMidi)) }) { Text("Hear Close") }
                Button(onClick = { onPlayCadence(listOf(report.dropThreeMidi)) }) { Text("Hear Drop-3") }
            }
            Text(text = "Parity: ${report.parityToken}", style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
fun BlogSampVerifierCard() {
    val report = remember { BlogSampVerifierEngine.evaluateDefault() }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Blog Inline <samp> Output & APA 7 Verifier",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = "WCAG 2.2 SC 1.3.1 • <samp>: ${report.hasSampTag} • Single APA 7 Note: ${report.singleApa7Note} • AdSense-safe.",
                style = MaterialTheme.typography.bodySmall,
            )
            Text(text = "Parity: ${report.parityToken}", style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
fun FreeTierSeventhDrillCard() {
    val report = remember { FreeTierSeventhDrillEngine.evaluateDefault() }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Free-Tier Seventh-Chord Ear-Training Drill",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = "Schema ${report.schemaId} • Sevenths: ${report.qualities.joinToString(", ")} • ${report.redactedPiiCount} PII (Free-Only).",
                style = MaterialTheme.typography.bodySmall,
            )
            Text(text = "Parity: ${report.parityToken}", style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
fun PrintableIntervalDeckCard() {
    val report = remember { PrintableIntervalDeckEngine.evaluateDefault() }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Printable A4 Interval Reference Deck",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = "${report.cardCount} ink-saving A4 interval cards • RFC-6962 Leaf: ${report.leafHashHex.take(16)}...",
                style = MaterialTheme.typography.bodySmall,
            )
            Text(text = "Parity: ${report.parityToken}", style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
fun DragFreeVerifyCard() {
    val report = remember { DragFreeVerifyEngine.evaluateDefault() }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Drag-Free Single-Tap Alternative Guard",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = "WCAG 2.2 SC 2.5.7 • Drag-only: ${report.dragOnlyControls} • Single-tap: ${report.tapAlternativePercent}% • Neutral UI.",
                style = MaterialTheme.typography.bodySmall,
            )
            Text(text = "Parity: ${report.parityToken}", style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
fun MinorSixthBeatRateCard(
    onPlayFrequencies: (List<Double>, Boolean) -> Unit,
) {
    val report = remember { MinorSixthBeatRateEngine.evaluateDefault() }
    val fC4 = 261.6255653005986

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Just vs. 12-TET Minor-Sixth Beat-Rate Lab",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = "12-TET Ab4: 415.30 Hz (-14c, 16.48 Hz beat) vs. Just 8:5 Ab4: 418.60 Hz (0.00 Hz pure, Zero-Mic).",
                style = MaterialTheme.typography.bodySmall,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Button(onClick = { onPlayFrequencies(listOf(fC4, report.ab4EtHz), false) }) { Text("12-TET m6") }
                Button(onClick = { onPlayFrequencies(listOf(fC4, report.ab4JustHz), false) }) { Text("Just 8:5 m6") }
            }
            Text(text = "Parity: ${report.parityToken}", style = MaterialTheme.typography.labelSmall)
        }
    }
}
