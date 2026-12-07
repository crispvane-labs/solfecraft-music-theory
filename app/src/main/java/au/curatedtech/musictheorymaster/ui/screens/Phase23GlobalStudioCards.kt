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
import au.curatedtech.musictheorymaster.model.AcousticIntervalRatioEngine
import au.curatedtech.musictheorymaster.model.AudioMonoCompatPrecheckEngine
import au.curatedtech.musictheorymaster.model.BlogSkipLinkVerifierEngine
import au.curatedtech.musictheorymaster.model.FreeTierSightReadRampEngine
import au.curatedtech.musictheorymaster.model.InputLabelErrorGuardEngine
import au.curatedtech.musictheorymaster.model.PrintableKeySigDeckEngine
import au.curatedtech.musictheorymaster.model.RelativeParallelKeyLabEngine
import au.curatedtech.musictheorymaster.model.SwingRatioShuffleEngine

@Composable
fun SwingRatioShuffleCard(
    onPlayPattern: (List<List<Int>>, Int) -> Unit
) {
    var useSwing by remember { mutableStateOf(false) }
    val feel = if (useSwing) SwingRatioShuffleEngine.tripletSwing else SwingRatioShuffleEngine.straight

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Swing-Ratio & Shuffle-Feel Trainer",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(selected = !useSwing, onClick = { useSwing = false }, label = { Text("Straight 50/50") })
                FilterChip(selected = useSwing, onClick = { useSwing = true }, label = { Text("Triplet 67/33") })
            }
            Text(
                text = "${feel.label} • Subdivision: ${feel.firstEighthPercent}% / ${feel.secondEighthPercent}% (Zero-Mic).",
                style = MaterialTheme.typography.bodySmall
            )
            Button(onClick = { onPlayPattern(listOf(listOf(60), listOf(64), listOf(67), listOf(72)), if (useSwing) 220 else 250) }) {
                Text("Hear ${feel.label}")
            }
            Text(text = "Parity: ${SwingRatioShuffleEngine.canonicalSummaryToken()}", style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
fun AudioMonoCompatPrecheckCard() {
    val res = remember { AudioMonoCompatPrecheckEngine.evaluateMonoCompat() }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Audio Mono-Folddown Compatibility Precheck",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Correlation: +${res.correlation} • Phase inversions: ${res.phaseInversions} (Kids-safe).",
                style = MaterialTheme.typography.bodySmall
            )
            Text(text = "Parity: ${AudioMonoCompatPrecheckEngine.canonicalSummaryToken()}", style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
fun RelativeParallelKeyLabCard(
    onPlayCadence: (List<List<Int>>) -> Unit
) {
    val pair = RelativeParallelKeyLabEngine.cMajorPair

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Relative & Parallel Key-Pair Lab (${pair.majorKey})",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Relative: ${pair.relativeMinor} (${pair.relativeAccidentals} acc) • Parallel: ${pair.parallelMinor} (${pair.parallelFlats} flats).",
                style = MaterialTheme.typography.bodySmall
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = { onPlayCadence(listOf(listOf(57, 60, 64))) }) { Text("Hear A Minor") }
                Button(onClick = { onPlayCadence(listOf(listOf(60, 63, 67))) }) { Text("Hear C Minor") }
            }
            Text(text = "Parity: ${RelativeParallelKeyLabEngine.canonicalSummaryToken()}", style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
fun BlogSkipLinkVerifierCard() {
    val audit = remember { BlogSkipLinkVerifierEngine.auditHtml() }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Blog Skip-Link & Main-Landmark Verifier",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Skip link: ${audit.hasSkipLink} • <main>: ${audit.hasMainLandmark} • Single APA 7 Note: ${audit.singleApa7Note}",
                style = MaterialTheme.typography.bodySmall
            )
            Text(text = "Parity: ${BlogSkipLinkVerifierEngine.canonicalSummaryToken()}", style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
fun FreeTierSightReadRampCard() {
    val check = remember { FreeTierSightReadRampEngine.verifyRamp() }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Free-Tier Sight-Reading Difficulty-Ramp Verifier",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Tiers: ${check.tiers.joinToString(" -> ")} • ${check.piiHits} PII (AU APP 1.7–1.9).",
                style = MaterialTheme.typography.bodySmall
            )
            Text(text = "Parity: ${FreeTierSightReadRampEngine.canonicalSummaryToken()}", style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
fun PrintableKeySigDeckCard() {
    val deck = remember { PrintableKeySigDeckEngine.buildA4Deck() }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Printable A4 Key-Signature Circle Deck",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "${deck.cardCount} ink-saving A4 cards • RFC-6962 Leaf: ${deck.rfc6962LeafHex.take(16)}...",
                style = MaterialTheme.typography.bodySmall
            )
            Text(text = "Parity: ${PrintableKeySigDeckEngine.canonicalSummaryToken()}", style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
fun InputLabelErrorGuardCard() {
    val audit = remember { InputLabelErrorGuardEngine.auditFormField() }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Input-Label & Error-Identification Guard",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "WCAG 2.2 SC 3.3.1/3.3.2 • Visible label: ${audit.hasVisibleLabel} • Color-only cues: ${audit.colorOnlyCues} • Neutral UI.",
                style = MaterialTheme.typography.bodySmall
            )
            Text(text = "Parity: ${InputLabelErrorGuardEngine.canonicalSummaryToken()}", style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
fun AcousticIntervalRatioCard(
    onPlayFrequencies: (List<Double>, Boolean) -> Unit
) {
    val p5 = AcousticIntervalRatioEngine.applyRatio(440.0, 3, 2)
    val m3 = AcousticIntervalRatioEngine.applyRatio(440.0, 5, 4)

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Acoustic Harmonic-Interval Ratio Lab (Just Intonation)",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "P8 2:1 • P5 3:2 (${p5.toInt()} Hz) • P4 4:3 • M3 5:4 (${m3.toInt()} Hz) from A4 = 440 Hz (Zero-Mic).",
                style = MaterialTheme.typography.bodySmall
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = { onPlayFrequencies(listOf(440.0, p5), false) }) { Text("Hear 3:2 Fifth") }
                Button(onClick = { onPlayFrequencies(listOf(440.0, m3), false) }) { Text("Hear 5:4 Third") }
            }
            Text(text = "Parity: ${AcousticIntervalRatioEngine.canonicalSummaryToken()}", style = MaterialTheme.typography.labelSmall)
        }
    }
}
