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
import au.curatedtech.musictheorymaster.model.AcousticCentDeviationMathEngine
import au.curatedtech.musictheorymaster.model.BlogHeadingHierarchyVerifierEngine
import au.curatedtech.musictheorymaster.model.DottedRhythmSubdivisionEngine
import au.curatedtech.musictheorymaster.model.ErrorPreventionUndoGuardEngine
import au.curatedtech.musictheorymaster.model.FreeTierJargonExplainerEngine
import au.curatedtech.musictheorymaster.model.PrintableDynamicArticulationEngine
import au.curatedtech.musictheorymaster.model.SuspensionResolutionLabEngine
import au.curatedtech.musictheorymaster.model.TitleLanguageHygieneEngine

@Composable
fun DottedRhythmSubdivisionCard(
    onPlayPattern: (List<List<Int>>, Int) -> Unit
) {
    val pat = remember { DottedRhythmSubdivisionEngine.buildDottedFourFourLab() }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Dotted-Rhythm & Double-Dot Subdivision Lab (4/4)",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "${pat.meterLabel} (single ${pat.singleDotMultiplier}x • double ${pat.doubleDotMultiplier}x).",
                style = MaterialTheme.typography.bodySmall
            )
            Button(onClick = { onPlayPattern(pat.previewMidi.map { listOf(it) }, 220) }) {
                Text("Hear Dotted Subdivision")
            }
            Text(text = "Parity: ${pat.parityToken}", style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
fun TitleLanguageHygieneCard() {
    val report = remember { TitleLanguageHygieneEngine.evaluateTitleAndLang() }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Audio-Track Language-Tag & Safe-Title Verifier",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "BCP-47: ${report.bcp47Tag} • ${report.titleLength}/70 chars • ${report.allCapsWords} ALL-CAPS words (Kids-safe).",
                style = MaterialTheme.typography.bodySmall
            )
            Text(text = "Parity: ${report.parityToken}", style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
fun SuspensionResolutionLabCard(
    onPlayCadence: (List<List<Int>>) -> Unit
) {
    val report = remember { SuspensionResolutionLabEngine.buildCMajorSuspensionLab() }
    var selectedIdx by remember { mutableIntStateOf(0) }
    val active = report.suspensions[selectedIdx]

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Suspension & Resolution Lab (${report.keyName})",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                report.suspensions.forEachIndexed { idx, s ->
                    FilterChip(
                        selected = selectedIdx == idx,
                        onClick = { selectedIdx = idx },
                        label = { Text(s.code) }
                    )
                }
            }
            Text(text = "${active.name} — ${active.resolutionHint}", style = MaterialTheme.typography.bodySmall)
            Button(onClick = { onPlayCadence(listOf(active.suspendedMidi, active.resolvedMidi)) }) {
                Text("Hear ${active.code} Resolution")
            }
            Text(text = "Parity: ${report.parityToken}", style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
fun BlogHeadingHierarchyVerifierCard() {
    val report = remember { BlogHeadingHierarchyVerifierEngine.buildAndAuditHeadings() }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Semantic Heading-Hierarchy & Landmark Verifier",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "${report.h1Count} <h1> • ${report.skippedLevels} skipped levels • <main>/<article> (${report.hasMainArticle}) • Single APA 7 Note.",
                style = MaterialTheme.typography.bodySmall
            )
            Text(text = "Parity: ${report.parityToken}", style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
fun FreeTierJargonExplainerCard() {
    val report = remember { FreeTierJargonExplainerEngine.verifyFamilyGlossCopy() }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Free-Tier Zero-PII Jargon-Explainer & Family Gloss",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Unexplained terms: ${report.unexplainedTerms} • PII leaks: ${report.redactedPiiCount} • Free-tier only.",
                style = MaterialTheme.typography.bodySmall
            )
            Text(text = report.admNotice, style = MaterialTheme.typography.bodySmall)
            Text(text = "Parity: ${report.parityToken}", style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
fun PrintableDynamicArticulationCard() {
    val sheet = remember { PrintableDynamicArticulationEngine.buildDynamicCardsSheet() }
    var showRoot by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Printable A4 Dynamic & Articulation Cards (SVG)",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "${sheet.cards.size} ink-saving A4 cards (pp–ff, staccato, legato) sealed offline with RFC-6962 SHA-256.",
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
fun ErrorPreventionUndoGuardCard() {
    val report = remember { ErrorPreventionUndoGuardEngine.evaluatePolicy(true, 0, true) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Error-Prevention & Reversible-Action Guard (WCAG 3.3.4)",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Confirm/Undo (${report.requiresConfirmOrUndo}) • Silent auto-loss: ${report.silentAutoLossCount} • Neutral store UI (${report.neutralStoreUi}).",
                style = MaterialTheme.typography.bodySmall
            )
            Text(text = "Parity: ${report.parityToken}", style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
fun AcousticCentDeviationMathCard(
    onPlayFrequencies: (List<Double>, Boolean) -> Unit
) {
    var baseHz by remember { mutableDoubleStateOf(440.0) }
    val calc = remember(baseHz) { AcousticCentDeviationMathEngine.computePureFifthCents(baseHz) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Acoustic Cent-Deviation & Pure-Ratio Lab (1200 log2)",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(selected = baseHz == 440.0, onClick = { baseHz = 440.0 }, label = { Text("A4 (440 Hz)") })
                FilterChip(selected = baseHz == 261.63, onClick = { baseHz = 261.63 }, label = { Text("C4 (261.6 Hz)") })
            }
            Text(
                text = "Pure 3:2 Fifth (${calc.targetHz.toInt()} Hz): ${"%.2f".format(calc.cents)} c (+${"%.2f".format(calc.deviationFrom12TetCents)} c vs 12-TET).",
                style = MaterialTheme.typography.bodySmall
            )
            Button(onClick = { onPlayFrequencies(listOf(calc.baseHz, calc.targetHz), true) }) {
                Text("Audition Pure 3:2 Fifth")
            }
            Text(text = "Parity: ${calc.parityToken}", style = MaterialTheme.typography.labelSmall)
        }
    }
}
