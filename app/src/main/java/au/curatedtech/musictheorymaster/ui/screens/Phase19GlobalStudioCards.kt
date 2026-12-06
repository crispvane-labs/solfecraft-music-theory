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
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import au.curatedtech.musictheorymaster.model.AcousticSemitoneRatioMathEngine
import au.curatedtech.musictheorymaster.model.BlogLinkPurposeVerifierEngine
import au.curatedtech.musictheorymaster.model.ConsistentHelpGuardEngine
import au.curatedtech.musictheorymaster.model.FreeTierEncouragementVerifierEngine
import au.curatedtech.musictheorymaster.model.PedalPointBassLabEngine
import au.curatedtech.musictheorymaster.model.PrintableTempoReferenceDeckEngine
import au.curatedtech.musictheorymaster.model.ThumbnailContrastCoverageEngine
import au.curatedtech.musictheorymaster.model.TupletRatioTrainerEngine

@Composable
fun TupletRatioTrainerCard(
    onPlayPattern: (List<List<Int>>, Int) -> Unit
) {
    val pat = remember { TupletRatioTrainerEngine.buildTripletAndQuintupletLab() }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Triplet & Tuplet Ratio Trainer (3:2 vs 5:4)",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "${pat.ratioLabel} (triplet ${pat.tripletScale}x • quintuplet ${pat.quintupletScale}x).",
                style = MaterialTheme.typography.bodySmall
            )
            Button(onClick = { onPlayPattern(pat.previewMidi.map { listOf(it) }, 200) }) {
                Text("Hear Triplet Pulse")
            }
            Text(text = "Parity: ${pat.parityToken}", style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
fun ThumbnailContrastCoverageCard() {
    val report = remember { ThumbnailContrastCoverageEngine.evaluateThumbnail(1280, 720, 4.5, 20, true) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Thumbnail Contrast & Text-Coverage Guard (1280x720)",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "${report.widthPx}x${report.heightPx} • ${report.contrastRatio}:1 contrast • <= ${report.textCoveragePct}% text area (Kids-safe).",
                style = MaterialTheme.typography.bodySmall
            )
            Text(text = "Parity: ${report.parityToken}", style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
fun PedalPointBassLabCard(
    onPlayCadence: (List<List<Int>>) -> Unit
) {
    val report = remember { PedalPointBassLabEngine.buildCMajorPedalLab() }
    var selectedIdx by remember { mutableIntStateOf(0) }
    val active = report.examples[selectedIdx]

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Pedal-Point & Ostinato Bass Lab (${report.keyName})",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                report.examples.forEachIndexed { idx, ex ->
                    FilterChip(
                        selected = selectedIdx == idx,
                        onClick = { selectedIdx = idx },
                        label = { Text(ex.name) }
                    )
                }
            }
            Text(text = "${active.progressionLabel} — ${active.harmonicNote}", style = MaterialTheme.typography.bodySmall)
            Button(onClick = { onPlayCadence(active.chordsMidi) }) {
                Text("Hear ${active.name}")
            }
            Text(text = "Parity: ${report.parityToken}", style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
fun BlogLinkPurposeVerifierCard() {
    val report = remember { BlogLinkPurposeVerifierEngine.buildAndAuditLinks() }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Semantic Link-Purpose & Anchor-Text Verifier",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Generic anchors: ${report.genericAnchorCount} • rel=noopener (${report.hasNoOpener}) • Single APA 7 Note.",
                style = MaterialTheme.typography.bodySmall
            )
            Text(text = "Parity: ${report.parityToken}", style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
fun FreeTierEncouragementVerifierCard() {
    val report = remember { FreeTierEncouragementVerifierEngine.verifyEncouragement() }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Free-Tier Zero-PII Growth-Mindset Verifier",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Shame hits: ${report.shameHits} • PII leaks: ${report.redactedPiiCount} • Free-tier only.",
                style = MaterialTheme.typography.bodySmall
            )
            Text(text = report.admNotice, style = MaterialTheme.typography.bodySmall)
            Text(text = "Parity: ${report.parityToken}", style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
fun PrintableTempoReferenceDeckCard() {
    val sheet = remember { PrintableTempoReferenceDeckEngine.buildTempoDeckSheet() }
    var showRoot by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Printable A4 Tempo-Marking & BPM Cards (SVG)",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "${sheet.cards.size} ink-saving A4 cards (Largo–Presto) sealed offline with RFC-6962 SHA-256.",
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
fun ConsistentHelpGuardCard() {
    val report = remember { ConsistentHelpGuardEngine.evaluateHelpPolicy(true, true, true) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Consistent-Help & Offline-Manual Guard (WCAG 3.2.6)",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Consistent position (${report.consistentPosition}) • Offline zero-net (${report.offlineZeroNet}) • Neutral store UI (${report.neutralStoreUi}).",
                style = MaterialTheme.typography.bodySmall
            )
            Text(text = "Parity: ${report.parityToken}", style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
fun AcousticSemitoneRatioMathCard(
    onPlayFrequencies: (List<Double>, Boolean) -> Unit
) {
    var baseHz by remember { mutableDoubleStateOf(440.0) }
    val calc = remember(baseHz) { AcousticSemitoneRatioMathEngine.computeSemitoneStep(baseHz) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Acoustic 12-TET Semitone-Ratio Lab (2^(1/12))",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(selected = baseHz == 440.0, onClick = { baseHz = 440.0 }, label = { Text("A4 (440 Hz)") })
                FilterChip(selected = baseHz == 261.63, onClick = { baseHz = 261.63 }, label = { Text("C4 (261.6 Hz)") })
            }
            Text(
                text = "Factor: ${"%.4f".format(calc.semitoneFactor)} • Next semitone: ${"%.2f".format(calc.nextSemitoneHz)} Hz.",
                style = MaterialTheme.typography.bodySmall
            )
            Button(onClick = { onPlayFrequencies(listOf(calc.baseHz, calc.nextSemitoneHz), false) }) {
                Text("Audition Semitone Step")
            }
            Text(text = "Parity: ${calc.parityToken}", style = MaterialTheme.typography.labelSmall)
        }
    }
}
