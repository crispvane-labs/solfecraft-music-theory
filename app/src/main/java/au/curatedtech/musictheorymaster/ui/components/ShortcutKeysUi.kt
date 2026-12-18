package au.curatedtech.musictheorymaster.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Clear
import androidx.compose.material.icons.outlined.Keyboard
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import au.curatedtech.musictheorymaster.model.ShortcutAction
import au.curatedtech.musictheorymaster.model.ShortcutKeysEngine
import au.curatedtech.musictheorymaster.ui.theme.CadenceAmberGold
import au.curatedtech.musictheorymaster.ui.theme.CadenceCanvasBase
import au.curatedtech.musictheorymaster.ui.theme.CadenceOnSurface
import au.curatedtech.musictheorymaster.ui.theme.CadenceOnSurfaceVariant
import au.curatedtech.musictheorymaster.ui.theme.CadenceOutline
import au.curatedtech.musictheorymaster.ui.theme.CadencePrimary
import au.curatedtech.musictheorymaster.ui.theme.CadenceSecondary
import au.curatedtech.musictheorymaster.ui.theme.CadenceSubtleHairline
import au.curatedtech.musictheorymaster.ui.theme.CadenceSurfaceContainerHigh
import au.curatedtech.musictheorymaster.ui.theme.CadenceSurfaceContainerLow

/**
 * Help -> Shortcut Keys alphabetical guide dialog listing every app element A-Z.
 */
@Composable
fun HelpShortcutKeysDialog(
    bindings: Map<String, String>,
    onDismiss: () -> Unit,
    onOpenSettings: () -> Unit,
) {
    var query by remember { mutableStateOf("") }
    var assignedOnly by remember { mutableStateOf(false) }

    val filteredActions = remember(query, assignedOnly, bindings) {
        val needle = query.trim().lowercase()
        ShortcutAction.alphabetical.filter { action ->
            val matchesFilter = !assignedOnly || !bindings[action.id].isNullOrBlank()
            val matchesQuery = needle.isEmpty() ||
                action.label.lowercase().contains(needle) ||
                action.area.label.lowercase().contains(needle) ||
                action.description.lowercase().contains(needle) ||
                (bindings[action.id]?.lowercase()?.contains(needle) == true)
            matchesFilter && matchesQuery
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CadenceSurfaceContainerHigh,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(
                    imageVector = Icons.Outlined.Keyboard,
                    contentDescription = null,
                    tint = CadenceSecondary,
                    modifier = Modifier.size(20.dp),
                )
                Text(
                    text = "Shortcut Keys Guide (A–Z)",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = CadenceOnSurface,
                )
            }
        },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "Alphabetical reference for all ${ShortcutAction.alphabetical.size} app elements. " +
                        "Default installs start with no shortcut keys assigned; customize any key in Settings.",
                    style = MaterialTheme.typography.bodySmall,
                    color = CadenceOnSurfaceVariant,
                )
                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it.take(40) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    placeholder = {
                        Text(
                            text = "Filter elements or keys...",
                            style = MaterialTheme.typography.bodySmall,
                            color = CadenceOnSurfaceVariant,
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Outlined.Search,
                            contentDescription = null,
                            tint = CadenceOnSurfaceVariant,
                            modifier = Modifier.size(18.dp),
                        )
                    },
                    trailingIcon = {
                        if (query.isNotEmpty()) {
                            IconButton(onClick = { query = "" }) {
                                Icon(
                                    imageVector = Icons.Outlined.Clear,
                                    contentDescription = "Clear filter",
                                    tint = CadenceOnSurfaceVariant,
                                    modifier = Modifier.size(16.dp),
                                )
                            }
                        }
                    },
                )

                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    FilterModeChip(
                        label = "All (${ShortcutAction.alphabetical.size})",
                        selected = !assignedOnly,
                        onClick = { assignedOnly = false },
                    )
                    FilterModeChip(
                        label = "Assigned (${bindings.size})",
                        selected = assignedOnly,
                        onClick = { assignedOnly = true },
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 340.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    if (filteredActions.isEmpty()) {
                        Text(
                            text = if (assignedOnly && bindings.isEmpty()) {
                                "No shortcut keys are currently assigned. Open Settings to assign keys."
                            } else {
                                "No matching shortcut elements found."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = CadenceOnSurfaceVariant,
                            modifier = Modifier.padding(vertical = 12.dp),
                        )
                    } else {
                        filteredActions.forEach { action ->
                            val assigned = bindings[action.id]
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(CadenceSurfaceContainerLow)
                                    .border(1.dp, CadenceSubtleHairline, RoundedCornerShape(10.dp))
                                    .padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = action.label,
                                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                        color = CadenceOnSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Text(
                                        text = "${action.area.label} • ${action.description}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = CadenceOnSurfaceVariant,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                ShortcutKeyBadge(combo = assigned)
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onDismiss()
                    onOpenSettings()
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = CadencePrimary,
                    contentColor = CadenceCanvasBase,
                ),
            ) {
                Text("Customize in Settings")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Close", color = CadenceOnSurfaceVariant)
            }
        },
    )
}

