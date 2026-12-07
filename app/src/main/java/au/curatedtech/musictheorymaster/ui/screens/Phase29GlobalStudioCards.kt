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
import au.curatedtech.musictheorymaster.model.BlogMeasureVerifierEngine
import au.curatedtech.musictheorymaster.model.FreeTierKeySigDrillEngine
import au.curatedtech.musictheorymaster.model.IntroOutroGuardEngine
import au.curatedtech.musictheorymaster.model.NinthChordLabEngine
import au.curatedtech.musictheorymaster.model.OctaveRatioTableEngine
import au.curatedtech.musictheorymaster.model.OffbeatGrooveEngine
import au.curatedtech.musictheorymaster.model.PrintableDegreeDeckEngine
import au.curatedtech.musictheorymaster.model.TabOrderGuardEngine

@Composable
fun OffbeatGrooveCard(
    onPlayPattern: (List<List<Int>>, Int) -> Unit
) {
    var emphasizeOffbeats by remember { mutableStateOf(true) }
    val ref = OffbeatGrooveEngine.reference

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Syncopated Off-Beat Accent & Groove Counter",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(selected = !emphasizeOffbeats, onClick = { emphasizeOffbeats = false }, label = { Text("On-beats (0,2,4,6)") })
                FilterChip(selected = emphasizeOffbeats, onClick = { emphasizeOffbeats = true }, label = { Text("Off-beats (1,3,5,7)") })
            }
            Text(
                text = "Meter ${ref.meterLabel} • ${ref.eighthStepMsAt100Bpm} ms eighth-note grid at 100 BPM (Zero-Mic).",
                style = MaterialTheme.typography.bodySmall
            )
            Button(onClick = {
                val pattern = if (emphasizeOffbeats) {
                    listOf(listOf(60), listOf(72), listOf(60), listOf(72))
                } else {
                    listOf(listOf(72), listOf(60), listOf(72), listOf(60))
                }
                onPlayPattern(pattern, ref.eighthStepMsAt100Bpm)
            }) {
                Text(if (emphasizeOffbeats) "Hear Off-Beat Groove" else "Hear On-Beat Pulse")
            }
            Text(text = "Parity: ${OffbeatGrooveEngine.canonicalSummaryToken()}", style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
fun IntroOutroGuardCard() {
    val audit = remember { IntroOutroGuardEngine.evaluateTrim() }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Intro/Outro Loudness & Silence-Trim Guard",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Target: ${audit.targetLufs} LUFS • Lead <= ${audit.leadSilenceMs} ms • Tail <= ${audit.tailSilenceMs} ms (Kids-safe).",
                style = MaterialTheme.typography.bodySmall
            )
            Text(text = "Parity: ${IntroOutroGuardEngine.canonicalSummaryToken()}", style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
fun NinthChordLabCard(
    onPlayCadence: (List<List<Int>>) -> Unit
) {
    val ref = NinthChordLabEngine.reference

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Ninth & Extended Chord (maj9 / m9 / dom9) Lab",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Cmaj9: ${ref.cmaj9.joinToString("-")} • Cm9: ${ref.cm9.joinToString("-")} • C9: ${ref.c9.joinToString("-")}.",
                style = MaterialTheme.typography.bodySmall
            )
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Button(onClick = { onPlayCadence(listOf(listOf(60, 64, 67, 71, 74))) }) { Text("Cmaj9") }
                Button(onClick = { onPlayCadence(listOf(listOf(60, 63, 67, 70, 74))) }) { Text("Cm9") }
                Button(onClick = { onPlayCadence(listOf(listOf(60, 64, 67, 70, 74))) }) { Text("C9") }
            }
            Text(text = "Parity: ${NinthChordLabEngine.canonicalSummaryToken()}", style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
fun BlogMeasureVerifierCard() {
    val audit = remember { BlogMeasureVerifierEngine.auditLayout() }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Blog Focus-Visible & Reading-Measure Verifier",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "WCAG 2.2 SC 2.4.7 • Focus: ${audit.focusRingPx}px • Measure <= ${audit.maxMeasureCh}ch • APA 7 Note: ${audit.apa7NoteCount} • AdSense-safe.",
                style = MaterialTheme.typography.bodySmall
            )
            Text(text = "Parity: ${BlogMeasureVerifierEngine.canonicalSummaryToken()}", style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
fun FreeTierKeySigDrillCard() {
    val pack = remember { FreeTierKeySigDrillEngine.verifyDrill() }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Free-Tier Circle-of-Fifths Key-Signature Drill",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Schema ${pack.schemaId} • Keys: ${pack.keys.joinToString(", ")} • ${pack.piiHits} PII (Free-Only).",
                style = MaterialTheme.typography.bodySmall
            )
            Text(text = "Parity: ${FreeTierKeySigDrillEngine.canonicalSummaryToken()}", style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
fun PrintableDegreeDeckCard() {
    val deck = remember { PrintableDegreeDeckEngine.buildA4Deck() }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Printable A4 Scale-Degree & Solfege Deck",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "${deck.cardCount} ink-saving A4 degree cards • RFC-6962 Leaf: ${deck.rfc6962LeafHex.take(16)}...",
                style = MaterialTheme.typography.bodySmall
            )
            Text(text = "Parity: ${PrintableDegreeDeckEngine.canonicalSummaryToken()}", style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
fun TabOrderGuardCard() {
    val audit = remember { TabOrderGuardEngine.auditTabOrder() }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Deterministic Tab-Order & Keyboard-Nav Guard",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "WCAG 2.2 SC 2.4.3 • Natural Order: ${audit.sequentialNaturalOrder} • Positive tabindex traps: ${audit.positiveTabIndexCount} • Neutral UI.",
                style = MaterialTheme.typography.bodySmall
            )
            Text(text = "Parity: ${TabOrderGuardEngine.canonicalSummaryToken()}", style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
fun OctaveRatioTableCard(
    onPlayFrequencies: (List<Double>, Boolean) -> Unit
) {
    val a3 = OctaveRatioTableEngine.freqHz(57)
    val a4 = OctaveRatioTableEngine.freqHz(69)
    val a5 = OctaveRatioTableEngine.freqHz(81)

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Acoustic Octave-Doubling Ratio Lab (A2–A5)",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "A2: 110 Hz • A3: 220 Hz • A4: 440 Hz • A5: 880 Hz (Exact 2:1 doubling, Zero-Mic).",
                style = MaterialTheme.typography.bodySmall
            )
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Button(onClick = { onPlayFrequencies(listOf(a3), false) }) { Text("A3") }
                Button(onClick = { onPlayFrequencies(listOf(a4), false) }) { Text("A4") }
                Button(onClick = { onPlayFrequencies(listOf(a5), false) }) { Text("A5") }
            }
            Text(text = "Parity: ${OctaveRatioTableEngine.canonicalSummaryToken()}", style = MaterialTheme.typography.labelSmall)
        }
    }
}
