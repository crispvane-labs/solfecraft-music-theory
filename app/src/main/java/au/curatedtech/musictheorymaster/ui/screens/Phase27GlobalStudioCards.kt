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
import au.curatedtech.musictheorymaster.model.AcousticConcertPitchEngine
import au.curatedtech.musictheorymaster.model.BlogAbbrVerifierEngine
import au.curatedtech.musictheorymaster.model.CharShortcutGuardEngine
import au.curatedtech.musictheorymaster.model.CutTimePulseEngine
import au.curatedtech.musictheorymaster.model.FreeTierProgDrillEngine
import au.curatedtech.musictheorymaster.model.LoudnessRangePrecheckEngine
import au.curatedtech.musictheorymaster.model.PrintableFormDeckEngine
import au.curatedtech.musictheorymaster.model.SuspendedAdd9LabEngine

@Composable
fun CutTimePulseCard(
    onPlayPattern: (List<List<Int>>, Int) -> Unit
) {
    var useCutTime by remember { mutableStateOf(false) }
    val spec = if (useCutTime) CutTimePulseEngine.cutTime else CutTimePulseEngine.commonTime

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Cut-Time (2/2) vs. Common-Time (4/4) Pulse Trainer",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(selected = !useCutTime, onClick = { useCutTime = false }, label = { Text("4/4 (4 quarters)") })
                FilterChip(selected = useCutTime, onClick = { useCutTime = true }, label = { Text("2/2 (2 halves)") })
            }
            Text(
                text = "Meter ${spec.meterLabel} • ${spec.beatsPerBar} ${spec.beatUnitLabel}-note beats per bar (Zero-Mic).",
                style = MaterialTheme.typography.bodySmall
            )
            Button(onClick = {
                val pattern = if (useCutTime) listOf(listOf(72), listOf(64)) else listOf(listOf(72), listOf(60), listOf(64), listOf(60))
                onPlayPattern(pattern, if (useCutTime) 420 else 210)
            }) {
                Text("Hear ${spec.meterLabel} Feel")
            }
            Text(text = "Parity: ${CutTimePulseEngine.canonicalSummaryToken()}", style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
fun LoudnessRangePrecheckCard() {
    val res = remember { LoudnessRangePrecheckEngine.evaluateMaster() }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Audio LUFS & Dynamic-Range (LRA) Precheck",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Integrated: ${res.integratedLufs} LUFS • LRA: ${res.lraLu} LU (Kids-safe classroom clarity).",
                style = MaterialTheme.typography.bodySmall
            )
            Text(text = "Parity: ${LoudnessRangePrecheckEngine.canonicalSummaryToken()}", style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
fun SuspendedAdd9LabCard(
    onPlayCadence: (List<List<Int>>) -> Unit
) {
    val ref = SuspendedAdd9LabEngine.reference

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Suspended (sus2 / sus4) & Add9 Voicing Lab",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Csus2: ${ref.sus2.joinToString("-")} • Csus4: ${ref.sus4.joinToString("-")} • Cadd9: ${ref.add9.joinToString("-")}.",
                style = MaterialTheme.typography.bodySmall
            )
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Button(onClick = { onPlayCadence(listOf(listOf(60, 62, 67))) }) { Text("Csus2") }
                Button(onClick = { onPlayCadence(listOf(listOf(60, 65, 67))) }) { Text("Csus4") }
                Button(onClick = { onPlayCadence(listOf(listOf(60, 64, 67, 74))) }) { Text("Cadd9") }
            }
            Text(text = "Parity: ${SuspendedAdd9LabEngine.canonicalSummaryToken()}", style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
fun BlogAbbrVerifierCard() {
    val audit = remember { BlogAbbrVerifierEngine.auditHtml() }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Blog Abbreviation (<abbr title>) Verifier",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "WCAG 2.2 SC 3.1.4 • <abbr title>: ${audit.hasAbbrTitle} • Single APA 7 Note: ${audit.singleApa7Note}",
                style = MaterialTheme.typography.bodySmall
            )
            Text(text = "Parity: ${BlogAbbrVerifierEngine.canonicalSummaryToken()}", style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
fun FreeTierProgDrillCard() {
    val check = remember { FreeTierProgDrillEngine.verifyDrill() }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Free-Tier Harmonic-Progression Drill Verifier",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Drill: ${check.chords.joinToString(" - ")} • ${check.piiHits} PII (AU APP 1.7–1.9).",
                style = MaterialTheme.typography.bodySmall
            )
            Text(text = "Parity: ${FreeTierProgDrillEngine.canonicalSummaryToken()}", style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
fun PrintableFormDeckCard() {
    val deck = remember { PrintableFormDeckEngine.buildA4Deck() }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Printable A4 Musical-Form Reference Deck",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "${deck.cardCount} ink-saving A4 cards • RFC-6962 Leaf: ${deck.rfc6962LeafHex.take(16)}...",
                style = MaterialTheme.typography.bodySmall
            )
            Text(text = "Parity: ${PrintableFormDeckEngine.canonicalSummaryToken()}", style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
fun CharShortcutGuardCard() {
    val audit = remember { CharShortcutGuardEngine.auditShortcuts() }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Character-Key-Shortcut Remap & Conflict Guard",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "WCAG 2.2 SC 2.1.4 • Remappable: ${audit.remappable} • Browser traps: ${audit.browserTraps} • Neutral UI.",
                style = MaterialTheme.typography.bodySmall
            )
            Text(text = "Parity: ${CharShortcutGuardEngine.canonicalSummaryToken()}", style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
fun AcousticConcertPitchCard(
    onPlayFrequencies: (List<Double>, Boolean) -> Unit
) {
    val c415 = AcousticConcertPitchEngine.centsOffsetFrom440(415.0)
    val c442 = AcousticConcertPitchEngine.centsOffsetFrom440(442.0)

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Acoustic Concert-Pitch Calibration Lab (A415 / A440 / A442)",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Baroque A415 (${c415}c) • Standard A440 (0c) • Orchestral A442 (+${c442}c) (Zero-Mic).",
                style = MaterialTheme.typography.bodySmall
            )
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Button(onClick = { onPlayFrequencies(listOf(415.0), false) }) { Text("A415") }
                Button(onClick = { onPlayFrequencies(listOf(440.0), false) }) { Text("A440") }
                Button(onClick = { onPlayFrequencies(listOf(442.0), false) }) { Text("A442") }
            }
            Text(text = "Parity: ${AcousticConcertPitchEngine.canonicalSummaryToken()}", style = MaterialTheme.typography.labelSmall)
        }
    }
}