/**
 * Settings card allowing users to assign, change, unassign, or clear all Shortcut Keys
 * for every element of the app (alphabetically A-Z). Vanilla default = 0 assigned keys.
 */
@Composable
fun SettingsShortcutKeysCard(
    bindings: Map<String, String>,
    onSetBinding: (actionId: String, rawCombo: String?) -> Unit,
    onClearAll: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var query by remember { mutableStateOf("") }
    var editingAction by remember { mutableStateOf<ShortcutAction?>(null) }
    var showClearAllConfirm by remember { mutableStateOf(false) }

    val filteredActions = remember(query, bindings) {
        val needle = query.trim().lowercase()
        ShortcutAction.alphabetical.filter { action ->
            needle.isEmpty() ||
                action.label.lowercase().contains(needle) ||
                action.area.label.lowercase().contains(needle) ||
                action.description.lowercase().contains(needle) ||
                (bindings[action.id]?.lowercase()?.contains(needle) == true)
        }
    }

    CadenceCard(modifier = modifier) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.weight(1f),
            ) {
                Icon(
                    imageVector = Icons.Outlined.Keyboard,
                    contentDescription = null,
                    tint = CadenceSecondary,
                    modifier = Modifier.size(16.dp),
                )
                Text(
                    text = "Shortcut Keys",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = CadenceOnSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            CadenceTagChip(
                text = "${bindings.size} assigned",
                accent = if (bindings.isEmpty()) CadenceOnSurfaceVariant else CadenceSecondary,
            )
        }

        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "Fresh installs assign no shortcut keys by default. Tap any element below (listed A–Z) to assign or change its keyboard shortcut.",
            style = MaterialTheme.typography.bodySmall,
            color = CadenceOnSurfaceVariant,
        )

        Spacer(modifier = Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it.take(40) },
                modifier = Modifier.weight(1f),
                singleLine = true,
                placeholder = {
                    Text(
                        text = "Search app elements...",
                        style = MaterialTheme.typography.bodySmall,
                        color = CadenceOnSurfaceVariant,
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Outlined.Search,
                        contentDescription = null,
                        tint = CadenceOnSurfaceVariant,
                        modifier = Modifier.size(18.dp),
                    )
                },
                trailingIcon = {
                    if (query.isNotEmpty()) {
                        IconButton(onClick = { query = "" }) {
                            Icon(
                                imageVector = Icons.Outlined.Clear,
                                contentDescription = "Clear search",
                                tint = CadenceOnSurfaceVariant,
                                modifier = Modifier.size(16.dp),
                            )
                        }
                    }
                },
            )
            OutlinedButton(
                onClick = { showClearAllConfirm = true },
                enabled = bindings.isNotEmpty(),
                shape = RoundedCornerShape(10.dp),
            ) {
                Text(
                    text = "Clear All",
                    style = MaterialTheme.typography.labelMedium,
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 360.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            if (filteredActions.isEmpty()) {
                Text(
                    text = "No elements match \"$query\".",
                    style = MaterialTheme.typography.bodySmall,
                    color = CadenceOnSurfaceVariant,
                    modifier = Modifier.padding(vertical = 8.dp),
                )
            } else {
                filteredActions.forEach { action ->
                    val assigned = bindings[action.id]
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(CadenceSurfaceContainerLow)
                            .border(1.dp, CadenceSubtleHairline, RoundedCornerShape(10.dp))
                            .clickable { editingAction = action }
                            .padding(horizontal = 10.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = action.label,
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = CadenceOnSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = "${action.area.label} • ${action.description}",
                                style = MaterialTheme.typography.labelSmall,
                                color = CadenceOnSurfaceVariant,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            ShortcutKeyBadge(combo = assigned)
                            TextButton(
                                onClick = { editingAction = action },
                            ) {
                                Text(
                                    text = if (assigned == null) "Set" else "Change",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = CadencePrimary,
                                )
                            }
                            if (assigned != null) {
                                IconButton(
                                    onClick = { onSetBinding(action.id, null) },
                                    modifier = Modifier.size(28.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Clear,
                                        contentDescription = "Clear shortcut for ${action.label}",
                                        tint = CadenceOnSurfaceVariant,
                                        modifier = Modifier.size(16.dp),
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    editingAction?.let { action ->
        AssignShortcutKeyDialog(
            action = action,
            currentBindings = bindings,
            onDismiss = { editingAction = null },
            onSave = { combo ->
                onSetBinding(action.id, combo)
                editingAction = null
            },
        )
    }

    if (showClearAllConfirm) {
        AlertDialog(
            onDismissRequest = { showClearAllConfirm = false },
            containerColor = CadenceSurfaceContainerHigh,
            title = {
                Text(
                    text = "Clear All Shortcut Keys?",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = CadenceOnSurface,
                )
            },
            text = {
                Text(
                    text = "This removes all ${bindings.size} assigned shortcut key(s) and restores the default state where no shortcut keys are assigned.",
                    style = MaterialTheme.typography.bodySmall,
                    color = CadenceOnSurfaceVariant,
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onClearAll()
                        showClearAllConfirm = false
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CadenceAmberGold,
                        contentColor = CadenceCanvasBase,
                    ),
                ) {
                    Text("Clear All")
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearAllConfirm = false }) {
                    Text("Cancel", color = CadenceOnSurfaceVariant)
                }
            },
        )
    }
}

@Composable
private fun AssignShortcutKeyDialog(
    action: ShortcutAction,
    currentBindings: Map<String, String>,
    onDismiss: () -> Unit,
    onSave: (String?) -> Unit,
) {
    val existing = currentBindings[action.id].orEmpty()
    var rawInput by remember(action.id) { mutableStateOf(existing) }
    val normalized = ShortcutKeysEngine.normalizeCombo(rawInput)
    val conflict = remember(rawInput, currentBindings, action.id) {
        ShortcutKeysEngine.findConflict(currentBindings, action.id, rawInput)
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CadenceSurfaceContainerHigh,
        title = {
            Column {
                Text(
                    text = "Assign Shortcut Key",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = CadenceOnSurface,
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "${action.label} (${action.area.label})",
                    style = MaterialTheme.typography.labelMedium,
                    color = CadenceSecondary,
                )
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .onPreviewKeyEvent { keyEvent ->
                        if (keyEvent.type != KeyEventType.KeyDown) return@onPreviewKeyEvent false
                        val captured = ShortcutKeysEngine.formatKeyEvent(keyEvent)
                        if (captured != null) {
                            rawInput = captured
                            true
                        } else {
                            false
                        }
                    },
            ) {
                Text(
                    text = "Press a hardware key combination (e.g. Alt+1, Ctrl+M, F1), type one below, or choose a quick preset.",
                    style = MaterialTheme.typography.bodySmall,
                    color = CadenceOnSurfaceVariant,
                )
                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = rawInput,
                    onValueChange = { rawInput = it.take(32) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    label = { Text("Shortcut key combo") },
                    placeholder = { Text("e.g. Alt+1, Ctrl+M, Space, Esc") },
                    trailingIcon = {
                        if (rawInput.isNotEmpty()) {
                            IconButton(onClick = { rawInput = "" }) {
                                Icon(
                                    imageVector = Icons.Outlined.Clear,
                                    contentDescription = "Clear input",
                                    tint = CadenceOnSurfaceVariant,
                                    modifier = Modifier.size(16.dp),
                                )
                            }
                        }
                    },
                )

                Spacer(modifier = Modifier.height(6.dp))
                when {
                    rawInput.isBlank() -> {
                        Text(
                            text = "Leave blank or tap Unassign to keep this element unassigned.",
                            style = MaterialTheme.typography.labelSmall,
                            color = CadenceOnSurfaceVariant,
                        )
                    }
                    normalized == null -> {
                        Text(
                            text = "Use A–Z, 0–9, F1–F12, Space, Esc, Enter, Tab, or Arrow keys with optional Ctrl / Alt / Shift modifiers.",
                            style = MaterialTheme.typography.labelSmall,
                            color = CadenceAmberGold,
                        )
                    }
                    conflict != null -> {
                        Text(
                            text = "\"$normalized\" is currently assigned to ${conflict.label}. Saving will reassign it here.",
                            style = MaterialTheme.typography.labelSmall,
                            color = CadenceAmberGold,
                        )
                    }
                    else -> {
                        Text(
                            text = "Ready to assign: $normalized",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = CadenceSecondary,
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                HorizontalDivider(color = CadenceSubtleHairline)
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "QUICK PICK PRESETS",
                    style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.6.sp),
                    color = CadenceOnSurfaceVariant,
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    ShortcutKeysEngine.quickPickPresets.forEach { preset ->
                        val selected = normalized == preset
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(
                                    if (selected) CadencePrimary.copy(alpha = 0.22f)
                                    else CadenceSurfaceContainerLow,
                                )
                                .border(
                                    1.dp,
                                    if (selected) CadencePrimary else CadenceSubtleHairline,
                                    RoundedCornerShape(8.dp),
                                )
                                .clickable { rawInput = preset }
                                .padding(horizontal = 9.dp, vertical = 5.dp),
                        ) {
                            Text(
                                text = preset,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.SemiBold,
                                ),
                                color = if (selected) CadencePrimary else CadenceOnSurface,
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                if (existing.isNotEmpty()) {
                    TextButton(onClick = { onSave(null) }) {
                        Text("Unassign", color = CadenceAmberGold)
                    }
                }
                Button(
                    onClick = { onSave(normalized) },
                    enabled = rawInput.isBlank() || normalized != null,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CadencePrimary,
                        contentColor = CadenceCanvasBase,
                    ),
                ) {
                    Text("Save")
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = CadenceOnSurfaceVariant)
            }
        },
    )
}

@Composable
private fun ShortcutKeyBadge(combo: String?) {
    val isAssigned = !combo.isNullOrBlank()
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(7.dp))
            .background(
                if (isAssigned) CadenceSecondary.copy(alpha = 0.16f)
                else CadenceCanvasBase.copy(alpha = 0.65f),
            )
            .border(
                1.dp,
                if (isAssigned) CadenceSecondary.copy(alpha = 0.55f) else CadenceOutline.copy(alpha = 0.35f),
                RoundedCornerShape(7.dp),
            )
            .padding(horizontal = 8.dp, vertical = 4.dp),
    ) {
        Text(
            text = if (isAssigned) combo!! else ShortcutKeysEngine.UNASSIGNED_LABEL,
            style = MaterialTheme.typography.labelSmall.copy(
                fontFamily = if (isAssigned) FontFamily.Monospace else FontFamily.Default,
                fontWeight = if (isAssigned) FontWeight.Bold else FontWeight.Medium,
            ),
            color = if (isAssigned) CadenceSecondary else CadenceOnSurfaceVariant,
            maxLines = 1,
        )
    }
}

@Composable
private fun FilterModeChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(
                if (selected) CadencePrimary.copy(alpha = 0.20f)
                else CadenceSurfaceContainerLow,
            )
            .border(
                1.dp,
                if (selected) CadencePrimary else CadenceSubtleHairline,
                RoundedCornerShape(8.dp),
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 5.dp),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
            color = if (selected) CadencePrimary else CadenceOnSurfaceVariant,
        )
    }
}
