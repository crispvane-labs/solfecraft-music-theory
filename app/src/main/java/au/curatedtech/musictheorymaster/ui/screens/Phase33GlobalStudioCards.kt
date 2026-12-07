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
import au.curatedtech.musictheorymaster.model.BlogDfnVerifierEngine
import au.curatedtech.musictheorymaster.model.CrestCeilingGuardEngine
import au.curatedtech.musictheorymaster.model.CrossRhythmCalcEngine
import au.curatedtech.musictheorymaster.model.FreeTierScaleDrillEngine
import au.curatedtech.musictheorymaster.model.MinorThirdBeatRateEngine
import au.curatedtech.musictheorymaster.model.PrintableClefRefDeckEngine
import au.curatedtech.musictheorymaster.model.Reflow320GuardEngine
import au.curatedtech.musictheorymaster.model.UpperStructLabEngine

@Composable
fun CrossRhythmCalcCard(
    onPlayPattern: (List<List<Int>>, Int) -> Unit
) {
    var useFiveVsThree by remember { mutableStateOf(false) }
    val ref = CrossRhythmCalcEngine.reference

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Cross-Rhythm 4:3 & 5:3 Polyrhythm Calculator",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(selected = !useFiveVsThree, onClick = { useFiveVsThree = false }, label = { Text("4:3 (${ref.fourVsThreePulses} pulses)") })
                FilterChip(selected = useFiveVsThree, onClick = { useFiveVsThree = true }, label = { Text("5:3 (${ref.fiveVsThreePulses} pulses)") })
            }
            Text(
                text = "LCM pulse grid: 4:3 = ${ref.fourVsThreePulses} pulses • 5:3 = ${ref.fiveVsThreePulses} pulses (Zero-Mic).",
                style = MaterialTheme.typography.bodySmall
            )
            Button(onClick = {
                val pattern = if (useFiveVsThree) {
                    listOf(listOf(72, 60), listOf(64), listOf(60), listOf(72), listOf(60))
                } else {
                    listOf(listOf(72, 60), listOf(64), listOf(72), listOf(60))
                }
                onPlayPattern(pattern, 160)
            }) {
                Text(if (useFiveVsThree) "Hear 5:3 Grid" else "Hear 4:3 Grid")
            }
            Text(text = "Parity: ${CrossRhythmCalcEngine.canonicalSummaryToken()}", style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
fun CrestCeilingGuardCard() {
    val audit = remember { CrestCeilingGuardEngine.evaluateCrest() }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Dynamic-Crest & Limiter Ceiling Guard",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Crest: ${audit.crestFactorDb} dB • Ceiling: ${audit.limiterCeilingDbtp} dBTP • ${audit.integratedLufs} LUFS (Kids-safe).",
                style = MaterialTheme.typography.bodySmall
            )
            Text(text = "Parity: ${CrestCeilingGuardEngine.canonicalSummaryToken()}", style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
fun UpperStructLabCard(
    onPlayCadence: (List<List<Int>>) -> Unit
) {
    val ref = UpperStructLabEngine.reference

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Polychord & Upper-Structure Triad Lab",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "D/C (#11): ${ref.dOverCUpper.joinToString("-")} over C • F#/C (${ref.tritoneDistanceSemitones}st): ${ref.fsOverCUpper.joinToString("-")} over C.",
                style = MaterialTheme.typography.bodySmall
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = { onPlayCadence(listOf(listOf(48, 52, 55, 62, 66, 69))) }) { Text("Hear D/C") }
                Button(onClick = { onPlayCadence(listOf(listOf(48, 52, 55, 66, 70, 73))) }) { Text("Hear F#/C") }
            }
            Text(text = "Parity: ${UpperStructLabEngine.canonicalSummaryToken()}", style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
fun BlogDfnVerifierCard() {
    val audit = remember { BlogDfnVerifierEngine.auditDefinitions() }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Blog Definition-Term (<dfn id>) Verifier",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "WCAG 2.2 SC 3.1.3 • <dfn id> anchors: ${audit.usesDfnWithId} • Image APA 7 Note: ${audit.apa7NoteCount} • AdSense-safe.",
                style = MaterialTheme.typography.bodySmall
            )
            Text(text = "Parity: ${BlogDfnVerifierEngine.canonicalSummaryToken()}", style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
fun FreeTierScaleDrillCard() {
    val pack = remember { FreeTierScaleDrillEngine.verifyDrill() }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Free-Tier Scale-Quality Ear-Training Drill",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Schema ${pack.schemaId} • Scales: ${pack.scales.joinToString(", ")} • ${pack.piiHits} PII (Free-Only).",
                style = MaterialTheme.typography.bodySmall
            )
            Text(text = "Parity: ${FreeTierScaleDrillEngine.canonicalSummaryToken()}", style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
fun PrintableClefRefDeckCard() {
    val deck = remember { PrintableClefRefDeckEngine.buildA4Deck() }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Printable A4 Clef & Ledger-Line Reference Deck",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "${deck.cardCount} ink-saving A4 clef/ledger cards • RFC-6962 Leaf: ${deck.rfc6962LeafHex.take(16)}...",
                style = MaterialTheme.typography.bodySmall
            )
            Text(text = "Parity: ${PrintableClefRefDeckEngine.canonicalSummaryToken()}", style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
fun Reflow320GuardCard() {
    val audit = remember { Reflow320GuardEngine.auditReflow() }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Reflow 320px Zero-Horizontal-Scroll Guard",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "WCAG 2.2 SC 1.4.10 • Viewport: ${audit.viewportWidthPx}px • Horizontal overflows: ${audit.horizontalOverflowCount} • Neutral UI.",
                style = MaterialTheme.typography.bodySmall
            )
            Text(text = "Parity: ${Reflow320GuardEngine.canonicalSummaryToken()}", style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
fun MinorThirdBeatRateCard(
    onPlayFrequencies: (List<Double>, Boolean) -> Unit
) {
    val fC4 = MinorThirdBeatRateEngine.freqHz(60)
    val fEbTet = MinorThirdBeatRateEngine.freqHz(63)
    val fEbJust = MinorThirdBeatRateEngine.justMinorThirdHz(60)

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Just vs. 12-TET Minor-Third Beat-Rate Lab",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "12-TET Eb4: 311.13 Hz (-16c, 14.12 Hz beat) vs. Just 6:5 Eb4: 313.95 Hz (0.00 Hz pure, Zero-Mic).",
                style = MaterialTheme.typography.bodySmall
            )
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Button(onClick = { onPlayFrequencies(listOf(fC4, fEbTet), false) }) { Text("12-TET m3") }
                Button(onClick = { onPlayFrequencies(listOf(fC4, fEbJust), false) }) { Text("Just 6:5 m3") }
            }
            Text(text = "Parity: ${MinorThirdBeatRateEngine.canonicalSummaryToken()}", style = MaterialTheme.typography.labelSmall)
        }
    }
}
