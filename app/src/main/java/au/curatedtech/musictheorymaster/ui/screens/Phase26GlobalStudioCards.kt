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
import au.curatedtech.musictheorymaster.model.AcousticSemitoneCentsEngine
import au.curatedtech.musictheorymaster.model.AudioDcOffsetPrecheckEngine
import au.curatedtech.musictheorymaster.model.AugDimTriadLabEngine
import au.curatedtech.musictheorymaster.model.BlogTimeFreshnessVerifierEngine
import au.curatedtech.musictheorymaster.model.DottedQuarterPulseEngine
import au.curatedtech.musictheorymaster.model.FreeTierRepertoireBalanceEngine
import au.curatedtech.musictheorymaster.model.PrintableOrnamentDeckEngine
import au.curatedtech.musictheorymaster.model.SingleTapAltGuardEngine

@Composable
fun DottedQuarterPulseCard(
    onPlayPattern: (List<List<Int>>, Int) -> Unit
) {
    var useTwelveEight by remember { mutableStateOf(false) }
    val spec = if (useTwelveEight) DottedQuarterPulseEngine.twelveEight else DottedQuarterPulseEngine.nineEight

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Dotted-Quarter Compound Pulse Trainer (9/8 & 12/8)",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(selected = !useTwelveEight, onClick = { useTwelveEight = false }, label = { Text("9/8 (3 beats)") })
                FilterChip(selected = useTwelveEight, onClick = { useTwelveEight = true }, label = { Text("12/8 (4 beats)") })
            }
            Text(
                text = "Meter ${spec.meterLabel} • ${spec.dottedQuarterBeats} dotted-quarter beats (${spec.grouping}) (Zero-Mic).",
                style = MaterialTheme.typography.bodySmall
            )
            Button(onClick = {
                val pattern = (0 until spec.dottedQuarterBeats * 3).map { i ->
                    listOf(if (i % 3 == 0) 72 else 60)
                }
                onPlayPattern(pattern, 170)
            }) {
                Text("Hear ${spec.meterLabel} Pulse")
            }
            Text(text = "Parity: ${DottedQuarterPulseEngine.canonicalSummaryToken()}", style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
fun AudioDcOffsetPrecheckCard() {
    val res = remember { AudioDcOffsetPrecheckEngine.evaluateMaster() }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Audio Sample-Peak & DC-Offset Precheck",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "DC Offset: ${res.dcOffset} • True Peak: ${res.truePeakDbtp} dBTP • ${res.sampleRateKhz} kHz (Kids-safe).",
                style = MaterialTheme.typography.bodySmall
            )
            Text(text = "Parity: ${AudioDcOffsetPrecheckEngine.canonicalSummaryToken()}", style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
fun AugDimTriadLabCard(
    onPlayCadence: (List<List<Int>>) -> Unit
) {
    val ref = AugDimTriadLabEngine.reference

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Augmented & Diminished Triad Lab",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "C Aug (4+4): ${ref.augNotes.joinToString("-")} • C Dim (3+3): ${ref.dimNotes.joinToString("-")}.",
                style = MaterialTheme.typography.bodySmall
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = { onPlayCadence(listOf(listOf(60, 64, 68))) }) { Text("Hear C Aug") }
                Button(onClick = { onPlayCadence(listOf(listOf(60, 63, 66))) }) { Text("Hear C Dim") }
            }
            Text(text = "Parity: ${AugDimTriadLabEngine.canonicalSummaryToken()}", style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
fun BlogTimeFreshnessVerifierCard() {
    val audit = remember { BlogTimeFreshnessVerifierEngine.auditHtml() }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Blog Time-Element & Date-Freshness Verifier",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "ISO-8601 <time>: ${audit.hasIsoTimeTag} • Single APA 7 Note: ${audit.singleApa7Note}",
                style = MaterialTheme.typography.bodySmall
            )
            Text(text = "Parity: ${BlogTimeFreshnessVerifierEngine.canonicalSummaryToken()}", style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
fun FreeTierRepertoireBalanceCard() {
    val check = remember { FreeTierRepertoireBalanceEngine.verifyBalance() }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Free-Tier Repertoire-Balance Verifier",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Tech ${check.techPct}% • Theory ${check.theoryPct}% • Pieces ${check.piecesPct}% • ${check.piiHits} PII (AU APP 1.7–1.9).",
                style = MaterialTheme.typography.bodySmall
            )
            Text(text = "Parity: ${FreeTierRepertoireBalanceEngine.canonicalSummaryToken()}", style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
fun PrintableOrnamentDeckCard() {
    val deck = remember { PrintableOrnamentDeckEngine.buildA4Deck() }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Printable A4 Articulation & Ornament Reference Deck",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "${deck.cardCount} ink-saving A4 cards • RFC-6962 Leaf: ${deck.rfc6962LeafHex.take(16)}...",
                style = MaterialTheme.typography.bodySmall
            )
            Text(text = "Parity: ${PrintableOrnamentDeckEngine.canonicalSummaryToken()}", style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
fun SingleTapAltGuardCard() {
    val audit = remember { SingleTapAltGuardEngine.auditGestures() }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Pointer-Gesture & Single-Tap Alternative Guard",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "WCAG 2.2 SC 2.5.1 • Single-tap alt: ${audit.singleTapSupported} • Pinch-only locks: ${audit.pinchOnlyLocks} • Neutral UI.",
                style = MaterialTheme.typography.bodySmall
            )
            Text(text = "Parity: ${SingleTapAltGuardEngine.canonicalSummaryToken()}", style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
fun AcousticSemitoneCentsCard(
    onPlayFrequencies: (List<Double>, Boolean) -> Unit
) {
    val m2 = AcousticSemitoneCentsEngine.centsForSemitones(1)
    val m3 = AcousticSemitoneCentsEngine.centsForSemitones(4)
    val p5 = AcousticSemitoneCentsEngine.centsForSemitones(7)
    val p8 = AcousticSemitoneCentsEngine.centsForSemitones(12)

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Acoustic 12-TET Semitone-Cents Lab",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "m2: ${m2}c • M3: ${m3}c • P5: ${p5}c • P8: ${p8}c (Zero-Mic).",
                style = MaterialTheme.typography.bodySmall
            )
            Button(onClick = { onPlayFrequencies(listOf(440.0, 659.25), false) }) {
                Text("Audition 700c Fifth")
            }
            Text(text = "Parity: ${AcousticSemitoneCentsEngine.canonicalSummaryToken()}", style = MaterialTheme.typography.labelSmall)
        }
    }
}
