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
import au.curatedtech.musictheorymaster.model.AdditiveMeterEngine
import au.curatedtech.musictheorymaster.model.AudioDuckingGuardEngine
import au.curatedtech.musictheorymaster.model.BlogBlockquoteVerifierEngine
import au.curatedtech.musictheorymaster.model.FreeTierScaleDegreeDrillEngine
import au.curatedtech.musictheorymaster.model.MinorSeventhBeatRateEngine
import au.curatedtech.musictheorymaster.model.PrintableTempoTermsDeckEngine
import au.curatedtech.musictheorymaster.model.RedundantEntryGuardEngine
import au.curatedtech.musictheorymaster.model.ShellVoicingLabEngine

@Composable
fun AdditiveMeterCard(
    onPlayPattern: (List<List<Int>>, Int) -> Unit,
) {
    var useElevenEight by remember { mutableStateOf(false) }
    val report = remember { AdditiveMeterEngine.evaluateDefault() }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Additive-Meter 9/8 & 11/8 Pulse Lab",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = !useElevenEight,
                    onClick = { useElevenEight = false },
                    label = { Text("9/8 (2+2+2+3)") },
                )
                FilterChip(
                    selected = useElevenEight,
                    onClick = { useElevenEight = true },
                    label = { Text("11/8 (3+3+3+2)") },
                )
            }
            Text(
                text = "Groups: ${if (useElevenEight) report.elevenEightGroups.joinToString("+") else report.nineEightGroups.joinToString("+")} • Offline NoMic pulse.",
                style = MaterialTheme.typography.bodySmall,
            )
            Button(onClick = {
                val pattern = if (useElevenEight) {
                    listOf(listOf(72), listOf(60), listOf(60), listOf(67), listOf(60), listOf(60), listOf(67), listOf(60), listOf(60), listOf(64), listOf(60))
                } else {
                    listOf(listOf(72), listOf(60), listOf(67), listOf(60), listOf(67), listOf(60), listOf(64), listOf(60), listOf(60))
                }
                onPlayPattern(pattern, 220)
            }) {
                Text("Play Additive Pulse")
            }
            Text(text = "Parity: ${report.parityToken}", style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
fun AudioDuckingGuardCard() {
    val report = remember { AudioDuckingGuardEngine.evaluateDefault() }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Voiceover Audio-Ducking Guard",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = "Duck: ${report.duckDb} dB • Attack: ${report.attackMs} ms • Release: ${report.releaseMs} ms • ${report.targetLufs} LUFS • Kids-safe.",
                style = MaterialTheme.typography.bodySmall,
            )
            Text(text = "Parity: ${report.parityToken}", style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
fun ShellVoicingLabCard(
    onPlayChord: (List<Int>) -> Unit,
) {
    val report = remember { ShellVoicingLabEngine.evaluateDefault() }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Jazz 3-Note Shell Voicing Lab (1-3-7)",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = "Cmaj7: C3-E3-B3 (${report.cmaj7SpanSemitones}st) • C7: C3-E3-Bb3 (${report.c7SpanSemitones}st).",
                style = MaterialTheme.typography.bodySmall,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = { onPlayChord(report.cmaj7Midi) }) {
                    Text("Play Cmaj7 Shell")
                }
                Button(onClick = { onPlayChord(report.c7Midi) }) {
                    Text("Play C7 Shell")
                }
            }
            Text(text = "Parity: ${report.parityToken}", style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
fun BlogBlockquoteVerifierCard() {
    val report = remember { BlogBlockquoteVerifierEngine.evaluateDefault() }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Blog Blockquote & Cite Verifier",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = "WCAG 2.2 SC 1.3.1 • <blockquote>+<cite> OK • Single APA 7 Note. • AdSense-safe.",
                style = MaterialTheme.typography.bodySmall,
            )
            Text(text = "Parity: ${report.parityToken}", style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
fun FreeTierScaleDegreeDrillCard() {
    val report = remember { FreeTierScaleDegreeDrillEngine.evaluateDefault() }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Free-Tier Scale-Degree Ear-Training Drill",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = "Schema: ${report.schemaVersion} • Degrees: ${report.degrees.joinToString("-")} • 0 PII.",
                style = MaterialTheme.typography.bodySmall,
            )
            Text(text = "Parity: ${report.parityToken}", style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
fun PrintableTempoTermsDeckCard() {
    val report = remember { PrintableTempoTermsDeckEngine.evaluateDefault() }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Printable A4 Expression & Tempo Terms Deck",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = "A4 • ${report.cardCount} monochrome ink-saving cards • RFC 6962: ${report.leafHashHex.take(16)}...",
                style = MaterialTheme.typography.bodySmall,
            )
            Text(text = "Parity: ${report.parityToken}", style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
fun RedundantEntryGuardCard() {
    val report = remember { RedundantEntryGuardEngine.evaluateDefault() }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "WCAG Redundant Entry Guard",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = "WCAG 2.2 SC 3.3.7 • Retypes: ${report.retypeCount} • Cloud sync: ${report.cloudSyncEnabled} • Neutral UI.",
                style = MaterialTheme.typography.bodySmall,
            )
            Text(text = "Parity: ${report.parityToken}", style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
fun MinorSeventhBeatRateCard(
    onPlayFrequencies: (List<Double>, Boolean) -> Unit,
) {
    val report = remember { MinorSeventhBeatRateEngine.evaluateDefault() }
    val fC4 = 261.6255653005986

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Just vs. 12-TET Minor-Seventh Beat-Rate Lab",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = "C4–Bb4: ET 466.16 Hz vs Just (9:5) 470.93 Hz • Beat: 23.81 Hz • ${report.centsDeviation}c • NoMic.",
                style = MaterialTheme.typography.bodySmall,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = { onPlayFrequencies(listOf(fC4, report.bb4EtHz), true) }) {
                    Text("Play 12-TET m7")
                }
                Button(onClick = { onPlayFrequencies(listOf(fC4, report.bb4JustHz), true) }) {
                    Text("Play Just 9:5")
                }
            }
            Text(text = "Parity: ${report.parityToken}", style = MaterialTheme.typography.labelSmall)
        }
    }
}
