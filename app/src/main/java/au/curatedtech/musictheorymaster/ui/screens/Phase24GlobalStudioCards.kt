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
import au.curatedtech.musictheorymaster.model.AcousticSubdivisionMsEngine
import au.curatedtech.musictheorymaster.model.BlogFigureLazyVerifierEngine
import au.curatedtech.musictheorymaster.model.EndCardFadePrecheckEngine
import au.curatedtech.musictheorymaster.model.FreeTierEarIntervalSetEngine
import au.curatedtech.musictheorymaster.model.PageTitleHeadingGuardEngine
import au.curatedtech.musictheorymaster.model.PentatonicBluesLabEngine
import au.curatedtech.musictheorymaster.model.PolyrhythmGridTrainerEngine
import au.curatedtech.musictheorymaster.model.PrintableRhythmRestDeckEngine

@Composable
fun PolyrhythmGridTrainerCard(
    onPlayPattern: (List<List<Int>>, Int) -> Unit
) {
    var useFourThree by remember { mutableStateOf(false) }
    val spec = if (useFourThree) PolyrhythmGridTrainerEngine.fourAgainstThree else PolyrhythmGridTrainerEngine.threeAgainstTwo

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Polyrhythm Pulse-Grid Trainer (3:2 & 4:3)",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(selected = !useFourThree, onClick = { useFourThree = false }, label = { Text("3:2 (LCM 6)") })
                FilterChip(selected = useFourThree, onClick = { useFourThree = true }, label = { Text("4:3 (LCM 12)") })
            }
            Text(
                text = "Ratio ${spec.ratioLabel} • LCM ${spec.lcmSteps} steps • Upper: ${spec.upperHits.joinToString(",")} (Zero-Mic).",
                style = MaterialTheme.typography.bodySmall
            )
            Button(onClick = {
                val pattern = (0 until spec.lcmSteps).map { step ->
                    val notes = mutableListOf<Int>()
                    if (step in spec.upperHits) notes.add(72)
                    if (step in spec.lowerHits) notes.add(60)
                    if (notes.isEmpty()) listOf(48) else notes
                }
                onPlayPattern(pattern, 160)
            }) {
                Text("Hear ${spec.ratioLabel} Grid")
            }
            Text(text = "Parity: ${PolyrhythmGridTrainerEngine.canonicalSummaryToken()}", style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
fun EndCardFadePrecheckCard() {
    val res = remember { EndCardFadePrecheckEngine.evaluateEndCard() }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "End-Card Safe-Margin & Audio-Fade Precheck",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "${res.fadeOutSec}s fade-out • ${res.loudnessJumps} loudness jumps • ${res.aspectRatio} safe (Kids-safe).",
                style = MaterialTheme.typography.bodySmall
            )
            Text(text = "Parity: ${EndCardFadePrecheckEngine.canonicalSummaryToken()}", style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
fun PentatonicBluesLabCard(
    onPlayCadence: (List<List<Int>>) -> Unit
) {
    val ref = PentatonicBluesLabEngine.reference

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Pentatonic & Blues-Scale Comparison Lab",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "C Maj Pent: ${ref.cMajorPentatonic.joinToString("-")} • A Min Blues: ${ref.aMinorBlues.joinToString("-")} (b5: ${ref.blueNote}).",
                style = MaterialTheme.typography.bodySmall
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = { onPlayCadence(listOf(listOf(60, 62, 64, 67, 69))) }) { Text("Hear C Pent") }
                Button(onClick = { onPlayCadence(listOf(listOf(57, 60, 62, 63, 64, 67))) }) { Text("Hear A Blues") }
            }
            Text(text = "Parity: ${PentatonicBluesLabEngine.canonicalSummaryToken()}", style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
fun BlogFigureLazyVerifierCard() {
    val audit = remember { BlogFigureLazyVerifierEngine.auditHtml() }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Blog Figure-Caption & Lazy-Load Verifier",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "<figure>: ${audit.hasFigureTags} • Lazy + Dims: ${audit.hasLazyAndDims} • Single APA 7 Note: ${audit.singleApa7Note}",
                style = MaterialTheme.typography.bodySmall
            )
            Text(text = "Parity: ${BlogFigureLazyVerifierEngine.canonicalSummaryToken()}", style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
fun FreeTierEarIntervalSetCard() {
    val check = remember { FreeTierEarIntervalSetEngine.verifySet() }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Free-Tier Ear-Training Interval-Set Verifier",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Starter set: ${check.intervals.joinToString(", ")} • ${check.piiHits} PII (AU APP 1.7–1.9).",
                style = MaterialTheme.typography.bodySmall
            )
            Text(text = "Parity: ${FreeTierEarIntervalSetEngine.canonicalSummaryToken()}", style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
fun PrintableRhythmRestDeckCard() {
    val deck = remember { PrintableRhythmRestDeckEngine.buildA4Deck() }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Printable A4 Rhythm-Value & Rest Reference Deck",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "${deck.cardCount} ink-saving A4 cards • RFC-6962 Leaf: ${deck.rfc6962LeafHex.take(16)}...",
                style = MaterialTheme.typography.bodySmall
            )
            Text(text = "Parity: ${PrintableRhythmRestDeckEngine.canonicalSummaryToken()}", style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
fun PageTitleHeadingGuardCard() {
    val audit = remember { PageTitleHeadingGuardEngine.auditScreens() }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Page-Title & Section-Heading Focus Guard",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "WCAG 2.2 SC 2.4.2 • Unique titles: ${audit.uniqueTitles} • Empty headings: ${audit.emptyHeadings} • Neutral UI.",
                style = MaterialTheme.typography.bodySmall
            )
            Text(text = "Parity: ${PageTitleHeadingGuardEngine.canonicalSummaryToken()}", style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
fun AcousticSubdivisionMsCard(
    onPlayFrequencies: (List<Double>, Boolean) -> Unit
) {
    val q = AcousticSubdivisionMsEngine.subdivisionMs(120, 1)
    val e = AcousticSubdivisionMsEngine.subdivisionMs(120, 2)
    val s = AcousticSubdivisionMsEngine.subdivisionMs(120, 4)

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Acoustic Beat-Subdivision Millisecond Lab (120 BPM)",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Quarter: $q ms • Eighth: $e ms • Sixteenth: $s ms (Zero-Mic).",
                style = MaterialTheme.typography.bodySmall
            )
            Button(onClick = { onPlayFrequencies(listOf(440.0), false) }) {
                Text("Audition 120 BPM Reference")
            }
            Text(text = "Parity: ${AcousticSubdivisionMsEngine.canonicalSummaryToken()}", style = MaterialTheme.typography.labelSmall)
        }
    }
}
