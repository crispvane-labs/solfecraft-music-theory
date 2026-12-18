package au.curatedtech.musictheorymaster.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.clickable
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.HelpOutline
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.outlined.Keyboard
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import au.curatedtech.musictheorymaster.model.TagAccentType
import au.curatedtech.musictheorymaster.ui.theme.CadenceAmberGold
import au.curatedtech.musictheorymaster.ui.theme.CadenceCanvasBase
import au.curatedtech.musictheorymaster.ui.theme.CadenceCardBorder
import au.curatedtech.musictheorymaster.ui.theme.CadenceCardSurface
import au.curatedtech.musictheorymaster.ui.theme.CadenceElectricViolet
import au.curatedtech.musictheorymaster.ui.theme.CadenceLuminousCyan
import au.curatedtech.musictheorymaster.ui.theme.CadenceOnSurface
import au.curatedtech.musictheorymaster.ui.theme.CadencePrimary
import au.curatedtech.musictheorymaster.ui.theme.CadenceSecondary
import au.curatedtech.musictheorymaster.ui.theme.CadenceSubtleHairline
import au.curatedtech.musictheorymaster.ui.theme.CadenceSurfaceContainerHigh
import au.curatedtech.musictheorymaster.ui.theme.CadenceSurfaceFloating

fun TagAccentType.toCadenceColor(): Color = when (this) {
    TagAccentType.Primary -> CadencePrimary
    TagAccentType.Secondary -> CadenceSecondary
    TagAccentType.Tertiary -> CadenceAmberGold
}

@Composable
fun CadenceTopBar(
    streakLabel: String = "14d",
    xpLabel: String = "1,280",
    initials: String = "AX",
    onOpenShortcutKeysHelp: () -> Unit = {},
    onOpenShortcutKeysSettings: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    var helpMenuExpanded by remember { mutableStateOf(false) }
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(CadenceCanvasBase)
            .statusBarsPadding(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(
                            Brush.linearGradient(
                                listOf(
                                    CadenceElectricViolet.copy(alpha = 0.28f),
                                    CadenceLuminousCyan.copy(alpha = 0.20f),
                                ),
                            ),
                        )
                        .border(
                            1.dp,
                            CadencePrimary.copy(alpha = 0.40f),
                            RoundedCornerShape(10.dp),
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Filled.GraphicEq,
                        contentDescription = null,
                        tint = CadenceSecondary,
                        modifier = Modifier.size(19.dp),
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = "Cadence",
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 19.sp,
                    ),
                    color = CadenceOnSurface,
                )
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                CadenceStatPill(
                    icon = Icons.Filled.LocalFireDepartment,
                    text = streakLabel,
                    accent = CadenceAmberGold,
                )
                CadenceStatPill(
                    icon = Icons.Filled.Bolt,
                    text = xpLabel,
                    accent = CadenceSecondary,
                )
                Box {
                    Surface(
                        color = CadenceSurfaceContainerHigh,
                        shape = RoundedCornerShape(999.dp),
                        border = BorderStroke(1.dp, CadenceSecondary.copy(alpha = 0.35f)),
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .clickable { helpMenuExpanded = true },
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Outlined.HelpOutline,
                                contentDescription = "Help menu",
                                tint = CadenceSecondary,
                                modifier = Modifier.size(14.dp),
                            )
                            Text(
                                text = "Help",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = CadenceOnSurface,
                            )
                        }
                    }
                    DropdownMenu(
                        expanded = helpMenuExpanded,
                        onDismissRequest = { helpMenuExpanded = false },
                        containerColor = CadenceSurfaceContainerHigh,
                    ) {
                        DropdownMenuItem(
                            text = {
                                Text(
                                    text = "Shortcut Keys",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = CadenceOnSurface,
                                )
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Outlined.Keyboard,
                                    contentDescription = null,
                                    tint = CadenceSecondary,
                                    modifier = Modifier.size(18.dp),
                                )
                            },
                            onClick = {
                                helpMenuExpanded = false
                                onOpenShortcutKeysHelp()
                            },
                        )
                        DropdownMenuItem(
                            text = {
                                Text(
                                    text = "Customize Shortcut Keys",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = CadenceOnSurface,
                                )
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Outlined.Tune,
                                    contentDescription = null,
                                    tint = CadencePrimary,
                                    modifier = Modifier.size(18.dp),
                                )
                            },
                            onClick = {
                                helpMenuExpanded = false
                                onOpenShortcutKeysSettings()
                            },
                        )
                    }
                }
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.linearGradient(
                                listOf(
                                    CadenceElectricViolet.copy(alpha = 0.55f),
                                    CadenceLuminousCyan.copy(alpha = 0.45f),
                                ),
                            ),
                        )
                        .border(1.5.dp, CadencePrimary.copy(alpha = 0.7f), CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = initials,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = CadenceOnSurface,
                    )
                }
            }
        }
        HorizontalDivider(color = CadenceSubtleHairline, thickness = 1.dp)
    }
}

