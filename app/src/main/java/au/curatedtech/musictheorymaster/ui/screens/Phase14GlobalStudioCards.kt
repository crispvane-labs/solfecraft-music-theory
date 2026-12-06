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
import au.curatedtech.musictheorymaster.model.AcousticPipeLengthMathEngine
import au.curatedtech.musictheorymaster.model.BlogImageAltApa7VerifierEngine
import au.curatedtech.musictheorymaster.model.FreeTierMasteryVerifierEngine
import au.curatedtech.musictheorymaster.model.LoudnessTruePeakGuardEngine
import au.curatedtech.musictheorymaster.model.MetricModulationConverterEngine
import au.curatedtech.musictheorymaster.model.ModalInterchangeExplorerEngine
import au.curatedtech.musictheorymaster.model.PrintableLedgerLineStripsEngine
import au.curatedtech.musictheorymaster.model.TextScaleFocusRingGuardEngine
import kotlin.math.roundToInt

@Composable
fun MetricModulationConverterCard(
    onPlayPulse: (List<List<Int>>, Int) -> Unit
) {
    var ratioMode by remember { mutableIntStateOf(0) }
    val result = remember(ratioMode) {
        if (ratioMode == 0) {
            MetricModulationConverterEngine.computeModulation(120, 4, 3)
        } else {
            MetricModulationConverterEngine.computeModulation(120, 2, 3)
        }
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Metric-Modulation & Tempo-Ratio Converter (Zero-Mic)",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(selected = ratioMode == 0, onClick = { ratioMode = 0 }, label = { Text("4:3 (160 BPM)") })
                FilterChip(selected = ratioMode == 1, onClick = { ratioMode = 1 }, label = { Text("2:3 (80 BPM)") })
            }
            Text(
                text = "${result.sourceBpm} BPM -> ${result.targetBpm} BPM (${result.ratioNum}:${result.ratioDen}, ${result.beatIntervalMs} ms/beat)",
                style = MaterialTheme.typography.bodySmall
            )
            Button(onClick = { onPlayPulse(listOf(listOf(72), listOf(67), listOf(67), listOf(67)), result.beatIntervalMs) }) {
                Text("Preview Target Pulse")
            }
            Text(text = "Parity: ${result.parityToken}", style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
fun LoudnessTruePeakGuardCard() {
    val report = remember { LoudnessTruePeakGuardEngine.evaluateMaster(14, -1.0, 50) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Audio Loudness & True-Peak Pre-Upload Guard",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "-${report.targetLufs} LUFS • <= ${report.truePeakDb} dBTP • >= ${report.fadeInMs} ms gentle fade-in (Kids-safe).",
                style = MaterialTheme.typography.bodySmall
            )
            Text(text = "Parity: ${report.parityToken}", style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
fun ModalInterchangeExplorerCard(
    onPlayChord: (List<List<Int>>) -> Unit
) {
    val report = remember { ModalInterchangeExplorerEngine.exploreCMajorBorrowed() }
    var selectedIdx by remember { mutableIntStateOf(0) }
    val active = report.borrowedChords[selectedIdx]

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Modal Interchange & Borrowed Chords (Offline)",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                report.borrowedChords.forEachIndexed { idx, chord ->
                    FilterChip(
                        selected = selectedIdx == idx,
                        onClick = { selectedIdx = idx },
                        label = { Text(chord.roman) }
                    )
                }
            }
            Text(text = "${active.roman} — ${active.chordName}: ${active.colorNote}", style = MaterialTheme.typography.bodySmall)
            Button(onClick = { onPlayChord(listOf(listOf(60, 64, 67), active.midiNotes, listOf(60, 64, 67))) }) {
                Text("Play I -> ${active.roman} -> I")
            }
            Text(text = "Parity: ${report.parityToken}", style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
fun BlogImageAltApa7VerifierCard() {
    val report = remember { BlogImageAltApa7VerifierEngine.auditFigure() }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Blog Image Alt-Text & Single APA 7 Verifier",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Alt length ${report.altLength} chars (WCAG 1.1.1 OK) • Explicit size (0.000 CLS) • Single APA 7 Note.",
                style = MaterialTheme.typography.bodySmall
            )
            Text(text = "Parity: ${report.parityToken}", style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
fun FreeTierMasteryVerifierCard() {
    var testPaidBlock by remember { mutableStateOf(false) }
    val report = remember(testPaidBlock) {
        FreeTierMasteryVerifierEngine.verifyMasteryPlan(paidModelRequested = testPaidBlock)
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Free-Tier Mastery Progression Verifier",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(text = report.admNotice, style = MaterialTheme.typography.bodySmall)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(selected = !testPaidBlock, onClick = { testPaidBlock = false }, label = { Text("Free-Tier OK") })
                FilterChip(selected = testPaidBlock, onClick = { testPaidBlock = true }, label = { Text("Test Paid Block") })
            }
            Text(text = "Parity: ${report.parityToken}", style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
fun PrintableLedgerLineStripsCard() {
    val sheet = remember { PrintableLedgerLineStripsEngine.buildLedgerSheet() }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Printable A4 Ledger-Line Strips (RFC-6962 SVG)",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "${sheet.strips.size} ink-saving A4 sight-reading strips sealed with SHA-256 Merkle root ${sheet.merkleRootHex.take(12)}...",
                style = MaterialTheme.typography.bodySmall
            )
            Text(text = "Parity: ${sheet.parityToken}", style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
fun TextScaleFocusRingGuardCard() {
    val report = remember { TextScaleFocusRingGuardEngine.evaluateProfile(200, 2, true) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "200% Text-Scaling & Focus-Ring Guard",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "WCAG 2.2 SC 1.4.4 (${report.maxScalePercent}% text resize) • SC 2.4.13 (>= ${report.focusRingPx}px focus ring) • Neutral UI.",
                style = MaterialTheme.typography.bodySmall
            )
            Text(text = "Parity: ${report.parityToken}", style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
fun AcousticPipeLengthMathCard(
    onPlayFrequencies: (List<Double>, Boolean) -> Unit
) {
    var pitchIdx by remember { mutableIntStateOf(0) }
    val calc = remember(pitchIdx) {
        if (pitchIdx == 0) {
            AcousticPipeLengthMathEngine.computePipeLengths(440.0, "A")
        } else {
            AcousticPipeLengthMathEngine.computePipeLengths(261.63, "C")
        }
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Acoustic Pipe-Length Wavelength Lab (Zero-Mic)",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(selected = pitchIdx == 0, onClick = { pitchIdx = 0 }, label = { Text("A4 (440 Hz)") })
                FilterChip(selected = pitchIdx == 1, onClick = { pitchIdx = 1 }, label = { Text("C4 (262 Hz)") })
            }
            Text(
                text = "Open pipe (c/2f) = ${calc.openPipeMm.roundToInt()} mm • Stopped pipe (c/4f) = ${calc.stoppedPipeMm.roundToInt()} mm at 343 m/s.",
                style = MaterialTheme.typography.bodySmall
            )
            OutlinedButton(onClick = { onPlayFrequencies(listOf(calc.frequencyHz), true) }) {
                Text("Play Pure Reference Tone")
            }
            Text(text = "Parity: ${calc.parityToken}", style = MaterialTheme.typography.labelSmall)
        }
    }
}
