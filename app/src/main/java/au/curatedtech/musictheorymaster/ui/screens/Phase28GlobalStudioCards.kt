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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import au.curatedtech.musictheorymaster.model.BlogLandmarkVerifierEngine
import au.curatedtech.musictheorymaster.model.DialogLufsGuardEngine
import au.curatedtech.musictheorymaster.model.FreeTierCadenceDrillEngine
import au.curatedtech.musictheorymaster.model.PrintableInvDeckEngine
import au.curatedtech.musictheorymaster.model.SemitoneFreqTableEngine
import au.curatedtech.musictheorymaster.model.SixthChordLabEngine
import au.curatedtech.musictheorymaster.model.TimingPauseGuardEngine
import au.curatedtech.musictheorymaster.model.TripletFeelEngine

@Composable
fun TripletFeelCard(
    onPlayPattern: (List<List<Int>>, Int) -> Unit
) {
    var modeIdx by remember { mutableIntStateOf(0) }
    val profile = when (modeIdx) {
        1 -> TripletFeelEngine.triplet
        2 -> TripletFeelEngine.shuffle
        else -> TripletFeelEngine.straight
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Triplet & Tuplet Feel Subdivider",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                FilterChip(selected = modeIdx == 0, onClick = { modeIdx = 0 }, label = { Text("Straight") })
                FilterChip(selected = modeIdx == 1, onClick = { modeIdx = 1 }, label = { Text("Triplet") })
                FilterChip(selected = modeIdx == 2, onClick = { modeIdx = 2 }, label = { Text("Shuffle") })
            }
            Text(
                text = "${profile.label} (${profile.ratioLabel}) • First slot ${profile.firstPct}% • ${profile.stepMsAt120Bpm} ms at 120 BPM (Zero-Mic).",
                style = MaterialTheme.typography.bodySmall
            )
            Button(onClick = {
                val pattern = when (modeIdx) {
                    1 -> listOf(listOf(72), listOf(64), listOf(60))
                    2 -> listOf(listOf(72), listOf(60))
                    else -> listOf(listOf(72), listOf(64))
                }
                onPlayPattern(pattern, profile.stepMsAt120Bpm)
            }) {
                Text("Hear ${profile.label}")
            }
            Text(text = "Parity: ${TripletFeelEngine.canonicalSummaryToken()}", style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
fun DialogLufsGuardCard() {
    val audit = remember { DialogLufsGuardEngine.evaluateMix() }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Lesson Dialog LUFS & True-Peak Guard",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Integrated: ${audit.integratedLufs} LUFS • True Peak: ${audit.truePeakDbtp} dBTP • Clarity: +${audit.voiceClarityDb} dB (Kids-safe).",
                style = MaterialTheme.typography.bodySmall
            )
            Text(text = "Parity: ${DialogLufsGuardEngine.canonicalSummaryToken()}", style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
fun SixthChordLabCard(
    onPlayCadence: (List<List<Int>>) -> Unit
) {
    val ref = SixthChordLabEngine.reference

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Sixth Chords (maj6 / m6) & Inversion Lab",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "C6: ${ref.c6Notes.joinToString("-")} (= ${ref.relativeMinorSeventh}) • Cm6: ${ref.cm6Notes.joinToString("-")}.",
                style = MaterialTheme.typography.bodySmall
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = { onPlayCadence(listOf(listOf(60, 64, 67, 69))) }) { Text("Hear C6") }
                Button(onClick = { onPlayCadence(listOf(listOf(60, 63, 67, 69))) }) { Text("Hear Cm6") }
            }
            Text(text = "Parity: ${SixthChordLabEngine.canonicalSummaryToken()}", style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
fun BlogLandmarkVerifierCard() {
    val audit = remember { BlogLandmarkVerifierEngine.auditHtml() }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Blog ARIA Landmark & APA 7 Image Verifier",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "WCAG 2.2 SC 1.3.1 • <main>/<article>/<nav>: ${audit.hasMainArticleNav} • APA 7 Note: ${audit.apa7NoteCount} • AdSense-safe.",
                style = MaterialTheme.typography.bodySmall
            )
            Text(text = "Parity: ${BlogLandmarkVerifierEngine.canonicalSummaryToken()}", style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
fun FreeTierCadenceDrillCard() {
    val pack = remember { FreeTierCadenceDrillEngine.verifyDrill() }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Free-Tier Cadence Ear-Training Drill Pack",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Schema ${pack.schemaId} • Cadences: ${pack.cadences.joinToString(", ")} • ${pack.piiHits} PII (Free-Only).",
                style = MaterialTheme.typography.bodySmall
            )
            Text(text = "Parity: ${FreeTierCadenceDrillEngine.canonicalSummaryToken()}", style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
fun PrintableInvDeckCard() {
    val deck = remember { PrintableInvDeckEngine.buildA4Deck() }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Printable A4 Interval-Inversion Flashcard Deck",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "${deck.cardCount} ink-saving A4 Rule-of-9 cards • RFC-6962 Leaf: ${deck.rfc6962LeafHex.take(16)}...",
                style = MaterialTheme.typography.bodySmall
            )
            Text(text = "Parity: ${PrintableInvDeckEngine.canonicalSummaryToken()}", style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
fun TimingPauseGuardCard() {
    val audit = remember { TimingPauseGuardEngine.auditTiming() }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Timing-Adjustable & Pause-Friendly Practice Guard",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "WCAG 2.2 SC 2.2.1 • Pause: ${audit.supportsPause} • Extend: ${audit.extensionMultiplier}x • Auto-loss: ${audit.autoExpireLossCount} • Neutral UI.",
                style = MaterialTheme.typography.bodySmall
            )
            Text(text = "Parity: ${TimingPauseGuardEngine.canonicalSummaryToken()}", style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
fun SemitoneFreqTableCard(
    onPlayFrequencies: (List<Double>, Boolean) -> Unit
) {
    val fC4 = SemitoneFreqTableEngine.freqHz(60)
    val fE4 = SemitoneFreqTableEngine.freqHz(64)
    val fG4 = SemitoneFreqTableEngine.freqHz(67)

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Equal-Temperament Semitone Frequency Table",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "C4: 261.63 Hz • E4: 329.63 Hz • G4: 392.00 Hz • A4: 440.00 Hz (Zero-Mic).",
                style = MaterialTheme.typography.bodySmall
            )
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Button(onClick = { onPlayFrequencies(listOf(fC4), false) }) { Text("C4") }
                Button(onClick = { onPlayFrequencies(listOf(fE4), false) }) { Text("E4") }
                Button(onClick = { onPlayFrequencies(listOf(fG4), false) }) { Text("G4") }
            }
            Text(text = "Parity: ${SemitoneFreqTableEngine.canonicalSummaryToken()}", style = MaterialTheme.typography.labelSmall)
        }
    }
}
