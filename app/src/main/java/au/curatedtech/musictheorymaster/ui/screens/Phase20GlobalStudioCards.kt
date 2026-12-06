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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import au.curatedtech.musictheorymaster.model.AcousticFrequencyToMidiEngine
import au.curatedtech.musictheorymaster.model.AnacrusisPickupTrainerEngine
import au.curatedtech.musictheorymaster.model.BlogBlockquoteCitationVerifierEngine
import au.curatedtech.musictheorymaster.model.FreeTierHandoutAttributionEngine
import au.curatedtech.musictheorymaster.model.HarmonicSequenceLabEngine
import au.curatedtech.musictheorymaster.model.PlaylistSequenceHygieneEngine
import au.curatedtech.musictheorymaster.model.PrintableClefLandmarkDeckEngine
import au.curatedtech.musictheorymaster.model.RedundantEntrySessionGuardEngine

@Composable
fun AnacrusisPickupTrainerCard(
    onPlayPattern: (List<List<Int>>, Int) -> Unit
) {
    val pat = remember { AnacrusisPickupTrainerEngine.buildFourFourPickupLab() }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Anacrusis (Pickup-Measure) & Downbeat Trainer",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "${pat.meterLabel} (pickup ${pat.pickupBeats}b + final ${pat.finalMeasureBeats}b).",
                style = MaterialTheme.typography.bodySmall
            )
            Button(onClick = { onPlayPattern(pat.previewMidi.map { listOf(it) }, 240) }) {
                Text("Hear Pickup to Downbeat")
            }
            Text(text = "Parity: ${pat.parityToken}", style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
fun PlaylistSequenceHygieneCard() {
    val report = remember { PlaylistSequenceHygieneEngine.evaluatePlaylist("Education", 8, 3, true) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Playlist-Sequence & Safe-Category Verifier",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Category: ${report.category} • ${report.lessonCount} ordered lessons • <= ${report.tagCount} tags (Kids-safe).",
                style = MaterialTheme.typography.bodySmall
            )
            Text(text = "Parity: ${report.parityToken}", style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
fun HarmonicSequenceLabCard(
    onPlayCadence: (List<List<Int>>) -> Unit
) {
    val report = remember { HarmonicSequenceLabEngine.buildCMajorDescendingFifths() }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Harmonic-Sequence & Descending-Fifths Lab (${report.keyName})",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = report.steps.joinToString(" - ") { "${it.roman} (${it.chordName})" },
                style = MaterialTheme.typography.bodySmall
            )
            Button(onClick = { onPlayCadence(report.steps.map { it.midiNotes }) }) {
                Text("Hear 8-Chord Sequence")
            }
            Text(text = "Parity: ${report.parityToken}", style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
fun BlogBlockquoteCitationVerifierCard() {
    val report = remember { BlogBlockquoteCitationVerifierEngine.buildAndAuditBlockquote() }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Semantic Blockquote & Citation-Hygiene Verifier",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "<blockquote> & <cite> (${report.hasBlockquoteAndCite}) • WCAG 2.2 AA • Single APA 7 Note.",
                style = MaterialTheme.typography.bodySmall
            )
            Text(text = "Parity: ${report.parityToken}", style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
fun FreeTierHandoutAttributionCard() {
    val report = remember { FreeTierHandoutAttributionEngine.verifyHandout() }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Free-Tier Zero-PII Classroom-Handout Verifier",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Public-domain safe (${report.publicDomainSafe}) • PII leaks: ${report.redactedPiiCount} • Free-tier only.",
                style = MaterialTheme.typography.bodySmall
            )
            Text(text = report.admNotice, style = MaterialTheme.typography.bodySmall)
            Text(text = "Parity: ${report.parityToken}", style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
fun PrintableClefLandmarkDeckCard() {
    val sheet = remember { PrintableClefLandmarkDeckEngine.buildClefDeckSheet() }
    var showRoot by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Printable A4 Clef & Landmark-Note Cards (SVG)",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "${sheet.cards.size} ink-saving A4 cards (Treble, Bass, Middle C4) sealed offline with RFC-6962 SHA-256.",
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
fun RedundantEntrySessionGuardCard() {
    val report = remember { RedundantEntrySessionGuardEngine.evaluateSessionPolicy(true, 0, true) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Redundant-Entry & Local-Resume Guard (WCAG 3.3.7)",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Local-only state (${report.localOnlyStorage}) • Cloud sync calls: ${report.cloudSyncCalls} • Neutral store UI (${report.neutralStoreUi}).",
                style = MaterialTheme.typography.bodySmall
            )
            Text(text = "Parity: ${report.parityToken}", style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
fun AcousticFrequencyToMidiCard(
    onPlayFrequencies: (List<Double>, Boolean) -> Unit
) {
    var freqHz by remember { mutableDoubleStateOf(440.0) }
    val midi = remember(freqHz) { AcousticFrequencyToMidiEngine.frequencyToMidi(freqHz) }
    val pitch = remember(midi) { AcousticFrequencyToMidiEngine.midiToPitchName(midi) }
    val ref = remember { AcousticFrequencyToMidiEngine.convertReferencePair(440.0, 261.63) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Acoustic Frequency-to-MIDI Converter (69 + 12 log2)",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(selected = freqHz == 440.0, onClick = { freqHz = 440.0 }, label = { Text("440 Hz (A4)") })
                FilterChip(selected = freqHz == 261.63, onClick = { freqHz = 261.63 }, label = { Text("261.63 Hz (C4)") })
            }
            Text(
                text = "${"%.2f".format(freqHz)} Hz -> MIDI $midi ($pitch).",
                style = MaterialTheme.typography.bodySmall
            )
            Button(onClick = { onPlayFrequencies(listOf(freqHz), false) }) {
                Text("Audition $pitch")
            }
            Text(text = "Parity: ${ref.parityToken}", style = MaterialTheme.typography.labelSmall)
        }
    }
}
