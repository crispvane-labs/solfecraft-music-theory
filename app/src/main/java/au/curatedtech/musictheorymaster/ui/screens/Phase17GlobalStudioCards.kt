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
import au.curatedtech.musictheorymaster.model.AcousticWavelengthMathEngine
import au.curatedtech.musictheorymaster.model.BlogSemanticTableVerifierEngine
import au.curatedtech.musictheorymaster.model.CadenceTypeLabEngine
import au.curatedtech.musictheorymaster.model.CaptionContrastMarginEngine
import au.curatedtech.musictheorymaster.model.FreeTierPracticeNoteSafeEngine
import au.curatedtech.musictheorymaster.model.HemiolaCrossRhythmEngine
import au.curatedtech.musictheorymaster.model.PrintableSolfegeLadderEngine
import au.curatedtech.musictheorymaster.model.TargetSizeSpacingGuardEngine

@Composable
fun HemiolaCrossRhythmCard(
    onPlayPattern: (List<List<Int>>, Int) -> Unit
) {
    val pat = remember { HemiolaCrossRhythmEngine.buildThreeAgainstTwoHemiola() }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Hemiola & 3:2 Cross-Rhythm Trainer (Offline)",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "${pat.groupingLabel} (${pat.eighthNoteCount} eighths / ${pat.barSpan} bars).",
                style = MaterialTheme.typography.bodySmall
            )
            Button(onClick = { onPlayPattern(pat.previewMidi.map { listOf(it) }, 240) }) {
                Text("Hear 3:2 Hemiola")
            }
            Text(text = "Parity: ${pat.parityToken}", style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
fun CaptionContrastMarginCard() {
    val report = remember { CaptionContrastMarginEngine.evaluateCaptionStyle(4.5, 5, 2, true) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Caption Contrast & Safe-Margin Verifier",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "${report.contrastRatio}:1 contrast • ${report.safeMarginPct}% safe margin • <= ${report.maxLines} lines (Kids-safe).",
                style = MaterialTheme.typography.bodySmall
            )
            Text(text = "Parity: ${report.parityToken}", style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
fun CadenceTypeLabCard(
    onPlayCadence: (List<List<Int>>) -> Unit
) {
    val report = remember { CadenceTypeLabEngine.buildCMajorCadenceLab() }
    var selectedIdx by remember { mutableIntStateOf(0) }
    val active = report.cadences[selectedIdx]

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Cadence-Type & Phrase-Ending Lab (${report.keyName})",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                report.cadences.forEachIndexed { idx, c ->
                    FilterChip(
                        selected = selectedIdx == idx,
                        onClick = { selectedIdx = idx },
                        label = { Text(c.code) }
                    )
                }
            }
            Text(text = "${active.name} (${active.romanLabel}) — ${active.voiceLeadingHint}", style = MaterialTheme.typography.bodySmall)
            Button(onClick = { onPlayCadence(listOf(active.firstChordMidi, active.secondChordMidi)) }) {
                Text("Hear ${active.code} (${active.romanLabel})")
            }
            Text(text = "Parity: ${report.parityToken}", style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
fun BlogSemanticTableVerifierCard() {
    val report = remember { BlogSemanticTableVerifierEngine.buildAndAuditTable() }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Semantic Table & Responsive-Scroll Verifier",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Scope & caption (${report.hasScopeAndCaption}) • Horizontal scroll (${report.hasResponsiveScroll}) • Single APA 7 Note.",
                style = MaterialTheme.typography.bodySmall
            )
            Text(text = "Parity: ${report.parityToken}", style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
fun FreeTierPracticeNoteSafeCard() {
    val report = remember { FreeTierPracticeNoteSafeEngine.verifyPracticeNote() }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Free-Tier Zero-PII Practice-Note Scrubber",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "PII scrubbed: ${report.redactedPiiCount} • Local paths: ${report.pathHits} • Free-tier only.",
                style = MaterialTheme.typography.bodySmall
            )
            Text(text = report.admNotice, style = MaterialTheme.typography.bodySmall)
            Text(text = "Parity: ${report.parityToken}", style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
fun PrintableSolfegeLadderCard() {
    val sheet = remember { PrintableSolfegeLadderEngine.buildLadderSheet() }
    var showRoot by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Printable A4 Scale-Degree & Solfege Ladder Strips (SVG)",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "${sheet.strips.size} ink-saving A4 ladder strips (Do-Do', degrees 1-8, 3^4 & 7^8) sealed offline with RFC-6962 SHA-256.",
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
fun TargetSizeSpacingGuardCard() {
    val report = remember { TargetSizeSpacingGuardEngine.evaluateTargets(48, 8, true) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Target-Size Minimum & Spacing Guard (WCAG 2.2 2.5.8)",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Min target: ${report.minTargetDp}dp • Min gap: ${report.minGapDp}dp • Neutral store UI (${report.neutralStoreUi}).",
                style = MaterialTheme.typography.bodySmall
            )
            Text(text = "Parity: ${report.parityToken}", style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
fun AcousticWavelengthMathCard(
    onPlayFrequencies: (List<Double>, Boolean) -> Unit
) {
    var baseHz by remember { mutableDoubleStateOf(440.0) }
    val calc = remember(baseHz) {
        AcousticWavelengthMathEngine.computeWavelength(baseHz, if (baseHz == 440.0) "A" else "C", 343.0)
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Acoustic Wavelength & Speed-of-Sound Lab (λ = v / f)",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(selected = baseHz == 440.0, onClick = { baseHz = 440.0 }, label = { Text("A4 (440 Hz)") })
                FilterChip(selected = baseHz == 261.63, onClick = { baseHz = 261.63 }, label = { Text("C4 (261.6 Hz)") })
            }
            Text(
                text = "At ${calc.speedOfSoundMs.toInt()} m/s (20 °C): λ = ${"%.2f".format(calc.wavelengthMeters)} m.",
                style = MaterialTheme.typography.bodySmall
            )
            Button(onClick = { onPlayFrequencies(listOf(calc.frequencyHz), false) }) {
                Text("Audition Tone")
            }
            Text(text = "Parity: ${calc.parityToken}", style = MaterialTheme.typography.labelSmall)
        }
    }
}
