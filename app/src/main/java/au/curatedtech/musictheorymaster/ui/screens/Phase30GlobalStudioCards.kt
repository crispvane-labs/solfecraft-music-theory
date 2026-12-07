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
import au.curatedtech.musictheorymaster.model.BlogLangPartVerifierEngine
import au.curatedtech.musictheorymaster.model.DottedEighthLabEngine
import au.curatedtech.musictheorymaster.model.FifthBeatRateEngine
import au.curatedtech.musictheorymaster.model.FreeTierModeDrillEngine
import au.curatedtech.musictheorymaster.model.HeadroomClipGuardEngine
import au.curatedtech.musictheorymaster.model.PrintableChordQualDeckEngine
import au.curatedtech.musictheorymaster.model.TextSpacingGuardEngine
import au.curatedtech.musictheorymaster.model.TritoneSubLabEngine

@Composable
fun DottedEighthLabCard(
    onPlayPattern: (List<List<Int>>, Int) -> Unit
) {
    var useGalop by remember { mutableStateOf(true) }
    val ref = DottedEighthLabEngine.reference

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Dotted-Eighth & Sixteenth Galop Rhythm Lab",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(selected = useGalop, onClick = { useGalop = true }, label = { Text("3:1 Galop (375/125ms)") })
                FilterChip(selected = !useGalop, onClick = { useGalop = false }, label = { Text("2:2 Even (250/250ms)") })
            }
            Text(
                text = "At ${ref.bpm} BPM: dotted eighth ${ref.dottedEighthMs} ms + sixteenth ${ref.sixteenthMs} ms (Zero-Mic).",
                style = MaterialTheme.typography.bodySmall
            )
            Button(onClick = {
                val pattern = if (useGalop) listOf(listOf(72), listOf(60), listOf(60), listOf(67)) else listOf(listOf(72), listOf(67))
                onPlayPattern(pattern, if (useGalop) ref.sixteenthMs else 250)
            }) {
                Text(if (useGalop) "Hear 3:1 Galop" else "Hear Even Eighths")
            }
            Text(text = "Parity: ${DottedEighthLabEngine.canonicalSummaryToken()}", style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
fun HeadroomClipGuardCard() {
    val audit = remember { HeadroomClipGuardEngine.evaluateExport() }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Peak-Headroom & Clip-Free Export Guard",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "True Peak: ${audit.truePeakDbtp} dBTP • Clips: ${audit.clippedSamples} • Integrated: ${audit.integratedLufs} LUFS (Kids-safe).",
                style = MaterialTheme.typography.bodySmall
            )
            Text(text = "Parity: ${HeadroomClipGuardEngine.canonicalSummaryToken()}", style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
fun TritoneSubLabCard(
    onPlayCadence: (List<List<Int>>) -> Unit
) {
    val ref = TritoneSubLabEngine.reference

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Tritone Substitution (bII7 for V7) Jazz Lab",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "${ref.dominantChord} & ${ref.substituteChord} share guide tones ${ref.sharedGuideTones.joinToString(" & ")} (${ref.tritoneSemitones}-semitone tritone).",
                style = MaterialTheme.typography.bodySmall
            )
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Button(onClick = { onPlayCadence(listOf(listOf(55, 59, 62, 65), listOf(60, 64, 67, 71))) }) { Text("G7 -> Cmaj7") }
                Button(onClick = { onPlayCadence(listOf(listOf(61, 65, 68, 71), listOf(60, 64, 67, 71))) }) { Text("Db7 -> Cmaj7") }
            }
            Text(text = "Parity: ${TritoneSubLabEngine.canonicalSummaryToken()}", style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
fun BlogLangPartVerifierCard() {
    val audit = remember { BlogLangPartVerifierEngine.auditParts() }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Blog Language-of-Parts (lang) Verifier",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "WCAG 2.2 SC 3.1.2 • Tagged foreign terms (it/de): ${audit.hasTaggedForeignTerms} • APA 7 Note: ${audit.apa7NoteCount} • AdSense-safe.",
                style = MaterialTheme.typography.bodySmall
            )
            Text(text = "Parity: ${BlogLangPartVerifierEngine.canonicalSummaryToken()}", style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
fun FreeTierModeDrillCard() {
    val pack = remember { FreeTierModeDrillEngine.verifyDrill() }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Free-Tier Mode Ear-Training Drill Pack",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Schema ${pack.schemaId} • Modes: ${pack.modes.joinToString(", ")} • ${pack.piiHits} PII (Free-Only).",
                style = MaterialTheme.typography.bodySmall
            )
            Text(text = "Parity: ${FreeTierModeDrillEngine.canonicalSummaryToken()}", style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
fun PrintableChordQualDeckCard() {
    val deck = remember { PrintableChordQualDeckEngine.buildA4Deck() }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Printable A4 Chord-Quality Flashcard Deck",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "${deck.cardCount} ink-saving A4 chord-quality cards • RFC-6962 Leaf: ${deck.rfc6962LeafHex.take(16)}...",
                style = MaterialTheme.typography.bodySmall
            )
            Text(text = "Parity: ${PrintableChordQualDeckEngine.canonicalSummaryToken()}", style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
fun TextSpacingGuardCard() {
    val audit = remember { TextSpacingGuardEngine.auditSpacing() }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Text-Spacing Override Resilience Guard",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "WCAG 2.2 SC 1.4.12 • Line-height ${audit.lineHeightMultiplier}x • Clipped: ${audit.clippedElementCount} • Neutral UI.",
                style = MaterialTheme.typography.bodySmall
            )
            Text(text = "Parity: ${TextSpacingGuardEngine.canonicalSummaryToken()}", style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
fun FifthBeatRateCard(
    onPlayFrequencies: (List<Double>, Boolean) -> Unit
) {
    val fC4 = FifthBeatRateEngine.freqHz(60)
    val fGTet = FifthBeatRateEngine.freqHz(67)
    val fGJust = FifthBeatRateEngine.justFifthHz(60)

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Just vs. 12-TET Perfect-Fifth Beat-Rate Lab",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "12-TET G4: 392.00 Hz (-2c, 0.89 Hz beat) vs. Just 3:2 G4: 392.44 Hz (0.00 Hz pure, Zero-Mic).",
                style = MaterialTheme.typography.bodySmall
            )
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Button(onClick = { onPlayFrequencies(listOf(fC4, fGTet), false) }) { Text("12-TET P5") }
                Button(onClick = { onPlayFrequencies(listOf(fC4, fGJust), false) }) { Text("Just 3:2 P5") }
            }
            Text(text = "Parity: ${FifthBeatRateEngine.canonicalSummaryToken()}", style = MaterialTheme.typography.labelSmall)
        }
    }
}
