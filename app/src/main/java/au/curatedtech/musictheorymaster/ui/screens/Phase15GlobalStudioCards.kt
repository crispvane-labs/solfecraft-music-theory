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
import au.curatedtech.musictheorymaster.model.AcousticDecibelDistanceEngine
import au.curatedtech.musictheorymaster.model.BlogBreadcrumbCanonicalVerifierEngine
import au.curatedtech.musictheorymaster.model.CompoundMeterGroupingEngine
import au.curatedtech.musictheorymaster.model.EndScreenSafeZoneGuardEngine
import au.curatedtech.musictheorymaster.model.FreeTierGentleGoalVerifierEngine
import au.curatedtech.musictheorymaster.model.PointerCancellationUndoGuardEngine
import au.curatedtech.musictheorymaster.model.PrintableOstinatoCardsEngine
import au.curatedtech.musictheorymaster.model.SecondaryDominantBuilderEngine

@Composable
fun CompoundMeterGroupingCard(
    onPlayMeter: (List<List<Int>>, Int) -> Unit
) {
    val cmp = remember { CompoundMeterGroupingEngine.buildSixEightVsThreeFour() }
    var useCompound by remember { mutableStateOf(true) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Compound Meter Grouping Trainer (6/8 vs 3/4)",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(selected = useCompound, onClick = { useCompound = true }, label = { Text("6/8 (3+3)") })
                FilterChip(selected = !useCompound, onClick = { useCompound = false }, label = { Text("3/4 (2+2+2)") })
            }
            Text(
                text = if (useCompound) cmp.compoundLabel else cmp.simpleLabel,
                style = MaterialTheme.typography.bodySmall
            )
            Button(onClick = {
                val notes = if (useCompound) cmp.compoundAccents else cmp.simpleAccents
                onPlayMeter(notes.map { listOf(it) }, 240)
            }) {
                Text("Hear Meter Grouping")
            }
            Text(text = "Parity: ${cmp.parityToken}", style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
fun EndScreenSafeZoneGuardCard() {
    val report = remember { EndScreenSafeZoneGuardEngine.evaluateOutro(1920, 1080, 20, 0, true) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "16:9 End-Screen Safe-Zone & Clean-Outro Guard",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "${report.widthPx}x${report.heightPx} • ${report.safeOutroSec}s clean outro • ${report.clickbaitCount} clickbait prompts (Kids-safe).",
                style = MaterialTheme.typography.bodySmall
            )
            Text(text = "Parity: ${report.parityToken}", style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
fun SecondaryDominantBuilderCard(
    onPlayCadence: (List<List<Int>>) -> Unit
) {
    val report = remember { SecondaryDominantBuilderEngine.buildCMajorTargets() }
    var selectedIdx by remember { mutableIntStateOf(0) }
    val active = report.pairs[selectedIdx]

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Secondary-Dominant Tonicization Builder (Offline)",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                report.pairs.forEachIndexed { idx, pair ->
                    FilterChip(
                        selected = selectedIdx == idx,
                        onClick = { selectedIdx = idx },
                        label = { Text(pair.roman) }
                    )
                }
            }
            Text(text = "${active.chordPairLabel} — ${active.leadingToneNote}", style = MaterialTheme.typography.bodySmall)
            Button(onClick = { onPlayCadence(listOf(active.dominantMidi, active.targetMidi)) }) {
                Text("Play ${active.chordPairLabel}")
            }
            Text(text = "Parity: ${report.parityToken}", style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
fun BlogBreadcrumbCanonicalVerifierCard() {
    val report = remember { BlogBreadcrumbCanonicalVerifierEngine.auditBreadcrumb() }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Blog Breadcrumb & Canonical-Link Verifier",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "${report.levelCount}-level WCAG 2.4.8 breadcrumb • clean canonical URL • single APA 7 Note.",
                style = MaterialTheme.typography.bodySmall
            )
            Text(text = "Parity: ${report.parityToken}", style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
fun FreeTierGentleGoalVerifierCard() {
    var testPaidBlock by remember { mutableStateOf(false) }
    val report = remember(testPaidBlock) {
        FreeTierGentleGoalVerifierEngine.verifyGoalPolicy(paidModelRequested = testPaidBlock)
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Gentle-Goal & Zero-Dark-Pattern Verifier",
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
fun PrintableOstinatoCardsCard() {
    val sheet = remember { PrintableOstinatoCardsEngine.buildOstinatoSheet() }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Printable A4 Rhythm Ostinato Cards (RFC-6962 SVG)",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "${sheet.cards.size} ink-saving A4 family clap cards sealed with SHA-256 Merkle root ${sheet.merkleRootHex.take(12)}...",
                style = MaterialTheme.typography.bodySmall
            )
            Text(text = "Parity: ${sheet.parityToken}", style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
fun PointerCancellationUndoGuardCard() {
    val report = remember { PointerCancellationUndoGuardEngine.evaluateInteractionPolicy(true, true, true) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Pointer-Cancellation & Accidental-Tap Undo Guard",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "WCAG 2.2 SC 2.5.2 up-event trigger • explicit undo path • neutral cross-store UI.",
                style = MaterialTheme.typography.bodySmall
            )
            Text(text = "Parity: ${report.parityToken}", style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
fun AcousticDecibelDistanceCard(
    onPlayFrequencies: (List<Double>, Boolean) -> Unit
) {
    val calc = remember { AcousticDecibelDistanceEngine.computeInverseSquareDrop(80, 75) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Acoustic Decibel & Inverse-Square Distance Lab (Zero-Mic)",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "1 m: ${calc.refSplDbAt1m} dB -> 2 m: ${calc.splAt2mDb} dB -> 4 m: ${calc.splAt4mDb} dB (WHO child-safe limit <= ${calc.whoSafeLimitDb} dBA).",
                style = MaterialTheme.typography.bodySmall
            )
            OutlinedButton(onClick = { onPlayFrequencies(listOf(440.0), true) }) {
                Text("Play Safe Reference Tone")
            }
            Text(text = "Parity: ${calc.parityToken}", style = MaterialTheme.typography.labelSmall)
        }
    }
}
