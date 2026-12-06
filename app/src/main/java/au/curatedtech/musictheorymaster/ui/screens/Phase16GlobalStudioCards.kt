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
import au.curatedtech.musictheorymaster.model.AcousticWavePeriodMathEngine
import au.curatedtech.musictheorymaster.model.BlogPrintStylesheetVerifierEngine
import au.curatedtech.musictheorymaster.model.ChromaticPredominantLabEngine
import au.curatedtech.musictheorymaster.model.DescriptionChapterHygieneEngine
import au.curatedtech.musictheorymaster.model.FreeTierInclusiveVocabEngine
import au.curatedtech.musictheorymaster.model.HoverFreeTooltipGuardEngine
import au.curatedtech.musictheorymaster.model.PrintableChordInversionDeckEngine
import au.curatedtech.musictheorymaster.model.SyncopationSubdivisionEngine

@Composable
fun SyncopationSubdivisionCard(
    onPlayPattern: (List<List<Int>>, Int) -> Unit
) {
    val pattern = remember { SyncopationSubdivisionEngine.buildUpbeatAnticipation() }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Syncopation & Off-Beat Subdivision Trainer (4/4)",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "${pattern.meterLabel} • ${pattern.subdivisionCount} subdivisions • ${pattern.accentGuide}",
                style = MaterialTheme.typography.bodySmall
            )
            Button(onClick = {
                onPlayPattern(pattern.previewMidi.map { listOf(it) }, 240)
            }) {
                Text("Hear Off-Beat Anticipation")
            }
            Text(text = "Parity: ${pattern.parityToken}", style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
fun DescriptionChapterHygieneCard() {
    val report = remember { DescriptionChapterHygieneEngine.evaluateDescription(listOf(0, 15, 35), 0, true) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Description-Box Chapter & Link-Hygiene Verifier",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Starts at 00:00 (${report.startsAtZero}) • ${report.chapterCount} chapters (min ${report.minSpacingSec}s) • ${report.spamCount} spam links (Kids-safe).",
                style = MaterialTheme.typography.bodySmall
            )
            Text(text = "Parity: ${report.parityToken}", style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
fun ChromaticPredominantLabCard(
    onPlayCadence: (List<List<Int>>) -> Unit
) {
    val report = remember { ChromaticPredominantLabEngine.buildCMinorLab() }
    var selectedIdx by remember { mutableIntStateOf(0) }
    val active = report.chords[selectedIdx]

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Chromatic Predominant Lab (Neapolitan & Aug6)",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                report.chords.forEachIndexed { idx, chord ->
                    FilterChip(
                        selected = selectedIdx == idx,
                        onClick = { selectedIdx = idx },
                        label = { Text(chord.symbol) }
                    )
                }
            }
            Text(text = "${active.name} (${report.keyName}) — ${active.noteHint}", style = MaterialTheme.typography.bodySmall)
            Button(onClick = { onPlayCadence(listOf(active.chordMidi, active.resolutionMidi)) }) {
                Text("Hear ${active.symbol} -> V")
            }
            Text(text = "Parity: ${report.parityToken}", style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
fun BlogPrintStylesheetVerifierCard() {
    val report = remember { BlogPrintStylesheetVerifierEngine.buildAndAuditPrintCss() }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Ink-Saving Print-Stylesheet (@media print) & APA 7 Verifier",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "@media print verified (${report.hasPrintMediaRule}) • WCAG 2.2 AA • clamp() sans-serif • 1 APA 7 Note.",
                style = MaterialTheme.typography.bodySmall
            )
            Text(text = "Parity: ${report.parityToken}", style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
fun FreeTierInclusiveVocabCard() {
    val report = remember { FreeTierInclusiveVocabEngine.verifyLessonCopy() }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Free-Tier Zero-PII Plain-English & Inclusive-Vocab Verifier",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Max ${report.maxWordsPerSentence}w/sentence • ${report.biasHits} bias hits • ${report.redactedPiiCount} PII leaks.",
                style = MaterialTheme.typography.bodySmall
            )
            Text(text = report.admNotice, style = MaterialTheme.typography.bodySmall)
            Text(text = "Parity: ${report.parityToken}", style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
fun PrintableChordInversionDeckCard() {
    val sheet = remember { PrintableChordInversionDeckEngine.buildChordDeckSheet() }
    var showRoot by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Printable A4 Chord-Quality & Inversion Deck (SVG)",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "${sheet.cards.size} ink-saving A4 matching cards (Maj/Min/Dim/Aug + Root/1st/2nd/V7) sealed offline with RFC-6962 SHA-256.",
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
fun HoverFreeTooltipGuardCard() {
    val report = remember { HoverFreeTooltipGuardEngine.evaluateDisclosurePolicy(true, true, true) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Hover-Free Tooltip & Disclosure Guard (WCAG 2.2 1.4.13)",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Esc-dismissible (${report.escDismissible}) • Tap-accessible (${report.tapAccessible}) • Neutral store UI (${report.neutralStoreUi}).",
                style = MaterialTheme.typography.bodySmall
            )
            Text(text = "Parity: ${report.parityToken}", style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
fun AcousticWavePeriodMathCard(
    onPlayFrequencies: (List<Double>, Boolean) -> Unit
) {
    var baseHz by remember { mutableDoubleStateOf(440.0) }
    val calc = remember(baseHz) { AcousticWavePeriodMathEngine.computePeriod(baseHz, if (baseHz == 440.0) "A" else "C") }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Acoustic Wave-Period & Cycle-Duration Lab (T = 1000 / f)",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(selected = baseHz == 440.0, onClick = { baseHz = 440.0 }, label = { Text("A4 (440 Hz)") })
                FilterChip(selected = baseHz == 261.63, onClick = { baseHz = 261.63 }, label = { Text("C4 (261.6 Hz)") })
            }
            Text(
                text = "Base: ${"%.2f".format(calc.periodMs)} ms • Octave Up (${calc.octaveUpHz.toInt()} Hz): ${"%.2f".format(calc.octaveUpPeriodMs)} ms (period halves).",
                style = MaterialTheme.typography.bodySmall
            )
            Button(onClick = { onPlayFrequencies(listOf(calc.frequencyHz, calc.octaveUpHz), false) }) {
                Text("Audition Base & Octave Up")
            }
            Text(text = "Parity: ${calc.parityToken}", style = MaterialTheme.typography.labelSmall)
        }
    }
}
