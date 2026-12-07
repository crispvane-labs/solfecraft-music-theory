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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import au.curatedtech.musictheorymaster.model.AcousticOctaveDoublingEngine
import au.curatedtech.musictheorymaster.model.BackbeatSubdivisionEngine
import au.curatedtech.musictheorymaster.model.BlogCodeBlockVerifierEngine
import au.curatedtech.musictheorymaster.model.FreeTierWarmupRoutineEngine
import au.curatedtech.musictheorymaster.model.PrintableScaleModeDeckEngine
import au.curatedtech.musictheorymaster.model.StatusLiveRegionGuardEngine
import au.curatedtech.musictheorymaster.model.TriadInversionFiguredBassEngine
import au.curatedtech.musictheorymaster.model.VideoMasterSpecPrecheckEngine

@Composable
fun BackbeatSubdivisionCard(
    onPlayPattern: (List<List<Int>>, Int) -> Unit
) {
    var useFourFour by remember { mutableStateOf(true) }
    val active = BackbeatSubdivisionEngine.evaluateBackbeat(if (useFourFour) "4/4" else "6/8")

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Backbeat & Compound Accent Lab (4/4 & 6/8)",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(selected = useFourFour, onClick = { useFourFour = true }, label = { Text("4/4 (B2 & B4)") })
                FilterChip(selected = !useFourFour, onClick = { useFourFour = false }, label = { Text("6/8 (B1 & B4)") })
            }
            Text(
                text = "Meter ${active.meterLabel} • Accented beats: ${active.accentedBeats.joinToString(", ")} (Zero-Mic).",
                style = MaterialTheme.typography.bodySmall
            )
            Button(onClick = {
                val notes = (1..active.beatCount).map { beat ->
                    listOf(if (beat in active.accentedBeats) 72 else 60)
                }
                onPlayPattern(notes, 240)
            }) {
                Text("Hear ${active.meterLabel} Accents")
            }
            Text(text = "Parity: ${BackbeatSubdivisionEngine.canonicalSummaryToken()}", style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
fun VideoMasterSpecPrecheckCard() {
    val res = remember { VideoMasterSpecPrecheckEngine.evaluateSpec() }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Video Bitrate & Frame-Rate Spec Precheck",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "${res.heightPx}p • ${res.fps} fps • ${res.bitrateMbps} Mbps • ${res.colorSpace} (Kids-safe).",
                style = MaterialTheme.typography.bodySmall
            )
            Text(text = "Parity: ${VideoMasterSpecPrecheckEngine.canonicalSummaryToken()}", style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
fun TriadInversionFiguredBassCard(
    onPlayCadence: (List<List<Int>>) -> Unit
) {
    var selectedIdx by remember { mutableIntStateOf(0) }
    val steps = TriadInversionFiguredBassEngine.cMajorInversions
    val active = steps[selectedIdx]
    val midiMap = listOf(listOf(60, 64, 67), listOf(64, 67, 72), listOf(67, 72, 76))

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Triad Inversion & Figured-Bass Lab (C Major)",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                steps.forEachIndexed { idx, step ->
                    FilterChip(
                        selected = selectedIdx == idx,
                        onClick = { selectedIdx = idx },
                        label = { Text("${step.inversionName} (${step.figuredBass})") }
                    )
                }
            }
            Text(
                text = "Bass: ${active.bassNote} • Tones: ${active.chordTones.joinToString("-")}",
                style = MaterialTheme.typography.bodySmall
            )
            Button(onClick = { onPlayCadence(listOf(midiMap[selectedIdx])) }) {
                Text("Hear ${active.inversionName} (${active.figuredBass})")
            }
            Text(text = "Parity: ${TriadInversionFiguredBassEngine.canonicalSummaryToken()}", style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
fun BlogCodeBlockVerifierCard() {
    val audit = remember { BlogCodeBlockVerifierEngine.auditSnippet() }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Blog Code-Snippet & Pre-Scroll Verifier",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "<pre><code>: ${audit.hasPreCode} • Scroll-X: ${audit.hasScrollX} • Single APA 7 Note: ${audit.singleApa7Note}",
                style = MaterialTheme.typography.bodySmall
            )
            Text(text = "Parity: ${BlogCodeBlockVerifierEngine.canonicalSummaryToken()}", style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
fun FreeTierWarmupRoutineCard() {
    val check = remember { FreeTierWarmupRoutineEngine.verifyRoutine() }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Free-Tier Warmup-Cooldown Routine Verifier",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "${check.warmupMinutes}m warmup • ${check.focusMinutes}m focus • ${check.cooldownMinutes}m cooldown • ${check.piiHits} PII (AU APP 1.7–1.9).",
                style = MaterialTheme.typography.bodySmall
            )
            Text(text = "Parity: ${FreeTierWarmupRoutineEngine.canonicalSummaryToken()}", style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
fun PrintableScaleModeDeckCard() {
    val deck = remember { PrintableScaleModeDeckEngine.buildA4Deck() }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Printable A4 Scale-Mode Reference Deck",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "${deck.cardCount} ink-saving A4 cards • RFC-6962 Leaf: ${deck.rfc6962LeafHex.take(16)}...",
                style = MaterialTheme.typography.bodySmall
            )
            Text(text = "Parity: ${PrintableScaleModeDeckEngine.canonicalSummaryToken()}", style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
fun StatusLiveRegionGuardCard() {
    val audit = remember { StatusLiveRegionGuardEngine.auditLiveRegion() }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Status Live-Region & Screen-Reader Guard",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "WCAG 2.2 SC 4.1.3 • Politeness: ${audit.politeness} • Focus steals: ${audit.focusJumps} • Neutral UI.",
                style = MaterialTheme.typography.bodySmall
            )
            Text(text = "Parity: ${StatusLiveRegionGuardEngine.canonicalSummaryToken()}", style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
fun AcousticOctaveDoublingCard(
    onPlayTone: (Double) -> Unit
) {
    val c4 = 261.625565
    val c5 = AcousticOctaveDoublingEngine.shiftOctaves(c4, 1)
    val a3 = AcousticOctaveDoublingEngine.shiftOctaves(440.0, -1)

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Acoustic Octave-Doubling Frequency Lab",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "C4 (261.63 Hz) x 2 = C5 (523.25 Hz) • A4 (440 Hz) / 2 = A3 (220 Hz) (Zero-Mic).",
                style = MaterialTheme.typography.bodySmall
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = { onPlayTone(c5) }) { Text("Hear C5 (523 Hz)") }
                Button(onClick = { onPlayTone(a3) }) { Text("Hear A3 (220 Hz)") }
            }
            Text(text = "Parity: ${AcousticOctaveDoublingEngine.canonicalSummaryToken()}", style = MaterialTheme.typography.labelSmall)
        }
    }
}
