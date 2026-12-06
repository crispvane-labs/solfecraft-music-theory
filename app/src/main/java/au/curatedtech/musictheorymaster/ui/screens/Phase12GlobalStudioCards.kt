package au.curatedtech.musictheorymaster.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import au.curatedtech.musictheorymaster.model.AudioDescriptionScriptEngine
import au.curatedtech.musictheorymaster.model.BlogFaqLinkLinterEngine
import au.curatedtech.musictheorymaster.model.ChoralePhraseBreathingEngine
import au.curatedtech.musictheorymaster.model.FreeTierQuizDistractorVerifierEngine
import au.curatedtech.musictheorymaster.model.HandSpanVoicingErgonomicsEngine
import au.curatedtech.musictheorymaster.model.HarmonicSeriesOvertoneEngine
import au.curatedtech.musictheorymaster.model.PrintableDominoesCutoutEngine
import au.curatedtech.musictheorymaster.model.ReducedMotionEinkDisplayEngine

@Composable
fun ChoralePhraseBreathingCard(
    onPlayPhrase: (List<List<Int>>, Int) -> Unit
) {
    var presetIdx by remember { mutableIntStateOf(0) }
    val plan = remember(presetIdx) { ChoralePhraseBreathingEngine.buildPlan(presetIdx) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Chorale Phrase-Breathing Pacer (Zero-Mic)",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(text = plan.preset.title, style = MaterialTheme.typography.bodyMedium)
            Text(text = plan.preset.breathGuideText, style = MaterialTheme.typography.bodySmall)
            Text(text = plan.nonMedicalNotice, style = MaterialTheme.typography.labelSmall)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = presetIdx == 0,
                    onClick = { presetIdx = 0 },
                    label = { Text("Tallis 1567") }
                )
                FilterChip(
                    selected = presetIdx == 1,
                    onClick = { presetIdx = 1 },
                    label = { Text("Ode to Joy 1824") }
                )
            }
            Button(onClick = { onPlayPhrase(plan.preset.midiNotes.map { listOf(it) }, 420) }) {
                Text("Preview 4-Bar Phrase")
            }
            Text(text = "Parity: ${plan.parityToken}", style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
fun AudioDescriptionScriptCard() {
    var wpm by remember { mutableIntStateOf(150) }
    val script = remember(wpm) { AudioDescriptionScriptEngine.buildScript(wpm, 14, true) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Audio-Description (AD) & Chapter Formatter",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "WCAG 2.2 SC 1.2.5 spoken cues at <= ${script.wpmCap} WPM, -${script.targetLufs} LUFS, Kids-safe.",
                style = MaterialTheme.typography.bodySmall
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(selected = wpm == 130, onClick = { wpm = 130 }, label = { Text("130 WPM") })
                FilterChip(selected = wpm == 150, onClick = { wpm = 150 }, label = { Text("150 WPM") })
            }
            Text(text = script.formattedScript, style = MaterialTheme.typography.bodySmall)
            Text(text = "Parity: ${script.parityToken}", style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
fun HandSpanVoicingErgonomicsCard(
    onPlayVoicing: (List<List<Int>>) -> Unit
) {
    var smallHand by remember { mutableStateOf(true) }
    val report = remember(smallHand) {
        if (smallHand) {
            HandSpanVoicingErgonomicsEngine.evaluateVoicing(listOf(60, 64, 67, 72), 7, "Child7st")
        } else {
            HandSpanVoicingErgonomicsEngine.evaluateVoicing(listOf(60, 64, 67, 72), 12, "Octave12st")
        }
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Keyboard Hand-Span Voicing Checker",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(selected = smallHand, onClick = { smallHand = true }, label = { Text("Small Hand (7 st)") })
                FilterChip(selected = !smallHand, onClick = { smallHand = false }, label = { Text("Octave (12 st)") })
            }
            Text(text = report.guidance, style = MaterialTheme.typography.bodySmall)
            Button(onClick = { onPlayVoicing(listOf(report.revoicedMidi)) }) {
                Text("Audition Safe Voicing")
            }
            Text(text = "Parity: ${report.parityToken}", style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
fun BlogFaqLinkLinterCard() {
    val audit = remember { BlogFaqLinkLinterEngine.auditAndRenderFaq() }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Course Blog FAQ & Link-Integrity Linter",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "${audit.qaCount} semantic <details>/<summary> Q&As • clamp() sans-serif • single APA 7 Note. • Ads/AdSense clean.",
                style = MaterialTheme.typography.bodySmall
            )
            Text(text = "Parity: ${audit.parityToken}", style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
fun FreeTierQuizDistractorVerifierCard() {
    var testPaidBlock by remember { mutableStateOf(false) }
    val result = remember(testPaidBlock) {
        FreeTierQuizDistractorVerifierEngine.verifyQuizItem(paidModelRequested = testPaidBlock)
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Free-Tier Quiz Distractor Verifier",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(text = result.admNotice, style = MaterialTheme.typography.bodySmall)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(selected = !testPaidBlock, onClick = { testPaidBlock = false }, label = { Text("Free-Tier OK") })
                FilterChip(selected = testPaidBlock, onClick = { testPaidBlock = true }, label = { Text("Test Paid Block") })
            }
            Text(text = "Parity: ${result.parityToken}", style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
fun PrintableDominoesCutoutCard() {
    val sheet = remember { PrintableDominoesCutoutEngine.buildDominoSheet() }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Printable A4 Theory Dominoes (RFC-6962 SVG)",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "${sheet.tiles.size} ink-saving A4 tiles (595x842 pt) sealed with SHA-256 Merkle root ${sheet.merkleRootHex.take(12)}...",
                style = MaterialTheme.typography.bodySmall
            )
            Text(text = "Parity: ${sheet.parityToken}", style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
fun ReducedMotionEinkDisplayCard() {
    val report = remember { ReducedMotionEinkDisplayEngine.evaluateDisplayProfile(7.0, 0, true, true) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Reduced-Motion & E-Ink / Desktop Display Guard",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "WCAG 2.2 SC 2.3.3: ${report.animationMs} ms decorative motion • ${report.contrastRatio}:1 AAA monochrome ready.",
                style = MaterialTheme.typography.bodySmall
            )
            Text(text = "Parity: ${report.parityToken}", style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
fun HarmonicSeriesOvertoneCard(
    onPlayFrequencies: (List<Double>, Boolean) -> Unit
) {
    var selectedHarmonic by remember { mutableIntStateOf(7) }
    val series = remember { HarmonicSeriesOvertoneEngine.exploreSeries("A2", 110.0, 8, 75) }
    val current = series.partials.first { it.harmonicNumber == selectedHarmonic }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Overtone Series & Harmonic-Ratio Explorer (Zero-Mic)",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Fundamental ${series.fundamentalLabel} (${series.fundamentalHz.toInt()} Hz) • H${current.harmonicNumber} = ${current.frequencyHz.toInt()} Hz (${current.centsFrom12Tet}c vs 12-TET) • Safe <= ${series.safeVolumeDba} dBA",
                style = MaterialTheme.typography.bodySmall
            )
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf(2, 3, 5, 7).forEach { h ->
                    FilterChip(
                        selected = selectedHarmonic == h,
                        onClick = { selectedHarmonic = h },
                        label = { Text("H$h") }
                    )
                }
            }
            Spacer(modifier = Modifier.height(2.dp))
            OutlinedButton(onClick = { onPlayFrequencies(listOf(series.fundamentalHz, current.frequencyHz), true) }) {
                Text("Play Fundamental + H$selectedHarmonic")
            }
            Text(text = "Parity: ${series.parityToken}", style = MaterialTheme.typography.labelSmall)
        }
    }
}
