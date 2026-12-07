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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import au.curatedtech.musictheorymaster.model.BundledAssetLicenseInspector
import au.curatedtech.musictheorymaster.model.Pillar4AcousticsPart2Engine
import au.curatedtech.musictheorymaster.model.Pillar5EngravingFontsEngine
import au.curatedtech.musictheorymaster.model.Pillar6DictionaryCorporaEngine
import au.curatedtech.musictheorymaster.model.Pillar7StudioAccessibilityEngine
import au.curatedtech.musictheorymaster.model.Pillar8GovernancePrintEngine
import au.curatedtech.musictheorymaster.ui.components.MasterSearchAnchor
import au.curatedtech.musictheorymaster.ui.theme.SmuflMusicTypography
import au.curatedtech.musictheorymaster.ui.theme.rememberBravuraTextFontFamily

@Composable
fun Final46ExpansionStudioCards(
    selectedFeatureId: Int? = null,
    selectedFeatureNonce: Int = 0,
) {
    var p4Idx by remember { mutableIntStateOf(0) }
    var p5Idx by remember { mutableIntStateOf(0) }
    var p6Idx by remember { mutableIntStateOf(0) }
    var p7Idx by remember { mutableIntStateOf(0) }
    var p8Idx by remember { mutableIntStateOf(0) }

    val p4 = Pillar4AcousticsPart2Engine.stems[p4Idx]
    val p5 = Pillar5EngravingFontsEngine.assets[p5Idx]
    val p6 = Pillar6DictionaryCorporaEngine.corpora[p6Idx]
    val p7 = Pillar7StudioAccessibilityEngine.modules[p7Idx]
    val p8 = Pillar8GovernancePrintEngine.modules[p8Idx]
    val bravuraFont = rememberBravuraTextFontFamily()
    val context = LocalContext.current
    var selectedNoticeIdx by remember { mutableIntStateOf(0) }
    var showLicenseText by remember { mutableStateOf(false) }
    val activeNotice = BundledAssetLicenseInspector.notices[selectedNoticeIdx]

    LaunchedEffect(selectedFeatureId, selectedFeatureNonce) {
        val fid = selectedFeatureId ?: return@LaunchedEffect
        if (fid >= 1000) {
            val nIdx = fid - 1000
            if (nIdx in BundledAssetLicenseInspector.notices.indices) {
                selectedNoticeIdx = nIdx
                showLicenseText = true
            }
            return@LaunchedEffect
        }
        Pillar4AcousticsPart2Engine.stems.indexOfFirst { it.featureId == fid }.takeIf { it >= 0 }?.let { p4Idx = it }
        Pillar5EngravingFontsEngine.assets.indexOfFirst { it.featureId == fid }.takeIf { it >= 0 }?.let { p5Idx = it }
        Pillar6DictionaryCorporaEngine.corpora.indexOfFirst { it.featureId == fid }.takeIf { it >= 0 }?.let { p6Idx = it }
        Pillar7StudioAccessibilityEngine.modules.indexOfFirst { it.featureId == fid }.takeIf { it >= 0 }?.let { p7Idx = it }
        Pillar8GovernancePrintEngine.modules.indexOfFirst { it.featureId == fid }.takeIf { it >= 0 }?.let { p8Idx = it }
    }

    MasterSearchAnchor("tools:pillar4_part2", pinKey = "feature-${p4.featureId}") {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Pillar 4 (Part 2): 6 Timbre, Groove & Safe-SPL Stems (355–360)",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
            Row(modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Pillar4AcousticsPart2Engine.stems.forEachIndexed { i, s ->
                    FilterChip(selected = i == p4Idx, onClick = { p4Idx = i }, label = { Text("${s.featureId}: ${s.title.substringBefore(" (")}") })
                }
            }
            Text(text = "${p4.title} • Meter ${p4.meter} • ${p4.targetLufs} LUFS • ${p4.license} • ${p4.budgetMb} MB cap", style = MaterialTheme.typography.bodySmall)
            Text(text = "Parity: ${Pillar4AcousticsPart2Engine.computeParityToken()}", style = MaterialTheme.typography.labelSmall)
        }
    }
    }

    MasterSearchAnchor("tools:pillar5", pinKey = "feature-${p5.featureId}") {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Pillar 5: 12 SMuFL Engraving, Braille & Chart Packs (361–372)",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
            Row(modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Pillar5EngravingFontsEngine.assets.forEachIndexed { i, a ->
                    FilterChip(selected = i == p5Idx, onClick = { p5Idx = i }, label = { Text("${a.featureId}: ${a.title.substringBefore(" (")}") })
                }
            }
            Text(text = "${p5.title} • ${p5.format} • ${p5.license} • ${p5.budgetMb} MB cap", style = MaterialTheme.typography.bodySmall)
            Text(
                text = "Bravura SMuFL Live Preview: ${SmuflMusicTypography.sampleGlyphStrip()}",
                style = MaterialTheme.typography.titleMedium,
                fontFamily = bravuraFont,
            )
            Text(text = "Parity: ${Pillar5EngravingFontsEngine.computeParityToken()}", style = MaterialTheme.typography.labelSmall)
        }
    }
    }

    MasterSearchAnchor("tools:pillar6", pinKey = "feature-${p6.featureId}") {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Pillar 6: 12 Multi-Language IPA & Exam Corpora (373–384)",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
            Row(modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Pillar6DictionaryCorporaEngine.corpora.forEachIndexed { i, c ->
                    FilterChip(selected = i == p6Idx, onClick = { p6Idx = i }, label = { Text("${c.featureId}: ${c.title.substringBefore(" (")}") })
                }
            }
            Text(text = "${p6.title} • Languages: ${p6.languageCount} • Trademark-neutral • ${p6.budgetMb} MB cap", style = MaterialTheme.typography.bodySmall)
            Text(text = "Parity: ${Pillar6DictionaryCorporaEngine.computeParityToken()}", style = MaterialTheme.typography.labelSmall)
        }
    }
    }

    MasterSearchAnchor("tools:pillar7", pinKey = "feature-${p7.featureId}") {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Pillar 7: 10 Adaptive Studio, WCAG & MIDI 2.0 UX Modules (385–394)",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
            Row(modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Pillar7StudioAccessibilityEngine.modules.forEachIndexed { i, m ->
                    FilterChip(selected = i == p7Idx, onClick = { p7Idx = i }, label = { Text("${m.featureId}: ${m.title.substringBefore(" (")}") })
                }
            }
            Text(text = "${p7.title} • ${p7.wcagRef} • 0 PII • ${p7.budgetMb} MB cap", style = MaterialTheme.typography.bodySmall)
            Text(text = "Parity: ${Pillar7StudioAccessibilityEngine.computeParityToken()}", style = MaterialTheme.typography.labelSmall)
        }
    }
    }

    MasterSearchAnchor("tools:pillar8", pinKey = "feature-${p8.featureId}") {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Pillar 8: 6 Offline Governance, Licenses & Print/PDF Modules (395–400)",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
            Row(modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Pillar8GovernancePrintEngine.modules.forEachIndexed { i, g ->
                    FilterChip(selected = i == p8Idx, onClick = { p8Idx = i }, label = { Text("${g.featureId}: ${g.title.substringBefore(" (")}") })
                }
            }
            Text(text = "${p8.title} • 100% Offline • ${p8.budgetMb} MB cap • 400 / 400 Milestone", style = MaterialTheme.typography.bodySmall)
            Text(text = "Parity: ${Pillar8GovernancePrintEngine.computePillar8ParityToken()}", style = MaterialTheme.typography.labelSmall)
        }
    }
    }

    // In-App Open-License & Bundled Offline Asset Inspector (OFL-1.1, Apache-2.0, CC0-1.0)
    MasterSearchAnchor("tools:bundled_license_inspector", pinKey = "bundled-license-${activeNotice.id}") {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "In-App Open-License & Bundled Asset Inspector",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
            Row(modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                BundledAssetLicenseInspector.notices.forEachIndexed { i, n ->
                    FilterChip(
                        selected = i == selectedNoticeIdx,
                        onClick = { selectedNoticeIdx = i },
                        label = { Text("${n.licenseId}: ${n.title.substringBefore(" ")}") },
                    )
                }
            }
            val assetBytes = remember(activeNotice.assetPath) {
                BundledAssetLicenseInspector.assetByteSize(context, activeNotice.assetPath)
            }
            Text(
                text = "${activeNotice.title} • ${activeNotice.licenseId} • ${assetBytes} B • sha256:${activeNotice.sha256Prefix}...",
                style = MaterialTheme.typography.bodySmall,
            )
            Button(
                onClick = { showLicenseText = !showLicenseText },
                modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp),
            ) {
                Text(if (showLicenseText) "Hide License Text" else "Inspect Bundled License")
            }
            if (showLicenseText) {
                val excerpt = remember(activeNotice.licenseAssetPath) {
                    BundledAssetLicenseInspector.readLicenseExcerpt(context, activeNotice.licenseAssetPath)
                }
                Text(text = excerpt, style = MaterialTheme.typography.labelSmall)
            }
        }
    }
    }
}
