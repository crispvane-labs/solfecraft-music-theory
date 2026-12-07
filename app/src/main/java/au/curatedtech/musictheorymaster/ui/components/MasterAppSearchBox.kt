package au.curatedtech.musictheorymaster.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import au.curatedtech.musictheorymaster.model.MasterSearchCatalog
import au.curatedtech.musictheorymaster.ui.theme.CadenceElectricViolet
import au.curatedtech.musictheorymaster.ui.theme.CadenceLuminousCyan
import au.curatedtech.musictheorymaster.ui.theme.CadenceOnSurface
import au.curatedtech.musictheorymaster.ui.theme.CadenceOnSurfaceVariant
import au.curatedtech.musictheorymaster.ui.theme.CadenceOutline
import au.curatedtech.musictheorymaster.ui.theme.CadenceSubtleHairline
import au.curatedtech.musictheorymaster.ui.theme.CadenceSurfaceContainerHigh
import au.curatedtech.musictheorymaster.ui.theme.CadenceSurfaceRecessed

/**
 * Tracks live Y coordinates of every anchored section/card relative to the top of a
 * verticalScroll content container (works identically at any Composable nesting depth).
 */
class MasterSearchAnchorRegistry {
    var containerContentRootY: Float = 0f
    val anchorRootYs: MutableMap<String, Float> = HashMap()

    fun resolveScrollY(anchorId: String): Int? {
        val childY = anchorRootYs[anchorId] ?: return null
        return (childY - containerContentRootY - 12f).toInt().coerceAtLeast(0)
    }
}

val LocalMasterSearchAnchorRegistry = staticCompositionLocalOf<MasterSearchAnchorRegistry?> { null }

fun Modifier.masterSearchScrollContainer(registry: MasterSearchAnchorRegistry): Modifier =
    this.onGloballyPositioned { coords ->
        registry.containerContentRootY = coords.positionInRoot().y
    }

fun Modifier.masterSearchAnchor(
    anchorId: String,
    registry: MasterSearchAnchorRegistry?,
): Modifier = if (registry == null) {
    this
} else {
    this.onGloballyPositioned { coords ->
        registry.anchorRootYs[anchorId] = coords.positionInRoot().y
    }
}

@Composable
fun MasterSearchAnchor(
    anchorId: String,
    content: @Composable () -> Unit,
) {
    val registry = LocalMasterSearchAnchorRegistry.current
    if (registry == null) {
        content()
    } else {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .onGloballyPositioned { coords ->
                    registry.anchorRootYs[anchorId] = coords.positionInRoot().y
                },
        ) {
            content()
        }
    }
}

@Composable
fun MasterAppSearchBox(
    onSelectCommand: (MasterSearchCatalog.MasterJumpCommand) -> Unit,
    modifier: Modifier = Modifier,
) {
    var query by remember { mutableStateOf("") }
    val results = remember(query) { MasterSearchCatalog.search(query, limit = 40) }
    val totalMatches = remember(query) {
        if (query.isBlank()) 0 else MasterSearchCatalog.countMatches(query)
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        OutlinedTextField(
            value = query,
            onValueChange = { query = it.take(80) },
            modifier = Modifier
                .fillMaxWidth()
                .semantics { contentDescription = "Master app search box" },
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(
                onSearch = {
                    val top = results.firstOrNull()
                    if (top != null) {
                        query = ""
                        onSelectCommand(top.command)
                    }
                },
            ),
            placeholder = {
                Text(
                    text = "Search tabs, sections, features, settings…",
                    style = MaterialTheme.typography.bodyMedium,
                    color = CadenceOnSurfaceVariant,
                )
            },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Rounded.Search,
                    contentDescription = "Search",
                    tint = CadenceLuminousCyan,
                    modifier = Modifier.size(20.dp),
                )
            },
            trailingIcon = {
                if (query.isNotEmpty()) {
                    IconButton(onClick = { query = "" }) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Clear search",
                            tint = CadenceOnSurfaceVariant,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
            },
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = CadenceSurfaceRecessed,
                unfocusedContainerColor = CadenceSurfaceRecessed,
                focusedBorderColor = CadenceElectricViolet,
                unfocusedBorderColor = CadenceSubtleHairline,
                focusedTextColor = CadenceOnSurface,
                unfocusedTextColor = CadenceOnSurface,
                cursorColor = CadenceLuminousCyan,
            ),
        )

        if (query.isNotBlank()) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = CadenceSurfaceContainerHigh,
                border = BorderStroke(1.dp, CadenceSubtleHairline),
            ) {
                if (results.isEmpty()) {
                    Text(
                        text = "No matching tabs, features, or settings for \"$query\".",
                        style = MaterialTheme.typography.bodySmall,
                        color = CadenceOnSurfaceVariant,
                        modifier = Modifier.padding(14.dp),
                    )
                } else {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = if (totalMatches > results.size) {
                                "Showing top ${results.size} of $totalMatches matches • Tap to jump"
                            } else {
                                "$totalMatches match${if (totalMatches == 1) "" else "es"} • Tap to jump"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = CadenceLuminousCyan,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                        )
                        HorizontalDivider(color = CadenceOutline.copy(alpha = 0.25f), thickness = 1.dp)
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(max = 340.dp)
                                .verticalScroll(rememberScrollState()),
                        ) {
                            results.forEachIndexed { idx, item ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .defaultMinSize(minHeight = 52.dp)
                                        .clickable {
                                            query = ""
                                            onSelectCommand(item.command)
                                        }
                                        .padding(horizontal = 14.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .weight(1f)
                                            .padding(end = 10.dp),
                                        verticalArrangement = Arrangement.spacedBy(2.dp),
                                    ) {
                                        Text(
                                            text = item.title,
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.SemiBold,
                                            color = CadenceOnSurface,
                                        )
                                        Text(
                                            text = item.subtitle,
                                            style = MaterialTheme.typography.labelSmall,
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
                                if (idx < results.lastIndex) {
                                    HorizontalDivider(color = CadenceOutline.copy(alpha = 0.25f), thickness = 1.dp)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
