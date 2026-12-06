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
import au.curatedtech.musictheorymaster.model.AcousticStringFretMathEngine
import au.curatedtech.musictheorymaster.model.BaroqueOrnamentRealizerEngine
import au.curatedtech.musictheorymaster.model.BlogTocReadingTimeLinterEngine
import au.curatedtech.musictheorymaster.model.FreeTierCurriculumAlignEngine
import au.curatedtech.musictheorymaster.model.PrintableKeySignatureBingoEngine
import au.curatedtech.musictheorymaster.model.SplitOrientationTouchGuardEngine
import au.curatedtech.musictheorymaster.model.SubtitleReadingSpeedGuardEngine
import au.curatedtech.musictheorymaster.model.VoiceLeadingResolutionHintEngine
import kotlin.math.roundToInt

@Composable
fun BaroqueOrnamentRealizerCard(
    onPlayOrnament: (List<List<Int>>, Int) -> Unit
) {
    var selectedIdx by remember { mutableIntStateOf(0) }
    val report = remember(selectedIdx) { BaroqueOrnamentRealizerEngine.buildReport(selectedIdx, 67) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Baroque Ornamentation Realizer (Zero-Mic)",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf("Trill", "Mordent", "Inverted", "Turn").forEachIndexed { idx, label ->
                    FilterChip(
                        selected = selectedIdx == idx,
                        onClick = { selectedIdx = idx },
                        label = { Text(label) }
                    )
                }
            }
            Text(text = report.selected.name, style = MaterialTheme.typography.bodyMedium)
            Text(text = report.selected.noteDescription, style = MaterialTheme.typography.bodySmall)
            Button(onClick = { onPlayOrnament(report.selected.realizedMidi.map { listOf(it) }, 180) }) {
                Text("Play Ornament Realization")
            }
            Text(text = "Parity: ${report.parityToken}", style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
fun SubtitleReadingSpeedGuardCard() {
    val audit = remember { SubtitleReadingSpeedGuardEngine.evaluateSubtitlePolicy(14, 2, 42, 1.5) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Subtitle Reading-Speed Guard (Kids & ESL)",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "<= ${audit.maxCps} CPS • <= ${audit.maxLines} lines (${audit.maxCharsPerLine} chars/line) • >= ${audit.minDurationSec}s min duration.",
                style = MaterialTheme.typography.bodySmall
            )
            Text(text = audit.sampleVtt, style = MaterialTheme.typography.bodySmall)
            Text(text = "Parity: ${audit.parityToken}", style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
fun VoiceLeadingResolutionHintCard(
    onPlayCadence: (List<List<Int>>) -> Unit
) {
    val report = remember { VoiceLeadingResolutionHintEngine.analyzeV7ToICadence() }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Cadence Voice-Leading Hint Card (Offline)",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(text = report.cadenceLabel, style = MaterialTheme.typography.bodyMedium)
            report.hints.forEach { hint ->
                Text(text = "• $hint", style = MaterialTheme.typography.bodySmall)
            }
            Button(onClick = { onPlayCadence(listOf(report.chord1Midi, report.chord2Midi)) }) {
                Text("Audition V7 -> I Resolution")
            }
            Text(text = "Parity: ${report.parityToken}", style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
fun BlogTocReadingTimeLinterCard() {
    val report = remember { BlogTocReadingTimeLinterEngine.buildAccessibleToc() }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Course Blog TOC & Reading-Time Linter",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "${report.sectionCount} semantic <nav> anchors • ~${report.readingMinutes} min read • single APA 7 Note. • Ads clean.",
                style = MaterialTheme.typography.bodySmall
            )
            Text(text = "Parity: ${report.parityToken}", style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
fun FreeTierCurriculumAlignCard() {
    var testPaidBlock by remember { mutableStateOf(false) }
    val report = remember(testPaidBlock) {
        FreeTierCurriculumAlignEngine.verifyOutline(paidModelRequested = testPaidBlock)
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Free-Tier Curriculum-Alignment Verifier",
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
fun PrintableKeySignatureBingoCard() {
    val board = remember { PrintableKeySignatureBingoEngine.buildBingoBoard() }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Printable A4 Key-Signature Bingo (RFC-6962 SVG)",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "4x4 (${board.cells.size} cells) ink-saving A4 board sealed with SHA-256 Merkle root ${board.merkleRootHex.take(12)}...",
                style = MaterialTheme.typography.bodySmall
            )
            Text(text = "Parity: ${board.parityToken}", style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
fun SplitOrientationTouchGuardCard() {
    val report = remember { SplitOrientationTouchGuardEngine.evaluateLayoutPolicy(true, 48, true) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Split-Screen & Touch-Target Layout Guard",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "WCAG 2.2 SC 1.3.4 unrestricted portrait/landscape • >= ${report.minTouchTargetDp}dp targets • neutral cross-store UI.",
                style = MaterialTheme.typography.bodySmall
            )
            Text(text = "Parity: ${report.parityToken}", style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
fun AcousticStringFretMathCard(
    onPlayFrequencies: (List<Double>, Boolean) -> Unit
) {
    var fret by remember { mutableIntStateOf(12) }
    val calc = remember(fret) { AcousticStringFretMathEngine.computeFretPosition(650.0, fret) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "String-Length & Fret-Ratio STEM Calculator (Zero-Mic)",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf(5, 7, 12).forEach { f ->
                    FilterChip(selected = fret == f, onClick = { fret = f }, label = { Text("Fret $f") })
                }
            }
            Text(
                text = "Scale ${calc.scaleLengthMm.roundToInt()} mm • Fret ${calc.fretNumber} = ${calc.distanceFromNutMm.roundToInt()} mm from nut • Pyth P5 = ${calc.pythagoreanFifthFromBridgeMm.roundToInt()} mm.",
                style = MaterialTheme.typography.bodySmall
            )
            OutlinedButton(onClick = { onPlayFrequencies(listOf(220.0, 330.0), true) }) {
                Text("Play Open + Pythagorean P5 (3:2)")
            }
            Text(text = "Parity: ${calc.parityToken}", style = MaterialTheme.typography.labelSmall)
        }
    }
}
