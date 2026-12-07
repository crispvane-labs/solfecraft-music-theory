package au.curatedtech.musictheorymaster.ui.screens

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import au.curatedtech.musictheorymaster.audio.BundledSampleCatalog
import au.curatedtech.musictheorymaster.audio.BundledSamplePlayer
import au.curatedtech.musictheorymaster.model.Pillar1AcousticInstrumentsEngine
import au.curatedtech.musictheorymaster.model.Pillar2OfflineAiEngines
import au.curatedtech.musictheorymaster.model.Pillar3PublicDomainScoresEngine
import au.curatedtech.musictheorymaster.model.Pillar4AcousticsPart1Engine
import au.curatedtech.musictheorymaster.ui.components.MasterSearchAnchor

@Composable
fun First50ExpansionStudioCards(
    onPlayChord: (List<Int>) -> Unit,
    onPlayScaleFormula: (List<Int>) -> Unit,
    selectedFeatureId: Int? = null,
    selectedFeatureNonce: Int = 0,
) {
    var instIdx by remember { mutableIntStateOf(0) }
    var aiIdx by remember { mutableIntStateOf(0) }
    var scoreIdx by remember { mutableIntStateOf(0) }
    var acoustIdx by remember { mutableIntStateOf(0) }

    LaunchedEffect(selectedFeatureId, selectedFeatureNonce) {
        val fid = selectedFeatureId ?: return@LaunchedEffect
        Pillar1AcousticInstrumentsEngine.banks.indexOfFirst { it.featureId == fid }.takeIf { it >= 0 }?.let { instIdx = it }
        Pillar2OfflineAiEngines.modules.indexOfFirst { it.featureId == fid }.takeIf { it >= 0 }?.let { aiIdx = it }
        Pillar3PublicDomainScoresEngine.corpora.indexOfFirst { it.featureId == fid }.takeIf { it >= 0 }?.let { scoreIdx = it }
        Pillar4AcousticsPart1Engine.modules.indexOfFirst { it.featureId == fid }.takeIf { it >= 0 }?.let { acoustIdx = it }
    }

    val inst = Pillar1AcousticInstrumentsEngine.banks[instIdx]
    val ai = Pillar2OfflineAiEngines.modules[aiIdx]
    val score = Pillar3PublicDomainScoresEngine.corpora[scoreIdx]
    val acoust = Pillar4AcousticsPart1Engine.modules[acoustIdx]
    val context = LocalContext.current
    val samplePlayer = remember(context) { BundledSamplePlayer(context) }
    DisposableEffect(samplePlayer) {
        onDispose { samplePlayer.release() }
    }

    // Pillar 1: 16 Offline Acoustic Instrument Banks (Features 305–320)
    MasterSearchAnchor("tools:pillar1", pinKey = "feature-${inst.featureId}") {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Pillar 1: 16 Acoustic Instrument Banks (305–320)",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Pillar1AcousticInstrumentsEngine.banks.forEachIndexed { i, bank ->
                    FilterChip(
                        selected = i == instIdx,
                        onClick = { instIdx = i },
                        label = { Text("${bank.featureId}: ${bank.name.substringBefore(" (")}") },
                    )
                }
            }
            Text(
                text = "${inst.name} • ${inst.family} • ${inst.license} (${inst.sourceTag}) • Cap ${inst.budgetMb} MB • Safe-SPL ${inst.maxLufs} LUFS",
                style = MaterialTheme.typography.bodySmall,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = { onPlayChord(inst.demoChordMidi) },
                    modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp),
                ) {
                    Text("Audition ${inst.name.substringBefore(" (")}")
                }
                Button(
                    onClick = {
                        val sample = BundledSampleCatalog.pianoSamples[instIdx % BundledSampleCatalog.pianoSamples.size]
                        samplePlayer.playAssetSample(sample.assetPath)
                    },
                    modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp),
                ) {
                    Text("Play CC0 Piano")
                }
            }
            Text(
                text = "Parity: ${Pillar1AcousticInstrumentsEngine.computePillar1ParityToken()}",
                style = MaterialTheme.typography.labelSmall,
            )
        }
    }
    }

    // Pillar 2: 12 Offline On-Device AI & DSP Engines (Features 321–332)
    MasterSearchAnchor("tools:pillar2", pinKey = "feature-${ai.featureId}") {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Pillar 2: 12 Offline On-Device AI Engines (321–332)",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Pillar2OfflineAiEngines.modules.forEachIndexed { i, mod ->
                    FilterChip(
                        selected = i == aiIdx,
                        onClick = { aiIdx = i },
                        label = { Text("${mod.featureId}: ${mod.title.substringBefore(" (")}") },
                    )
                }
            }
            Text(
                text = "${ai.title} • ${ai.runtime} • ${ai.license} • ${ai.budgetMb} MB cap • RAM-only (0 upload, 0 PII)",
                style = MaterialTheme.typography.bodySmall,
            )
            Text(
                text = "Verified output: ${ai.summaryOutput}",
                style = MaterialTheme.typography.bodySmall,
            )
            Text(
                text = "Parity: ${Pillar2OfflineAiEngines.computePillar2ParityToken()}",
                style = MaterialTheme.typography.labelSmall,
            )
        }
    }
    }

    // Pillar 3: 16 Public-Domain Interactive Score Anthologies (Features 333–348)
    MasterSearchAnchor("tools:pillar3", pinKey = "feature-${score.featureId}") {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Pillar 3: 16 Public-Domain Score Anthologies (333–348)",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Pillar3PublicDomainScoresEngine.corpora.forEachIndexed { i, c ->
                    FilterChip(
                        selected = i == scoreIdx,
                        onClick = { scoreIdx = i },
                        label = { Text("${c.featureId}: ${c.title.substringBefore(" (")}") },
                    )
                }
            }
            Text(
                text = "${score.title} • ${score.composerOrOrigin} (${score.year}) • ${score.license} • ${score.budgetMb} MB cap",
                style = MaterialTheme.typography.bodySmall,
            )
            Button(
                onClick = { onPlayScaleFormula(score.excerptMidi) },
                modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp),
            ) {
                Text("Play PD Excerpt")
            }
            Text(
                text = "Parity: ${Pillar3PublicDomainScoresEngine.computePillar3ParityToken()}",
                style = MaterialTheme.typography.labelSmall,
            )
        }
    }
    }

    // Pillar 4 Part 1: 6 Acoustic Space IR & Real-Timbre Ear-Training Stems (Features 349–354)
    MasterSearchAnchor("tools:pillar4_part1", pinKey = "feature-${acoust.featureId}") {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Pillar 4 (Part 1): 6 Acoustic Space & EQ Stems (349–354)",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Pillar4AcousticsPart1Engine.modules.forEachIndexed { i, m ->
                    FilterChip(
                        selected = i == acoustIdx,
                        onClick = { acoustIdx = i },
                        label = { Text("${m.featureId}: ${m.title}") },
                    )
                }
            }
            Text(
                text = "${acoust.title} • RT60 ${acoust.rt60Seconds}s • ${acoust.targetLufs} LUFS • ${acoust.license} • ${acoust.budgetMb} MB cap",
                style = MaterialTheme.typography.bodySmall,
            )
            Text(
                text = "Parity: ${Pillar4AcousticsPart1Engine.computePillar4Part1ParityToken()}",
                style = MaterialTheme.typography.labelSmall,
            )
        }
    }
    }
}
