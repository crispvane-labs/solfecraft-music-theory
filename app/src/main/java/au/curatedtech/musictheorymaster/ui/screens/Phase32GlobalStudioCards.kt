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
import au.curatedtech.musictheorymaster.model.BlogDetailsVerifierEngine
import au.curatedtech.musictheorymaster.model.FocusAppearGuardEngine
import au.curatedtech.musictheorymaster.model.FourthBeatRateEngine
import au.curatedtech.musictheorymaster.model.FreeTierIntQualDrillEngine
import au.curatedtech.musictheorymaster.model.IrrationalTupletEngine
import au.curatedtech.musictheorymaster.model.PrintableArticDeckEngine
import au.curatedtech.musictheorymaster.model.QuartalQuintalLabEngine
import au.curatedtech.musictheorymaster.model.StereoBalanceGuardEngine

@Composable
fun IrrationalTupletCard(
    onPlayPattern: (List<List<Int>>, Int) -> Unit
) {
    var useQuintuplet by remember { mutableStateOf(true) }
    val ref = IrrationalTupletEngine.reference

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Quintuplet (5:4) & Sixteenth Subdivision Lab",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(selected = useQuintuplet, onClick = { useQuintuplet = true }, label = { Text("5:4 Quintuplet (100ms)") })
                FilterChip(selected = !useQuintuplet, onClick = { useQuintuplet = false }, label = { Text("4:4 Sixteenths (125ms)") })
            }
            Text(
                text = "At ${ref.bpm} BPM: 5:4 = ${ref.quintupletStepMs} ms/slot vs. 4:4 = ${ref.sixteenthStepMs} ms/slot (Zero-Mic).",
                style = MaterialTheme.typography.bodySmall
            )
            Button(onClick = {
                val pattern = if (useQuintuplet) {
                    listOf(listOf(72), listOf(64), listOf(64), listOf(64), listOf(64))
                } else {
                    listOf(listOf(72), listOf(64), listOf(64), listOf(64))
                }
                onPlayPattern(pattern, if (useQuintuplet) ref.quintupletStepMs else ref.sixteenthStepMs)
            }) {
                Text(if (useQuintuplet) "Hear 5:4 Quintuplet" else "Hear 4:4 Sixteenths")
            }
            Text(text = "Parity: ${IrrationalTupletEngine.canonicalSummaryToken()}", style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
fun StereoBalanceGuardCard() {
    val audit = remember { StereoBalanceGuardEngine.evaluateStereo() }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Stereo-Phase & L/R Balance Pre-Export Guard",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Balance: ${audit.balanceOffsetDb} dB • Correlation: +${audit.stereoCorrelation} • ${audit.integratedLufs} LUFS (Kids-safe).",
                style = MaterialTheme.typography.bodySmall
            )
            Text(text = "Parity: ${StereoBalanceGuardEngine.canonicalSummaryToken()}", style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
fun QuartalQuintalLabCard(
    onPlayCadence: (List<List<Int>>) -> Unit
) {
    val ref = QuartalQuintalLabEngine.reference

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Quartal & Quintal Modern-Harmony Voicing Lab",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Quartal (4ths): ${ref.quartalNotes.joinToString("-")} • Quintal (5ths): ${ref.quintalNotes.joinToString("-")}.",
                style = MaterialTheme.typography.bodySmall
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = { onPlayCadence(listOf(listOf(60, 65, 70))) }) { Text("Hear Quartal") }
                Button(onClick = { onPlayCadence(listOf(listOf(60, 67, 74))) }) { Text("Hear Quintal") }
            }
            Text(text = "Parity: ${QuartalQuintalLabEngine.canonicalSummaryToken()}", style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
fun BlogDetailsVerifierCard() {
    val audit = remember { BlogDetailsVerifierEngine.auditDisclosure() }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Blog Native <details>/<summary> Verifier",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "WCAG 2.2 SC 4.1.2 • Native disclosure: ${audit.usesNativeDetailsSummary} • Image APA 7 Note: ${audit.apa7NoteCount} • AdSense-safe.",
                style = MaterialTheme.typography.bodySmall
            )
            Text(text = "Parity: ${BlogDetailsVerifierEngine.canonicalSummaryToken()}", style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
fun FreeTierIntQualDrillCard() {
    val pack = remember { FreeTierIntQualDrillEngine.verifyDrill() }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Free-Tier Interval-Quality Ear-Training Drill",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Schema ${pack.schemaId} • Intervals: ${pack.intervals.joinToString(", ")} • ${pack.piiHits} PII (Free-Only).",
                style = MaterialTheme.typography.bodySmall
            )
            Text(text = "Parity: ${FreeTierIntQualDrillEngine.canonicalSummaryToken()}", style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
fun PrintableArticDeckCard() {
    val deck = remember { PrintableArticDeckEngine.buildA4Deck() }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Printable A4 Articulation & Expression Deck",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "${deck.cardCount} ink-saving A4 articulation cards • RFC-6962 Leaf: ${deck.rfc6962LeafHex.take(16)}...",
                style = MaterialTheme.typography.bodySmall
            )
            Text(text = "Parity: ${PrintableArticDeckEngine.canonicalSummaryToken()}", style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
fun FocusAppearGuardCard() {
    val audit = remember { FocusAppearGuardEngine.auditFocusAppearance() }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Focus-Appearance Contrast & Perimeter Guard",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "WCAG 2.2 SC 2.4.13 • Perimeter: ${audit.perimeterDp}dp • Contrast: ${audit.contrastRatio}:1 • Neutral UI.",
                style = MaterialTheme.typography.bodySmall
            )
            Text(text = "Parity: ${FocusAppearGuardEngine.canonicalSummaryToken()}", style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
fun FourthBeatRateCard(
    onPlayFrequencies: (List<Double>, Boolean) -> Unit
) {
    val fC4 = FourthBeatRateEngine.freqHz(60)
    val fFTet = FourthBeatRateEngine.freqHz(65)
    val fFJust = FourthBeatRateEngine.justPerfectFourthHz(60)

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Just vs. 12-TET Perfect-Fourth Beat-Rate Lab",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "12-TET F4: 349.23 Hz (+2c, 1.18 Hz beat) vs. Just 4:3 F4: 348.83 Hz (0.00 Hz pure, Zero-Mic).",
                style = MaterialTheme.typography.bodySmall
            )
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Button(onClick = { onPlayFrequencies(listOf(fC4, fFTet), false) }) { Text("12-TET P4") }
                Button(onClick = { onPlayFrequencies(listOf(fC4, fFJust), false) }) { Text("Just 4:3 P4") }
            }
            Text(text = "Parity: ${FourthBeatRateEngine.canonicalSummaryToken()}", style = MaterialTheme.typography.labelSmall)
        }
    }
}
