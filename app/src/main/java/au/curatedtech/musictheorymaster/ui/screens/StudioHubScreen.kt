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
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import au.curatedtech.musictheorymaster.model.StudioHubCatalog

@Composable
fun StudioHubCard(
    modifier: Modifier = Modifier,
    onNavigateToTab: (StudioHubCatalog.StudioTabTarget) -> Unit = {},
) {
    var query by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf<StudioHubCatalog.StudioCategory?>(null) }
    val results = remember(query, selectedCategory) {
        StudioHubCatalog.search(query = query, category = selectedCategory, includePlanned = true)
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
                text = "Searchable 400-Feature Studio Hub",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = "${StudioHubCatalog.liveFeatureCount} live • ${StudioHubCatalog.plannedFeatureCount} planned (${StudioHubCatalog.totalFeatureCount} total • <= 180 MB Play cap)",
                style = MaterialTheme.typography.bodySmall,
            )
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                label = { Text("Search studios, engines, or 400-plan pillars") },
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                FilterChip(
                    selected = selectedCategory == null,
                    onClick = { selectedCategory = null },
                    label = { Text("All") },
                )
                StudioHubCatalog.StudioCategory.entries.forEach { cat ->
                    FilterChip(
                        selected = selectedCategory == cat,
                        onClick = { selectedCategory = cat },
                        label = { Text(cat.label) },
                    )
                }
            }
            Text(
                text = "Showing ${results.size} studio groups (${results.sumOf { it.featureCount }} features)",
                style = MaterialTheme.typography.labelSmall,
            )
            results.take(6).forEach { entry ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                        Text(
                            text = entry.title,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                        )
                        val statusTag = if (entry.status == StudioHubCatalog.StudioStatus.LIVE) {
                            "LIVE"
                        } else {
                            "PLANNED (~${entry.estimatedMb} MB)"
                        }
                        Text(
                            text = "${entry.phaseRange} • ${entry.featureCount} features • $statusTag",
                            style = MaterialTheme.typography.labelSmall,
                        )
                    }
                    Button(
                        onClick = { onNavigateToTab(entry.targetTab) },
                        modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp),
                    ) {
                        Text(entry.targetTab.label)
                    }
                }
            }
        }
    }
}
