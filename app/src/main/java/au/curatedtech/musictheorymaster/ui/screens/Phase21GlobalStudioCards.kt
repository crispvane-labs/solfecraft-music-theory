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
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import au.curatedtech.musictheorymaster.model.AcousticBeatIntervalBpmEngine
import au.curatedtech.musictheorymaster.model.AsymmetricMeterGroupingEngine
import au.curatedtech.musictheorymaster.model.AudioMasterSpecPrecheckEngine
import au.curatedtech.musictheorymaster.model.BlogGlossaryListVerifierEngine
import au.curatedtech.musictheorymaster.model.DiatonicSeventhQualityLabEngine
import au.curatedtech.musictheorymaster.model.FocusClearanceGuardEngine
import au.curatedtech.musictheorymaster.model.FreeTierAttentionPaceEngine
import au.curatedtech.musictheorymaster.model.PrintableIntervalReferenceDeckEngine

@Composable
fun AsymmetricMeterGroupingCard(
    onPlayPattern: (List<List<Int>>, Int) -> Unit
) {
    val pat = remember { AsymmetricMeterGroupingEngine.buildAsymmetricMeters() }
    var useFiveEight by remember { mutableStateOf(true) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Asymmetric Meter Grouping Lab (5/8 & 7/8)",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(selected = useFiveEight, onClick = { useFiveEight = true }, label = { Text("5/8 (3+2)") })
                FilterChip(selected = !useFiveEight, onClick = { useFiveEight = false }, label = { Text("7/8 (2+2+3)") })
            }
            Text(text = pat.meterSummary, style = MaterialTheme.typography.bodySmall)
            Button(onClick = {
                val notes = if (useFiveEight) pat.fiveEightMidi else pat.sevenEightMidi
                onPlayPattern(notes.map { listOf(it) }, 210)
            }) {
                Text(if (useFiveEight) "Hear 5/8 (3+2)" else "Hear 7/8 (2+2+3)")
            }
            Text(text = "Parity: ${pat.parityToken}", style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
fun AudioMasterSpecPrecheckCard() {
    val report = remember { AudioMasterSpecPrecheckEngine.evaluateMasterSpec(48, 24, 0, true) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Audio Sample-Rate & Headroom Pre-Check",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "${report.sampleRateKhz} kHz • ${report.bitDepth}-bit PCM • ${report.clippedSamples} clipped samples (Kids-safe).",
                style = MaterialTheme.typography.bodySmall
            )
            Text(text = "Parity: ${report.parityToken}", style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
fun DiatonicSeventhQualityLabCard(
    onPlayCadence: (List<List<Int>>) -> Unit
) {
    val report = remember { DiatonicSeventhQualityLabEngine.buildCMajorSeventhsLab() }
    var selectedIdx by remember { mutableIntStateOf(0) }
    val active = report.chords[selectedIdx]

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Diatonic Seventh-Chord Quality Lab (${report.keyName})",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                report.chords.take(4).forEachIndexed { idx, c ->
                    FilterChip(selected = selectedIdx == idx, onClick = { selectedIdx = idx }, label = { Text(c.roman) })
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                report.chords.drop(4).forEachIndexed { offset, c ->
                    val idx = offset + 4
                    FilterChip(selected = selectedIdx == idx, onClick = { selectedIdx = idx }, label = { Text(c.roman) })
                }
            }
            Text(text = "${active.symbol} — ${active.quality}", style = MaterialTheme.typography.bodySmall)
            Button(onClick = { onPlayCadence(listOf(active.midiNotes)) }) {
                Text("Hear ${active.symbol}")
            }
            Text(text = "Parity: ${report.parityToken}", style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
fun BlogGlossaryListVerifierCard() {
    val report = remember { BlogGlossaryListVerifierEngine.buildAndAuditGlossary() }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Semantic Definition-List (<dl>/<dt>/<dd>) Verifier",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "<dl>/<dt>/<dd> verified (${report.hasSemanticDl}) • WCAG 2.2 AA • Single APA 7 Note.",
                style = MaterialTheme.typography.bodySmall
            )
            Text(text = "Parity: ${report.parityToken}", style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
fun FreeTierAttentionPaceCard() {
    val report = remember { FreeTierAttentionPaceEngine.verifyLessonPace() }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Free-Tier Zero-PII Attention-Pace Verifier",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Focus: ${report.focusMinutes}m • Rest: ${report.restMinutes}m • PII leaks: ${report.redactedPiiCount} • Free-tier only.",
                style = MaterialTheme.typography.bodySmall
            )
            Text(text = report.admNotice, style = MaterialTheme.typography.bodySmall)
            Text(text = "Parity: ${report.parityToken}", style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
fun PrintableIntervalReferenceDeckCard() {
    val sheet = remember { PrintableIntervalReferenceDeckEngine.buildIntervalDeckSheet() }
    var showRoot by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Printable A4 Interval & Semitone Deck (SVG)",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "${sheet.cards.size} ink-saving A4 cards (m2–P8) sealed offline with RFC-6962 SHA-256.",
                style = MaterialTheme.typography.bodySmall
            )
            OutlinedButton(onClick = { showRoot = !showRoot }) {
                Text(if (showRoot) "Hide Merkle Root" else "Inspect RFC-6962 Root")
            }
            if (showRoot) {
                Text(text = "Root: ${sheet.merkleRootHex.take(24)}...", style = MaterialTheme.typography.labelSmall)
            }
            Text(text = "Parity: ${sheet.parityToken}", style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
fun FocusClearanceGuardCard() {
    val report = remember { FocusClearanceGuardEngine.evaluateFocusClearance(16, 0, true) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Focus-Not-Obscured Clearance Guard (WCAG 2.4.11)",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Sticky clearance: ${report.clearanceDp}dp • Obscured: ${report.obscuredCount} • Neutral store UI (${report.neutralStoreUi}).",
                style = MaterialTheme.typography.bodySmall
            )
            Text(text = "Parity: ${report.parityToken}", style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
fun AcousticBeatIntervalBpmCard(
    onPlayFrequencies: (List<Double>, Boolean) -> Unit
) {
    var intervalMs by remember { mutableIntStateOf(500) }
    val bpm = remember(intervalMs) { AcousticBeatIntervalBpmEngine.msToBpm(intervalMs) }
    val ref = remember { AcousticBeatIntervalBpmEngine.computeReferencePair(500, 1000) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Acoustic Beat-Interval-to-BPM Math Lab (60000 / ms)",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(selected = intervalMs == 500, onClick = { intervalMs = 500 }, label = { Text("500 ms") })
                FilterChip(selected = intervalMs == 1000, onClick = { intervalMs = 1000 }, label = { Text("1000 ms") })
            }
            Text(
                text = "$intervalMs ms between beats = $bpm BPM.",
                style = MaterialTheme.typography.bodySmall
            )
            Button(onClick = { onPlayFrequencies(listOf(440.0), false) }) {
                Text("Audition Reference Pulse")
            }
            Text(text = "Parity: ${ref.parityToken}", style = MaterialTheme.typography.labelSmall)
        }
    }
}
