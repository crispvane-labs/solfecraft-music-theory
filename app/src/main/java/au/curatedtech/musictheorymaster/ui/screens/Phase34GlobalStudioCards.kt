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
import au.curatedtech.musictheorymaster.model.BlogKbdVerifierEngine
import au.curatedtech.musictheorymaster.model.DropTwoVoicingEngine
import au.curatedtech.musictheorymaster.model.FocusNotObscuredEngine
import au.curatedtech.musictheorymaster.model.FreeTierTriadDrillEngine
import au.curatedtech.musictheorymaster.model.MajorSixthBeatRateEngine
import au.curatedtech.musictheorymaster.model.MetricGridEngine
import au.curatedtech.musictheorymaster.model.PrintableKeyCircleDeckEngine
import au.curatedtech.musictheorymaster.model.SibilanceGuardEngine

@Composable
fun MetricGridCard(
    onPlayPattern: (List<List<Int>>, Int) -> Unit,
) {
    var useNineEight by remember { mutableStateOf(false) }
    val report = remember { MetricGridEngine.evaluateDefault() }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Compound-vs-Simple Metric Pulse Grid",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(selected = !useNineEight, onClick = { useNineEight = false }, label = { Text("6/8 (${report.sixEightPulses} eighths)") })
                FilterChip(selected = useNineEight, onClick = { useNineEight = true }, label = { Text("9/8 (${report.nineEightPulses} eighths)") })
            }
            Text(
                text = "Compound groupings: 6/8 = 2x3 (${report.sixEightPulses}) • 9/8 = 3x3 (${report.nineEightPulses}) (Zero-Mic).",
                style = MaterialTheme.typography.bodySmall,
            )
            Button(onClick = {
                val pattern = if (useNineEight) {
                    listOf(listOf(72, 60), listOf(64), listOf(64), listOf(72, 60), listOf(64), listOf(64), listOf(72, 60), listOf(64), listOf(64))
                } else {
                    listOf(listOf(72, 60), listOf(64), listOf(64), listOf(72, 60), listOf(64), listOf(64))
                }
                onPlayPattern(pattern, 180)
            }) {
                Text(if (useNineEight) "Hear 9/8 Pulse" else "Hear 6/8 Pulse")
            }
            Text(text = "Parity: ${report.parityToken}", style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
fun SibilanceGuardCard() {
    val report = remember { SibilanceGuardEngine.evaluateDefault() }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Voiceover Sibilance & De-Ess Pre-Export Guard",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = "Band: ${report.bandStartKhz}–${report.bandEndKhz} kHz • Ceiling: ${report.maxSibilanceDbfs} dBFS • ${report.targetLufs} LUFS (Kids-safe).",
                style = MaterialTheme.typography.bodySmall,
            )
            Text(text = "Parity: ${report.parityToken}", style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
fun DropTwoVoicingCard(
    onPlayCadence: (List<List<Int>>) -> Unit,
) {
    val report = remember { DropTwoVoicingEngine.evaluateDefault() }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Drop-2 Seventh-Chord Voicing Lab",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = "Cmaj7 Close ${report.closeMidi.joinToString("-")} -> Drop-2 G3-C4-E4-B4 (${report.spanSemitones} semitones, Offline).",
                style = MaterialTheme.typography.bodySmall,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = { onPlayCadence(listOf(report.closeMidi)) }) { Text("Hear Close") }
                Button(onClick = { onPlayCadence(listOf(report.dropTwoMidi)) }) { Text("Hear Drop-2") }
            }
            Text(text = "Parity: ${report.parityToken}", style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
fun BlogKbdVerifierCard() {
    val report = remember { BlogKbdVerifierEngine.evaluateDefault() }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Blog Inline <kbd> Shortcut & APA 7 Verifier",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = "WCAG 2.2 SC 1.3.1 • <kbd>: ${report.hasKbdTag} • Single APA 7 Note: ${report.singleApa7Note} • AdSense-safe.",
                style = MaterialTheme.typography.bodySmall,
            )
            Text(text = "Parity: ${report.parityToken}", style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
fun FreeTierTriadDrillCard() {
    val report = remember { FreeTierTriadDrillEngine.evaluateDefault() }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Free-Tier Triad-Quality Ear-Training Drill",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = "Schema ${report.schemaId} • Triads: ${report.qualities.joinToString(", ")} • ${report.redactedPiiCount} PII (Free-Only).",
                style = MaterialTheme.typography.bodySmall,
            )
            Text(text = "Parity: ${report.parityToken}", style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
fun PrintableKeyCircleDeckCard() {
    val report = remember { PrintableKeyCircleDeckEngine.evaluateDefault() }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Printable A4 Circle-of-Fifths Key Deck",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = "${report.cardCount} ink-saving A4 key-signature cards • RFC-6962 Leaf: ${report.leafHashHex.take(16)}...",
                style = MaterialTheme.typography.bodySmall,
            )
            Text(text = "Parity: ${report.parityToken}", style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
fun FocusNotObscuredCard() {
    val report = remember { FocusNotObscuredEngine.evaluateDefault() }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Focus Not Obscured (Enhanced) Guard",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = "WCAG 2.2 SC 2.4.12 • Overlap: ${report.overlapPercent}% • Visible: ${report.visiblePercent}% • Neutral UI.",
                style = MaterialTheme.typography.bodySmall,
            )
            Text(text = "Parity: ${report.parityToken}", style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
fun MajorSixthBeatRateCard(
    onPlayFrequencies: (List<Double>, Boolean) -> Unit,
) {
    val report = remember { MajorSixthBeatRateEngine.evaluateDefault() }
    val fC4 = 261.6255653005986

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Just vs. 12-TET Major-Sixth Beat-Rate Lab",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = "12-TET A4: 440.00 Hz (+16c, 11.87 Hz beat) vs. Just 5:3 A4: 436.04 Hz (0.00 Hz pure, Zero-Mic).",
                style = MaterialTheme.typography.bodySmall,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Button(onClick = { onPlayFrequencies(listOf(fC4, report.a4EtHz), false) }) { Text("12-TET M6") }
                Button(onClick = { onPlayFrequencies(listOf(fC4, report.a4JustHz), false) }) { Text("Just 5:3 M6") }
            }
            Text(text = "Parity: ${report.parityToken}", style = MaterialTheme.typography.labelSmall)
        }
    }
}
