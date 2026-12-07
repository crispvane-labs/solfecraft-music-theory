package au.curatedtech.musictheorymaster.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import au.curatedtech.musictheorymaster.model.MasterSearchCatalog
import au.curatedtech.musictheorymaster.ui.components.CadenceCard
import au.curatedtech.musictheorymaster.ui.components.FeaturePinButton
import au.curatedtech.musictheorymaster.ui.components.MasterAppSearchBox
import au.curatedtech.musictheorymaster.ui.components.rememberCadenceHaptics
import au.curatedtech.musictheorymaster.ui.theme.CadenceCanvasBase
import au.curatedtech.musictheorymaster.ui.theme.CadenceElectricViolet
import au.curatedtech.musictheorymaster.ui.theme.CadenceLuminousCyan
import au.curatedtech.musictheorymaster.ui.theme.CadenceOnSurface
import au.curatedtech.musictheorymaster.ui.theme.CadenceOnSurfaceVariant
import au.curatedtech.musictheorymaster.ui.theme.CadenceSubtleHairline

/**
 * Dedicated "Search" tab page (right of "Tools" in the Solfecraft dock).
 * - Top of page: Master Search Box (jumps to any tab, section, feature, setting, or part of the app).
 * - Below Master Search Box: Pinned features (one-tap jump or tap yellow star to unpin).
 */
@Composable
fun SearchScreen(
    pinnedFeatureIds: List<String>,
    onTogglePinnedFeature: (String) -> Unit,
    onSelectCommand: (MasterSearchCatalog.MasterJumpCommand) -> Unit,
    modifier: Modifier = Modifier,
) {
    val haptics = rememberCadenceHaptics()
    val pinnedItems = remember(pinnedFeatureIds) {
        MasterSearchCatalog.resolvePinnedItems(pinnedFeatureIds)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(CadenceCanvasBase)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        // 1. Top of page: Master Search Box
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = "Master Search Box",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = CadenceOnSurface,
            )
            MasterAppSearchBox(
                onSelectCommand = { cmd ->
                    haptics.keyTap()
                    onSelectCommand(cmd)
                },
            )
        }

        // 2. Below Master Search Box: Pinned features
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Pinned features",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = CadenceOnSurface,
                )
                if (pinnedItems.isNotEmpty()) {
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = CadenceElectricViolet.copy(alpha = 0.18f),
                        border = BorderStroke(1.dp, CadenceElectricViolet.copy(alpha = 0.45f)),
                    ) {
                        Text(
                            text = "${pinnedItems.size} pinned",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = CadenceLuminousCyan,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        )
                    }
                }
            }

            if (pinnedItems.isEmpty()) {
                CadenceCard(borderColor = CadenceSubtleHairline) {
                    Text(
                        text = "No pinned features yet. Tap \"Pin\" on the top-right corner of any feature across Solfecraft to display it here.",
                        style = MaterialTheme.typography.bodySmall,
                        color = CadenceOnSurfaceVariant,
                    )
                }
            } else {
                pinnedItems.forEach { (pinKey, item) ->
                    Box(modifier = Modifier.fillMaxWidth()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 10.dp),
                        ) {
                            CadenceCard(
                                modifier = Modifier.clickable {
                                    haptics.keyTap()
                                    onSelectCommand(item.command)
                                },
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .weight(1f)
                                            .padding(end = 10.dp),
                                        verticalArrangement = Arrangement.spacedBy(4.dp),
                                    ) {
                                        Text(
                                            text = item.title,
                                            style = MaterialTheme.typography.bodyLarge,
                                            fontWeight = FontWeight.SemiBold,
                                            color = CadenceOnSurface,
                                        )
                                        Text(
                                            text = item.subtitle,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = CadenceOnSurfaceVariant,
                                        )
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(999.dp),
                                        color = CadenceElectricViolet.copy(alpha = 0.20f),
                                        border = BorderStroke(1.dp, CadenceElectricViolet.copy(alpha = 0.45f)),
                                    ) {
                                        Text(
                                            text = item.command.badge,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.SemiBold,
                                            color = CadenceLuminousCyan,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                        )
                                    }
                                }
                            }
                        }
                        FeaturePinButton(
                            isPinned = true,
                            onToggle = { onTogglePinnedFeature(pinKey) },
                            featureLabel = item.title,
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(end = 10.dp),
                        )
                    }
                }
            }
        }
    }
}