@Composable
fun CadenceStatPill(
    icon: ImageVector,
    text: String,
    accent: Color,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .clip(CircleShape)
            .background(CadenceSurfaceFloating)
            .border(1.dp, accent.copy(alpha = 0.30f), CircleShape)
            .padding(horizontal = 10.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = accent,
            modifier = Modifier.size(14.dp),
        )
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = accent,
        )
    }
}

@Composable
fun CadenceCard(
    modifier: Modifier = Modifier,
    containerColor: Color = CadenceCardSurface,
    borderColor: Color = CadenceCardBorder,
    cornerRadius: Dp = 18.dp,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    backgroundBrush: Brush? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(cornerRadius),
        color = if (backgroundBrush != null) Color.Transparent else containerColor,
        border = BorderStroke(1.dp, borderColor),
    ) {
        Column(
            modifier = Modifier
                .then(
                    if (backgroundBrush != null) {
                        Modifier.background(backgroundBrush)
                    } else {
                        Modifier
                    },
                )
                .padding(contentPadding),
            content = content,
        )
    }
}

@Composable
fun CadenceTagChip(
    text: String,
    accent: Color = CadenceLuminousCyan,
    containerAlpha: Float = 0.14f,
    borderAlpha: Float = 0.35f,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .clip(CircleShape)
            .background(accent.copy(alpha = containerAlpha))
            .border(1.dp, accent.copy(alpha = borderAlpha), CircleShape)
            .padding(horizontal = 10.dp, vertical = 4.dp),
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = accent,
        )
    }
}

@Composable
fun CadenceSectionHeader(
    title: String,
    trailing: String? = null,
    trailingColor: Color = CadenceSecondary,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.headlineSmall,
            color = CadenceOnSurface,
        )
        if (trailing != null) {
            Text(
                text = trailing,
                style = MaterialTheme.typography.labelSmall,
                color = trailingColor,
            )
        }
    }
}

@Composable
fun CircularDailyTargetRing(
    progress: Float,
    percentageText: String,
    modifier: Modifier = Modifier,
    size: Dp = 64.dp,
) {
    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokeWidth = 6.dp.toPx()
            drawArc(
                color = CadenceSurfaceContainerHigh,
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
            )
            drawArc(
                color = CadenceSecondary,
                startAngle = -90f,
                sweepAngle = progress.coerceIn(0f, 1f) * 360f,
                useCenter = false,
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
            )
        }
        Text(
            text = percentageText,
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
            color = CadenceSecondary,
        )
    }
}

@Composable
fun SegmentedStepBar(
    totalSteps: Int,
    completedCount: Int,
    activeIndex: Int,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        repeat(totalSteps) { index ->
            val color = when {
                index < completedCount -> CadenceSecondary
                index == activeIndex -> CadencePrimary
                else -> CadenceSurfaceContainerHigh
            }
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(4.dp)
                    .clip(CircleShape)
                    .background(color),
            )
        }
    }
}
