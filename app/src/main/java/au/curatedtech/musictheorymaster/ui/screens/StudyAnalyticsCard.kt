package au.curatedtech.musictheorymaster.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import au.curatedtech.musictheorymaster.data.StudyAnalyticsEngine
import au.curatedtech.musictheorymaster.data.StudyPlanAction
import au.curatedtech.musictheorymaster.data.UserProgress
import au.curatedtech.musictheorymaster.ui.components.CadenceCard
import au.curatedtech.musictheorymaster.ui.components.CadenceTagChip
import au.curatedtech.musictheorymaster.ui.components.rememberCadenceHaptics
import au.curatedtech.musictheorymaster.ui.theme.CadenceAmberGold
import au.curatedtech.musictheorymaster.ui.theme.CadenceCardBorder
import au.curatedtech.musictheorymaster.ui.theme.CadenceEmerald
import au.curatedtech.musictheorymaster.ui.theme.CadenceOnSurface
import au.curatedtech.musictheorymaster.ui.theme.CadenceOnSurfaceVariant
import au.curatedtech.musictheorymaster.ui.theme.CadenceOutline
import au.curatedtech.musictheorymaster.ui.theme.CadencePrimary
import au.curatedtech.musictheorymaster.ui.theme.CadenceSecondary
import au.curatedtech.musictheorymaster.ui.theme.CadenceSurfaceContainerHigh
import au.curatedtech.musictheorymaster.ui.theme.CadenceSurfaceFloating
import au.curatedtech.musictheorymaster.ui.theme.CadenceSurfaceRecessed

@Composable
fun StudyAnalyticsCard(
    progress: UserProgress,
    onActionSelected: (StudyPlanAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    val haptics = rememberCadenceHaptics()
    var windowDays by remember { mutableIntStateOf(35) }
    val heatmapDays = remember(progress.practicedDatesIso, windowDays) {
        StudyAnalyticsEngine.buildHeatmap(progress.practicedDatesIso, days = windowDays)
    }
    val domainMastery = remember(progress) { StudyAnalyticsEngine.buildDomainMastery(progress) }
    val studyPlan = remember(progress) { StudyAnalyticsEngine.buildTodaysStudyPlan(progress) }
    val activeCount = heatmapDays.count { it.practiced }

    CadenceCard(modifier = modifier) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "LOCAL PRACTICE HEATMAP",
                    style = MaterialTheme.typography.labelSmall.copy(
                        letterSpacing = 0.7.sp,
                        fontWeight = FontWeight.Bold,
                    ),
                    color = CadenceSecondary,
                )
                Text(
                    text = "$activeCount active day(s) in last $windowDays days",
                    style = MaterialTheme.typography.bodySmall,
                    color = CadenceOnSurfaceVariant,
                )
            }
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(CadenceSurfaceRecessed)
                    .border(1.dp, CadenceCardBorder, RoundedCornerShape(8.dp))
                    .padding(2.dp),
                horizontalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                listOf(35 to "35d", 84 to "84d").forEach { (days, label) ->
                    val selected = windowDays == days
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(if (selected) CadenceSecondary.copy(alpha = 0.22f) else CadenceSurfaceRecessed)
                            .clickable {
                                haptics.keyTap()
                                windowDays = days
                            }
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = if (selected) CadenceSecondary else CadenceOnSurfaceVariant,
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // 7 columns per row grid
        val rows = heatmapDays.chunked(7)
        Column(
            modifier = Modifier.semantics {
                contentDescription = "Local practice heatmap: $activeCount active day(s) in the last $windowDays days"
            },
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            rows.forEach { week ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    week.forEach { day ->
                        val cellColor = when {
                            day.practiced -> CadenceEmerald.copy(alpha = 0.78f)
                            day.isToday -> CadenceSurfaceFloating
                            else -> CadenceSurfaceRecessed
                        }
                        val cellBorder = when {
                            day.isToday -> CadenceAmberGold
                            day.practiced -> CadenceEmerald
                            else -> CadenceCardBorder
                        }
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .aspectRatio(2.1f)
                                .clip(RoundedCornerShape(4.dp))
                                .background(cellColor)
                                .border(1.dp, cellBorder, RoundedCornerShape(4.dp)),
                        )
                    }
                    repeat(7 - week.size) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))
        Text(
            text = "DOMAIN MASTERY BREAKDOWN",
            style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.7.sp),
            color = CadenceOnSurfaceVariant,
        )
        Spacer(modifier = Modifier.height(8.dp))

        Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
            domainMastery.forEach { item ->
                val accent = when {
                    item.percent >= 80 -> CadenceEmerald
                    item.percent >= 50 -> CadenceSecondary
                    else -> CadencePrimary
                }
                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = item.title,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = CadenceOnSurface,
                        )
                        Text(
                            text = item.detail,
                            style = MaterialTheme.typography.labelSmall,
                            color = CadenceOnSurfaceVariant,
                        )
                    }
                    LinearProgressIndicator(
                        progress = { (item.percent / 100f).coerceIn(0f, 1f) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(3.dp)),
                        color = accent,
                        trackColor = CadenceSurfaceContainerHigh,
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))
        Text(
            text = "TODAY'S 5-MIN STUDY PLAN",
            style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.7.sp),
            color = CadenceAmberGold,
        )
        Spacer(modifier = Modifier.height(8.dp))

        Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
            studyPlan.forEach { plan ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(CadenceSurfaceRecessed)
                        .border(1.dp, CadenceCardBorder, RoundedCornerShape(10.dp))
                        .clickable {
                            haptics.keyTap()
                            onActionSelected(plan.action)
                        }
                        .padding(horizontal = 10.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = plan.title,
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                            color = CadenceOnSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = plan.subtitle,
                            style = MaterialTheme.typography.labelSmall,
                            color = CadenceOutline,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    CadenceTagChip(text = plan.badge, accent = CadencePrimary)
                }
            }
        }
    }
}
