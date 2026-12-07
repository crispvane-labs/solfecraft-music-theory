package au.curatedtech.musictheorymaster.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import au.curatedtech.musictheorymaster.model.AcousticOvertoneCentsEngine
import au.curatedtech.musictheorymaster.model.BlogLangOrderVerifierEngine
import au.curatedtech.musictheorymaster.model.CrossAccentMeterShiftEngine
import au.curatedtech.musictheorymaster.model.FreeTierMilestoneReviewEngine
import au.curatedtech.musictheorymaster.model.NoiseFloorTrimPrecheckEngine
import au.curatedtech.musictheorymaster.model.NonTextContrastGuardEngine
import au.curatedtech.musictheorymaster.model.PrintableCadenceDeckEngine
import au.curatedtech.musictheorymaster.model.SymmetricalScaleLabEngine

@Composable
fun CrossAccentMeterShiftCard(
    onPlayPattern: (List<List<Int>>, Int) -> Unit
) {
    val spec = CrossAccentMeterShiftEngine.reference

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Cross-Accent & Meter-Shift Trainer (3/4 -> 4/4)",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Bar 1: ${spec.bar1Beats}/4 + Bar 2: ${spec.bar2Beats}/4 = ${spec.totalBeats} beats total (Zero-Mic).",
                style = MaterialTheme.typography.bodySmall
            )
            Button(onClick = {
                val pattern = listOf(72, 60, 60, 72, 60, 64, 60).map { listOf(it) }
                onPlayPattern(pattern, 240)
            }) {
                Text("Hear 3/4 -> 4/4 Shift")
            }
            Text(text = "Parity: ${CrossAccentMeterShiftEngine.canonicalSummaryToken()}", style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
fun NoiseFloorTrimPrecheckCard() {
    val res = remember { NoiseFloorTrimPrecheckEngine.evaluateAudio() }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Audio Noise-Floor & Silence-Trim Precheck",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Noise floor: ${res.noiseFloorDbfs} dBFS • Leading silence trim: ${res.leadingSilenceSec}s (Kids-safe).",
                style = MaterialTheme.typography.bodySmall
            )
            Text(text = "Parity: ${NoiseFloorTrimPrecheckEngine.canonicalSummaryToken()}", style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
fun SymmetricalScaleLabCard(
    onPlayCadence: (List<List<Int>>) -> Unit
) {
    val ref = SymmetricalScaleLabEngine.reference

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Whole-Tone & Octatonic Symmetrical Scale Lab",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Whole-Tone (${ref.wholeTone.size}): ${ref.wholeTone.joinToString("-")} • Octatonic (${ref.octatonicDim.size}): ${ref.octatonicDim.joinToString("-")}.",
                style = MaterialTheme.typography.bodySmall
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = { onPlayCadence(listOf(listOf(60, 62, 64, 66, 68, 70))) }) { Text("Hear Whole-Tone") }
                Button(onClick = { onPlayCadence(listOf(listOf(60, 61, 63, 64, 66, 67, 69, 70))) }) { Text("Hear Octatonic") }
            }
            Text(text = "Parity: ${SymmetricalScaleLabEngine.canonicalSummaryToken()}", style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
fun BlogLangOrderVerifierCard() {
    val audit = remember { BlogLangOrderVerifierEngine.auditHtml() }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Blog Language-Attr & Reading-Order Verifier",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "lang=en-AU: ${audit.hasLangAttr} • Linear DOM: ${audit.linearDomOrder} • Single APA 7 Note: ${audit.singleApa7Note}",
                style = MaterialTheme.typography.bodySmall
            )
            Text(text = "Parity: ${BlogLangOrderVerifierEngine.canonicalSummaryToken()}", style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
fun FreeTierMilestoneReviewCard() {
    val check = remember { FreeTierMilestoneReviewEngine.verifySchedule() }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Free-Tier Milestone-Review Spaced-Check Verifier",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Review Days: ${check.reviewDays.joinToString(", ")} • ${check.piiHits} PII (AU APP 1.7–1.9).",
                style = MaterialTheme.typography.bodySmall
            )
            Text(text = "Parity: ${FreeTierMilestoneReviewEngine.canonicalSummaryToken()}", style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
fun PrintableCadenceDeckCard() {
    val deck = remember { PrintableCadenceDeckEngine.buildA4Deck() }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Printable A4 Cadence & Progression Reference Deck",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "${deck.cardCount} ink-saving A4 cards • RFC-6962 Leaf: ${deck.rfc6962LeafHex.take(16)}...",
                style = MaterialTheme.typography.bodySmall
            )
            Text(text = "Parity: ${PrintableCadenceDeckEngine.canonicalSummaryToken()}", style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
fun NonTextContrastGuardCard() {
    val audit = remember { NonTextContrastGuardEngine.auditControls() }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Non-Text UI Contrast & Boundary-Focus Guard",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "WCAG 2.2 SC 1.4.11 • Contrast: ${audit.contrastRatio}:1 • Hidden borders: ${audit.hiddenBorders} • Neutral UI.",
                style = MaterialTheme.typography.bodySmall
            )
            Text(text = "Parity: ${NonTextContrastGuardEngine.canonicalSummaryToken()}", style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
fun AcousticOvertoneCentsCard(
    onPlayFrequencies: (List<Double>, Boolean) -> Unit
) {
    val h2 = AcousticOvertoneCentsEngine.harmonicCents(2)
    val h3 = AcousticOvertoneCentsEngine.harmonicCents(3)
    val h4 = AcousticOvertoneCentsEngine.harmonicCents(4)
    val h5 = AcousticOvertoneCentsEngine.harmonicCents(5)

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Acoustic Harmonic-Overtone Interval-Cents Lab",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "H2: ${h2}c • H3: ${h3}c • H4: ${h4}c • H5: ${h5}c above fundamental (Zero-Mic).",
                style = MaterialTheme.typography.bodySmall
            )
            Button(onClick = { onPlayFrequencies(listOf(220.0, 440.0, 660.0), false) }) {
                Text("Audition H1–H3 Stack")
            }
            Text(text = "Parity: ${AcousticOvertoneCentsEngine.canonicalSummaryToken()}", style = MaterialTheme.typography.labelSmall)
        }
    }
}
