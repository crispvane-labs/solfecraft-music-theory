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
import au.curatedtech.musictheorymaster.model.AlteredDomLabEngine
import au.curatedtech.musictheorymaster.model.BlogCiteRefVerifierEngine
import au.curatedtech.musictheorymaster.model.DoubleDotLabEngine
import au.curatedtech.musictheorymaster.model.FreeTierInvDrillEngine
import au.curatedtech.musictheorymaster.model.MotionAltGuardEngine
import au.curatedtech.musictheorymaster.model.PrintableMeterDeckEngine
import au.curatedtech.musictheorymaster.model.SampleRateGuardEngine
import au.curatedtech.musictheorymaster.model.ThirdBeatRateEngine

@Composable
fun DoubleDotLabCard(
    onPlayPattern: (List<List<Int>>, Int) -> Unit
) {
    var useDoubleDot by remember { mutableStateOf(true) }
    val ref = DoubleDotLabEngine.reference

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Double-Dotted Quarter & Sixteenth Rhythm Lab",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(selected = useDoubleDot, onClick = { useDoubleDot = true }, label = { Text("7:1 Double-Dot (875/125ms)") })
                FilterChip(selected = !useDoubleDot, onClick = { useDoubleDot = false }, label = { Text("3:1 Single-Dot") })
            }
            Text(
                text = "At ${ref.bpm} BPM: double-dotted quarter ${ref.doubleDottedMs} ms + sixteenth ${ref.remainderMs} ms (Zero-Mic).",
                style = MaterialTheme.typography.bodySmall
            )
            Button(onClick = {
                val pattern = if (useDoubleDot) {
                    listOf(listOf(72), listOf(60), listOf(60), listOf(60), listOf(60), listOf(60), listOf(60), listOf(67))
                } else {
                    listOf(listOf(72), listOf(60), listOf(60), listOf(67))
                }
                onPlayPattern(pattern, ref.remainderMs)
            }) {
                Text(if (useDoubleDot) "Hear 7:1 Double-Dot" else "Hear 3:1 Single-Dot")
            }
            Text(text = "Parity: ${DoubleDotLabEngine.canonicalSummaryToken()}", style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
fun SampleRateGuardCard() {
    val audit = remember { SampleRateGuardEngine.evaluateMaster() }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Sample-Rate & Bit-Depth Master Export Guard",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Master: ${audit.sampleRateHz} Hz • ${audit.bitDepth}-bit PCM • Aliasing warnings: ${audit.aliasingWarnings} (Kids-safe).",
                style = MaterialTheme.typography.bodySmall
            )
            Text(text = "Parity: ${SampleRateGuardEngine.canonicalSummaryToken()}", style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
fun AlteredDomLabCard(
    onPlayCadence: (List<List<Int>>) -> Unit
) {
    val ref = AlteredDomLabEngine.reference

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Altered Dominant (7b9 / 7#9 / 7#5) Jazz Lab",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "G7b9: ${ref.g7b9.joinToString("-")} • G7#9: ${ref.g7s9.joinToString("-")} • G7#5: ${ref.g7s5.joinToString("-")}.",
                style = MaterialTheme.typography.bodySmall
            )
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Button(onClick = { onPlayCadence(listOf(listOf(55, 59, 62, 65, 68), listOf(60, 64, 67, 71))) }) { Text("G7b9") }
                Button(onClick = { onPlayCadence(listOf(listOf(55, 59, 62, 65, 70), listOf(60, 64, 67, 71))) }) { Text("G7#9") }
                Button(onClick = { onPlayCadence(listOf(listOf(55, 59, 63, 65), listOf(60, 64, 67, 71))) }) { Text("G7#5") }
            }
            Text(text = "Parity: ${AlteredDomLabEngine.canonicalSummaryToken()}", style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
fun BlogCiteRefVerifierCard() {
    val audit = remember { BlogCiteRefVerifierEngine.auditCitations() }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Blog Inline-Citation & APA 7 Note Verifier",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "WCAG 2.2 SC 1.3.1 • Semantic <cite>: ${audit.usesSemanticCiteTag} • Image APA 7 Note: ${audit.apa7NoteCount} • AdSense-safe.",
                style = MaterialTheme.typography.bodySmall
            )
            Text(text = "Parity: ${BlogCiteRefVerifierEngine.canonicalSummaryToken()}", style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
fun FreeTierInvDrillCard() {
    val pack = remember { FreeTierInvDrillEngine.verifyDrill() }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Free-Tier Chord-Inversion Ear-Training Drill",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Schema ${pack.schemaId} • Positions: ${pack.positions.joinToString(", ")} • ${pack.piiHits} PII (Free-Only).",
                style = MaterialTheme.typography.bodySmall
            )
            Text(text = "Parity: ${FreeTierInvDrillEngine.canonicalSummaryToken()}", style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
fun PrintableMeterDeckCard() {
    val deck = remember { PrintableMeterDeckEngine.buildA4Deck() }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Printable A4 Time-Signature Flashcard Deck",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "${deck.cardCount} ink-saving A4 meter cards • RFC-6962 Leaf: ${deck.rfc6962LeafHex.take(16)}...",
                style = MaterialTheme.typography.bodySmall
            )
            Text(text = "Parity: ${PrintableMeterDeckEngine.canonicalSummaryToken()}", style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
fun MotionAltGuardCard() {
    val audit = remember { MotionAltGuardEngine.auditMotionAlternatives() }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Motion-Actuation Alternative Tap-Control Guard",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "WCAG 2.2 SC 2.5.4 • Shake-only controls: ${audit.shakeOnlyControls} • 1-Tap alternative: ${audit.tapAlternativeReady} • Neutral UI.",
                style = MaterialTheme.typography.bodySmall
            )
            Text(text = "Parity: ${MotionAltGuardEngine.canonicalSummaryToken()}", style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
fun ThirdBeatRateCard(
    onPlayFrequencies: (List<Double>, Boolean) -> Unit
) {
    val fC4 = ThirdBeatRateEngine.freqHz(60)
    val fETet = ThirdBeatRateEngine.freqHz(64)
    val fEJust = ThirdBeatRateEngine.justMajorThirdHz(60)

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Just vs. 12-TET Major-Third Beat-Rate Lab",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "12-TET E4: 329.63 Hz (+14c, 10.38 Hz beat) vs. Just 5:4 E4: 327.03 Hz (0.00 Hz pure, Zero-Mic).",
                style = MaterialTheme.typography.bodySmall
            )
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Button(onClick = { onPlayFrequencies(listOf(fC4, fETet), false) }) { Text("12-TET M3") }
                Button(onClick = { onPlayFrequencies(listOf(fC4, fEJust), false) }) { Text("Just 5:4 M3") }
            }
            Text(text = "Parity: ${ThirdBeatRateEngine.canonicalSummaryToken()}", style = MaterialTheme.typography.labelSmall)
        }
    }
}
